package io.github.alexf6.musicacriolla.block.entity;

import io.github.alexf6.musicacriolla.MusicaCriollaConfig;
import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.block.PicoBlock;
import io.github.alexf6.musicacriolla.block.PicoModuleBlock;
import io.github.alexf6.musicacriolla.logic.ModuleNetwork;
import io.github.alexf6.musicacriolla.logic.ModuleNetwork.Cell;
import io.github.alexf6.musicacriolla.network.ModNetworking;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Entidad de bloque del Picó: guarda el disco insertado, controla duración de reproducción,
 * envía paquetes de audio espacial al cliente y ambienta el pueblo con un buff alegre.
 */
public class PicoBlockEntity extends BlockEntity {

    private static final Identifier STOP_SENTINEL = Identifier.withDefaultNamespace("empty");

    /** Cada cuántos ticks se buscan módulos nuevos y oyentes que hayan llegado con la canción empezada. */
    private static final int REFRESH_TICKS = 20;
    /** Bafles para el logro de tener un muro de sonido. */
    private static final int SOUND_WALL_MODULES = 12;
    private static final Identifier SOUND_WALL = MusicaCriollaMod.id("sound_wall");

    private final NonNullList<ItemStack> recordSlot = NonNullList.withSize(1, ItemStack.EMPTY);
    private int ticksPlayed;
    private int songLengthTicks;
    private int partyCooldown;
    /** Módulos encendidos. Se guardan para poder apagarlos aunque el mundo se cierre con la música puesta. */
    private Set<BlockPos> modules = Set.of();
    private int range;
    /** Jugadores a los que ya se les envió la canción. Por identidad: quien reaparece es otro y hay que enviársela. */
    private final Set<ServerPlayer> listeners = Collections.newSetFromMap(new IdentityHashMap<>());

    public PicoBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PICO, pos, state);
    }

    public boolean hasRecord() {
        return !recordSlot.get(0).isEmpty();
    }

    public void insertRecord(ServerLevel level, ItemStack disc, Player player) {
        Optional<JukeboxSong> song = resolveSong(disc);
        recordSlot.set(0, disc);
        ticksPlayed = 0;
        songLengthTicks = song
                .map(s -> Math.max(20, (int) Math.ceil(s.lengthInSeconds() * 20.0F)))
                .orElse(20 * 30);
        setChanged();

        level.setBlock(worldPosition, getBlockState().setValue(PicoBlock.PLAYING, true), Block.UPDATE_ALL);
        level.playSound(null, worldPosition, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.7F, 1.2F);
        // La canción se envía en serverTick, cuando los clientes ya saben que el picó está encendido.
        listeners.clear();
    }

    public void ejectRecord(ServerLevel level, Player player) {
        ItemStack disc = recordSlot.get(0).copy();
        recordSlot.set(0, ItemStack.EMPTY);
        ticksPlayed = 0;
        songLengthTicks = 0;
        setChanged();

        if (!disc.isEmpty()) {
            if (!player.getInventory().add(disc)) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, disc);
            }
        }
        level.setBlock(worldPosition, getBlockState().setValue(PicoBlock.PLAYING, false), Block.UPDATE_ALL);
        lightModules(level, Set.of());
        listeners.clear();
        ModNetworking.stopPicoSound(this, STOP_SENTINEL);
    }

    /** Al desaparecer el picó por cualquier causa, también una explosión, suelta el disco y calla. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level instanceof ServerLevel serverLevel) {
            stopAndDrop(serverLevel);
        }
    }

    private void stopAndDrop(ServerLevel level) {
        ItemStack disc = recordSlot.get(0);
        if (!disc.isEmpty()) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, disc.copy());
            recordSlot.set(0, ItemStack.EMPTY);
        }
        lightModules(level, Set.of());
        listeners.clear();
        ModNetworking.stopPicoSound(this, STOP_SENTINEL);
    }

    /** Enciende lo que esté unido al picó y recalcula el alcance. Si cambia, la canción se envía de nuevo a todos. */
    private void refreshModules(ServerLevel level) {
        MusicaCriollaConfig config = MusicaCriollaConfig.get();
        Set<BlockPos> found = new HashSet<>();
        int bonus = 0;
        for (Cell cell : ModuleNetwork.find(new Cell(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ()),
                cell -> moduleAt(level, toPos(cell)) != null, config.picoMaxModules())) {
            BlockPos pos = toPos(cell);
            found.add(pos);
            bonus += moduleAt(level, pos).rangeBonus();
        }
        lightModules(level, found);
        int newRange = Math.min(config.picoAudioRangeBlocks() + bonus, config.picoMaxRangeBlocks());
        if (newRange != range) {
            range = newRange;
            listeners.clear();
        }
        if (found.size() >= SOUND_WALL_MODULES) {
            awardSoundWall(level);
        }
    }

    private static BlockPos toPos(Cell cell) {
        return new BlockPos(cell.x(), cell.y(), cell.z());
    }

    /** El módulo de esa posición, o {@code null}. No carga chunks. */
    private static PicoModuleBlock moduleAt(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof PicoModuleBlock module ? module : null;
    }

    /** Deja encendidos solo los módulos de {@code lit}. */
    private void lightModules(ServerLevel level, Set<BlockPos> lit) {
        for (BlockPos pos : modules) {
            if (!lit.contains(pos)) {
                setModulePlaying(level, pos, false);
            }
        }
        for (BlockPos pos : lit) {
            setModulePlaying(level, pos, true);
        }
        if (!lit.equals(modules)) {
            modules = Set.copyOf(lit);
            setChanged();
        }
    }

    private static void setModulePlaying(ServerLevel level, BlockPos pos, boolean playing) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof PicoModuleBlock && state.getValue(PicoModuleBlock.PLAYING) != playing) {
            level.setBlock(pos, state.setValue(PicoModuleBlock.PLAYING, playing), Block.UPDATE_CLIENTS);
        }
    }

    private void awardSoundWall(ServerLevel level) {
        AdvancementHolder advancement = level.getServer().getAdvancements().get(SOUND_WALL);
        if (advancement == null) {
            return;
        }
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(worldPosition).inflate(16.0))) {
            player.getAdvancements().award(advancement, "built");
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PicoBlockEntity pico) {
        if (!(level instanceof ServerLevel serverLevel) || !pico.hasRecord()) {
            return;
        }
        if (state.getValue(PicoBlock.PLAYING) && pico.ticksPlayed % REFRESH_TICKS == 0) {
            pico.refreshModules(serverLevel);
            resolveSong(pico.recordSlot.get(0)).ifPresent(song -> ModNetworking.startPicoSound(
                    pico, extractSoundId(song), pico.ticksPlayed, pico.range, pico.listeners));
        }
        if (pico.songLengthTicks > 0 && pico.ticksPlayed < pico.songLengthTicks) {
            pico.ticksPlayed++;
            if (pico.ticksPlayed >= pico.songLengthTicks && state.getValue(PicoBlock.PLAYING)) {
                level.setBlock(pos, state.setValue(PicoBlock.PLAYING, false), Block.UPDATE_ALL);
                pico.lightModules(serverLevel, Set.of());
                pico.setChanged();
            }
        }

        if (state.getValue(PicoBlock.PLAYING) && MusicaCriollaConfig.get().enablePicoPartyBuff()) {
            pico.partyCooldown++;
            if (pico.partyCooldown >= 60) {
                pico.partyCooldown = 0;
                double radius = Math.min(32.0, pico.range * 0.4);
                AABB area = new AABB(pos).inflate(radius);
                for (Player listener : serverLevel.getEntitiesOfClass(Player.class, area)) {
                    listener.addEffect(new MobEffectInstance(MobEffects.LUCK, 120, 0, true, false));
                }
            }
        }
    }

    private static Optional<JukeboxSong> resolveSong(ItemStack stack) {
        return JukeboxSong.fromStack(stack).map(Holder::value);
    }

    private static Identifier extractSoundId(JukeboxSong song) {
        return song.soundEvent()
                .unwrapKey()
                .map(ResourceKey::identifier)
                .or(() -> Optional.ofNullable(BuiltInRegistries.SOUND_EVENT.getKey(song.soundEvent().value())))
                .orElse(STOP_SENTINEL);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, recordSlot);
        this.ticksPlayed = input.getIntOr("TicksPlayed", 0);
        this.modules = Set.copyOf(input.read("Modules", BlockPos.CODEC.listOf()).orElse(List.of()));
        this.songLengthTicks = input.getIntOr("SongLengthTicks", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, recordSlot);
        output.putInt("TicksPlayed", this.ticksPlayed);
        output.store("Modules", BlockPos.CODEC.listOf(), List.copyOf(modules));
        output.putInt("SongLengthTicks", this.songLengthTicks);
    }
}

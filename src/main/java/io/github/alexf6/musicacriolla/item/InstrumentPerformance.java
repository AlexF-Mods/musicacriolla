package io.github.alexf6.musicacriolla.item;

import io.github.alexf6.musicacriolla.MusicaCriollaConfig;
import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.logic.Band;
import io.github.alexf6.musicacriolla.logic.NoteBudget;
import io.github.alexf6.musicacriolla.logic.Tune;
import io.github.alexf6.musicacriolla.logic.TuneGuide;
import io.github.alexf6.musicacriolla.network.BandPayload;
import io.github.alexf6.musicacriolla.network.InstrumentNotePayload;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;

/** Lo que pasa en el servidor con cada nota: que la oigan los demás, seguir las melodías y reconocer a las bandas. */
public final class InstrumentPerformance {

    /** Una sola, porque hay un servidor a la vez; se vacía al apagarse. */
    public static final InstrumentPerformance INSTANCE = new InstrumentPerformance();

    /** Volumen de las notas: se oyen a unos 32 bloques. */
    public static final float VOLUME = 2.0F;

    private static final int BONUS_INTERVAL_TICKS = 60;
    private static final int LUCK_TICKS = 160;
    private static final double AUDIENCE_RANGE = 16.0;
    private static final double DANCE_NOTICE_RANGE = 64.0;
    private static final Identifier LEARN_TUNE = MusicaCriollaMod.id("learn_tune");
    private static final Identifier BAND = MusicaCriollaMod.id("band");

    /** Lo que se recuerda de cada músico conectado. */
    private static final class Musician {
        private final NoteBudget budget = new NoteBudget();
        private InstrumentKind tuneKind;
        private TuneGuide guide;
        private int nextBonusTick;
    }

    private final Map<UUID, Musician> musicians = new HashMap<>();
    private final Band<UUID> band = new Band<>();

    private InstrumentPerformance() {
    }

    /** Una nota del teclado. Lo que no cuadre se ignora: el paquete puede venir de un cliente modificado. */
    public void receive(ServerPlayer player, InstrumentNotePayload payload) {
        ItemStack stack = player.getItemInHand(payload.hand());
        if (!player.isAlive() || player.isSpectator() || !(stack.getItem() instanceof PlayableInstrumentItem item)) {
            return;
        }
        InstrumentKind kind = item.kind();
        Musician musician = musician(player);
        if (payload.note() < 0 || payload.note() >= kind.notes()
                || !musician.budget.spend(player.level().getServer().getTickCount())) {
            return;
        }
        play(player, item, payload.note());
        followTune(player, musician, kind, payload);
    }

    /** Toca una nota ya comprobada. Quien toca no la recibe: su cliente la hizo sonar al instante. */
    public void play(ServerPlayer player, PlayableInstrumentItem item, int note) {
        ServerLevel level = player.level();
        InstrumentKind kind = item.kind();
        level.playSound(player, player, kind.sound(note), SoundSource.RECORDS, VOLUME, kind.pitch(note));
        level.gameEvent(GameEvent.INSTRUMENT_PLAY, player.position(), GameEvent.Context.of(player));
        // Con cantidad 0, el primer desplazamiento es el color de la nota.
        level.sendParticles(ParticleTypes.NOTE, player.getX(), player.getEyeY() + 0.6, player.getZ(),
                0, note / (double) kind.notes(), 0.0, 0.0, 1.0);
        player.awardStat(Stats.ITEM_USED.get(item));
        if (MusicaCriollaConfig.get().enableBandBonus()) {
            joinBand(player, level, kind);
        }
    }

    private void followTune(ServerPlayer player, Musician musician, InstrumentKind kind, InstrumentNotePayload payload) {
        if (payload.startsTune()) {
            musician.tuneKind = kind;
            musician.guide = Tune.of(kind.id()).map(TuneGuide::new).orElse(null);
        }
        if (musician.guide == null || musician.tuneKind != kind) {
            return;
        }
        musician.guide.press(payload.note());
        if (musician.guide.isFinished()) {
            musician.guide = null;
            award(player, LEARN_TUNE, "played");
        }
    }

    private void joinBand(ServerPlayer player, ServerLevel level, InstrumentKind kind) {
        int now = level.getServer().getTickCount();
        List<UUID> members = band.play(player.getUUID(), kind.id(),
                new Band.Spot(level.dimension(), player.getX(), player.getY(), player.getZ()), now);
        if (members.isEmpty() || now < musician(player).nextBonusTick) {
            return;
        }
        for (UUID id : members) {
            if (level.getPlayerByUUID(id) instanceof ServerPlayer member) {
                musician(member).nextBonusTick = now + BONUS_INTERVAL_TICKS;
                award(member, BAND, "played");
            }
        }
        for (Player listener : level.getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(AUDIENCE_RANGE))) {
            listener.addEffect(new MobEffectInstance(MobEffects.LUCK, LUCK_TICKS, 0, true, false));
        }
        BandPayload payload = new BandPayload(player.blockPosition());
        for (ServerPlayer listener : PlayerLookup.around(level, player.position(), DANCE_NOTICE_RANGE)) {
            ServerPlayNetworking.send(listener, payload);
        }
    }

    private static void award(ServerPlayer player, Identifier id, String criterion) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);
        if (advancement != null) {
            player.getAdvancements().award(advancement, criterion);
        }
    }

    private Musician musician(ServerPlayer player) {
        return musicians.computeIfAbsent(player.getUUID(), id -> new Musician());
    }

    public void forget(ServerPlayer player) {
        musicians.remove(player.getUUID());
        band.forget(player.getUUID());
    }

    public void clear() {
        musicians.clear();
        band.clear();
    }
}

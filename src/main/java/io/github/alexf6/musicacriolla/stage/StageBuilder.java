package io.github.alexf6.musicacriolla.stage;

import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.block.PanelBlock;
import io.github.alexf6.musicacriolla.logic.StagePlan;
import io.github.alexf6.musicacriolla.logic.StagePlan.Spot;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/** Arma la tarima completa de una vez, y la desarma. Todo en el servidor. */
public final class StageBuilder {

    /** Piezas que se retiran como mucho al desarmar: más de dos tarimas unidas. */
    private static final int MAX_DISMANTLED = 2048;

    private StageBuilder() {
    }

    /**
     * Arma la tarima si cabe entera y el jugador puede construir ahí. En supervivencia gasta las piezas del inventario.
     * Si algo falla no coloca nada.
     *
     * @param title letrero de pantallas y pendones, o vacío para el de fábrica
     * @return si la armó
     */
    public static boolean build(ServerLevel level, ServerPlayer player, BlockPos origin, Direction front, String title) {
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        StagePlan.pieces().forEach((spot, piece) -> blocks.put(StagePieces.place(origin, front, spot), StagePieces.stateOf(piece, front)));

        for (BlockPos pos : blocks.keySet()) {
            if (!canBuildAt(level, player, pos)) {
                player.sendOverlayMessage(Component.translatable("message.musicacriolla.stage.blocked", pos.getX(), pos.getY(), pos.getZ()));
                return false;
            }
        }
        if (!level.getEntitiesOfClass(ServerPlayer.class, bounds(origin, front), p -> !p.isSpectator()).isEmpty()) {
            player.sendOverlayMessage(Component.translatable("message.musicacriolla.stage.occupied"));
            return false;
        }
        if (!player.hasInfiniteMaterials() && !takePieces(player, blocks)) {
            return false;
        }

        blocks.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_ALL));
        if (!title.isBlank()) {
            blocks.forEach((pos, state) -> {
                if (state.getBlock() instanceof PanelBlock panel) {
                    panel.setTitle(level, pos, title);
                }
            });
        }
        level.playSound(null, origin, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6F, 1.2F);
        AdvancementHolder advancement = level.getServer().getAdvancements().get(MusicaCriollaMod.id("stage"));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "built");
        }
        return true;
    }

    private static boolean canBuildAt(ServerLevel level, ServerPlayer player, BlockPos pos) {
        return level.isInWorldBounds(pos) && level.isLoaded(pos) && level.getWorldBorder().isWithinBounds(pos)
                && level.getBlockState(pos).canBeReplaced() && level.getFluidState(pos).isEmpty() && player.mayInteract(level, pos);
    }

    /** Caja que ocupa la tarima. */
    public static AABB bounds(BlockPos origin, Direction front) {
        BlockPos nearLeft = StagePieces.place(origin, front, new Spot(-StagePlan.HALF_WIDTH, 0, 0));
        BlockPos farRight = StagePieces.place(origin, front, new Spot(StagePlan.HALF_WIDTH, StagePlan.HEIGHT - 1, StagePlan.DEPTH - 1));
        return AABB.encapsulatingFullBlocks(nearLeft, farRight);
    }

    /** Quita del inventario todo lo que lleva la tarima; si falta algo, avisa de cuánto y no quita nada. */
    private static boolean takePieces(ServerPlayer player, Map<BlockPos, BlockState> blocks) {
        Map<Item, Integer> needed = new LinkedHashMap<>();
        blocks.values().forEach(state -> needed.merge(state.getBlock().asItem(), 1, Integer::sum));
        MutableComponent missing = Component.empty();
        needed.forEach((item, count) -> {
            int lacking = count - player.getInventory().clearOrCountMatchingItems(s -> s.is(item), true, 0, player.inventoryMenu.getCraftSlots());
            if (lacking > 0) {
                missing.append("\n").append(Component.translatable("message.musicacriolla.stage.missing_item", lacking, new ItemStack(item).getHoverName()));
            }
        });
        if (!missing.getSiblings().isEmpty()) {
            player.sendSystemMessage(Component.translatable("message.musicacriolla.stage.missing").append(missing));
            return false;
        }
        needed.forEach((item, count) ->
                player.getInventory().clearOrCountMatchingItems(s -> s.is(item), false, count, player.inventoryMenu.getCraftSlots()));
        return true;
    }

    /**
     * Retira todas las piezas unidas a {@code start}, también en diagonal, y las devuelve salvo en creativo.
     * O(piezas).
     *
     * @return cuántas retiró
     */
    public static int dismantle(ServerLevel level, ServerPlayer player, BlockPos start) {
        Set<BlockPos> found = new LinkedHashSet<>(Set.of(start));
        Queue<BlockPos> pending = new ArrayDeque<>(found);
        while (!pending.isEmpty()) {
            for (BlockPos near : around(pending.remove())) {
                if (found.size() < MAX_DISMANTLED && level.isLoaded(near) && StagePieces.isPiece(level.getBlockState(near))
                        && player.mayInteract(level, near) && found.add(near.immutable())) {
                    pending.add(near.immutable());
                }
            }
        }
        Map<Item, Integer> recovered = new LinkedHashMap<>();
        for (BlockPos pos : found) {
            recovered.merge(level.getBlockState(pos).getBlock().asItem(), 1, Integer::sum);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        if (!player.hasInfiniteMaterials()) {
            recovered.forEach((item, count) -> give(player, item, count));
        }
        level.playSound(null, start, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 0.8F);
        return found.size();
    }

    private static Iterable<BlockPos> around(BlockPos pos) {
        return BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1));
    }

    private static void give(ServerPlayer player, Item item, int count) {
        int stackSize = new ItemStack(item).getMaxStackSize();
        for (int left = count; left > 0; left -= stackSize) {
            ItemStack stack = new ItemStack(item, Math.min(left, stackSize));
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false, Prediction.SERVER_ONLY);
            }
        }
    }
}

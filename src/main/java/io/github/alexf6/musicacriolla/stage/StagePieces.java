package io.github.alexf6.musicacriolla.stage;

import io.github.alexf6.musicacriolla.block.ArchBlock;
import io.github.alexf6.musicacriolla.block.ModBlocks;
import io.github.alexf6.musicacriolla.block.MovingHeadBlock;
import io.github.alexf6.musicacriolla.logic.StagePlan.Piece;
import io.github.alexf6.musicacriolla.logic.StagePlan.Spot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/** Traduce el plano a bloques y posiciones del mundo. */
public final class StagePieces {

    private static final DyeColor[] BEAM_COLORS = {DyeColor.CYAN, DyeColor.YELLOW, DyeColor.BLUE, DyeColor.MAGENTA, DyeColor.LIME};

    /** Todo lo que puede formar parte de una tarima. */
    private static final Set<Block> ALL = Set.of(
            ModBlocks.PICO, ModBlocks.BAFLE_BAJOS, ModBlocks.BAFLE_MEDIOS, ModBlocks.LUCES_PICO, ModBlocks.TARIMA, ModBlocks.CERCHA,
            ModBlocks.ARCO_CERCHA, ModBlocks.LONA_TARIMA, ModBlocks.CABEZA_MOVIL, ModBlocks.PANTALLA_LED, ModBlocks.PENDON, ModBlocks.CONSOLA_DJ);

    private StagePieces() {
    }

    public static boolean isPiece(BlockState state) {
        return ALL.contains(state.getBlock());
    }

    /** @param front hacia dónde mira la tarima, es decir, dónde está el público */
    public static BlockPos place(BlockPos origin, Direction front, Spot spot) {
        return origin.relative(front.getCounterClockWise(), spot.x()).above(spot.y()).relative(front.getOpposite(), spot.z());
    }

    public static BlockState stateOf(Piece piece, Direction front) {
        return switch (piece.kind()) {
            case BASS -> facing(ModBlocks.BAFLE_BAJOS, front);
            case HORN -> facing(ModBlocks.BAFLE_MEDIOS, front);
            case PICO -> facing(ModBlocks.PICO, front);
            case LIGHTS -> facing(ModBlocks.LUCES_PICO, front);
            case SCREEN -> facing(ModBlocks.PANTALLA_LED, front);
            case BANNER -> facing(ModBlocks.PENDON, front);
            case CONSOLE -> facing(ModBlocks.CONSOLA_DJ, front);
            case DECK -> ModBlocks.TARIMA.defaultBlockState();
            case TRUSS_UP -> truss(Direction.Axis.Y);
            case TRUSS_ACROSS -> truss(front.getClockWise().getAxis());
            case TRUSS_DEEP -> truss(front.getAxis());
            case ARCH -> arch(ModBlocks.ARCO_CERCHA, piece.variant(), front);
            case CANOPY -> arch(ModBlocks.LONA_TARIMA, piece.variant(), front);
            case HEAD_UP -> head(piece.variant(), false);
            case HEAD_DOWN -> head(piece.variant(), true);
        };
    }

    private static BlockState facing(Block block, Direction front) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, front);
    }

    private static BlockState truss(Direction.Axis axis) {
        return ModBlocks.CERCHA.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    /** El tramo baja hacia la derecha: el lado izquierdo es el mismo, visto desde atrás. */
    private static BlockState arch(Block block, int column, Direction front) {
        return facing(block, column < 0 ? front.getOpposite() : front).setValue(ArchBlock.CURVE, Math.abs(column));
    }

    private static BlockState head(int color, boolean hanging) {
        return ModBlocks.CABEZA_MOVIL.defaultBlockState()
                .setValue(MovingHeadBlock.COLOR, BEAM_COLORS[color % BEAM_COLORS.length]).setValue(MovingHeadBlock.HANGING, hanging);
    }
}

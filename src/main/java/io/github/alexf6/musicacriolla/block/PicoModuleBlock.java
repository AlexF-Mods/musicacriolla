package io.github.alexf6.musicacriolla.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** Pieza que amplía un picó al tocarlo, directamente o a través de otras. La enciende y apaga el propio picó. */
public class PicoModuleBlock extends HorizontalDirectionalBlock {

    public static final BooleanProperty PLAYING = PicoBlock.PLAYING;

    private static final int NOTE_CHANCE = 24;

    private final int rangeBonus;

    /** @param rangeBonus bloques que suma al alcance del picó */
    public PicoModuleBlock(int rangeBonus, BlockBehaviour.Properties properties) {
        super(properties);
        this.rangeBonus = rangeBonus;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PLAYING, false));
    }

    public int rangeBonus() {
        return rangeBonus;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PLAYING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(PLAYING) && random.nextInt(NOTE_CHANCE) == 0) {
            Direction front = state.getValue(FACING);
            level.addParticle(ParticleTypes.NOTE,
                    pos.getX() + 0.5 + front.getStepX() * 0.7, pos.getY() + random.nextDouble(),
                    pos.getZ() + 0.5 + front.getStepZ() * 0.7, random.nextInt(24) / 24.0, 0.0, 0.0);
        }
    }

    /** Los aldeanos y animales lo rodean: sin esto, un bloque que no es un cubo completo cuenta como paso libre. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}

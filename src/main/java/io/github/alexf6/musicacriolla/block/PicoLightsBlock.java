package io.github.alexf6.musicacriolla.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Barra de luces para poner encima del picó. No suma alcance; ilumina mientras suena la música. */
public class PicoLightsBlock extends PicoModuleBlock {

    private static final VoxelShape ALONG_X = Block.box(0.0, 0.0, 4.0, 16.0, 8.0, 12.0);
    private static final VoxelShape ALONG_Z = Block.box(4.0, 0.0, 0.0, 12.0, 8.0, 16.0);

    public PicoLightsBlock(BlockBehaviour.Properties properties) {
        super(0, properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? ALONG_X : ALONG_Z;
    }
}

package io.github.alexf6.musicacriolla.block;

import io.github.alexf6.musicacriolla.logic.ArchCurve;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Tramo del techo curvo. {@code CURVE} es la columna del arco: 0 en el centro y más inclinada hacia los lados.
 * Baja hacia la derecha de quien lo mira de frente. Con la mano vacía se cambia de tramo.
 */
public class ArchBlock extends HorizontalDirectionalBlock {

    public static final IntegerProperty CURVE = IntegerProperty.create("curve", 0, ArchCurve.MAX);

    private static final double MIN_THICKNESS = 4.0;
    private static final VoxelShape[] SHAPES = Block.boxes(ArchCurve.MAX, curve -> {
        double low = Math.min(16.0 - MIN_THICKNESS, ArchCurve.lowInBlock(curve) * 16.0);
        return Block.box(0.0, low, 0.0, 16.0, Math.clamp(ArchCurve.highInBlock(curve) * 16.0, low + MIN_THICKNESS, 16.0), 16.0);
    });

    public ArchBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CURVE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CURVE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.mayBuild() || !player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.cycle(CURVE), Block.UPDATE_ALL);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(CURVE)];
    }

    /** Los aldeanos y animales lo rodean: sin esto, un bloque que no es un cubo completo cuenta como paso libre. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}

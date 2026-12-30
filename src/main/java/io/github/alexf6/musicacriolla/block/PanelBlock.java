package io.github.alexf6.musicacriolla.block;

import io.github.alexf6.musicacriolla.block.entity.PanelBlockEntity;
import io.github.alexf6.musicacriolla.logic.ModuleNetwork;
import io.github.alexf6.musicacriolla.logic.ModuleNetwork.Cell;
import io.github.alexf6.musicacriolla.logic.PanelLayout;
import io.github.alexf6.musicacriolla.logic.PanelLayout.Rect;
import io.github.alexf6.musicacriolla.logic.PanelLayout.Spot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Panel con letrero: pantalla LED o pendón. Los contiguos que miran al mismo lado muestran una sola imagen.
 * El letrero sale del nombre del ítem, o de una etiqueta con nombre usada sobre él.
 */
public class PanelBlock extends FacingEntityBlock {

    /** Paneles que se recorren como mucho al colocar o quitar uno. */
    private static final int MAX_GROUP = 512;
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Block.box(0.0, 0.0, 10.0, 16.0, 16.0, 16.0));

    public PanelBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PanelBlockEntity(pos, state);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (level instanceof ServerLevel serverLevel && !oldState.is(this)) {
            regroup(serverLevel, pos, state.getValue(FACING), null);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (name != null && level instanceof ServerLevel serverLevel) {
            setTitle(serverLevel, pos, name.getString());
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (!stack.is(Items.NAME_TAG) || name == null || !player.mayBuild()) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (level instanceof ServerLevel serverLevel) {
            setTitle(serverLevel, pos, name.getString());
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Direction facing = state.getValue(FACING);
        for (Direction side : new Direction[]{Direction.UP, Direction.DOWN, facing.getClockWise(), facing.getCounterClockWise()}) {
            if (isPanel(level, pos.relative(side), facing)) {
                regroup(level, pos.relative(side), facing, null);
            }
        }
    }

    /** Pone el letrero en todo el grupo de {@code pos}. */
    public void setTitle(ServerLevel level, BlockPos pos, String title) {
        regroup(level, pos, level.getBlockState(pos).getValue(FACING), title);
    }

    /** @param title letrero nuevo, o {@code null} para conservar el que tenga el grupo */
    private void regroup(ServerLevel level, BlockPos start, Direction facing, @Nullable String title) {
        Map<Spot, PanelBlockEntity> group = new HashMap<>();
        Direction right = facing.getCounterClockWise();
        Set<Cell> cells = new HashSet<>(ModuleNetwork.find(toCell(start),
                cell -> along(toPos(cell), facing) == along(start, facing) && isPanel(level, toPos(cell), facing), MAX_GROUP));
        cells.add(toCell(start));
        String kept = title;
        for (Cell cell : cells) {
            if (level.getBlockEntity(toPos(cell)) instanceof PanelBlockEntity panel) {
                group.put(new Spot(along(toPos(cell), right), cell.y()), panel);
                kept = kept == null && !panel.title().isEmpty() ? panel.title() : kept;
            }
        }
        Map<Spot, Rect> origins = new HashMap<>();
        PanelLayout.split(group.keySet()).forEach(rect -> origins.put(rect.origin(), rect));
        for (Map.Entry<Spot, PanelBlockEntity> entry : group.entrySet()) {
            Rect rect = origins.get(entry.getKey());
            entry.getValue().update(rect == null ? 0 : rect.width(), rect == null ? 0 : rect.height(), kept == null ? "" : kept);
        }
    }

    private boolean isPanel(ServerLevel level, BlockPos pos, Direction facing) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        return state.is(this) && state.getValue(FACING) == facing;
    }


    private static int along(BlockPos pos, Direction direction) {
        return pos.getX() * direction.getStepX() + pos.getZ() * direction.getStepZ();
    }

    private static Cell toCell(BlockPos pos) {
        return new Cell(pos.getX(), pos.getY(), pos.getZ());
    }

    private static BlockPos toPos(Cell cell) {
        return new BlockPos(cell.x(), cell.y(), cell.z());
    }
}

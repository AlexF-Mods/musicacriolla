package io.github.alexf6.musicacriolla.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Bafle de bajos: cuatro en cuadrado, mirando al mismo lado, se unen en un parlante gigante. */
public class BassSpeakerBlock extends PicoModuleBlock {

    /** Parte del parlante gigante que muestra cada bloque, visto de frente. */
    public enum Part implements StringRepresentable {
        SINGLE("single", 0, 0),
        BOTTOM_LEFT("bottom_left", 0, 0),
        BOTTOM_RIGHT("bottom_right", 1, 0),
        TOP_LEFT("top_left", 0, 1),
        TOP_RIGHT("top_right", 1, 1);

        private static final Part[] QUARTERS = {BOTTOM_LEFT, BOTTOM_RIGHT, TOP_LEFT, TOP_RIGHT};

        private final String name;
        private final int right;
        private final int up;

        Part(String name, int right, int up) {
            this.name = name;
            this.right = right;
            this.up = up;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        /** Esquina inferior izquierda del cuadrado en el que {@code pos} ocuparía esta parte. */
        private BlockPos origin(BlockPos pos, Direction facing) {
            return pos.relative(rightOf(facing), -right).below(up);
        }

        private BlockPos at(BlockPos origin, Direction facing) {
            return origin.relative(rightOf(facing), right).above(up);
        }

        /** La derecha de quien mira el bloque de frente. */
        private static Direction rightOf(Direction facing) {
            return facing.getCounterClockWise();
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    public BassSpeakerBlock(int rangeBonus, BlockBehaviour.Properties properties) {
        super(rangeBonus, properties);
        this.registerDefaultState(this.defaultBlockState().setValue(PART, Part.SINGLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PART);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (level instanceof ServerLevel serverLevel && !oldState.is(this)) {
            join(serverLevel, pos);
        }
    }

    /** Al quitar un cuarto, los otros tres vuelven a ser bafles sueltos y prueban a unirse con sus vecinos. */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Part removed = state.getValue(PART);
        if (removed == Part.SINGLE || level.getBlockState(pos).is(this)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        BlockPos origin = removed.origin(pos, facing);
        for (Part part : Part.QUARTERS) {
            BlockPos other = part.at(origin, facing);
            BlockState otherState = level.getBlockState(other);
            if (part != removed && otherState.is(this) && otherState.getValue(PART) == part) {
                level.setBlock(other, otherState.setValue(PART, Part.SINGLE), Block.UPDATE_ALL);
            }
        }
        for (Part part : Part.QUARTERS) {
            if (part != removed) {
                join(level, part.at(origin, facing));
            }
        }
    }

    /** Une el bafle de {@code pos} con otros tres sueltos si forman un cuadrado. */
    private void join(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!isSingle(state)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        for (Part mine : Part.QUARTERS) {
            BlockPos origin = mine.origin(pos, facing);
            if (isFreeSquare(level, origin, facing)) {
                for (Part part : Part.QUARTERS) {
                    BlockPos quarter = part.at(origin, facing);
                    level.setBlock(quarter, level.getBlockState(quarter).setValue(PART, part), Block.UPDATE_ALL);
                }
                return;
            }
        }
    }

    private boolean isFreeSquare(ServerLevel level, BlockPos origin, Direction facing) {
        for (Part part : Part.QUARTERS) {
            BlockState state = level.getBlockState(part.at(origin, facing));
            if (!isSingle(state) || state.getValue(FACING) != facing) {
                return false;
            }
        }
        return true;
    }

    private boolean isSingle(BlockState state) {
        return state.is(this) && state.getValue(PART) == Part.SINGLE;
    }
}

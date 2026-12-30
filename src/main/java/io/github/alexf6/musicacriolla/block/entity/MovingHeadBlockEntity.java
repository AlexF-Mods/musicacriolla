package io.github.alexf6.musicacriolla.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** No guarda nada: existe para que el cliente pueda dibujar el haz. */
public class MovingHeadBlockEntity extends BlockEntity {

    public MovingHeadBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CABEZA_MOVIL, pos, state);
    }
}

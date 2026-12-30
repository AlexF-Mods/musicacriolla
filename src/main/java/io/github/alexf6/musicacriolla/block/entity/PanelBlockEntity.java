package io.github.alexf6.musicacriolla.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Letrero de un panel y, solo en la esquina inferior izquierda de cada imagen, su tamaño en bloques. */
public class PanelBlockEntity extends BlockEntity {

    /** Lo mismo que deja escribir el yunque. */
    private static final int MAX_TITLE = 50;

    private int width = 1;
    private int height = 1;
    private String title = "";

    public PanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PANEL, pos, state);
    }

    /** Ancho de la imagen, o 0 si la dibuja otro panel. */
    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** Vacío si nadie le ha puesto nombre. */
    public String title() {
        return title;
    }

    public void update(int newWidth, int newHeight, String newTitle) {
        String clean = StringUtil.truncateStringIfNecessary(StringUtil.filterText(newTitle), MAX_TITLE, false);
        if (width == newWidth && height == newHeight && title.equals(clean)) {
            return;
        }
        width = newWidth;
        height = newHeight;
        title = clean;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        width = input.getIntOr("Width", 1);
        height = input.getIntOr("Height", 1);
        title = input.getStringOr("Title", "");
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Width", width);
        output.putInt("Height", height);
        output.putString("Title", title);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }
}

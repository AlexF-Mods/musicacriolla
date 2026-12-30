package io.github.alexf6.musicacriolla.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.block.ModBlocks;
import io.github.alexf6.musicacriolla.block.PanelBlock;
import io.github.alexf6.musicacriolla.block.entity.PanelBlockEntity;
import io.github.alexf6.musicacriolla.logic.TitleLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Dibuja la imagen y el letrero de cada grupo de paneles, siempre a plena luz. */
public class PanelRenderer implements BlockEntityRenderer<PanelBlockEntity, PanelRenderer.State> {

    /** Dibujo de fondo: una tira vertical de fotogramas de {@code aspect} (ancho entre alto) cada uno. */
    private record Art(Identifier texture, int frames, double aspect, int titleColor, int outlineColor, boolean vertical) {
    }

    public static class State extends BlockEntityRenderState {
        private int width;
        private int height;
        private String title = "";
        private Direction facing = Direction.NORTH;
        private Art art = SCREEN;
        private int frame;
    }

    private static final Art SCREEN = new Art(MusicaCriollaMod.id("textures/stage/pantalla.png"), 8, 2.6, 0xFFFFE94A, 0xFFB01070, false);
    private static final Art BANNER = new Art(MusicaCriollaMod.id("textures/stage/pendon.png"), 1, 2.0 / 9.0, 0xFFFF7AC8, 0xFF2A0A5A, true);
    private static final Style TITLE_STYLE = Style.EMPTY.withBold(true).withItalic(true);

    private static final int FULL_LIGHT = 0xF000F0;
    private static final int FRAME_TICKS = 3;
    /** Cara delantera del panel, medida desde el fondo del bloque. */
    private static final double FRONT = 6.0 / 16.0;
    private static final double GAP = 0.01;
    /** Parte del panel que puede ocupar el letrero. */
    private static final double TITLE_FILL = 0.86;
    private static final int LINE_HEIGHT = 9;

    private final Font font;

    public PanelRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.font();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PanelBlockEntity panel, State state, float partialTicks, Vec3 camera, @Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(panel, state, partialTicks, camera, breaking);
        state.width = panel.width();
        state.height = panel.height();
        state.title = panel.title().isBlank() ? I18n.get("panel.musicacriolla.default_title") : panel.title();
        state.facing = panel.getBlockState().getValue(PanelBlock.FACING);
        state.art = panel.getBlockState().is(ModBlocks.PENDON) ? BANNER : SCREEN;
        state.frame = panel.getLevel() == null ? 0 : (int) (panel.getLevel().getGameTime() / FRAME_TICKS % state.art.frames);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.width == 0) {
            return;
        }
        pose.pushPose();
        // Origen en la esquina inferior izquierda del grupo, con +X a la derecha y +Z hacia quien mira.
        pose.translate(0.5, 0.0, 0.5);
        pose.rotateDegrees(Axis.YP, -state.facing.toYRot());
        pose.translate(-0.5, 0.0, FRONT - 0.5 + GAP);
        submitArt(state, pose, collector);
        pose.translate(state.width / 2.0, state.height / 2.0, GAP);
        submitTitle(state, pose, collector);
        pose.popPose();
    }

    /** Recorta el dibujo por el lado que sobra en vez de deformarlo; los pendones sí se estiran. */
    private static void submitArt(State state, PoseStack pose, SubmitNodeCollector collector) {
        Art art = state.art;
        double ratio = art.vertical ? 1.0 : (double) state.width / state.height / art.aspect;
        float cropU = (float) (ratio < 1.0 ? (1.0 - ratio) / 2.0 : 0.0);
        float cropV = (float) (ratio > 1.0 ? (1.0 - 1.0 / ratio) / 2.0 : 0.0);
        float top = (state.frame + cropV) / art.frames;
        float bottom = (state.frame + 1.0F - cropV) / art.frames;
        int width = state.width;
        int height = state.height;
        collector.submitCustomGeometry(pose, RenderTypes.text(art.texture), (matrix, buffer) -> {
            buffer.addVertex(matrix, 0, height, 0).setColor(-1).setUv(cropU, top).setLight(FULL_LIGHT);
            buffer.addVertex(matrix, 0, 0, 0).setColor(-1).setUv(cropU, bottom).setLight(FULL_LIGHT);
            buffer.addVertex(matrix, width, 0, 0).setColor(-1).setUv(1.0F - cropU, bottom).setLight(FULL_LIGHT);
            buffer.addVertex(matrix, width, height, 0).setColor(-1).setUv(1.0F - cropU, top).setLight(FULL_LIGHT);
        });
    }

    private void submitTitle(State state, PoseStack pose, SubmitNodeCollector collector) {
        boolean vertical = state.art.vertical;
        double along = (vertical ? state.height : state.width) * TITLE_FILL;
        double across = (vertical ? state.width : state.height) * TITLE_FILL;
        TitleLayout.Fit fit = TitleLayout.fit(state.title, along, across, LINE_HEIGHT, line -> font.width(styled(line)));
        if (vertical) {
            pose.rotateDegrees(Axis.ZP, -90.0F);
        }
        float scale = (float) fit.scale();
        pose.scale(scale, -scale, scale);
        float y = -fit.lines().size() * LINE_HEIGHT / 2.0F + 1.0F;
        for (String line : fit.lines()) {
            Component text = styled(line);
            collector.submitText(pose, -font.width(text) / 2.0F, y, text.getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET,
                    FULL_LIGHT, state.art.titleColor, 0, state.art.outlineColor);
            y += LINE_HEIGHT;
        }
    }

    private static Component styled(String line) {
        return Component.literal(line).withStyle(TITLE_STYLE);
    }

    /** La imagen sale del bloque de la esquina: se dibuja aunque esa esquina no esté en pantalla. */
    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }
}

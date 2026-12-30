package io.github.alexf6.musicacriolla.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.block.MovingHeadBlock;
import io.github.alexf6.musicacriolla.block.entity.MovingHeadBlockEntity;
import io.github.alexf6.musicacriolla.logic.BeamMotion;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/** Foco que gira y, encendido, su haz de luz: una franja que mira a la cámara y se desvanece a lo largo y hacia los lados. */
public class MovingHeadRenderer implements BlockEntityRenderer<MovingHeadBlockEntity, MovingHeadRenderer.State> {

    public static class State extends BlockEntityRenderState {
        private boolean lit;
        private int color;
        private Vec3 direction = new Vec3(0, 1, 0);
        private Vec3 toCamera = Vec3.ZERO;
    }

    private static final Identifier TEXTURE = MusicaCriollaMod.id("textures/stage/cabeza.png");
    private static final Identifier BEAM_TEXTURE = MusicaCriollaMod.id("textures/stage/haz.png");
    private static final int FULL_LIGHT = 0xF000F0;

    private static final double MUSIC_RANGE = 48.0;
    private static final float BEAM_LENGTH = 36.0F;
    private static final int BEAM_SEGMENTS = 8;
    private static final float BEAM_START_RADIUS = 0.16F;
    private static final float BEAM_END_RADIUS = 2.4F;
    private static final float BEAM_ALPHA = 0.9F;
    /** Cuánto blanco lleva el haz junto al foco. */
    private static final float BEAM_WHITE = 0.35F;
    /** Mitad del foco, en bloques. */
    private static final float HEAD = 0.25F;

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(MovingHeadBlockEntity head, State state, float partialTicks, Vec3 camera, @Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(head, state, partialTicks, camera, breaking);
        BlockState block = head.getBlockState();
        BlockPos pos = head.getBlockPos();
        Level level = head.getLevel();
        boolean hanging = block.getValue(MovingHeadBlock.HANGING);
        state.lit = level != null && (block.getValue(MovingHeadBlock.POWERED) || PicoSoundManager.isMusicNear(level, pos, MUSIC_RANGE));
        state.color = asLight(block.getValue(MovingHeadBlock.COLOR).getTextureDiffuseColor());
        state.toCamera = camera.subtract(Vec3.atCenterOf(pos));
        if (state.lit) {
            BeamMotion.Direction d = BeamMotion.at((double) level.getGameTime() + partialTicks, pos.getX(), pos.getZ(), hanging);
            state.direction = new Vec3(d.x(), d.y(), d.z());
        } else {
            state.direction = new Vec3(0, hanging ? -1 : 1, 0);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Vector3f direction = state.direction.toVector3f();
        int light = state.lightCoords;
        boolean lit = state.lit;
        int color = state.color;
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);

        pose.pushPose();
        pose.rotate(new Quaternionf().rotationTo(new Vector3f(0, 0, 1), direction));
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(TEXTURE), (matrix, buffer) -> head(matrix, buffer, light, lit, color));
        pose.popPose();

        if (lit) {
            Vec3 side = state.direction.cross(state.toCamera.subtract(state.direction.scale(BEAM_LENGTH / 3.0)));
            if (side.lengthSqr() > 1.0e-6) {
                Vector3f across = side.normalize().toVector3f();
                // Después de los letreros, y con un tipo que no escribe profundidad: así un haz no tapa lo que tiene detrás.
                collector.order(1).submitCustomGeometry(pose, RenderTypes.beaconBeam(BEAM_TEXTURE, true), (matrix, buffer) -> beam(matrix, buffer, direction, across, color));
            }
        }
        pose.popPose();
    }

    /** Mismo tono a plena intensidad: los tintes son pigmentos, y como luz se verían apagados. */
    private static int asLight(int color) {
        float peak = Math.max(1, Math.max(ARGB.red(color), Math.max(ARGB.green(color), ARGB.blue(color)))) / 255.0F;
        return ARGB.color((int) (ARGB.red(color) / peak), (int) (ARGB.green(color) / peak), (int) (ARGB.blue(color) / peak));
    }

    private static void beam(PoseStack.Pose pose, VertexConsumer buffer, Vector3f direction, Vector3f across, int color) {
        for (int i = 0; i < BEAM_SEGMENTS; i++) {
            float near = (float) i / BEAM_SEGMENTS;
            float far = (float) (i + 1) / BEAM_SEGMENTS;
            for (int half = -1; half <= 1; half += 2) {
                // El orden de los vértices cambia de una mitad a otra para que ambas den la cara a la cámara.
                float first = half < 0 ? near : far;
                float second = half < 0 ? far : near;
                beamVertex(pose, buffer, direction, across, first, 0, color);
                beamVertex(pose, buffer, direction, across, second, 0, color);
                beamVertex(pose, buffer, direction, across, second, half, color);
                beamVertex(pose, buffer, direction, across, first, half, color);
            }
        }
    }

    /** @param edge -1 y 1 en los bordes, donde el haz es transparente; 0 en el centro */
    private static void beamVertex(PoseStack.Pose pose, VertexConsumer buffer, Vector3f direction, Vector3f across, float t, int edge, int color) {
        float radius = (BEAM_START_RADIUS + (BEAM_END_RADIUS - BEAM_START_RADIUS) * t) * edge;
        float along = HEAD + BEAM_LENGTH * t;
        float alpha = edge == 0 ? BEAM_ALPHA * (float) Math.pow(1.0F - t, 1.3) : 0.0F;
        buffer.addVertex(pose, direction.x * along + across.x * radius, direction.y * along + across.y * radius, direction.z * along + across.z * radius)
                .setColor(ARGB.color((int) (alpha * 255.0F), ARGB.srgbLerp(BEAM_WHITE * (1.0F - t), color, -1)))
                .setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_LIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    /** Cubo con la lente en +Z. En la textura, la mitad izquierda es la carcasa y la derecha la lente. */
    private static void head(PoseStack.Pose pose, VertexConsumer buffer, int light, boolean lit, int color) {
        for (int face = 0; face < 6; face++) {
            boolean lens = face == 0;
            float u = lens ? 0.5F : 0.0F;
            int tint = lens ? 0xFF000000 | color : -1;
            int faceLight = lens && lit ? FULL_LIGHT : light;
            Quaternionf turn = switch (face) {
                case 0 -> new Quaternionf();
                case 1 -> new Quaternionf().rotationY((float) Math.PI);
                case 2 -> new Quaternionf().rotationY((float) Math.PI / 2.0F);
                case 3 -> new Quaternionf().rotationY((float) -Math.PI / 2.0F);
                case 4 -> new Quaternionf().rotationX((float) Math.PI / 2.0F);
                default -> new Quaternionf().rotationX((float) -Math.PI / 2.0F);
            };
            Vector3f normal = turn.transform(new Vector3f(0, 0, 1));
            for (int corner = 0; corner < 4; corner++) {
                boolean right = corner == 1 || corner == 2;
                boolean top = corner >= 2;
                Vector3f p = turn.transform(new Vector3f(right ? HEAD : -HEAD, top ? HEAD : -HEAD, HEAD));
                buffer.addVertex(pose, p.x, p.y, p.z).setColor(tint).setUv(u + (right ? 0.5F : 0.0F), top ? 0.0F : 1.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(faceLight).setNormal(pose, normal.x, normal.y, normal.z);
            }
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }
}

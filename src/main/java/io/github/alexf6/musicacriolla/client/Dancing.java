package io.github.alexf6.musicacriolla.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.alexf6.musicacriolla.MusicaCriollaConfig;
import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.logic.DanceMotion;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;

/**
 * Los aldeanos y comerciantes bailan cerca de un picó o de una banda de jugadores. Es solo dibujo: no cambia lo que hacen, ni gasta red ni servidor.
 */
public final class Dancing {

    /** Quiénes bailan. Un datapack puede añadir más. */
    private static final TagKey<EntityType<?>> DANCERS = TagKey.create(Registries.ENTITY_TYPE, MusicaCriollaMod.id("dancers"));
    /** Distancia al picó, en bloques. */
    private static final double RANGE = 12.0;
    /** Velocidad de la animación de caminar a partir de la cual deja de bailar. */
    private static final float WALKING = 0.4F;

    private static final RenderStateDataKey<DanceMotion.Step> STEP = RenderStateDataKey.create(() -> "musicacriolla dance step");

    private Dancing() {
    }

    /** Calcula el paso de este fotograma. O(picós y bandas sonando), y solo para quienes bailan. */
    public static void extract(LivingEntity entity, LivingEntityRenderState state, float partialTick) {
        DanceMotion.Step step = null;
        if ((PicoSoundManager.isAnyActive() || BandManager.isAnyActive()) && entity.getType().builtInRegistryHolder().is(DANCERS) && canDance(entity)
                && MusicaCriollaConfig.get().enableDancing()) {
            float energy = 1.0F - Math.min(1.0F, state.walkAnimationSpeed / WALKING);
            Double beats = energy > 0.0F ? beatsNear(entity, partialTick) : null;
            if (beats != null) {
                step = DanceMotion.at(beats, entity.getId(), energy);
            }
        }
        state.setData(STEP, step);
    }

    /** Manda el picó; sin él, la banda de jugadores. */
    private static Double beatsNear(LivingEntity entity, float partialTick) {
        Double beats = PicoSoundManager.beatsNear(entity.level(), entity.blockPosition(), RANGE, partialTick);
        return beats != null ? beats : BandManager.beatsNear(entity.level(), entity.blockPosition(), RANGE, partialTick);
    }

    private static boolean canDance(LivingEntity entity) {
        return entity.isAlive() && entity.hasPose(Pose.STANDING) && !entity.isPassenger() && !entity.isInWater() && entity.hurtTime == 0;
    }

    /** Aplica el paso con el cuerpo ya girado hacia donde mira. */
    public static void apply(LivingEntityRenderState state, PoseStack pose) {
        DanceMotion.Step step = state.getData(STEP);
        if (step != null) {
            pose.translate(0.0F, step.lift(), 0.0F);
            pose.rotate(Axis.YP.rotationDegrees(step.twist()));
            pose.rotate(Axis.ZP.rotationDegrees(step.sway()));
        }
    }
}

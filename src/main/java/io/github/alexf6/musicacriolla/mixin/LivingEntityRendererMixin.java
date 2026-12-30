package io.github.alexf6.musicacriolla.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.alexf6.musicacriolla.client.Dancing;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Añade el baile al dibujo de los seres vivos. Fabric no tiene un evento para mover el cuerpo entero. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;"
            + "Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void musicacriolla$extractDance(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
        Dancing.extract(entity, state, partialTick);
    }

    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("TAIL"))
    private void musicacriolla$applyDance(LivingEntityRenderState state, PoseStack pose, float bodyRot, float scale, CallbackInfo ci) {
        Dancing.apply(state, pose);
    }
}

package com.av.axonbodycam.mixin;

import com.av.axonbodycam.OverlayConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class BodycamArmsMixin {
    @Shadow
    private void renderArm(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, Arm arm) {
        throw new AssertionError();
    }

    @Inject(
            method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at = @At("TAIL")
    )
    private void axonbodycam$renderSecondArm(float tickProgress, MatrixStack matrices,
                                              OrderedRenderCommandQueue queue,
                                              ClientPlayerEntity player, int light,
                                              CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!OverlayConfig.isBodycamMode()
                || player != client.player
                || !player.getOffHandStack().isEmpty()) {
            return;
        }

        Arm offHandArm = player.getMainArm().getOpposite();
        matrices.push();
        renderArm(matrices, queue, light, offHandArm);
        matrices.pop();
    }
}

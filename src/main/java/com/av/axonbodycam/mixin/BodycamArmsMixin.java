package com.av.axonbodycam.mixin;

import com.av.axonbodycam.OverlayConfig;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.ClientPlayerEntity;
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

    @Inject(method = "renderItem", at = @At("TAIL"))
    private void axonbodycam$renderSecondArm(float tickProgress, MatrixStack matrices,
                                              OrderedRenderCommandQueue queue,
                                              ClientPlayerEntity player, int light,
                                              CallbackInfo ci) {
        if (!OverlayConfig.isBodycamMode() || player != net.minecraft.client.MinecraftClient.getInstance().player) {
            return;
        }

        // Vanilla renders the active first-person arm and held item. Render the
        // opposite skin arm through Minecraft's own arm renderer.
        Arm otherArm = player.getMainArm().getOpposite();
        matrices.push();
        renderArm(matrices, queue, light, otherArm);
        matrices.pop();
    }
}

package com.av.axonbodycam.mixin;

import com.av.axonbodycam.OverlayConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setPos(Vec3d pos);

    @Shadow
    public abstract Vec3d getCameraPos();

    @Inject(method = "update", at = @At("TAIL"))
    private void axonbodycam$moveCameraToChest(World area, Entity focusedEntity, boolean thirdPerson,
                                                boolean inverseView, float tickProgress, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!thirdPerson
                && focusedEntity instanceof ClientPlayerEntity
                && focusedEntity == client.player
                && OverlayConfig.isBodycamMode()) {
            setPos(getCameraPos().subtract(0.0, 0.55, 0.0));
        }
    }
}
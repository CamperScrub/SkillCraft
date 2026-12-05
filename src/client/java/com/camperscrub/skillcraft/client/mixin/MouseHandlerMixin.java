package com.camperscrub.skillcraft.client.mixin;

import com.camperscrub.skillcraft.client.UltimineClient;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While the Ultimine key is held, the scroll wheel changes the shape instead of the hotbar slot. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void skillcraft$scrollChangesShape(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (UltimineClient.onScroll(yOffset)) {
            ci.cancel();
        }
    }
}

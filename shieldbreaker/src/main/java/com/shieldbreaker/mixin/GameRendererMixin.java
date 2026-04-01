package com.shieldbreaker.mixin;

import com.shieldbreaker.ShieldBreakerHandler;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks into MinecraftClient.tick() so our handler runs once per game tick.
 */
@Mixin(MinecraftClient.class)
public class GameRendererMixin {

    @Inject(at = @At("HEAD"), method = "tick")
    private void onTick(CallbackInfo info) {
        ShieldBreakerHandler.onClientTick((MinecraftClient)(Object)this);
    }
}

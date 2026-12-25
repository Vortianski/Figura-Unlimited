package xox.labvorty.figura_unlimited.neoforge.mixins.client;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xox.labvorty.figura_unlimited.neoforge.client.AvatarProfiler;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(
            method = "tick",
            at = @At("HEAD")
    )
    private void figura_unlimited$resetTimers(CallbackInfo ci) {
        AvatarProfiler.figura_unlimited$closeTimers();
    }
}

package xox.labvorty.figura_unlimited.fabric.mixins.client;

import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xox.labvorty.figura_unlimited.fabric.mixin_helpers.AvatarAccessor;

@Mixin(value = Avatar.class, remap = false)
public class AvatarMixin implements AvatarAccessor {
    @Unique
    private long figura_unlimited$nanos;
    @Unique
    private long figura_unlimited$oldNanos;
    @Unique
    private long figura_unlimited$nanosPerSecond;

    @Inject(
            method = "tick",
            at = @At("HEAD")
    )
    private void figura_unlimited$updateNanos(CallbackInfo ci) {
        if (FiguraMod.ticks % 20 == 0) {
            figura_unlimited$nanosPerSecond = (figura_unlimited$nanosPerSecond + figura_unlimited$nanos - figura_unlimited$oldNanos) / 2;
            figura_unlimited$oldNanos = figura_unlimited$nanos;
        }
    }

    @Override
    public void figura_unlimited$pushNanos(long nanos) {
        figura_unlimited$nanos += nanos;
    }

    @Override
    public long figura_unlimited$grabNanos() {
        return figura_unlimited$nanosPerSecond;
    }
}

package xox.labvorty.figura_unlimited.neoforge.mixins.client;

import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.figura_unlimited.neoforge.client.AvatarProfiler;
import xox.labvorty.figura_unlimited.neoforge.mixin_helpers.AvatarAccessor;

import java.util.Arrays;

@Mixin(FiguraMod.class)
public class FiguraModMixin {
    @Inject(
            method = "pushProfiler(Ljava/lang/String;)V",
            at = @At("RETURN")
    )
    private static void figuraUnlimited$pushProfiler(
            String name,
            CallbackInfo ci
    ) {
        AvatarProfiler.figura_unlimited$timed(null);
    }

    @Inject(
            method = "pushProfiler(Lorg/figuramc/figura/avatar/Avatar;)V",
            at = @At("RETURN")
    )
    private static void figuraUnlimited$pushAvatarProfiler(
            Avatar avatar,
            CallbackInfo ci
    ) {
        AvatarProfiler.figura_unlimited$timed(avatar);
    }

    @Inject(
            method = "popPushProfiler(Ljava/lang/String;)V",
            at = @At("RETURN")
    )
    private static void figuraUnlimited$popPushProfiler(
            String name,
            CallbackInfo ci
    ) {
        AvatarProfiler.figura_unlimited$untimed();
        AvatarProfiler.figura_unlimited$timed(null);
    }

    @Inject(
            method = "popProfiler()V",
            at = @At("RETURN")
    )
    private static void figuraUnlimited$popProfiler(
            CallbackInfo ci
    ) {
        AvatarProfiler.figura_unlimited$untimed();
    }

    @Inject(
            method = "popProfiler(I)V",
            at = @At("RETURN")
    )
    private static void figuraUnlimited$popProfilers(
            int times,
            CallbackInfo ci
    ) {
        for (int i = 0; i < times; i++) {
            AvatarProfiler.figura_unlimited$untimed();
        }
    }

    @Inject(
            method = "popReturnProfiler(Ljava/lang/Object;)Ljava/lang/Object;",
            at = @At("RETURN")
    )
    private static void figuraUnlimited$popReturnProfiler(
            Object value,
            CallbackInfoReturnable<Object> cir
    ) {
        AvatarProfiler.figura_unlimited$untimed();
    }
}

package xox.labvorty.figura_unlimited.fabric.mixins.client;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.figuramc.figura.gui.widgets.StatusWidget;
import org.figuramc.figura.utils.ui.UIHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;
import xox.labvorty.figura_unlimited.data.figura.FormattingUtilities;

@Mixin(value = StatusWidget.class, remap = false)
public abstract class StatusWidgetMixin {
    @Unique
    private boolean figura_unlimited$isCustomBackend(int type) {
        return type == 3 && ((Object) this).getClass() == StatusWidget.class && ClientConnection.isActive();
    }

    @Inject(method = "getStatusIcon(I)Lnet/minecraft/network/chat/MutableComponent;", at = @At("HEAD"), cancellable = true, require = 1)
    private void figura_unlimited$getStatusIcon(int type, CallbackInfoReturnable<MutableComponent> cir) {
        if (!figura_unlimited$isCustomBackend(type)) return;

        cir.setReturnValue(Component.literal(String.valueOf(StatusWidget.STATUS_INDICATORS.charAt(3))).setStyle(Style.EMPTY.withFont(UIHelper.UI_FONT)));
    }

    @Inject(method = "getTooltipFor(I)Lnet/minecraft/network/chat/Component;", at = @At("HEAD"), cancellable = true, require = 1)
    private void figura_unlimited$getTooltipFor(int type, CallbackInfoReturnable<Component> cir) {
        if (!figura_unlimited$isCustomBackend(type)) return;

        cir.setReturnValue(
                Component.translatable("figura_unlimited.status.backend")
                        .withStyle(ChatFormatting.GREEN)
                        .append("\n")
                        .append(Component.translatable("figura_unlimited.status.backend.connected"))
                        .append("\n\n")
                        .append(Component.translatable("figura_unlimited.status.backend.description").withStyle(ChatFormatting.GRAY))
                        .append("\n")
                        .append(Component.translatable("figura_unlimited.status.backend.size_limit", FormattingUtilities.formatSize(ClientConnection.getMaxAvatarSize())).withStyle(ChatFormatting.GRAY))
                        .append("\n")
                        .append(Component.translatable("figura_unlimited.status.backend.upload_cooldown", FormattingUtilities.formatDuration(ClientConnection.getUploadCooldownMs())).withStyle(ChatFormatting.GRAY))
        );
    }
}

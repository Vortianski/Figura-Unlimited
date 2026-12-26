package xox.labvorty.figura_unlimited.fabric.mixins.client;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.gui.screens.WardrobeScreen;
import org.figuramc.figura.gui.widgets.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDeletion;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;
import xox.labvorty.figura_unlimited.fabric.client.ServerAvatarClient;

import java.util.Locale;

@Mixin(value = WardrobeScreen.class, remap = false)
public abstract class WardrobeScreenMixin {
    @Shadow private Button upload;
    @Shadow private Button delete;
    @Unique private Component figura_unlimited$uploadTooltip;
    @Unique private Component figura_unlimited$deleteTooltip;
    @Unique private boolean figura_unlimited$modified;

    @Inject(method = {"init()V", "method_25426()V"}, at = @At("TAIL"))
    private void figura_unlimited$init(CallbackInfo ci) {
        figura_unlimited$uploadTooltip = upload.tooltip();
        figura_unlimited$deleteTooltip = delete.tooltip();
        figura_unlimited$modified = false;
        ButtonAccessor uploadAccess = (ButtonAccessor)(Object)upload;
        Button.OnPress originalUpload = uploadAccess.figura_unlimited$getOnPress();
        uploadAccess.figura_unlimited$setOnPress(button -> {
            if (!ClientConnection.isActive()) { originalUpload.onPress(button); return; }
            Avatar avatar = figura_unlimited$getAvatar();
            if (figura_unlimited$uploadReason(avatar) == null) ClientAvatarSync.uploadAvatar(avatar.nbt);
            figura_unlimited$update();
        });

        ButtonAccessor deleteAccess = (ButtonAccessor)(Object)delete;
        Button.OnPress originalDelete = deleteAccess.figura_unlimited$getOnPress();
        deleteAccess.figura_unlimited$setOnPress(button -> {
            if (!ClientConnection.isActive()) { originalDelete.onPress(button); return; }
            if (figura_unlimited$deleteReason() == null) ClientAvatarDeletion.request();
            figura_unlimited$update();
        });
        figura_unlimited$installReloadAction();
        figura_unlimited$update();
    }
    @Unique
    private void figura_unlimited$installReloadAction() {
        for (var widget : ((WardrobeScreen)(Object)this).children()) {
            if (!(widget instanceof Button reload) || reload.tooltip() == null
                    || !(reload.tooltip().getContents() instanceof TranslatableContents text)
                    || !(FiguraMod.MOD_ID + ".gui.wardrobe.reload.tooltip").equals(text.getKey())
            ) continue;
            ButtonAccessor access = (ButtonAccessor)(Object)reload;
            Button.OnPress originalAction = access.figura_unlimited$getOnPress();
            access.figura_unlimited$setOnPress(button -> {
                if (!ClientConnection.isActive()) {
                    originalAction.onPress(button);
                    return;
                }
                ServerAvatarClient.reloadOwnAvatar();
                figura_unlimited$update();
            });

            return;
        }

        FiguraUnlimitedMod.LOGGER.warn("Could not find the Figura wardrobe Reload button");
    }

    @Inject(method = {"tick()V", "method_25393()V"}, at = @At("TAIL"))
    private void figura_unlimited$tick(CallbackInfo ci) {
        figura_unlimited$update();
    }

    @Unique
    private Avatar figura_unlimited$getAvatar() {
        return AvatarManager.getLoadedAvatar(FiguraMod.getLocalPlayerUUID());
    }

    @Unique
    private void figura_unlimited$update() {
        if (!ClientConnection.isActive()) {
            if (figura_unlimited$modified) { upload.setTooltip(figura_unlimited$uploadTooltip); delete.setTooltip(figura_unlimited$deleteTooltip); figura_unlimited$modified = false; }
            return;
        }

        figura_unlimited$modified = true;
        figura_unlimited$configure(upload, "figura_unlimited.wardrobe.upload", figura_unlimited$uploadReason(figura_unlimited$getAvatar()));
        figura_unlimited$configure(delete, "figura_unlimited.wardrobe.delete", figura_unlimited$deleteReason());
    }

    @Unique
    private void figura_unlimited$configure(Button button, String key, Component reason) {
        button.setActive(reason == null);
        MutableComponent tooltip = Component.translatable(key);
        if (reason != null) tooltip.append("\n").append(reason.copy().withStyle(ChatFormatting.RED));
        button.setTooltip(tooltip);
    }

    @Unique
    private Component figura_unlimited$busyReason() {
        if (AvatarManager.panic) return Component.translatable("figura_unlimited.wardrobe.upload.panic");
        if (ClientAvatarSync.isUploading()) {
            int progress = ClientAvatarSync.getUploadProgress();
            if (progress >= 0 && progress <= 100)
                return Component.translatable("figura_unlimited.wardrobe.upload.uploading").append(" (" + progress + "%)");
            return Component.translatable("figura_unlimited.wardrobe.upload.uploading");
        }

        if (ClientAvatarDeletion.isPending()) return Component.translatable("figura_unlimited.wardrobe.delete.pending");
        long cooldown = ClientAvatarSync.getRemainingCooldown();
        if (cooldown > 0) return Component.translatable("figura_unlimited.wardrobe.upload.cooldown", String.format(Locale.ROOT, "%.1f", Math.ceil(cooldown / 100.0) / 10.0));

        return null;
    }

    @Unique
    private Component figura_unlimited$uploadReason(Avatar avatar) {
        Component busy = figura_unlimited$busyReason(); if (busy != null) return busy;
        if (!ClientAvatarSync.canUpload()) return Component.translatable("figura_unlimited.wardrobe.upload.unavailable");
        if (avatar == null) return Component.translatable("figura_unlimited.wardrobe.upload.no_avatar");
        if (!avatar.loaded) return Component.translatable("figura_unlimited.wardrobe.upload.loading");
        if (avatar.nbt == null) return Component.translatable("figura_unlimited.wardrobe.upload.no_avatar");
        if (avatar.fileSize > Math.min(ClientConnection.getMaxAvatarSize(), FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE)) return Component.translatable("figura_unlimited.wardrobe.upload.too_large", String.format(Locale.ROOT, "%.2f", avatar.fileSize / 1024.0), String.format(Locale.ROOT, "%.2f", Math.min(ClientConnection.getMaxAvatarSize(), FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE) / 1024.0));

        return null;
    }

    @Unique
    private Component figura_unlimited$deleteReason() {
        Component busy = figura_unlimited$busyReason(); if (busy != null) return busy;
        if (!ClientAvatarDeletion.canDelete()) return Component.translatable("figura_unlimited.wardrobe.upload.unavailable");
        if (!ServerAvatarClient.isOwnStatusKnown()) return Component.translatable("figura_unlimited.wardrobe.delete.checking");
        if (!ServerAvatarClient.hasOwnAvatar()) return Component.translatable("figura_unlimited.wardrobe.delete.none");

        return null;
    }
}

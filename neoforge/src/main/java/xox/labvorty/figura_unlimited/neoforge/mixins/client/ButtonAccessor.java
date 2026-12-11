package xox.labvorty.figura_unlimited.neoforge.mixins.client;

import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Button.class)
public interface ButtonAccessor {
    @Accessor("onPress")
    Button.OnPress figura_unlimited$getOnPress();

    @Mutable
    @Accessor("onPress")
    void figura_unlimited$setOnPress(Button.OnPress onPress);
}
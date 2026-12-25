package network.vonix.potatohotbarguard.mixin;

import com.nine.reimaginingpotatoes.init.DataComponentRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * Null-safe replacement for Poisonous Potato Update's
 * {@code com.nine.reimaginingpotatoes.mixin.client.GuiMixin} (disabled via the shadowed
 * {@code reimaginingpotatoes.mixins.json}). Keeps the HOVERED component refresh working on the
 * hotbar while returning early when the camera entity is not a player.
 */
@Mixin(value = Gui.class, remap = false)
public abstract class ClientGuiMixin {

    @Shadow(remap = false)
    @Nullable
    protected abstract Player getCameraPlayer();

    @Inject(method = "renderItemHotbar", at = @At("TAIL"), remap = false)
    private void potatohotbarguard$refreshHovered(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Player player = this.getCameraPlayer();
        if (player == null) {
            return;
        }
        int selected = player.getInventory().selected;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().items.get(slot);
            if (stack.has(DataComponentRegistry.HOVERED.get())) {
                stack.set(DataComponentRegistry.HOVERED.get(), selected == slot);
            }
        }
    }
}

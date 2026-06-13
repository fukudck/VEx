package me.fukudck.vex.mixin;

import me.fukudck.vex.VEx;
import me.fukudck.vex.registries.VExItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentMenu.class)
public class EnchantmentMenuMixin {

    @Inject(method = "clickMenuButton", at = @At(value = "RETURN", ordinal = 2))
    private void onEnchantConfirm(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;
        if (id != 2) return;
        // 3% chance
        if (player.getRandom().nextFloat() > 0.03f) return;
        // Cho item vào inventory hoặc drop ra world
        ItemStack eye = new ItemStack(VExItems.SPELLBOUND_EYE);
        if (!player.getInventory().add(eye)) {
            player.drop(eye, false);
        }
    }
}

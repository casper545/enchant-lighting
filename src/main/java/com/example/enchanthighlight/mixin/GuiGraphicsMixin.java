package com.example.enchanthighlight.mixin;

import com.example.enchanthighlight.EnchantHighlightConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Whenever an item icon is drawn anywhere (inventory, chests, villager
 * trades, anvils, etc), check if it's an enchanted book carrying one of the
 * enchantments the config turned on, and if so tint its icon orange.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {

    private static final int ORANGE_OVERLAY = 0x80FF8800;

    @Inject(
        method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
        at = @At("TAIL"))
    private void enchanthighlight$highlight(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        if (EnchantHighlightConfig.ENABLED.isEmpty()) return;
        if (stack.isEmpty() || !stack.is(Items.ENCHANTED_BOOK)) return;

        ItemEnchantments stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
        if (stored == null || stored.isEmpty()) return;

        boolean match = false;
        for (Holder<Enchantment> holder : stored.keySet()) {
            ResourceLocation id = holder.unwrapKey().map(ResourceKey::location).orElse(null);
            if (id != null && EnchantHighlightConfig.ENABLED.contains(id)) {
                match = true;
                break;
            }
        }
        if (!match) return;

        GuiGraphics self = (GuiGraphics) (Object) this;
        self.fill(x, y, x + 16, y + 16, ORANGE_OVERLAY);
    }
}

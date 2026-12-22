package com.lamplighter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RustedPickaxeItem extends PickaxeItem {
    public RustedPickaxeItem(Properties properties) {
        super(Tiers.IRON, 5, -2.9F, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.lamplighter.rusted_pickaxe.tooltip").withStyle(ChatFormatting.DARK_RED));
    }
}

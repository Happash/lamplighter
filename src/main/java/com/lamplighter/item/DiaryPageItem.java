package com.lamplighter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DiaryPageItem extends Item {
    private final int pageNumber;

    public DiaryPageItem(int pageNumber, Properties properties) {
        super(properties);
        this.pageNumber = pageNumber;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            player.displayClientMessage(
                    Component.translatable("lore.lamplighter.page." + pageNumber)
                            .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                    false);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("lore.lamplighter.page.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}

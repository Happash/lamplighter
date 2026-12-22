package com.lamplighter.item;

import com.lamplighter.entity.LamplighterEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

public class RustyCompassItem extends Item {
    public RustyCompassItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            List<LamplighterEntity> nearby = level.getEntitiesOfClass(LamplighterEntity.class, player.getBoundingBox().inflate(48.0D));
            if (nearby.isEmpty()) {
                player.displayClientMessage(Component.translatable("item.lamplighter.rusty_compass.safe").withStyle(ChatFormatting.GRAY), true);
            } else {
                LamplighterEntity closest = nearby.stream().min(Comparator.comparingDouble(player::distanceTo)).get();
                int dist = (int) player.distanceTo(closest);
                player.displayClientMessage(Component.translatable("item.lamplighter.rusty_compass.near", dist).withStyle(ChatFormatting.DARK_RED), true);
                level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.8F, 0.6F);
            }
            player.getCooldowns().addCooldown(this, 60);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.lamplighter.rusty_compass.tooltip").withStyle(ChatFormatting.GRAY));
    }
}

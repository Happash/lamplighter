package com.lamplighter.item;

import com.lamplighter.Config;
import com.lamplighter.entity.LamplighterEntity;
import com.lamplighter.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MinersBellItem extends Item {
    public MinersBellItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.blockPosition(), ModSounds.BELL_RING.get(), SoundSource.PLAYERS, 1.5F, 1.0F);

        if (!level.isClientSide) {
            List<LamplighterEntity> entities = level.getEntitiesOfClass(
                    LamplighterEntity.class, player.getBoundingBox().inflate(16.0D));
            for (LamplighterEntity entity : entities) {
                entity.stunByBell(player, Config.BELL_STUN_TICKS.get());
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            player.getCooldowns().addCooldown(this, 100);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.lamplighter.miners_bell.tooltip").withStyle(ChatFormatting.GRAY));
    }
}

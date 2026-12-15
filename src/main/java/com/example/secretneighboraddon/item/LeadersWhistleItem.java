package com.example.secretneighboraddon.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class LeadersWhistleItem extends Item {
    public static final int COOLDOWN_TICKS = 500;
    public static final double RADIUS = 8.0;

    public LeadersWhistleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            AABB area = player.getBoundingBox().inflate(RADIUS);
            List<LivingEntity> targets = level.getEntitiesOfClass(
                    LivingEntity.class,
                    area,
                    entity -> entity == player || entity instanceof Player || entity.isAlliedTo(player)
            );

            for (LivingEntity target : targets) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1, false, true));
                target.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, 0, false, true));
            }

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.NOTE,
                        player.getX(),
                        player.getY() + 1.5,
                        player.getZ(),
                        24,
                        2.5,
                        1.0,
                        2.5,
                        0.05
                );
            }

            level.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.NOTE_BLOCK_PLING.get(),
                    SoundSource.PLAYERS,
                    1.5f,
                    1.4f
            );

            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}

package com.example.secretneighboraddon.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

public class BravesBatItem extends SwordItem {
    public static final int STUN_COOLDOWN_TICKS = 200;

    public BravesBatItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!attacker.level().isClientSide && attacker instanceof Player player) {
            double knockbackStrength = 2.1;
            double dx = -Mth.sin(player.getYRot() * ((float) Math.PI / 180F));
            double dz = Mth.cos(player.getYRot() * ((float) Math.PI / 180F));
            target.push(dx * knockbackStrength, 0.45, dz * knockbackStrength);
            target.hurtMarked = true;

            if (!player.getCooldowns().isOnCooldown(this)) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3, false, true));
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
                target.setSprinting(false);
                player.getCooldowns().addCooldown(this, STUN_COOLDOWN_TICKS);
            }

            player.level().playSound(
                    null,
                    target.blockPosition(),
                    SoundEvents.PLAYER_ATTACK_KNOCKBACK,
                    SoundSource.PLAYERS,
                    1.2f,
                    0.75f
            );
        }
        return result;
    }
}

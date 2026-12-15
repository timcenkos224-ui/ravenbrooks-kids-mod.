package com.example.secretneighboraddon.entity;

import com.example.secretneighboraddon.registry.ModEntities;
import com.example.secretneighboraddon.registry.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class SlingshotNutEntity extends ThrowableItemProjectile implements ItemSupplier {
    private float chargePower = 0.5f;

    public SlingshotNutEntity(EntityType<? extends SlingshotNutEntity> type, Level level) {
        super(type, level);
    }

    public SlingshotNutEntity(Level level, LivingEntity shooter) {
        super(ModEntities.SLINGSHOT_NUT.get(), shooter, level);
    }

    public void setChargePower(float chargePower) {
        this.chargePower = chargePower;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SLINGSHOT_NUT.get();
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.SLINGSHOT_NUT.get());
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide && result.getEntity() instanceof LivingEntity target) {
            target.hurt(this.damageSources().thrown(this, this.getOwner()), 3.0F * Math.max(0.5F, this.chargePower));
            target.knockback(1.1D, -this.getDeltaMovement().x, -this.getDeltaMovement().z);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 40, 0));
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.discard();
        }
    }
}

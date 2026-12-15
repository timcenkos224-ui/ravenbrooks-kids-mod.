package com.example.secretneighboraddon.entity;

import com.example.secretneighboraddon.registry.ModEntities;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class SlingshotNutEntity extends ThrowableProjectile {
    private float chargePower = 0.5f;

    public SlingshotNutEntity(EntityType<? extends SlingshotNutEntity> type, Level level) {
        super(type, level);
    }

    public SlingshotNutEntity(Level level, LivingEntity owner) {
        super(ModEntities.SLINGSHOT_NUT.get(), owner, level);
    }

    public void setChargePower(float chargePower) {
        this.chargePower = chargePower;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity hitEntity = result.getEntity();
        if (!this.level().isClientSide && hitEntity instanceof LivingEntity living) {
            float damage = 2.0f + chargePower * 3.0f;
            living.hurt(this.damageSources().thrown(this, this.getOwner()), damage);

            Vec3 pushDir = this.getDeltaMovement().normalize();
            living.push(pushDir.x * 1.15, 0.25, pushDir.z * 1.15);
            living.hurtMarked = true;

            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, false, true));
            living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 30, 0, false, false));

            this.level().playSound(null, living.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.5f, 1.8f);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.discard();
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}

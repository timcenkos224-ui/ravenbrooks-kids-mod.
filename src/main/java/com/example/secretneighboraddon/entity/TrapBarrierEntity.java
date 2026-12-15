package com.example.secretneighboraddon.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;

public class TrapBarrierEntity extends Entity {
    private int lifeTicks = 300;

    public TrapBarrierEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        lifeTicks--;
        if (lifeTicks <= 0) {
            this.discard();
            return;
        }

        AABB box = this.getBoundingBox().inflate(0.35);
        List<LivingEntity> entities = this.level().getEntitiesOfClass(
                LivingEntity.class,
                box,
                e -> !(e instanceof Player) && e.isAlive()
        );

        for (LivingEntity target : entities) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 4, false, true));
            target.push(-this.getLookAngle().x * 0.4, 0.15, -this.getLookAngle().z * 0.4);
            this.level().playSound(null, target.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 1.0f, 1.2f);
        }
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        this.lifeTicks = tag.getInt("LifeTicks");
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        tag.putInt("LifeTicks", this.lifeTicks);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}

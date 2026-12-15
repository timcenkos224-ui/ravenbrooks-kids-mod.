package com.example.secretneighboraddon.item;

import com.example.secretneighboraddon.util.RavenbrooksIntegration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EnzosCameraItem extends Item {
    public static final int COOLDOWN_TICKS = 600;
    public static final int SEARCH_RADIUS = 32;
    private static final Random RANDOM = new Random();

    public EnzosCameraItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.FLASH,
                    player.getX(),
                    player.getY() + 1.5,
                    player.getZ(),
                    1,
                    0, 0, 0, 0
            );
            serverLevel.sendParticles(
                    ParticleTypes.FIREWORK,
                    player.getX(),
                    player.getY() + 1.5,
                    player.getZ(),
                    35,
                    1.2, 0.8, 1.2, 0.08
            );

            level.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.CAMERA_TAKE_PICTURE,
                    SoundSource.PLAYERS,
                    1.5f,
                    1.1f
            );

            FoundTarget found = scanForRavenbrooksKey(serverLevel, player.blockPosition());
            if (found != null) {
                highlightTarget(serverLevel, found);
                player.displayClientMessage(
                        Component.translatable("message.secretneighboraddon.camera_found", found.keyName),
                        true
                );
            } else {
                player.displayClientMessage(
                        Component.translatable("message.secretneighboraddon.camera_not_found"),
                        true
                );
            }

            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private FoundTarget scanForRavenbrooksKey(ServerLevel level, BlockPos origin) {
        List<FoundTarget> candidates = new ArrayList<>();
        AABB box = new AABB(origin).inflate(SEARCH_RADIUS);

        for (Entity entity : level.getEntitiesOfClass(Entity.class, box)) {
            if (entity instanceof ItemEntity itemEntity) {
                ItemStack itemStack = itemEntity.getItem();
                if (isKeyItem(itemStack)) {
                    candidates.add(new FoundTarget(itemEntity, null, itemStack.getHoverName().getString()));
                }
            } else if (entity instanceof ItemFrame frame) {
                ItemStack frameItem = frame.getItem();
                if (isKeyItem(frameItem)) {
                    candidates.add(new FoundTarget(frame, null, frameItem.getHoverName().getString()));
                }
            } else if (entity instanceof ArmorStand stand) {
                for (ItemStack slot : stand.getAllSlots()) {
                    if (isKeyItem(slot)) {
                        candidates.add(new FoundTarget(stand, null, slot.getHoverName().getString()));
                        break;
                    }
                }
            }
        }

        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS),
                origin.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS))) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be == null) continue;

            if (be instanceof ChestBlockEntity chest) {
                for (int i = 0; i < chest.getContainerSize(); i++) {
                    ItemStack itemStack = chest.getItem(i);
                    if (isKeyItem(itemStack)) {
                        candidates.add(new FoundTarget(null, pos.immutable(), itemStack.getHoverName().getString()));
                        break;
                    }
                }
            } else {
                be.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(handler -> {
                    for (int i = 0; i < handler.getSlots(); i++) {
                        ItemStack itemStack = handler.getStackInSlot(i);
                        if (isKeyItem(itemStack)) {
                            candidates.add(new FoundTarget(null, pos.immutable(), itemStack.getHoverName().getString()));
                            break;
                        }
                    }
                });
            }
        }

        if (candidates.isEmpty()) return null;
        return candidates.get(RANDOM.nextInt(candidates.size()));
    }

    private boolean isKeyItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (!RavenbrooksIntegration.isRavenbrooksItem(stack.getItem())) return false;
        var rl = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());
        return rl != null && rl.getPath().toLowerCase().contains("key");
    }

    private void highlightTarget(ServerLevel level, FoundTarget target) {
        if (target.entity != null) {
            target.entity.setGlowingTag(true);
            if (target.entity instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0, false, false));
            }
            level.sendParticles(
                    ParticleTypes.GLOW,
                    target.entity.getX(),
                    target.entity.getY() + 0.5,
                    target.entity.getZ(),
                    30,
                    0.5, 0.5, 0.5, 0.05
            );
        } else if (target.pos != null) {
            level.sendParticles(
                    ParticleTypes.GLOW,
                    target.pos.getX() + 0.5,
                    target.pos.getY() + 0.8,
                    target.pos.getZ() + 0.5,
                    45,
                    0.6, 0.6, 0.6, 0.05
            );
        }
    }

    private record FoundTarget(Entity entity, BlockPos pos, String keyName) {}
}

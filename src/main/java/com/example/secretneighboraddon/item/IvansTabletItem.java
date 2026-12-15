package com.example.secretneighboraddon.item;

import com.example.secretneighboraddon.entity.TrapBarrierEntity;
import com.example.secretneighboraddon.registry.ModEntities;
import com.example.secretneighboraddon.registry.ModItems;
import com.example.secretneighboraddon.util.RavenbrooksIntegration;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class IvansTabletItem extends Item {
    private static final String MODE_TAG = "CraftMode";

    public IvansTabletItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = stack.getOrCreateTag();
        int mode = tag.getInt(MODE_TAG);

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                if (player.isCreative() || consumeGears(player, 3)) {
                    Vec3 pos = player.position().add(player.getLookAngle().multiply(1.5, 0, 1.5));
                    TrapBarrierEntity barrier = new TrapBarrierEntity(ModEntities.TRAP_BARRIER.get(), level);
                    barrier.setPos(pos.x, pos.y, pos.z);
                    level.addFreshEntity(barrier);

                    level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.9f, 1.3f);
                    player.displayClientMessage(Component.translatable("message.secretneighboraddon.ivan_trap_placed"), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.secretneighboraddon.ivan_need_gears", 3), true);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        if (!level.isClientSide) {
            int cost = RavenbrooksIntegration.getModeCost(mode);
            if (player.isCreative() || consumeGears(player, cost)) {
                ItemStack crafted = RavenbrooksIntegration.findCraftableGadget(mode);
                if (!player.getInventory().add(crafted)) {
                    player.drop(crafted, false);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.PLAYERS, 1.0f, 1.15f);
                player.displayClientMessage(
                        Component.translatable("message.secretneighboraddon.ivan_crafted", crafted.getHoverName().getString()),
                        true
                );
            } else {
                int nextMode = (mode + 1) % 6;
                tag.putInt(MODE_TAG, nextMode);
                player.displayClientMessage(
                        Component.translatable("message.secretneighboraddon.ivan_mode", RavenbrooksIntegration.getModeDisplayName(nextMode)),
                        true
                );
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        if (!entity.level().isClientSide && entity instanceof Player player) {
            CompoundTag tag = stack.getOrCreateTag();
            int nextMode = (tag.getInt(MODE_TAG) + 1) % 6;
            tag.putInt(MODE_TAG, nextMode);
            player.displayClientMessage(
                    Component.translatable("message.secretneighboraddon.ivan_mode", RavenbrooksIntegration.getModeDisplayName(nextMode)),
                    true
            );
        }
        return false;
    }

    private boolean consumeGears(Player player, int amount) {
        int available = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item.is(ModItems.GEAR.get())) {
                available += item.getCount();
            }
        }
        if (available < amount) return false;

        int remaining = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item.is(ModItems.GEAR.get())) {
                int take = Math.min(remaining, item.getCount());
                item.shrink(take);
                remaining -= take;
            }
        }
        return true;
    }
}

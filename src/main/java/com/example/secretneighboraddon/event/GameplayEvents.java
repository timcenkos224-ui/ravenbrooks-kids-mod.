package com.example.secretneighboraddon.event;

import com.example.secretneighboraddon.registry.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class GameplayEvents {

    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (hasDelroysBackpack(player)) {
            float reduced = event.getDamageMultiplier() * 0.30f;
            event.setDamageMultiplier(reduced);

            if (!player.level().isClientSide && event.getDistance() > 3.0f) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 0, false, true));
            }
        }
    }

    private boolean hasDelroysBackpack(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.is(ModItems.DELROYS_BACKPACK.get())) {
            return true;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item.is(ModItems.DELROYS_BACKPACK.get())) {
                return true;
            }
        }
        return false;
    }
}

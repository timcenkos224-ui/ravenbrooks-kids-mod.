package com.example.secretneighboraddon.item;

import com.example.secretneighboraddon.entity.SlingshotNutEntity;
import com.example.secretneighboraddon.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Predicate;

public class ScoutsSlingshotItem extends BowItem {
    public static final Predicate<ItemStack> SLINGSHOT_AMMO =
            stack -> stack.is(ModItems.SLINGSHOT_NUT.get());

    public ScoutsSlingshotItem(Properties properties) {
        super(properties);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return SLINGSHOT_AMMO;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean hasAmmo = player.isCreative() || !findAmmo(player).isEmpty();
        if (!hasAmmo) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeLeft) {
        if (!(livingEntity instanceof Player player)) return;

        ItemStack ammoStack = findAmmo(player);
        if (ammoStack.isEmpty() && !player.isCreative()) return;

        int charge = this.getUseDuration(stack) - timeLeft;
        float power = getPowerForTime(charge);
        if (power < 0.15f) return;

        if (!level.isClientSide) {
            SlingshotNutEntity nut = new SlingshotNutEntity(level, player);
            nut.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, power * 2.4f, 0.6f);
            nut.setChargePower(power);
            level.addFreshEntity(nut);

            if (!player.isCreative() && !ammoStack.isEmpty()) {
                ammoStack.shrink(1);
                if (ammoStack.isEmpty()) {
                    player.getInventory().removeItem(ammoStack);
                }
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
        }

        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS,
                1.0f,
                1.35f / (level.getRandom().nextFloat() * 0.4f + 1.2f) + power * 0.5f
        );
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    private ItemStack findAmmo(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (SLINGSHOT_AMMO.test(item)) {
                return item;
            }
        }
        return ItemStack.EMPTY;
    }
}

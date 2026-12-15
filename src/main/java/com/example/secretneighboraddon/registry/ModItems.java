package com.example.secretneighboraddon.registry;

import com.example.secretneighboraddon.SecretNeighborAddon;
import com.example.secretneighboraddon.item.BravesBatItem;
import com.example.secretneighboraddon.item.DelroysBackpackItem;
import com.example.secretneighboraddon.item.EnzosCameraItem;
import com.example.secretneighboraddon.item.IvansTabletItem;
import com.example.secretneighboraddon.item.LeadersWhistleItem;
import com.example.secretneighboraddon.item.ScoutsSlingshotItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SecretNeighborAddon.MOD_ID);

    public static final RegistryObject<Item> BRAVES_BAT = ITEMS.register("braves_bat",
            () -> new BravesBatItem(Tiers.WOOD, 5, -2.2f, new Item.Properties().durability(320)));

    public static final RegistryObject<Item> SCOUTS_SLINGSHOT = ITEMS.register("scouts_slingshot",
            () -> new ScoutsSlingshotItem(new Item.Properties().durability(384)));

    public static final RegistryObject<Item> SLINGSHOT_NUT = ITEMS.register("slingshot_nut",
            () -> new Item(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> LEADERS_WHISTLE = ITEMS.register("leaders_whistle",
            () -> new LeadersWhistleItem(new Item.Properties().durability(128)));

    public static final RegistryObject<Item> ENZOS_CAMERA = ITEMS.register("enzos_camera",
            () -> new EnzosCameraItem(new Item.Properties().durability(150)));

    public static final RegistryObject<Item> GEAR = ITEMS.register("gear",
            () -> new Item(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> IVANS_TABLET = ITEMS.register("ivans_tablet",
            () -> new IvansTabletItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> DELROYS_BACKPACK = ITEMS.register("delroys_backpack",
            () -> new DelroysBackpackItem(ArmorItem.Type.CHESTPLATE, new Item.Properties().stacksTo(1).durability(240)));
}

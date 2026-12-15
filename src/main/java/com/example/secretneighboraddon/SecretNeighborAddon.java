package com.example.secretneighboraddon;

import com.example.secretneighboraddon.client.ClientEvents;
import com.example.secretneighboraddon.event.GameplayEvents;
import com.example.secretneighboraddon.registry.ModEntities;
import com.example.secretneighboraddon.registry.ModItems;
import com.example.secretneighboraddon.registry.ModTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SecretNeighborAddon.MOD_ID)
public class SecretNeighborAddon {
    public static final String MOD_ID = "secretneighboraddon";

    public SecretNeighborAddon() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModTabs.TABS.register(modEventBus);

        modEventBus.addListener(this::onClientSetup);

        MinecraftForge.EVENT_BUS.register(new GameplayEvents());
    }

    private void onClientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(ClientEvents::initClient);
    }
}

package com.example.secretneighboraddon.registry;

import com.example.secretneighboraddon.SecretNeighborAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SecretNeighborAddon.MOD_ID);

    public static final RegistryObject<CreativeModeTab> SECRET_NEIGHBOR_TAB = TABS.register(
            "secret_neighbor_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.BRAVES_BAT.get()))
                    .title(Component.translatable("itemGroup.secretneighboraddon.main"))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.BRAVES_BAT.get());
                        output.accept(ModItems.SCOUTS_SLINGSHOT.get());
                        output.accept(ModItems.SLINGSHOT_NUT.get());
                        output.accept(ModItems.LEADERS_WHISTLE.get());
                        output.accept(ModItems.ENZOS_CAMERA.get());
                        output.accept(ModItems.GEAR.get());
                        output.accept(ModItems.IVANS_TABLET.get());
                        output.accept(ModItems.DELROYS_BACKPACK.get());
                    })
                    .build()
    );
}

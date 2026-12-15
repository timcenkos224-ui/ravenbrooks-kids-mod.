package com.example.secretneighboraddon.registry;

import com.example.secretneighboraddon.SecretNeighborAddon;
import com.example.secretneighboraddon.entity.SlingshotNutEntity;
import com.example.secretneighboraddon.entity.TrapBarrierEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SecretNeighborAddon.MOD_ID);

    public static final RegistryObject<EntityType<SlingshotNutEntity>> SLINGSHOT_NUT = ENTITIES.register(
            "slingshot_nut",
            () -> EntityType.Builder.<SlingshotNutEntity>of(SlingshotNutEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(6)
                    .updateInterval(10)
                    .build("slingshot_nut")
    );

    public static final RegistryObject<EntityType<TrapBarrierEntity>> TRAP_BARRIER = ENTITIES.register(
            "trap_barrier",
            () -> EntityType.Builder.<TrapBarrierEntity>of(TrapBarrierEntity::new, MobCategory.MISC)
                    .sized(1.8f, 1.2f)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("trap_barrier")
    );
}

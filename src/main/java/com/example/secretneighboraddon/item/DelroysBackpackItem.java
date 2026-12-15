package com.example.secretneighboraddon.item;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;

public class DelroysBackpackItem extends ArmorItem {
    public DelroysBackpackItem(ArmorItem.Type type, Properties properties) {
        super(ArmorMaterials.LEATHER, type, properties);
    }

    @Override
    public ArmorMaterial getMaterial() {
        return ArmorMaterials.LEATHER;
    }
}

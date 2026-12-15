package com.example.secretneighboraddon.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class RavenbrooksIntegration {
    private static final String[] CANDIDATE_MOD_IDS = {
            "ravenbrookscraft",
            "ravenbrookscraft-hello-neighbor-ravenbrooks",
            "ravenbrooks.c-hello-neighbor",
            "ravenbrooks"
    };

    private static final Random RANDOM = new Random();

    public static boolean isRavenbrooksItem(Item item) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
        if (key == null) return false;
        String ns = key.getNamespace().toLowerCase(Locale.ROOT);
        for (String candidate : CANDIDATE_MOD_IDS) {
            if (ns.equals(candidate) || ns.contains("ravenbrook")) {
                return true;
            }
        }
        return false;
    }

    public static List<Item> findAllRavenbrooksKeys() {
        List<Item> result = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            if (!isRavenbrooksItem(item)) continue;
            ResourceLocation rl = ForgeRegistries.ITEMS.getKey(item);
            if (rl != null && rl.getPath().toLowerCase(Locale.ROOT).contains("key")) {
                result.add(item);
            }
        }
        return result;
    }

    public static Item findRandomRavenbrooksKey() {
        List<Item> keys = findAllRavenbrooksKeys();
        if (keys.isEmpty()) return null;
        return keys.get(RANDOM.nextInt(keys.size()));
    }

    public static ItemStack findCraftableGadget(int modeIndex) {
        String[][] keywordsByMode = {
                {"lockpick", "pick", "key"},
                {"crowbar", "pry", "bar"},
                {"hammer", "mallet", "wrench"},
                {"flashlight", "torch", "lantern"},
                {"firecracker", "firework", "bomb", "tnt"},
                {"glue", "tape", "adhesive", "trap"}
        };

        String[] keywords = keywordsByMode[Math.floorMod(modeIndex, keywordsByMode.length)];
        List<Item> matches = new ArrayList<>();

        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            if (!isRavenbrooksItem(item)) continue;
            ResourceLocation rl = ForgeRegistries.ITEMS.getKey(item);
            if (rl == null) continue;
            String path = rl.getPath().toLowerCase(Locale.ROOT);
            for (String kw : keywords) {
                if (path.contains(kw)) {
                    matches.add(item);
                    break;
                }
            }
        }

        if (!matches.isEmpty()) {
            return new ItemStack(matches.get(RANDOM.nextInt(matches.size())));
        }

        return switch (Math.floorMod(modeIndex, keywordsByMode.length)) {
            case 1 -> new ItemStack(Items.IRON_PICKAXE);
            case 2 -> new ItemStack(Items.IRON_AXE);
            case 3 -> new ItemStack(Items.LANTERN);
            case 4 -> new ItemStack(Items.FIRE_CHARGE);
            case 5 -> new ItemStack(Items.SLIME_BALL);
            default -> new ItemStack(Items.TRIPWIRE_HOOK);
        };
    }

    public static String getModeDisplayName(int modeIndex) {
        return switch (Math.floorMod(modeIndex, 6)) {
            case 0 -> "Отмычка / Ключ (1 шестерёнка)";
            case 1 -> "Лом (2 шестерёнки)";
            case 2 -> "Молоток (2 шестерёнки)";
            case 3 -> "Фонарик (2 шестерёнки)";
            case 4 -> "Петарды (3 шестерёнки)";
            default -> "Клей / Ловушка (4 шестерёнки)";
        };
    }

    public static int getModeCost(int modeIndex) {
        return switch (Math.floorMod(modeIndex, 6)) {
            case 0 -> 1;
            case 1, 2, 3 -> 2;
            case 4 -> 3;
            default -> 4;
        };
    }
}

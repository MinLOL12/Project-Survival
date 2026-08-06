package com.minlol.projectsurvival.system;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Central food dictionary: maps every food item (vanilla + Farmer's Delight + a
 * generic fallback) to a calorie + macro-nutrient profile.
 *
 * <p>Entries are keyed by item identifier string so foods from Farmer's Delight
 * Refabricated (and other mods) are recognised without a compile-time class
 * dependency on their item classes. Unknown food-containing items fall back to
 * an estimate derived from their vanilla food component.
 */
public final class FoodDictionary {
    private static final Map<Identifier, Nutrition> TABLE = new HashMap<>();
    private static final Map<String, Nutrition> PREFIX_TABLE = new HashMap<>();
    private static boolean initialised;

    private FoodDictionary() {}

    public static void init() {
        if (initialised) return;
        initialised = true;
        registerVanilla();
        registerFarmersDelight();
    }

    /** Looks up the nutrition for a stack, including a generic fallback. */
    public static Nutrition get(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Nutrition.ZERO;
        return get(stack.getItem());
    }

    public static Nutrition get(Item item) {
        if (item == null) return Nutrition.ZERO;
        Identifier id = Registries.ITEM.getId(item);
        if (id == null) return Nutrition.ZERO;

        Nutrition n = TABLE.get(id);
        if (n != null) return n;

        // Namespace/prefix heuristics catch the long tail of FD foods without
        // enumerating every ID.
        String path = id.getPath();
        for (Map.Entry<String, Nutrition> e : PREFIX_TABLE.entrySet()) {
            if (path.startsWith(e.getKey())) return e.getValue();
        }

        if (item.getFoodComponent() != null) {
            return estimate(item.getFoodComponent().getHunger(), item.getFoodComponent().getSaturationModifier());
        }
        return Nutrition.ZERO;
    }

    private static void registerVanilla() {
        // Vegetables / fruit (mostly carbs, little protein/fat).
        put(Items.APPLE,            cal(95, 0, 25, 0));
        put(Items.BAKED_POTATO,     cal(160, 4, 37, 0));
        put(Items.BEETROOT,         cal(35, 1, 8, 0));
        put(Items.CARROT,           cal(30, 1, 7, 0));
        put(Items.CHORUS_FRUIT,     cal(45, 1, 11, 0));
        put(Items.GOLDEN_APPLE,     cal(250, 1, 60, 1));
        put(Items.ENCHANTED_GOLDEN_APPLE, cal(250, 1, 60, 1));
        put(Items.GOLDEN_CARROT,    cal(125, 1, 30, 0));
        put(Items.MELON_SLICE,      cal(45, 1, 11, 0));
        put(Items.SWEET_BERRIES,    cal(45, 0, 11, 0));
        put(Items.GLOW_BERRIES,     cal(45, 1, 10, 0));
        put(Items.DRIED_KELP,       cal(15, 2, 2, 0));
        put(Items.COOKIE,           cal(75, 1, 11, 3));
        put(Items.PUMPKIN_PIE,      cal(320, 5, 46, 13));
        put(Items.HONEY_BOTTLE,     cal(300, 0, 82, 0));
        put(Items.BREAD,            cal(260, 9, 49, 3));

        // Raw meats (high protein, some fat).
        put(Items.BEEF,             cal(250, 26, 0, 17));
        put(Items.PORKCHOP,         cal(250, 27, 0, 14));
        put(Items.MUTTON,           cal(250, 25, 0, 15));
        put(Items.CHICKEN,          cal(165, 31, 0, 4));
        put(Items.RABBIT,           cal(135, 29, 0, 3));
        put(Items.COD,              cal(85, 18, 0, 1));
        put(Items.SALMON,           cal(140, 20, 0, 6));
        put(Items.TROPICAL_FISH,    cal(60, 11, 0, 1));
        put(Items.PUFFERFISH,       cal(50, 10, 0, 1));

        // Cooked meats (denser; fat rendered somewhat).
        put(Items.COOKED_BEEF,      cal(330, 33, 0, 21));
        put(Items.COOKED_PORKCHOP,  cal(330, 35, 0, 19));
        put(Items.COOKED_MUTTON,    cal(310, 31, 0, 18));
        put(Items.COOKED_CHICKEN,   cal(220, 40, 0, 6));
        put(Items.COOKED_RABBIT,    cal(185, 36, 0, 4));
        put(Items.COOKED_COD,       cal(115, 25, 0, 1));
        put(Items.COOKED_SALMON,    cal(200, 27, 0, 9));

        // Stews (mixed macros).
        put(Items.MUSHROOM_STEW,    cal(180, 6, 22, 7));
        put(Items.BEETROOT_SOUP,    cal(150, 4, 24, 3));
        put(Items.RABBIT_STEW,      cal(330, 22, 28, 11));
        put(Items.SUSPICIOUS_STEW,  cal(150, 4, 24, 3));

        // Risky / odd items.
        put(Items.ROTTEN_FLESH,     cal(80, 8, 0, 5));
        put(Items.SPIDER_EYE,       cal(25, 2, 5, 0));
        put(Items.POISONOUS_POTATO, cal(110, 3, 25, 0));
        put(Items.POTATO,           cal(110, 3, 25, 0));
        put(Items.MILK_BUCKET,      cal(150, 8, 12, 8));
    }

    private static void registerFarmersDelight() {
        String fd = "farmersdelight";

        // --- Crops & raw ingredients ---
        put(fd, "cabbage",                 cal(60, 3, 14, 0));
        put(fd, "tomato",                  cal(20, 1, 4, 0));
        put(fd, "onion",                   cal(40, 1, 9, 0));
        put(fd, "rice",                    cal(130, 2, 28, 0));
        put(fd, "fried_egg",               cal(90, 6, 1, 7));
        put(fd, "milk_bottle",             cal(60, 3, 5, 3));
        put(fd, "hot_cocoa",               cal(150, 3, 22, 5));
        put(fd, "apple_cider",             cal(120, 0, 30, 0));
        put(fd, "melon_juice",             cal(110, 1, 27, 0));
        put(fd, "wheat_dough",             cal(120, 4, 24, 1));
        put(fd, "raw_pasta",               cal(140, 5, 28, 1));
        put(fd, "pie_crust",               cal(180, 2, 20, 10));
        put(fd, "cake_slice",              cal(90, 1, 14, 3));
        put(fd, "sweet_berry_cookie",      cal(80, 1, 12, 3));
        put(fd, "honey_cookie",            cal(85, 1, 13, 3));
        put(fd, "berry_cake_slice",        cal(110, 2, 16, 4));

        // --- Raw / cooked FD meats ---
        put(fd, "bacon",                   cal(110, 8, 0, 9));
        put(fd, "ham",                     cal(360, 34, 0, 24));
        put(fd, "smoked_ham",              cal(330, 35, 0, 20));
        put(fd, "cooked_bacon",            cal(130, 10, 0, 10));
        put(fd, "chicken_cuts",            cal(80, 15, 0, 2));
        put(fd, "cooked_chicken_cuts",     cal(110, 20, 0, 3));
        put(fd, "cod_slice",               cal(55, 12, 0, 1));
        put(fd, "cooked_cod_slice",        cal(90, 19, 0, 1));
        put(fd, "salmon_slice",            cal(80, 14, 0, 3));
        put(fd, "cooked_salmon_slice",     cal(130, 22, 0, 5));
        put(fd, "mutton_chops",            cal(150, 21, 0, 7));
        put(fd, "cooked_mutton_chops",     cal(200, 28, 0, 9));
        put(fd, "minced_beef",             cal(200, 20, 0, 13));
        put(fd, "beef_patty",              cal(240, 22, 0, 16));

        // --- Meals ---
        put(fd, "mixed_salad",             cal(200, 6, 20, 9));
        put(fd, "fruit_salad",             cal(180, 2, 40, 1));
        put(fd, "cabbage_rolls",           cal(250, 12, 28, 9));
        put(fd, "egg_sandwich",            cal(280, 13, 28, 12));
        put(fd, "chicken_sandwich",        cal(340, 24, 30, 12));
        put(fd, "hamburger",               cal(460, 28, 36, 22));
        put(fd, "bacon_sandwich",          cal(360, 18, 30, 18));
        put(fd, "mutton_wrap",             cal(380, 24, 34, 14));
        put(fd, "dumplings",               cal(300, 14, 36, 10));
        put(fd, "stuffed_potato",          cal(350, 16, 42, 12));
        put(fd, "barbecue_stick",          cal(200, 14, 12, 10));
        put(fd, "egg_with_rotten_flesh",   cal(120, 8, 2, 8));
        put(fd, "grilled_salmon",          cal(300, 26, 6, 18));
        put(fd, "roast_chicken_block",     cal(650, 55, 12, 42));
        put(fd, "stuffed_pumpkin_block",   cal(600, 18, 70, 24));
        put(fd, "honey_glazed_ham_block",  cal(700, 50, 40, 38));
        put(fd, "roast_chicken",           cal(220, 19, 4, 14));
        put(fd, "stuffed_pumpkin",         cal(200, 6, 24, 8));
        put(fd, "honey_glazed_ham",        cal(230, 17, 13, 13));

        // --- Soups / stews (bowl meals) ---
        put(fd, "beef_stew",               cal(320, 22, 20, 14));
        put(fd, "chicken_soup",            cal(250, 22, 12, 10));
        put(fd, "vegetable_soup",          cal(180, 6, 26, 5));
        put(fd, "fish_stew",               cal(280, 24, 14, 12));
        put(fd, "fried_rice",              cal(360, 16, 46, 12));
        put(fd, "pumpkin_soup",            cal(220, 4, 24, 12));
        put(fd, "baked_cod_stew",          cal(300, 26, 14, 13));
        put(fd, "noodle_soup",             cal(300, 14, 40, 9));
        put(fd, "bone_broth",              cal(120, 10, 4, 6));
        put(fd, "vegetable_noodles",       cal(330, 12, 48, 9));
        put(fd, "steak_and_potatoes",      cal(420, 30, 34, 18));
        put(fd, "ratatouille",             cal(200, 5, 26, 8));
        put(fd, "squid_ink_pasta",         cal(340, 16, 44, 10));
        put(fd, "salmon_roll",             cal(240, 18, 26, 6));
        put(fd, "cod_roll",                cal(220, 16, 24, 5));
        put(fd, "kelp_roll",               cal(180, 6, 34, 2));
        put(fd, "rice_panicle",            cal(40, 1, 9, 0));
        put(fd, "dog_food",                cal(300, 20, 20, 14));

        // --- Pies & sweets (slices as items) ---
        put(fd, "apple_pie_slice",         cal(130, 1, 22, 5));
        put(fd, "chocolate_pie_slice",     cal(150, 2, 22, 7));
        put(fd, "sweet_berry_cheesecake_slice", cal(160, 3, 20, 8));

        // Prefix fallbacks for items we don't enumerate individually but whose
        // names clearly indicate a category. Processed before the generic
        // food-component estimate.
        PREFIX_TABLE.put("cooked_", cal(200, 22, 2, 10));
        PREFIX_TABLE.put("raw_",    cal(90, 14, 1, 4));
    }

    private static Nutrition cal(int kcal, int protein, int carbs, int fat) {
        return new Nutrition(kcal, protein, carbs, fat);
    }

    private static void put(net.minecraft.item.Item item, Nutrition nutrition) {
        if (item != Items.AIR) TABLE.put(Registries.ITEM.getId(item), nutrition);
    }

    private static void put(String namespace, String path, Nutrition nutrition) {
        TABLE.put(new Identifier(namespace, path), nutrition);
    }

    /**
     * Rough estimate for unrecognised modded foods based on their vanilla hunger
     * and saturation. Defaults to a balanced carbohydrate-leaning split; most
     * unrecognised items are bread/fruit/snack-like.
     */
    private static Nutrition estimate(int hunger, float saturation) {
        // Each vanilla hunger shank is roughly 100 kcal in this mod's scale.
        int kcal = Math.max(20, Math.round(hunger * 95 * (0.7f + saturation)));
        int protein = Math.max(0, Math.round(kcal * 0.12f / 4f));
        int fat = Math.max(0, Math.round(kcal * 0.30f / 9f));
        int carbs = Math.max(0, Math.round((kcal - protein * 4L - fat * 9L) / 4f));
        return new Nutrition(kcal, protein, carbs, fat);
    }
}

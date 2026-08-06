package com.minlol.projectsurvival.system;

/**
 * Nutritional profile of a single serving of food.
 *
 * @param kcal   kilocalories added to the calorie pool
 * @param protein grams of protein (fills the protein macro pool)
 * @param carbs   grams of carbohydrates (fills the carbohydrate macro pool)
 * @param fat     grams of fat (fills the fat macro pool)
 */
public record Nutrition(int kcal, int protein, int carbs, int fat) {
    public static final Nutrition ZERO = new Nutrition(0, 0, 0, 0);

    public boolean isFood() {
        return kcal > 0 || protein > 0 || carbs > 0 || fat > 0;
    }
}

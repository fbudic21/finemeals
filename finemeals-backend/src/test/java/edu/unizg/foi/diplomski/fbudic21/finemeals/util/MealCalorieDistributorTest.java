package edu.unizg.foi.diplomski.fbudic21.finemeals.util;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.MealForCaloriesDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.MealPreferences;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.UserRecipes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.MealTypeGroupEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.SortTypeEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MealCalorieDistributorTest {
    private MealPreferences buildPreferences() {
        MealPreferences prefs = new MealPreferences();
        prefs.setDiet(DietEnum.VEGETARIAN);
        return prefs;
    }

    @Test
    void buildMealRequests_twoMeals_returnsTwoMealsWithCorrectSplit() {
        MealPreferences prefs = buildPreferences();
        double tdee = 2000;

        List<MealForCaloriesDTO> result =
                MealCalorieDistributor.buildMealRequests(2, tdee, prefs);

        assertThat(result).hasSize(2);

        assertThat(result.getFirst().getMealTypeGroup()).isEqualTo("BREAKFAST");
        assertThat(result.getFirst().getMinCalories()).isEqualTo(750);
        assertThat(result.getFirst().getMaxCalories()).isEqualTo(850);

        assertThat(result.get(1).getMealTypeGroup()).isEqualTo("LUNCH");
        assertThat(result.get(1).getMinCalories()).isEqualTo(1150);
        assertThat(result.get(1).getMaxCalories()).isEqualTo(1250);
    }

    @Test
    void buildMealRequests_threeMeals_returnsThreeMealsWithCorrectSplit() {
        MealPreferences prefs = buildPreferences();
        double tdee = 2000;

        List<MealForCaloriesDTO> result =
                MealCalorieDistributor.buildMealRequests(3, tdee, prefs);

        assertThat(result).hasSize(3);
        assertThat(result).extracting(MealForCaloriesDTO::getMealTypeGroup)
                .containsExactly("BREAKFAST", "LUNCH", "DINNER");
        assertThat(result.getFirst().getMinCalories()).isEqualTo(550);
        assertThat(result.get(1).getMinCalories()).isEqualTo(750);
        assertThat(result.get(2).getMinCalories()).isEqualTo(550);
    }

    @Test
    void buildMealRequests_fourMeals_returnsFourMealsIncludingSnack() {
        MealPreferences prefs = buildPreferences();
        double tdee = 2000;

        List<MealForCaloriesDTO> result =
                MealCalorieDistributor.buildMealRequests(4, tdee, prefs);

        assertThat(result).hasSize(4);
        assertThat(result).extracting(MealForCaloriesDTO::getMealTypeGroup)
                .containsExactly("BREAKFAST", "LUNCH", "DINNER", "SNACK");

        MealForCaloriesDTO snack = result.get(3);
        assertThat(snack.getMinCalories()).isEqualTo(180);
        assertThat(snack.getMaxCalories()).isEqualTo(220);
    }

    @Test
    void buildMealRequests_fiveMeals_returnsFiveMealsWithTwoSnacks() {
        MealPreferences prefs = buildPreferences();
        double tdee = 2000;

        List<MealForCaloriesDTO> result =
                MealCalorieDistributor.buildMealRequests(5, tdee, prefs);

        assertThat(result).hasSize(5);
        assertThat(result).extracting(MealForCaloriesDTO::getMealTypeGroup)
                .containsExactly("BREAKFAST", "LUNCH", "DINNER", "SNACK", "SNACK");
    }

    @Test
    void buildMealRequests_setsCommonFieldsFromPreferences() {
        MealPreferences prefs = buildPreferences();

        List<MealForCaloriesDTO> result =
                MealCalorieDistributor.buildMealRequests(2, 2000, prefs);

        MealForCaloriesDTO first = result.getFirst();
        assertThat(first.getDiet()).isEqualTo(DietEnum.VEGETARIAN);
        assertThat(first.getIntolerances()).isEmpty();
        assertThat(first.getSortType()).isEqualTo(SortTypeEnum.RANDOM);
        assertThat(first.getNumberOfMeals()).isEqualTo(7);
    }

    @Test
    void buildMealRequests_invalidCountBelowRange_throwsFMException() {
        MealPreferences prefs = buildPreferences();

        assertThatThrownBy(() ->
                MealCalorieDistributor.buildMealRequests(1, 2000, prefs))
                .isInstanceOf(FMException.class);
    }

    @Test
    void buildMealRequests_invalidCountAboveRange_throwsFMException() {
        MealPreferences prefs = buildPreferences();

        assertThatThrownBy(() ->
                MealCalorieDistributor.buildMealRequests(6, 2000, prefs))
                .isInstanceOf(FMException.class);
    }

    @Test
    void buildDtoForReplacingMeal_usesRecipeMealTypeAndTargetCalories() {
        UserRecipes recipe = new UserRecipes();
        recipe.setMealType(MealTypeGroupEnum.LUNCH);
        recipe.setTargetCalories(800);
        MealPreferences prefs = buildPreferences();

        MealForCaloriesDTO result =
                MealCalorieDistributor.buildDtoForReplacingMeal(recipe, prefs);

        assertThat(result.getMealTypeGroup()).isEqualTo("LUNCH");
        assertThat(result.getMinCalories()).isEqualTo(750);
        assertThat(result.getMaxCalories()).isEqualTo(850);
    }

    @Test
    void buildDtoForReplacingMeal_overridesNumberOfMealsToTwo() {
        UserRecipes recipe = new UserRecipes();
        recipe.setMealType(MealTypeGroupEnum.BREAKFAST);
        recipe.setTargetCalories(500);
        MealPreferences prefs = buildPreferences();

        MealForCaloriesDTO result =
                MealCalorieDistributor.buildDtoForReplacingMeal(recipe, prefs);

        assertThat(result.getNumberOfMeals()).isEqualTo(2);
    }

    @Test
    void buildDtoForReplacingMeal_appliesSnackOffsetForSnackMeal() {
        UserRecipes recipe = new UserRecipes();
        recipe.setMealType(MealTypeGroupEnum.SNACK);
        recipe.setTargetCalories(200);
        MealPreferences prefs = buildPreferences();

        MealForCaloriesDTO result =
                MealCalorieDistributor.buildDtoForReplacingMeal(recipe, prefs);

        assertThat(result.getMealTypeGroup()).isEqualTo("SNACK");
        assertThat(result.getMinCalories()).isEqualTo(180);
        assertThat(result.getMaxCalories()).isEqualTo(220);
    }
}

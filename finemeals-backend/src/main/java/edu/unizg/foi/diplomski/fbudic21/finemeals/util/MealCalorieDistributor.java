package edu.unizg.foi.diplomski.fbudic21.finemeals.util;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.MealForCaloriesDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.MealPreferences;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.UserRecipes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.MealTypeGroupEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.SortTypeEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public final class MealCalorieDistributor {

    private static final Integer NUMBER_OF_DAYS_IN_WEEK = 7;

    private MealCalorieDistributor() {}

    public static List<MealForCaloriesDTO> buildMealRequests(Integer numberOfMeals, double tdee, MealPreferences userMealPreferences) {
        return switch (numberOfMeals) {
            case 2 -> List.of(
                    build(MealTypeGroupEnum.BREAKFAST, tdee * .4, userMealPreferences),
                    build(MealTypeGroupEnum.LUNCH, tdee * .6, userMealPreferences));
            case 3 -> List.of(
                    build(MealTypeGroupEnum.BREAKFAST, tdee * .3, userMealPreferences),
                    build(MealTypeGroupEnum.LUNCH, tdee * .4, userMealPreferences),
                    build(MealTypeGroupEnum.DINNER, tdee * .3, userMealPreferences));
            case 4 -> List.of(
                    build(MealTypeGroupEnum.BREAKFAST, tdee * .2, userMealPreferences),
                    build(MealTypeGroupEnum.LUNCH, tdee * .4, userMealPreferences),
                    build(MealTypeGroupEnum.DINNER, tdee * .3, userMealPreferences),
                    build(MealTypeGroupEnum.SNACK, tdee * .1, userMealPreferences));
            case 5 -> List.of(
                    build(MealTypeGroupEnum.BREAKFAST, tdee * .2, userMealPreferences),
                    build(MealTypeGroupEnum.LUNCH, tdee * .25, userMealPreferences),
                    build(MealTypeGroupEnum.DINNER, tdee * .25, userMealPreferences),
                    build(MealTypeGroupEnum.SNACK, tdee * .15, userMealPreferences),
                    build(MealTypeGroupEnum.SNACK, tdee * .15, userMealPreferences));
            default -> {
                log.error("MealPlanService.generateMealPlan: numberOfMeals not 2-5, value: {}", numberOfMeals);
                throw new FMException(FMErrorCodes.NOT_VALID_PREFERENCES);
            }
        };
    }

    public static MealForCaloriesDTO buildDtoForReplacingMeal(UserRecipes userRecipeToSwitch, MealPreferences userMealPreferences) {
        return build(userRecipeToSwitch.getMealType(), userRecipeToSwitch.getTargetCalories(), userMealPreferences)
                .toBuilder().numberOfMeals(2).build();
    }

    private static MealForCaloriesDTO build(MealTypeGroupEnum mealTypeGroup, double calories, MealPreferences userMealPreferences) {
        return MealForCaloriesDTO.builder()
                .mealTypeGroup(mealTypeGroup.name())
                .minCalories((int) (Math.round(calories)) - mealTypeGroup.getCalorieOffset())
                .maxCalories((int) (Math.round(calories)) + mealTypeGroup.getCalorieOffset())
                .mealTypes(mealTypeGroup.getMealTypes())
                .numberOfMeals(NUMBER_OF_DAYS_IN_WEEK)
                .intolerances(getUserIntolerances(userMealPreferences))
                .diet(userMealPreferences.getDiet())
                .sortType(SortTypeEnum.RANDOM)
                .build();
    }

    private static List<IntoleranceEnum> getUserIntolerances(MealPreferences userMealPreferences) {
        return userMealPreferences.getIntoleranceEnums();
    }
}

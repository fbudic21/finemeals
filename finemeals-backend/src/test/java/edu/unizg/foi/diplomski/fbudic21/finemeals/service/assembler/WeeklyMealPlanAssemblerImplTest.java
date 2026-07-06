package edu.unizg.foi.diplomski.fbudic21.finemeals.service.assembler;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMDayPlanDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMPlannedMealDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMWeeklyMealPlanDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.NutrientDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.NutritionDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.RecipeOverviewWithCaloriesDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.MealTypeGroupEnum;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

public class WeeklyMealPlanAssemblerImplTest {

    private final WeeklyMealPlanAssemblerImpl assembler = new WeeklyMealPlanAssemblerImpl();

    @Test
    void toWeeklyMealPlanDTO_whenMapEmpty_returnsEmptyDays() {
        FMWeeklyMealPlanDTO result = assembler.toWeeklyMealPlanDTO(new LinkedHashMap<>());

        assertThat(result.days()).isEmpty();
    }

    @Test
    void toWeeklyMealPlanDTO_sumsCaloriesOfAllMealsInDay() {
        LocalDate day = LocalDate.of(2025, 1, 1);
        Map<LocalDate, List<FMPlannedMealDTO>> byDay = Map.of(day, List.of(
                meal(MealTypeGroupEnum.BREAKFAST, 300.0),
                meal(MealTypeGroupEnum.LUNCH, 550.0)));

        FMWeeklyMealPlanDTO result = assembler.toWeeklyMealPlanDTO(byDay);

        assertThat(result.days()).hasSize(1);
        assertThat(result.days().getFirst().totalCalories()).isEqualTo(850);
    }

    @Test
    void toWeeklyMealPlanDTO_roundsCalorieAmounts() {
        LocalDate day = LocalDate.of(2025, 1, 1);
        Map<LocalDate, List<FMPlannedMealDTO>> byDay = Map.of(day, List.of(
                meal(MealTypeGroupEnum.BREAKFAST, 250.6),
                meal(MealTypeGroupEnum.LUNCH, 100.4)));

        FMWeeklyMealPlanDTO result = assembler.toWeeklyMealPlanDTO(byDay);

        assertThat(result.days().getFirst().totalCalories()).isEqualTo(351);
    }

    @Test
    void toWeeklyMealPlanDTO_whenNutritionNull_countsAsZeroCalories() {
        LocalDate day = LocalDate.of(2025, 1, 1);
        RecipeOverviewWithCaloriesDTO noNutrition = new RecipeOverviewWithCaloriesDTO(
                1L, "No nutrition", null, null, null
        );
        Map<LocalDate, List<FMPlannedMealDTO>> byDay = Map.of(day, List.of(
                new FMPlannedMealDTO(MealTypeGroupEnum.BREAKFAST.name(), noNutrition),
                meal(MealTypeGroupEnum.LUNCH, 400.0)
        ));

        FMWeeklyMealPlanDTO result = assembler.toWeeklyMealPlanDTO(byDay);

        assertThat(result.days().getFirst().totalCalories()).isEqualTo(400);
    }

    @Test
    void toWeeklyMealPlanDTO_whenNoCalorieNutrient_countsAsZero() {
        LocalDate day = LocalDate.of(2025, 1, 1);
        NutritionDTO proteinOnly = new NutritionDTO(List.of(
                new NutrientDTO("Protein", 30.0, "g", 60.0)
        ));
        RecipeOverviewWithCaloriesDTO noCalories = new RecipeOverviewWithCaloriesDTO(
                1L, "Protein only", null, null, proteinOnly
        );
        Map<LocalDate, List<FMPlannedMealDTO>> byDay = Map.of(day, List.of(
                new FMPlannedMealDTO(MealTypeGroupEnum.BREAKFAST.name(), noCalories)
        ));

        FMWeeklyMealPlanDTO result = assembler.toWeeklyMealPlanDTO(byDay);

        assertThat(result.days().getFirst().totalCalories()).isZero();
    }

    @Test
    void toWeeklyMealPlanDTO_sortsMealsByMealTypeOrder() {
        LocalDate day = LocalDate.of(2025, 1, 1);

        Map<LocalDate, List<FMPlannedMealDTO>> byDay = Map.of(day, List.of(
                meal(MealTypeGroupEnum.SNACK, 100.0),
                meal(MealTypeGroupEnum.DINNER, 100.0),
                meal(MealTypeGroupEnum.BREAKFAST, 100.0),
                meal(MealTypeGroupEnum.LUNCH, 100.0))
        );

        FMWeeklyMealPlanDTO result = assembler.toWeeklyMealPlanDTO(byDay);

        assertThat(result.days().getFirst().meals())
                .extracting(FMPlannedMealDTO::mealType)
                .containsExactly(
                        MealTypeGroupEnum.BREAKFAST.name(),
                        MealTypeGroupEnum.LUNCH.name(),
                        MealTypeGroupEnum.DINNER.name(),
                        MealTypeGroupEnum.SNACK.name()
                );
    }

    @Test
    void toWeeklyMealPlanDTO_sortsDaysChronologically() {
        LocalDate d1 = LocalDate.of(2025, 1, 1);
        LocalDate d2 = LocalDate.of(2025, 1, 2);
        LocalDate d3 = LocalDate.of(2025, 1, 3);

        Map<LocalDate, List<FMPlannedMealDTO>> byDay = new LinkedHashMap<>();
        byDay.put(d3, List.of(meal(MealTypeGroupEnum.BREAKFAST, 100.0)));
        byDay.put(d1, List.of(meal(MealTypeGroupEnum.BREAKFAST, 100.0)));
        byDay.put(d2, List.of(meal(MealTypeGroupEnum.BREAKFAST, 100.0)));

        FMWeeklyMealPlanDTO result = assembler.toWeeklyMealPlanDTO(byDay);

        assertThat(result.days())
                .extracting(FMDayPlanDTO::date)
                .containsExactly(d1, d2, d3);
    }

    private FMPlannedMealDTO meal(MealTypeGroupEnum type, double calories) {
        NutritionDTO nutrition = new NutritionDTO(List.of(
                new NutrientDTO("Calories", calories, "kcal", 0.0)
        ));
        RecipeOverviewWithCaloriesDTO recipe = new RecipeOverviewWithCaloriesDTO(
                1L, "Recipe", null, null, nutrition
        );
        return new FMPlannedMealDTO(type.name(), recipe);
    }
}

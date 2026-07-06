package edu.unizg.foi.diplomski.fbudic21.finemeals.service.assembler;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMDayPlanDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMPlannedMealDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMWeeklyMealPlanDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.RecipeOverviewWithCaloriesDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.MealTypeGroupEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Component
public class WeeklyMealPlanAssemblerImpl implements WeeklyMealPlanAssembler {

    private static final List<String> MEAL_SORTING_ORDER = List.of(
            MealTypeGroupEnum.BREAKFAST.name(),
            MealTypeGroupEnum.LUNCH.name(),
            MealTypeGroupEnum.DINNER.name(),
            MealTypeGroupEnum.SNACK.name()
    );
    private static final String CALORIES_STRING = "Calories";

    @Override
    public FMWeeklyMealPlanDTO toWeeklyMealPlanDTO(Map<LocalDate, List<FMPlannedMealDTO>> byDay) {
        return new FMWeeklyMealPlanDTO(byDay.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new FMDayPlanDTO(
                        e.getKey(),
                        sumCalories(e.getValue()),
                        sortByMealOrder(e.getValue())))
                .toList());
    }

    private Integer sumCalories(List<FMPlannedMealDTO> meals) {
        return meals.stream()
                .mapToInt(m -> extractCaloriesFromDto(m.recipe()))
                .sum();
    }

    private Integer extractCaloriesFromDto(RecipeOverviewWithCaloriesDTO dto) {
        if (dto.nutrition() == null) return 0;
        return dto.nutrition().nutrients().stream()
                .filter(n  -> CALORIES_STRING.equals(n.name()))
                .findFirst()
                .map(n -> (int) Math.round(n.amount()))
                .orElse(0);
    }

    private List<FMPlannedMealDTO> sortByMealOrder(List<FMPlannedMealDTO> meals) {
        return meals.stream()
                .sorted(Comparator.comparingInt(m -> MEAL_SORTING_ORDER.indexOf(m.mealType())))
                .toList();
    }
}

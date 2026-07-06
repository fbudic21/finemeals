package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

public record RecipesCaloriesOverview(
        String mealTypeGroup,
        int targetCalories,
        PlanResultsDTO results
) { }

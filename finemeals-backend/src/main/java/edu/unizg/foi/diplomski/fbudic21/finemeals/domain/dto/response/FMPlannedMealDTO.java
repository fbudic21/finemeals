package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.RecipeOverviewWithCaloriesDTO;

public record FMPlannedMealDTO(
        String mealType,
        RecipeOverviewWithCaloriesDTO recipe
) { }

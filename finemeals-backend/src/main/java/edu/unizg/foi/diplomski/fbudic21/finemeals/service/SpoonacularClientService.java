package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;

import java.util.List;

public interface SpoonacularClientService {
    ComplexSearchResponseDTO getMealsFromSpoonacular(DietEnum diet, List<IntoleranceEnum> intolerances, Integer offset, Integer page);
    RecipeDTO getMealDetails(Long mealId, RecipeDetailOptions recipeDetailOptions);
    PlanResultsDTO getMealsForCalories(MealForCaloriesDTO dto);
}

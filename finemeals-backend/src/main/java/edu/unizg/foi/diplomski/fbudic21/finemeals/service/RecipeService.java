package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.ComplexSearchResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.RecipeDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.RecipeOverviewWithCaloriesDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Recipe;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;

import java.util.List;

public interface RecipeService {
    ComplexSearchResponseDTO fetchRecipes(Integer offset, Integer page, List<IntoleranceEnum> intolerances, DietEnum diet, String username) throws FMException;
    RecipeDTO getRecipeDetails(Long mealId, String username);
    Recipe ensureRecipeExists(RecipeOverviewWithCaloriesDTO dto);
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Nutrients;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Recipe;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.mapper.RecipeMapper;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.RecipeRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.RecipeService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.SpoonacularClientService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecipeServiceImpl implements RecipeService {

    private static final String CALORIES_STRING = "Calories";

    private final SpoonacularClientService spoonacularClientService;
    private final RecipeRepository recipeRepository;
    private final RecipeMapper recipeMapper;
    private final UserService userService;

    @Override
    @Transactional
    public ComplexSearchResponseDTO fetchRecipes(Integer offset, Integer numberOfResults,
                                                 List<IntoleranceEnum> intolerances, DietEnum diet,
                                                 String username) throws FMException {
        userService.requireUserByUsername(username);

        return spoonacularClientService.getMealsFromSpoonacular(diet, intolerances, offset, numberOfResults);
    }

    @Override
    @Transactional
    public RecipeDTO getRecipeDetails(Long mealId, String username) {
        userService.requireUserByUsername(username);

        Recipe existingRecipe = recipeRepository.findById(mealId)
                .orElse(null);

        if (existingRecipe == null || Boolean.TRUE.equals(existingRecipe.getIsStub())) {
            return fetchAndPersist(mealId, existingRecipe);
        }

        return recipeMapper.toDTO(existingRecipe);
    }

    private RecipeDTO fetchAndPersist(Long mealId, Recipe existingRecipe) {
        RecipeDTO recipeDTO = spoonacularClientService.getMealDetails(mealId,
                RecipeDetailOptions.builder().includeNutrition(true).build());

        Recipe recipe = recipeMapper.toEntity(recipeDTO);
        recipe.setIsStub(false);

        recipe.getRecipeNutrients().forEach(n -> n.setRecipe(recipe));
        recipe.getExtendedIngredients().forEach(i -> i.setRecipe(recipe));

        if (existingRecipe != null) {
            recipe.setId(existingRecipe.getId());
        }

        recipeRepository.save(recipe);
        return recipeDTO;
    }

    @Override
    public Recipe ensureRecipeExists(RecipeOverviewWithCaloriesDTO dto) {
        Recipe recipe = recipeRepository.findById(dto.id())
                .orElseGet(() -> {
                    Recipe stub = new Recipe();
                    stub.setId(dto.id());
                    stub.setRecipeTitle(dto.title());
                    stub.setRecipeImageUrl(dto.image());
                    stub.setIsStub(true);
                    stub.setRecipeNutrients(new ArrayList<>());
                    return stub;
                });

        if (Boolean.TRUE.equals(recipe.getIsStub()) && !hasCalories(recipe)) {
            NutrientDTO calorieDTO = findCalorieNutrient(dto);
            if (calorieDTO != null) {
                Nutrients calories = new Nutrients();
                calories.setName(calorieDTO.name());
                calories.setAmount(calorieDTO.amount());
                calories.setUnit(calorieDTO.unit());
                calories.setRecipe(recipe);
                if (recipe.getRecipeNutrients() == null) {
                    recipe.setRecipeNutrients(new ArrayList<>());
                }
                recipe.getRecipeNutrients().add(calories);
            }
        }

        return recipeRepository.save(recipe);
    }

    private boolean hasCalories(Recipe recipe) {
        return recipe.getRecipeNutrients() != null &&
                recipe.getRecipeNutrients().stream()
                        .anyMatch(n -> CALORIES_STRING.equals(n.getName()));
    }

    private NutrientDTO findCalorieNutrient(RecipeOverviewWithCaloriesDTO dto) {
        if (dto.nutrition() == null) return null;
        return dto.nutrition().nutrients().stream()
                .filter(n -> CALORIES_STRING.equals(n.name()))
                .findFirst()
                .orElse(null);
    }
}

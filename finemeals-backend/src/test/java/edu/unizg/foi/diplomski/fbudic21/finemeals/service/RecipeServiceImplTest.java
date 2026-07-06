package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Nutrients;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Recipe;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.RecipeIngredient;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.mapper.RecipeMapper;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.RecipeRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl.RecipeServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RecipeServiceImplTest {

    @Mock
    private SpoonacularClientService spoonacularClientService;

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private RecipeMapper recipeMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private RecipeServiceImpl recipeService;

    private static final String USERNAME = "testusername";
    private static final Long MEAL_ID = 42L;

    @Test
    void fetchRecipes_authenticatesAndDelegatesToSpoonacular() {
        List<IntoleranceEnum> intolerances = List.of();
        ComplexSearchResponseDTO response = mock(ComplexSearchResponseDTO.class);
        when(spoonacularClientService.getMealsFromSpoonacular(null, intolerances, 0, 10))
                .thenReturn(response);

        ComplexSearchResponseDTO result = recipeService.fetchRecipes(0, 10, intolerances, null, USERNAME);

        assertThat(result).isSameAs(response);
        verify(userService).requireUserByUsername(USERNAME);
        verify(spoonacularClientService).getMealsFromSpoonacular(null, intolerances, 0, 10);
    }

    @Test
    void getRecipeDetails_whenRecipeExistsAndNotStub_returnsMappedDto() {
        Recipe existing = new Recipe();
        existing.setId(MEAL_ID);
        existing.setIsStub(false);

        RecipeDTO mapped = mock(RecipeDTO.class);
        when(recipeRepository.findById(MEAL_ID)).thenReturn(Optional.of(existing));
        when(recipeMapper.toDTO(existing)).thenReturn(mapped);

        RecipeDTO result = recipeService.getRecipeDetails(MEAL_ID, USERNAME);

        assertThat(result).isSameAs(mapped);
        verify(userService).requireUserByUsername(USERNAME);
        verify(spoonacularClientService, never()).getMealDetails(any(), any());
    }

    @Test
    void getRecipeDetails_whenRecipeMissing_fetchesPersistsAndWiresBackReferences() {
        when(recipeRepository.findById(MEAL_ID)).thenReturn(Optional.empty());

        RecipeDTO fetched = mock(RecipeDTO.class);
        when(spoonacularClientService.getMealDetails(eq(MEAL_ID), any())).thenReturn(fetched);

        Nutrients nutrient = new Nutrients();
        RecipeIngredient ingredient = new RecipeIngredient();
        Recipe mappedEntity = new Recipe();
        mappedEntity.setRecipeNutrients(new ArrayList<>(List.of(nutrient)));
        mappedEntity.setExtendedIngredients(new ArrayList<>(List.of(ingredient)));
        when(recipeMapper.toEntity(fetched)).thenReturn(mappedEntity);

        RecipeDTO result = recipeService.getRecipeDetails(MEAL_ID, USERNAME);

        assertThat(result).isSameAs(fetched);
        assertThat(mappedEntity.getIsStub()).isFalse();
        assertThat(nutrient.getRecipe()).isSameAs(mappedEntity);
        assertThat(ingredient.getRecipe()).isSameAs(mappedEntity);
        assertThat(mappedEntity.getId()).isNull();
        verify(recipeRepository).save(mappedEntity);
    }

    @Test
    void getRecipeDetails_whenRecipeIsStub_refetchesAndKeepsExistingId() {
        Recipe stub = new Recipe();
        stub.setId(MEAL_ID);
        stub.setIsStub(true);
        when(recipeRepository.findById(MEAL_ID)).thenReturn(Optional.of(stub));

        RecipeDTO fetched = mock(RecipeDTO.class);
        when(spoonacularClientService.getMealDetails(eq(MEAL_ID), any())).thenReturn(fetched);

        Recipe mappedEntity = new Recipe();
        mappedEntity.setId(999L);
        mappedEntity.setRecipeNutrients(new ArrayList<>());
        mappedEntity.setExtendedIngredients(new ArrayList<>());
        when(recipeMapper.toEntity(fetched)).thenReturn(mappedEntity);

        RecipeDTO result = recipeService.getRecipeDetails(MEAL_ID, USERNAME);

        assertThat(result).isSameAs(fetched);
        assertThat(mappedEntity.getId()).isEqualTo(MEAL_ID);
        assertThat(mappedEntity.getIsStub()).isFalse();
        verify(recipeRepository).save(mappedEntity);
    }

    @Test
    void ensureRecipeExists_whenRecipeAlreadyExists_savesWithoutAddingCalories() {
        Recipe existing = new Recipe();
        existing.setId(1L);
        existing.setIsStub(false);
        existing.setRecipeNutrients(new ArrayList<>());
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(recipeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RecipeOverviewWithCaloriesDTO dto = overviewWithCalories();

        Recipe result = recipeService.ensureRecipeExists(dto);

        assertThat(result).isSameAs(existing);
        assertThat(existing.getRecipeNutrients()).isEmpty();
    }

    @Test
    void ensureRecipeExists_whenNewStub_createsStubAndAttachesCalories() {
        when(recipeRepository.findById(1L)).thenReturn(Optional.empty());
        when(recipeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RecipeOverviewWithCaloriesDTO dto = overviewWithCalories();

        Recipe result = recipeService.ensureRecipeExists(dto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getRecipeTitle()).isEqualTo("Recipe 1");
        assertThat(result.getRecipeImageUrl()).isEqualTo("image-1");
        assertThat(result.getIsStub()).isTrue();
        assertThat(result.getRecipeNutrients()).hasSize(1);

        Nutrients calories = result.getRecipeNutrients().getFirst();
        assertThat(calories.getName()).isEqualTo("Calories");
        assertThat(calories.getAmount()).isEqualTo(500.0);
        assertThat(calories.getUnit()).isEqualTo("kcal");
        assertThat(calories.getRecipe()).isSameAs(result);
    }

    @Test
    void ensureRecipeExists_whenStubButDtoHasNoCalorieNutrient_doesNotAddNutrient() {
        when(recipeRepository.findById(1L)).thenReturn(Optional.empty());
        when(recipeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RecipeOverviewWithCaloriesDTO dto = new RecipeOverviewWithCaloriesDTO(
                1L, "Recipe 1", "image1", "jpg", null
        );

        Recipe result = recipeService.ensureRecipeExists(dto);

        assertThat(result.getIsStub()).isTrue();
        assertThat(result.getRecipeNutrients()).isEmpty();
    }

    @Test
    void ensureRecipeExists_whenStubAlreadyHasCalories_doesNotAddAgain() {
        Recipe stub = new Recipe();
        stub.setId(1L);
        stub.setIsStub(true);
        Nutrients existingCalories = new Nutrients();
        existingCalories.setName("Calories");
        stub.setRecipeNutrients(new ArrayList<>(List.of(existingCalories)));
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(stub));
        when(recipeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RecipeOverviewWithCaloriesDTO dto = overviewWithCalories();

        Recipe result = recipeService.ensureRecipeExists(dto);

        assertThat(result.getRecipeNutrients()).hasSize(1);
    }

    private RecipeOverviewWithCaloriesDTO overviewWithCalories() {
        NutritionDTO nutrition = new NutritionDTO(List.of(
                new NutrientDTO("Calories", 500.0, "kcal", 25.0)
        ));
        return new RecipeOverviewWithCaloriesDTO(1L, "Recipe " + 1L, "image-" + 1L, "jpg", nutrition);
    }
}

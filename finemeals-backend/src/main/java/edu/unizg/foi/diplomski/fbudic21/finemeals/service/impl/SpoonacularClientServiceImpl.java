package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.config.SpoonacularConfig;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.SpoonacularClientService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.util.SpoonacularQueryBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SpoonacularClientServiceImpl implements SpoonacularClientService {

    @Qualifier("spoonacularRestClient")
    private final RestClient spoonacularRestClient;

    private final SpoonacularConfig spoonacularConfig;

    @Override
    public ComplexSearchResponseDTO getMealsFromSpoonacular(DietEnum diet,
                                                            List<IntoleranceEnum> intolerances,
                                                            Integer offset, Integer numberOfResults) {
        SpoonacularQueryBuilder builder = new SpoonacularQueryBuilder()
                .numberOfResults(numberOfResults)
                .intolerances(intolerances)
                .offset(offset)
                .diet(diet);

        return spoonacularRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(spoonacularConfig.getEndpoints().get("complex-search"))
                        .queryParams(builder.build())
                        .build())
                .retrieve()
                .body(ComplexSearchResponseDTO.class);
    }

    @Override
    public RecipeDTO getMealDetails(Long mealId, RecipeDetailOptions recipeDetailOptions) {
        SpoonacularQueryBuilder builder = new SpoonacularQueryBuilder()
                .nutrition(recipeDetailOptions.isIncludeNutrition())
                .tasteData(recipeDetailOptions.isIncludeTasteData())
                .winePairing(recipeDetailOptions.isIncludeWinePairing());

        return spoonacularRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(spoonacularConfig.getEndpoints().get("find-by-id"))
                        .queryParams(builder.build())
                        .build(mealId))
                .retrieve()
                .body(RecipeDTO.class);
    }

    @Override
    public PlanResultsDTO getMealsForCalories(MealForCaloriesDTO dto) {
        SpoonacularQueryBuilder builder = new SpoonacularQueryBuilder()
                .minCalories(dto.getMinCalories())
                .maxCalories(dto.getMaxCalories())
                .numberOfResults(dto.getNumberOfMeals())
                .intolerances(dto.getIntolerances())
                .sort(dto.getSortType())
                .diet(dto.getDiet())
                .types(dto.getMealTypes());

        return spoonacularRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(spoonacularConfig.getEndpoints().get("complex-search"))
                        .queryParams(builder.build())
                        .build())
                .retrieve()
                .body(PlanResultsDTO.class);
    }
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

import java.util.List;

public record PlanResultsDTO(
        Long offset,
        Long number,
        Long totalResults,
        List<RecipeOverviewWithCaloriesDTO> results
) {
}

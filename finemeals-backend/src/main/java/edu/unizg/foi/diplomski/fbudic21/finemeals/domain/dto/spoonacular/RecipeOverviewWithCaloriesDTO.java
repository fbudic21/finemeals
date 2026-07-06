package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

public record RecipeOverviewWithCaloriesDTO(
        Long id,
        String title,
        String image,
        String imageType,
        NutritionDTO nutrition
) { }

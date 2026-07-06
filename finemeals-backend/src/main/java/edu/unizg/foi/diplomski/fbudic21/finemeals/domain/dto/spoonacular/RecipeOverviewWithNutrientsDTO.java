package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

public record RecipeOverviewWithNutrientsDTO(
        Long id,
        String fat,
        String carbs,
        String protein,
        Double calories,
        String image,
        String title
) { }

package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

public record NutrientDTO (
        String name,
        Double amount,
        String unit,
        Double percentOfDailyNeeds
) {}

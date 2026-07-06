package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

import java.util.List;

public record NutritionDTO (
        List<NutrientDTO> nutrients
) {}

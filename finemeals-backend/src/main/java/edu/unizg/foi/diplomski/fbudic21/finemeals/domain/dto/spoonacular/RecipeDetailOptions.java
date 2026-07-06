package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RecipeDetailOptions {
    @Builder.Default private final boolean includeNutrition = false;
    @Builder.Default private final boolean includeTasteData = false;
    @Builder.Default private final boolean includeWinePairing = false;
}
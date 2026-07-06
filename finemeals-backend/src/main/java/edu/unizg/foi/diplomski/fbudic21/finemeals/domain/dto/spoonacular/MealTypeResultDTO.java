package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

import java.util.List;

public record MealTypeResultDTO(
        List<ComplexSearchResponseDTO> breakfasts,
        List<ComplexSearchResponseDTO> lunches,
        List<ComplexSearchResponseDTO> dinners,
        List<ComplexSearchResponseDTO> firstSnack,
        List<ComplexSearchResponseDTO> secondSnack
) {
}

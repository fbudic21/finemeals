package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ComplexSearchResponseDTO(
        Integer offset,
        Integer number,
        Integer totalResults,

        @JsonProperty("results") List<SpoonacularMealResponseDTO> meals
) {
}

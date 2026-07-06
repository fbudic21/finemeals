package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SpoonacularMealResponseDTO(
        Long id,
        String title,
        @JsonProperty("image") String imageUrl
) {
}

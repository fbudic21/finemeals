package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.MealTypeGroupEnum;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record FMSwitchMealRequestDTO(
        @NotNull Long mealId,
        @NotNull LocalDate date,
        @NotNull MealTypeGroupEnum mealTypeGroup
) {
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record FMUserMealPreferencesRequestDTO(
        @NotNull Integer numberOfMeals,
        List<IntoleranceEnum> intolerances,
        DietEnum diet
) {
}

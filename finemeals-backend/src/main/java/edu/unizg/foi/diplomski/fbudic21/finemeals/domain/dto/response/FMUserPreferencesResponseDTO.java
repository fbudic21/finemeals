package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;

import java.util.List;

public record FMUserPreferencesResponseDTO(
        Integer numberOfMeals,
        List<IntoleranceEnum> intolerances,
        DietEnum diet
) {
}

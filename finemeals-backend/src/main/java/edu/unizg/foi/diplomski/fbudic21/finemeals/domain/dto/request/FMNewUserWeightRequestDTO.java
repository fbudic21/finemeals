package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request;

import jakarta.validation.constraints.NotNull;

public record FMNewUserWeightRequestDTO(
        @NotNull Double weight
) {
}

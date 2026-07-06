package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request;

import jakarta.validation.constraints.NotBlank;

public record FMLoginRequestDTO(
        @NotBlank String username,
        @NotBlank String password
) {
}

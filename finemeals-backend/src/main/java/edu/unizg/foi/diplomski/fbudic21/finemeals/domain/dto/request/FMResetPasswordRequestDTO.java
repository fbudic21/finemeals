package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record FMResetPasswordRequestDTO(
        @Email @NotBlank String email
) {
}

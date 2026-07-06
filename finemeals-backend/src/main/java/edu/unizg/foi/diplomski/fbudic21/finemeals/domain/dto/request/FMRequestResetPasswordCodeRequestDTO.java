package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import javax.validation.constraints.NotNull;

public record FMRequestResetPasswordCodeRequestDTO(
        @Email @NotBlank String email,
        @NotNull String code,
        @NotBlank String newPassword
) {
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record FMUserRegisterRequestDTO(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @Email @NotBlank String email,
        @NotBlank String username,
        @NotBlank String password
) {
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response;

import lombok.Builder;

@Builder
public record FMRefreshTokenResponseDTO(
        String access,
        String refresh
) {
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response;

import lombok.Builder;

@Builder
public record FMLoginResponseDTO(
        Long userId,
        String access,
        String refresh
) {
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response;

public record FMErrorResponseDTO(
        Integer errorCode,
        String errorMessage
) {
}

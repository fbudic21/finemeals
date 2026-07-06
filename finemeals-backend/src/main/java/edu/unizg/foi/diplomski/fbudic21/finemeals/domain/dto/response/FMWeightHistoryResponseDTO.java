package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response;

import java.time.LocalDate;
import java.util.List;

public record FMWeightHistoryResponseDTO(
        List<WeightPointDTO> userWeights
) {
    public record WeightPointDTO(LocalDate date, Double weight) {}
}

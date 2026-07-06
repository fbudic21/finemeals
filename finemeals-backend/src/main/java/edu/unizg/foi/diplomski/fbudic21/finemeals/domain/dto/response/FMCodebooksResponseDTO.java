package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response;

import lombok.Builder;

import java.util.List;

@Builder
public record FMCodebooksResponseDTO(
        List<FMEnumOptionDTO> activityLevels,
        List<FMEnumOptionDTO> intolerances,
        List<FMEnumOptionDTO> goals,
        List<FMEnumOptionDTO> diets
) {
}

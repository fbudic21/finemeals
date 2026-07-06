package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response;

import java.util.List;

public record FMWeeklyMealPlanDTO(
        List<FMDayPlanDTO> days
) { }

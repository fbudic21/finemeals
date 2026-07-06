package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response;

import java.time.LocalDate;
import java.util.List;

public record FMDayPlanDTO(
        LocalDate date,
        Integer totalCalories,
        List<FMPlannedMealDTO> meals
) { }

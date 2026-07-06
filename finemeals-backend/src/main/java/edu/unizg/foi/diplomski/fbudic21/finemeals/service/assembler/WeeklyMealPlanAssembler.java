package edu.unizg.foi.diplomski.fbudic21.finemeals.service.assembler;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMPlannedMealDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMWeeklyMealPlanDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface WeeklyMealPlanAssembler {
    FMWeeklyMealPlanDTO toWeeklyMealPlanDTO(Map<LocalDate, List<FMPlannedMealDTO>> byDay);
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMSwitchMealRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMPlannedMealDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMWeeklyMealPlanDTO;

public interface MealPlanService {
    FMWeeklyMealPlanDTO generateMealPlan(String username);
    FMWeeklyMealPlanDTO getUserMealPlan(String username);
    FMPlannedMealDTO replaceMeal(FMSwitchMealRequestDTO request, String username);
}

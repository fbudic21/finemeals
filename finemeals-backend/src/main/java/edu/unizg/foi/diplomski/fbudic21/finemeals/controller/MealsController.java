package edu.unizg.foi.diplomski.fbudic21.finemeals.controller;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMSwitchMealRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMPlannedMealDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMWeeklyMealPlanDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.FMAuthenticationPrincipal;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.MealPlanService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.RecipeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/meals")
@RequiredArgsConstructor
public class MealsController {

    private final RecipeService recipeService;
    private final MealPlanService mealPlanService;

    @GetMapping
    public ResponseEntity<ComplexSearchResponseDTO> getMeals(
            @RequestParam(name = "offset") Integer offset,
            @RequestParam(name = "number") Integer number,
            @RequestParam(name = "intolerances", required = false) List<IntoleranceEnum> intolerances,
            @RequestParam(name = "diet", required = false) DietEnum diet,
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {
        return ResponseEntity.ok(recipeService.fetchRecipes(offset, number, intolerances, diet, fmAuthenticationPrincipal.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecipeDTO> getMealDetails(
            @PathVariable("id") Long mealId,
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {
        return ResponseEntity.ok(recipeService.getRecipeDetails(mealId, fmAuthenticationPrincipal.getUsername()));
    }

    @PostMapping("/plan")
    public ResponseEntity<FMWeeklyMealPlanDTO> generateWeeklyMealPlan(
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {
        return ResponseEntity.ok(mealPlanService.generateMealPlan(fmAuthenticationPrincipal.getUsername()));
    }

    @GetMapping("/plan")
    public ResponseEntity<FMWeeklyMealPlanDTO> getUserMealPlan(
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {
        return ResponseEntity.ok(mealPlanService.getUserMealPlan(fmAuthenticationPrincipal.getUsername()));
    }

    @PatchMapping("/plan/meal")
    public ResponseEntity<FMPlannedMealDTO> replaceMeal(
            @RequestBody @Valid FMSwitchMealRequestDTO request,
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {
        return ResponseEntity.ok(mealPlanService.replaceMeal(request, fmAuthenticationPrincipal.getUsername()));
    }
}

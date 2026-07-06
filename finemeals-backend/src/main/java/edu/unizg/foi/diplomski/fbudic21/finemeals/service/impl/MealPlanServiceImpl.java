package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMSwitchMealRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMPlannedMealDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMWeeklyMealPlanDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.mapper.RecipeMapper;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.UserMealsRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.MealPlanService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.RecipeService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.SpoonacularClientService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.UserService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.assembler.WeeklyMealPlanAssembler;
import edu.unizg.foi.diplomski.fbudic21.finemeals.util.MealCalorieDistributor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class MealPlanServiceImpl implements MealPlanService {

    private static final Integer NUMBER_OF_MEALS_PER_MEAL_TYPE = 7;

    private final SpoonacularClientService spoonacularClientService;
    private final WeeklyMealPlanAssembler weeklyMealPlanAssembler;
    private final UserMealsRepository userMealsRepository;
    private final RecipeService recipeService;
    private final SecureRandom secureRandom;
    private final RecipeMapper recipeMapper;
    private final UserService userService;

    @Override
    @Transactional
    public FMWeeklyMealPlanDTO generateMealPlan(String username) {
        log.info("MealPlanService.generateMealPlan, START");
        User user = userService.requireUserByUsername(username);

        MealPreferences mealPreferences = user.getUserMealPreferences();
        if (mealPreferences == null || mealPreferences.getNumberOfMeals() == null) {
            log.info("MealPlanServiceImpl.generateMealPlan: user has not set number of meals per day");
            throw new FMException(FMErrorCodes.NOT_VALID_PREFERENCES);
        }
        if (user.getUserCalories().isEmpty()) {
            log.info("MealPlanServiceImpl.generateMealPlan: user has not set preferences - calories are empty");
            throw new FMException(FMErrorCodes.NO_USER_WEIGHT);
        }

        Integer numberOfMeals = user.getUserMealPreferences().getNumberOfMeals();
        double tdee = user.getUserCalories().getLast().getDailyCalories();

        List<MealForCaloriesDTO> mealRequests = MealCalorieDistributor.buildMealRequests(numberOfMeals, tdee, user.getUserMealPreferences());

        List<RecipesCaloriesOverview> meals = mealRequests.stream()
                        .map(this::createRecipeCalorieOverview)
                        .toList();

        populateMoreIfNeeded(meals);

        return saveAndBuild(meals, user);
    }

    @Override
    @Transactional(readOnly = true)
    public FMWeeklyMealPlanDTO getUserMealPlan(String username) {
        User user = userService.requireUserByUsername(username);

        List<UserRecipes> userRecipes = userMealsRepository.getUserRecipesByUserId(user.getId());
        if (userRecipes.isEmpty()) return weeklyMealPlanAssembler.toWeeklyMealPlanDTO(new LinkedHashMap<>());

        LocalDate lastRecipeDate = userRecipes.stream()
                .map(UserRecipes::getRecipeDate)
                .max(Comparator.naturalOrder())
                .orElseThrow();

        if (LocalDate.now().isAfter(lastRecipeDate)) {
            return weeklyMealPlanAssembler.toWeeklyMealPlanDTO(new LinkedHashMap<>());
        }

        Map<LocalDate, List<FMPlannedMealDTO>> byDay = new LinkedHashMap<>();

        for (UserRecipes ur : userRecipes) {
            byDay.computeIfAbsent(ur.getRecipeDate(), _ -> new ArrayList<>())
                    .add(new FMPlannedMealDTO(ur.getMealType().name(), recipeMapper.toOverviewDTO(ur.getRecipe())));
        }

        return weeklyMealPlanAssembler.toWeeklyMealPlanDTO(byDay);
    }

    @Override
    @Transactional
    public FMPlannedMealDTO replaceMeal(FMSwitchMealRequestDTO request, String username) {
        User user = userService.requireUserByUsername(username);

        UserRecipes userRecipeToSwitch = userMealsRepository
                .getUserRecipeByUserIdAndRecipeIdAndMealTypeAndDate(
                        user.getId(), request.mealId(), request.mealTypeGroup().name(), request.date())
                .orElseThrow(() -> {
                    log.error("MealPlanServiceImpl.switchMeal: meal not found, recipeId: {}, username: {}",
                            request.mealId(), username);
                    return new FMException(FMErrorCodes.RECIPE_NOT_FOUND);
                });

        MealPreferences mealPreferences = user.getUserMealPreferences();
        if (mealPreferences == null || mealPreferences.getNumberOfMeals() == null) {
            log.info("MealPlanServiceImpl.switchMeal: user has not set number of meals per day");
            throw new FMException(FMErrorCodes.NOT_VALID_PREFERENCES);
        }

        MealForCaloriesDTO dto = MealCalorieDistributor.buildDtoForReplacingMeal(userRecipeToSwitch, user.getUserMealPreferences());
        PlanResultsDTO newRecipesResponse = spoonacularClientService.getMealsForCalories(dto);

        if (newRecipesResponse.results() == null || newRecipesResponse.results().isEmpty()) {
            log.warn("MealPlanSErviceIimpl.switchMeal: no replacement meal has been found");
            throw new FMException(FMErrorCodes.NO_REPLACEMENT_MEAL);
        }

        RecipeOverviewWithCaloriesDTO replacementRecipeDTO = newRecipesResponse.results().stream()
                .filter(r -> !r.id().equals(request.mealId()))
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("MealPlanSErviceIimpl.switchMeal: no replacement meal has been found");
                    return new FMException(FMErrorCodes.NO_REPLACEMENT_MEAL);
                });

        Recipe replacementRecipe = recipeService.ensureRecipeExists(replacementRecipeDTO);

        userRecipeToSwitch.setRecipe(replacementRecipe);
        userMealsRepository.save(userRecipeToSwitch);

        return new FMPlannedMealDTO(userRecipeToSwitch.getMealType().name(), recipeMapper.toOverviewDTO(replacementRecipe));
    }

    private FMWeeklyMealPlanDTO saveAndBuild(List<RecipesCaloriesOverview> meals, User user) {
        userMealsRepository.deleteByUser(user);

        Map<LocalDate, List<FMPlannedMealDTO>> byDay = new LinkedHashMap<>();
        List<UserRecipes> rows = new ArrayList<>();

        for (RecipesCaloriesOverview slot : meals) {
            int targetCalories = slot.targetCalories();
            MealTypeGroupEnum mealType = MealTypeGroupEnum.valueOf(slot.mealTypeGroup());
            LocalDate date = LocalDate.now();

            for (RecipeOverviewWithCaloriesDTO dto : slot.results().results()) {
                Recipe recipe = recipeService.ensureRecipeExists(dto);

                UserRecipes row = new UserRecipes();
                row.setUser(user);
                row.setRecipe(recipe);
                row.setRecipeDate(date);
                row.setMealType(mealType);
                row.setTargetCalories(targetCalories);
                rows.add(row);

                byDay.computeIfAbsent(date, _ -> new ArrayList<>())
                        .add(new FMPlannedMealDTO(mealType.name(), dto));
                date = date.plusDays(1);
            }
        }

        userMealsRepository.saveAll(rows);
        return weeklyMealPlanAssembler.toWeeklyMealPlanDTO(byDay);
    }

    private void populateMoreIfNeeded(List<RecipesCaloriesOverview> meals) {
        for (RecipesCaloriesOverview recipesForMealType : meals) {
            while (recipesForMealType.results().results().size() < NUMBER_OF_MEALS_PER_MEAL_TYPE) {
                duplicateOneOfMeals(recipesForMealType);
            }
        }
    }

    private void duplicateOneOfMeals(RecipesCaloriesOverview recipesForMealType) {
        int length = recipesForMealType.results().results().size();

        int recipeIndexForDuplication = secureRandom.nextInt(0, length);

        RecipeOverviewWithCaloriesDTO recipeForDuplication = recipesForMealType.results().results().get(recipeIndexForDuplication);

        recipesForMealType.results().results().add(recipeForDuplication);
    }

    private RecipesCaloriesOverview createRecipeCalorieOverview(MealForCaloriesDTO req) {
        return new RecipesCaloriesOverview(
                req.getMealTypeGroup(),
                extractTargetCalories(req),
                spoonacularClientService.getMealsForCalories(req));
    }

    private int extractTargetCalories(MealForCaloriesDTO dto) {
        return (dto.getMaxCalories() + dto.getMinCalories()) / 2;
    }
}

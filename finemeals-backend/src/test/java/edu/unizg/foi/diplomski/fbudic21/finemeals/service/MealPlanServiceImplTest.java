package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMSwitchMealRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMPlannedMealDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMWeeklyMealPlanDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.MealForCaloriesDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.PlanResultsDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.RecipeOverviewWithCaloriesDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.MealTypeGroupEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.mapper.RecipeMapper;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.UserMealsRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.assembler.WeeklyMealPlanAssembler;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl.MealPlanServiceImpl;
import edu.unizg.foi.diplomski.fbudic21.finemeals.util.MealCalorieDistributor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MealPlanServiceImplTest {

    @Mock
    private WeeklyMealPlanAssembler weeklyMealPlanAssembler;

    @Mock
    private SpoonacularClientService spoonacularClientService;

    @Mock
    private UserMealsRepository userMealsRepository;

    @Mock
    private RecipeService recipeService;

    @Mock
    private SecureRandom secureRandom;

    @Mock
    private RecipeMapper recipeMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private MealPlanServiceImpl mealPlanService;

    private static final String USERNAME = "testusername";

    @Test
    void generateMealPlan_whenMealPreferencesNull_throwsNotValidPreferences() {
        User user = new User();
        user.setUserMealPreferences(null);
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        assertThatThrownBy(() -> mealPlanService.generateMealPlan(USERNAME))
                .isInstanceOf(FMException.class)
                .extracting("errorCode")
                .isEqualTo(FMErrorCodes.NOT_VALID_PREFERENCES.getErrorCode());
    }

    @Test
    void generateMealPlan_whenNumberOfMealsNull_throwsNotValidPreferences() {
        User user = new User();
        MealPreferences prefs = new MealPreferences();
        prefs.setNumberOfMeals(null);
        user.setUserMealPreferences(prefs);
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        assertThatThrownBy(() -> mealPlanService.generateMealPlan(USERNAME))
                .isInstanceOf(FMException.class)
                .extracting("errorCode")
                .isEqualTo(FMErrorCodes.NOT_VALID_PREFERENCES.getErrorCode());
    }

    @Test
    void generateMealPlan_whenCaloriesEmpty_throwsNoUserWeight() {
        User user = new User();
        MealPreferences prefs = new MealPreferences();
        prefs.setNumberOfMeals(3);
        user.setUserMealPreferences(prefs);
        user.setUserCalories(new ArrayList<>());
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        assertThatThrownBy(() -> mealPlanService.generateMealPlan(USERNAME))
                .isInstanceOf(FMException.class)
                .extracting("errorCode")
                .isEqualTo(FMErrorCodes.NO_USER_WEIGHT.getErrorCode());
    }

    @Test
    void generateMealPlan_happyPath_duplicatesUpToSevenAndSavesPlan() {
        User user = userWithPreferences();
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        MealForCaloriesDTO req = mock(MealForCaloriesDTO.class);
        when(req.getMealTypeGroup()).thenReturn(MealTypeGroupEnum.BREAKFAST.name());
        when(req.getMaxCalories()).thenReturn(600);
        when(req.getMinCalories()).thenReturn(400);

        PlanResultsDTO results = planResults(new ArrayList<>(List.of(
                overview(1L, "Eggs"),
                overview(2L, "Oats"))));

        FMWeeklyMealPlanDTO expectedPlan = new FMWeeklyMealPlanDTO(List.of());

        try (MockedStatic<MealCalorieDistributor> distributor = mockStatic(MealCalorieDistributor.class)) {
            distributor.when(() -> MealCalorieDistributor.buildMealRequests(anyInt(), anyDouble(), any()))
                    .thenReturn(List.of(req));

            when(spoonacularClientService.getMealsForCalories(any())).thenReturn(results);
            when(secureRandom.nextInt(anyInt(), anyInt())).thenReturn(0);
            when(recipeService.ensureRecipeExists(any())).thenReturn(new Recipe());
            when(weeklyMealPlanAssembler.toWeeklyMealPlanDTO(any())).thenReturn(expectedPlan);

            FMWeeklyMealPlanDTO actual = mealPlanService.generateMealPlan(USERNAME);

            assertThat(actual).isSameAs(expectedPlan);
        }

        verify(userMealsRepository).deleteByUser(user);
        verify(secureRandom, org.mockito.Mockito.times(5)).nextInt(anyInt(), anyInt());

        ArgumentCaptor<List<UserRecipes>> rowsCaptor = ArgumentCaptor.captor();
        verify(userMealsRepository).saveAll(rowsCaptor.capture());

        List<UserRecipes> rows = rowsCaptor.getValue();
        assertThat(rows).hasSize(7);
        assertThat(rows).allSatisfy(r -> {
            assertThat(r.getUser()).isSameAs(user);
            assertThat(r.getMealType()).isEqualTo(MealTypeGroupEnum.BREAKFAST);
            assertThat(r.getTargetCalories()).isEqualTo(500.0);
        });
        assertThat(rows.getFirst().getRecipeDate()).isEqualTo(LocalDate.now());
        assertThat(rows.getLast().getRecipeDate()).isEqualTo(LocalDate.now().plusDays(6));
    }

    @Test
    void generateMealPlan_whenAlreadySevenRecipes_doesNotDuplicate() {
        User user = userWithPreferences();
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        MealForCaloriesDTO req = mock(MealForCaloriesDTO.class);
        when(req.getMealTypeGroup()).thenReturn(MealTypeGroupEnum.LUNCH.name());
        when(req.getMaxCalories()).thenReturn(800);
        when(req.getMinCalories()).thenReturn(600);

        List<RecipeOverviewWithCaloriesDTO> seven = new ArrayList<>();
        for (long i = 1; i <= 7; i++) {
            seven.add(overview(i, "Meal " + i));
        }

        try (MockedStatic<MealCalorieDistributor> distributor = mockStatic(MealCalorieDistributor.class)) {
            distributor.when(() -> MealCalorieDistributor.buildMealRequests(anyInt(), anyDouble(), any()))
                    .thenReturn(List.of(req));

            when(spoonacularClientService.getMealsForCalories(any())).thenReturn(planResults(seven));
            when(recipeService.ensureRecipeExists(any())).thenReturn(new Recipe());
            when(weeklyMealPlanAssembler.toWeeklyMealPlanDTO(any()))
                    .thenReturn(new FMWeeklyMealPlanDTO(List.of()));

            mealPlanService.generateMealPlan(USERNAME);
        }

        verify(secureRandom, never()).nextInt(anyInt(), anyInt());

        ArgumentCaptor<List<UserRecipes>> rowsCaptor = ArgumentCaptor.captor();
        verify(userMealsRepository).saveAll(rowsCaptor.capture());
        assertThat(rowsCaptor.getValue()).hasSize(7);
    }

    @Test
    void getUserMealPlan_whenNoUserRecipes_returnsEmptyPlan() {
        User user = new User();
        user.setId(1L);
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);
        when(userMealsRepository.getUserRecipesByUserId(1L)).thenReturn(List.of());

        FMWeeklyMealPlanDTO emptyPlan = new FMWeeklyMealPlanDTO(List.of());
        when(weeklyMealPlanAssembler.toWeeklyMealPlanDTO(any())).thenReturn(emptyPlan);

        assertThat(mealPlanService.getUserMealPlan(USERNAME)).isSameAs(emptyPlan);

        ArgumentCaptor<Map<LocalDate, List<FMPlannedMealDTO>>> mapCaptor = ArgumentCaptor.captor();
        verify(weeklyMealPlanAssembler).toWeeklyMealPlanDTO(mapCaptor.capture());
        assertThat(mapCaptor.getValue()).isEmpty();
    }

    @Test
    void getUserMealPlan_whenPlanIsInThePast_returnsEmptyPlan() {
        User user = new User();
        user.setId(1L);
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        UserRecipes stale = userRecipe(10L, LocalDate.now().minusDays(1), MealTypeGroupEnum.BREAKFAST, new Recipe());
        when(userMealsRepository.getUserRecipesByUserId(1L)).thenReturn(List.of(stale));

        FMWeeklyMealPlanDTO emptyPlan = new FMWeeklyMealPlanDTO(List.of());
        when(weeklyMealPlanAssembler.toWeeklyMealPlanDTO(any())).thenReturn(emptyPlan);

        assertThat(mealPlanService.getUserMealPlan(USERNAME)).isSameAs(emptyPlan);

        ArgumentCaptor<Map<LocalDate, List<FMPlannedMealDTO>>> mapCaptor = ArgumentCaptor.captor();
        verify(weeklyMealPlanAssembler).toWeeklyMealPlanDTO(mapCaptor.capture());
        assertThat(mapCaptor.getValue()).isEmpty();
    }

    @Test
    void getUserMealPlan_whenRecipesPresent_groupsByDay() {
        User user = new User();
        user.setId(1L);
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        Recipe recipeA = new Recipe();
        recipeA.setId(1L);
        Recipe recipeB = new Recipe();
        recipeB.setId(2L);

        LocalDate today = LocalDate.now();
        UserRecipes ur1 = userRecipe(100L, today, MealTypeGroupEnum.BREAKFAST, recipeA);
        UserRecipes ur2 = userRecipe(101L, today, MealTypeGroupEnum.LUNCH, recipeB);
        when(userMealsRepository.getUserRecipesByUserId(1L)).thenReturn(List.of(ur1, ur2));

        RecipeOverviewWithCaloriesDTO dtoA = overview(1L, "A");
        RecipeOverviewWithCaloriesDTO dtoB = overview(2L, "B");
        when(recipeMapper.toOverviewDTO(recipeA)).thenReturn(dtoA);
        when(recipeMapper.toOverviewDTO(recipeB)).thenReturn(dtoB);

        FMWeeklyMealPlanDTO plan = new FMWeeklyMealPlanDTO(List.of());
        when(weeklyMealPlanAssembler.toWeeklyMealPlanDTO(any())).thenReturn(plan);

        assertThat(mealPlanService.getUserMealPlan(USERNAME)).isSameAs(plan);

        ArgumentCaptor<Map<LocalDate, List<FMPlannedMealDTO>>> mapCaptor = ArgumentCaptor.captor();
        verify(weeklyMealPlanAssembler).toWeeklyMealPlanDTO(mapCaptor.capture());

        Map<LocalDate, List<FMPlannedMealDTO>> byDay = mapCaptor.getValue();
        assertThat(byDay).containsOnlyKeys(today);
        assertThat(byDay.get(today)).containsExactly(
                new FMPlannedMealDTO(MealTypeGroupEnum.BREAKFAST.name(), dtoA),
                new FMPlannedMealDTO(MealTypeGroupEnum.LUNCH.name(), dtoB));
    }

    @Test
    void replaceMeal_whenMealNotFound_throwsRecipeNotFound() {
        User user = new User();
        user.setId(1L);
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        FMSwitchMealRequestDTO request = switchRequest();
        when(userMealsRepository.getUserRecipeByUserIdAndRecipeIdAndMealTypeAndDate(
                eq(1L), eq(5L), eq(MealTypeGroupEnum.DINNER.name()), any()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> mealPlanService.replaceMeal(request, USERNAME))
                .isInstanceOf(FMException.class)
                .extracting("errorCode")
                .isEqualTo(FMErrorCodes.RECIPE_NOT_FOUND.getErrorCode());
    }

    @Test
    void replaceMeal_whenPreferencesInvalid_throwsNotValidPreferences() {
        User user = new User();
        user.setId(1L);
        user.setUserMealPreferences(null);
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        UserRecipes existing = userRecipe(7L, LocalDate.now(), MealTypeGroupEnum.DINNER, new Recipe());
        FMSwitchMealRequestDTO request = switchRequest();
        when(userMealsRepository.getUserRecipeByUserIdAndRecipeIdAndMealTypeAndDate(
                eq(1L), eq(5L), eq(MealTypeGroupEnum.DINNER.name()), any()))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> mealPlanService.replaceMeal(request, USERNAME))
                .isInstanceOf(FMException.class)
                .extracting("errorCode")
                .isEqualTo(FMErrorCodes.NOT_VALID_PREFERENCES.getErrorCode());
    }

    @Test
    void replaceMeal_whenNoResults_throwsNoReplacementMeal() {
        User user = userWithPreferences();
        user.setId(1L);
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        UserRecipes existing = userRecipe(7L, LocalDate.now(), MealTypeGroupEnum.DINNER, new Recipe());
        FMSwitchMealRequestDTO request = switchRequest();
        when(userMealsRepository.getUserRecipeByUserIdAndRecipeIdAndMealTypeAndDate(
                eq(1L), eq(5L), eq(MealTypeGroupEnum.DINNER.name()), any()))
                .thenReturn(Optional.of(existing));

        try (MockedStatic<MealCalorieDistributor> distributor = mockStatic(MealCalorieDistributor.class)) {
            distributor.when(() -> MealCalorieDistributor.buildDtoForReplacingMeal(any(), any()))
                    .thenReturn(mock(MealForCaloriesDTO.class));
            when(spoonacularClientService.getMealsForCalories(any()))
                    .thenReturn(planResults(new ArrayList<>()));

            assertThatThrownBy(() -> mealPlanService.replaceMeal(request, USERNAME))
                    .isInstanceOf(FMException.class)
                    .extracting("errorCode")
                    .isEqualTo(FMErrorCodes.NO_REPLACEMENT_MEAL.getErrorCode());
        }
    }

    @Test
    void replaceMeal_whenOnlySameMealReturned_throwsNoReplacementMeal() {
        User user = userWithPreferences();
        user.setId(1L);
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        UserRecipes existing = userRecipe(7L, LocalDate.now(), MealTypeGroupEnum.DINNER, new Recipe());
        FMSwitchMealRequestDTO request = switchRequest();
        when(userMealsRepository.getUserRecipeByUserIdAndRecipeIdAndMealTypeAndDate(
                eq(1L), eq(5L), eq(MealTypeGroupEnum.DINNER.name()), any()))
                .thenReturn(Optional.of(existing));

        try (MockedStatic<MealCalorieDistributor> distributor = mockStatic(MealCalorieDistributor.class)) {
            distributor.when(() -> MealCalorieDistributor.buildDtoForReplacingMeal(any(), any()))
                    .thenReturn(mock(MealForCaloriesDTO.class));
            when(spoonacularClientService.getMealsForCalories(any()))
                    .thenReturn(planResults(new ArrayList<>(List.of(overview(5L, "Same")))));

            assertThatThrownBy(() -> mealPlanService.replaceMeal(request, USERNAME))
                    .isInstanceOf(FMException.class)
                    .extracting("errorCode")
                    .isEqualTo(FMErrorCodes.NO_REPLACEMENT_MEAL.getErrorCode());
        }
    }

    @Test
    void replaceMeal_happyPath_replacesAndReturnsNewMeal() {
        User user = userWithPreferences();
        user.setId(1L);
        when(userService.requireUserByUsername(USERNAME)).thenReturn(user);

        UserRecipes existing = userRecipe(7L, LocalDate.now(), MealTypeGroupEnum.DINNER, new Recipe());
        FMSwitchMealRequestDTO request = switchRequest();
        when(userMealsRepository.getUserRecipeByUserIdAndRecipeIdAndMealTypeAndDate(
                eq(1L), eq(5L), eq(MealTypeGroupEnum.DINNER.name()), any()))
                .thenReturn(Optional.of(existing));

        RecipeOverviewWithCaloriesDTO replacementDto = overview(9L, "New Dinner");
        Recipe replacementRecipe = new Recipe();
        replacementRecipe.setId(9L);
        RecipeOverviewWithCaloriesDTO mappedBack = overview(9L, "New Dinner");

        try (MockedStatic<MealCalorieDistributor> distributor = mockStatic(MealCalorieDistributor.class)) {
            distributor.when(() -> MealCalorieDistributor.buildDtoForReplacingMeal(any(), any()))
                    .thenReturn(mock(MealForCaloriesDTO.class));
            when(spoonacularClientService.getMealsForCalories(any()))
                    .thenReturn(planResults(new ArrayList<>(List.of(overview(5L, "Same"), replacementDto))));
            when(recipeService.ensureRecipeExists(replacementDto)).thenReturn(replacementRecipe);
            when(recipeMapper.toOverviewDTO(replacementRecipe)).thenReturn(mappedBack);

            FMPlannedMealDTO result = mealPlanService.replaceMeal(request, USERNAME);

            assertThat(result.mealType()).isEqualTo(MealTypeGroupEnum.DINNER.name());
            assertThat(result.recipe()).isSameAs(mappedBack);
        }

        assertThat(existing.getRecipe()).isSameAs(replacementRecipe);
        verify(userMealsRepository).save(existing);
    }

    private User userWithPreferences() {
        User user = new User();
        MealPreferences prefs = new MealPreferences();
        prefs.setNumberOfMeals(3);
        user.setUserMealPreferences(prefs);

        Calories calories = new Calories();
        calories.setDailyCalories(2000.0);
        user.setUserCalories(new ArrayList<>(List.of(calories)));
        return user;
    }

    private UserRecipes userRecipe(Long id, LocalDate date, MealTypeGroupEnum type, Recipe recipe) {
        UserRecipes ur = new UserRecipes();
        ur.setId(id);
        ur.setRecipeDate(date);
        ur.setMealType(type);
        ur.setRecipe(recipe);
        return ur;
    }

    private RecipeOverviewWithCaloriesDTO overview(Long id, String title) {
        return new RecipeOverviewWithCaloriesDTO(id, title, null, null, null);
    }

    private PlanResultsDTO planResults(List<RecipeOverviewWithCaloriesDTO> results) {
        return new PlanResultsDTO(0L, (long) results.size(), (long) results.size(), results);
    }

    private FMSwitchMealRequestDTO switchRequest() {
        return new FMSwitchMealRequestDTO(5L, LocalDate.now(), MealTypeGroupEnum.DINNER);
    }
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Calories;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Weight;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.ActivityLevelEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.GoalEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.SexEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.CaloriesRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl.CaloriesServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class CaloriesServiceImplTest {

    private static final double TOLERANCE = 1e-6;

    @Mock
    private CaloriesRepository caloriesRepository;

    @InjectMocks
    private CaloriesServiceImpl caloriesService;

    private User buildUser(SexEnum sex,
                           double height,
                           int ageYears,
                           ActivityLevelEnum activityLevel,
                           List<Weight> weights) {
        User user = new User();
        user.setSex(sex);
        user.setHeight(height);
        user.setBirthDate(LocalDate.now().minusYears(ageYears));
        user.setActivityLevel(activityLevel);
        user.setUserWeights(weights);
        user.setUserCalories(new ArrayList<>());
        return user;
    }

    private Weight weight(double value, LocalDateTime tstamp) {
        Weight w = new Weight();
        w.setUserWeight(value);
        w.setTstamp(tstamp);
        return w;
    }

    @Test
    void calculateAndSaveUserCalories_withValidUser_shouldSaveCaloriesAndAddToUser() throws FMException {
        User user = buildUser(SexEnum.MALE, 178.0, 28, ActivityLevelEnum.MODERATE_EXERCISE,
                List.of(weight(85.0, LocalDateTime.now())));

        caloriesService.calculateAndSaveUserCalories(user, GoalEnum.MAINTAIN_WEIGHT);

        ArgumentCaptor<Calories> captor = ArgumentCaptor.forClass(Calories.class);
        verify(caloriesRepository).save(captor.capture());

        Calories saved = captor.getValue();
        assertThat(saved).isNotNull();
        assertThat(user.getUserCalories()).containsExactly(saved);
    }

    @Test
    void calculateAndSaveUserCalories_computesRmrCorrectly() throws FMException {
        User user = buildUser(SexEnum.MALE, 178.0, 28, ActivityLevelEnum.MODERATE_EXERCISE,
                List.of(weight(85.0, LocalDateTime.now())));

        caloriesService.calculateAndSaveUserCalories(user, GoalEnum.MAINTAIN_WEIGHT);

        ArgumentCaptor<Calories> captor = ArgumentCaptor.forClass(Calories.class);
        verify(caloriesRepository).save(captor.capture());
        assertThat(captor.getValue().getRmr()).isEqualTo(1827.5, within(TOLERANCE));
    }

    @Test
    void calculateAndSaveUserCalories_forMaintainGoal_setsDailyCaloriesToTdee() throws FMException {
        User user = buildUser(SexEnum.MALE, 178.0, 28, ActivityLevelEnum.MODERATE_EXERCISE,
                List.of(weight(85.0, LocalDateTime.now())));

        double expectedRmr = 1827.5;
        double expectedTdee = expectedRmr * ActivityLevelEnum.MODERATE_EXERCISE.getValue();

        caloriesService.calculateAndSaveUserCalories(user, GoalEnum.MAINTAIN_WEIGHT);

        ArgumentCaptor<Calories> captor = ArgumentCaptor.forClass(Calories.class);
        verify(caloriesRepository).save(captor.capture());
        assertThat(captor.getValue().getDailyCalories()).isEqualTo(expectedTdee, within(TOLERANCE));
    }

    @Test
    void calculateAndSaveUserCalories_whenTargetBelowFloor_clampsToSexMinimum() throws FMException {
        User user = buildUser(SexEnum.FEMALE, 150.0, 30, ActivityLevelEnum.SEDENTARY,
                List.of(weight(50.0, LocalDateTime.now())));

        caloriesService.calculateAndSaveUserCalories(user, GoalEnum.NORMAL_LOSS);

        ArgumentCaptor<Calories> captor = ArgumentCaptor.forClass(Calories.class);
        verify(caloriesRepository).save(captor.capture());
        assertThat(captor.getValue().getDailyCalories())
                .isEqualTo(SexEnum.FEMALE.getMinDailyCalories(), within(TOLERANCE));
    }

    @Test
    void calculateAndSaveUserCalories_setsGoalAndUserOnCalories() throws FMException {
        User user = buildUser(SexEnum.MALE, 178.0, 28, ActivityLevelEnum.MODERATE_EXERCISE,
                List.of(weight(85.0, LocalDateTime.now())));

        caloriesService.calculateAndSaveUserCalories(user, GoalEnum.SLOW_GAIN);

        ArgumentCaptor<Calories> captor = ArgumentCaptor.forClass(Calories.class);
        verify(caloriesRepository).save(captor.capture());

        Calories saved = captor.getValue();
        assertThat(saved.getGoal()).isEqualTo(GoalEnum.SLOW_GAIN);
        assertThat(saved.getUser()).isSameAs(user);
    }

    @Test
    void calculateAndSaveUserCalories_usesLatestWeightByTimestamp() throws FMException {
        LocalDateTime now = LocalDateTime.now();
        List<Weight> weights = List.of(
                weight(70.0, now.minusDays(10)),
                weight(90.0, now),
                weight(80.0, now.minusDays(5))
        );
        User user = buildUser(SexEnum.MALE, 178.0, 28, ActivityLevelEnum.MODERATE_EXERCISE, weights);

        caloriesService.calculateAndSaveUserCalories(user, GoalEnum.MAINTAIN_WEIGHT);

        ArgumentCaptor<Calories> captor = ArgumentCaptor.forClass(Calories.class);
        verify(caloriesRepository).save(captor.capture());
        assertThat(captor.getValue().getRmr()).isEqualTo(1877.5, within(TOLERANCE));
    }

    @Test
    void calculateAndSaveUserCalories_appliesActivityLevelMultiplierToTdee() throws FMException {
        User user = buildUser(SexEnum.MALE, 178.0, 28, ActivityLevelEnum.VERY_INTENSE_TRAINING,
                List.of(weight(85.0, LocalDateTime.now())));

        double expectedTdee = 1827.5 * ActivityLevelEnum.VERY_INTENSE_TRAINING.getValue();

        caloriesService.calculateAndSaveUserCalories(user, GoalEnum.MAINTAIN_WEIGHT);

        ArgumentCaptor<Calories> captor = ArgumentCaptor.forClass(Calories.class);
        verify(caloriesRepository).save(captor.capture());
        assertThat(captor.getValue().getDailyCalories()).isEqualTo(expectedTdee, within(TOLERANCE));
    }

    @Test
    void calculateAndSaveUserCalories_whenNoUserWeight_shouldThrowNoUserWeightException() {
        User user = buildUser(SexEnum.MALE, 178.0, 28, ActivityLevelEnum.MODERATE_EXERCISE,
                new ArrayList<>());

        assertThatThrownBy(() -> caloriesService.calculateAndSaveUserCalories(user, GoalEnum.MAINTAIN_WEIGHT))
                .isInstanceOf(FMException.class)
                .hasFieldOrPropertyWithValue("errorCode", FMErrorCodes.NO_USER_WEIGHT.getErrorCode());

        verify(caloriesRepository, never()).save(any());
        assertThat(user.getUserCalories()).isEmpty();
    }

    @Test
    void calculateAndSaveUserCalories_whenSexUnknown_shouldThrowMissingSexException() {
        User user = buildUser(SexEnum.UNKNOWN, 178.0, 28, ActivityLevelEnum.MODERATE_EXERCISE,
                List.of(weight(85.0, LocalDateTime.now())));

        assertThatThrownBy(() -> caloriesService.calculateAndSaveUserCalories(user, GoalEnum.MAINTAIN_WEIGHT))
                .isInstanceOf(FMException.class)
                .hasFieldOrPropertyWithValue("errorCode", FMErrorCodes.MISSING_SEX.getErrorCode());

        verify(caloriesRepository, never()).save(any());
        assertThat(user.getUserCalories()).isEmpty();
    }

    @Test
    void calculateAndSaveUserCalories_addsToExistingUserCaloriesList() throws FMException {
        User user = buildUser(SexEnum.MALE, 178.0, 28, ActivityLevelEnum.MODERATE_EXERCISE,
                List.of(weight(85.0, LocalDateTime.now())));
        Calories existing = new Calories();
        user.getUserCalories().add(existing);

        caloriesService.calculateAndSaveUserCalories(user, GoalEnum.MAINTAIN_WEIGHT);

        ArgumentCaptor<Calories> captor = ArgumentCaptor.forClass(Calories.class);
        verify(caloriesRepository).save(captor.capture());
        assertThat(user.getUserCalories()).containsExactly(existing, captor.getValue());
    }
}
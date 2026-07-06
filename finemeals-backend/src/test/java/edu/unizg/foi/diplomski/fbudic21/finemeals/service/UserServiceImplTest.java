package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMNewUserWeightRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserDetailsRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMGetUserResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.GoalEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.mapper.UserMapper;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.UserRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.WeightRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private CaloriesService caloriesService;

    @Mock
    private WeightRepository weightRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private static final String USERNAME = "testusername";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(userService, "cutoffDays", 30);
    }

    @Test
    void requireUserByUsername_whenUserExists_returnsUser() {
        User user = new User();
        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.of(user));

        assertThat(userService.requireUserByUsername(USERNAME)).isSameAs(user);
    }

    @Test
    void requireUserByUsername_whenUserMissing_throwsFMException() {
        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.requireUserByUsername(USERNAME))
                .isInstanceOf(FMException.class)
                .extracting("errorCode")
                .isEqualTo(FMErrorCodes.NO_USER_BY_USERNAME.getErrorCode());
    }

    @Test
    void getUserByEmail_whenExists_returnsUser() {
        User user = new User();
        when(userRepository.findUserByEmail("test@test.test")).thenReturn(Optional.of(user));

        assertThat(userService.getUserByEmail("test@test.test")).isSameAs(user);
    }

    @Test
    void getUserByEmail_whenMissing_throwsUserNotFound() {
        when(userRepository.findUserByEmail("test@test.test")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByEmail("test@test.test"))
                .isInstanceOf(FMException.class);
    }

    @Test
    void getUserByUsername_returnsMappedResponse() {
        User user = new User();
        user.setUserCalories(new ArrayList<>());

        FMGetUserResponseDTO dto = FMGetUserResponseDTO.builder()
                .id(null).firstName("").lastName("")
                .username("").email("")
                .weight(null).height(null)
                .sex(null).birthDate(null)
                .goal(null)
                .build();


        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.of(user));
        when(userMapper.toDTO(eq(user), any(), any(), any())).thenReturn(dto);

        assertThat(userService.getUserByUsername(USERNAME)).isSameAs(dto);
        verify(userMapper).toDTO(user, null, null, null);
    }

    @Test
    void setUserDetails_setsFieldsAndRecalculates() {
        User user = new User();
        user.setUserWeights(new ArrayList<>());
        user.setUserCalories(new ArrayList<>());

        FMUserDetailsRequestDTO request = new FMUserDetailsRequestDTO(
                180.0,
                80.0,
                null,
                null,
                LocalDate.of(1995, 1, 1),
                GoalEnum.MAINTAIN_WEIGHT
        );

        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.of(user));
        when(userMapper.toDTO(eq(user), any(), any(), any())).thenReturn(new FMGetUserResponseDTO(
                null, "", "", "", "",
                null, null, null, null, null, null, null, null
        ));

        userService.setUserDetails(request, USERNAME);

        assertThat(user.getHeight()).isEqualTo(180.0);
        assertThat(user.getBirthDate()).isEqualTo(LocalDate.of(1995, 1, 1));

        ArgumentCaptor<Weight> weightCaptor = ArgumentCaptor.forClass(Weight.class);
        verify(weightRepository).save(weightCaptor.capture());
        assertThat(weightCaptor.getValue().getUserWeight()).isEqualTo(80.0);
        assertThat(weightCaptor.getValue().getDate()).isEqualTo(LocalDate.now());
        assertThat(user.getUserWeights()).hasSize(1);

        verify(caloriesService).calculateAndSaveUserCalories(user, GoalEnum.MAINTAIN_WEIGHT);
    }

    @Test
    void setNewUserWeight_recalculatesUsingLastCalorieGoal() {
        User user = new User();
        user.setUserWeights(new ArrayList<>());

        Calories lastCalories = new Calories();
        lastCalories.setDailyCalories(2000.0);
        lastCalories.setRmr(1750.0);
        lastCalories.setGoal(GoalEnum.NORMAL_LOSS);
        user.setUserCalories(new ArrayList<>(List.of(lastCalories)));

        FMNewUserWeightRequestDTO request = new FMNewUserWeightRequestDTO(78.5);

        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.of(user));
        when(userMapper.toDTO(eq(user), any(), any(), any())).thenReturn(new FMGetUserResponseDTO(
                null, "", "", "", "",
                null, null, null, null, null, null, null, null
        ));

        userService.setNewUserWeight(request, USERNAME);

        verify(weightRepository).save(any(Weight.class));
        verify(caloriesService).calculateAndSaveUserCalories(user, GoalEnum.NORMAL_LOSS);
    }

    @Test
    void deactivateAccount_setsInactiveAndTimestamp() {
        User user = new User();
        user.setActive(true);
        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.of(user));

        userService.deactivateAccount(USERNAME);

        assertThat(user.getActive()).isFalse();
        assertThat(user.getDeactivationTstamp()).isNotNull();
    }

    @Test
    void deleteDeactivated_whenNoneExpired_doesNothing() {
        when(userRepository.findByActiveFalseAndDeactivationTstampBefore(any()))
                .thenReturn(List.of());

        userService.deleteDeactivatedAccountsWithCutoff();

        verify(userRepository, never()).deleteAll(any());
    }

    @Test
    void deleteDeactivated_whenExpired_deletesDeactivated() {
        User u1 = new User();
        u1.setId(1L);
        User u2 = new User();
        u2.setId(2L);
        when(userRepository.findByActiveFalseAndDeactivationTstampBefore(any()))
                .thenReturn(List.of(u1, u2));

        userService.deleteDeactivatedAccountsWithCutoff();

        verify(userRepository).deleteAll(List.of(u1, u2));
    }

    @Test
    void isLastUpdateAfterGeneration_whenNoRecipes_returnsFalse() {
        User user = new User();
        user.setUserRecipes(new ArrayList<>());
        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.of(user));

        assertThat(userService.isLastUpdateAfterGeneration(USERNAME).isLastUpdateAfterGeneratingMealPlan())
                .isFalse();
    }

    @Test
    void isLastUpdateAfterGeneration_whenNothingChangedSinceGeneration_returnsFalse() {
        User user = userWithGenerationAt(LocalDateTime.now());
        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.of(user));

        assertThat(userService.isLastUpdateAfterGeneration(USERNAME).isLastUpdateAfterGeneratingMealPlan())
                .isFalse();
    }

    @Test
    void isLastUpdateAfterGeneration_whenUserUpdatedAfter_returnsTrue() {
        LocalDateTime genTime = LocalDateTime.now().minusDays(1);
        User user = userWithGenerationAt(genTime);
        user.setLastUpdate(LocalDateTime.now());
        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.of(user));

        assertThat(userService.isLastUpdateAfterGeneration(USERNAME).isLastUpdateAfterGeneratingMealPlan())
                .isTrue();
    }

    private User userWithGenerationAt(LocalDateTime genTime) {
        User user = new User();

        UserRecipes recipe = new UserRecipes();
        recipe.setTstamp(genTime);
        user.setUserRecipes(new ArrayList<>(List.of(recipe)));

        LocalDateTime before = genTime.minusDays(2);
        user.setLastUpdate(before);

        MealPreferences prefs = new MealPreferences();
        prefs.setLastUpdate(before);
        prefs.setIntolerances(new ArrayList<>());
        user.setUserMealPreferences(prefs);

        user.setUserWeights(new ArrayList<>());

        return user;
    }
}

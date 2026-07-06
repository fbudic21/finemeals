package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserMealPreferencesRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMUserPreferencesResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.MealPreferences;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.UserIntolerance;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.mapper.MealPreferencesMapper;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.MealPreferencesRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl.PreferencesServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PreferencesServiceImplTest {

    @Mock
    private MealPreferencesRepository mealPreferencesRepository;

    @Mock
    private MealPreferencesMapper mealPreferencesMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private PreferencesServiceImpl preferencesService;

    private FMUserMealPreferencesRequestDTO request(DietEnum diet, Integer numberOfMeals, List<IntoleranceEnum> intolerances) {
        return new FMUserMealPreferencesRequestDTO(
                numberOfMeals,
                intolerances,
                diet
        );
    }

    @Test
    void setUserMealsPreferences_whenNoExistingPreferences_createsAndSavesNew() throws FMException {
        User user = mock(User.class);
        FMUserPreferencesResponseDTO expected = new FMUserPreferencesResponseDTO(
                null, List.of(), null
        );
        FMUserMealPreferencesRequestDTO request =
                request(DietEnum.VEGAN, 3, List.of(IntoleranceEnum.DAIRY, IntoleranceEnum.GLUTEN));

        when(userService.requireUserByUsername("testusername")).thenReturn(user);
        when(user.getUserMealPreferences()).thenReturn(null);
        when(mealPreferencesRepository.save(any(MealPreferences.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(mealPreferencesMapper.toDto(any(MealPreferences.class))).thenReturn(expected);

        FMUserPreferencesResponseDTO result = preferencesService.setUserMealsPreferences(request, "testusername");

        assertThat(result).isSameAs(expected);
        verify(mealPreferencesRepository).save(any(MealPreferences.class));

        ArgumentCaptor<MealPreferences> captor = ArgumentCaptor.forClass(MealPreferences.class);
        verify(mealPreferencesMapper).toDto(captor.capture());

        MealPreferences saved = captor.getValue();
        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getDiet()).isEqualTo(DietEnum.VEGAN);
        assertThat(saved.getNumberOfMeals()).isEqualTo(3);
        assertThat(saved.getIntolerances())
                .extracting(UserIntolerance::getIntolerance)
                .containsExactly(IntoleranceEnum.DAIRY, IntoleranceEnum.GLUTEN);
        assertThat(saved.getIntolerances())
                .allSatisfy(ui -> assertThat(ui.getMealPreferences()).isSameAs(saved));
    }

    @Test
    void setUserMealsPreferences_whenExistingPreferences_updatesWithoutCreatingNew() throws FMException {
        User user = mock(User.class);
        MealPreferences existing = new MealPreferences();
        existing.setUser(user);
        existing.setDiet(DietEnum.PALEO);
        existing.setNumberOfMeals(2);
        existing.setIntolerances(new ArrayList<>(List.of(new UserIntolerance())));

        FMUserPreferencesResponseDTO expected = new FMUserPreferencesResponseDTO(
                null, List.of(), null
        );
        FMUserMealPreferencesRequestDTO request =
                request(DietEnum.KETOGENIC, 5, List.of(IntoleranceEnum.PEANUT));

        when(userService.requireUserByUsername("testusername")).thenReturn(user);
        when(user.getUserMealPreferences()).thenReturn(existing);
        when(mealPreferencesMapper.toDto(existing)).thenReturn(expected);

        FMUserPreferencesResponseDTO result = preferencesService.setUserMealsPreferences(request, "testusername");

        assertThat(result).isSameAs(expected);
        verify(mealPreferencesRepository, never()).save(any());

        assertThat(existing.getDiet()).isEqualTo(DietEnum.KETOGENIC);
        assertThat(existing.getNumberOfMeals()).isEqualTo(5);
        assertThat(existing.getIntolerances())
                .extracting(UserIntolerance::getIntolerance)
                .containsExactly(IntoleranceEnum.PEANUT);
    }

    @Test
    void setUserMealsPreferences_withEmptyIntolerances_clearsExisting() throws FMException {
        User user = mock(User.class);
        MealPreferences existing = new MealPreferences();
        existing.setIntolerances(new ArrayList<>(List.of(new UserIntolerance(), new UserIntolerance())));

        FMUserMealPreferencesRequestDTO request = request(DietEnum.VEGAN, 4, List.of());

        when(userService.requireUserByUsername("testusername")).thenReturn(user);
        when(user.getUserMealPreferences()).thenReturn(existing);
        when(mealPreferencesMapper.toDto(existing)).thenReturn(
                new FMUserPreferencesResponseDTO(null, List.of(), null)
        );

        preferencesService.setUserMealsPreferences(request, "testusername");

        assertThat(existing.getIntolerances()).isEmpty();
        verify(mealPreferencesRepository, never()).save(any());
    }

    @Test
    void getUserPreferences_mapsUsersExistingPreferences() {
        User user = mock(User.class);
        MealPreferences preferences = new MealPreferences();
        FMUserPreferencesResponseDTO expected = new FMUserPreferencesResponseDTO(
                null, List.of(), null
        );

        when(userService.requireUserByUsername("testusername")).thenReturn(user);
        when(user.getUserMealPreferences()).thenReturn(preferences);
        when(mealPreferencesMapper.toDto(preferences)).thenReturn(expected);

        FMUserPreferencesResponseDTO result = preferencesService.getUserPreferences("testusername");

        assertThat(result).isSameAs(expected);
        verify(userService).requireUserByUsername("testusername");
        verify(mealPreferencesMapper).toDto(preferences);
    }

    @Test
    void getUserPreferences_whenPreferencesAreNull_returnEmptyResponse() {
        User user = mock(User.class);

        when(userService.requireUserByUsername("testusername")).thenReturn(user);
        when(user.getUserMealPreferences()).thenReturn(null);

        FMUserPreferencesResponseDTO result = preferencesService.getUserPreferences("testusername");

        assertThat(result).isNotNull();
        verifyNoInteractions(mealPreferencesMapper);
    }

    @Test
    void setUserPreferences_whenIntolerancesAreEmpty_returnWithEmptyIntolerancesList() {
        User user = mock(User.class);

        MealPreferences mealPreferences = new MealPreferences();

        FMUserMealPreferencesRequestDTO request = new FMUserMealPreferencesRequestDTO(
                1,
                null,
                null
        );

        when(user.getUsername()).thenReturn("testusername");
        when(user.getUserMealPreferences()).thenReturn(mealPreferences);
        when(userService.requireUserByUsername("testusername")).thenReturn(user);
        when(mealPreferencesMapper.toDto(any(MealPreferences.class)))
                .thenReturn(new FMUserPreferencesResponseDTO(null, List.of(), null));

        FMUserPreferencesResponseDTO result = preferencesService.setUserMealsPreferences(request, user.getUsername());

        assertThat(result.intolerances()).isEmpty();
    }
}
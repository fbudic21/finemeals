package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserMealPreferencesRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMUserPreferencesResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.MealPreferences;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.UserIntolerance;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.mapper.MealPreferencesMapper;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.MealPreferencesRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.PreferencesService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreferencesServiceImpl implements PreferencesService {

    private final MealPreferencesRepository mealPreferencesRepository;
    private final MealPreferencesMapper mealPreferencesMapper;
    private final UserService userService;

    @Override
    @Transactional
    public FMUserPreferencesResponseDTO setUserMealsPreferences(FMUserMealPreferencesRequestDTO request, String username) throws FMException {
        User user = userService.requireUserByUsername(username);

        MealPreferences userMealPreferences = user.getUserMealPreferences();

        if (userMealPreferences == null) {
            userMealPreferences = new MealPreferences();
            userMealPreferences.setUser(user);
            userMealPreferences.setIntolerances(new ArrayList<>());
            userMealPreferences = mealPreferencesRepository.save(userMealPreferences);
        }

        userMealPreferences.setDiet(request.diet());
        userMealPreferences.setNumberOfMeals(request.numberOfMeals());

        List<UserIntolerance> userIntolerances = this.mapIntolerances(request.intolerances(), userMealPreferences);

        userMealPreferences.getIntolerances().clear();
        userMealPreferences.getIntolerances().addAll(userIntolerances);

        return mealPreferencesMapper.toDto(userMealPreferences);
    }

    @Override
    @Transactional
    public FMUserPreferencesResponseDTO getUserPreferences(String username) {
        User user = userService.requireUserByUsername(username);

        if (user.getUserMealPreferences() == null) {
            return new FMUserPreferencesResponseDTO(null, List.of(), null);
        }

        return mealPreferencesMapper.toDto(user.getUserMealPreferences());
    }

    private List<UserIntolerance> mapIntolerances(List<IntoleranceEnum> intoleranceEnums, MealPreferences mealPreferences) {
        if (intoleranceEnums == null || intoleranceEnums.isEmpty()) return List.of();
        return intoleranceEnums.stream().map(intolerance -> {
            UserIntolerance userIntolerance = new UserIntolerance();
            userIntolerance.setMealPreferences(mealPreferences);
            userIntolerance.setIntolerance(intolerance);
            return userIntolerance;
        }).toList();
    }
}

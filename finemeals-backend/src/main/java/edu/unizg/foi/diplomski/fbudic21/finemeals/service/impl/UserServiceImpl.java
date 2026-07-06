package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMNewUserWeightRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserDetailsRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMLastUpdateAfterGenerationResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMWeightHistoryResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Weight;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMGetUserResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.GoalEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.mapper.UserMapper;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.UserRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.WeightRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.CaloriesService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    @Value("${account.inactivity-cutoff-days}")
    private Integer cutoffDays;

    private final CaloriesService caloriesService;
    private final WeightRepository weightRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    @Override
    public FMGetUserResponseDTO getUserByUsername(String username) throws FMException {
        User user = this.requireUserByUsername(username);

        return toResponse(user);
    }

    @Override
    public User requireUserByUsername(String username) throws FMException {
        return userRepository.findUserByUsername(username)
                .orElseThrow(() -> {
                    log.info("UserServiceImpl.getUserByUsername: username: {} does not exist", username);
                    return new FMException(FMErrorCodes.NO_USER_BY_USERNAME);
                });
    }

    @Transactional
    @Override
    public User getUserByEmail(String email) {
        return userRepository.findUserByEmail(email)
                .orElseThrow(() -> {
                    log.info("UserServiceImpl.getUserByEmail: email: {} does not exist", email);
                    return new FMException(FMErrorCodes.USER_NOT_FOUND);
                });
    }

    @Transactional
    @Override
    public FMGetUserResponseDTO setUserDetails(FMUserDetailsRequestDTO request, String username) throws FMException {
        User user = requireUserByUsername(username);

        user.setHeight(request.height());
        user.setBirthDate(request.birthDate());
        user.setSex(request.sex());
        user.setActivityLevel(request.activityLevel());

        this.addWeightAndRecalculate(user, request.weight(), request.goal());

        return toResponse(user);
    }

    @Transactional
    @Override
    public FMGetUserResponseDTO setNewUserWeight(FMNewUserWeightRequestDTO request, String username) throws FMException {
        User user = this.requireUserByUsername(username);

        this.addWeightAndRecalculate(user, request.weight(), user.getUserCalories().getLast().getGoal());

        return toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public FMLastUpdateAfterGenerationResponseDTO isLastUpdateAfterGeneration(String username) {
        User user = requireUserByUsername(username);

        if (user.getUserRecipes() == null || user.getUserRecipes().isEmpty())
            return new FMLastUpdateAfterGenerationResponseDTO(false);

        LocalDateTime mealPlanGenerationTime = user.getUserRecipes().getLast().getTstamp();

        LocalDateTime lastUserUpdateTime = user.getLastUpdate();
        LocalDateTime lastPreferencesUpdate = user.getUserMealPreferences().getLastUpdate();
        LocalDateTime lastIntoleranceUpdate = user.getUserMealPreferences().getIntolerances().isEmpty()
                ? LocalDateTime.MIN
                : user.getUserMealPreferences().getIntolerances().getLast().getTstamp();
        LocalDateTime lastLoggedWeightTime = user.getUserWeights().isEmpty()
                ? LocalDateTime.MIN
                : user.getUserWeights().getLast().getTstamp();

        return new FMLastUpdateAfterGenerationResponseDTO(
                mealPlanGenerationTime.isBefore(lastUserUpdateTime)
                || mealPlanGenerationTime.isBefore(lastPreferencesUpdate)
                || mealPlanGenerationTime.isBefore(lastIntoleranceUpdate)
                || mealPlanGenerationTime.isBefore(lastLoggedWeightTime)
        );
    }

    @Override
    @Transactional
    public void deactivateAccount(String username) {
        User user = requireUserByUsername(username);

        user.setDeactivationTstamp(LocalDateTime.now());
        user.setActive(false);
    }

    @Override
    @Transactional
    public void deleteDeactivatedAccountsWithCutoff() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(cutoffDays);
        List<User> expired = userRepository.findByActiveFalseAndDeactivationTstampBefore(cutoff);
        if (expired.isEmpty()) {
            log.info("UserService.deleteDeactivatedAccountsWithCutoff: no deactivated accounts past retention window");
            return;
        }

        List<Long> ids = expired.stream().map(User::getId).toList();
        userRepository.deleteAll(expired);
        log.info("UserService.deleteDeactivatedAccountsWithCutoff: deleted {} deactivated account(s), ids={}", ids.size(), ids);
    }

    @Override
    @Transactional(readOnly = true)
    public FMWeightHistoryResponseDTO getUserWeightHistory(String username) {
        User user = requireUserByUsername(username);

        List<FMWeightHistoryResponseDTO.WeightPointDTO> points = user.getUserWeights().stream()
                .map(weight -> new FMWeightHistoryResponseDTO.WeightPointDTO(weight.getDate(), weight.getUserWeight()))
                .toList();

        return new FMWeightHistoryResponseDTO(points);
    }

    private void addWeightAndRecalculate(User user, Double weightValue, GoalEnum goal) {
        Weight newWeight = new Weight();
        newWeight.setUser(user);
        newWeight.setDate(LocalDate.now());
        newWeight.setUserWeight(weightValue);

        weightRepository.save(newWeight);
        user.getUserWeights().add(newWeight);

        caloriesService.calculateAndSaveUserCalories(user, goal);
    }

    private @Nullable GoalEnum getCurrentUserGoal(User user) {
        return !user.getUserCalories().isEmpty() ? user.getUserCalories().getLast().getGoal() : null;
    }

    private @Nullable Double getCurrentTargetCalories(User user) {
        return !user.getUserCalories().isEmpty() ? (double) Math.round(user.getUserCalories().getLast().getDailyCalories()) : null;
    }

    private @Nullable Double getCurrentRmr(User user) {
        return !user.getUserCalories().isEmpty() ? (double) Math.round(user.getUserCalories().getLast().getRmr()) : null;
    }

    private FMGetUserResponseDTO toResponse(User user) {
        return userMapper.toDTO(user, this.getCurrentUserGoal(user), getCurrentTargetCalories(user), getCurrentRmr(user));
    }
}

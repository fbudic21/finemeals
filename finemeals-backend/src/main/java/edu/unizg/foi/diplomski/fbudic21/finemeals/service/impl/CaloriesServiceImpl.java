package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Calories;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Weight;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.GoalEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.SexEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.CaloriesRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.CaloriesService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaloriesServiceImpl implements CaloriesService {

    public static final double HEIGHT_FACTOR = 6.25;
    public static final double WEIGHT_FACTOR = 10D;
    public static final double AGE_FACTOR = 5D;

    private final CaloriesRepository caloriesRepository;

    @Transactional
    @Override
    public void calculateAndSaveUserCalories(User user, GoalEnum goal) throws FMException {
        double latestUserWeight = this.getLatestUserWeight(user.getUserWeights());
        Integer userAge = this.calculateUserAge(user.getBirthDate());

        double rmr = this.calculateRmr(user, latestUserWeight, userAge);

        Calories calMac = this.buildCalories(user, goal, rmr);

        caloriesRepository.save(calMac);

        user.getUserCalories().add(calMac);
    }

    private @NonNull Calories buildCalories(User user, GoalEnum goal, double rmr) {
        double tdee = rmr * user.getActivityLevel().getValue();

        double targetKcal = this.calculateTargetCalories(tdee, goal, user.getSex());

        Calories calMac = new Calories();
        calMac.setRmr(rmr);
        calMac.setUser(user);
        calMac.setDailyCalories(targetKcal);
        calMac.setGoal(goal);
        return calMac;
    }

    private double calculateTargetCalories(double tdee, GoalEnum goal, SexEnum sex) {
        double fixedTargetCalories = tdee + goal.getFixedCalorieOffset();
        double multiplierTargetCalories = tdee * goal.getMultiplierCalorieOffset();

        double target = goal.getGroup().combine(fixedTargetCalories, multiplierTargetCalories);

        Double floor = sex.getMinDailyCalories();
        return floor != null ? Math.max(target, floor) : target;
    }

    private double calculateRmr(User user, double latestUserWeightKg, Integer userAge) {
        Double sexConstant = user.getSex().getRmrConstant();
        if (sexConstant == null) {
            log.warn("CaloriesServiceImpl.calculateRmr: no RMR constant for sex {}", user.getSex());
            throw new FMException(FMErrorCodes.MISSING_SEX);
        }

        return (WEIGHT_FACTOR * latestUserWeightKg)
                + (HEIGHT_FACTOR * user.getHeight())
                - (AGE_FACTOR * userAge)
                + sexConstant;
    }

    private double getLatestUserWeight(List<Weight> userWeights) {
        return userWeights.stream()
                .max(Comparator.comparing(Weight::getTstamp))
                .map(Weight::getUserWeight)
                .orElseThrow(() -> {
                    log.info("CaloriesServiceImpl.getLatestUserWeight: no weight for user id");
                    return new FMException(FMErrorCodes.NO_USER_WEIGHT);
                });
    }

    private Integer calculateUserAge(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
}

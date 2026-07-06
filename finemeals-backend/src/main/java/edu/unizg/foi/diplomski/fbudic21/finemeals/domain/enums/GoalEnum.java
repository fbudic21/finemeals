package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum GoalEnum implements CodebookEnum {

    NORMAL_LOSS("Normal weight loss", -500, .8, GoalGroupEnum.LOSE),
    SLOW_LOSS("Slow weight loss", -300, .9, GoalGroupEnum.LOSE),
    MAINTAIN_WEIGHT("Maintain current weight", 0, 1D, GoalGroupEnum.MAINTAIN),
    SLOW_GAIN("Slow weight gain", 300, 1.1, GoalGroupEnum.GAIN),
    NORMAL_GAIN("Normal weight gain", 400, 1.2, GoalGroupEnum.GAIN);

    private final String description;
    private final Integer fixedCalorieOffset;
    private final Double multiplierCalorieOffset;
    private final GoalGroupEnum group;


    @Override
    public String getLabel() {
        return description;
    }
}

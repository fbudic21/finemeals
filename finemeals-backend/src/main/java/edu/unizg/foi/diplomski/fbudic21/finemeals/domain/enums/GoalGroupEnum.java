package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.function.DoubleBinaryOperator;

@Getter
@AllArgsConstructor
public enum GoalGroupEnum {

    LOSE(Math::max),
    MAINTAIN(Math::max),
    GAIN(Math::min);

    private final DoubleBinaryOperator combiner;

    public double combine(double fixedTarget, double multiplierTarget) {
        return combiner.applyAsDouble(fixedTarget, multiplierTarget);
    }
}

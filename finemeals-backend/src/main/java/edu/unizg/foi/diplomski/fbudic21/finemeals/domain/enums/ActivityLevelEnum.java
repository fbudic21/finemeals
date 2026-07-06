package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ActivityLevelEnum implements CodebookEnum {

    SEDENTARY(1.2, "Little exercise"),
    LIGHT_EXERCISE(1.375, "1-3 days/week"),
    MODERATE_EXERCISE(1.55, "3-5 days/week"),
    HEAVY_EXERCISE(1.725, "6-7 days/week"),
    VERY_INTENSE_TRAINING(1.9, "Physical all day job");

    private final Double value;
    private final String description;

    @Override
    public String getLabel() {
        return description;
    }
}

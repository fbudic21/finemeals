package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SexEnum {

    UNKNOWN(null  , null),
    MALE(5D, 1400D),
    FEMALE(-161D, 1100D);

    private final Double rmrConstant;
    private final Double minDailyCalories;
}

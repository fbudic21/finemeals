package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SortTypeEnum {

    EMPTY(""),
    META_SCORE("meta-score"),
    HEALTHINESS("healthiness"),
    CALORIES("calories"),
    RANDOM("random");

    private final String spoonacularValue;
}

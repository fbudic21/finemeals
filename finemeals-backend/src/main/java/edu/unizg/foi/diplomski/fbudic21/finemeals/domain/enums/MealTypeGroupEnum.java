package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public enum MealTypeGroupEnum {

    BREAKFAST(List.of(MealTypeEnum.BREAKFAST, MealTypeEnum.SNACK, MealTypeEnum.FINGERFOOD), 50),
    LUNCH(List.of(MealTypeEnum.MAIN_COURSE, MealTypeEnum.FINGERFOOD, MealTypeEnum.SOUP, MealTypeEnum.SNACK), 50),
    DINNER(List.of(MealTypeEnum.MAIN_COURSE, MealTypeEnum.SOUP, MealTypeEnum.SNACK, MealTypeEnum.FINGERFOOD), 50),
    SNACK(List.of(MealTypeEnum.SNACK, MealTypeEnum.FINGERFOOD, MealTypeEnum.SALAD), 20);

    private final List<MealTypeEnum> mealTypes;
    private final int calorieOffset;
}

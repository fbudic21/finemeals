package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.*;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
@Builder(toBuilder = true)
public class MealForCaloriesDTO {

    private String mealTypeGroup;
    private Integer minCalories;
    private Integer maxCalories;
    private Integer numberOfMeals;
    private List<MealTypeEnum> mealTypes;
    private List<IntoleranceEnum> intolerances;
    private DietEnum diet;
    private SortTypeEnum sortType;
}



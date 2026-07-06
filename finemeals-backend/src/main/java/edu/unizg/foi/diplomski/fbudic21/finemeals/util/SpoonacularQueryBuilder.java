package edu.unizg.foi.diplomski.fbudic21.finemeals.util;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.MealTypeEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.SortTypeEnum;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.List;
import java.util.stream.Collectors;

public class SpoonacularQueryBuilder {

    private final MultiValueMap<String, String> params = new LinkedMultiValueMap<>();

    public SpoonacularQueryBuilder diet(DietEnum diet) {
        if (diet != null) params.add("diet", diet.getSpoonacularValue());
        return this;
    }

    public SpoonacularQueryBuilder winePairing(Boolean includeWinePairing) {
        params.add("addWinePairing", includeWinePairing.toString());
        return this;
    }

    public SpoonacularQueryBuilder tasteData(Boolean includeTasteData) {
        params.add("addTasteData", includeTasteData.toString());
        return this;
    }

    public SpoonacularQueryBuilder nutrition(Boolean includeNutrition) {
        params.add("includeNutrition", includeNutrition.toString());
        return this;
    }

    public SpoonacularQueryBuilder offset(Integer offset) {
        params.add("offset", offset.toString());
        return this;
    }

    public SpoonacularQueryBuilder numberOfResults(Integer numberOfResults) {
        params.add("number", numberOfResults.toString());
        return this;
    }

    public SpoonacularQueryBuilder minCalories(Integer minCalories) {
        params.add("minCalories", minCalories.toString());
        return this;
    }

    public SpoonacularQueryBuilder maxCalories(Integer maxCalories) {
        params.add("maxCalories", maxCalories.toString());
        return this;
    }

    public SpoonacularQueryBuilder types(List<MealTypeEnum> types) {
        types.forEach(type -> params.add("type", type.getSpoonacularValue()));
        return this;
    }

    public SpoonacularQueryBuilder sort(SortTypeEnum sortType) {
        params.add("sort", sortType.getSpoonacularValue());
        return this;
    }

    public SpoonacularQueryBuilder intolerances(List<IntoleranceEnum> intolerances) {
        if (intolerances != null && !intolerances.isEmpty()) {
            params.add("intolerances", intolerances.stream()
                    .map(IntoleranceEnum::getSpoonacularValue)
                    .collect(Collectors.joining(",")));
        }
        return this;
    }

    public MultiValueMap<String, String> build() {
        return params;
    }
}

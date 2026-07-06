package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular;

import java.util.List;

public record RecipeIngredientDTO(
        Integer id,
        String name,
        String originalName,
        String original,
        Double amount,
        String unit,
        String consistency,
        String aisle,
        String image,
        List<String> meta,
        MeasureDTO usAmount,
        MeasureDTO metricAmount
) { }

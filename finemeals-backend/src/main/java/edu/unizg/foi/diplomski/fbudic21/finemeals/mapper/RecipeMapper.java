package edu.unizg.foi.diplomski.fbudic21.finemeals.mapper;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.spoonacular.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Nutrients;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Recipe;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.RecipeIngredient;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RecipeMapper {

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    @Mapping(target = "recipeTitle", source = "title")
    @Mapping(target = "recipeImageUrl", source = "image")
    @Mapping(target = "numberOfServings", source = "servings")
    @Mapping(target = "minutesToReady", source = "readyInMinutes")
    @Mapping(target = "extendedIngredients", source = "extendedIngredients")
    @Mapping(target = "recipeNutrients", source = "nutrition.nutrients")
    Recipe toEntity(RecipeDTO dto);

    @Mapping(target = "spoonacularId", source = "id")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recipe", ignore = true)
    RecipeIngredient toIngredientEntity(RecipeIngredientDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recipe", ignore = true)
    Nutrients toNutrientEntity(NutrientDTO dto);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    @Mapping(target = "title", source = "recipeTitle")
    @Mapping(target = "image", source = "recipeImageUrl")
    @Mapping(target = "servings", source = "numberOfServings")
    @Mapping(target = "readyInMinutes", source = "minutesToReady")
    @Mapping(target = "extendedIngredients", source = "extendedIngredients")
    @Mapping(target = "nutrition", expression = "java(new NutritionDTO(toDietNutrientDTOList(recipe.getRecipeNutrients())))")
    @Mapping(target = "imageType", ignore = true)
    RecipeDTO toDTO(Recipe recipe);

    @Mapping(target = "id", source = "spoonacularId")
    RecipeIngredientDTO toIngredientDTO(RecipeIngredient ingredient);

    NutrientDTO toNutrientDTO(Nutrients nutrient);

    List<NutrientDTO> toDietNutrientDTOList(List<Nutrients> nutrients);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    @Mapping(target = "image", source = "recipeImageUrl")
    @Mapping(target = "title", source = "recipeTitle")
    @Mapping(target = "nutrition", expression = "java(toNutritionDTO(recipe.getRecipeNutrients()))")
    RecipeOverviewWithCaloriesDTO toOverviewDTO(Recipe recipe);

    default NutritionDTO toNutritionDTO(List<Nutrients> nutrients) {
        if (nutrients == null) return null;

        return new NutritionDTO(
                nutrients.stream()
                        .map(this::toNutrientDTO)
                        .toList()
        );
    }
}

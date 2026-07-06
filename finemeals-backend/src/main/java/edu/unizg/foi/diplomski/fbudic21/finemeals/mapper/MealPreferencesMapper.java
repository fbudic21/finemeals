package edu.unizg.foi.diplomski.fbudic21.finemeals.mapper;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMUserPreferencesResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.MealPreferences;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.UserIntolerance;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MealPreferencesMapper {

    FMUserPreferencesResponseDTO toDto(MealPreferences mealPreferences);

    default List<IntoleranceEnum> toIntoleranceEnum(List<UserIntolerance> userIntolerances) {
        if (userIntolerances == null) {
            return List.of();
        }

        return userIntolerances.stream()
                .map(UserIntolerance::getIntolerance)
                .toList();
    }
}

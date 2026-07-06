package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.ActivityLevelEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.GoalEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.SexEnum;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record FMGetUserResponseDTO(
        Long id,
        String firstName,
        String lastName,
        String username,
        String email,

        Double weight,
        Double height,
        ActivityLevelEnum activityLevel,
        SexEnum sex,
        @JsonFormat(pattern = "dd.MM.yyyy.") LocalDate birthDate,
        GoalEnum goal,
        Double targetCalories,
        Double rmr
) {
}

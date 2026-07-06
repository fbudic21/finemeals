package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.ActivityLevelEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.GoalEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.SexEnum;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record FMUserDetailsRequestDTO(
        @NotNull Double height,
        @NotNull Double weight,
        @NotNull SexEnum sex,
        @NotNull ActivityLevelEnum activityLevel,
        @NotNull @JsonFormat(pattern = "dd.MM.yyyy.") LocalDate birthDate,
        @NotNull GoalEnum goal
) {
}

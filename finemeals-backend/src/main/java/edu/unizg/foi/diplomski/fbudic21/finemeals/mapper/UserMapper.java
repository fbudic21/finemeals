package edu.unizg.foi.diplomski.fbudic21.finemeals.mapper;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserRegisterRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMGetUserResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.Weight;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.GoalEnum;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.Comparator;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "weight", expression = "java(getLatestWeight(user))")
    FMGetUserResponseDTO toDTO(User user, GoalEnum goal, Double targetCalories, Double rmr);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    User toEntity(FMUserRegisterRequestDTO dto);

    default Double getLatestWeight(User user) {
        if (user.getUserWeights() == null || user.getUserWeights().isEmpty()) {
            return null;
        }

        return user.getUserWeights().stream()
                .max(Comparator.comparing(Weight::getTstamp))
                .map(Weight::getUserWeight)
                .orElse(null);
    }
}

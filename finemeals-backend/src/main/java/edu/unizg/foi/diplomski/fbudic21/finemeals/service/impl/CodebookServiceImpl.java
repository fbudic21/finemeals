package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMCodebooksResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMEnumOptionDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.CodebooksService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CodebookServiceImpl implements CodebooksService {

    @Override
    public FMCodebooksResponseDTO getCodebooks() throws FMException {
        return FMCodebooksResponseDTO.builder()
                .activityLevels(this.mapListEnumToListFMEnumOption(List.of(ActivityLevelEnum.values())))
                .intolerances(this.mapListEnumToListFMEnumOption(List.of(IntoleranceEnum.values())))
                .goals(this.mapListEnumToListFMEnumOption(List.of(GoalEnum.values())))
                .diets(this.mapListEnumToListFMEnumOption(List.of(DietEnum.values())))
                .build();
    }

    private List<FMEnumOptionDTO> mapListEnumToListFMEnumOption(List<CodebookEnum> values) {
        return values.stream().map(e -> new FMEnumOptionDTO(e.name(), e.getLabel())).toList();
    }
}

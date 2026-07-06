package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMCodebooksResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMEnumOptionDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.ActivityLevelEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.CodebookEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.DietEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.GoalEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.IntoleranceEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl.CodebookServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

public class CodebookServiceImplTest {

    private final CodebookServiceImpl codebookService = new CodebookServiceImpl();

    private void assertMatchesEnum(List<FMEnumOptionDTO> options, CodebookEnum[] enumValues) {
        assertThat(options).hasSize(enumValues.length);
        assertThat(options)
                .extracting(FMEnumOptionDTO::value, FMEnumOptionDTO::label)
                .containsExactly(
                        Arrays.stream(enumValues)
                                .map(e -> tuple(e.name(), e.getLabel()))
                                .toArray(org.assertj.core.groups.Tuple[]::new)
                );
    }

    @Test
    void getCodebooks_returnsNonNullResponseWithAllSections() throws FMException {
        FMCodebooksResponseDTO response = codebookService.getCodebooks();

        assertThat(response).isNotNull();
        assertThat(response.activityLevels()).isNotNull();
        assertThat(response.intolerances()).isNotNull();
        assertThat(response.goals()).isNotNull();
        assertThat(response.diets()).isNotNull();
    }

    @Test
    void getCodebooks_returnsAllActivityLevels() throws FMException {
        FMCodebooksResponseDTO response = codebookService.getCodebooks();

        assertMatchesEnum(response.activityLevels(), ActivityLevelEnum.values());
    }

    @Test
    void getCodebooks_returnsAllIntolerances() throws FMException {
        FMCodebooksResponseDTO response = codebookService.getCodebooks();

        assertMatchesEnum(response.intolerances(), IntoleranceEnum.values());
    }

    @Test
    void getCodebooks_returnsAllGoals() throws FMException {
        FMCodebooksResponseDTO response = codebookService.getCodebooks();

        assertMatchesEnum(response.goals(), GoalEnum.values());
    }

    @Test
    void getCodebooks_returnsAllDiets() throws FMException {
        FMCodebooksResponseDTO response = codebookService.getCodebooks();

        assertMatchesEnum(response.diets(), DietEnum.values());
    }

    @Test
    void getCodebooks_mapsNameToValueAndDescriptionToLabel() throws FMException {
        FMCodebooksResponseDTO response = codebookService.getCodebooks();

        assertThat(response.activityLevels())
                .extracting(FMEnumOptionDTO::value, FMEnumOptionDTO::label)
                .contains(tuple("SEDENTARY", "Little exercise"));
        assertThat(response.goals())
                .extracting(FMEnumOptionDTO::value, FMEnumOptionDTO::label)
                .contains(tuple("MAINTAIN_WEIGHT", "Maintain current weight"));
        assertThat(response.diets())
                .extracting(FMEnumOptionDTO::value, FMEnumOptionDTO::label)
                .contains(tuple("VEGAN", "Vegan"));
        assertThat(response.intolerances())
                .extracting(FMEnumOptionDTO::value, FMEnumOptionDTO::label)
                .contains(tuple("TREE_NUT", "Tree Nut"));
    }
}
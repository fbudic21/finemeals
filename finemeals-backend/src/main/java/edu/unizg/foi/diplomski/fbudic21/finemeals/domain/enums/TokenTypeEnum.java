package edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TokenTypeEnum {

    ACCESS("access", "Access JWT."),
    REFRESH("refresh", "Refresh JWT."),;

    private final String claim;
    private final String description;
}

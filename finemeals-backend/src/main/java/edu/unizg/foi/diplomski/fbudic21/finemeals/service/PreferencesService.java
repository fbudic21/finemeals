package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserMealPreferencesRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMUserPreferencesResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;

public interface PreferencesService {
    FMUserPreferencesResponseDTO setUserMealsPreferences(FMUserMealPreferencesRequestDTO request, String username) throws FMException;
    FMUserPreferencesResponseDTO getUserPreferences(String username) throws FMException;
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.controller;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserMealPreferencesRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMUserPreferencesResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.FMAuthenticationPrincipal;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.PreferencesService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/preferences")
public class PreferencesController {

    private final PreferencesService preferencesService;

    @PutMapping
    public ResponseEntity<@NonNull FMUserPreferencesResponseDTO> setUserMealPreferences(
            @Valid @RequestBody FMUserMealPreferencesRequestDTO request,
            @AuthenticationPrincipal FMAuthenticationPrincipal authenticationPrincipal) {
        return ResponseEntity.ok(preferencesService.setUserMealsPreferences(request, authenticationPrincipal.getUsername()));
    }

    @GetMapping
    public ResponseEntity<FMUserPreferencesResponseDTO> getUserPreferences(
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {
        return ResponseEntity.ok(preferencesService.getUserPreferences(fmAuthenticationPrincipal.getUsername()));
    }
}

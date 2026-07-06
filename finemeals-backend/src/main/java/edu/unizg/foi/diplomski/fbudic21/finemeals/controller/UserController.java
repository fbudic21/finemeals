package edu.unizg.foi.diplomski.fbudic21.finemeals.controller;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMNewUserWeightRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserDetailsRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMGetUserResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMLastUpdateAfterGenerationResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMWeightHistoryResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.FMAuthenticationPrincipal;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.UserService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<@NonNull FMGetUserResponseDTO> getUserByUsername(@AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {
        return ResponseEntity.ok(userService.getUserByUsername(fmAuthenticationPrincipal.getUsername()));
    }

    @PatchMapping("/me")
    public ResponseEntity<FMGetUserResponseDTO> setUserDetails(
            @RequestBody @Valid FMUserDetailsRequestDTO request,
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {

        return ResponseEntity.ok(userService.setUserDetails(request, fmAuthenticationPrincipal.getUsername()));
    }

    @PostMapping("/me/weights")
    public ResponseEntity<FMGetUserResponseDTO> setNewUserWeight(
            @RequestBody @Valid FMNewUserWeightRequestDTO request,
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {

        return ResponseEntity.ok(userService.setNewUserWeight(request, fmAuthenticationPrincipal.getUsername()));
    }

    @GetMapping("/me/plan-status")
    public ResponseEntity<FMLastUpdateAfterGenerationResponseDTO> isLastUpdateAfterGeneration(
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {
        return ResponseEntity.ok(userService.isLastUpdateAfterGeneration(fmAuthenticationPrincipal.getUsername()));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deactivateAccount(
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {
        userService.deactivateAccount(fmAuthenticationPrincipal.getUsername());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/weights")
    public ResponseEntity<FMWeightHistoryResponseDTO> getUserWeightHistory(
            @AuthenticationPrincipal FMAuthenticationPrincipal fmAuthenticationPrincipal) {
        return ResponseEntity.ok(userService.getUserWeightHistory(fmAuthenticationPrincipal.getUsername()));
    }
}

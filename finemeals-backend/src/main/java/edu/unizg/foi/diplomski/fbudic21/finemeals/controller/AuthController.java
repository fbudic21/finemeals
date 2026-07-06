package edu.unizg.foi.diplomski.fbudic21.finemeals.controller;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.*;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMLoginResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMRefreshTokenResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.AuthService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.JWTService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.ResetPasswordService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final ResetPasswordService resetPasswordService;
    private final AuthService authService;
    private final JWTService jwtService;

    @PostMapping("/register")
    public ResponseEntity<@NonNull Void> registerUser(@Valid @RequestBody FMUserRegisterRequestDTO request) {
        authService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<@NonNull FMLoginResponseDTO> login(@Valid @RequestBody FMLoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/reset-password/email")
    public ResponseEntity<@NonNull Void> resetPassword(@Valid @RequestBody FMResetPasswordRequestDTO request) {
        resetPasswordService.resetPassword(request);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/reset-password/reset")
    public ResponseEntity<@NonNull Void> checkResetPasswordCode(@Valid @RequestBody FMRequestResetPasswordCodeRequestDTO request) {
        resetPasswordService.checkResetPasswordCode(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<@NonNull FMRefreshTokenResponseDTO> refreshToken(@Valid @RequestBody FMRefreshTokenRequestDTO request) {
        return ResponseEntity.ok(jwtService.refreshTokens(request.refresh()));
    }
}

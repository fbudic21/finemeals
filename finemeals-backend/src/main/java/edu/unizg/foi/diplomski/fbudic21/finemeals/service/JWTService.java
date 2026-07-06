package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMRefreshTokenResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.TokenTypeEnum;

public interface JWTService {
    String generateJWT(String subject, TokenTypeEnum tokenType);
    String extractUsername(String token, TokenTypeEnum tokenType);
    FMRefreshTokenResponseDTO refreshTokens(String refresh);
}

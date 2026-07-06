package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.config.JwtProperties;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMRefreshTokenResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.TokenTypeEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.JWTService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

@Slf4j
@Service
public class JWTServiceImpl implements JWTService {

    private final JwtProperties jwtProperties;
    private final Map<TokenTypeEnum, SecretKey> keys;

    public JWTServiceImpl(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.keys = Map.of(
                TokenTypeEnum.ACCESS, this.toKey(jwtProperties.getAccess()),
                TokenTypeEnum.REFRESH, this.toKey(jwtProperties.getRefresh())
        );
    }

    private SecretKey toKey(JwtProperties.Token config) {
        return Keys.hmacShaKeyFor(config.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String generateJWT(String subject, TokenTypeEnum tokenType) {
        JwtProperties.Token config = this.resolveConfig(tokenType);

        Date now = new Date();
        Date exp = new Date(now.getTime() + config.getValidMillis());

        return Jwts.builder()
                .subject(subject)
                .issuedAt(now)
                .expiration(exp)
                .claim("type", tokenType.getClaim())
                .signWith(keys.get(tokenType))
                .compact();
    }

    @Override
    public String extractUsername(String token, TokenTypeEnum tokenType) {
        Claims claims = Jwts.parser()
                .verifyWith(keys.get(tokenType))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

    @Override
    public FMRefreshTokenResponseDTO refreshTokens(String refresh) {
        String username = this.extractUsername(refresh, TokenTypeEnum.REFRESH);

        String refreshedAccess = this.generateJWT(username, TokenTypeEnum.ACCESS);
        String refreshedRefresh = this.generateJWT(username, TokenTypeEnum.REFRESH);

        return FMRefreshTokenResponseDTO.builder()
                .access(refreshedAccess)
                .refresh(refreshedRefresh)
                .build();
    }

    private JwtProperties.Token resolveConfig(TokenTypeEnum tokenType) {
        return switch (tokenType) {
            case ACCESS -> jwtProperties.getAccess();
            case REFRESH -> jwtProperties.getRefresh();
        };
    }
}

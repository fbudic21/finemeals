package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.config.JwtProperties;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMRefreshTokenResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.TokenTypeEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl.JWTServiceImpl;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class JWTServiceImplTest {

    private static final String ACCESS_SECRET = "access-secret-key-which-is-at-least-32-bytes-long-000";
    private static final String REFRESH_SECRET = "refresh-secret-key-which-is-at-least-32-bytes-long-00";
    private static final long VALID_MILLIS = 3_600_000L;

    @Mock
    private JwtProperties jwtProperties;

    @Mock
    private JwtProperties.Token accessConfig;

    @Mock
    private JwtProperties.Token refreshConfig;

    private JWTServiceImpl jwtService;

    @BeforeEach
    void setUp() {
        lenient().when(accessConfig.getSecret()).thenReturn(ACCESS_SECRET);
        lenient().when(refreshConfig.getSecret()).thenReturn(REFRESH_SECRET);
        lenient().when(accessConfig.getValidMillis()).thenReturn(VALID_MILLIS);
        lenient().when(refreshConfig.getValidMillis()).thenReturn(VALID_MILLIS);
        lenient().when(jwtProperties.getAccess()).thenReturn(accessConfig);
        lenient().when(jwtProperties.getRefresh()).thenReturn(refreshConfig);

        jwtService = new JWTServiceImpl(jwtProperties);
    }

    private SecretKey keyOf(String secret) {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    private Claims parse(String token, String secret) {
        return Jwts.parser()
                .verifyWith(keyOf(secret))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @Test
    void generateJWT_accessToken_isParseableAndCarriesSubject() {
        String token = jwtService.generateJWT("testusername", TokenTypeEnum.ACCESS);

        Claims claims = parse(token, ACCESS_SECRET);
        assertThat(claims.getSubject()).isEqualTo("testusername");
        assertThat(claims).containsEntry("type", TokenTypeEnum.ACCESS.getClaim());
    }

    @Test
    void generateJWT_refreshToken_isParseableAndCarriesSubject() {
        String token = jwtService.generateJWT("testusername", TokenTypeEnum.REFRESH);

        Claims claims = parse(token, REFRESH_SECRET);
        assertThat(claims.getSubject()).isEqualTo("testusername");
        assertThat(claims).containsEntry("type", TokenTypeEnum.REFRESH.getClaim());
    }

    @Test
    void generateJWT_setsExpirationInTheFuture() {
        String token = jwtService.generateJWT("testusername", TokenTypeEnum.ACCESS);

        Claims claims = parse(token, ACCESS_SECRET);
        assertThat(claims.getExpiration()).isAfter(new Date());
    }

    @Test
    void extractUsername_roundTripsSubject() {
        String token = jwtService.generateJWT("roundtrip", TokenTypeEnum.ACCESS);

        String username = jwtService.extractUsername(token, TokenTypeEnum.ACCESS);

        assertThat(username).isEqualTo("roundtrip");
    }

    @Test
    void extractUsername_withWrongTokenTypeKey_shouldThrow() {
        String accessToken = jwtService.generateJWT("testusername", TokenTypeEnum.ACCESS);

        assertThatThrownBy(() -> jwtService.extractUsername(accessToken, TokenTypeEnum.REFRESH))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void refreshTokens_returnsFreshAccessAndRefreshForSameSubject() {
        String refresh = jwtService.generateJWT("testusername", TokenTypeEnum.REFRESH);

        FMRefreshTokenResponseDTO response = jwtService.refreshTokens(refresh);

        assertThat(response).isNotNull();
        assertThat(response.access()).isNotBlank();
        assertThat(response.refresh()).isNotBlank();
        assertThat(jwtService.extractUsername(response.access(), TokenTypeEnum.ACCESS)).isEqualTo("testusername");
        assertThat(jwtService.extractUsername(response.refresh(), TokenTypeEnum.REFRESH)).isEqualTo("testusername");
    }

    @Test
    void refreshTokens_withInvalidRefreshToken_shouldThrow() {
        assertThatThrownBy(() -> jwtService.refreshTokens("not-a-valid-token"))
                .isInstanceOf(JwtException.class);
    }
}
package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMLoginRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserRegisterRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMLoginResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.TokenTypeEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.mapper.UserMapper;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.UserRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private JWTService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registerUser_withValidRequest_shouldSaveUserSuccessfully() throws FMException {
        FMUserRegisterRequestDTO request = new FMUserRegisterRequestDTO(
                "testime",
                "testprezime",
                "test@test.test",
                "testusername",
                "password123"
        );

        User newUser = new User();
        newUser.setFirstName("testime");
        newUser.setLastName("testprezime");
        newUser.setEmail("test@test.test");
        newUser.setUsername("testusername");
        newUser.setPassword("password123");

        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(userRepository.existsUserByEmail(request.email())).thenReturn(false);
        when(userMapper.toEntity(request)).thenReturn(newUser);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword123");

        authService.registerUser(request);

        verify(userRepository).existsByUsername(request.username());
        verify(userRepository).existsUserByEmail(request.email());
        verify(userMapper).toEntity(request);
        verify(passwordEncoder).encode("password123");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getPassword()).isEqualTo("encodedPassword123");
    }

    @Test
    void registerUser_whenUsernameExists_shouldThrowUsernameAlreadyExistsException() throws FMException {
        FMUserRegisterRequestDTO request = new FMUserRegisterRequestDTO(
                "testime",
                "testprezime",
                "test@test.test",
                "testusername",
                "password123"
        );

        when(userRepository.existsByUsername(request.username())).thenReturn(true);

        assertThatThrownBy(() -> authService.registerUser(request))
                .isInstanceOf(FMException.class)
                .hasFieldOrPropertyWithValue("errorCode", FMErrorCodes.USERNAME_ALREADY_EXISTS.getErrorCode());

        verify(userRepository).existsByUsername(request.username());
        verify(userRepository, never()).existsUserByEmail(anyString());
        verify(userMapper, never()).toEntity(any());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_whenEmailExists_shouldThrowEmailAlreadyExistsException() throws FMException {
        FMUserRegisterRequestDTO request = new FMUserRegisterRequestDTO(
                "testime",
                "testprezime",
                "test@test.test",
                "testusername",
                "password123"
        );

        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(userRepository.existsUserByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> authService.registerUser(request))
                .isInstanceOf(FMException.class)
                .hasFieldOrPropertyWithValue("errorCode", FMErrorCodes.EMAIL_ALREADY_EXISTS.getErrorCode());

        verify(userRepository).existsByUsername(request.username());
        verify(userRepository).existsUserByEmail(request.email());
        verify(userMapper, never()).toEntity(any());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_encodesPasswordBeforeSaving() throws FMException {
        FMUserRegisterRequestDTO request = new FMUserRegisterRequestDTO(
                "testime",
                "testprezime",
                "test@test.test",
                "testusername",
                "password123"
        );


        User newUser = new User();
        newUser.setPassword("password123");

        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(userRepository.existsUserByEmail(request.email())).thenReturn(false);
        when(userMapper.toEntity(request)).thenReturn(newUser);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encodedPassword");

        authService.registerUser(request);

        verify(passwordEncoder).encode("password123");
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getPassword()).isEqualTo("$2a$10$encodedPassword");
    }

    @Test
    void login_withValidCredentials_shouldReturnLoginResponseDTO() throws FMException {
        FMLoginRequestDTO request = new FMLoginRequestDTO("testusername", "password123");

        User user = new User();
        user.setId(1L);
        user.setUsername("testusername");
        user.setPassword("encodedPassword123");

        String accessToken = "accessToken123";
        String refreshToken = "refreshToken123";

        when(userRepository.findUserByUsername(request.username()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPassword()))
                .thenReturn(true);
        when(jwtService.generateJWT(user.getUsername(), TokenTypeEnum.ACCESS))
                .thenReturn(accessToken);
        when(jwtService.generateJWT(user.getUsername(), TokenTypeEnum.REFRESH))
                .thenReturn(refreshToken);

        FMLoginResponseDTO response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.access()).isEqualTo(accessToken);
        assertThat(response.refresh()).isEqualTo(refreshToken);

        verify(userRepository).findUserByUsername(request.username());
        verify(passwordEncoder).matches(request.password(), user.getPassword());
        verify(jwtService).generateJWT(user.getUsername(), TokenTypeEnum.ACCESS);
        verify(jwtService).generateJWT(user.getUsername(), TokenTypeEnum.REFRESH);
    }

    @Test
    void login_whenUsernameNotFound_shouldThrowNoUserByUsernameException() throws FMException {
        FMLoginRequestDTO request = new FMLoginRequestDTO("no", "password123");

        when(userRepository.findUserByUsername(request.username()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(FMException.class)
                .hasFieldOrPropertyWithValue("errorCode", FMErrorCodes.LOGIN_FAIL.getErrorCode());

        verify(userRepository).findUserByUsername(request.username());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generateJWT(anyString(), any(TokenTypeEnum.class));
    }

    @Test
    void login_whenPasswordIncorrect_shouldThrowLoginFailException() throws FMException {
        FMLoginRequestDTO request = new FMLoginRequestDTO("testusername", "wrongPassword");

        User user = new User();
        user.setId(1L);
        user.setUsername("testusername");
        user.setPassword("encodedCorrectPassword");

        when(userRepository.findUserByUsername(request.username()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPassword()))
                .thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(FMException.class)
                .hasFieldOrPropertyWithValue("errorCode", FMErrorCodes.LOGIN_FAIL.getErrorCode());

        verify(userRepository).findUserByUsername(request.username());
        verify(passwordEncoder).matches(request.password(), user.getPassword());
        verify(jwtService, never()).generateJWT(anyString(), any(TokenTypeEnum.class));
    }

    @Test
    void login_generatesAccessAndRefreshTokens() throws FMException {
        FMLoginRequestDTO request = new FMLoginRequestDTO("testusername", "password123");

        User user = new User();
        user.setId(1L);
        user.setUsername("testusername");
        user.setPassword("encodedPassword123");

        when(userRepository.findUserByUsername(request.username()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPassword()))
                .thenReturn(true);
        when(jwtService.generateJWT("testusername", TokenTypeEnum.ACCESS))
                .thenReturn("accessToken123");
        when(jwtService.generateJWT("testusername", TokenTypeEnum.REFRESH))
                .thenReturn("refreshToken123");

        FMLoginResponseDTO response = authService.login(request);

        verify(jwtService).generateJWT("testusername", TokenTypeEnum.ACCESS);
        verify(jwtService).generateJWT("testusername", TokenTypeEnum.REFRESH);
        assertThat(response.access()).isNotEmpty();
        assertThat(response.refresh()).isNotEmpty();
    }

    @Test
    void login_withMultipleLoginAttempts_shouldGenerateDifferentTokens() throws FMException {
        FMLoginRequestDTO request1 = new FMLoginRequestDTO("testusername", "password123");

        FMLoginRequestDTO request2 = new FMLoginRequestDTO("testusername", "password123");

        User user = new User();
        user.setId(1L);
        user.setUsername("testusername");
        user.setPassword("encodedPassword123");

        when(userRepository.findUserByUsername("testusername"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", user.getPassword()))
                .thenReturn(true);
        when(jwtService.generateJWT("testusername", TokenTypeEnum.ACCESS))
                .thenReturn("accessToken1", "accessToken2");
        when(jwtService.generateJWT("testusername", TokenTypeEnum.REFRESH))
                .thenReturn("refreshToken1", "refreshToken2");

        FMLoginResponseDTO response1 = authService.login(request1);
        FMLoginResponseDTO response2 = authService.login(request2);

        assertThat(response1.access()).isEqualTo("accessToken1");
        assertThat(response1.refresh()).isEqualTo("refreshToken1");
        assertThat(response2.access()).isEqualTo("accessToken2");
        assertThat(response2.refresh()).isEqualTo("refreshToken2");

        verify(jwtService, times(2)).generateJWT("testusername", TokenTypeEnum.ACCESS);
        verify(jwtService, times(2)).generateJWT("testusername", TokenTypeEnum.REFRESH);
    }

    @Test
    void login_callsPasswordEncoderWithCorrectParameters() throws FMException {
        FMLoginRequestDTO request = new FMLoginRequestDTO("testusername", "password123");

        User user = new User();
        user.setId(1L);
        user.setUsername("testusername");
        user.setPassword("$2a$10$encodedPassword");

        when(userRepository.findUserByUsername(request.username()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "$2a$10$encodedPassword"))
                .thenReturn(true);
        when(jwtService.generateJWT(anyString(), any(TokenTypeEnum.class)))
                .thenReturn("token");

        authService.login(request);

        verify(passwordEncoder).matches("password123", "$2a$10$encodedPassword");
    }
    
    @Test
    void login_willReactivateUser() {
        FMLoginRequestDTO request = new FMLoginRequestDTO("testusername", "password123");

        User user = new User();
        user.setId(1L);
        user.setUsername("testusername");
        user.setPassword("$asdf$encodedPassword");
        user.setActive(false);
        user.setDeactivationTstamp(LocalDateTime.now());

        when(userRepository.findUserByUsername(request.username()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "$asdf$encodedPassword"))
                .thenReturn(true);
        when(jwtService.generateJWT(anyString(), any(TokenTypeEnum.class)))
                .thenReturn("token");

        authService.login(request);

        assertThat(user.getActive()).isTrue();
        assertThat(user.getDeactivationTstamp()).isNull();
    }
}


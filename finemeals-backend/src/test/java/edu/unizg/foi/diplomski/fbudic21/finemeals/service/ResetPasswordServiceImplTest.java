package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMRequestResetPasswordCodeRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMResetPasswordRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.PasswordResetCode;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.PasswordResetCodeRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.UserRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl.ResetPasswordServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ResetPasswordServiceImplTest {

    @Mock
    private PasswordResetCodeRepository passwordResetCodeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SecureRandom secureRandom;

    @Mock
    private EmailService emailService;

    @Mock
    private UserService userService;

    @InjectMocks
    private ResetPasswordServiceImpl resetPasswordService;

    @Test
    void resetPassword_shouldGenerateCodeSaveAndSendEmail() throws FMException {
        FMResetPasswordRequestDTO request = new FMResetPasswordRequestDTO("test@test.test");

        User user = new User();
        user.setId(1L);
        user.setEmail("test@test.test");

        when(userService.getUserByEmail("test@test.test"))
                .thenReturn(user);

        when(secureRandom.nextInt(1_000_000))
                .thenReturn(123456);

        when(passwordEncoder.encode("123456"))
                .thenReturn("encodedCode");

        resetPasswordService.resetPassword(request);

        ArgumentCaptor<PasswordResetCode> captor =
                ArgumentCaptor.forClass(PasswordResetCode.class);

        verify(passwordResetCodeRepository).save(captor.capture());

        PasswordResetCode savedCode = captor.getValue();

        assertThat(savedCode.getUser()).isEqualTo(user);
        assertThat(savedCode.getCode()).isEqualTo("encodedCode");
        assertThat(savedCode.getExpiresAt()).isAfter(LocalDateTime.now().plusMinutes(14));
        assertThat(savedCode.getExpiresAt()).isBefore(LocalDateTime.now().plusMinutes(16));

        verify(emailService).sendResetPasswordCode("test@test.test", "123456");
    }
    
    @Test
    void checkResetPasswordCode_withValidCode_shouldUpdatePasswordAndMarkCodeUsed() throws FMException {
        FMRequestResetPasswordCodeRequestDTO request = new FMRequestResetPasswordCodeRequestDTO(
                "test@test.test",
                "123456",
                "newPassword"
        );

        PasswordResetCode resetCode = new PasswordResetCode();
        resetCode.setCode("encodedCode");
        resetCode.setUsed(false);

        User user = new User();
        user.setEmail("test@test.test");

        when(passwordResetCodeRepository.findActiveResetCodeByUserId("test@test.test"))
                .thenReturn(Optional.of(resetCode));

        when(passwordEncoder.matches("123456", "encodedCode"))
                .thenReturn(true);

        when(userRepository.findUserByEmail("test@test.test"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.encode("newPassword"))
                .thenReturn("encodedNewPassword");

        resetPasswordService.checkResetPasswordCode(request);

        assertThat(resetCode.getUsed()).isTrue();
        assertThat(user.getPassword()).isEqualTo("encodedNewPassword");

        verify(passwordEncoder).encode("newPassword");
    }

    @Test
    void checkResetPasswordCode_whenNoActiveCode_shouldThrowException() {
        FMRequestResetPasswordCodeRequestDTO request = new FMRequestResetPasswordCodeRequestDTO(
                "test@test.test",
                "123456",
                "newPassword"
        );

        when(passwordResetCodeRepository.findActiveResetCodeByUserId("test@test.test"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> resetPasswordService.checkResetPasswordCode(request))
                .isInstanceOf(FMException.class)
                .hasFieldOrPropertyWithValue(
                        "errorCode",
                        FMErrorCodes.WRONG_RESET_PASSWORD_CODE.getErrorCode()
                );

        verify(userRepository, never()).findUserByUsername(anyString());
    }

    @Test
    void checkResetPasswordCode_whenCodeDoesNotMatch_shouldThrowException() {
        FMRequestResetPasswordCodeRequestDTO request = new FMRequestResetPasswordCodeRequestDTO(
                "test@test.test",
                "wrongCode",
                "newPassword"
        );

        PasswordResetCode resetCode = new PasswordResetCode();
        resetCode.setCode("encodedCode");

        when(passwordResetCodeRepository.findActiveResetCodeByUserId("test@test.test"))
                .thenReturn(Optional.of(resetCode));

        when(passwordEncoder.matches("wrongCode", "encodedCode"))
                .thenReturn(false);

        assertThatThrownBy(() -> resetPasswordService.checkResetPasswordCode(request))
                .isInstanceOf(FMException.class)
                .hasFieldOrPropertyWithValue(
                        "errorCode",
                        FMErrorCodes.WRONG_RESET_PASSWORD_CODE.getErrorCode()
                );

        verify(userRepository, never()).findUserByEmail(anyString());
    }

    @Test
    void checkResetPasswordCode_whenUserNotFound_shouldThrowException() {
        FMRequestResetPasswordCodeRequestDTO request = new FMRequestResetPasswordCodeRequestDTO(
                "test@test.test",
                "123456",
                "newPassword"
        );

        PasswordResetCode resetCode = new PasswordResetCode();
        resetCode.setCode("encodedCode");

        when(passwordResetCodeRepository.findActiveResetCodeByUserId("test@test.test"))
                .thenReturn(Optional.of(resetCode));

        when(passwordEncoder.matches("123456", "encodedCode"))
                .thenReturn(true);

        when(userRepository.findUserByEmail("test@test.test"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> resetPasswordService.checkResetPasswordCode(request))
                .isInstanceOf(FMException.class)
                .hasFieldOrPropertyWithValue(
                        "errorCode",
                        FMErrorCodes.WRONG_RESET_PASSWORD_CODE.getErrorCode()
                );
    }
}

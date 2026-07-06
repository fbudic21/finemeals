package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMRequestResetPasswordCodeRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMResetPasswordRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.PasswordResetCode;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.PasswordResetCodeRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.UserRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.EmailService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.ResetPasswordService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResetPasswordServiceImpl implements ResetPasswordService {

    private final PasswordResetCodeRepository passwordResetCodeRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final SecureRandom secureRandom;
    private final EmailService emailService;
    private final UserService userService;

    @Override
    @Transactional
    public void resetPassword(FMResetPasswordRequestDTO request) throws FMException {
        log.info("ResetPasswordServiceImpl.resetPassword, START");
        User user = userService.getUserByEmail(request.email());

        String code = String.format("%06d", secureRandom.nextInt(1_000_000));

        PasswordResetCode psCode = new PasswordResetCode();
        psCode.setCode(passwordEncoder.encode(code));
        psCode.setUser(user);
        psCode.setExpiresAt(LocalDateTime.now().plusMinutes(15));

        passwordResetCodeRepository.save(psCode);

        emailService.sendResetPasswordCode(user.getEmail(), code);
        log.info("ResetPasswordServiceImpl.resetPassword, END");
    }

    @Override
    @Transactional
    public void checkResetPasswordCode(FMRequestResetPasswordCodeRequestDTO request) throws FMException {
        PasswordResetCode activePsCode = passwordResetCodeRepository
                .findActiveResetCodeByUserId(request.email())
                .orElseThrow(() -> {
                    log.info("ResetPasswordServiceImpl.checkResetPasswordCode: no active password code for email: {}", request.email());
                    return new FMException(FMErrorCodes.WRONG_RESET_PASSWORD_CODE);
                });

        if (!passwordEncoder.matches(request.code(), activePsCode.getCode())) {
            log.info("ResetPasswordServiceImpl.checkResetPasswordCode: code does not match for email: {}", request.email());
            throw new FMException(FMErrorCodes.WRONG_RESET_PASSWORD_CODE);
        }

        User user = userRepository.findUserByEmail(request.email())
                .orElseThrow(() -> {
                    log.info("ResetPasswordServiceImpl.checkResetPasswordCode: user not found by email: {}", request.email());
                    return new FMException(FMErrorCodes.WRONG_RESET_PASSWORD_CODE);
                });

        activePsCode.setUsed(Boolean.TRUE);
        user.setPassword(passwordEncoder.encode(request.newPassword()));
    }
}

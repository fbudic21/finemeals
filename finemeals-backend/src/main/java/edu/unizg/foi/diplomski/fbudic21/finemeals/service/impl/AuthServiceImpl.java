package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMLoginRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserRegisterRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMLoginResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.FMErrorCodes;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.enums.TokenTypeEnum;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import edu.unizg.foi.diplomski.fbudic21.finemeals.mapper.UserMapper;
import edu.unizg.foi.diplomski.fbudic21.finemeals.repository.UserRepository;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.AuthService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.JWTService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JWTService jwtService;

    @Transactional
    @Override
    public void registerUser(FMUserRegisterRequestDTO request) throws FMException {
        if (userRepository.existsByUsername(request.username())) {
            log.info("AuthServiceImpl.registerUser: username '{}' already exists", request.username());
            throw new FMException(FMErrorCodes.USERNAME_ALREADY_EXISTS);
        }

        if (userRepository.existsUserByEmail(request.email())) {
            log.info("AuthServiceImpl.registerUser: email '{}' already exists", request.email());
            throw new FMException(FMErrorCodes.EMAIL_ALREADY_EXISTS);
        }

        User newUser = userMapper.toEntity(request);
        newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));

        log.info("AuthServiceImpl.registerUser: new user registered");
        userRepository.save(newUser);
    }

    @Override
    @Transactional
    public FMLoginResponseDTO login(FMLoginRequestDTO request) throws FMException {
        User user = userRepository.findUserByUsername(request.username())
                .orElseThrow(() -> {
                    log.info("AuthServiceImpl.login: username '{}' not found", request.username());
                    return new FMException(FMErrorCodes.LOGIN_FAIL);
                });

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            log.info("AuthServiceImpl.login: passwords do not match");
            throw new FMException(FMErrorCodes.LOGIN_FAIL);
        }

        if (!user.getActive()) reactivateUser(user);

        String accessToken = jwtService.generateJWT(user.getUsername(), TokenTypeEnum.ACCESS);
        String refreshToken = jwtService.generateJWT(user.getUsername(), TokenTypeEnum.REFRESH);

        return FMLoginResponseDTO.builder()
                .userId(user.getId())
                .access(accessToken)
                .refresh(refreshToken)
                .build();
    }

    private void reactivateUser(User user) {
        user.setActive(true);
        user.setDeactivationTstamp(null);
    }
}

package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMLoginRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserRegisterRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMLoginResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;

public interface AuthService {
    void registerUser(FMUserRegisterRequestDTO request) throws FMException;
    FMLoginResponseDTO login(FMLoginRequestDTO request) throws FMException;
}

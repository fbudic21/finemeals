package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMRequestResetPasswordCodeRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMResetPasswordRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;

public interface ResetPasswordService {
    void resetPassword(FMResetPasswordRequestDTO request) throws FMException;
    void checkResetPasswordCode(FMRequestResetPasswordCodeRequestDTO request) throws FMException;
}

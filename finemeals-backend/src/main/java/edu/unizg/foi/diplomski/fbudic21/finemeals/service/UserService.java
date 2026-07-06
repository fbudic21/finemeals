package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMNewUserWeightRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserDetailsRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMGetUserResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMLastUpdateAfterGenerationResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMWeightHistoryResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.entity.User;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;
import org.springframework.data.repository.query.Param;

public interface UserService {
    FMGetUserResponseDTO getUserByUsername(@Param("username") String username) throws FMException;
    User getUserByEmail(@Param("email") String email);
    FMGetUserResponseDTO setUserDetails(FMUserDetailsRequestDTO request, String username) throws FMException;
    FMGetUserResponseDTO setNewUserWeight(FMNewUserWeightRequestDTO requestDTO, String username) throws FMException;
    User requireUserByUsername(@Param("username") String username) throws FMException;
    FMLastUpdateAfterGenerationResponseDTO isLastUpdateAfterGeneration(String username);
    void deactivateAccount(String username);
    void deleteDeactivatedAccountsWithCutoff();
    FMWeightHistoryResponseDTO getUserWeightHistory(String username);
}

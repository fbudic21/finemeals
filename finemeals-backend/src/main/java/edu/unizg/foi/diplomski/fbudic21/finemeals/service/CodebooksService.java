package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMCodebooksResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.exception.FMException;

public interface CodebooksService {
    FMCodebooksResponseDTO getCodebooks() throws FMException;
}

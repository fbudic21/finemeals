package edu.unizg.foi.diplomski.fbudic21.finemeals.controller;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMCodebooksResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.CodebooksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/codebooks")
public class CodebooksController {

    private final CodebooksService codebooksService;

    @GetMapping
    public ResponseEntity<FMCodebooksResponseDTO> getCodebooks() {
        return ResponseEntity.ok(codebooksService.getCodebooks());
    }
}

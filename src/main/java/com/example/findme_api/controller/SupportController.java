package com.example.findme_api.controller;

import com.example.findme_api.dto.support.SupportRequest;
import com.example.findme_api.dto.support.SupportResponse;
import com.example.findme_api.service.SupportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
public class SupportController {
    
    private final SupportService supportService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<SupportResponse>> sendSupportMessage(@Valid @RequestBody SupportRequest request) {
        SupportResponse response = supportService.createSupportMessage(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<SupportResponse>builder()
                        .success(true)
                        .message("Votre message a bien été envoyé. Notre équipe vous répondra dans les 24h.")
                        .data(response)
                        .build());
    }
}

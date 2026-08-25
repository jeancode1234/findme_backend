package com.example.findme_api.controller;

import com.example.findme_api.dto.address.*;
import com.example.findme_api.security.JwtService;
import com.example.findme_api.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {
    
    private final AddressService addressService;
    private final JwtService jwtService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<AddressListResponse>> getAddresses(
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        String userId = jwtService.extractUserId(token);
        AddressListResponse response = addressService.getUserAddresses(userId);
        return ResponseEntity.ok()
                .body(ApiResponse.<AddressListResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> getAddress(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        String userId = jwtService.extractUserId(token);
        AddressResponse response = addressService.getAddressById(id, userId);
        return ResponseEntity.ok()
                .body(ApiResponse.<AddressResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> createAddress(
            @Valid @RequestBody CreateAddressRequest request,
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        String userId = jwtService.extractUserId(token);
        AddressResponse response = addressService.createAddress(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<AddressResponse>builder()
                        .success(true)
                        .message("Adresse créée avec succès.")
                        .data(response)
                        .build());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @PathVariable String id,
            @Valid @RequestBody UpdateAddressRequest request,
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        String userId = jwtService.extractUserId(token);
        AddressResponse response = addressService.updateAddress(id, request, userId);
        return ResponseEntity.ok()
                .body(ApiResponse.<AddressResponse>builder()
                        .success(true)
                        .message("Adresse mise à jour avec succès.")
                        .data(response)
                        .build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        String userId = jwtService.extractUserId(token);
        addressService.deleteAddress(id, userId);
        return ResponseEntity.ok()
                .body(ApiResponse.<Void>builder()
                        .success(true)
                        .message("Adresse supprimée avec succès.")
                        .build());
    }
    
    @PostMapping("/draft")
    public ResponseEntity<ApiResponse<DraftResponse>> saveDraft(
            @Valid @RequestBody DraftAddressRequest request,
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        String userId = jwtService.extractUserId(token);
        String draftId = addressService.saveDraft(request, userId);
        return ResponseEntity.ok()
                .body(ApiResponse.<DraftResponse>builder()
                        .success(true)
                        .message("Brouillon sauvegardé.")
                        .data(DraftResponse.builder()
                                .draftId(draftId)
                                .savedAt(java.time.LocalDateTime.now())
                                .build())
                        .build());
    }
    
    @GetMapping("/{id}/export/pdf")
    public ResponseEntity<ApiResponse<PdfExportResponse>> exportPdf(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        String userId = jwtService.extractUserId(token);
        
        String downloadUrl = String.format("http://localhost:8080/api/addresses/%s/export/pdf/download", id);
        
        return ResponseEntity.ok()
                .body(ApiResponse.<PdfExportResponse>builder()
                        .success(true)
                        .message("PDF généré avec succès.")
                        .data(PdfExportResponse.builder()
                                .downloadUrl(downloadUrl)
                                .expiresAt(java.time.LocalDateTime.now().plusHours(1))
                                .build())
                        .build());
    }
}

package com.example.findme_api.controller;

import com.example.findme_api.dto.admin.*;
import com.example.findme_api.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    
    private final AdminService adminService;
    
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<AdminUserListResponse>> listUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String region) {
        AdminUserListResponse response = adminService.listUsers(page, limit, search, city, region);
        return ResponseEntity.ok()
                .body(ApiResponse.<AdminUserListResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }
    
    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<com.example.findme_api.dto.auth.UserResponse>> getUser(@PathVariable String id) {
        com.example.findme_api.dto.auth.UserResponse response = adminService.getUserById(id);
        return ResponseEntity.ok()
                .body(ApiResponse.<com.example.findme_api.dto.auth.UserResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }
    
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable String id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok()
                .body(ApiResponse.<Void>builder()
                        .success(true)
                        .message("Utilisateur et toutes ses données supprimés avec succès.")
                        .build());
    }
    
    @GetMapping("/addresses")
    public ResponseEntity<ApiResponse<AdminAddressListResponse>> listAddresses(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String region) {
        AdminAddressListResponse response = adminService.listAddresses(page, limit, city, district, region);
        return ResponseEntity.ok()
                .body(ApiResponse.<AdminAddressListResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }
    
    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable String id) {
        adminService.deleteAddress(id);
        return ResponseEntity.ok()
                .body(ApiResponse.<Void>builder()
                        .success(true)
                        .message("Adresse supprimée par l'administrateur.")
                        .build());
    }
    
    @GetMapping("/support")
    public ResponseEntity<ApiResponse<AdminSupportListResponse>> listSupportMessages(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String status) {
        AdminSupportListResponse response = adminService.listSupportMessages(page, limit, status);
        return ResponseEntity.ok()
                .body(ApiResponse.<AdminSupportListResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }
    
    @PatchMapping("/support/{id}")
    public ResponseEntity<ApiResponse<SupportMessageResponse>> updateSupportStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateSupportStatusRequest request) {
        SupportMessageResponse response = adminService.updateSupportStatus(id, request);
        return ResponseEntity.ok()
                .body(ApiResponse.<SupportMessageResponse>builder()
                        .success(true)
                        .message("Statut mis à jour.")
                        .data(response)
                        .build());
    }
    
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats() {
        DashboardStatsResponse response = adminService.getDashboardStats();
        return ResponseEntity.ok()
                .body(ApiResponse.<DashboardStatsResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }
}

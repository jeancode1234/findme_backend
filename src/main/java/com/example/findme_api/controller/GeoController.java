package com.example.findme_api.controller;

import com.example.findme_api.dto.geo.*;
import com.example.findme_api.service.GeoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/geo")
@RequiredArgsConstructor
public class GeoController {
    
    private final GeoService geoService;
    
    @GetMapping("/countries")
    public ResponseEntity<ApiResponse<CountryResponse>> getCountries() {
        CountryResponse response = geoService.getCountries();
        return ResponseEntity.ok()
                .body(ApiResponse.<CountryResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }
    
    @GetMapping("/cities")
    public ResponseEntity<ApiResponse<CityResponse>> getCities() {
        CityResponse response = geoService.getCities();
        return ResponseEntity.ok()
                .body(ApiResponse.<CityResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }
    
    @GetMapping("/reverse")
    public ResponseEntity<ApiResponse<ReverseGeocodingResponse>> reverseGeocode(
            @RequestParam BigDecimal lat,
            @RequestParam BigDecimal lng) {
        ReverseGeocodingResponse response = geoService.reverseGeocode(lat, lng);
        return ResponseEntity.ok()
                .body(ApiResponse.<ReverseGeocodingResponse>builder()
                        .success(true)
                        .data(response)
                        .build());
    }
}

package com.example.findme_api.dto.geo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReverseGeocodingResponse {
    
    private String country;
    private String countryCode;
    private String city;
    private String region;
    private String district;
    private String street;
    private String postalCode;
    private GpsCoordinates gps;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GpsCoordinates {
        private BigDecimal latitude;
        private BigDecimal longitude;
    }
}

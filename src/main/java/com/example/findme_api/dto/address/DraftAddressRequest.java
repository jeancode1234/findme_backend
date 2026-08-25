package com.example.findme_api.dto.address;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DraftAddressRequest {
    
    private String label;
    private String country;
    private String city;
    private String district;
    private String street;
    private String houseNumber;
    private String postalCode;
    private GpsCoordinates gps;
    private String photo;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GpsCoordinates {
        
        @DecimalMin(value = "-90.0", message = "La latitude doit être entre -90 et 90.")
        @DecimalMax(value = "90.0", message = "La latitude doit être entre -90 et 90.")
        private BigDecimal latitude;
        
        @DecimalMin(value = "-180.0", message = "La longitude doit être entre -180 et 180.")
        @DecimalMax(value = "180.0", message = "La longitude doit être entre -180 et 180.")
        private BigDecimal longitude;
    }
}

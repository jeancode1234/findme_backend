package com.example.findme_api.dto.address;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAddressRequest {
    
    private String label;
    
    @NotBlank(message = "Le pays est obligatoire.")
    private String country;
    
    @NotBlank(message = "La ville est obligatoire.")
    private String city;
    
    @NotBlank(message = "Le quartier est obligatoire.")
    private String district;
    
    @NotBlank(message = "La rue est obligatoire.")
    private String street;
    
    @NotBlank(message = "Le numéro de domicile est obligatoire.")
    private String houseNumber;
    
    private String postalCode;
    
    @NotBlank(message = "La position GPS est obligatoire.")
    private GpsCoordinates gps;
    
    @NotBlank(message = "La photo du bâtiment est obligatoire.")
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

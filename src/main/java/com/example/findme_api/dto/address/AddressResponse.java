package com.example.findme_api.dto.address;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressResponse {
    
    private String id;
    private String userId;
    private String userName;
    private String label;
    private String country;
    private String city;
    private String district;
    private String street;
    private String houseNumber;
    private String postalCode;
    private GpsCoordinates gps;
    private String photo;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GpsCoordinates {
        private BigDecimal latitude;
        private BigDecimal longitude;
    }
}

package com.example.findme_api.dto.geo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CityResponse {
    
    private String country;
    private String countryCode;
    private List<City> cities;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class City {
        private String id;
        private String name;
        private String region;
        private GpsCoordinates gps;
        private List<String> districts;
        
        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Builder
        public static class GpsCoordinates {
            private BigDecimal latitude;
            private BigDecimal longitude;
        }
    }
}

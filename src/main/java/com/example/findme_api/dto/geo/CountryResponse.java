package com.example.findme_api.dto.geo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CountryResponse {
    
    private List<Country> countries;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Country {
        private String code;
        private String name;
        private String flag;
        private String phonePrefix;
    }
}

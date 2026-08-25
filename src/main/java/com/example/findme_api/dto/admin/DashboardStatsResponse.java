package com.example.findme_api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsResponse {
    
    private Stats stats;
    private List<TopCity> topCities;
    private List<CoverageByRegion> coverageByRegion;
    private List<RecentActivity> recentActivity;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Stats {
        private Long totalUsers;
        private Long newUsersThisMonth;
        private Long totalAddresses;
        private Long newAddressesThisMonth;
        private Long pendingSupportMessages;
        private Long resolvedSupportMessages;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopCity {
        private String city;
        private String region;
        private Long count;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CoverageByRegion {
        private String region;
        private Integer percentage;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentActivity {
        private String type;
        private String description;
        private String timestamp;
    }
}

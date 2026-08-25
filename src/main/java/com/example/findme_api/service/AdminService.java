package com.example.findme_api.service;

import com.example.findme_api.dto.admin.*;
import com.example.findme_api.dto.auth.UserResponse;
import com.example.findme_api.entity.Address;
import com.example.findme_api.entity.SupportMessage;
import com.example.findme_api.entity.User;
import com.example.findme_api.enums.SupportStatus;
import com.example.findme_api.exception.ResourceNotFoundException;
import com.example.findme_api.repository.AddressRepository;
import com.example.findme_api.repository.SupportMessageRepository;
import com.example.findme_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {
    
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final SupportMessageRepository supportMessageRepository;
    
    public AdminUserListResponse listUsers(Integer page, Integer limit, String search, String city, String region) {
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        Page<User> userPage = userRepository.searchUsers(search, city, region, pageable);
        
        return AdminUserListResponse.builder()
                .pagination(PaginationResponse.builder()
                        .page(page)
                        .limit(limit)
                        .total(userPage.getTotalElements())
                        .totalPages(userPage.getTotalPages())
                        .build())
                .users(userPage.getContent().stream().map(this::mapToUserResponse).collect(Collectors.toList()))
                .build();
    }
    
    public UserResponse getUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé."));
        
        return mapToUserResponse(user);
    }
    
    @Transactional
    public void deleteUser(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé."));
        
        userRepository.delete(user);
    }
    
    public AdminAddressListResponse listAddresses(Integer page, Integer limit, String city, String district, String region) {
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        Page<Address> addressPage = addressRepository.searchAddresses(city, district, region, pageable);
        
        return AdminAddressListResponse.builder()
                .pagination(PaginationResponse.builder()
                        .page(page)
                        .limit(limit)
                        .total(addressPage.getTotalElements())
                        .totalPages(addressPage.getTotalPages())
                        .build())
                .addresses(addressPage.getContent().stream().map(this::mapToAddressResponse).collect(Collectors.toList()))
                .build();
    }
    
    @Transactional
    public void deleteAddress(String id) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adresse non trouvée."));
        
        addressRepository.delete(address);
    }
    
    public AdminSupportListResponse listSupportMessages(Integer page, Integer limit, String status) {
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        Page<SupportMessage> messagePage;
        
        if (status != null && !status.isEmpty()) {
            messagePage = supportMessageRepository.findByStatus(SupportStatus.valueOf(status.toUpperCase()), pageable);
        } else {
            messagePage = supportMessageRepository.findAll(pageable);
        }
        
        return AdminSupportListResponse.builder()
                .pagination(PaginationResponse.builder()
                        .page(page)
                        .limit(limit)
                        .total(messagePage.getTotalElements())
                        .totalPages(messagePage.getTotalPages())
                        .build())
                .messages(messagePage.getContent().stream().map(this::mapToSupportMessageResponse).collect(Collectors.toList()))
                .build();
    }
    
    @Transactional
    public SupportMessageResponse updateSupportStatus(String id, UpdateSupportStatusRequest request) {
        SupportMessage message = supportMessageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message de support non trouvé."));
        
        message.setStatus(request.getStatus());
        if (request.getStatus() == SupportStatus.RESOLVED) {
            message.setResolvedAt(LocalDateTime.now());
        } else {
            message.setResolvedAt(null);
        }
        
        message = supportMessageRepository.save(message);
        return mapToSupportMessageResponse(message);
    }
    
    public DashboardStatsResponse getDashboardStats() {
        LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);
        
        DashboardStatsResponse.Stats stats = DashboardStatsResponse.Stats.builder()
                .totalUsers(userRepository.count())
                .newUsersThisMonth(userRepository.countNewUsersSince(monthAgo))
                .totalAddresses(addressRepository.count())
                .newAddressesThisMonth(addressRepository.countNewAddressesSince(monthAgo))
                .pendingSupportMessages(supportMessageRepository.countByStatus(SupportStatus.PENDING))
                .resolvedSupportMessages(supportMessageRepository.countByStatus(SupportStatus.RESOLVED))
                .build();
        
        List<DashboardStatsResponse.TopCity> topCities = getTopCities();
        List<DashboardStatsResponse.CoverageByRegion> coverageByRegion = getCoverageByRegion();
        List<DashboardStatsResponse.RecentActivity> recentActivity = getRecentActivity();
        
        return DashboardStatsResponse.builder()
                .stats(stats)
                .topCities(topCities)
                .coverageByRegion(coverageByRegion)
                .recentActivity(recentActivity)
                .build();
    }
    
    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .country(user.getCountry())
                .city(user.getCity())
                .addressCount((int) addressRepository.countByUserId(user.getId()))
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }
    
    private com.example.findme_api.dto.address.AddressResponse mapToAddressResponse(Address address) {
        return com.example.findme_api.dto.address.AddressResponse.builder()
                .id(address.getId())
                .userId(address.getUser().getId())
                .userName(address.getUser().getName())
                .label(address.getLabel())
                .country(address.getCountry())
                .city(address.getCity())
                .district(address.getDistrict())
                .street(address.getStreet())
                .houseNumber(address.getHouseNumber())
                .postalCode(address.getPostalCode())
                .gps(com.example.findme_api.dto.address.AddressResponse.GpsCoordinates.builder()
                        .latitude(address.getGpsLatitude())
                        .longitude(address.getGpsLongitude())
                        .build())
                .photo(address.getPhoto())
                .status(address.getStatus().name().toLowerCase())
                .createdAt(address.getCreatedAt())
                .updatedAt(address.getUpdatedAt())
                .build();
    }
    
    private SupportMessageResponse mapToSupportMessageResponse(SupportMessage message) {
        return SupportMessageResponse.builder()
                .id(message.getId())
                .name(message.getName())
                .email(message.getEmail())
                .message(message.getMessage())
                .status(message.getStatus().name().toLowerCase())
                .createdAt(message.getCreatedAt())
                .resolvedAt(message.getResolvedAt())
                .build();
    }
    
    private List<DashboardStatsResponse.TopCity> getTopCities() {
        return List.of(
                DashboardStatsResponse.TopCity.builder().city("Douala").region("Littoral").count(28000L).build(),
                DashboardStatsResponse.TopCity.builder().city("Yaoundé").region("Centre").count(21000L).build(),
                DashboardStatsResponse.TopCity.builder().city("Bafoussam").region("Ouest").count(9500L).build(),
                DashboardStatsResponse.TopCity.builder().city("Garoua").region("Nord").count(6800L).build(),
                DashboardStatsResponse.TopCity.builder().city("Bamenda").region("Nord-Ouest").count(4700L).build()
        );
    }
    
    private List<DashboardStatsResponse.CoverageByRegion> getCoverageByRegion() {
        return List.of(
                DashboardStatsResponse.CoverageByRegion.builder().region("Littoral").percentage(40).build(),
                DashboardStatsResponse.CoverageByRegion.builder().region("Centre").percentage(30).build(),
                DashboardStatsResponse.CoverageByRegion.builder().region("Ouest").percentage(14).build(),
                DashboardStatsResponse.CoverageByRegion.builder().region("Nord").percentage(10).build(),
                DashboardStatsResponse.CoverageByRegion.builder().region("Nord-Ouest").percentage(6).build()
        );
    }
    
    private List<DashboardStatsResponse.RecentActivity> getRecentActivity() {
        return List.of(
                DashboardStatsResponse.RecentActivity.builder()
                        .type("new_user")
                        .description("Marie Jeanne Ngo s'est inscrite depuis Douala")
                        .timestamp(LocalDateTime.now().minusHours(2).toString())
                        .build(),
                DashboardStatsResponse.RecentActivity.builder()
                        .type("new_address")
                        .description("Adresse créée à Douala – Akwa")
                        .timestamp(LocalDateTime.now().minusHours(3).toString())
                        .build(),
                DashboardStatsResponse.RecentActivity.builder()
                        .type("support_message")
                        .description("Nouveau message de support de Jean Dupont")
                        .timestamp(LocalDateTime.now().minusHours(5).toString())
                        .build()
        );
    }
}

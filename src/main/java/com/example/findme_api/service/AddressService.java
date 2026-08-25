package com.example.findme_api.service;

import com.example.findme_api.dto.address.*;
import com.example.findme_api.entity.Address;
import com.example.findme_api.entity.DraftAddress;
import com.example.findme_api.entity.User;
import com.example.findme_api.enums.AddressStatus;
import com.example.findme_api.exception.AddressLimitReachedException;
import com.example.findme_api.exception.ForbiddenException;
import com.example.findme_api.exception.ResourceNotFoundException;
import com.example.findme_api.repository.AddressRepository;
import com.example.findme_api.repository.DraftAddressRepository;
import com.example.findme_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressService {
    
    private static final int MAX_ADDRESSES = 4;
    
    private final AddressRepository addressRepository;
    private final DraftAddressRepository draftAddressRepository;
    private final UserRepository userRepository;
    
    public AddressListResponse getUserAddresses(String userId) {
        List<Address> addresses = addressRepository.findByUserIdOrderByCreatedAtDesc(userId);
        long count = addressRepository.countByUserId(userId);
        int remaining = Math.max(0, MAX_ADDRESSES - (int) count);
        
        return AddressListResponse.builder()
                .total((int) count)
                .remaining(remaining)
                .addresses(addresses.stream().map(this::mapToAddressResponse).collect(Collectors.toList()))
                .build();
    }
    
    public AddressResponse getAddressById(String id, String userId) {
        Address address = addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cette adresse est introuvable ou ne vous appartient pas."));
        
        return mapToAddressResponse(address);
    }
    
    @Transactional
    public AddressResponse createAddress(CreateAddressRequest request, String userId) {
        long currentCount = addressRepository.countByUserId(userId);
        if (currentCount >= MAX_ADDRESSES) {
            throw new AddressLimitReachedException("Vous avez atteint la limite de 4 adresses. Supprimez une adresse existante pour en créer une nouvelle.");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé."));
        
        Address address = Address.builder()
                .id(UUID.randomUUID().toString())
                .user(user)
                .label(request.getLabel())
                .country(request.getCountry())
                .city(request.getCity())
                .district(request.getDistrict())
                .street(request.getStreet())
                .houseNumber(request.getHouseNumber())
                .postalCode(request.getPostalCode())
                .gpsLatitude(request.getGps().getLatitude())
                .gpsLongitude(request.getGps().getLongitude())
                .photo(request.getPhoto())
                .status(AddressStatus.ACTIVE)
                .build();
        
        address = addressRepository.save(address);
        return mapToAddressResponse(address);
    }
    
    @Transactional
    public AddressResponse updateAddress(String id, UpdateAddressRequest request, String userId) {
        Address address = addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ForbiddenException("Vous n'êtes pas autorisé à modifier cette adresse."));
        
        if (request.getLabel() != null) {
            address.setLabel(request.getLabel());
        }
        if (request.getCity() != null) {
            address.setCity(request.getCity());
        }
        if (request.getDistrict() != null) {
            address.setDistrict(request.getDistrict());
        }
        if (request.getStreet() != null) {
            address.setStreet(request.getStreet());
        }
        if (request.getHouseNumber() != null) {
            address.setHouseNumber(request.getHouseNumber());
        }
        if (request.getPostalCode() != null) {
            address.setPostalCode(request.getPostalCode());
        }
        if (request.getGps() != null) {
            address.setGpsLatitude(request.getGps().getLatitude());
            address.setGpsLongitude(request.getGps().getLongitude());
        }
        if (request.getPhoto() != null) {
            address.setPhoto(request.getPhoto());
        }
        
        address = addressRepository.save(address);
        return mapToAddressResponse(address);
    }
    
    @Transactional
    public void deleteAddress(String id, String userId) {
        Address address = addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cette adresse est introuvable ou ne vous appartient pas."));
        
        addressRepository.delete(address);
    }
    
    @Transactional
    public String saveDraft(DraftAddressRequest request, String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé."));
        
        DraftAddress draft = DraftAddress.builder()
                .id(UUID.randomUUID().toString())
                .user(user)
                .label(request.getLabel())
                .country(request.getCountry())
                .city(request.getCity())
                .district(request.getDistrict())
                .street(request.getStreet())
                .houseNumber(request.getHouseNumber())
                .postalCode(request.getPostalCode())
                .gpsLatitude(request.getGps() != null ? request.getGps().getLatitude() : null)
                .gpsLongitude(request.getGps() != null ? request.getGps().getLongitude() : null)
                .photo(request.getPhoto())
                .savedAt(LocalDateTime.now())
                .build();
        
        draft = draftAddressRepository.save(draft);
        return draft.getId();
    }
    
    private AddressResponse mapToAddressResponse(Address address) {
        return AddressResponse.builder()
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
                .gps(AddressResponse.GpsCoordinates.builder()
                        .latitude(address.getGpsLatitude())
                        .longitude(address.getGpsLongitude())
                        .build())
                .photo(address.getPhoto())
                .status(address.getStatus().name().toLowerCase())
                .createdAt(address.getCreatedAt())
                .updatedAt(address.getUpdatedAt())
                .build();
    }
}

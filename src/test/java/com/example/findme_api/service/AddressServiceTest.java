package com.example.findme_api.service;

import com.example.findme_api.dto.address.CreateAddressRequest;
import com.example.findme_api.dto.address.DraftAddressRequest;
import com.example.findme_api.dto.address.UpdateAddressRequest;
import com.example.findme_api.entity.Address;
import com.example.findme_api.entity.DraftAddress;
import com.example.findme_api.entity.User;
import com.example.findme_api.enums.AddressStatus;
import com.example.findme_api.exception.AddressLimitReachedException;
import com.example.findme_api.exception.ResourceNotFoundException;
import com.example.findme_api.repository.AddressRepository;
import com.example.findme_api.repository.DraftAddressRepository;
import com.example.findme_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {
    
    @Mock
    private AddressRepository addressRepository;
    
    @Mock
    private DraftAddressRepository draftAddressRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private AddressService addressService;
    
    private User testUser;
    private Address testAddress;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID().toString())
                .name("Test User")
                .email("test@example.com")
                .build();
        
        testAddress = Address.builder()
                .id(UUID.randomUUID().toString())
                .user(testUser)
                .label("Maison")
                .country("Cameroun")
                .city("Douala")
                .district("Akwa")
                .street("Rue Alfred Saker")
                .houseNumber("123")
                .gpsLatitude(new BigDecimal("4.0511"))
                .gpsLongitude(new BigDecimal("9.7679"))
                .status(AddressStatus.ACTIVE)
                .createdAt(java.time.LocalDateTime.now())
                .updatedAt(java.time.LocalDateTime.now())
                .build();
    }
    
    @Test
    void testGetUserAddresses() {
        when(addressRepository.findByUserIdOrderByCreatedAtDesc(anyString()))
                .thenReturn(List.of(testAddress));
        when(addressRepository.countByUserId(anyString())).thenReturn(1L);
        
        var response = addressService.getUserAddresses(testUser.getId());
        
        assertNotNull(response);
        assertEquals(1, response.getTotal());
        assertEquals(3, response.getRemaining());
        assertFalse(response.getAddresses().isEmpty());
    }
    
    @Test
    void testGetAddressById() {
        when(addressRepository.findByIdAndUserId(anyString(), anyString()))
                .thenReturn(Optional.of(testAddress));
        
        var response = addressService.getAddressById(testAddress.getId(), testUser.getId());
        
        assertNotNull(response);
        assertEquals(testAddress.getId(), response.getId());
        assertEquals("Maison", response.getLabel());
    }
    
    @Test
    void testGetAddressByIdNotFound() {
        when(addressRepository.findByIdAndUserId(anyString(), anyString()))
                .thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> 
                addressService.getAddressById("invalid-id", testUser.getId()));
    }
    
    @Test
    void testCreateAddressSuccess() {
        when(addressRepository.countByUserId(anyString())).thenReturn(0L);
        when(userRepository.findById(anyString())).thenReturn(Optional.of(testUser));
        when(addressRepository.save(any(Address.class))).thenReturn(testAddress);
        
        CreateAddressRequest request = CreateAddressRequest.builder()
                .label("Maison")
                .country("Cameroun")
                .city("Douala")
                .district("Akwa")
                .street("Rue Alfred Saker")
                .houseNumber("123")
                .gps(CreateAddressRequest.GpsCoordinates.builder()
                        .latitude(new BigDecimal("4.0511"))
                        .longitude(new BigDecimal("9.7679"))
                        .build())
                .photo("/uploads/photo.jpg")
                .build();
        
        var response = addressService.createAddress(request, testUser.getId());
        
        assertNotNull(response);
        assertEquals("Maison", response.getLabel());
        verify(addressRepository, times(1)).save(any(Address.class));
    }
    
    @Test
    void testCreateAddressLimitReached() {
        when(addressRepository.countByUserId(anyString())).thenReturn(4L);
        
        CreateAddressRequest request = CreateAddressRequest.builder()
                .label("Maison")
                .country("Cameroun")
                .city("Douala")
                .district("Akwa")
                .street("Rue Alfred Saker")
                .houseNumber("123")
                .gps(CreateAddressRequest.GpsCoordinates.builder()
                        .latitude(new BigDecimal("4.0511"))
                        .longitude(new BigDecimal("9.7679"))
                        .build())
                .photo("/uploads/photo.jpg")
                .build();
        
        assertThrows(AddressLimitReachedException.class, () -> 
                addressService.createAddress(request, testUser.getId()));
    }
    
    @Test
    void testUpdateAddressSuccess() {
        when(addressRepository.findByIdAndUserId(anyString(), anyString()))
                .thenReturn(Optional.of(testAddress));
        when(addressRepository.save(any(Address.class))).thenReturn(testAddress);
        
        UpdateAddressRequest request = UpdateAddressRequest.builder()
                .label("Nouveau label")
                .city("Yaoundé")
                .build();
        
        var response = addressService.updateAddress(testAddress.getId(), request, testUser.getId());
        
        assertNotNull(response);
        verify(addressRepository, times(1)).save(any(Address.class));
    }
    
    @Test
    void testDeleteAddressSuccess() {
        when(addressRepository.findByIdAndUserId(anyString(), anyString()))
                .thenReturn(Optional.of(testAddress));
        
        addressService.deleteAddress(testAddress.getId(), testUser.getId());
        
        verify(addressRepository, times(1)).delete(testAddress);
    }
    
    @Test
    void testSaveDraftSuccess() {
        when(userRepository.findById(anyString())).thenReturn(Optional.of(testUser));
        when(draftAddressRepository.save(any(DraftAddress.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        DraftAddressRequest request = DraftAddressRequest.builder()
                .label("Brouillon")
                .country("Cameroun")
                .city("Douala")
                .district("Akwa")
                .build();
        
        String draftId = addressService.saveDraft(request, testUser.getId());
        
        assertNotNull(draftId);
        verify(draftAddressRepository, times(1)).save(any(DraftAddress.class));
    }
}

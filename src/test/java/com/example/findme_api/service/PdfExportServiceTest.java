package com.example.findme_api.service;

import com.example.findme_api.entity.Address;
import com.example.findme_api.entity.User;
import com.example.findme_api.enums.AddressStatus;
import com.example.findme_api.exception.ResourceNotFoundException;
import com.example.findme_api.repository.AddressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PdfExportServiceTest {
    
    @Mock
    private AddressRepository addressRepository;
    
    @InjectMocks
    private PdfExportService pdfExportService;
    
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
                .postalCode("BP 2858")
                .gpsLatitude(new BigDecimal("4.0511"))
                .gpsLongitude(new BigDecimal("9.7679"))
                .status(AddressStatus.ACTIVE)
                .updatedAt(java.time.LocalDateTime.now())
                .build();
    }
    
    @Test
    void testGenerateAddressPdfSuccess() throws Exception {
        when(addressRepository.findByIdAndUserId(anyString(), anyString()))
                .thenReturn(Optional.of(testAddress));
        
        byte[] pdfBytes = pdfExportService.generateAddressPdf(testAddress.getId(), testUser.getId());
        
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
        assertTrue(pdfBytes.length > 100); // PDF should have some content
    }
    
    @Test
    void testGenerateAddressPdfNotFound() {
        when(addressRepository.findByIdAndUserId(anyString(), anyString()))
                .thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> 
                pdfExportService.generateAddressPdf("invalid-id", testUser.getId()));
    }
    
    @Test
    void testGenerateAddressPdfWithoutPostalCode() throws Exception {
        testAddress.setPostalCode(null);
        when(addressRepository.findByIdAndUserId(anyString(), anyString()))
                .thenReturn(Optional.of(testAddress));
        
        byte[] pdfBytes = pdfExportService.generateAddressPdf(testAddress.getId(), testUser.getId());
        
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
    }
}

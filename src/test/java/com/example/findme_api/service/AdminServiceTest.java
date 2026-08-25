package com.example.findme_api.service;

import com.example.findme_api.dto.admin.UpdateSupportStatusRequest;
import com.example.findme_api.entity.Address;
import com.example.findme_api.entity.SupportMessage;
import com.example.findme_api.entity.User;
import com.example.findme_api.enums.SupportStatus;
import com.example.findme_api.exception.ResourceNotFoundException;
import com.example.findme_api.repository.AddressRepository;
import com.example.findme_api.repository.SupportMessageRepository;
import com.example.findme_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private AddressRepository addressRepository;
    
    @Mock
    private SupportMessageRepository supportMessageRepository;
    
    @InjectMocks
    private AdminService adminService;
    
    private User testUser;
    private Address testAddress;
    private SupportMessage testMessage;
    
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
                .build();
        
        testMessage = SupportMessage.builder()
                .id(UUID.randomUUID().toString())
                .name("Test User")
                .email("test@example.com")
                .message("Test message")
                .status(SupportStatus.PENDING)
                .build();
    }
    
    @Test
    void testListUsers() {
        Page<User> userPage = new PageImpl<>(List.of(testUser));
        when(userRepository.searchUsers(any(), any(), any(), any(Pageable.class)))
                .thenReturn(userPage);
        
        var response = adminService.listUsers(1, 10, null, null, null);
        
        assertNotNull(response);
        assertNotNull(response.getPagination());
        assertEquals(1, response.getPagination().getPage());
        assertEquals(10, response.getPagination().getLimit());
        assertFalse(response.getUsers().isEmpty());
    }
    
    @Test
    void testGetUserById() {
        when(userRepository.findById(anyString())).thenReturn(Optional.of(testUser));
        
        var response = adminService.getUserById(testUser.getId());
        
        assertNotNull(response);
        assertEquals(testUser.getId(), response.getId());
        assertEquals(testUser.getName(), response.getName());
    }
    
    @Test
    void testGetUserByIdNotFound() {
        when(userRepository.findById(anyString())).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> 
                adminService.getUserById("invalid-id"));
    }
    
    @Test
    void testDeleteUser() {
        when(userRepository.findById(anyString())).thenReturn(Optional.of(testUser));
        
        adminService.deleteUser(testUser.getId());
        
        verify(userRepository, times(1)).delete(testUser);
    }
    
    @Test
    void testListAddresses() {
        Page<Address> addressPage = new PageImpl<>(List.of(testAddress));
        when(addressRepository.searchAddresses(any(), any(), any(), any(Pageable.class)))
                .thenReturn(addressPage);
        
        var response = adminService.listAddresses(1, 10, null, null, null);
        
        assertNotNull(response);
        assertNotNull(response.getPagination());
        assertFalse(response.getAddresses().isEmpty());
    }
    
    @Test
    void testDeleteAddress() {
        when(addressRepository.findById(anyString())).thenReturn(Optional.of(testAddress));
        
        adminService.deleteAddress(testAddress.getId());
        
        verify(addressRepository, times(1)).delete(testAddress);
    }
    
    @Test
    void testListSupportMessages() {
        Page<SupportMessage> messagePage = new PageImpl<>(List.of(testMessage));
        when(supportMessageRepository.findAll(any(Pageable.class)))
                .thenReturn(messagePage);
        
        var response = adminService.listSupportMessages(1, 10, null);
        
        assertNotNull(response);
        assertNotNull(response.getPagination());
        assertFalse(response.getMessages().isEmpty());
    }
    
    @Test
    void testListSupportMessagesWithStatus() {
        Page<SupportMessage> messagePage = new PageImpl<>(List.of(testMessage));
        when(supportMessageRepository.findByStatus(any(SupportStatus.class), any(Pageable.class)))
                .thenReturn(messagePage);
        
        var response = adminService.listSupportMessages(1, 10, "PENDING");
        
        assertNotNull(response);
        assertFalse(response.getMessages().isEmpty());
    }
    
    @Test
    void testUpdateSupportStatus() {
        when(supportMessageRepository.findById(anyString())).thenReturn(Optional.of(testMessage));
        when(supportMessageRepository.save(any(SupportMessage.class))).thenReturn(testMessage);
        
        UpdateSupportStatusRequest request = UpdateSupportStatusRequest.builder()
                .status(SupportStatus.RESOLVED)
                .build();
        
        var response = adminService.updateSupportStatus(testMessage.getId(), request);
        
        assertNotNull(response);
        assertEquals("resolved", response.getStatus());
        assertNotNull(response.getResolvedAt());
        verify(supportMessageRepository, times(1)).save(any(SupportMessage.class));
    }
    
    @Test
    void testUpdateSupportStatusToPending() {
        testMessage.setStatus(SupportStatus.RESOLVED);
        when(supportMessageRepository.findById(anyString())).thenReturn(Optional.of(testMessage));
        when(supportMessageRepository.save(any(SupportMessage.class))).thenReturn(testMessage);
        
        UpdateSupportStatusRequest request = UpdateSupportStatusRequest.builder()
                .status(SupportStatus.PENDING)
                .build();
        
        var response = adminService.updateSupportStatus(testMessage.getId(), request);
        
        assertNotNull(response);
        assertEquals("pending", response.getStatus());
        assertNull(response.getResolvedAt());
    }
    
    @Test
    void testGetDashboardStats() {
        when(userRepository.count()).thenReturn(100L);
        when(userRepository.countNewUsersSince(any(LocalDateTime.class))).thenReturn(10L);
        when(addressRepository.count()).thenReturn(200L);
        when(addressRepository.countNewAddressesSince(any(LocalDateTime.class))).thenReturn(20L);
        when(supportMessageRepository.countByStatus(SupportStatus.PENDING)).thenReturn(5L);
        when(supportMessageRepository.countByStatus(SupportStatus.RESOLVED)).thenReturn(15L);
        
        var response = adminService.getDashboardStats();
        
        assertNotNull(response);
        assertNotNull(response.getStats());
        assertEquals(100L, response.getStats().getTotalUsers());
        assertEquals(10L, response.getStats().getNewUsersThisMonth());
        assertEquals(200L, response.getStats().getTotalAddresses());
        assertEquals(20L, response.getStats().getNewAddressesThisMonth());
        assertEquals(5L, response.getStats().getPendingSupportMessages());
        assertEquals(15L, response.getStats().getResolvedSupportMessages());
        assertNotNull(response.getTopCities());
        assertNotNull(response.getCoverageByRegion());
        assertNotNull(response.getRecentActivity());
    }
}

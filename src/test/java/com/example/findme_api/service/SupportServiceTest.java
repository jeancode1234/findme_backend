package com.example.findme_api.service;

import com.example.findme_api.dto.support.SupportRequest;
import com.example.findme_api.dto.support.SupportResponse;
import com.example.findme_api.entity.SupportMessage;
import com.example.findme_api.enums.SupportStatus;
import com.example.findme_api.repository.SupportMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupportServiceTest {
    
    @Mock
    private SupportMessageRepository supportMessageRepository;
    
    @InjectMocks
    private SupportService supportService;
    
    @Test
    void testCreateSupportMessageSuccess() {
        SupportMessage testMessage = SupportMessage.builder()
                .id(UUID.randomUUID().toString())
                .name("Test User")
                .email("test@example.com")
                .message("Test message")
                .status(SupportStatus.PENDING)
                .createdAt(java.time.LocalDateTime.now())
                .build();
        
        when(supportMessageRepository.save(any(SupportMessage.class))).thenReturn(testMessage);
        
        SupportRequest request = SupportRequest.builder()
                .name("Test User")
                .email("test@example.com")
                .message("Test message")
                .build();
        
        SupportResponse response = supportService.createSupportMessage(request);
        
        assertNotNull(response);
        assertEquals(testMessage.getId(), response.getTicketId());
        assertNotNull(response.getCreatedAt());
        verify(supportMessageRepository, times(1)).save(any(SupportMessage.class));
    }
    
    @Test
    void testCreateSupportMessageSetsPendingStatus() {
        SupportMessage testMessage = SupportMessage.builder()
                .id(UUID.randomUUID().toString())
                .name("Test User")
                .email("test@example.com")
                .message("Test message")
                .status(SupportStatus.PENDING)
                .build();
        
        when(supportMessageRepository.save(any(SupportMessage.class))).thenAnswer(invocation -> {
            SupportMessage msg = invocation.getArgument(0);
            assertEquals(SupportStatus.PENDING, msg.getStatus());
            return testMessage;
        });
        
        SupportRequest request = SupportRequest.builder()
                .name("Test User")
                .email("test@example.com")
                .message("Test message")
                .build();
        
        supportService.createSupportMessage(request);
        
        verify(supportMessageRepository, times(1)).save(any(SupportMessage.class));
    }
}

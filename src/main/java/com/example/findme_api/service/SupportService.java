package com.example.findme_api.service;

import com.example.findme_api.dto.support.SupportRequest;
import com.example.findme_api.dto.support.SupportResponse;
import com.example.findme_api.entity.SupportMessage;
import com.example.findme_api.enums.SupportStatus;
import com.example.findme_api.repository.SupportMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupportService {
    
    private final SupportMessageRepository supportMessageRepository;
    
    @Transactional
    public SupportResponse createSupportMessage(SupportRequest request) {
        SupportMessage message = SupportMessage.builder()
                .id(UUID.randomUUID().toString())
                .name(request.getName())
                .email(request.getEmail())
                .message(request.getMessage())
                .status(SupportStatus.PENDING)
                .build();
        
        message = supportMessageRepository.save(message);
        
        return SupportResponse.builder()
                .ticketId(message.getId())
                .createdAt(message.getCreatedAt())
                .build();
    }
}

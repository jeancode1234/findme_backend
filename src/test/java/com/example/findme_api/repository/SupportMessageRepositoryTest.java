package com.example.findme_api.repository;

import com.example.findme_api.entity.SupportMessage;
import com.example.findme_api.enums.SupportStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class SupportMessageRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private SupportMessageRepository supportMessageRepository;
    
    private SupportMessage testMessage;
    
    @BeforeEach
    void setUp() {
        testMessage = SupportMessage.builder()
                .id(java.util.UUID.randomUUID().toString())
                .name("Test User")
                .email("test@example.com")
                .message("Test message")
                .status(SupportStatus.PENDING)
                .build();
        testMessage = supportMessageRepository.save(testMessage);
    }
    
    @Test
    void testFindByStatus() {
        Page<SupportMessage> page = supportMessageRepository.findByStatus(
                SupportStatus.PENDING, PageRequest.of(0, 10));
        
        assertNotNull(page);
        assertTrue(page.getTotalElements() > 0);
        assertEquals(SupportStatus.PENDING, page.getContent().get(0).getStatus());
    }
    
    @Test
    void testFindByStatusNoResults() {
        Page<SupportMessage> page = supportMessageRepository.findByStatus(
                SupportStatus.RESOLVED, PageRequest.of(0, 10));
        
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
    }
    
    @Test
    void testCountByStatus() {
        long count = supportMessageRepository.countByStatus(SupportStatus.PENDING);
        
        assertTrue(count >= 1);
    }
    
    @Test
    void testCountByStatusZero() {
        long count = supportMessageRepository.countByStatus(SupportStatus.RESOLVED);
        
        assertEquals(0, count);
    }
    
    @Test
    void testCountSince() {
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        long count = supportMessageRepository.countSince(yesterday);
        
        assertTrue(count >= 1);
    }
    
    @Test
    void testCountSinceOldDate() {
        LocalDateTime oldDate = LocalDateTime.now().minusYears(10);
        long count = supportMessageRepository.countSince(oldDate);
        
        assertTrue(count >= 1);
    }
    
    @Test
    void testSaveAndRetrieve() {
        SupportMessage newMessage = SupportMessage.builder()
                .name("Another User")
                .email("another@example.com")
                .message("Another message")
                .status(SupportStatus.PENDING)
                .build();
        
        SupportMessage saved = supportMessageRepository.save(newMessage);
        
        assertNotNull(saved.getId());
        assertEquals("Another User", saved.getName());
        assertEquals("another@example.com", saved.getEmail());
    }
    
    @Test
    void testUpdateStatus() {
        testMessage.setStatus(SupportStatus.RESOLVED);
        testMessage.setResolvedAt(LocalDateTime.now());
        
        SupportMessage updated = supportMessageRepository.save(testMessage);
        
        assertEquals(SupportStatus.RESOLVED, updated.getStatus());
        assertNotNull(updated.getResolvedAt());
    }
}

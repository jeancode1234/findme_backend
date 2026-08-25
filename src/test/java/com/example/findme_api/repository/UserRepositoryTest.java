package com.example.findme_api.repository;

import com.example.findme_api.entity.User;
import com.example.findme_api.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private UserRepository userRepository;
    
    private User testUser;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(java.util.UUID.randomUUID().toString())
                .name("Test User")
                .email("test@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .city("Douala")
                .country("Cameroun")
                .build();
        testUser = userRepository.save(testUser);
    }
    
    @Test
    void testFindByEmail() {
        Optional<User> found = userRepository.findByEmail("test@example.com");
        
        assertTrue(found.isPresent());
        assertEquals("test@example.com", found.get().getEmail());
        assertEquals("Test User", found.get().getName());
    }
    
    @Test
    void testFindByEmailNotFound() {
        Optional<User> found = userRepository.findByEmail("nonexistent@example.com");
        
        assertFalse(found.isPresent());
    }
    
    @Test
    void testExistsByEmail() {
        assertTrue(userRepository.existsByEmail("test@example.com"));
    }
    
    @Test
    void testExistsByEmailFalse() {
        assertFalse(userRepository.existsByEmail("nonexistent@example.com"));
    }
    
    @Test
    void testSearchUsers() {
        Page<User> page = userRepository.searchUsers(
                "Test", "Douala", "Cameroun", PageRequest.of(0, 10));
        
        assertNotNull(page);
        assertTrue(page.getTotalElements() > 0);
        assertEquals("Test User", page.getContent().get(0).getName());
    }
    
    @Test
    void testSearchUsersWithNullParams() {
        Page<User> page = userRepository.searchUsers(
                null, null, null, PageRequest.of(0, 10));
        
        assertNotNull(page);
        assertTrue(page.getTotalElements() > 0);
    }
    
    @Test
    void testSearchUsersByEmail() {
        Page<User> page = userRepository.searchUsers(
                "test@example.com", null, null, PageRequest.of(0, 10));
        
        assertNotNull(page);
        assertTrue(page.getTotalElements() > 0);
    }
    
    @Test
    void testCountByRole() {
        long count = userRepository.countByRole(Role.USER);
        
        assertTrue(count >= 1);
    }
    
    @Test
    void testCountNewUsersSince() {
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        long count = userRepository.countNewUsersSince(yesterday);
        
        assertTrue(count >= 1);
    }
    
    @Test
    void testCountNewUsersSinceOldDate() {
        LocalDateTime oldDate = LocalDateTime.now().minusYears(10);
        long count = userRepository.countNewUsersSince(oldDate);
        
        assertTrue(count >= 1);
    }
}

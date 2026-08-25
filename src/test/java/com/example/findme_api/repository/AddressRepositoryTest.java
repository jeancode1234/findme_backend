package com.example.findme_api.repository;

import com.example.findme_api.entity.Address;
import com.example.findme_api.entity.User;
import com.example.findme_api.enums.AddressStatus;
import com.example.findme_api.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class AddressRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private AddressRepository addressRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private User testUser;
    private Address testAddress;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(java.util.UUID.randomUUID().toString())
                .name("Test User")
                .email("test@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .build();
        testUser = userRepository.save(testUser);
        
        testAddress = Address.builder()
                .id(java.util.UUID.randomUUID().toString())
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
                .build();
        testAddress = addressRepository.save(testAddress);
    }
    
    @Test
    void testFindByUserIdOrderByCreatedAtDesc() {
        List<Address> addresses = addressRepository.findByUserIdOrderByCreatedAtDesc(testUser.getId());
        
        assertNotNull(addresses);
        assertFalse(addresses.isEmpty());
        assertEquals(testUser.getId(), addresses.get(0).getUser().getId());
    }
    
    @Test
    void testFindByIdAndUserId() {
        Optional<Address> found = addressRepository.findByIdAndUserId(testAddress.getId(), testUser.getId());
        
        assertTrue(found.isPresent());
        assertEquals(testAddress.getId(), found.get().getId());
        assertEquals(testUser.getId(), found.get().getUser().getId());
    }
    
    @Test
    void testFindByIdAndUserIdNotFound() {
        Optional<Address> found = addressRepository.findByIdAndUserId("wrong-id", testUser.getId());
        
        assertFalse(found.isPresent());
    }
    
    @Test
    void testCountByUserId() {
        long count = addressRepository.countByUserId(testUser.getId());
        
        assertEquals(1L, count);
    }
    
    @Test
    void testSearchAddresses() {
        Page<Address> page = addressRepository.searchAddresses(
                "Douala", "Akwa", "Cameroun", PageRequest.of(0, 10));
        
        assertNotNull(page);
        assertTrue(page.getTotalElements() > 0);
        assertEquals("Douala", page.getContent().get(0).getCity());
    }
    
    @Test
    void testSearchAddressesWithNullParams() {
        Page<Address> page = addressRepository.searchAddresses(
                null, null, null, PageRequest.of(0, 10));
        
        assertNotNull(page);
        assertTrue(page.getTotalElements() > 0);
    }
    
    @Test
    void testCountByCity() {
        long count = addressRepository.countByCity("Douala");
        
        assertTrue(count >= 1);
    }
    
    @Test
    void testCountNewAddressesSince() {
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        long count = addressRepository.countNewAddressesSince(yesterday);
        
        assertTrue(count >= 1);
    }
    
    @Test
    void testCountNewAddressesSinceOldDate() {
        LocalDateTime oldDate = LocalDateTime.now().minusYears(10);
        long count = addressRepository.countNewAddressesSince(oldDate);
        
        assertTrue(count >= 1);
    }
}

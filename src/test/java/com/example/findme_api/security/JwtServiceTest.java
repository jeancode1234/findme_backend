package com.example.findme_api.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {
    
    @InjectMocks
    private JwtService jwtService;
    
    private static final String TEST_SECRET = "testSecretKeyForTestingPurposesOnlyMustBeLongEnoughForHmacSha256";
    private static final Long TEST_EXPIRATION = 86400000L; // 24 hours
    
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtService, "secret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "expiration", TEST_EXPIRATION);
    }
    
    @Test
    void testGenerateToken() {
        String token = jwtService.generateToken("user123", "test@example.com", "USER");
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.split("\\.").length == 3); // JWT has 3 parts
    }
    
    @Test
    void testGenerateTokenWithExtraClaims() {
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("customClaim", "customValue");
        
        String token = jwtService.generateToken(extraClaims, "user123");
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }
    
    @Test
    void testExtractUsername() {
        String token = jwtService.generateToken("user123", "test@example.com", "USER");
        
        String username = jwtService.extractUsername(token);
        
        assertNotNull(username);
        assertEquals("user123", username);
    }
    
    @Test
    void testExtractUserId() {
        String token = jwtService.generateToken("user123", "test@example.com", "USER");
        
        String userId = jwtService.extractUserId(token);
        
        assertNotNull(userId);
        assertEquals("user123", userId);
    }
    
    @Test
    void testExtractRole() {
        String token = jwtService.generateToken("user123", "test@example.com", "ADMIN");
        
        String role = jwtService.extractRole(token);
        
        assertNotNull(role);
        assertEquals("ADMIN", role);
    }
    
    @Test
    void testExtractClaim() {
        String token = jwtService.generateToken("user123", "test@example.com", "USER");
        
        String email = jwtService.extractClaim(token, claims -> claims.get("email", String.class));
        
        assertNotNull(email);
        assertEquals("test@example.com", email);
    }
    
    @Test
    void testExtractExpiration() {
        String token = jwtService.generateToken("user123", "test@example.com", "USER");
        
        Date expiration = jwtService.extractClaim(token, Claims::getExpiration);
        
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }
    
    @Test
    void testIsTokenValid() {
        String token = jwtService.generateToken("user123", "test@example.com", "USER");
        
        boolean isValid = jwtService.isTokenValid(token, "user123");
        
        assertTrue(isValid);
    }
    
    @Test
    void testIsTokenInvalidUsername() {
        String token = jwtService.generateToken("user123", "test@example.com", "USER");
        
        boolean isValid = jwtService.isTokenValid(token, "wrongUser");
        
        assertFalse(isValid);
    }
    
    @Test
    void testTokenContainsAllClaims() {
        String token = jwtService.generateToken("user123", "test@example.com", "ADMIN");
        
        String userId = jwtService.extractUserId(token);
        String email = jwtService.extractClaim(token, claims -> claims.get("email", String.class));
        String role = jwtService.extractRole(token);
        
        assertEquals("user123", userId);
        assertEquals("test@example.com", email);
        assertEquals("ADMIN", role);
    }
    
    @Test
    void testGenerateTokenDifferentUsers() {
        String token1 = jwtService.generateToken("user1", "user1@example.com", "USER");
        String token2 = jwtService.generateToken("user2", "user2@example.com", "USER");
        
        assertNotEquals(token1, token2);
        assertEquals("user1", jwtService.extractUserId(token1));
        assertEquals("user2", jwtService.extractUserId(token2));
    }
    
    @Test
    void testExtractAllClaims() {
        String token = jwtService.generateToken("user123", "test@example.com", "USER");
        
        Claims allClaims = jwtService.extractClaim(token, claims -> claims);
        
        assertNotNull(allClaims);
        assertEquals("user123", allClaims.getSubject());
        assertEquals("user123", allClaims.get("userId"));
        assertEquals("test@example.com", allClaims.get("email"));
        assertEquals("USER", allClaims.get("role"));
    }
}

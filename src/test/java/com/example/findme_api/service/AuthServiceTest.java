package com.example.findme_api.service;

import com.example.findme_api.dto.auth.AuthResponse;
import com.example.findme_api.dto.auth.ForgotPasswordRequest;
import com.example.findme_api.dto.auth.LoginRequest;
import com.example.findme_api.dto.auth.RegisterRequest;
import com.example.findme_api.dto.auth.ResetPasswordRequest;
import com.example.findme_api.entity.PasswordResetToken;
import com.example.findme_api.entity.User;
import com.example.findme_api.enums.Role;
import com.example.findme_api.enums.UserStatus;
import com.example.findme_api.exception.EmailAlreadyExistsException;
import com.example.findme_api.exception.InvalidCredentialsException;
import com.example.findme_api.exception.ResourceNotFoundException;
import com.example.findme_api.repository.PasswordResetTokenRepository;
import com.example.findme_api.repository.UserRepository;
import com.example.findme_api.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private JwtService jwtService;
    
    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;
    
    @InjectMocks
    private AuthService authService;
    
    private User testUser;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID().toString())
                .name("Test User")
                .email("test@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .status(UserStatus.ACTIVE)
                .build();
    }
    
    @Test
    void testRegisterSuccess() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtService.generateToken(anyString(), anyString(), anyString())).thenReturn("jwt-token");
        
        RegisterRequest request = RegisterRequest.builder()
                .name("Test User")
                .email("test@example.com")
                .password("Password1")
                .build();
        
        AuthResponse response = authService.register(request);
        
        assertNotNull(response);
        assertNotNull(response.getUser());
        assertEquals("jwt-token", response.getToken());
        assertEquals("test@example.com", response.getUser().getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }
    
    @Test
    void testRegisterEmailAlreadyExists() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        
        RegisterRequest request = RegisterRequest.builder()
                .name("Test User")
                .email("test@example.com")
                .password("Password1")
                .build();
        
        assertThrows(EmailAlreadyExistsException.class, () -> 
                authService.register(request));
    }
    
    @Test
    void testLoginSuccess() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtService.generateToken(anyString(), anyString(), anyString())).thenReturn("jwt-token");
        
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("Password1")
                .build();
        
        AuthResponse response = authService.login(request);
        
        assertNotNull(response);
        assertNotNull(response.getUser());
        assertEquals("jwt-token", response.getToken());
        verify(userRepository, times(1)).save(any(User.class));
    }
    
    @Test
    void testLoginInvalidEmail() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        
        LoginRequest request = LoginRequest.builder()
                .email("wrong@example.com")
                .password("Password1")
                .build();
        
        assertThrows(InvalidCredentialsException.class, () -> 
                authService.login(request));
    }
    
    @Test
    void testLoginInvalidPassword() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);
        
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("wrongPassword")
                .build();
        
        assertThrows(InvalidCredentialsException.class, () -> 
                authService.login(request));
    }
    
    @Test
    void testLoginInactiveUser() {
        testUser.setStatus(UserStatus.INACTIVE);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("Password1")
                .build();
        
        assertThrows(InvalidCredentialsException.class, () -> 
                authService.login(request));
    }
    
    @Test
    void testForgotPasswordUserExists() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordResetTokenRepository.save(any(PasswordResetToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        
        ForgotPasswordRequest request = ForgotPasswordRequest.builder()
                .email("test@example.com")
                .build();
        
        authService.forgotPassword(request);
        
        verify(passwordResetTokenRepository, times(1)).save(any(PasswordResetToken.class));
    }
    
    @Test
    void testForgotPasswordUserNotExists() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        
        ForgotPasswordRequest request = ForgotPasswordRequest.builder()
                .email("nonexistent@example.com")
                .build();
        
        assertDoesNotThrow(() -> authService.forgotPassword(request));
        verify(passwordResetTokenRepository, never()).save(any(PasswordResetToken.class));
    }
    
    @Test
    void testResetPasswordSuccess() {
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .id(UUID.randomUUID().toString())
                .user(testUser)
                .token("valid-token")
                .expiresAt(LocalDateTime.now().plusHours(1))
                .build();
        
        when(passwordResetTokenRepository.findByToken(anyString())).thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode(anyString())).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(passwordResetTokenRepository.save(any(PasswordResetToken.class))).thenReturn(resetToken);
        
        ResetPasswordRequest request = ResetPasswordRequest.builder()
                .token("valid-token")
                .password("NewPassword1")
                .build();
        
        authService.resetPassword(request);
        
        verify(userRepository, times(1)).save(any(User.class));
        verify(passwordResetTokenRepository, times(1)).save(any(PasswordResetToken.class));
        assertNotNull(resetToken.getUsedAt());
    }
    
    @Test
    void testResetPasswordInvalidToken() {
        when(passwordResetTokenRepository.findByToken(anyString())).thenReturn(Optional.empty());
        
        ResetPasswordRequest request = ResetPasswordRequest.builder()
                .token("invalid-token")
                .password("NewPassword1")
                .build();
        
        assertThrows(InvalidCredentialsException.class, () -> 
                authService.resetPassword(request));
    }
    
    @Test
    void testResetPasswordExpiredToken() {
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .id(UUID.randomUUID().toString())
                .user(testUser)
                .token("expired-token")
                .expiresAt(LocalDateTime.now().minusHours(1))
                .build();
        
        when(passwordResetTokenRepository.findByToken(anyString())).thenReturn(Optional.of(resetToken));
        
        ResetPasswordRequest request = ResetPasswordRequest.builder()
                .token("expired-token")
                .password("NewPassword1")
                .build();
        
        assertThrows(InvalidCredentialsException.class, () -> 
                authService.resetPassword(request));
    }
    
    @Test
    void testResetPasswordAlreadyUsedToken() {
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .id(UUID.randomUUID().toString())
                .user(testUser)
                .token("used-token")
                .expiresAt(LocalDateTime.now().plusHours(1))
                .usedAt(LocalDateTime.now().minusMinutes(10))
                .build();
        
        when(passwordResetTokenRepository.findByToken(anyString())).thenReturn(Optional.of(resetToken));
        
        ResetPasswordRequest request = ResetPasswordRequest.builder()
                .token("used-token")
                .password("NewPassword1")
                .build();
        
        assertThrows(InvalidCredentialsException.class, () -> 
                authService.resetPassword(request));
    }
    
    @Test
    void testGetCurrentUser() {
        when(userRepository.findById(anyString())).thenReturn(Optional.of(testUser));
        
        var response = authService.getCurrentUser(testUser.getId());
        
        assertNotNull(response);
        assertEquals(testUser.getId(), response.getId());
        assertEquals(testUser.getName(), response.getName());
        assertEquals(testUser.getEmail(), response.getEmail());
    }
    
    @Test
    void testGetCurrentUserNotFound() {
        when(userRepository.findById(anyString())).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> 
                authService.getCurrentUser("invalid-id"));
    }
}

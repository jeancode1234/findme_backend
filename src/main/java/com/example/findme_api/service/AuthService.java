package com.example.findme_api.service;

import com.example.findme_api.dto.auth.*;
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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Cette adresse email est déjà associée à un compte.");
        }
        
        User user = User.builder()
                .id(UUID.randomUUID().toString())
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .status(UserStatus.ACTIVE)
                .build();
        
        user = userRepository.save(user);
        
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        
        return AuthResponse.builder()
                .user(mapToUserResponse(user))
                .token(token)
                .build();
    }
    
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Email ou mot de passe incorrect."));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Email ou mot de passe incorrect.");
        }
        
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new InvalidCredentialsException("Ce compte est désactivé.");
        }
        
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        
        return AuthResponse.builder()
                .user(mapToUserResponse(user))
                .token(token)
                .build();
    }
    
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            LocalDateTime expiresAt = LocalDateTime.now().plusHours(1);
            
            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .id(UUID.randomUUID().toString())
                    .user(user)
                    .token(token)
                    .expiresAt(expiresAt)
                    .build();
            
            passwordResetTokenRepository.save(resetToken);
        });
    }
    
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new InvalidCredentialsException("Ce lien de réinitialisation est invalide ou a expiré."));
        
        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now()) || resetToken.getUsedAt() != null) {
            throw new InvalidCredentialsException("Ce lien de réinitialisation est invalide ou a expiré.");
        }
        
        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
        
        resetToken.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(resetToken);
    }
    
    public UserResponse getCurrentUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé."));
        
        return mapToUserResponse(user);
    }
    
    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .addressCount(user.getAddresses().size())
                .country(user.getCountry())
                .city(user.getCity())
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }
}

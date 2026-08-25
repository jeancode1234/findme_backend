package com.example.findme_api.dto.auth;

import com.example.findme_api.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    
    private String id;
    private String name;
    private String email;
    private Role role;
    private Integer addressCount;
    private String country;
    private String city;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
}

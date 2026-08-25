package com.example.findme_api.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {
    
    @NotBlank(message = "Le nom est obligatoire.")
    private String name;
    
    @NotBlank(message = "Un email valide est requis.")
    @Email(message = "Format d'email invalide.")
    private String email;
    
    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).{8,}$", 
             message = "Le mot de passe doit contenir au minimum 8 caractères, une majuscule et un chiffre.")
    private String password;
}

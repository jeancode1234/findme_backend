package com.example.findme_api.dto.support;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportRequest {
    
    @NotBlank(message = "Le nom est obligatoire.")
    private String name;
    
    @NotBlank(message = "Un email valide est requis.")
    @Email(message = "Format d'email invalide.")
    private String email;
    
    @NotBlank(message = "Le message ne peut pas être vide.")
    @Size(min = 10, message = "Le message doit contenir au moins 10 caractères.")
    private String message;
}

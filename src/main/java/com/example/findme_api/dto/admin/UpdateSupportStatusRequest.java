package com.example.findme_api.dto.admin;

import com.example.findme_api.enums.SupportStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateSupportStatusRequest {
    
    @NotNull(message = "Le statut est obligatoire.")
    private SupportStatus status;
}

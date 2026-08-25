package com.example.findme_api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminSupportListResponse {
    
    private PaginationResponse pagination;
    private List<SupportMessageResponse> messages;
}

package com.example.findme_api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginationResponse {
    
    private Integer page;
    private Integer limit;
    private Long total;
    private Integer totalPages;
}

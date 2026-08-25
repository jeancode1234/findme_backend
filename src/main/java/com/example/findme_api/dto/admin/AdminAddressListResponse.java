package com.example.findme_api.dto.admin;

import com.example.findme_api.dto.address.AddressResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminAddressListResponse {
    
    private PaginationResponse pagination;
    private List<AddressResponse> addresses;
}

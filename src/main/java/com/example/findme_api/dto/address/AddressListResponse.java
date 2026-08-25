package com.example.findme_api.dto.address;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressListResponse {
    
    private Integer total;
    private Integer remaining;
    private List<AddressResponse> addresses;
}

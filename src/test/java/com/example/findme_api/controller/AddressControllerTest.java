package com.example.findme_api.controller;

import com.example.findme_api.dto.address.CreateAddressRequest;
import com.example.findme_api.dto.address.DraftAddressRequest;
import com.example.findme_api.dto.address.UpdateAddressRequest;
import com.example.findme_api.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AddressControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private JwtService jwtService;
    
    private String validToken;
    
    @BeforeEach
    void setUp() {
        String token = jwtService.generateToken("user123", "test@example.com", "USER");
        validToken = "Bearer " + token;
    }
    
    @Test
    void testGetAddresses() throws Exception {
        mockMvc.perform(get("/api/addresses")
                        .header("Authorization", validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").exists())
                .andExpect(jsonPath("$.data.remaining").exists());
    }
    
    @Test
    void testGetAddressesWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/addresses"))
                .andExpect(status().isUnauthorized());
    }
    
    @Test
    void testGetAddressById() throws Exception {
        mockMvc.perform(get("/api/addresses/123")
                        .header("Authorization", validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
    
    @Test
    void testCreateAddressSuccess() throws Exception {
        CreateAddressRequest request = CreateAddressRequest.builder()
                .label("Maison")
                .country("Cameroun")
                .city("Douala")
                .district("Akwa")
                .street("Rue Alfred Saker")
                .houseNumber("123")
                .postalCode("BP 2858")
                .gps(CreateAddressRequest.GpsCoordinates.builder()
                        .latitude(new BigDecimal("4.0511"))
                        .longitude(new BigDecimal("9.7679"))
                        .build())
                .photo("/uploads/photo.jpg")
                .build();
        
        mockMvc.perform(post("/api/addresses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", validToken)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Adresse créée avec succès."));
    }
    
    @Test
    void testCreateAddressInvalidData() throws Exception {
        CreateAddressRequest request = CreateAddressRequest.builder()
                .country("")
                .city("")
                .district("")
                .street("")
                .houseNumber("")
                .gps(CreateAddressRequest.GpsCoordinates.builder()
                        .latitude(new BigDecimal("4.0511"))
                        .longitude(new BigDecimal("9.7679"))
                        .build())
                .photo("")
                .build();
        
        mockMvc.perform(post("/api/addresses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", validToken)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity());
    }
    
    @Test
    void testUpdateAddressSuccess() throws Exception {
        UpdateAddressRequest request = UpdateAddressRequest.builder()
                .label("Nouveau label")
                .city("Yaoundé")
                .build();
        
        mockMvc.perform(put("/api/addresses/123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", validToken)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Adresse mise à jour avec succès."));
    }
    
    @Test
    void testDeleteAddressSuccess() throws Exception {
        mockMvc.perform(delete("/api/addresses/123")
                        .header("Authorization", validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Adresse supprimée avec succès."));
    }
    
    @Test
    void testSaveDraftSuccess() throws Exception {
        DraftAddressRequest request = DraftAddressRequest.builder()
                .label("Brouillon")
                .country("Cameroun")
                .city("Douala")
                .district("Akwa")
                .street("Rue Alfred Saker")
                .houseNumber("123")
                .gps(DraftAddressRequest.GpsCoordinates.builder()
                        .latitude(new BigDecimal("4.0511"))
                        .longitude(new BigDecimal("9.7679"))
                        .build())
                .build();
        
        mockMvc.perform(post("/api/addresses/draft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", validToken)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Brouillon sauvegardé."))
                .andExpect(jsonPath("$.data.draftId").exists());
    }
    
    @Test
    void testExportPdfSuccess() throws Exception {
        mockMvc.perform(get("/api/addresses/123/export/pdf")
                        .header("Authorization", validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("PDF généré avec succès."))
                .andExpect(jsonPath("$.data.downloadUrl").exists());
    }
}

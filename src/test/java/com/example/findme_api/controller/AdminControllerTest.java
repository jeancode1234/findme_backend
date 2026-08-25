package com.example.findme_api.controller;

import com.example.findme_api.dto.admin.UpdateSupportStatusRequest;
import com.example.findme_api.enums.SupportStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testListUsers() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.pagination").exists())
                .andExpect(jsonPath("$.data.users").exists());
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testListUsersWithSearch() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .param("page", "1")
                        .param("limit", "10")
                        .param("search", "test")
                        .param("city", "Douala")
                        .param("region", "Littoral"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetUserById() throws Exception {
        mockMvc.perform(get("/api/admin/users/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value("123"));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteUser() throws Exception {
        mockMvc.perform(delete("/api/admin/users/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Utilisateur et toutes ses données supprimés avec succès."));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testListAddresses() throws Exception {
        mockMvc.perform(get("/api/admin/addresses")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.pagination").exists())
                .andExpect(jsonPath("$.data.addresses").exists());
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testListAddressesWithFilters() throws Exception {
        mockMvc.perform(get("/api/admin/addresses")
                        .param("page", "1")
                        .param("limit", "10")
                        .param("city", "Douala")
                        .param("district", "Akwa")
                        .param("region", "Littoral"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteAddress() throws Exception {
        mockMvc.perform(delete("/api/admin/addresses/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Adresse supprimée par l'administrateur."));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testListSupportMessages() throws Exception {
        mockMvc.perform(get("/api/admin/support")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.pagination").exists())
                .andExpect(jsonPath("$.data.messages").exists());
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testListSupportMessagesWithStatus() throws Exception {
        mockMvc.perform(get("/api/admin/support")
                        .param("page", "1")
                        .param("limit", "10")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateSupportStatus() throws Exception {
        UpdateSupportStatusRequest request = UpdateSupportStatusRequest.builder()
                .status(SupportStatus.RESOLVED)
                .build();
        
        mockMvc.perform(patch("/api/admin/support/123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Statut mis à jour."));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateSupportStatusInvalid() throws Exception {
        UpdateSupportStatusRequest request = UpdateSupportStatusRequest.builder()
                .status(null)
                .build();
        
        mockMvc.perform(patch("/api/admin/support/123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity());
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetDashboardStats() throws Exception {
        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.stats").exists())
                .andExpect(jsonPath("$.data.topCities").exists())
                .andExpect(jsonPath("$.data.coverageByRegion").exists())
                .andExpect(jsonPath("$.data.recentActivity").exists());
    }
}

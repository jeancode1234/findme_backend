package com.example.findme_api.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GeoControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testGetCountries() throws Exception {
        mockMvc.perform(get("/api/geo/countries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.countries[0].name").value("Cameroun"));
    }
    
    @Test
    void testGetCities() throws Exception {
        mockMvc.perform(get("/api/geo/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.cities[0].name").value("Douala"));
    }
    
    @Test
    void testReverseGeocode() throws Exception {
        mockMvc.perform(get("/api/geo/reverse")
                        .param("lat", "4.0511")
                        .param("lng", "9.7679"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.city").value("Douala"));
    }
}

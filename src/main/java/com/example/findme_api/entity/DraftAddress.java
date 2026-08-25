package com.example.findme_api.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "draft_addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DraftAddress {
    
    @Id
    @Column(name = "id")
    private String id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "label")
    private String label;
    
    @Column(name = "country")
    private String country;
    
    @Column(name = "city")
    private String city;
    
    @Column(name = "district")
    private String district;
    
    @Column(name = "street")
    private String street;
    
    @Column(name = "house_number")
    private String houseNumber;
    
    @Column(name = "postal_code")
    private String postalCode;
    
    @Column(name = "gps_latitude", precision = 10, scale = 8)
    private BigDecimal gpsLatitude;
    
    @Column(name = "gps_longitude", precision = 11, scale = 8)
    private BigDecimal gpsLongitude;
    
    @Column(name = "photo")
    private String photo;
    
    @CreationTimestamp
    @Column(name = "saved_at", nullable = false, updatable = false)
    private LocalDateTime savedAt;
}

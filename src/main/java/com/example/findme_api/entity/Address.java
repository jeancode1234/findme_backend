package com.example.findme_api.entity;

import com.example.findme_api.enums.AddressStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {
    
    @Id
    @Column(name = "id")
    private String id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "label")
    private String label;
    
    @Column(name = "country", nullable = false)
    private String country;
    
    @Column(name = "city", nullable = false)
    private String city;
    
    @Column(name = "district", nullable = false)
    private String district;
    
    @Column(name = "street", nullable = false)
    private String street;
    
    @Column(name = "house_number", nullable = false)
    private String houseNumber;
    
    @Column(name = "postal_code")
    private String postalCode;
    
    @Column(name = "gps_latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal gpsLatitude;
    
    @Column(name = "gps_longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal gpsLongitude;
    
    @Column(name = "photo")
    private String photo;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private AddressStatus status = AddressStatus.ACTIVE;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

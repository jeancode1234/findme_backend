package com.example.findme_api.repository;

import com.example.findme_api.entity.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, String> {
    
    List<Address> findByUserIdOrderByCreatedAtDesc(String userId);
    
    Optional<Address> findByIdAndUserId(String id, String userId);
    
    long countByUserId(String userId);
    
    @Query("SELECT a FROM Address a WHERE " +
           "(:city IS NULL OR a.city = :city) AND " +
           "(:district IS NULL OR a.district = :district) AND " +
           "(:country IS NULL OR a.country = :country)")
    Page<Address> searchAddresses(@Param("city") String city,
                                  @Param("district") String district,
                                  @Param("country") String country,
                                  Pageable pageable);
    
    @Query("SELECT COUNT(a) FROM Address a WHERE a.city = :city")
    long countByCity(@Param("city") String city);
    
    @Query("SELECT COUNT(a) FROM Address a WHERE a.createdAt >= :startDate")
    long countNewAddressesSince(@Param("startDate") java.time.LocalDateTime startDate);
}

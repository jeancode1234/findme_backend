package com.example.findme_api.repository;

import com.example.findme_api.entity.DraftAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DraftAddressRepository extends JpaRepository<DraftAddress, String> {
    
    List<DraftAddress> findByUserIdOrderBySavedAtDesc(String userId);
    
    Optional<DraftAddress> findByIdAndUserId(String id, String userId);
    
    void deleteByUserId(String userId);
}

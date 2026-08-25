package com.example.findme_api.repository;

import com.example.findme_api.entity.SupportMessage;
import com.example.findme_api.enums.SupportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupportMessageRepository extends JpaRepository<SupportMessage, String> {
    
    Page<SupportMessage> findByStatus(SupportStatus status, Pageable pageable);
    
    @Query("SELECT COUNT(s) FROM SupportMessage s WHERE s.status = :status")
    long countByStatus(@Param("status") SupportStatus status);
    
    @Query("SELECT COUNT(s) FROM SupportMessage s WHERE s.createdAt >= :startDate")
    long countSince(@Param("startDate") java.time.LocalDateTime startDate);
}

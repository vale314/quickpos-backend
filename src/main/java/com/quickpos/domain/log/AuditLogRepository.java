package com.quickpos.domain.log;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    Optional<AuditLog> findByPublicId(String publicId);
    List<AuditLog> findByBusinessId(Long businessId);
    List<AuditLog> findByUserId(Long userId);
}
package com.quickpos.domain.log;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TechnicalLogRepository extends JpaRepository<TechnicalLog, Long> {
    Optional<TechnicalLog> findByPublicId(String publicId);
    List<TechnicalLog> findByBusinessId(Long businessId);
}
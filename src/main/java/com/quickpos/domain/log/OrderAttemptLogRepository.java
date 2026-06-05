package com.quickpos.domain.log;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderAttemptLogRepository extends JpaRepository<OrderAttemptLog, Long> {
    Optional<OrderAttemptLog> findByPublicId(String publicId);

    // Vital para evitar duplicados de órdenes
    Optional<OrderAttemptLog> findByIdempotencyKey(String idempotencyKey);

    List<OrderAttemptLog> findByBusinessId(Long businessId);
    List<OrderAttemptLog> findByStoreId(Long storeId);
}
package com.quickpos.domain.woocommerce;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WoocommerceStoreRepository extends JpaRepository<WoocommerceStore, Long> {
    Optional<WoocommerceStore> findByPublicId(String publicId);

    // Método crucial para la restricción de conexión en el MVP
    Optional<WoocommerceStore> findByBusinessIdAndConnectionStatus(Long businessId, WoocommerceStore.ConnectionStatus connectionStatus);

    Optional<WoocommerceStore> findByBusinessIdAndNormalizedStoreUrl(Long businessId, String normalizedStoreUrl);
    List<WoocommerceStore> findByBusinessId(Long businessId);
}
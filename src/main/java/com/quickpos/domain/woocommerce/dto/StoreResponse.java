package com.quickpos.domain.woocommerce.dto;

public record StoreResponse(
        String publicId,
        String storeUrl,
        String connectionStatus
) {}
package com.quickpos.domain.woocommerce.dto;

public record ConnectStoreRequest(
        String storeUrl,
        String consumerKey,
        String consumerSecret
) {}
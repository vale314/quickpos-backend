package com.quickpos.domain.woocommerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WooCommerceLineItem(
        @JsonProperty("product_id") Long productId,
        Integer quantity
) {}
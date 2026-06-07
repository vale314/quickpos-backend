package com.quickpos.domain.woocommerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record WooCommerceOrderRequest(
        String status, // <-- Agregamos el estado de la orden
        @JsonProperty("line_items") List<WooCommerceLineItem> lineItems
) {}
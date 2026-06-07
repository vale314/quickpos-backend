package com.quickpos.domain.order.dto;

import java.util.List;

public record CreateOrderRequest(
        List<CartItemRequest> items
) {}
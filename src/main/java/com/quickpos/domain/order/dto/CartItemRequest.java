package com.quickpos.domain.order.dto;

public record CartItemRequest(
        Long productId,
        Integer quantity
) {}
package com.quickpos.domain.woocommerce.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WooCommerceImage(
        Long id,
        String src, // <-- Aquí viene la URL directa (ej. https://mitienda.com/foto.jpg)
        String name
) {}
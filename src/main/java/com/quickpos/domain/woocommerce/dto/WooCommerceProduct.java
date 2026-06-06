package com.quickpos.domain.woocommerce.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

// Esta anotación es vital: evita que la app explote si WooCommerce
// manda campos nuevos que no tenemos mapeados aquí.
@JsonIgnoreProperties(ignoreUnknown = true)
public record WooCommerceProduct(
        Long id,
        String name,
        String slug,
        String type,
        String status,
        String price,
        @JsonProperty("regular_price") String regularPrice,
        @JsonProperty("sale_price") String salePrice,
        @JsonProperty("manage_stock") Boolean manageStock,
        @JsonProperty("stock_quantity") Integer stockQuantity,
        List<WooCommerceImage> images // <-- Agregamos la lista de imágenes aquí
) {}
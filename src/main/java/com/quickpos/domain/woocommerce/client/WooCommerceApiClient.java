package com.quickpos.domain.woocommerce.client;

import com.quickpos.domain.woocommerce.dto.WooCommerceProduct;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Component
public class WooCommerceApiClient {

    private final RestTemplate restTemplate;

    public WooCommerceApiClient() {
        this.restTemplate = new RestTemplate();
    }

    public List<WooCommerceProduct> getProducts(String storeUrl, String consumerKey, String consumerSecret) {
        // 1. Construir la URL oficial de la API REST de WooCommerce
        String url = storeUrl + "/wp-json/wc/v3/products";

        // 2. Preparar la autenticación (WooCommerce exige codificar las llaves en Base64)
        String auth = consumerKey + ":" + consumerSecret;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.UTF_8));
        String authHeader = "Basic " + new String(encodedAuth);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // 3. Ejecutar la petición HTTP y mapear el JSON al record WooCommerceProduct
        ResponseEntity<List<WooCommerceProduct>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<List<WooCommerceProduct>>() {}
        );

        return response.getBody();
    }
}
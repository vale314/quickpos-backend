package com.quickpos.domain.woocommerce.client;

import com.quickpos.domain.woocommerce.dto.WooCommerceProduct;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class WooCommerceApiClient {

    private final RestTemplate restTemplate;

    public WooCommerceApiClient() {
        this.restTemplate = new RestTemplate();
    }

    public List<WooCommerceProduct> getProducts(String storeUrl, String consumerKey, String consumerSecret, int page, String search) {

        // 1. Armamos la base de la URL con paginación
        StringBuilder urlBuilder = new StringBuilder(storeUrl)
                .append("/wp-json/wc/v3/products")
                .append("?per_page=10")
                .append("&page=").append(page)
                .append("&consumer_key=").append(consumerKey)
                .append("&consumer_secret=").append(consumerSecret);

        // 2. Si viene una palabra de búsqueda, se la agregamos a la URL de WooCommerce
        if (search != null && !search.trim().isEmpty()) {
            urlBuilder.append("&search=").append(search);
        }

        String url = urlBuilder.toString();

        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
        headers.set("Accept", "application/json");

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<List<WooCommerceProduct>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<List<WooCommerceProduct>>() {}
            );
            return response.getBody();

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            System.out.println("\n=======================================================");
            System.out.println("🚨 ERROR DETECTADO DESDE EL SERVIDOR DE WOOCOMMERCE 🚨");
            System.out.println("URL intentada: " + url);
            System.out.println("Código de Estado HTTP: " + e.getStatusCode());
            System.out.println("Cuerpo del Error (RAW HTML/JSON): \n" + e.getResponseBodyAsString());
            System.out.println("=======================================================\n");
            throw e;
        }
    }
}
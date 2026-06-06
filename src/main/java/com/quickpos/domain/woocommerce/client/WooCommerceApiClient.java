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

    public List<WooCommerceProduct> getProducts(String storeUrl, String consumerKey, String consumerSecret, int page) {
        // 1. Truco anti-Apache: Mandamos las llaves en la URL como Query Parameters.
        // Esto evita que el servidor web corte el header de autorización.
        String url = storeUrl + "/wp-json/wc/v3/products" +
                "?per_page=10" +
                "&page=" + page +
                "&consumer_key=" + consumerKey +
                "&consumer_secret=" + consumerSecret;

        HttpHeaders headers = new HttpHeaders();

        // 2. Truco anti-Cloudflare: Disfrazamos a Spring Boot como si fuera Google Chrome en Windows.
        // Así los firewalls no pensarán que somos un bot malicioso.
        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
        headers.set("Accept", "application/json");

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            // 3. Ejecutar la petición HTTP y mapear el JSON al record WooCommerceProduct
            ResponseEntity<List<WooCommerceProduct>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<List<WooCommerceProduct>>() {}
            );

            return response.getBody();

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            // >>> CONSOLA DE DIAGNÓSTICO <<<
            System.out.println("\n=======================================================");
            System.out.println("🚨 ERROR DETECTADO DESDE EL SERVIDOR DE WOOCOMMERCE 🚨");
            System.out.println("Código de Estado HTTP: " + e.getStatusCode());
            System.out.println("Headers devueltos: " + e.getResponseHeaders());
            System.out.println("Cuerpo del Error (RAW HTML/JSON): \n" + e.getResponseBodyAsString());
            System.out.println("=======================================================\n");

            throw e; // Re-lanzamos el error para que Postman lo registre
        }
    }
}
package com.quickpos.domain.woocommerce;

import com.quickpos.domain.woocommerce.dto.ConnectStoreRequest;
import com.quickpos.domain.woocommerce.dto.StoreResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stores")
public class WoocommerceStoreController {

    private final WoocommerceStoreService storeService;

    public WoocommerceStoreController(WoocommerceStoreService storeService) {
        this.storeService = storeService;
    }

    @PostMapping("/connect")
    public ResponseEntity<StoreResponse> connectStore(@RequestBody ConnectStoreRequest request) {
        // 1. Extraemos el email del usuario logueado (Spring Security ya lo validó por nosotros)
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // 2. Mandamos la petición y el email al motor de negocio
        StoreResponse response = storeService.connectStore(request, userEmail);

        // 3. Respondemos con un 200 OK y el DTO limpio
        return ResponseEntity.ok(response);
    }
}
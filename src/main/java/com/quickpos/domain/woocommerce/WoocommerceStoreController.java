package com.quickpos.domain.woocommerce;

import com.quickpos.domain.woocommerce.dto.ConnectStoreRequest;
import com.quickpos.domain.woocommerce.dto.StoreResponse;
import com.quickpos.domain.woocommerce.dto.StoreStatusResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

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

    // Agrega este endpoint en tu WoocommerceStoreController.java

    @GetMapping("/status")
    public ResponseEntity<StoreStatusResponse> checkStoreStatus() {
        // 1. Extraemos el email del JWT
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // 2. Le preguntamos a la base de datos si este usuario ya tiene una tienda conectada
        // (Tendrás que crear este método en tu storeService que devuelva un boolean)
        boolean hasStore = storeService.hasStoreConnected(userEmail);

        // 3. Devolvemos un JSON simple: { "isConnected": true/false }
        return ResponseEntity.ok(new StoreStatusResponse(hasStore));
    }
}
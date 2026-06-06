package com.quickpos.domain.profile;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {

    // Este endpoint es una ruta PRIVADA.
    // Si no traes un JWT válido en el header, el filtro lo bloquea antes de entrar aquí.
    @GetMapping
    public ResponseEntity<String> getProfile() {
        // Sacamos el email del usuario que nuestro filtro ya autenticó previamente
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok("Hola, usuario autenticado. Tu email es: " + email);
    }
}
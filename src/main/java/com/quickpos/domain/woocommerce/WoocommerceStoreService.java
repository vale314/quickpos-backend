package com.quickpos.domain.woocommerce;

import com.quickpos.domain.business.Business;
import com.quickpos.domain.business.BusinessMember;
import com.quickpos.domain.business.BusinessMemberRepository;
import com.quickpos.domain.user.User;
import com.quickpos.domain.user.UserRepository;
import com.quickpos.domain.woocommerce.dto.ConnectStoreRequest;
import com.quickpos.domain.woocommerce.dto.StoreResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// --- NUEVAS IMPORTACIONES PARA EL PING ---
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
// -----------------------------------------

import java.util.List;

@Service
public class WoocommerceStoreService {

    private final WoocommerceStoreRepository storeRepository;
    private final UserRepository userRepository;
    private final BusinessMemberRepository businessMemberRepository;
    private final RestTemplate restTemplate; // <-- Agregado para el ping

    public WoocommerceStoreService(WoocommerceStoreRepository storeRepository,
                                   UserRepository userRepository,
                                   BusinessMemberRepository businessMemberRepository) {
        this.storeRepository = storeRepository;
        this.userRepository = userRepository;
        this.businessMemberRepository = businessMemberRepository;
        this.restTemplate = new RestTemplate(); // <-- Inicializado
    }

    @Transactional
    public StoreResponse connectStore(ConnectStoreRequest request, String userEmail) {
        // 1. Obtener el usuario autenticado
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        // 2. Obtener el negocio del usuario (En el MVP tomamos el primer negocio donde es miembro)
        List<BusinessMember> memberships = businessMemberRepository.findByUserId(user.getId());
        if (memberships.isEmpty()) {
            throw new IllegalStateException("El usuario no tiene ningún negocio asignado");
        }
        Business business = memberships.get(0).getBusiness();

        // 3. Validar si este negocio ya tiene una tienda (Regla de negocio: 1 negocio = 1 tienda en el MVP)
        if (!storeRepository.findByBusinessId(business.getId()).isEmpty()) {
            throw new IllegalStateException("Este negocio ya tiene una tienda conectada");
        }

        // Normalización básica de la URL (quitar el '/' final si lo trae)
        String normalizedUrl = request.storeUrl().endsWith("/") ?
                request.storeUrl().substring(0, request.storeUrl().length() - 1) : request.storeUrl();

        // --- NUEVO: PING DE VERIFICACIÓN ---
        // Comprobamos las credenciales ANTES de armar la entidad y guardar en BD
        boolean isWooCommerceValid = verifyWooCommerceCredentials(normalizedUrl, request.consumerKey(), request.consumerSecret());
        if (!isWooCommerceValid) {
            throw new IllegalArgumentException("Credenciales inválidas o URL incorrecta. No se pudo conectar con WooCommerce.");
        }
        // -----------------------------------

        // 4. Crear la entidad Store
        WoocommerceStore store = new WoocommerceStore();
        store.setBusiness(business);
        store.setStoreUrl(request.storeUrl());
        store.setNormalizedStoreUrl(normalizedUrl);

        // ¡ATENCIÓN A ESTA MAGIA!
        // Solo asignamos el string normal. Tu @Convert(converter = CryptoConverter.class)
        // lo encriptará automáticamente justo antes de hacer el INSERT en MySQL.
        store.setConsumerKeyEncrypted(request.consumerKey());
        store.setConsumerSecretEncrypted(request.consumerSecret());

        // Como ya verificamos que sirve, lo guardamos como ACTIVE directo
        store.setConnectionStatus(WoocommerceStore.ConnectionStatus.CONNECTED);

        // 5. Guardar en la base de datos
        store = storeRepository.save(store);

        // 6. Retornar DTO de éxito
        return new StoreResponse(store.getPublicId(), store.getStoreUrl(), store.getConnectionStatus().name());
    }

    @Transactional(readOnly = true)
    public boolean hasStoreConnected(String userEmail) {
        // 1. Buscamos al usuario (Si por alguna razón no existe, devolvemos false)
        return userRepository.findByEmail(userEmail).map(user -> {

            // 2. Buscamos las membresías de negocio de este usuario
            List<BusinessMember> memberships = businessMemberRepository.findByUserId(user.getId());
            if (memberships.isEmpty()) {
                return false;
            }

            // 3. Tomamos el negocio activo (En el MVP tomamos el primero)
            Business business = memberships.get(0).getBusiness();

            // 4. Le preguntamos al repositorio si existe alguna tienda para este businessId
            // Si la lista NO está vacía, significa que sí tiene tienda (true)
            return !storeRepository.findByBusinessId(business.getId()).isEmpty();

        }).orElse(false);
    }

    // --- NUEVO: MÉTODO AUXILIAR PARA EL PING (ESTRICTO) ---
    private boolean verifyWooCommerceCredentials(String url, String key, String secret) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth(key, secret);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            // CAMBIO CLAVE: Apuntamos a "/orders" en lugar de "/products"
            // Los pedidos NUNCA son públicos. Si la llave no sirve, esto explotará con 401.
            String pingUrl = url + "/wp-json/wc/v3/orders?per_page=1";

            ResponseEntity<String> response = restTemplate.exchange(pingUrl, HttpMethod.GET, entity, String.class);

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            System.err.println("Fallo al hacer ping a WooCommerce (Credenciales inválidas): " + e.getMessage());
            return false;
        }
    }
    // -------------------------------------------
}
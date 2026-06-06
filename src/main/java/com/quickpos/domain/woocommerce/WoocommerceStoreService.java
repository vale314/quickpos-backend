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

import java.util.List;

@Service
public class WoocommerceStoreService {

    private final WoocommerceStoreRepository storeRepository;
    private final UserRepository userRepository;
    private final BusinessMemberRepository businessMemberRepository;

    public WoocommerceStoreService(WoocommerceStoreRepository storeRepository,
                                   UserRepository userRepository,
                                   BusinessMemberRepository businessMemberRepository) {
        this.storeRepository = storeRepository;
        this.userRepository = userRepository;
        this.businessMemberRepository = businessMemberRepository;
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

        // 4. Crear la entidad Store
        WoocommerceStore store = new WoocommerceStore();
        store.setBusiness(business);
        store.setStoreUrl(request.storeUrl());

        // Normalización básica de la URL (quitar el '/' final si lo trae)
        String normalizedUrl = request.storeUrl().endsWith("/") ?
                request.storeUrl().substring(0, request.storeUrl().length() - 1) : request.storeUrl();
        store.setNormalizedStoreUrl(normalizedUrl);

        // ¡ATENCIÓN A ESTA MAGIA!
        // Solo asignamos el string normal. Tu @Convert(converter = CryptoConverter.class)
        // lo encriptará automáticamente justo antes de hacer el INSERT en MySQL.
        store.setConsumerKeyEncrypted(request.consumerKey());
        store.setConsumerSecretEncrypted(request.consumerSecret());

        store.setConnectionStatus(WoocommerceStore.ConnectionStatus.PENDING_TEST);

        // 5. Guardar en la base de datos
        store = storeRepository.save(store);

        // 6. Retornar DTO de éxito
        return new StoreResponse(store.getPublicId(), store.getStoreUrl(), store.getConnectionStatus().name());
    }
}
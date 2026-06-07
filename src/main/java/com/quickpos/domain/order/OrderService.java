package com.quickpos.domain.order;

import com.quickpos.domain.business.Business;
import com.quickpos.domain.business.BusinessMember;
import com.quickpos.domain.business.BusinessMemberRepository;
import com.quickpos.domain.order.dto.CreateOrderRequest;
import com.quickpos.domain.user.User;
import com.quickpos.domain.user.UserRepository;
import com.quickpos.domain.woocommerce.WoocommerceStore;
import com.quickpos.domain.woocommerce.WoocommerceStoreRepository;
import com.quickpos.domain.woocommerce.client.WooCommerceApiClient;
import com.quickpos.domain.woocommerce.dto.WooCommerceLineItem;
import com.quickpos.domain.woocommerce.dto.WooCommerceOrderRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private final UserRepository userRepository;
    private final BusinessMemberRepository businessMemberRepository;
    private final WoocommerceStoreRepository storeRepository;
    private final WooCommerceApiClient apiClient;

    public OrderService(UserRepository userRepository,
                        BusinessMemberRepository businessMemberRepository,
                        WoocommerceStoreRepository storeRepository,
                        WooCommerceApiClient apiClient) {
        this.userRepository = userRepository;
        this.businessMemberRepository = businessMemberRepository;
        this.storeRepository = storeRepository;
        this.apiClient = apiClient;
    }

    public Object processOrder(String userEmail, CreateOrderRequest request) {
        // 1. Identificar negocio y tienda (misma lógica de seguridad)
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        List<BusinessMember> memberships = businessMemberRepository.findByUserId(user.getId());
        if (memberships.isEmpty()) throw new IllegalStateException("El usuario no tiene negocio asignado");
        Business business = memberships.get(0).getBusiness();

        List<WoocommerceStore> stores = storeRepository.findByBusinessId(business.getId());
        if (stores.isEmpty()) throw new IllegalStateException("El negocio no tiene una tienda conectada");
        WoocommerceStore store = stores.get(0);

        // 2. Mapear: Convertir el carrito de la App Móvil al formato estricto de WooCommerce
        List<WooCommerceLineItem> lineItems = request.items().stream()
                .map(item -> new WooCommerceLineItem(item.productId(), item.quantity()))
                .toList();

        WooCommerceOrderRequest wooRequest = new WooCommerceOrderRequest("completed", lineItems);

        // 3. ¡Ejecutar la venta!
        return apiClient.createOrder(
                store.getNormalizedStoreUrl(),
                store.getConsumerKeyEncrypted(),
                store.getConsumerSecretEncrypted(),
                wooRequest
        );
    }
}
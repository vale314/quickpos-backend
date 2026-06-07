package com.quickpos.domain.product;

import com.quickpos.domain.business.Business;
import com.quickpos.domain.business.BusinessMember;
import com.quickpos.domain.business.BusinessMemberRepository;
import com.quickpos.domain.user.User;
import com.quickpos.domain.user.UserRepository;
import com.quickpos.domain.woocommerce.WoocommerceStore;
import com.quickpos.domain.woocommerce.WoocommerceStoreRepository;
import com.quickpos.domain.woocommerce.client.WooCommerceApiClient;
import com.quickpos.domain.woocommerce.dto.WooCommerceProduct;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final UserRepository userRepository;
    private final BusinessMemberRepository businessMemberRepository;
    private final WoocommerceStoreRepository storeRepository;
    private final WooCommerceApiClient apiClient;

    public ProductService(UserRepository userRepository,
                          BusinessMemberRepository businessMemberRepository,
                          WoocommerceStoreRepository storeRepository,
                          WooCommerceApiClient apiClient) {
        this.userRepository = userRepository;
        this.businessMemberRepository = businessMemberRepository;
        this.storeRepository = storeRepository;
        this.apiClient = apiClient;
    }

    public List<WooCommerceProduct> fetchProducts(String userEmail, int page,String search) {
        // 1. Identificar al usuario y su negocio actual
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        List<BusinessMember> memberships = businessMemberRepository.findByUserId(user.getId());
        if (memberships.isEmpty()) throw new IllegalStateException("El usuario no tiene negocio asignado");
        Business business = memberships.get(0).getBusiness();

        // 2. Obtener la tienda conectada de este negocio
        List<WoocommerceStore> stores = storeRepository.findByBusinessId(business.getId());
        if (stores.isEmpty()) throw new IllegalStateException("El negocio no tiene una tienda conectada");
        WoocommerceStore store = stores.get(0);

        // 3. ¡LA MAGIA!
        // Aunque llamamos a "getConsumerKeyEncrypted()", Hibernate ya la descifró
        // automáticamente gracias a tu CryptoConverter. El ApiClient recibe las llaves limpias.
        return apiClient.getProducts(
                store.getNormalizedStoreUrl(),
                store.getConsumerKeyEncrypted(),
                store.getConsumerSecretEncrypted(),
                page,
                search
        );
    }
}
package com.quickpos.domain.product;

import com.quickpos.domain.woocommerce.dto.WooCommerceProduct;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<WooCommerceProduct>> getProducts(
            @RequestParam(defaultValue = "1") int page, // <-- Atrapamos la página aquí
            @RequestParam(required = false) String search
    ) {
        // Extraemos el email del usuario logueado usando el JWT
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // Pedimos los productos al servicio
        List<WooCommerceProduct> products = productService.fetchProducts(userEmail, page, search);

        return ResponseEntity.ok(products);
    }
}
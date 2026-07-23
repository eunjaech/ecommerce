package ecommerce.controller;

import ecommerce.domain.Product;
import ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/api/products")
    public ResponseEntity<List<Product>> getProducts(
            @RequestParam String category,
            @RequestParam String status) {
        List<Product> products = productService.searchProducts(category, status);
        return ResponseEntity.ok(products);
    }
}

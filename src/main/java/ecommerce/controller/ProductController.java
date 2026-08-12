package ecommerce.controller;

import ecommerce.domain.Product;
import ecommerce.dto.ProductCreateRequest;
import ecommerce.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    /**
     * 관리자용 상품 등록 API.
     * 상품 정보와 초기 재고 수량을 함께 받아 상품+재고를 동시에 생성한다.
     * TODO: 실제 운영 환경에서는 관리자 권한 인증(예: Spring Security + Role 체크)이 추가로 필요함.
     */
    @PostMapping("/api/admin/products")
    public ResponseEntity<Product> createProduct(@RequestBody @Valid ProductCreateRequest request) {
        Product createdProduct = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }
}
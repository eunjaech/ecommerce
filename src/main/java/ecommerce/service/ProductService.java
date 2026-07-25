package ecommerce.service;

import ecommerce.domain.Product;
import ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    @Cacheable(value = "products", key = "#category + '_' + #status")
    public List<Product> searchProducts(String category, String status) {
        return productRepository.findByCategoryAndStatus(category, status);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void changeProductStatus(Long productId, String status) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("해당 상품이 존재하지 않습니다."));
        product.changeStatus(status);
    }
}
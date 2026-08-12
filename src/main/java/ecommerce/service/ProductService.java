package ecommerce.service;

import ecommerce.domain.Product;
import ecommerce.domain.Stock;
import ecommerce.dto.ProductCreateRequest;
import ecommerce.repository.ProductRepository;
import ecommerce.repository.StockRepository;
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
    private final StockRepository stockRepository;

    @Cacheable(value = "products", key = "#category + '_' + #status")
    public List<Product> searchProducts(String category, String status) {
        return productRepository.findByCategoryAndStatus(category, status);
    }

    /**
     * 관리자용 상품 등록. 상품과 초기 재고를 하나의 트랜잭션으로 함께 생성한다.
     * 새로 등록된 상품이 기존 캐시된 검색 결과에 포함될 수 있으므로 캐시를 무효화한다.
     */
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public Product createProduct(ProductCreateRequest request) {
        Product product = Product.builder()
                .name(request.name())
                .category(request.category())
                .price(request.price())
                .status("SALE")
                .build();
        Product savedProduct = productRepository.save(product);

        Stock stock = new Stock(savedProduct.getId(), request.initialStock());
        stockRepository.save(stock);

        return savedProduct;
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void changeProductStatus(Long productId, String status) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("해당 상품이 존재하지 않습니다."));
        product.changeStatus(status);
    }
}
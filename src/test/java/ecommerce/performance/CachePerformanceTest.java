package ecommerce.performance;

import ecommerce.domain.Product;
import ecommerce.repository.ProductRepository;
import ecommerce.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

import java.util.ArrayList;
import java.util.List;

/**
 * 캐시 적용 전/후 응답 시간을 비교하는 성능 측정 테스트.
 *
 * 측정 방식:
 *  1) "캐시 없음" 시나리오: 매 호출 전 캐시를 강제로 비워서 항상 DB를 타게 만듦
 *  2) "캐시 있음" 시나리오: 캐시를 한 번만 비우고, 이후 호출은 캐시 히트를 재현
 *
 * 전제 조건: mysql, redis 컨테이너가 떠 있어야 함 (docker-compose up -d mysql redis)
 */
@SpringBootTest
class CachePerformanceTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CacheManager cacheManager;

    private static final String CATEGORY = "PERF_TEST_CATEGORY";
    private static final String STATUS = "SALE";
    private static final int PRODUCT_COUNT = 5000;
    private static final int ITERATIONS = 20;

    @BeforeEach
    void setUp() {
        // 캐시 성능 차이를 눈에 띄게 보려면 데이터가 어느 정도 있어야 함
        if (productRepository.findByCategoryAndStatus(CATEGORY, STATUS).isEmpty()) {
            List<Product> products = new ArrayList<>();
            for (int i = 0; i < PRODUCT_COUNT; i++) {
                products.add(Product.builder()
                        .name("성능테스트 상품 " + i)
                        .category(CATEGORY)
                        .price(10000L + i)
                        .status(STATUS)
                        .build());
            }
            productRepository.saveAll(products);
        }
    }

    @Test
    void 캐시_적용_전후_응답시간을_비교한다() {
        // ── 1) 캐시 없이 매번 DB 조회 ──────────────────────────
        List<Long> noCacheTimes = new ArrayList<>();
        for (int i = 0; i < ITERATIONS; i++) {
            evictCache();
            long start = System.nanoTime();
            productService.searchProducts(CATEGORY, STATUS);
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            noCacheTimes.add(elapsedMs);
        }

        // ── 2) 캐시 워밍업 후 반복 조회 (캐시 히트) ──────────────
        evictCache();
        productService.searchProducts(CATEGORY, STATUS); // 첫 호출: 캐시 miss, DB 조회 + 캐시 적재

        List<Long> cacheHitTimes = new ArrayList<>();
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.nanoTime();
            productService.searchProducts(CATEGORY, STATUS);
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            cacheHitTimes.add(elapsedMs);
        }

        double noCacheAvg = average(noCacheTimes);
        double cacheHitAvg = average(cacheHitTimes);

        System.out.println("========================================");
        System.out.println("캐시 없음 (매번 DB 조회) 평균: " + noCacheAvg + " ms");
        System.out.println("캐시 있음 (캐시 히트) 평균: " + cacheHitAvg + " ms");
        System.out.println("성능 개선: " + String.format("%.1f", noCacheAvg / cacheHitAvg) + "배");
        System.out.println("캐시 없음 개별 기록: " + noCacheTimes);
        System.out.println("캐시 있음 개별 기록: " + cacheHitTimes);
        System.out.println("========================================");
    }

    private void evictCache() {
        cacheManager.getCache("products").clear();
    }

    private double average(List<Long> times) {
        return times.stream().mapToLong(Long::longValue).average().orElse(0);
    }
}
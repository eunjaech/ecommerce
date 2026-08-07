package ecommerce.concurrency;

import ecommerce.domain.Product;
import ecommerce.domain.Stock;
import ecommerce.domain.User;
import ecommerce.repository.ProductRepository;
import ecommerce.repository.StockRepository;
import ecommerce.repository.UserRepository;
import ecommerce.service.OrderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 동시성 테스트: 같은 상품에 대해 여러 스레드가 동시에 주문을 시도했을 때
 * Redisson 분산 락이 재고를 정확히 지켜주는지 검증한다.
 *
 * 전제 조건: 로컬에서 docker-compose up 으로 MySQL, Redis가 떠 있어야 함.
 *   $ docker-compose up -d
 *   $ ./gradlew test --tests "*OrderConcurrencyTest*"
 */
@SpringBootTest
class OrderConcurrencyTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private UserRepository userRepository;

    private Long productId;
    private final int INITIAL_STOCK = 10;
    private final int THREAD_COUNT = 100; // 재고 10개에 100명이 동시에 주문 시도

    @BeforeEach
    void setUp() {
        // 테스트용 상품 + 재고 생성
        Product product = productRepository.save(
                Product.builder()
                        .name("한정판 스니커즈")
                        .category("SHOES")
                        .price(100000L)
                        .status("SALE")
                        .build()
        );
        productId = product.getId();
        stockRepository.save(new Stock(productId, INITIAL_STOCK));
    }

    @AfterEach
    void tearDown() {
        // 다음 테스트 실행을 위해 정리 (필요 시 DB 초기화 스크립트로 대체 가능)
    }

    @Test
    void 동시에_100명이_주문하면_재고_10개만_정상_처리되고_나머지는_실패한다() throws InterruptedException {
        // 테스트용 사용자 100명 생성
        List<Long> userIds = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            User user = userRepository.save(
                    User.builder()
                            .email("user" + i + "@test.com")
                            .password("pw")
                            .name("user" + i)
                            .build()
            );
            userIds.add(user.getId());
        }

        ExecutorService executorService = Executors.newFixedThreadPool(32);
        CountDownLatch latch = new CountDownLatch(THREAD_COUNT);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 0; i < THREAD_COUNT; i++) {
            Long userId = userIds.get(i);
            executorService.submit(() -> {
                try {
                    orderService.placeOrder(userId, productId, 1);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(); // 모든 스레드가 끝날 때까지 대기
        executorService.shutdown();

        Stock finalStock = stockRepository.findByProductId(productId).orElseThrow();

        System.out.println("성공: " + successCount.get());
        System.out.println("실패: " + failCount.get());
        System.out.println("최종 재고: " + finalStock.getQuantity());

        // 핵심 검증: 재고가 음수가 되면 안 됨 (오버셀링 방지)
        assertThat(finalStock.getQuantity()).isGreaterThanOrEqualTo(0);

        // 핵심 검증: 정확히 재고 수량만큼만 성공해야 함
        assertThat(successCount.get()).isEqualTo(INITIAL_STOCK);

        // 핵심 검증: 성공 + 실패 = 전체 요청 수
        assertThat(successCount.get() + failCount.get()).isEqualTo(THREAD_COUNT);
    }
}
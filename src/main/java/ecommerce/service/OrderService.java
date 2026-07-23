package ecommerce.service;

import ecommerce.domain.Stock;
import ecommerce.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final RedissonClient redissonClient;
    private final StockRepository stockRepository;

    public void placeOrder(Long productId, Integer quantity) {
        // 상품별 고유한 락 키 생성
        RLock lock = redissonClient.getLock("lock:product:" + productId);

        try {
            // 락 획득을 위해 최대 5초간 대기, 획득 시 1초간 임대 후 자동 해제
            boolean available = lock.tryLock(5, 1, TimeUnit.SECONDS);

            if (!available) {
                throw new RuntimeException("현재 주문량이 많아 지연되고 있습니다. 잠시 후 다시 시도해 주세요.");
            }

            // 락 획득 성공 후 트랜잭션 수동 격리 및 재고 차감 진행
            decreaseStock(productId, quantity);

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            // 로직이 끝나거나 예외가 나면 다른 사용자를 위해 무조건 락을 해제
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    // 별도의 커밋 시점을 분리하기 위한 수동 트랜잭션 메서드
    @Transactional
    public void decreaseStock(Long productId, Integer quantity) {
        Stock stock = stockRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("해당 상품의 재고 정보가 존재하지 않습니다."));
        stock.decrease(quantity);
        stockRepository.save(stock);
    }
}

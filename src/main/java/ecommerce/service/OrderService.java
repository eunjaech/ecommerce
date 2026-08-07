package ecommerce.service;

import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final RedissonClient redissonClient;
    private final OrderProcessService orderProcessService;   // <- StockService 대신 이걸 호출

    public void placeOrder(Long userId, Long productId, Integer quantity) {
        RLock lock = redissonClient.getLock("lock:product:" + productId);

        try {
            boolean available = lock.tryLock(5, 1, TimeUnit.SECONDS);

            if (!available) {
                throw new RuntimeException("현재 주문량이 많아 지연되고 있습니다. 잠시 후 다시 시도해 주세요.");
            }

            orderProcessService.processOrder(userId, productId, quantity);   // ← 재고 차감 + 주문 기록, 한 트랜잭션

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
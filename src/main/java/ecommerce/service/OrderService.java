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
    private final StockService stockService;   // ← StockRepository 대신 StockService 주입

    public void placeOrder(Long productId, Integer quantity) {
        RLock lock = redissonClient.getLock("lock:product:" + productId);

        try {
            boolean available = lock.tryLock(5, 1, TimeUnit.SECONDS);

            if (!available) {
                throw new RuntimeException("현재 주문량이 많아 지연되고 있습니다. 잠시 후 다시 시도해 주세요.");
            }

            stockService.decreaseStock(productId, quantity);   // ← 다른 빈을 통해 호출 = 프록시를 거침

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
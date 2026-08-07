package ecommerce.service;

import ecommerce.domain.Orders;
import ecommerce.domain.OrderItem;
import ecommerce.domain.Product;
import ecommerce.domain.User;
import ecommerce.repository.OrderItemRepository;
import ecommerce.repository.OrderRepository;
import ecommerce.repository.ProductRepository;
import ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderProcessService {

    private final StockService stockService;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    /**
     * 재고 차감 + 주문 기록 생성을 하나의 트랜잭션으로 묶는다.
     * 락은 이 메서드 밖(OrderService)에서 이미 확보된 상태로 호출된다.
     */
    @Transactional
    public void processOrder(Long userId, Long productId, Integer quantity) {
        // 1. 재고 차감 (재고 부족 시 여기서 예외가 터지고, 트랜잭션 전체가 롤백됨)
        stockService.decreaseStock(productId, quantity);

        // 2. 주문 기록 생성
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 상품입니다."));

        Long orderPrice = product.getPrice() * quantity; // 주문 "당시" 가격으로 스냅샷

        Orders order = orderRepository.save(
                Orders.builder()
                        .user(user)
                        .totalPrice(orderPrice)
                        .status("ORDERED")
                        .build()
        );

        orderItemRepository.save(
                OrderItem.builder()
                        .order(order)
                        .product(product)
                        .count(quantity)
                        .orderPrice(orderPrice)
                        .build()
        );
    }
}
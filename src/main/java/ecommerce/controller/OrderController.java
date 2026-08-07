package ecommerce.controller;

import ecommerce.service.OrderService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/api/orders")
    public ResponseEntity<String> createOrder(
            @RequestParam @NotNull(message = "사용자 ID는 필수입니다.") Long userId,
            @RequestParam @NotNull(message = "상품 ID는 필수입니다.") Long productId,
            @RequestParam @Min(value = 1, message = "주문 수량은 1개 이상이어야 합니다.") Integer quantity) {
        orderService.placeOrder(userId, productId, quantity);
        return ResponseEntity.ok("주문 및 선착순 재고 차감 성공!");
    }
}
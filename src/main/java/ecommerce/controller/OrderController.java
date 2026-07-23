package ecommerce.controller;

import ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/api/orders")
    public ResponseEntity<String> createOrder(
            @RequestParam Long productId,
            @RequestParam Integer quantity) {
        orderService.placeOrder(productId, quantity);
        return ResponseEntity.ok("주문 및 선착순 재고 차감 성공!");
    }
}

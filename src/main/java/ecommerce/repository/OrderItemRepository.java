package ecommerce.repository;

import ecommerce.domain.OrderItem;
import ecommerce.domain.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderIn(List<Orders> orders);
}

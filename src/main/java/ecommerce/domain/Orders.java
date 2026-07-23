package ecommerce.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "orders", indexes = {
        @Index(name = "idx_orders_user_created", columnList = "user_id, createdAt DESC")
})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Orders extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Long totalPrice;

    @Column(nullable = false, length = 20)
    private String status; // ORDERED, CANCELED

    @Builder
    public Orders(User user, Long totalPrice, String status) {
        this.user = user;
        this.totalPrice = totalPrice;
        this.status = status;
    }
}

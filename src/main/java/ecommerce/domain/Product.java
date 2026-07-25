package ecommerce.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "products", indexes = {
        @Index(name = "idx_product_category_status", columnList = "category, status")
})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false)
    private Long price;

    @Column(nullable = false, length = 20)
    private String status; // SALE, SOLD_OUT 등

    @Builder
    public Product(String name, String category, Long price, String status) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.status = status;
    }
    // 상품 상태 변경 (품절 처리 등)
    public void changeStatus(String status) {
        this.status = status;
    }
}

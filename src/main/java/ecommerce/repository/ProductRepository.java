package ecommerce.repository;

import ecommerce.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // 대용량 데이터 환경에서  카테고리별 검색 메서드
    List<Product> findByCategoryAndStatus(String category, String status);
}


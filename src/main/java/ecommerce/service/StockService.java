package ecommerce.service;

import ecommerce.domain.Stock;
import ecommerce.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final ProductService productService;   // ← 새로 주입

    @Transactional
    public void decreaseStock(Long productId, Integer quantity) {
        Stock stock = stockRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("해당 상품의 재고 정보가 존재하지 않습니다."));
        stock.decrease(quantity);
        stockRepository.save(stock);

        if (stock.getQuantity() == 0) {                          // ← 재고 소진 시
            productService.changeProductStatus(productId, "SOLD_OUT");  // ← 상태 변경 + 캐시 무효화
        }
    }
}
package ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 관리자용 상품 등록 요청 DTO.
 * 상품 정보와 초기 재고 수량을 한 번에 받아서, 상품+재고를 함께 생성한다.
 */
public record ProductCreateRequest(

        @NotBlank(message = "상품명은 필수입니다.")
        String name,

        @NotBlank(message = "카테고리는 필수입니다.")
        String category,

        @NotNull(message = "가격은 필수입니다.")
        @Min(value = 0, message = "가격은 0 이상이어야 합니다.")
        Long price,

        @NotNull(message = "초기 재고 수량은 필수입니다.")
        @Min(value = 0, message = "재고 수량은 0 이상이어야 합니다.")
        Integer initialStock
) {
}

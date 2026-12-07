package com.coffeejjang.product.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 관리자 상품 등록/수정. 상세설명은 일반 텍스트 (서버가 안전한 HTML 로 변환) */
public record AdminProductRequest(
        @NotBlank(message = "카테고리를 선택하세요") String categoryCode,
        @Size(max = 50) String code,
        @NotBlank(message = "상품명을 입력하세요") @Size(max = 100) String name,
        @Size(max = 100) String subtitle,
        @Size(max = 255) String summary,
        @Min(value = 0, message = "가격은 0원 이상입니다") @Max(100_000_000) int price,
        @Size(max = 5000) String detailText,
        @Size(max = 500)
        @Pattern(regexp = "^$|^https?://.+", message = "구매 링크는 http:// 또는 https:// 로 시작해야 합니다") String legacyUrl,
        boolean best,
        int sortOrder) {
}

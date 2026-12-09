package com.coffeejjang.product;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.coffeejjang.product.dto.ProductDetailDto;

/** 초기 데이터(seed/catalog.json)의 제품상세보기 이미지가 상품 상세에 순서대로 실리는지 */
@SpringBootTest
@ActiveProfiles("test")
class ProductDetailImageTest {

    @Autowired ProductRepository productRepository;
    @Autowired ProductService productService;

    @Test
    void 상품상세에_상세이미지가_순서대로_나온다() {
        Long id = productRepository.findAll().stream()
                .filter(p -> "다소미코티A ESPRESSO A 500g".equals(p.getName()))
                .findFirst().orElseThrow().getId();

        ProductDetailDto detail = productService.product(id);

        assertThat(detail.detailImages())
                .containsExactly("/images/products/detail/p01-1.jpg", "/images/products/detail/p01-2.jpg");
    }
}

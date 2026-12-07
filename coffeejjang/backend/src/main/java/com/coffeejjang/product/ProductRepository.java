package com.coffeejjang.product;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByVisibleTrueOrderBySortOrderAscIdAsc();

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByVisibleTrueAndCategoryIdInOrderBySortOrderAscIdAsc(Collection<Long> categoryIds);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findTop8ByVisibleTrueAndBestTrueOrderBySortOrderAscIdAsc();

    /** 관리자: 숨긴 상품 포함 전체 */
    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findAllByOrderBySortOrderAscIdAsc();

    long countByVisible(boolean visible);
}

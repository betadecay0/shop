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
}

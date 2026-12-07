package com.coffeejjang.product;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coffeejjang.global.exception.NotFoundException;
import com.coffeejjang.product.dto.CategoryDto;
import com.coffeejjang.product.dto.ProductDetailDto;
import com.coffeejjang.product.dto.ProductDto;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryDto> categoryTree() {
        return categoryRepository.findByParentIsNullAndVisibleTrueOrderBySortOrderAsc().stream()
                .map(CategoryDto::from).toList();
    }

    /**
     * 카테고리별 상품. 대분류를 고르면 그 아래 소분류 상품까지 같이 보여준다.
     * categoryCode 가 null/all 이면 전체.
     */
    public List<ProductDto> products(String categoryCode) {
        List<Product> products;
        if (categoryCode == null || categoryCode.isBlank() || "all".equals(categoryCode)) {
            products = productRepository.findByVisibleTrueOrderBySortOrderAscIdAsc();
        } else {
            Category category = categoryRepository.findByCode(categoryCode)
                    .orElseThrow(() -> new NotFoundException("카테고리가 없습니다: " + categoryCode));
            products = productRepository.findByVisibleTrueAndCategoryIdInOrderBySortOrderAscIdAsc(
                    selfAndDescendantIds(category));
        }
        return products.stream().map(ProductDto::from).toList();
    }

    public ProductDetailDto product(Long id) {
        Product product = productRepository.findById(id)
                .filter(Product::isVisible)
                .orElseThrow(() -> new NotFoundException("상품이 없습니다"));
        return ProductDetailDto.from(product);
    }

    public List<ProductDto> bestProducts() {
        return productRepository.findTop8ByVisibleTrueAndBestTrueOrderBySortOrderAscIdAsc().stream()
                .map(ProductDto::from).toList();
    }

    private List<Long> selfAndDescendantIds(Category category) {
        List<Long> ids = new ArrayList<>();
        ids.add(category.getId());
        for (Category child : category.getChildren()) {
            ids.addAll(selfAndDescendantIds(child));
        }
        return ids;
    }
}

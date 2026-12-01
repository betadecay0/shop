package com.coffeejjang.product;

import java.util.Arrays;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coffeejjang.global.exception.NotFoundException;
import com.coffeejjang.product.dto.CategoryDto;
import com.coffeejjang.product.dto.ProductDto;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return Arrays.stream(Category.values())
                .map(c -> new CategoryDto(c.getCode(), c.getLabel()))
                .toList();
    }

    /** GET /api/products?category=bean  (category 생략 또는 all 이면 전체) */
    @GetMapping("/products")
    public List<ProductDto> products(@RequestParam(defaultValue = "all") String category) {
        List<Product> products = "all".equals(category)
                ? productRepository.findAll()
                : productRepository.findByCategory(Category.fromCode(category));
        return products.stream().map(ProductDto::from).toList();
    }

    @GetMapping("/products/{id}")
    public ProductDto product(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ProductDto::from)
                .orElseThrow(() -> new NotFoundException("상품이 없습니다"));
    }
}

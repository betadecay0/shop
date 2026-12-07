package com.coffeejjang.product;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coffeejjang.product.dto.CategoryDto;
import com.coffeejjang.product.dto.ProductDetailDto;
import com.coffeejjang.product.dto.ProductDto;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** 카테고리 트리 */
    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return productService.categoryTree();
    }

    /** GET /api/products?category=coffee  (생략 또는 all 이면 전체) */
    @GetMapping("/products")
    public List<ProductDto> products(@RequestParam(required = false) String category) {
        return productService.products(category);
    }

    @GetMapping("/products/{id}")
    public ProductDetailDto product(@PathVariable Long id) {
        return productService.product(id);
    }
}

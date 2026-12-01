package com.example.shop.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.shop.domain.Category;
import com.example.shop.dto.CategoryDto;
import com.example.shop.dto.HomeDto;
import com.example.shop.dto.MachineDto;
import com.example.shop.dto.ProductDto;
import com.example.shop.exception.NotFoundException;
import com.example.shop.repository.MachineRepository;
import com.example.shop.repository.ProductRepository;

/** 조회용 API: 홈, 카테고리, 상품, 머신 */
@RestController
@RequestMapping("/api")
public class StoreApiController {

    private final ProductRepository productRepository;
    private final MachineRepository machineRepository;

    public StoreApiController(ProductRepository productRepository, MachineRepository machineRepository) {
        this.productRepository = productRepository;
        this.machineRepository = machineRepository;
    }

    @GetMapping("/home")
    public HomeDto home() {
        List<ProductDto> best = productRepository.findTop4ByBestTrueOrderByIdAsc().stream()
                .map(ProductDto::from).toList();
        List<MachineDto> machines = machineRepository.findAll().stream()
                .limit(2).map(MachineDto::from).toList();
        return new HomeDto(best, machines);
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
        var products = "all".equals(category)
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

    @GetMapping("/machines")
    public List<MachineDto> machines() {
        return machineRepository.findAll().stream().map(MachineDto::from).toList();
    }
}

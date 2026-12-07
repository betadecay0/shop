package com.coffeejjang.product.dto;

import java.util.List;

import com.coffeejjang.product.Category;

/** 카테고리 트리 (대분류 → 소분류) */
public record CategoryDto(String code, String name, List<CategoryDto> children) {
    public static CategoryDto from(Category c) {
        return new CategoryDto(c.getCode(), c.getName(),
                c.getChildren().stream().filter(Category::isVisible).map(CategoryDto::from).toList());
    }
}

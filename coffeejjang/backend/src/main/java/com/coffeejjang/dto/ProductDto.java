package com.coffeejjang.dto;

import com.coffeejjang.domain.Product;

public record ProductDto(Long id, String name, int price, String category, String categoryLabel, boolean best) {
    public static ProductDto from(Product p) {
        return new ProductDto(p.getId(), p.getName(), p.getPrice(),
                p.getCategory().getCode(), p.getCategory().getLabel(), p.isBest());
    }
}

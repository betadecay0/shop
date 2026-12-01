package com.coffeejjang.product.dto;

import com.coffeejjang.product.Product;

/** 상품 목록용 */
public record ProductDto(Long id, String code, String name, String subtitle, int price, boolean best,
                         String categoryCode, String categoryName, String imageUrl) {
    public static ProductDto from(Product p) {
        return new ProductDto(p.getId(), p.getCode(), p.getName(), p.getSubtitle(), p.getPrice(), p.isBest(),
                p.getCategory().getCode(), p.getCategory().getName(), p.getMainImageUrl());
    }
}

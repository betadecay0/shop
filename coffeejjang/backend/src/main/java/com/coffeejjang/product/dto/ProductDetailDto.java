package com.coffeejjang.product.dto;

import java.util.List;

import com.coffeejjang.product.Product;
import com.coffeejjang.product.ProductImage;

/** 상품 상세용 */
public record ProductDetailDto(Long id, String code, String name, String subtitle, String summary, int price,
                               String categoryCode, String categoryName, List<String> images, String detailHtml,
                               List<String> detailImages,
                               String legacyUrl) {
    public static ProductDetailDto from(Product p) {
        return new ProductDetailDto(p.getId(), p.getCode(), p.getName(), p.getSubtitle(), p.getSummary(),
                p.getPrice(), p.getCategory().getCode(), p.getCategory().getName(),
                p.getImages().stream().map(ProductImage::getUrl).toList(), p.getDetailHtml(), List.copyOf(p.getDetailImages()),
                p.getLegacyUrl());
    }
}

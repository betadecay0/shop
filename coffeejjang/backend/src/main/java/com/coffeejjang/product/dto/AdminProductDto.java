package com.coffeejjang.product.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.coffeejjang.global.util.TextHtml;
import com.coffeejjang.product.Product;

/** 관리자 상품 (목록·수정 화면 공통). 숨긴 상품도 포함 */
public record AdminProductDto(Long id, String categoryCode, String categoryName, String code, String name,
                              String subtitle, String summary, int price, String detailText, String legacyUrl,
                              boolean visible, boolean best, int sortOrder, List<Image> images,
                              LocalDateTime updatedAt) {

    public record Image(Long id, String url) {}

    public static AdminProductDto from(Product p) {
        return new AdminProductDto(p.getId(), p.getCategory().getCode(), p.getCategory().getName(), p.getCode(),
                p.getName(), p.getSubtitle(), p.getSummary(), p.getPrice(), TextHtml.toText(p.getDetailHtml()),
                p.getLegacyUrl(), p.isVisible(), p.isBest(), p.getSortOrder(),
                p.getImages().stream().map(i -> new Image(i.getId(), i.getUrl())).toList(), p.getUpdatedAt());
    }
}

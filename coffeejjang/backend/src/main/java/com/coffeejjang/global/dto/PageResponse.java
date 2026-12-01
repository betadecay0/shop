package com.coffeejjang.global.dto;

import java.util.List;

import org.springframework.data.domain.Page;

/** 페이지 목록 응답 (Spring Page 를 그대로 내리지 않고 필요한 것만) */
public record PageResponse<T>(List<T> content, int page, int totalPages, long totalElements) {
    public static <T> PageResponse<T> from(Page<T> p) {
        return new PageResponse<>(p.getContent(), p.getNumber(), p.getTotalPages(), p.getTotalElements());
    }
}

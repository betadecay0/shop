package com.coffeejjang.rental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RentalRequest(
        @NotNull(message = "관심 머신을 선택하세요") Long machineId,
        @NotBlank(message = "상호/기관명을 입력하세요") @Size(max = 100) String company,
        @NotBlank(message = "연락처를 입력하세요")
        @Pattern(regexp = "^[0-9-]{9,13}$", message = "연락처 형식이 올바르지 않습니다") String phone,
        @NotBlank(message = "설치 지역을 선택하세요") String region,
        String cups,
        @Size(max = 1000) String message) {
}

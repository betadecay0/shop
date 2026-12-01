package com.example.shop.dto;

import java.util.List;

/** 홈 화면에 필요한 데이터를 한 번에 내려준다. */
public record HomeDto(List<ProductDto> bestProducts, List<MachineDto> machines) {
}

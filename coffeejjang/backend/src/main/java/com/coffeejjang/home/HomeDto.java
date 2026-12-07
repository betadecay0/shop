package com.coffeejjang.home;

import java.util.List;

import com.coffeejjang.machine.dto.MachineDto;
import com.coffeejjang.product.dto.ProductDto;

/** 홈 화면에 필요한 데이터를 한 번에 내려준다. */
public record HomeDto(List<ProductDto> bestProducts, List<MachineDto> machines) {
}

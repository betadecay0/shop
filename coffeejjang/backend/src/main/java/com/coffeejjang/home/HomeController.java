package com.coffeejjang.home;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coffeejjang.machine.MachineRepository;
import com.coffeejjang.machine.dto.MachineDto;
import com.coffeejjang.product.ProductService;

/** 홈 화면용 API. 여러 도메인(상품, 머신) 데이터를 모아서 내려준다. */
@RestController
public class HomeController {

    private final ProductService productService;
    private final MachineRepository machineRepository;

    public HomeController(ProductService productService, MachineRepository machineRepository) {
        this.productService = productService;
        this.machineRepository = machineRepository;
    }

    @GetMapping("/api/home")
    @Transactional(readOnly = true) // 머신 상세 이미지(지연 로딩)까지 DTO 로 옮긴다
    public HomeDto home() {
        return new HomeDto(
                productService.bestProducts(),
                machineRepository.findByVisibleTrueOrderBySortOrderAscIdAsc().stream()
                        .limit(4).map(MachineDto::from).toList());
    }
}

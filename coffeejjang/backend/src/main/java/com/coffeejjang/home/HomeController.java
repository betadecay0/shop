package com.coffeejjang.home;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coffeejjang.machine.MachineRepository;
import com.coffeejjang.machine.dto.MachineDto;
import com.coffeejjang.product.ProductRepository;
import com.coffeejjang.product.dto.ProductDto;

/** 홈 화면용 API. 여러 도메인(상품, 머신) 데이터를 한 번에 모아서 내려준다. */
@RestController
public class HomeController {

    private final ProductRepository productRepository;
    private final MachineRepository machineRepository;

    public HomeController(ProductRepository productRepository, MachineRepository machineRepository) {
        this.productRepository = productRepository;
        this.machineRepository = machineRepository;
    }

    @GetMapping("/api/home")
    public HomeDto home() {
        List<ProductDto> best = productRepository.findTop4ByBestTrueOrderByIdAsc().stream()
                .map(ProductDto::from).toList();
        List<MachineDto> machines = machineRepository.findAll().stream()
                .limit(2).map(MachineDto::from).toList();
        return new HomeDto(best, machines);
    }
}

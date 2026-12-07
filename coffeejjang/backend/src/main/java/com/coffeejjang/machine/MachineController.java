package com.coffeejjang.machine;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coffeejjang.machine.dto.MachineDto;

@RestController
@RequestMapping("/api/machines")
public class MachineController {

    private final MachineRepository machineRepository;

    public MachineController(MachineRepository machineRepository) {
        this.machineRepository = machineRepository;
    }

    @GetMapping
    public List<MachineDto> machines() {
        return machineRepository.findByVisibleTrueOrderBySortOrderAscIdAsc().stream().map(MachineDto::from).toList();
    }
}

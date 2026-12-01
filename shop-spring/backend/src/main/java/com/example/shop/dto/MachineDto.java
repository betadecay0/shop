package com.example.shop.dto;

import com.example.shop.domain.Machine;

public record MachineDto(Long id, String name, String description) {
    public static MachineDto from(Machine m) {
        return new MachineDto(m.getId(), m.getName(), m.getDescription());
    }
}

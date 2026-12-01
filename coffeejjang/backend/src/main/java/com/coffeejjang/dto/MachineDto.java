package com.coffeejjang.dto;

import com.coffeejjang.domain.Machine;

public record MachineDto(Long id, String name, String description) {
    public static MachineDto from(Machine m) {
        return new MachineDto(m.getId(), m.getName(), m.getDescription());
    }
}

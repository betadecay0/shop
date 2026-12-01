package com.coffeejjang.machine.dto;

import com.coffeejjang.machine.Machine;

public record MachineDto(Long id, String name, String summary, String imageUrl) {
    public static MachineDto from(Machine m) {
        return new MachineDto(m.getId(), m.getName(), m.getSummary(), m.getImageUrl());
    }
}

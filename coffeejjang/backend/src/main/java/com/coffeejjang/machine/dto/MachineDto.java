package com.coffeejjang.machine.dto;

import java.util.List;

import com.coffeejjang.machine.Machine;

public record MachineDto(Long id, String name, String summary, String imageUrl, String detailHtml,
                         List<String> detailImages) {
    public static MachineDto from(Machine m) {
        return new MachineDto(m.getId(), m.getName(), m.getSummary(), m.getImageUrl(), m.getDetailHtml(),
                List.copyOf(m.getDetailImages()));
    }
}

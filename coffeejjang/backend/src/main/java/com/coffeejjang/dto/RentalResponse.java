package com.coffeejjang.dto;

import java.time.LocalDateTime;

import com.coffeejjang.domain.RentalInquiry;

public record RentalResponse(Long id, String machineName, String company, String region, String cups,
                             LocalDateTime createdAt) {
    public static RentalResponse from(RentalInquiry r) {
        return new RentalResponse(r.getId(), r.getMachine().getName(), r.getCompany(), r.getRegion(),
                r.getCups(), r.getCreatedAt());
    }
}

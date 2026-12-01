package com.coffeejjang.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coffeejjang.dto.RentalRequest;
import com.coffeejjang.dto.RentalResponse;
import com.coffeejjang.service.RentalService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/rentals")
public class RentalApiController {

    private final RentalService rentalService;

    public RentalApiController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @PostMapping
    public ResponseEntity<RentalResponse> create(@Valid @RequestBody RentalRequest req) {
        RentalResponse res = rentalService.create(req);
        return ResponseEntity.created(URI.create("/api/rentals/" + res.id())).body(res);
    }

    /** 관리자용: 접수된 상담 목록 (최신순) */
    @GetMapping
    public List<RentalResponse> list() {
        return rentalService.list();
    }
}

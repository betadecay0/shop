package com.example.shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.shop.domain.RentalInquiry;

public interface RentalInquiryRepository extends JpaRepository<RentalInquiry, Long> {
}

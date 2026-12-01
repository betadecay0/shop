package com.example.shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.shop.domain.Machine;

public interface MachineRepository extends JpaRepository<Machine, Long> {
}

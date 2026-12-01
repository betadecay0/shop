package com.coffeejjang.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coffeejjang.domain.Machine;

public interface MachineRepository extends JpaRepository<Machine, Long> {
}

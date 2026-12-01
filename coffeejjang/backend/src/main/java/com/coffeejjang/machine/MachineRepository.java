package com.coffeejjang.machine;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MachineRepository extends JpaRepository<Machine, Long> {
    List<Machine> findByVisibleTrueOrderBySortOrderAscIdAsc();
}

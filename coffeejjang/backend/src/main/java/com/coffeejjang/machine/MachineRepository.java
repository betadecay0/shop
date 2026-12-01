package com.coffeejjang.machine;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MachineRepository extends JpaRepository<Machine, Long> {
    List<Machine> findByVisibleTrueOrderBySortOrderAscIdAsc();

    /** 관리자: 숨긴 머신 포함 */
    List<Machine> findAllByOrderBySortOrderAscIdAsc();

    long countByVisible(boolean visible);
}

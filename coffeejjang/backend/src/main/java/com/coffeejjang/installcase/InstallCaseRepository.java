package com.coffeejjang.installcase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstallCaseRepository extends JpaRepository<InstallCase, Long> {

    Page<InstallCase> findAllByOrderByPostedAtDescIdDesc(Pageable pageable);
}

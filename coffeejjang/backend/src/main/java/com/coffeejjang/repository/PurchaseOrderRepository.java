package com.coffeejjang.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coffeejjang.domain.PurchaseOrder;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
}

package com.coffeejjang.banner;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BannerRepository extends JpaRepository<Banner, Long> {
    List<Banner> findByVisibleTrueOrderBySortOrderAscIdAsc();

    /** 관리자: 숨긴 배너 포함 */
    List<Banner> findAllByOrderBySortOrderAscIdAsc();
}

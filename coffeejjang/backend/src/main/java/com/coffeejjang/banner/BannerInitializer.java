package com.coffeejjang.banner;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** 배너가 하나도 없으면 기존 사이트 배너 2장을 넣는다. 사진은 frontend/public/images/banner */
@Component
public class BannerInitializer implements CommandLineRunner {

    private final BannerRepository repository;

    public BannerInitializer(BannerRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        repository.saveAll(List.of(
                new Banner("/images/banner/main01.jpg", "/rental", "진한 에스프레소를 느껴보세요", true, 1),
                new Banner("/images/banner/main02.jpg", "/rental", "무상임대 안내", true, 2)));
    }
}

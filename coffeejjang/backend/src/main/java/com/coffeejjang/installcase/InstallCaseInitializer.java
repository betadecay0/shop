package com.coffeejjang.installcase;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/** 설치사례가 하나도 없으면 기존 사이트에서 옮겨온 글(seed/cases.json)을 넣는다. 사진은 frontend/public/images/cases */
@Component
public class InstallCaseInitializer implements CommandLineRunner {

    record SeedCase(Integer legacyIdx, String title, String postedAt, List<String> images) {}

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final InstallCaseRepository repository;
    private final ObjectMapper objectMapper;

    public InstallCaseInitializer(InstallCaseRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (repository.count() > 0) return;
        List<SeedCase> seeds;
        try (InputStream in = new ClassPathResource("seed/cases.json").getInputStream()) {
            seeds = List.of(objectMapper.readValue(in, SeedCase[].class));
        }
        repository.saveAll(seeds.stream()
                .map(s -> new InstallCase(s.title(), null, s.images(), LocalDateTime.parse(s.postedAt(), FORMAT), s.legacyIdx()))
                .toList());
    }
}

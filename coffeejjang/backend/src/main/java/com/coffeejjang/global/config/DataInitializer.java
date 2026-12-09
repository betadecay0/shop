package com.coffeejjang.global.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import com.coffeejjang.machine.Machine;
import com.coffeejjang.machine.MachineRepository;
import com.coffeejjang.product.Category;
import com.coffeejjang.product.CategoryRepository;
import com.coffeejjang.product.Product;
import com.coffeejjang.product.ProductRepository;

import tools.jackson.databind.ObjectMapper;

/**
 * 앱 시작 시 DB가 비어 있으면 초기 데이터를 넣는다.
 * 상품·머신은 기존 사이트(coffeejjang.co.kr)에서 수집한 seed/catalog.json 을 읽는다. 이미지는 frontend/public/images.
 * 관리자 상품 관리 기능이 생기면 이후 변경은 관리자 화면에서 한다.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    /** seed/catalog.json 형식 */
    record Catalog(List<SeedProduct> products, List<SeedMachine> machines) {}
    record SeedProduct(String category, String code, String name, int price, String summary, List<String> details,
                       String imageUrl, List<String> detailImages, boolean best, String legacyUrl) {}
    record SeedMachine(String name, String summary, String imageUrl, boolean visible, String legacyUrl,
                       List<String> description, List<String> detailImages) {}

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final MachineRepository machineRepository;
    private final ObjectMapper objectMapper;

    public DataInitializer(CategoryRepository categoryRepository, ProductRepository productRepository,
                           MachineRepository machineRepository, ObjectMapper objectMapper) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.machineRepository = machineRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        Catalog catalog;
        try (InputStream in = new ClassPathResource("seed/catalog.json").getInputStream()) {
            catalog = objectMapper.readValue(in, Catalog.class);
        }
        if (categoryRepository.count() == 0) {
            seedProducts(catalog.products());
        } else {
            backfillDetailImages(catalog.products());
        }
        if (machineRepository.count() == 0) {
            seedMachines(catalog.machines());
        } else {
            backfillMachineDetails(catalog.machines());
        }
    }

    private void seedProducts(List<SeedProduct> products) {
        // 기존 사이트 쇼핑몰 메뉴 구조 (머신은 임대 전용이라 상품 카테고리에서 제외 → Machine)
        Map<String, Category> byCode = new HashMap<>();
        Category extractor = save(byCode, new Category(null, "extractor", "대용량추출기", 1));
        Category coffee = save(byCode, new Category(null, "coffee", "원두커피", 2));
        Category tea = save(byCode, new Category(null, "tea", "국산차", 3));
        save(byCode, new Category(null, "etc", "기타상품", 4));
        save(byCode, new Category(coffee, "coffee-bean", "원두커피(콩,티백)", 1));
        save(byCode, new Category(coffee, "coffee-box", "박스구매", 2));
        save(byCode, new Category(tea, "tea-bulk", "대용량·일회용", 1));

        int order = 0;
        for (SeedProduct p : products) {
            Category category = byCode.get(p.category());
            if (category == null) {
                throw new IllegalStateException("알 수 없는 카테고리: " + p.category());
            }
            Product product = new Product(category, p.code(), p.name(), null, p.summary(), p.price(), p.best(), ++order);
            product.describe(detailHtml(p.details()), p.legacyUrl());
            if (p.imageUrl() != null) {
                product.addImage(p.imageUrl());
            }
            if (p.detailImages() != null) {
                product.replaceDetailImages(p.detailImages());
            }
            productRepository.save(product);
        }
    }

    /**
     * 상세 이미지가 생기기 전에 만들어진 DB(로컬·서버)에 한 번만 채운다.
     * 상품 코드가 겹칠 수 있어서(설계 결정 ⑬) 기존 사이트 주소(legacyUrl)로 짝을 맞춘다.
     */
    private void backfillDetailImages(List<SeedProduct> products) {
        List<Product> saved = productRepository.findAll();
        if (saved.stream().anyMatch(p -> !p.getDetailImages().isEmpty())) {
            return;
        }
        Map<String, List<String>> byUrl = new HashMap<>();
        products.stream().filter(p -> p.legacyUrl() != null && p.detailImages() != null)
                .forEach(p -> byUrl.put(p.legacyUrl(), p.detailImages()));
        saved.forEach(p -> {
            List<String> urls = byUrl.get(p.getLegacyUrl());
            if (urls != null) p.replaceDetailImages(urls);
        });
    }

    private void seedMachines(List<SeedMachine> machines) {
        int order = 0;
        for (SeedMachine m : machines) {
            Machine machine = new Machine(m.name(), m.summary(), m.imageUrl(), m.visible(), ++order);
            describe(machine, m);
            machineRepository.save(machine);
        }
    }

    private void describe(Machine machine, SeedMachine seed) {
        machine.describe(detailHtml(seed.description()), seed.detailImages() == null ? List.of() : seed.detailImages());
    }

    /**
     * 설명·상세 이미지가 생기기 전에 만들어진 DB 에 한 번만 채운다.
     * 머신 이름으로 짝을 맞추고, 이름을 바꿨으면 이미지 경로로 찾는다.
     */
    private void backfillMachineDetails(List<SeedMachine> seeds) {
        List<Machine> saved = machineRepository.findAll();
        if (saved.stream().anyMatch(m -> m.getDetailHtml() != null || !m.getDetailImages().isEmpty())) {
            return;
        }
        for (Machine machine : saved) {
            seeds.stream()
                    .filter(s -> s.name().equals(machine.getName()) || s.imageUrl().equals(machine.getImageUrl()))
                    .findFirst()
                    .ifPresent(s -> describe(machine, s));
        }
    }

    /** 수집한 설명 문장들을 목록 HTML 로 (특수문자는 이스케이프) */
    private static String detailHtml(List<String> lines) {
        if (lines == null || lines.isEmpty()) return null;
        StringBuilder sb = new StringBuilder("<ul>");
        lines.forEach(l -> sb.append("<li>").append(HtmlUtils.htmlEscape(l)).append("</li>"));
        return sb.append("</ul>").toString();
    }

    private Category save(Map<String, Category> byCode, Category c) {
        Category saved = categoryRepository.save(c);
        byCode.put(saved.getCode(), saved);
        return saved;
    }
}

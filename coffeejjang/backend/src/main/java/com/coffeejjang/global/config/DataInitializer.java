package com.coffeejjang.global.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.coffeejjang.machine.Machine;
import com.coffeejjang.machine.MachineRepository;
import com.coffeejjang.product.Category;
import com.coffeejjang.product.CategoryRepository;
import com.coffeejjang.product.Product;
import com.coffeejjang.product.ProductRepository;

/**
 * 앱 시작 시 DB가 비어 있으면 기존 사이트(coffeejjang.co.kr) 상품 구성대로 초기 데이터를 넣는다.
 * 관리자 기능이 생기면 상품은 관리자 화면에서 등록/수정한다.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final MachineRepository machineRepository;

    public DataInitializer(CategoryRepository categoryRepository, ProductRepository productRepository,
                           MachineRepository machineRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.machineRepository = machineRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            seedProducts();
        }
        if (machineRepository.count() == 0) {
            seedMachines();
        }
    }

    private void seedProducts() {
        // 대분류
        Category extractor = save(new Category(null, "extractor", "대용량추출기", 1));
        Category coffee = save(new Category(null, "coffee", "원두커피", 2));
        Category tea = save(new Category(null, "tea", "국산차", 3));
        Category etc = save(new Category(null, "etc", "기타상품", 4));
        // 소분류
        Category coffeeBean = save(new Category(coffee, "coffee-bean", "원두커피(콩,티백)", 1));
        save(new Category(coffee, "coffee-box", "박스구매", 2));
        Category teaBulk = save(new Category(tea, "tea-bulk", "대용량·일회용", 1));

        int i = 0;
        product(extractor, "ext-tea-dasom", "국산차 추출기[다솜코리아]", null, 220000, false, ++i);
        product(extractor, "ext-coffee", "원두커피 추출기", null, 220000, false, ++i);
        product(extractor, "ext-tea", "국산차 추출기", null, 220000, false, ++i);

        product(coffeeBean, "bean-espresso-a", "다소미코티A", "ESPRESSO A 500g", 14000, true, ++i);
        product(coffeeBean, "bean-plus-a", "다소미플러스A", "PLUS A 500g", 12000, true, ++i);
        product(coffeeBean, "tbag-hazelnut-ext", "헤이즐넛 추출용 Tbag", null, 13200, false, ++i);
        product(coffeeBean, "tbag-bluemountain-ext", "블루마운틴 추출용 Tbag", null, 13200, false, ++i);
        product(coffeeBean, "tbag02", "블루마운틴 티백원두커피", "100 Tbag", 22000, true, ++i);
        product(coffeeBean, "tbag-hazelnut", "헤이즐럿향 티백원두커피", "100 Tbag", 22000, false, ++i);

        product(teaBulk, "tea-hydrangea-ext", "수국차 추출용", "5g × 10티백", 13000, true, ++i);
        product(teaBulk, "tea-lotus-ext", "연잎차 추출용", "4.5g × 8티백", 13000, false, ++i);
        product(teaBulk, "tea-hydrangea-100", "다소미수국차", "일회용티백(100ea)", 14000, false, ++i);
    }

    private void seedMachines() {
        int i = 0;
        String[] names = {"DSK-DM200", "VENUSTA-MASTER", "VENUSTA HQ", "DSK-LX700", "DSK-118-FE", "DSK-F04"};
        for (String name : names) {
            machineRepository.save(new Machine(name, "무상임대 에스프레소 머신", ++i));
        }
    }

    private Category save(Category c) {
        return categoryRepository.save(c);
    }

    private void product(Category category, String code, String name, String subtitle, int price, boolean best,
                         int sortOrder) {
        productRepository.save(new Product(category, code, name, subtitle, null, price, best, sortOrder));
    }
}

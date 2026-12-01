package com.example.shop.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.shop.domain.Category;
import com.example.shop.domain.Machine;
import com.example.shop.domain.Product;
import com.example.shop.repository.MachineRepository;
import com.example.shop.repository.ProductRepository;

/** 앱 시작 시 DB가 비어 있으면 샘플 데이터를 넣는다 (Django data.py 의 더미 데이터). */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final MachineRepository machineRepository;

    public DataInitializer(ProductRepository productRepository, MachineRepository machineRepository) {
        this.productRepository = productRepository;
        this.machineRepository = machineRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            productRepository.saveAll(List.of(
                    new Product("다소미코티A ESPRESSO A 500g", 14000, Category.BEAN, true),
                    new Product("다소미플러스A PLUS A 500g", 12000, Category.BEAN, true),
                    new Product("블루마운틴 추출용 Tbag", 13200, Category.TEABAG, false),
                    new Product("수국차 추출용 5g×10티백", 13000, Category.TEA, true),
                    new Product("연잎차 추출용 4.5g×8티백", 13000, Category.TEA, false),
                    new Product("블루마운틴 티백원두커피 100Tbag", 22000, Category.TEABAG, true),
                    new Product("헤이즐럿향 티백원두커피 100Tbag", 22000, Category.TEABAG, false),
                    new Product("국산차 추출기", 220000, Category.MACHINE, false)));
        }
        if (machineRepository.count() == 0) {
            machineRepository.saveAll(List.of(
                    new Machine("DSK-DM200", "간단 설명"),
                    new Machine("VENUSTA-MASTER", "간단 설명"),
                    new Machine("VENUSTA HQ", "간단 설명")));
        }
    }
}

package com.coffeejjang.product;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.coffeejjang.global.exception.NotFoundException;
import com.coffeejjang.global.file.CatalogImageStorage;
import com.coffeejjang.global.util.TextHtml;
import com.coffeejjang.product.dto.AdminProductDto;
import com.coffeejjang.product.dto.AdminProductRequest;

/** 관리자 상품 관리. 삭제는 하지 않고 숨김 처리 (설계 결정 ⑮) */
@Service
@Transactional(readOnly = true)
public class AdminProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CatalogImageStorage imageStorage;

    public AdminProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                               CatalogImageStorage imageStorage) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.imageStorage = imageStorage;
    }

    public List<AdminProductDto> list() {
        return productRepository.findAllByOrderBySortOrderAscIdAsc().stream().map(AdminProductDto::from).toList();
    }

    public AdminProductDto get(Long id) {
        return AdminProductDto.from(find(id));
    }

    @Transactional
    public AdminProductDto create(AdminProductRequest req, List<MultipartFile> images) {
        imageStorage.validate(images);
        Product product = new Product(category(req.categoryCode()), blankToNull(req.code()), req.name().trim(),
                blankToNull(req.subtitle()), blankToNull(req.summary()), req.price(), req.best(), req.sortOrder());
        product.describe(TextHtml.toHtml(req.detailText()), blankToNull(req.legacyUrl()));

        List<String> urls = imageStorage.store("products", images);
        try {
            urls.forEach(product::addImage);
            return AdminProductDto.from(productRepository.save(product));
        } catch (RuntimeException e) {
            urls.forEach(imageStorage::deleteQuietly);
            throw e;
        }
    }

    @Transactional
    public AdminProductDto update(Long id, AdminProductRequest req) {
        Product product = find(id);
        product.update(category(req.categoryCode()), blankToNull(req.code()), req.name().trim(),
                blankToNull(req.subtitle()), blankToNull(req.summary()), req.price(), req.best(), req.sortOrder());
        product.describe(TextHtml.toHtml(req.detailText()), blankToNull(req.legacyUrl()));
        return AdminProductDto.from(product);
    }

    @Transactional
    public AdminProductDto changeVisible(Long id, boolean visible) {
        Product product = find(id);
        product.changeVisible(visible);
        return AdminProductDto.from(product);
    }

    @Transactional
    public AdminProductDto addImages(Long id, List<MultipartFile> images) {
        imageStorage.validate(images);
        Product product = find(id);
        List<String> urls = imageStorage.store("products", images);
        try {
            urls.forEach(product::addImage);
            productRepository.flush();
            return AdminProductDto.from(product);
        } catch (RuntimeException e) {
            urls.forEach(imageStorage::deleteQuietly);
            throw e;
        }
    }

    @Transactional
    public AdminProductDto removeImage(Long id, Long imageId) {
        Product product = find(id);
        String url = product.removeImage(imageId);
        productRepository.flush();
        imageStorage.deleteQuietly(url); // DB 반영 후 파일 삭제
        return AdminProductDto.from(product);
    }

    @Transactional
    public AdminProductDto makeMainImage(Long id, Long imageId) {
        Product product = find(id);
        product.makeMainImage(imageId);
        return AdminProductDto.from(product);
    }

    private Product find(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new NotFoundException("상품이 없습니다"));
    }

    private Category category(String code) {
        return categoryRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("카테고리가 없습니다: " + code));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}

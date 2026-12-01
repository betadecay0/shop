package com.coffeejjang.product;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.coffeejjang.product.dto.AdminProductDto;
import com.coffeejjang.product.dto.AdminProductRequest;

import jakarta.validation.Valid;

/** 관리자 상품 관리 (/api/admin/** 는 ADMIN 만) */
@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    public record VisibleRequest(boolean visible) {}

    private final AdminProductService service;

    public AdminProductController(AdminProductService service) {
        this.service = service;
    }

    /** 전체 (숨긴 상품 포함) */
    @GetMapping
    public List<AdminProductDto> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public AdminProductDto get(@PathVariable Long id) {
        return service.get(id);
    }

    /** 등록: multipart (data = JSON, images = 이미지 0~10개, 첫 번째가 대표) */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AdminProductDto create(@Valid @RequestPart("data") AdminProductRequest req,
                                  @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        return service.create(req, images);
    }

    @PutMapping("/{id}")
    public AdminProductDto update(@PathVariable Long id, @Valid @RequestBody AdminProductRequest req) {
        return service.update(id, req);
    }

    /** 숨김/노출 (삭제 대신) */
    @PatchMapping("/{id}/visible")
    public AdminProductDto visible(@PathVariable Long id, @RequestBody VisibleRequest req) {
        return service.changeVisible(id, req.visible());
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AdminProductDto addImages(@PathVariable Long id, @RequestPart("images") List<MultipartFile> images) {
        return service.addImages(id, images);
    }

    @DeleteMapping("/{id}/images/{imageId}")
    public AdminProductDto removeImage(@PathVariable Long id, @PathVariable Long imageId) {
        return service.removeImage(id, imageId);
    }

    @PatchMapping("/{id}/images/{imageId}/main")
    public AdminProductDto makeMain(@PathVariable Long id, @PathVariable Long imageId) {
        return service.makeMainImage(id, imageId);
    }
}

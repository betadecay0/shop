package com.coffeejjang.banner;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.coffeejjang.global.exception.NotFoundException;
import com.coffeejjang.global.file.CatalogImageStorage;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 홈 메인 배너. 규칙이 단순해서 서비스 없이 컨트롤러에서 바로 처리한다 (설계 결정 ⑱).
 * /api/admin/** 는 SecurityConfig 가 관리자만 통과시킨다.
 */
@RestController
public class BannerController {

    /** 손님 화면용 */
    public record BannerDto(Long id, String imageUrl, String linkUrl, String altText) {
        static BannerDto from(Banner b) {
            return new BannerDto(b.getId(), b.getImageUrl(), b.getLinkUrl(), b.getAltText());
        }
    }

    public record AdminBannerDto(Long id, String imageUrl, String linkUrl, String altText,
                                 boolean visible, int sortOrder) {
        static AdminBannerDto from(Banner b) {
            return new AdminBannerDto(b.getId(), b.getImageUrl(), b.getLinkUrl(), b.getAltText(),
                    b.isVisible(), b.getSortOrder());
        }
    }

    /** 링크는 사이트 안 주소(/rental)나 http(s) 주소만. javascript: 같은 주소를 막는다 */
    public record BannerRequest(
            @Size(max = 255) @Pattern(regexp = "(/|https?://).*", message = "링크는 / 또는 http 로 시작해야 합니다") String linkUrl,
            @NotBlank(message = "사진 설명을 입력하세요") @Size(max = 100) String altText,
            boolean visible,
            int sortOrder) {}

    private final BannerRepository bannerRepository;
    private final CatalogImageStorage imageStorage;

    public BannerController(BannerRepository bannerRepository, CatalogImageStorage imageStorage) {
        this.bannerRepository = bannerRepository;
        this.imageStorage = imageStorage;
    }

    /** 홈에 보일 배너 (순서대로) */
    @GetMapping("/api/banners")
    public List<BannerDto> banners() {
        return bannerRepository.findByVisibleTrueOrderBySortOrderAscIdAsc().stream().map(BannerDto::from).toList();
    }

    /** 전체 (숨긴 배너 포함) */
    @GetMapping("/api/admin/banners")
    public List<AdminBannerDto> adminList() {
        return bannerRepository.findAllByOrderBySortOrderAscIdAsc().stream().map(AdminBannerDto::from).toList();
    }

    /** 등록: multipart (data = JSON, image = 사진 1장 필수) */
    @PostMapping(value = "/api/admin/banners", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AdminBannerDto create(@Valid @RequestPart("data") BannerRequest req,
                                 @RequestPart(value = "image", required = false) MultipartFile image) {
        if (image == null || image.isEmpty()) throw new IllegalArgumentException("배너 사진을 선택하세요");
        imageStorage.validate(List.of(image));
        String url = imageStorage.store("banners", List.of(image)).get(0);
        try {
            return AdminBannerDto.from(bannerRepository.save(
                    new Banner(url, req.linkUrl(), req.altText().trim(), req.visible(), req.sortOrder())));
        } catch (RuntimeException e) {
            imageStorage.deleteQuietly(url); // DB 저장이 실패하면 올린 파일도 정리
            throw e;
        }
    }

    /** 링크·설명·노출·순서 수정 (사진을 바꾸려면 새 배너를 올리고 이전 것을 숨긴다) */
    @PutMapping("/api/admin/banners/{id}")
    @Transactional
    public AdminBannerDto update(@PathVariable Long id, @Valid @RequestBody BannerRequest req) {
        Banner banner = bannerRepository.findById(id).orElseThrow(() -> new NotFoundException("배너가 없습니다"));
        banner.update(req.linkUrl(), req.altText().trim(), req.visible(), req.sortOrder());
        return AdminBannerDto.from(banner);
    }
}

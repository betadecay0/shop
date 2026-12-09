package com.coffeejjang.machine;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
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

import com.coffeejjang.global.exception.NotFoundException;
import com.coffeejjang.global.file.CatalogImageStorage;
import com.coffeejjang.global.util.TextHtml;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 관리자 임대 머신 관리. 필드가 적어서 서비스 없이 컨트롤러에서 트랜잭션 처리.
 * 삭제 대신 숨김 (설계 결정 ⑮), 대표 이미지는 1장 (교체 방식).
 * 특징 문구는 한 줄에 하나씩 텍스트로 받아 이스케이프한 목록 HTML 로 저장, 상세보기 사진은 여러 장 (추가/삭제).
 */
@RestController
@RequestMapping("/api/admin/machines")
@Transactional(readOnly = true)
public class AdminMachineController {

    public record MachineRequest(@NotBlank(message = "모델명을 입력하세요") @Size(max = 100) String name,
                                 @Size(max = 255) String summary,
                                 @Size(max = 5000) String detailText,
                                 int sortOrder) {}

    public record VisibleRequest(boolean visible) {}

    public record AdminMachineDto(Long id, String name, String summary, String imageUrl, boolean visible,
                                  int sortOrder, String detailText, List<String> detailImages) {
        static AdminMachineDto from(Machine m) {
            return new AdminMachineDto(m.getId(), m.getName(), m.getSummary(), m.getImageUrl(), m.isVisible(),
                    m.getSortOrder(), TextHtml.toText(m.getDetailHtml()), List.copyOf(m.getDetailImages()));
        }
    }

    private final MachineRepository machineRepository;
    private final CatalogImageStorage imageStorage;

    public AdminMachineController(MachineRepository machineRepository, CatalogImageStorage imageStorage) {
        this.machineRepository = machineRepository;
        this.imageStorage = imageStorage;
    }

    /** 전체 (숨긴 머신 포함) */
    @GetMapping
    public List<AdminMachineDto> list() {
        return machineRepository.findAllByOrderBySortOrderAscIdAsc().stream().map(AdminMachineDto::from).toList();
    }

    @GetMapping("/{id}")
    public AdminMachineDto get(@PathVariable Long id) {
        return AdminMachineDto.from(find(id));
    }

    /** 등록: multipart (data = JSON, image = 이미지 1장 선택) */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AdminMachineDto create(@Valid @RequestPart("data") MachineRequest req,
                                  @RequestPart(value = "image", required = false) MultipartFile image) {
        String url = storeOne(image);
        try {
            Machine machine = new Machine(req.name().trim(), req.summary(), url, true, req.sortOrder());
            machine.update(machine.getName(), req.summary(), TextHtml.toListHtml(req.detailText()), req.sortOrder());
            return AdminMachineDto.from(machineRepository.save(machine));
        } catch (RuntimeException e) {
            imageStorage.deleteQuietly(url);
            throw e;
        }
    }

    @PutMapping("/{id}")
    @Transactional
    public AdminMachineDto update(@PathVariable Long id, @Valid @RequestBody MachineRequest req) {
        Machine m = find(id);
        m.update(req.name().trim(), req.summary(), TextHtml.toListHtml(req.detailText()), req.sortOrder());
        return AdminMachineDto.from(m);
    }

    @PatchMapping("/{id}/visible")
    @Transactional
    public AdminMachineDto visible(@PathVariable Long id, @RequestBody VisibleRequest req) {
        Machine m = find(id);
        m.changeVisible(req.visible());
        return AdminMachineDto.from(m);
    }

    /** 이미지 교체 (이전에 관리자가 올린 파일은 삭제) */
    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public AdminMachineDto replaceImage(@PathVariable Long id, @RequestPart("image") MultipartFile image) {
        Machine m = find(id);
        String url = storeOne(image);
        String old = m.replaceImage(url);
        machineRepository.flush();
        imageStorage.deleteQuietly(old);
        return AdminMachineDto.from(m);
    }

    /** 상세보기 사진 추가: multipart (images = 여러 장) */
    @PostMapping(value = "/{id}/detail-images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public AdminMachineDto addDetailImages(@PathVariable Long id, @RequestPart("images") List<MultipartFile> images) {
        Machine m = find(id);
        imageStorage.validate(images);
        List<String> urls = imageStorage.store("machines", images);
        try {
            m.addDetailImages(urls);
            machineRepository.flush();
        } catch (RuntimeException e) {
            urls.forEach(imageStorage::deleteQuietly);
            throw e;
        }
        return AdminMachineDto.from(m);
    }

    /** 상세보기 사진 삭제 (순서 번호, 0부터). 관리자가 올린 파일이면 파일도 지운다 */
    @DeleteMapping("/{id}/detail-images/{index}")
    @Transactional
    public AdminMachineDto removeDetailImage(@PathVariable Long id, @PathVariable int index) {
        Machine m = find(id);
        String removed = m.removeDetailImage(index);
        machineRepository.flush();
        imageStorage.deleteQuietly(removed);
        return AdminMachineDto.from(m);
    }

    private String storeOne(MultipartFile image) {
        if (image == null || image.isEmpty()) return null;
        imageStorage.validate(List.of(image));
        return imageStorage.store("machines", List.of(image)).get(0);
    }

    private Machine find(Long id) {
        return machineRepository.findById(id).orElseThrow(() -> new NotFoundException("머신이 없습니다"));
    }
}

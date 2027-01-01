package com.coffeejjang.global.file;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * 관리자가 올리는 상품·머신·배너 이미지 저장 (설계 결정 ⑭: 서버 디스크).
 * - uploads/catalog/{products|machines|banners}/UUID.확장자 로 저장
 * - 공개 이미지라 /api/files/catalog/** 로 누구나 볼 수 있게 내려준다 (WebConfig)
 * - 비공개인 문의 첨부(InquiryFileStorage)와 폴더·접근 방식을 분리
 */
@Component
public class CatalogImageStorage {

    public static final String URL_PREFIX = "/api/files/catalog/";
    public static final int MAX_FILES = 10;
    public static final long MAX_SIZE = 10 * 1024 * 1024; // 10MB
    private static final Set<String> ALLOWED = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final Path root;

    public CatalogImageStorage(@Value("${app.upload-dir:uploads}") String uploadDir) throws IOException {
        this.root = Path.of(uploadDir, "catalog").toAbsolutePath().normalize();
        Files.createDirectories(root.resolve("products"));
        Files.createDirectories(root.resolve("machines"));
        Files.createDirectories(root.resolve("banners"));
    }

    public Path root() {
        return root;
    }

    public void validate(List<MultipartFile> files) {
        List<MultipartFile> real = nonEmpty(files);
        if (real.size() > MAX_FILES) {
            throw new IllegalArgumentException("이미지는 한 번에 최대 " + MAX_FILES + "개까지 올릴 수 있습니다");
        }
        for (MultipartFile f : real) {
            if (f.getSize() > MAX_SIZE) {
                throw new IllegalArgumentException("이미지는 10MB 이하만 올릴 수 있습니다: " + f.getOriginalFilename());
            }
            if (!ALLOWED.contains(extension(f.getOriginalFilename()))) {
                throw new IllegalArgumentException("이미지(jpg, png, gif, webp)만 올릴 수 있습니다: " + f.getOriginalFilename());
            }
        }
    }

    /** 저장하고 화면에서 쓸 URL 목록을 돌려준다. folder = products | machines | banners */
    public List<String> store(String folder, List<MultipartFile> files) {
        return nonEmpty(files).stream().map(f -> store(folder, f)).toList();
    }

    private String store(String folder, MultipartFile f) {
        String name = UUID.randomUUID() + "." + extension(f.getOriginalFilename());
        try (InputStream in = f.getInputStream()) {
            Files.copy(in, root.resolve(folder).resolve(name), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("이미지 저장에 실패했습니다", e);
        }
        return URL_PREFIX + folder + "/" + name;
    }

    /**
     * 우리가 저장한 이미지(URL_PREFIX 로 시작)만 파일을 지운다.
     * 초기 데이터 이미지(/images/...)는 프론트 정적 파일이라 건드리지 않는다.
     */
    public void deleteQuietly(String url) {
        if (url == null || !url.startsWith(URL_PREFIX)) return;
        Path path = root.resolve(url.substring(URL_PREFIX.length())).normalize();
        if (!path.startsWith(root)) return;
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // 정리 실패는 무시 (고아 파일은 나중에 일괄 정리)
        }
    }

    private static List<MultipartFile> nonEmpty(List<MultipartFile> files) {
        return files == null ? List.of() : files.stream().filter(f -> f != null && !f.isEmpty()).toList();
    }

    private static String extension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}

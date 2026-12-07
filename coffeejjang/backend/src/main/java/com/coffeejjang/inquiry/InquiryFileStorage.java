package com.coffeejjang.inquiry;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.coffeejjang.global.exception.NotFoundException;

/**
 * 문의 첨부파일을 서버 디스크에 저장한다. DB 에는 경로가 아니라 저장 파일명만 남긴다.
 * - 저장 파일명은 UUID (원래 이름으로 저장하면 덮어쓰기·경로 조작(../) 위험)
 * - 허용 확장자만 받고, Content-Type 은 손님이 보낸 값이 아니라 확장자로 정한다
 */
@Component
public class InquiryFileStorage {

    public static final int MAX_FILES = 5;
    public static final long MAX_SIZE = 10 * 1024 * 1024; // 10MB

    private static final Map<String, String> ALLOWED = Map.of(
            "jpg", "image/jpeg", "jpeg", "image/jpeg", "png", "image/png",
            "gif", "image/gif", "webp", "image/webp", "pdf", "application/pdf");

    private final Path dir;

    public InquiryFileStorage(@Value("${app.upload-dir:uploads}") String uploadDir) throws IOException {
        this.dir = Path.of(uploadDir, "inquiry").toAbsolutePath().normalize();
        Files.createDirectories(dir);
    }

    /** 업로드 전 검사 (개수/크기/확장자). 하나라도 문제면 아무것도 저장하지 않는다. */
    public void validate(List<MultipartFile> files) {
        List<MultipartFile> real = nonEmpty(files);
        if (real.size() > MAX_FILES) {
            throw new IllegalArgumentException("첨부파일은 최대 " + MAX_FILES + "개까지 올릴 수 있습니다");
        }
        for (MultipartFile f : real) {
            if (f.getSize() > MAX_SIZE) {
                throw new IllegalArgumentException("파일은 10MB 이하만 올릴 수 있습니다: " + f.getOriginalFilename());
            }
            if (!ALLOWED.containsKey(extension(f.getOriginalFilename()))) {
                throw new IllegalArgumentException("이미지(jpg, png, gif, webp)와 PDF만 올릴 수 있습니다: "
                        + f.getOriginalFilename());
            }
        }
    }

    public List<StoredFile> store(List<MultipartFile> files) {
        return nonEmpty(files).stream().map(this::store).toList();
    }

    private StoredFile store(MultipartFile f) {
        String ext = extension(f.getOriginalFilename());
        String storedName = UUID.randomUUID() + "." + ext;
        try (InputStream in = f.getInputStream()) {
            Files.copy(in, dir.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("파일 저장에 실패했습니다", e);
        }
        String originalName = Path.of(f.getOriginalFilename()).getFileName().toString();
        return new StoredFile(originalName, storedName, ALLOWED.get(ext), f.getSize());
    }

    public Resource load(String storedName) {
        Path path = dir.resolve(storedName).normalize();
        if (!path.startsWith(dir) || !Files.exists(path)) {
            throw new NotFoundException("파일이 없습니다");
        }
        return new FileSystemResource(path);
    }

    /** DB 저장 실패 시 이미 디스크에 쓴 파일 정리 */
    public void deleteQuietly(List<StoredFile> files) {
        for (StoredFile f : files) {
            try {
                Files.deleteIfExists(dir.resolve(f.storedName()));
            } catch (IOException ignored) {
                // 정리 실패는 무시 (고아 파일은 나중에 일괄 정리)
            }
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

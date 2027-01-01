package com.coffeejjang.banner;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import jakarta.servlet.Filter;

/** 홈 배너: 손님은 보이는 것만, 관리자는 등록·수정 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BannerApiTest {

    @Autowired WebApplicationContext context;
    @Autowired Filter springSecurityFilterChain;
    @Autowired BannerRepository repository;
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void 손님에게는_숨긴_배너를_빼고_순서대로_준다() throws Exception {
        repository.save(new Banner("/first.jpg", null, "맨 앞", true, 0));
        repository.save(new Banner("/hidden.jpg", null, "숨김", false, 0));

        mvc.perform(get("/api/banners"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3)) // 기존 배너 2장 + 맨 앞
                .andExpect(jsonPath("$[0].imageUrl").value("/first.jpg"))
                .andExpect(jsonPath("$[1].imageUrl").value("/images/banner/main01.jpg"))
                .andExpect(jsonPath("$[*].imageUrl").value(not(hasItem("/hidden.jpg"))));
    }

    @Test
    void 사진과_함께_등록한다() throws Exception {
        mvc.perform(multipart("/api/admin/banners").file(data("/rental")).file(image("a.jpg")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imageUrl").value(startsWith("/api/files/catalog/banners/")))
                .andExpect(jsonPath("$.altText").value("새 배너"));
    }

    @Test
    void 사진이_없거나_사진이_아니면_거절한다() throws Exception {
        mvc.perform(multipart("/api/admin/banners").file(data("/rental"))).andExpect(status().isBadRequest());
        mvc.perform(multipart("/api/admin/banners").file(data("/rental")).file(image("a.html")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 위험한_링크는_거절한다() throws Exception {
        mvc.perform(multipart("/api/admin/banners").file(data("javascript:alert(1)")).file(image("a.jpg")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("링크는 / 또는 http 로 시작해야 합니다"));
    }

    @Test
    void 숨기면_손님_목록에서_빠진다() throws Exception {
        Banner banner = repository.save(new Banner("/x.jpg", "/rental", "설명", true, 9));

        mvc.perform(put("/api/admin/banners/" + banner.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"altText\":\"바꾼 설명\",\"visible\":false,\"sortOrder\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.altText").value("바꾼 설명"));
        mvc.perform(get("/api/banners")).andExpect(jsonPath("$[*].imageUrl").value(not(hasItem("/x.jpg"))));
    }

    @Test
    void 로그인하지_않으면_관리자_주소는_막힌다() throws Exception {
        MockMvc secured = MockMvcBuilders.webAppContextSetup(context).addFilters(springSecurityFilterChain).build();
        secured.perform(get("/api/admin/banners")).andExpect(status().isUnauthorized());
        secured.perform(get("/api/banners")).andExpect(status().isOk());
    }

    private static MockMultipartFile data(String link) {
        String json = "{\"linkUrl\":\"" + link + "\",\"altText\":\"새 배너\",\"visible\":true,\"sortOrder\":3}";
        return new MockMultipartFile("data", "", "application/json", json.getBytes(StandardCharsets.UTF_8));
    }

    private static MockMultipartFile image(String name) {
        return new MockMultipartFile("image", name, "image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1});
    }
}

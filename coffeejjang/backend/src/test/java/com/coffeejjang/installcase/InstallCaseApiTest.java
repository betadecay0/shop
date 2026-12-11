package com.coffeejjang.installcase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

/** 설치사례: 기존 사이트 글 90건이 들어가고, 최신순 20건씩 첫 사진과 함께 나온다 */
@SpringBootTest
@ActiveProfiles("test")
class InstallCaseApiTest {

    @Autowired InstallCaseController controller;

    @Test
    void 목록은_최신순_20건씩_첫_사진을_담는다() {
        var first = controller.list(0);

        assertThat(first.totalElements()).isEqualTo(90);
        assertThat(first.totalPages()).isEqualTo(5);
        assertThat(first.content()).hasSize(20);
        assertThat(first.content().get(0).title()).isEqualTo("어수정부대찌개 대전가오점 설치사례");
        assertThat(first.content().get(0).thumbnail()).isEqualTo("/images/cases/c309-1.jpg");
        assertThat(controller.list(4).content()).hasSize(10);
    }

    @Test
    void 상세는_사진을_담고_없는_글은_404() {
        Long id = controller.list(0).content().get(0).id();

        assertThat(controller.detail(id).images()).containsExactly("/images/cases/c309-1.jpg");
        assertThatThrownBy(() -> controller.detail(999_999L)).isInstanceOf(ResponseStatusException.class);
    }
}

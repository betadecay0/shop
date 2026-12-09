package com.coffeejjang;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.coffeejjang.home.HomeController;
import com.coffeejjang.home.HomeDto;
import com.coffeejjang.machine.MachineController;
import com.coffeejjang.machine.dto.MachineDto;

/**
 * 손님 화면 API 가 실제 요청처럼 트랜잭션 밖에서 불려도 지연 로딩 오류 없이 응답하는지.
 * (머신 상세 이미지를 추가하고 /api/home 이 500 이 난 적이 있음 → 배포 헬스체크 실패)
 */
@SpringBootTest
@ActiveProfiles("test")
class PublicApiTest {

    @Autowired HomeController homeController;
    @Autowired MachineController machineController;

    @Test
    void 홈_API는_머신_상세이미지까지_담아서_응답한다() {
        HomeDto home = homeController.home();

        assertThat(home.machines()).isNotEmpty();
        assertThat(home.machines().get(0).detailImages()).isNotEmpty();
    }

    @Test
    void 머신_목록은_설명과_상세이미지를_담는다() {
        MachineDto first = machineController.machines().get(0);

        assertThat(first.detailHtml()).contains("<li>");
        assertThat(first.detailImages()).containsExactly("/images/machines/detail/m01-1.jpg");
    }
}

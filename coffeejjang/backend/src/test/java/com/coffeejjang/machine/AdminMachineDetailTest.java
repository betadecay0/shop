package com.coffeejjang.machine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;

import com.coffeejjang.machine.AdminMachineController.AdminMachineDto;
import com.coffeejjang.machine.AdminMachineController.MachineRequest;

/** 관리자: 머신 특징 문구 수정, 상세보기 사진 추가·삭제 */
@SpringBootTest
@ActiveProfiles("test")
class AdminMachineDetailTest {

    @Autowired AdminMachineController controller;
    @Autowired MachineRepository machineRepository;

    @Test
    void 특징은_한줄씩_목록으로_저장되고_특수문자는_이스케이프된다() {
        AdminMachineDto created = controller.create(
                new MachineRequest("테스트머신", null, "자동 세척\n\n<b>굵게</b>", 99), null);

        assertThat(created.detailText()).isEqualTo("자동 세척\n<b>굵게</b>");
        assertThat(machineRepository.findById(created.id()).orElseThrow().getDetailHtml()).isEqualTo("<ul><li>자동 세척</li><li>&lt;b&gt;굵게&lt;/b&gt;</li></ul>");
    }

    @Test
    void 상세보기_사진을_추가하고_지울_수_있다() {
        AdminMachineDto m = controller.create(new MachineRequest("사진머신", null, null, 98), null);
        var jpg = new MockMultipartFile("images", "a.jpg", "image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1});
        var png = new MockMultipartFile("images", "b.png", "image/png",
                new byte[] {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10});

        AdminMachineDto added = controller.addDetailImages(m.id(), List.of(jpg, png));
        assertThat(added.detailImages()).hasSize(2);

        AdminMachineDto removed = controller.removeDetailImage(m.id(), 0);
        assertThat(removed.detailImages()).containsExactly(added.detailImages().get(1));
    }

}

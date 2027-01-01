package com.coffeejjang;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import jakarta.persistence.Column;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Lob;

/**
 * 긴 글(@Lob) 칸에 @Column 을 붙이면서 length 를 빼면 MySQL 에서 255바이트 칸이 된다.
 * 테스트 DB(H2)에서는 이 문제가 드러나지 않아서 설정 자체를 검사한다. (문의 댓글이 85자를 넘으면 저장 실패했던 버그)
 */
@SpringBootTest
@ActiveProfiles("test")
class LongTextColumnTest {

    @Autowired EntityManagerFactory emf;

    @Test
    void 긴_글_칸은_기본길이_255로_만들지_않는다() {
        for (var entity : emf.getMetamodel().getEntities()) {
            for (Field field : entity.getJavaType().getDeclaredFields()) {
                Column column = field.getAnnotation(Column.class);
                if (!field.isAnnotationPresent(Lob.class) || column == null) continue;
                assertThat(column.length()).as("%s.%s 의 length", entity.getName(), field.getName()).isGreaterThan(5000);
            }
        }
    }
}

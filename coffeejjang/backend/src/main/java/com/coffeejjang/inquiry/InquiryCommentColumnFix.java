package com.coffeejjang.inquiry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 이미 만들어진 DB 의 댓글 본문 칸을 넓힌다 (tinytext 255바이트 → longtext).
 * ddl-auto=update 는 기존 칸의 타입을 바꾸지 않아서 직접 바꾼다. 이미 넓으면 아무것도 하지 않는다.
 * 로컬·운영 DB 에 모두 적용된 뒤에는 지워도 된다.
 */
@Component
class InquiryCommentColumnFix implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(InquiryCommentColumnFix.class);

    private final JdbcTemplate jdbc;

    InquiryCommentColumnFix(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        Integer narrow = jdbc.queryForObject("""
                select count(*) from information_schema.columns
                where table_schema = database() and table_name = 'inquiry_comment'
                  and column_name = 'content' and data_type = 'tinytext'""", Integer.class);
        if (narrow == null || narrow == 0) return;
        jdbc.execute("alter table inquiry_comment modify content longtext not null");
        log.info("댓글 본문 칸을 longtext 로 넓혔습니다");
    }
}

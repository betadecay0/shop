package com.coffeejjang.global.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.coffeejjang.member.Member;
import com.coffeejjang.member.MemberRepository;
import com.coffeejjang.member.Role;

/**
 * 첫 관리자 계정을 환경변수(.env 의 ADMIN_ID / ADMIN_PASSWORD)로 만든다. (설계 결정 ⑫)
 * 이미 같은 아이디가 있으면 아무것도 하지 않는다 → 비밀번호가 코드·Git 에 남지 않음.
 */
@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountInitializer.class);

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final String loginId;
    private final String password;

    public AdminAccountInitializer(MemberRepository memberRepository, PasswordEncoder passwordEncoder,
                                   @Value("${app.admin.login-id:}") String loginId,
                                   @Value("${app.admin.password:}") String password) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.loginId = loginId;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (loginId.isBlank() || password.isBlank()) {
            log.warn("ADMIN_ID / ADMIN_PASSWORD 가 없어서 관리자 계정을 만들지 않았습니다.");
            return;
        }
        if (memberRepository.existsByLoginId(loginId)) {
            return;
        }
        if (password.length() < 8) {
            throw new IllegalStateException("ADMIN_PASSWORD 는 8자 이상이어야 합니다");
        }
        memberRepository.save(new Member(loginId, passwordEncoder.encode(password), "관리자", null, null, Role.ADMIN));
        log.info("관리자 계정을 만들었습니다: {}", loginId);
    }
}

package com.coffeejjang.global;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * XSRF-TOKEN 쿠키만 받아가는 용도. 프론트가 첫 POST 전에 쿠키가 없으면 한 번 호출한다.
 * (쿠키는 SecurityConfig 의 CsrfCookieFilter 가 모든 응답에 실어 보낸다)
 */
@RestController
public class CsrfController {

    @GetMapping("/api/csrf")
    public ResponseEntity<Void> csrf() {
        return ResponseEntity.noContent().build();
    }
}

package com.coffeejjang.global.config;

import java.util.concurrent.TimeUnit;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.coffeejjang.global.file.CatalogImageStorage;

/**
 * 관리자가 올린 상품·머신 이미지를 /api/files/catalog/** 로 공개.
 * (/api 아래에 둬서 nginx·Vite 프록시 설정을 바꾸지 않아도 된다)
 * 파일명이 UUID 라 내용이 바뀌지 않으므로 브라우저 캐시를 길게 준다.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final CatalogImageStorage catalogImageStorage;

    public WebConfig(CatalogImageStorage catalogImageStorage) {
        this.catalogImageStorage = catalogImageStorage;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(CatalogImageStorage.URL_PREFIX + "**")
                .addResourceLocations(catalogImageStorage.root().toUri().toString())
                .setCacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic());
    }
}

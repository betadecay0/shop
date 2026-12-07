package com.coffeejjang.inquiry;

/** 디스크에 저장된 파일 정보 (FileStorage 가 만들어 준다) */
public record StoredFile(String originalName, String storedName, String contentType, long size) {
}

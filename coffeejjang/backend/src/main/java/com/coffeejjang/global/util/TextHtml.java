package com.coffeejjang.global.util;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.web.util.HtmlUtils;

/**
 * 상세설명: 관리자는 일반 텍스트로 입력하고, 서버가 이스케이프한 HTML 로 바꿔 저장한다.
 * → 화면에서 HTML 로 보여줘도 스크립트가 끼어들 수 없음 (XSS 방지)
 */
public final class TextHtml {

    private TextHtml() {}

    /** 줄마다 <p> 로 감싸고 특수문자는 이스케이프 */
    public static String toHtml(String text) {
        if (text == null || text.isBlank()) return null;
        return Arrays.stream(text.split("\\R"))
                .map(String::strip)
                .filter(l -> !l.isEmpty())
                .map(l -> "<p>" + HtmlUtils.htmlEscape(l) + "</p>")
                .collect(Collectors.joining());
    }

    /** 줄마다 <li> 로 감싼 목록 (머신 특징처럼 항목 나열용). 특수문자는 이스케이프 */
    public static String toListHtml(String text) {
        if (text == null || text.isBlank()) return null;
        String items = Arrays.stream(text.split("\\R"))
                .map(String::strip)
                .filter(l -> !l.isEmpty())
                .map(l -> "<li>" + HtmlUtils.htmlEscape(l) + "</li>")
                .collect(Collectors.joining());
        return items.isEmpty() ? null : "<ul>" + items + "</ul>";
    }

    /** 수정 화면용: 저장된 HTML 을 다시 줄 단위 텍스트로 */
    public static String toText(String html) {
        if (html == null) return "";
        String withBreaks = html.replaceAll("(?i)</(p|li|div)>|<br\\s*/?>", "\n");
        String noTags = withBreaks.replaceAll("<[^>]+>", "");
        return Arrays.stream(HtmlUtils.htmlUnescape(noTags).split("\n"))
                .map(String::strip)
                .filter(l -> !l.isEmpty())
                .collect(Collectors.joining("\n"));
    }
}

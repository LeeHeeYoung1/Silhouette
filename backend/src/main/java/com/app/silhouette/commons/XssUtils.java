package com.app.silhouette.commons;

import java.util.regex.Pattern;
import org.springframework.web.util.HtmlUtils;

/**
 * XSS (Cross-Site Scripting) 방어 유틸리티
 * - 악성 스크립트 태그 및 이벤트 핸들러, 의사 프로토콜 제거
 * - 특수문자 HTML Entity 이스케이프 (<, >, ", ', &)
 */
public final class XssUtils {

    private XssUtils() {}

    // 악의적인 태그 패턴 (대소문자 무시, 공백 및 줄바꿈 허용)
    private static final Pattern SCRIPT_TAG = Pattern.compile("(?i)<script[\\s\\S]*?>[\\s\\S]*?<\\/script>");
    private static final Pattern SCRIPT_OPEN = Pattern.compile("(?i)<script[\\s\\S]*?>");
    private static final Pattern SCRIPT_CLOSE = Pattern.compile("(?i)<\\/script[\\s\\S]*?>");
    private static final Pattern IFRAME_TAG = Pattern.compile("(?i)<iframe[\\s\\S]*?>[\\s\\S]*?<\\/iframe>");
    private static final Pattern IFRAME_OPEN = Pattern.compile("(?i)<iframe[\\s\\S]*?>");
    private static final Pattern OBJECT_TAG = Pattern.compile("(?i)<object[\\s\\S]*?>[\\s\\S]*?<\\/object>");
    private static final Pattern EMBED_TAG = Pattern.compile("(?i)<embed[\\s\\S]*?>[\\s\\S]*?<\\/embed>");
    private static final Pattern STYLE_TAG = Pattern.compile("(?i)<style[\\s\\S]*?>[\\s\\S]*?<\\/style>");
    private static final Pattern LINK_TAG = Pattern.compile("(?i)<link[\\s\\S]*?>");
    private static final Pattern META_TAG = Pattern.compile("(?i)<meta[\\s\\S]*?>");

    // 악성 프로토콜 및 이벤트 핸들러 패턴
    private static final Pattern JAVASCRIPT_PROTOCOL = Pattern.compile("(?i)javascript\\s*:");
    private static final Pattern VBSCRIPT_PROTOCOL = Pattern.compile("(?i)vbscript\\s*:");
    private static final Pattern DATA_HTML_PROTOCOL = Pattern.compile("(?i)data\\s*:\\s*text\\/html");
    private static final Pattern ON_EVENT_HANDLER = Pattern.compile("(?i)\\bon[a-zA-Z]+\\s*=");

    /**
     * 입력 문자열에 대해 악성 스크립트 패턴을 제거하고 HTML 엔티티로 이스케이프합니다.
     *
     * @param input 원본 문자열
     * @return XSS 방어 처리된 안전한 문자열
     */
    public static String sanitize(String input) {
        if (input == null || input.isBlank()) {
            return input;
        }

        // 1. Null 바이트 제거 (보안 우회 방지)
        String cleaned = input.replace("\0", "");

        // 2. 위험 태그 1차 제거
        cleaned = SCRIPT_TAG.matcher(cleaned).replaceAll("");
        cleaned = SCRIPT_OPEN.matcher(cleaned).replaceAll("");
        cleaned = SCRIPT_CLOSE.matcher(cleaned).replaceAll("");
        cleaned = IFRAME_TAG.matcher(cleaned).replaceAll("");
        cleaned = IFRAME_OPEN.matcher(cleaned).replaceAll("");
        cleaned = OBJECT_TAG.matcher(cleaned).replaceAll("");
        cleaned = EMBED_TAG.matcher(cleaned).replaceAll("");
        cleaned = STYLE_TAG.matcher(cleaned).replaceAll("");
        cleaned = LINK_TAG.matcher(cleaned).replaceAll("");
        cleaned = META_TAG.matcher(cleaned).replaceAll("");

        // 3. 위험 프로토콜 및 인라인 이벤트 제거
        cleaned = JAVASCRIPT_PROTOCOL.matcher(cleaned).replaceAll("");
        cleaned = VBSCRIPT_PROTOCOL.matcher(cleaned).replaceAll("");
        cleaned = DATA_HTML_PROTOCOL.matcher(cleaned).replaceAll("");
        cleaned = ON_EVENT_HANDLER.matcher(cleaned).replaceAll("");

        // 4. Spring 표준 HTML Entity Escape (< -> &lt;, > -> &gt;, & -> &amp;, " -> &quot;, ' -> &#39;)
        return HtmlUtils.htmlEscape(cleaned);
    }
}

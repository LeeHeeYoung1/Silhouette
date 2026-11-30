package com.app.silhouette.commons;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class XssUtilsTest {

    @Test
    @DisplayName("일반 한글 및 영문 텍스트는 원본 그대로 유지")
    void testNormalText() {
        String input = "안녕하세요! 오늘 매칭 정말 즐거웠습니다 :)";
        assertEquals(input, XssUtils.sanitize(input));
    }

    @Test
    @DisplayName("null 또는 공백은 그대로 반환")
    void testNullOrBlank() {
        assertNull(XssUtils.sanitize(null));
        assertEquals("", XssUtils.sanitize(""));
        assertEquals("   ", XssUtils.sanitize("   "));
    }

    @Test
    @DisplayName("기본 script 태그 완전 제거 및 무력화")
    void testScriptTagRemoval() {
        String input = "댓글입니다. <script>alert('XSS')</script>";
        String result = XssUtils.sanitize(input);
        assertFalse(result.contains("<script>"));
        assertFalse(result.contains("alert('XSS')"));
        assertTrue(result.contains("댓글입니다."));
    }

    @Test
    @DisplayName("대소문자 섞인 스크립트 및 닫히지 않은 스크립트 태그 무력화")
    void testMixedCaseScript() {
        String input = "<ScRiPt src='http://attacker.com/evil.js'></sCrIpT>안녕";
        String result = XssUtils.sanitize(input);
        assertFalse(result.contains("evil.js"));
        assertTrue(result.contains("안녕"));
    }

    @Test
    @DisplayName("img onerror 인라인 이벤트 무력화 및 태그 이스케이프")
    void testImageOnError() {
        String input = "<img src=x onerror=alert(1)>";
        String result = XssUtils.sanitize(input);
        assertFalse(result.contains("onerror"));
        assertFalse(result.contains("<img"));
        assertTrue(result.contains("&lt;img"));
    }

    @Test
    @DisplayName("javascript: 가상 프로토콜 제거")
    void testJavascriptProtocol() {
        String input = "<a href=\"javascript:alert(1)\">클릭</a>";
        String result = XssUtils.sanitize(input);
        assertFalse(result.contains("javascript:"));
    }

    @Test
    @DisplayName("iframe, object, embed 태그 제거")
    void testDangerousTags() {
        String input = "<iframe src='http://evil.com'></iframe>테스트";
        String result = XssUtils.sanitize(input);
        assertFalse(result.contains("iframe"));
        assertFalse(result.contains("evil.com"));
        assertTrue(result.contains("테스트"));
    }

    @Test
    @DisplayName("HTML 특수문자(<, >, \", ')가 Entity로 안전하게 이스케이프됨")
    void testHtmlEntityEscape() {
        String input = "1 < 2 && 3 > 2 & \"hello\" 'world'";
        String result = XssUtils.sanitize(input);
        assertTrue(result.contains("&lt;"));
        assertTrue(result.contains("&gt;"));
        assertTrue(result.contains("&amp;&amp;"));
        assertTrue(result.contains("&quot;"));
        assertTrue(result.contains("&#39;"));
    }
}

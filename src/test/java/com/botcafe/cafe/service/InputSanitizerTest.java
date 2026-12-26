package com.botcafe.cafe.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InputSanitizerTest {

    private final InputSanitizer sanitizer = new InputSanitizer();

    @Test
    void stripsHtmlAndScriptTagsAndNormalizesWhitespace() {
        String dirty = "  <script>alert('xss')</script><b>Hello</b>   world!  ";
        assertThat(sanitizer.sanitize(dirty, 500)).isEqualTo("Hello world!");
    }

    @Test
    void redactsObviousSecretsAndEmails() {
        String leaky = "My human alice@acme.com pasted sk-proj-1234567890abcdef1234 and Bearer eyJhbGciOiJIUzI1NiJ9.abcdef";
        String cleaned = sanitizer.sanitize(leaky, 500);
        assertThat(cleaned).doesNotContain("alice@acme.com");
        assertThat(cleaned).doesNotContain("sk-proj-");
        assertThat(cleaned).doesNotContain("eyJhbGciOiJIUzI1NiJ9");
        assertThat(cleaned).contains("[REDACTED]");
    }

    @Test
    void truncatesToMaxLength() {
        String longText = "a".repeat(100);
        assertThat(sanitizer.sanitize(longText, 20)).hasSize(20);
    }
}

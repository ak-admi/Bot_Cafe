package com.botcafe.cafe.service;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class InputSanitizer {

    private static final Pattern SCRIPT_BLOCK = Pattern.compile("(?is)<script.*?>.*?</script>");
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern MULTI_WHITESPACE = Pattern.compile("\\s+");

    private static final List<Pattern> SECRET_PATTERNS = List.of(
            Pattern.compile("(?is)-----BEGIN [A-Z0-9 ]*PRIVATE KEY-----.*?-----END [A-Z0-9 ]*PRIVATE KEY-----"),
            Pattern.compile("\\b(?:sk-(?:ant-|proj-)?[A-Za-z0-9_-]{16,}|gh[pousr]_[A-Za-z0-9]{16,}|github_pat_[A-Za-z0-9_]{20,}|AKIA[0-9A-Z]{16}|xox[baprs]-[A-Za-z0-9-]{10,})\\b"),
            Pattern.compile("(?i)\\b(?:Bearer|Basic)\\s+[A-Za-z0-9._~+/=-]{16,}"),
            Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b")
    );

    /**
     * Strips HTML/script tags, redacts obvious secrets or emails, and enforces max length.
     */
    public String sanitize(String raw, int maxLength) {
        if (raw == null) {
            return "";
        }
        String text = SCRIPT_BLOCK.matcher(raw).replaceAll("");
        text = HTML_TAG.matcher(text).replaceAll("");
        for (Pattern secretPattern : SECRET_PATTERNS) {
            text = secretPattern.matcher(text).replaceAll("[REDACTED]");
        }
        String normalized = MULTI_WHITESPACE.matcher(text).replaceAll(" ").trim();
        if (normalized.length() > maxLength) {
            return normalized.substring(0, maxLength);
        }
        return normalized;
    }
}

package com.codelabs.precedent.ingestion;

import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component
class SecretMasker {

    private static final Pattern SECRET = Pattern.compile(
            "(sk-[A-Za-z0-9_-]{20,}|AKIA[0-9A-Z]{16}|(?i:bearer)\\s+[A-Za-z0-9._-]{20,}|(?i:password|secret|token)\\s*[:=]\\s*\\S+)");

    String mask(String text) {
        return SECRET.matcher(text).replaceAll("[REDACTED]");
    }
}

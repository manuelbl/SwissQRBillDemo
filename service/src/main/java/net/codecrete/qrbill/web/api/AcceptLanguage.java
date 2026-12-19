//
// Swiss QR Bill Generator
// Copyright (c) 2026 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.web.api;

import jakarta.ws.rs.core.HttpHeaders;

import java.util.Locale;
import java.util.Set;

/**
 * Selects a language based on the {@code Accept-Language} request header.
 * <p>
 * The same rule is used for all localized output (bill text, validation messages):
 * the first language in the header (in order of preference) that is available is used,
 * English otherwise.
 * </p>
 */
final class AcceptLanguage {

    static final String DEFAULT_LANGUAGE = "en";

    private AcceptLanguage() {
    }

    /**
     * Selects the preferred language.
     *
     * @param headers   request headers
     * @param available available language codes (ISO 639 two-letter codes, lower case)
     * @return selected language code
     */
    static String select(HttpHeaders headers, Set<String> available) {
        // sorted by q-value, highest preference first
        for (Locale locale : headers.getAcceptableLanguages()) {
            String language = locale.getLanguage();
            if (available.contains(language))
                return language;
        }
        return DEFAULT_LANGUAGE;
    }
}

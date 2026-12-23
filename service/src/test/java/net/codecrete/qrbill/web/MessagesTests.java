//
// Swiss QR Bill Generator
// Copyright (c) 2026 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.web;

import net.codecrete.qrbill.generator.ValidationConstants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit test for the completeness of the localized validation messages
 */
@DisplayName("Validation message texts")
class MessagesTests {

    /**
     * Every message key of the library needs a text in every message file.
     */
    @ParameterizedTest
    @ValueSource(strings = {"messages.properties", "messages_de.properties", "messages_en.properties"})
    void allMessageKeysHaveText(String fileName) throws IOException, IllegalAccessException {
        Properties messages = new Properties();
        try (var stream = getClass().getResourceAsStream("/" + fileName)) {
            messages.load(stream);
        }

        assertThat(messages.stringPropertyNames()).containsAll(libraryMessageKeys());
    }

    private static List<String> libraryMessageKeys() throws IllegalAccessException {
        List<String> keys = new ArrayList<>();
        for (Field field : ValidationConstants.class.getFields()) {
            if (field.getName().startsWith("KEY_"))
                keys.add((String) field.get(null));
        }
        assertThat(keys).isNotEmpty();
        return keys;
    }
}

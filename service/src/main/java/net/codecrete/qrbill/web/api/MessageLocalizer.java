//
// Swiss QR Bill Generator
// Copyright (c) 2017 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.web.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.HttpHeaders;
import net.codecrete.qrbill.web.model.ValidationMessage;

import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;

/**
 * Localizes validation messages.
 * <p>
 * The language is selected from the {@code Accept-Language} header (see {@link AcceptLanguage}).
 * Each available language needs a {@code messages_xx.properties} file.
 * </p>
 */
@ApplicationScoped
public class MessageLocalizer {

    private static final Set<String> MESSAGE_LANGUAGES = Set.of("de", "en");

    // Load exactly the selected bundle; never fall back to the server's default locale
    private static final ResourceBundle.Control BUNDLE_CONTROL
            = ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    public void translateMessages(List<ValidationMessage> messages, HttpHeaders headers) {
        Locale locale = Locale.of(AcceptLanguage.select(headers, MESSAGE_LANGUAGES));

        for (ValidationMessage message : messages) {
            message.setMessage(getLocalMessage(message.getMessageKey(), message.getMessageParameters(), locale));
        }
    }

    private static String getLocalMessage(String messageKey, List<String> messageParameters, Locale locale) {
        ResourceBundle bundle = ResourceBundle.getBundle("messages", locale, BUNDLE_CONTROL);

        String message = bundle.getString(messageKey);
        if (messageParameters != null && !messageParameters.isEmpty()) {
            MessageFormat formatter = new MessageFormat(message, locale);
            message = formatter.format(messageParameters.toArray(new Object[0]));
        }

        return message;
    }
}

package com.vpgh.dms;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;

class MessagesTest {

    /** A lone apostrophe in a message with arguments would leave {0} unreplaced. */
    @Test
    void dailyLimitMessageShowsTheLimit() {
        ResourceBundleMessageSource messages = new ResourceBundleMessageSource();
        messages.setBasename("messages");
        messages.setDefaultEncoding("UTF-8");
        messages.setFallbackToSystemLocale(false);

        assertThat(messages.getMessage("error.chat.dailyLimit", new Object[] { 50 }, Locale.ENGLISH))
                .contains("today's limit of 50 questions");
        assertThat(messages.getMessage("error.chat.dailyLimit", new Object[] { 50 }, Locale.of("vi")))
                .contains("50 câu");
    }
}

package com.vpgh.dms.model.dto.response;

import java.util.UUID;

/** Answers or summaries one user received from one model, summed from their stored usage. */
public interface AiUsageUserProjection {
    UUID getUserId();

    String getEmail();

    String getName();

    String getModel();

    Long getAnswers();

    Long getInputTokens();

    Long getCachedTokens();

    Long getOutputTokens();
}

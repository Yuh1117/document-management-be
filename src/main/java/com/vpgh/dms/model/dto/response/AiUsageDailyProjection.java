package com.vpgh.dms.model.dto.response;

/** Answers or summaries of one model on one day, summed from their stored usage. */
public interface AiUsageDailyProjection {
    String getDay();

    String getModel();

    Long getAnswers();

    Long getInputTokens();

    Long getCachedTokens();

    Long getOutputTokens();

    Long getLlmCalls();

    Long getToolCalls();
}

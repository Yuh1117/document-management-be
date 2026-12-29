package com.vpgh.dms.model.dto.response;

import java.util.List;
import java.util.UUID;

import com.vpgh.dms.model.constant.AiFeature;

/**
 * Token usage of the AI features over a period, for the admin page.
 * Rows are split by feature, and by model so the client can price each model separately.
 * {@code answers} counts chat answers or document summaries, depending on the feature.
 */
public record AiUsageRes(
        int days,
        List<DailyRow> daily,
        List<QuestionRow> questions,
        List<UserRow> users
) {

    /** One feature and model on one day ({@code date} is yyyy-MM-dd in the server time zone). */
    public record DailyRow(AiFeature feature, String date, String model, long answers, long inputTokens,
            long cachedTokens, long outputTokens, long llmCalls, long toolCalls) {

        public static DailyRow from(AiFeature feature, AiUsageDailyProjection r) {
            return new DailyRow(feature, r.getDay(), r.getModel(), r.getAnswers(), r.getInputTokens(),
                    r.getCachedTokens(), r.getOutputTokens(), r.getLlmCalls(), r.getToolCalls());
        }
    }

    /** Questions asked on one day, including those whose answer failed. */
    public record QuestionRow(String date, long questions) {
    }

    /** What one user received from one feature and model. */
    public record UserRow(AiFeature feature, UUID userId, String email, String name, String model, long answers,
            long inputTokens, long cachedTokens, long outputTokens) {

        public static UserRow from(AiFeature feature, AiUsageUserProjection r) {
            return new UserRow(feature, r.getUserId(), r.getEmail(), r.getName(), r.getModel(), r.getAnswers(),
                    r.getInputTokens(), r.getCachedTokens(), r.getOutputTokens());
        }
    }
}

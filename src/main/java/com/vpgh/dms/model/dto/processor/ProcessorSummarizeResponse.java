package com.vpgh.dms.model.dto.processor;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;

public record ProcessorSummarizeResponse(
        @JsonProperty("summary_text") String summaryText,
        @JsonProperty("model_name") String modelName,
        @JsonProperty("prompt_version") String promptVersion,
        JsonNode usage
) {
}

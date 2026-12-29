package com.vpgh.dms.model.dto.processor;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ProcessorSummarizeRequest(
        String text,
        String language,
        String provider,
        @JsonProperty("model_name") String modelName) {
}

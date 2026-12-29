package com.vpgh.dms.model.dto.processor;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ProcessorModelCheckRequest(
        String provider,
        @JsonProperty("model_name") String modelName
) {
}

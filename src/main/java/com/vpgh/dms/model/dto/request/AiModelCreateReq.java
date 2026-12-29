package com.vpgh.dms.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AiModelCreateReq(
        @NotNull(message = "{validation.aiModel.provider.invalid}")
        @Pattern(regexp = "openai|ollama", message = "{validation.aiModel.provider.invalid}") String provider,
        @NotBlank(message = "{validation.aiModel.modelName.notBlank}")
        @Size(max = 200, message = "{validation.aiModel.modelName.size}") String modelName
) {
}

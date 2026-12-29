package com.vpgh.dms.model.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record AiModelAssignReq(@NotNull UUID modelId) {
}

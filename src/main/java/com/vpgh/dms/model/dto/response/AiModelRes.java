package com.vpgh.dms.model.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.vpgh.dms.model.constant.AiFeature;
import com.vpgh.dms.model.entity.AiModel;

/** A registered model and the features currently using it. */
public record AiModelRes(
        UUID id,
        String provider,
        String modelName,
        List<AiFeature> features,
        Instant createdAt
) {

    public static AiModelRes from(AiModel model, List<AiFeature> features) {
        return new AiModelRes(model.getId(), model.getProvider(), model.getModelName(), features,
                model.getCreatedAt());
    }
}

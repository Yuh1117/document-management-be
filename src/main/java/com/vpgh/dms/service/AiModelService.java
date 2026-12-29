package com.vpgh.dms.service;

import java.util.List;
import java.util.UUID;

import com.vpgh.dms.model.constant.AiFeature;
import com.vpgh.dms.model.dto.response.AiModelRes;
import com.vpgh.dms.model.entity.AiModel;

public interface AiModelService {

    List<AiModelRes> getModels();

    /** Registers a model after checking that the provider really offers it. */
    AiModelRes create(String provider, String modelName);

    /** Deletes a model; refused while a feature uses it. */
    void delete(UUID id);

    /** Makes {@code feature} use the model from its next request on. */
    AiModelRes assign(AiFeature feature, UUID modelId);

    /** The model {@code feature} uses; fails when none has been chosen yet. */
    AiModel getAssignedModel(AiFeature feature);
}

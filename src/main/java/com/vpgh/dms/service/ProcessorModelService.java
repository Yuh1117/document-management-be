package com.vpgh.dms.service;

import com.vpgh.dms.model.dto.processor.ProcessorModelCheckResponse;

public interface ProcessorModelService {

    /** Asks the processor whether the provider really offers this model. */
    ProcessorModelCheckResponse checkModel(String provider, String modelName);
}

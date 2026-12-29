package com.vpgh.dms.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.vpgh.dms.model.dto.processor.ProcessorModelCheckRequest;
import com.vpgh.dms.model.dto.processor.ProcessorModelCheckResponse;
import com.vpgh.dms.service.ProcessorModelService;

@Service
public class ProcessorModelServiceImpl implements ProcessorModelService {
    private static final Logger log = LoggerFactory.getLogger(ProcessorModelServiceImpl.class);

    private final RestClient processorRestClient;

    public ProcessorModelServiceImpl(@Qualifier("processorRestClient") RestClient processorRestClient) {
        this.processorRestClient = processorRestClient;
    }

    @Override
    public ProcessorModelCheckResponse checkModel(String provider, String modelName) {
        try {
            return processorRestClient.post()
                    .uri("/models/check")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ProcessorModelCheckRequest(provider, modelName))
                    .retrieve()
                    .body(ProcessorModelCheckResponse.class);
        } catch (RestClientException e) {
            log.error("Processor model check failed", e);
            throw new IllegalStateException("error.aiModel.checkFailed", e);
        }
    }
}

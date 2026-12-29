package com.vpgh.dms.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vpgh.dms.model.constant.AiFeature;
import com.vpgh.dms.model.dto.processor.ProcessorSummarizeResponse;
import com.vpgh.dms.model.entity.AiModel;
import com.vpgh.dms.model.entity.Document;
import com.vpgh.dms.repository.DocumentSummarizeRepository;
import com.vpgh.dms.service.impl.DocumentSummarizeServiceImpl;

class DocumentSummarizeUsageTest {
    private final ProcessorSummarizeService processor = mock(ProcessorSummarizeService.class);
    private final DocumentSummarizeRepository repository = mock(DocumentSummarizeRepository.class);
    private final AiModelService models = mock(AiModelService.class);

    private String savedUsage(String processorJson) throws Exception {
        when(models.getAssignedModel(AiFeature.SUMMARIZE)).thenReturn(new AiModel("openai", "m"));
        when(processor.summarize(any()))
                .thenReturn(new ObjectMapper().readValue(processorJson, ProcessorSummarizeResponse.class));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        Document document = new Document();
        document.setExtractedText("text");
        return new DocumentSummarizeServiceImpl(processor, repository, models)
                .summarizeDocument(document, "en").getUsage();
    }

    @Test
    void savesTheUsageOfTheProcessor() throws Exception {
        assertThat(savedUsage("""
                {"summary_text":"s","model_name":"openai/m","prompt_version":"v2",
                 "usage":{"input_tokens":12,"output_tokens":3}}"""))
                .isEqualTo("{\"input_tokens\":12,\"output_tokens\":3}");
    }

    @Test
    void savesNoUsageWhenTheProcessorSendsNone() throws Exception {
        assertThat(savedUsage("{\"summary_text\":\"s\",\"usage\":null}")).isNull();
    }
}

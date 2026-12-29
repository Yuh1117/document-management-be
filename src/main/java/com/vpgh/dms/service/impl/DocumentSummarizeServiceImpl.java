package com.vpgh.dms.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.vpgh.dms.model.constant.AiFeature;
import com.vpgh.dms.model.dto.processor.ProcessorSummarizeRequest;
import com.vpgh.dms.model.dto.processor.ProcessorSummarizeResponse;
import com.vpgh.dms.model.entity.AiModel;
import com.vpgh.dms.model.entity.DocumentSummary;
import com.vpgh.dms.repository.DocumentSummarizeRepository;
import com.vpgh.dms.service.AiModelService;
import com.vpgh.dms.service.DocumentSummarizeService;
import com.vpgh.dms.service.ProcessorSummarizeService;
import com.vpgh.dms.util.SecurityUtil;

import jakarta.transaction.Transactional;

@Service
public class DocumentSummarizeServiceImpl implements DocumentSummarizeService {
    private final ProcessorSummarizeService processorSummarizeService;
    private final DocumentSummarizeRepository documentSummarizeRepository;
    private final AiModelService aiModelService;

    public DocumentSummarizeServiceImpl(ProcessorSummarizeService processorSummarizeService,
            DocumentSummarizeRepository documentSummarizeRepository, AiModelService aiModelService) {
        this.processorSummarizeService = processorSummarizeService;
        this.documentSummarizeRepository = documentSummarizeRepository;
        this.aiModelService = aiModelService;
    }

    @Override
    @Transactional
    public DocumentSummary summarizeDocument(com.vpgh.dms.model.entity.Document doc, String language) {
        String extractedText = doc.getExtractedText();
        if (extractedText == null || extractedText.isBlank()) {
            throw new IllegalStateException("error.document.noExtractedText");
        }

        AiModel model = aiModelService.getAssignedModel(AiFeature.SUMMARIZE);
        ProcessorSummarizeResponse response = processorSummarizeService.summarize(new ProcessorSummarizeRequest(
                extractedText, language, model.getProvider(), model.getModelName()));

        DocumentSummary summary = new DocumentSummary();
        summary.setDocument(doc);
        summary.setSummaryText(response.summaryText());
        summary.setModelName(response.modelName());
        summary.setPromptVersion(response.promptVersion());
        if (response.usage() != null && response.usage().isObject()) {
            summary.setUsage(response.usage().toString());
        }
        summary.setCreatedBy(SecurityUtil.getCurrentUserFromThreadLocal());

        return documentSummarizeRepository.save(summary);
    }

    @Override
    public DocumentSummary getLatestSummary(UUID documentId) {
        return documentSummarizeRepository.findFirstByDocumentIdOrderByCreatedAtDesc(documentId).orElse(null);
    }
}

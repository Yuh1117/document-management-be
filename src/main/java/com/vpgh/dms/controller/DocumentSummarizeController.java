package com.vpgh.dms.controller;

import java.util.UUID;

import java.util.Locale;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vpgh.dms.model.dto.response.DocumentSummarizeRes;
import com.vpgh.dms.model.entity.Document;
import com.vpgh.dms.model.entity.DocumentSummary;
import com.vpgh.dms.model.entity.User;
import com.vpgh.dms.service.DocumentService;
import com.vpgh.dms.service.DocumentShareService;
import com.vpgh.dms.service.DocumentSummarizeService;
import com.vpgh.dms.util.SecurityUtil;
import com.vpgh.dms.util.annotation.ApiMessage;
import com.vpgh.dms.util.exception.ForbiddenException;
import com.vpgh.dms.util.exception.NotFoundException;

@RestController
@RequestMapping("/api")
public class DocumentSummarizeController {
    private final DocumentService documentService;
    private final DocumentShareService documentShareService;
    private final DocumentSummarizeService documentSummarizeService;

    public DocumentSummarizeController(DocumentService documentService, DocumentShareService documentShareService,
            DocumentSummarizeService documentSummarizeService) {
        this.documentService = documentService;
        this.documentShareService = documentShareService;
        this.documentSummarizeService = documentSummarizeService;
    }

    @GetMapping(path = "/secure/documents/{id}/summarize")
    @ApiMessage(key = "api.document.summary.get", message = "Get document summary")
    public ResponseEntity<DocumentSummarizeRes> getSummary(@PathVariable UUID id) {
        Document doc = resolveDocumentForView(id, SecurityUtil.getCurrentUserFromThreadLocal());
        DocumentSummary summary = this.documentSummarizeService.getLatestSummary(doc.getId());

        return ResponseEntity.ok(toResponse(summary));
    }

    @PostMapping(path = "/secure/documents/{id}/summarize")
    @ApiMessage(key = "api.document.summarize", message = "Summarize document")
    public ResponseEntity<DocumentSummarizeRes> summarize(@PathVariable UUID id, Locale locale) {
        Document doc = resolveDocumentForView(id, SecurityUtil.getCurrentUserFromThreadLocal());
        DocumentSummary summary = this.documentSummarizeService.summarizeDocument(doc, locale.getLanguage());

        return ResponseEntity.ok(toResponse(summary));
    }

    private DocumentSummarizeRes toResponse(DocumentSummary summary) {
        if (summary == null) {
            return null;
        }
        return new DocumentSummarizeRes(summary.getId(), summary.getSummaryText(),
                summary.getModelName(), summary.getPromptVersion());
    }

    private Document resolveDocumentForView(UUID id, User user) {
        Document doc = documentService.getDocumentById(id);
        if (doc == null || Boolean.TRUE.equals(doc.getDeleted())) {
            throw new NotFoundException("error.document.notFoundOrDeleted");
        }
        if (!documentShareService.checkCanView(user, doc)) {
            throw new ForbiddenException("error.forbidden.viewDocument");
        }
        return doc;
    }
}

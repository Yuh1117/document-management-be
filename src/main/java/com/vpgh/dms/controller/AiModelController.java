package com.vpgh.dms.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vpgh.dms.model.constant.AiFeature;
import com.vpgh.dms.model.dto.request.AiModelAssignReq;
import com.vpgh.dms.model.dto.request.AiModelCreateReq;
import com.vpgh.dms.model.dto.response.AiModelRes;
import com.vpgh.dms.service.AiModelService;
import com.vpgh.dms.util.annotation.ApiMessage;

import jakarta.validation.Valid;

/** Admin only: /api/admin/** requires an admin role (SecurityConfiguration). */
@RestController
@RequestMapping("/api/admin/ai-models")
public class AiModelController {
    private final AiModelService aiModelService;

    public AiModelController(AiModelService aiModelService) {
        this.aiModelService = aiModelService;
    }

    @GetMapping
    @ApiMessage(key = "api.aiModel.list", message = "List AI models")
    public ResponseEntity<List<AiModelRes>> list() {
        return ResponseEntity.ok(aiModelService.getModels());
    }

    @PostMapping
    @ApiMessage(key = "api.aiModel.create", message = "Add AI model")
    public ResponseEntity<AiModelRes> create(@Valid @RequestBody AiModelCreateReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(aiModelService.create(req.provider(), req.modelName()));
    }

    @DeleteMapping("/{id}")
    @ApiMessage(key = "api.aiModel.delete", message = "Delete AI model")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        aiModelService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/assignments/{feature}")
    @ApiMessage(key = "api.aiModel.assign", message = "Assign AI model")
    public ResponseEntity<AiModelRes> assign(@PathVariable AiFeature feature,
            @Valid @RequestBody AiModelAssignReq req) {
        return ResponseEntity.ok(aiModelService.assign(feature, req.modelId()));
    }
}

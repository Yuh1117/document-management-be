package com.vpgh.dms.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.vpgh.dms.model.constant.AiFeature;
import com.vpgh.dms.model.dto.processor.ProcessorModelCheckResponse;
import com.vpgh.dms.model.dto.response.AiModelRes;
import com.vpgh.dms.model.entity.AiModel;
import com.vpgh.dms.model.entity.AiModelAssignment;
import com.vpgh.dms.repository.AiModelAssignmentRepository;
import com.vpgh.dms.repository.AiModelRepository;
import com.vpgh.dms.service.AiModelService;
import com.vpgh.dms.service.ProcessorModelService;
import com.vpgh.dms.util.exception.BadRequestException;
import com.vpgh.dms.util.exception.DataConflictException;
import com.vpgh.dms.util.exception.NotFoundException;

@Service
public class AiModelServiceImpl implements AiModelService {
    private final AiModelRepository aiModelRepository;
    private final AiModelAssignmentRepository assignmentRepository;
    private final ProcessorModelService processorModelService;

    public AiModelServiceImpl(AiModelRepository aiModelRepository, AiModelAssignmentRepository assignmentRepository,
            ProcessorModelService processorModelService) {
        this.aiModelRepository = aiModelRepository;
        this.assignmentRepository = assignmentRepository;
        this.processorModelService = processorModelService;
    }

    @Override
    public List<AiModelRes> getModels() {
        List<AiModelAssignment> assignments = assignmentRepository.findAll();
        return aiModelRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(model -> toResponse(model, assignments))
                .toList();
    }

    @Override
    public AiModelRes create(String provider, String modelName) {
        String name = modelName.trim();
        if (aiModelRepository.existsByProviderAndModelName(provider, name)) {
            throw new DataConflictException("error.aiModel.exists");
        }

        ProcessorModelCheckResponse check = processorModelService.checkModel(provider, name);
        if (!check.available()) {
            throw new BadRequestException("error.aiModel.unavailable", check.detail());
        }
        return AiModelRes.from(aiModelRepository.save(new AiModel(provider, name)), List.of());
    }

    @Override
    public void delete(UUID id) {
        AiModel model = findModel(id);
        if (assignmentRepository.existsByModelId(id)) {
            throw new DataConflictException("error.aiModel.inUse");
        }
        aiModelRepository.delete(model);
    }

    @Override
    public AiModelRes assign(AiFeature feature, UUID modelId) {
        AiModel model = findModel(modelId);
        AiModelAssignment assignment = assignmentRepository.findById(feature)
                .orElseGet(() -> new AiModelAssignment(feature, model));
        assignment.setModel(model);
        assignmentRepository.save(assignment);
        return toResponse(model, assignmentRepository.findAll());
    }

    @Override
    public AiModel getAssignedModel(AiFeature feature) {
        return assignmentRepository.findById(feature)
                .map(AiModelAssignment::getModel)
                .orElseThrow(() -> new DataConflictException("error.aiModel.notAssigned." + feature.name()));
    }

    private AiModel findModel(UUID id) {
        return aiModelRepository.findById(id).orElseThrow(() -> new NotFoundException("error.aiModel.notFound"));
    }

    private static AiModelRes toResponse(AiModel model, List<AiModelAssignment> assignments) {
        List<AiFeature> features = assignments.stream()
                .filter(a -> a.getModel().getId().equals(model.getId()))
                .map(AiModelAssignment::getFeature)
                .sorted()
                .toList();
        return AiModelRes.from(model, features);
    }
}

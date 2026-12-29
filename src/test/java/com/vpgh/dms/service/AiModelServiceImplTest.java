package com.vpgh.dms.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.vpgh.dms.model.constant.AiFeature;
import com.vpgh.dms.model.dto.processor.ProcessorModelCheckResponse;
import com.vpgh.dms.model.entity.AiModel;
import com.vpgh.dms.model.entity.AiModelAssignment;
import com.vpgh.dms.repository.AiModelAssignmentRepository;
import com.vpgh.dms.repository.AiModelRepository;
import com.vpgh.dms.service.impl.AiModelServiceImpl;
import com.vpgh.dms.util.exception.BadRequestException;
import com.vpgh.dms.util.exception.DataConflictException;

class AiModelServiceImplTest {
    private final AiModelRepository models = mock(AiModelRepository.class);
    private final AiModelAssignmentRepository assignments = mock(AiModelAssignmentRepository.class);
    private final ProcessorModelService processor = mock(ProcessorModelService.class);
    private final AiModelService service = new AiModelServiceImpl(models, assignments, processor);

    private static AiModel model(String provider, String name) {
        AiModel model = new AiModel(provider, name);
        model.setId(UUID.randomUUID());
        return model;
    }

    @Test
    void createSavesAVerifiedModel() {
        when(processor.checkModel("openai", "gpt-4o-mini")).thenReturn(new ProcessorModelCheckResponse(true, null));
        when(models.save(any())).thenAnswer(i -> i.getArgument(0));

        assertThat(service.create("openai", " gpt-4o-mini ").modelName()).isEqualTo("gpt-4o-mini");
    }

    @Test
    void createRejectsAnUnavailableModel() {
        when(processor.checkModel("openai", "typo")).thenReturn(new ProcessorModelCheckResponse(false, "not found"));

        assertThatThrownBy(() -> service.create("openai", "typo")).isInstanceOf(BadRequestException.class);
        verify(models, never()).save(any());
    }

    @Test
    void createRejectsADuplicateWithoutCallingTheProcessor() {
        when(models.existsByProviderAndModelName("ollama", "qwen2.5:3b")).thenReturn(true);

        assertThatThrownBy(() -> service.create("ollama", "qwen2.5:3b")).isInstanceOf(DataConflictException.class);
        verifyNoInteractions(processor);
    }

    @Test
    void deleteRefusesAModelInUse() {
        AiModel model = model("openai", "gpt-4o-mini");
        when(models.findById(model.getId())).thenReturn(Optional.of(model));
        when(assignments.existsByModelId(model.getId())).thenReturn(true);

        assertThatThrownBy(() -> service.delete(model.getId())).isInstanceOf(DataConflictException.class);
        verify(models, never()).delete(any());
    }

    @Test
    void featuresCanUseDifferentModels() {
        AiModel cheap = model("ollama", "qwen2.5:3b");
        AiModel strong = model("openai", "gpt-4o");
        AiModelAssignment summarize = new AiModelAssignment(AiFeature.SUMMARIZE, cheap);
        AiModelAssignment chat = new AiModelAssignment(AiFeature.CHAT, strong);
        when(assignments.findById(AiFeature.SUMMARIZE)).thenReturn(Optional.of(summarize));
        when(assignments.findById(AiFeature.CHAT)).thenReturn(Optional.of(chat));
        when(assignments.findAll()).thenReturn(List.of(summarize, chat));
        when(models.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(strong, cheap));

        assertThat(service.getAssignedModel(AiFeature.SUMMARIZE)).isSameAs(cheap);
        assertThat(service.getAssignedModel(AiFeature.CHAT)).isSameAs(strong);
        assertThat(service.getModels()).extracting("features")
                .containsExactly(List.of(AiFeature.CHAT), List.of(AiFeature.SUMMARIZE));
    }

    @Test
    void anUnassignedFeatureFails() {
        when(assignments.findById(AiFeature.CHAT)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getAssignedModel(AiFeature.CHAT)).isInstanceOf(DataConflictException.class);
    }
}

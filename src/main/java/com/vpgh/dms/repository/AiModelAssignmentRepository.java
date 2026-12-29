package com.vpgh.dms.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vpgh.dms.model.constant.AiFeature;
import com.vpgh.dms.model.entity.AiModelAssignment;

public interface AiModelAssignmentRepository extends JpaRepository<AiModelAssignment, AiFeature> {

    boolean existsByModelId(UUID modelId);
}

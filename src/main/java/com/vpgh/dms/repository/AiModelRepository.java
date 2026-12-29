package com.vpgh.dms.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vpgh.dms.model.entity.AiModel;

public interface AiModelRepository extends JpaRepository<AiModel, UUID> {

    List<AiModel> findAllByOrderByCreatedAtDesc();

    boolean existsByProviderAndModelName(String provider, String modelName);
}

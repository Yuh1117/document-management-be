package com.vpgh.dms.model.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "ai_models")
public class AiModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** "openai" or "ollama", as the processor expects it. */
    @Column(nullable = false, length = 20)
    private String provider;

    @Column(name = "model_name", nullable = false, length = 200)
    private String modelName;

    @Column(name = "created_at")
    private Instant createdAt;

    public AiModel() {
    }

    public AiModel(String provider, String modelName) {
        this.provider = provider;
        this.modelName = modelName;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

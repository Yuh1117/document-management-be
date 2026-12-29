package com.vpgh.dms.model.entity;

import java.time.Instant;

import com.vpgh.dms.model.constant.AiFeature;

import jakarta.persistence.*;

/** The model a feature currently uses. */
@Entity
@Table(name = "ai_model_assignments")
public class AiModelAssignment {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private AiFeature feature;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private AiModel model;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public AiModelAssignment() {
    }

    public AiModelAssignment(AiFeature feature, AiModel model) {
        this.feature = feature;
        this.model = model;
    }

    @PrePersist
    @PreUpdate
    protected void onSave() {
        updatedAt = Instant.now();
    }

    public AiFeature getFeature() {
        return feature;
    }

    public void setFeature(AiFeature feature) {
        this.feature = feature;
    }

    public AiModel getModel() {
        return model;
    }

    public void setModel(AiModel model) {
        this.model = model;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}

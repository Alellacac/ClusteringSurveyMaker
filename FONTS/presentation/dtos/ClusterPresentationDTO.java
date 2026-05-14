package presentation.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Simple DTO for cluster information in the presentation layer.
 */
public class ClusterPresentationDTO {
    private UUID id;
    private String type;
    private String typeLabel;
    private String strategy;
    private int k;
    private Double silhouette;
    private Double executionMs;
    private LocalDateTime createdOn;

    public ClusterPresentationDTO() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTypeLabel() {
        return typeLabel;
    }

    public void setTypeLabel(String typeLabel) {
        this.typeLabel = typeLabel;
    }

    public String getStrategy() {
        return strategy;
    }

    public void setStrategy(String strategy) {
        this.strategy = strategy;
    }

    public int getK() {
        return k;
    }

    public void setK(int k) {
        this.k = k;
    }

    public Double getSilhouette() {
        return silhouette;
    }

    public void setSilhouette(Double silhouette) {
        this.silhouette = silhouette;
    }

    public Double getExecutionMs() {
        return executionMs;
    }

    public void setExecutionMs(Double executionMs) {
        this.executionMs = executionMs;
    }

    public LocalDateTime getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(LocalDateTime createdOn) {
        this.createdOn = createdOn;
    }
}

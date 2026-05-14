package persistence.dtos;

import java.awt.image.BufferedImage;

/**
 * @file ClusterPersistanceDTO.java
 * @class ClusterPersistanceDTO
 * @brief Data Transfer Object for cluster persistence
 */
public class ClusterPersistanceDTO {
    /** @brief Cluster UUID as string */
    public String name;

    /** @brief JSON-formatted cluster metadata (type, k, metrics, strategy) */
    public String info;

    /** @brief CSV content with responder-to-prototype assignments */
    public String csvContent;

    /** @brief Optional PCA visualization image */
    public BufferedImage image;
}

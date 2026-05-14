package persistence.dtos;

import java.util.ArrayList;

/**
 * @file SurveyDataDTO.java
 * @class SurveyDataDTO
 * @brief Data Transfer Object for survey persistence
 */
public class SurveyDataDTO {
    /** @brief Survey title */
    public String name;

    /** @brief Username of survey creator */
    public String creator;

    /** @brief formatted creation timestamp */
    public String createdOn;

    /** @brief Raw CSV content with questions and responses */
    public String csvContent;

    /** @brief List of cluster DTOs associated with this survey */
    public ArrayList<ClusterPersistanceDTO> clusters;

    /**
     * @brief Initialize DTO with empty cluster list.
     */
    public SurveyDataDTO() {
        clusters = new ArrayList<>();
    }
}

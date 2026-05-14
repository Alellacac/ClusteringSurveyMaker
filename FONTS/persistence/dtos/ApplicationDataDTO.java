package persistence.dtos;

import java.util.ArrayList;

/**
 * @file ApplicationDataDTO.java
 * @class ApplicationDataDTO
 * @brief Data Transfer Object for complete application state persistence
 */
public class ApplicationDataDTO {
    /** @brief List of all surveys in the application */
    public ArrayList<SurveyDataDTO> surveys;

    /** @brief List of all registered persons in the system */
    public ArrayList<PersonDataDTO> persons;

    /** @brief Default constructor initializes collections. */
    public ApplicationDataDTO() {
        surveys = new ArrayList<>();
        persons = new ArrayList<>();
    }
}

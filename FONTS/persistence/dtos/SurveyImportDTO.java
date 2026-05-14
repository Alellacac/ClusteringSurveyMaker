package persistence.dtos;

import java.util.ArrayList;

/**
 * @file SurveyImportDTO.java
 * @class SurveyImportDTO
 * @brief DTO used to transfer cleaned survey data from the persistence layer to domain during import.
 */
public class SurveyImportDTO {
    /** @brief Survey title */
    public String title;

    /** @brief Question types (TEXT, NUM, MC) for each question */
    public ArrayList<String> types;

    /** @brief Original question texts as they appear in CSV */
    public ArrayList<String> questions;

    /** @brief Cleaned question texts (trimmed, normalized) */
    public ArrayList<String> cleanedQuestions;

    /** @brief Options for each question (empty for TEXT/NUM questions) */
    public ArrayList<ArrayList<String>> options;

    /** @brief Maximum selectable answers for MC questions (1 for others) */
    public ArrayList<Integer> maxResponses;

    /** @brief Weight/ponderation for each question */
    public ArrayList<Double> weights;

    /** @brief List of all user responses to the survey */
    public ArrayList<ResponseRow> responses;

    /**
     * @brief Represents a single user's complete response to the survey.
     */
    public static class ResponseRow {
        /** @brief Username of the respondent */
        public String username;

        /** @brief Ordered list of answers corresponding to survey questions */
        public ArrayList<String> answers;
    }
}

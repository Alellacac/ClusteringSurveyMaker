package domain;

/**
 * @file FreeTextQuestion.java
 * @class FreeTextQuestion
 * @brief Class that represents a free text question.
 * @author Alvaro Franco
 */
public class FreeTextQuestion extends Question {
    /**
     * @brief Constructor for FreeTextQuestion with weight.
     * @param text Question text.
     * @param weight Question weight (ponderation), must be > 0.
     */
    public FreeTextQuestion(String text, Double weight) {
        super(text, weight);
    }

    /**
     * @brief Returns the type identifier for FreeTextQuestion questions.
     * @returns Type of the question
     */
    @Override
    public int getTypeQuestion() {
        return 0;
    }

}

package domain;

/**
 * @file NumericalQuestion.java
 * @class NumericalQuestion
 * @brief Class that represents a Numerical question.
 * @author Alvaro Franco
 */
public class NumericalQuestion extends Question {
    /**
     * @brief Constructor for Numerical class.
     * @param text is the title of the question
     * @param weight How important is the question.
     */
    public NumericalQuestion(String text, Double weight) {
        super(text, weight);
    }

    /**
     * @brief Returns the type identifier for Numerical questions.
     * @returns Type of the question
     */
    @Override
    public int getTypeQuestion() {
        return -1;
    }
}

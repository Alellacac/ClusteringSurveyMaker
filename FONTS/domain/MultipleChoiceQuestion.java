package domain;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * @file MultipleChoiceQuestion.java
 * @class MultipleChoiceQuestion
 * @brief Multiple-choice question in the domain.
 *
 * Manages a list of options, the maximum number of selectable answers, and
 * optional per-option scores. Response normalization is performed by encoding
 * selections as a binary string (e.g., "1010").
 *
 * @author Alvaro Franco
 */
public class MultipleChoiceQuestion extends Question {
    /**
     * @brief Maximum number of selectable answers (>= 1).
     */
    private int maxCorrectAnswers;

    /**
     * @brief List of answer options.
     */
    private ArrayList<String> options;

    /**
     * @brief Constructor for MultipleChoiceQuestion.
     *
     * @param text              Question prompt.
     * @param weight            How important is the question.
     * @param options           List of available options (may be {@code null}).
     * @param maxCorrectAnswers Maximum selectable answers (>= 1 and
     *                          <= size of {@code options}).
     * @throws AppExceptions.QuestionException if {@code maxCorrectAnswers} < 1.
     */
    public MultipleChoiceQuestion(String text, Double weight, ArrayList<String> options, int maxCorrectAnswers)
            throws AppExceptions.QuestionException {
        super(text, weight);
        if (maxCorrectAnswers < 1) {
            throw new AppExceptions.QuestionException("Maximum correct answers must be >= 1");
        }
        this.options = options != null ? options : new ArrayList<>();
        this.maxCorrectAnswers = maxCorrectAnswers;
    }

    /**
     * @brief Records the response and normalizes it as a binary selection string.
    *
    * Converts the response text (comma-separated options) into a binary ArrayList
    * indicating for each position whether the option was selected.
    *
    * @param r Response to record.
    */
    @Override
    public void answerQuestion(Response r) {
        super.answerQuestion(r);
        String text = ((TextResponse) r).getText();
        String[] parts = text.split("\\s*,\\s*");
        ArrayList<String> list = new ArrayList<>(Arrays.asList(parts));

        StringBuilder binary = new StringBuilder();
        for (int pos = 0; pos < options.size(); pos++) {
            if (list.contains(options.get(pos)))
                binary.append("1");
            else
                binary.append("0");
        }
        String bits = binary.toString();
        ((TextResponse) r).setNormalizedText(bits);
    }

    /**
     * @brief Get the maximum number of selectable answers.
     * @return Maximum number of options that can be selected simultaneously.
     */
    public int getMaxCorrectAnswers() {
        return maxCorrectAnswers;
    }

    /**
     * @brief Sets the maximum number of selectable answers for this question.
     *
     * @param maxCorrectAnswers New maximum (>= 1 and <= number of options).
     * @throws AppExceptions.QuestionException if the value is out of range.
     */
    public void setMaxCorrectAnswers(int maxCorrectAnswers) throws AppExceptions.QuestionException {
        if (maxCorrectAnswers < 1) {
            throw new AppExceptions.QuestionException("Maximum correct answers must be >= 1");
        }
        this.maxCorrectAnswers = maxCorrectAnswers;
    }

    /**
     * @brief Returns the list of options for the question.
     * @return Mutable list of option strings (may be empty).
     */
    public ArrayList<String> getOptions() {
        return options;
    }

    /**
     * @brief Type code for this question.
     *
     * For multiple choice, it is the number of available options (N).
     *
     * @return Number of options (N), indicating an N-choice question.
     */
    @Override
    public int getTypeQuestion() {
        return options.size();
    }

    /**
     * @brief Replaces the current list of options with the provided list.
     * @param options New list of options.
     */
    public void setOptions(ArrayList<String> options) {
        this.options = options;
    }

    /**
     * @brief Appends an option to the list of possible answers.
     * @param option Option text to add.
     */
    public void addOption(String option) {
        this.options.add(option);
    }
}

package domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/**
 * @file Question.java
 * @class Question
 * @brief Abstract domain class representing a question.
 *
 * Manages the prompt, responses associated per username, and normalization of
 * numeric values by tracking minimum and maximum. Provides operations to record
 * responses, look them up by username, and retrieve printable
 * representations.
 *
 * @author Alvaro Franco
 */
public abstract class Question {
    /**
     * @brief Unique identifier of the question.
     */
    protected UUID id;

    /**
     * @brief Question prompt (text).
     */
    protected String text;

    /**
     * @brief Responses keyed by the string who answered the question.
     */
    protected HashMap<String, Response> responses;

    /**
     * @brief Flag indicating whether numeric extremes (min/max) changed since
     * the last normalization.
     */
    private boolean dirtybit;

    /**
     * @brief Maximum observed value among numeric responses.
     */
    private Double max;

    /**
     * @brief Minimum observed value among numeric responses.
     */
    private Double min;

    /**
     * @brief Weight (ponderation) for the question.
     */
    protected double ponderation;

    /**
     * @brief Constructor for the Question class with custom weight.
     *
     * Initializes state like the base constructor but sets a custom
     * ponderation (weight) for this question.
     *
     * @param text Question prompt.
     * @param weight Question weight (ponderation), if null defaults to 1.0.
     */
    public Question(String text, Double weight) {
        this.id = UUID.randomUUID();
        this.text = text;
        this.responses = new HashMap<>();
        this.ponderation = (weight != null ? weight : 1.0);
        this.dirtybit = true;
        this.max = 0.0;
        this.min = Double.MAX_VALUE;
    }

    /**
     * @brief Returns the unique identifier of the question.
     * @return Question UUID.
     */
    public UUID getId() {
        return id;
    }

    /**
        * @brief Returns the question prompt.
        * @return Question text.
        */
    public String getText() {
        return text;
    }

    /**
     * @brief Get the weight (ponderation) of this question.
     * @return Current ponderation value.
     */
    public Double getPonderation() {
        return ponderation;
    }

    /**
     * @brief Set the weight (ponderation) of this question.
     * @param w New ponderation value (should be > 0 for meaningful results).
     * @post The question's ponderation is updated to the specified value.
     */
    public void setPonderation(Double w) {
        ponderation = w;
    }

    /**
     * @brief Integer code representing the question type.
     *
     * Convention:
     * -1 => Numerical
     *  0 => Free text (FreeTextQuestion)
     *  N => Multiple choice with N options
     *
     * @return Type code for the question.
     */
    public abstract int getTypeQuestion();

    /**
     * @brief Updates the question prompt.
     * @param text New text for the question.
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * @brief Records a response for this question.
     *
     * If the response contains a numeric value, the min/max extremes are updated
     * and the internal flag is set if the range changes.
     *
     * @param r Response to add.
     */
    public void answerQuestion(Response r) {
        if (r == null) return;
        Response previous = (r.getUsername() != null) ? responses.get(r.getUsername()) : null;
        responses.put(r.getUsername(), r);

        Double val = r.getNum();
        if (val != null) {
            if (previous != null) {
                Double prevVal = previous.getNum();
                if (prevVal != null && (Double.compare(prevVal, max) == 0 || Double.compare(prevVal, min) == 0)) {
                    dirtybit = true;
                }
            }

            Double oldMax = max;
            Double oldMin = min;
            max = Math.max(max, val);
            min = Math.min(min, val);
            dirtybit |=  (Double.compare(max, oldMax) != 0) || (Double.compare(min, oldMin) != 0);
        }
    }

    /**
     * @brief Returns a list of responses with normalized numeric values.
     *
     * For numeric responses, normalization is computed from the stored min and
     * max values. If the range changed since the last normalization (dirty bit),
     * values are recomputed and the state is updated.
     *
     * @return New list containing the responses (with normalized numbers).
     */
    public ArrayList<Response> getNormalizedResponses() {
        if (dirtybit) {
            // Recompute min/max across all numeric responses
            Double newMax = Double.NEGATIVE_INFINITY;
            Double newMin = Double.POSITIVE_INFINITY;
            boolean found = false;
            for (Response r : responses.values()) {
                if (r == null) continue;
                Double v = r.getNum();
                if (v == null) continue;
                found = true;
                if (v > newMax) newMax = v;
                if (v < newMin) newMin = v;
            }
            if (found) {
                max = newMax;
                min = newMin;
            }
        }

        for (Response r : responses.values()) {
            if (r == null) continue;
            if (r.getNormalizedNum() == null || dirtybit) {
                r.setNormalizedNum(max, min);
            }
        }
        dirtybit = false;
        return new ArrayList<>(responses.values());
    }

    /**
     * @brief Returns a list of printable strings for each response.
     *
     * Useful for displaying answers in a human-readable form.
     *
     * @return List of printable response representations.
     */
    public ArrayList<String> getPrintableAnswers() {
        ArrayList<String> printable = new ArrayList<>();
        for (Response response : responses.values()) {
            if (response == null) continue;
            printable.add(response.getPrintable());
        }
        return printable;
    }

    /**
     * @brief Returns the first response provided by a responder with the given username.
     *
     * @param username Responder's username.
     * @return Matching {@link Response} or {@code null} if not present.
     */
    public Response getResponseByUsername(String username) {
        if (username == null) return null;
        for (Response r : responses.values()) {
            if (r == null) continue;
            try {
                if (username.equals(r.getUsername())) {
                    return r;
                }
            } catch (NullPointerException ignored) {
            }
        }
        return null;
    }

    /**
     * @brief Returns the list of usernames who answered this question.
     * @return List of responding usernames.
     */
    public ArrayList<String> getResponders() {
        return new ArrayList<>(responses.keySet());
    }

    /**
     * @brief Get all responses to this question.
     * @return List of all responses.
     */
    public ArrayList<Response> getResponses() {
        return new ArrayList<>(responses.values());
    }

    /**
     * @brief Returns true if the provided username has already answered this question.
     * @param username Person identifier.
     * @return True when there is already a stored response for that user.
     */
    public boolean hasResponseFrom(String username) {
        if (username == null) return false;
        return responses.containsKey(username);
    }
}

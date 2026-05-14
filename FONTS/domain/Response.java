
package domain;

import java.util.ArrayList;

/**
 * @file Response.java
 * @class Response
 * @brief Abstract base class representing a response to a survey question.
 *        
 * This class allows calculating the distance between two text responses,
 * and computing a mean response from a set of candidate responses.
 * @author Kevin Moreno, Alex Llamas
 */
public abstract class Response {
    /** 
     * @brief Corresponds to the Username has done the response
     */
    protected String username;

    /**
     * @brief Calculates the distance between this response and another response.
     * @param r The response to compare with.
     * @return A Double value representing the distance between the two responses.
     * @throws AppExceptions.TypeException if the response types are incompatible.
     */
    public abstract Double calculateDistance(Response r);

    /**
     * @brief Creates a representative (mean) response from a collection of
     *        candidate responses.
     * @param candidates ArrayList containing all the responses to be averaged.
     * @return A new Response object that represents the mean of all candidates.
     * @throws AppExceptions.TypeException if the candidate responses have
     *                                     incompatible types.
     */
    public abstract Response createMeanResponse(ArrayList<Response> candidates);

    /**
     * @brief Returns the raw numeric value of the response.
     * @return null in the base Response class. Subclasses like NumericResponse
     *         override to return their Double value.
     */
    public Double getNum() {
        return null;
    }

    /**
     * @brief Returns the normalized numeric value of the response.
     * @return null in the base Response class. Subclasses like NumericResponse
     *         should override to return their normalized Double value.
     */
    public Double getNormalizedNum() {
        return null;
    }

    /**
     * @brief Sets the normalized numeric value based on min-max normalization.
     * @param max The maximum value in the dataset for normalization.
     * @param min The minimum value in the dataset for normalization.
     */
    public void setNormalizedNum(Double max, Double min) {
    }

    /**
     * @brief Returns the username of the person who provided this response.
     * @return The username string of the responder.
     * @throws NullPointerException if person is null.
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * @brief Returns a human-readable string representation of the response.
     * @return A formatted string containing the response information in a
     *         user-friendly format. The exact format depends on the subclass.
     */
    public abstract String getPrintable();

    /**
     * @brief Convert the response to a JSON string representation
     * @return JSON string representation of the response
     */
    public abstract String toJson();
}

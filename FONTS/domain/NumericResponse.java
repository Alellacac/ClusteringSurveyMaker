package domain;

import java.util.ArrayList;

/**
 * @file NumericResponse.java
 * @class NumericResponse
 * @brief Represents a numeric response to a question.
 * 
 * This class allows calculating the distance between two numeric
 * responses, and computing a mean response from a set of responses.
 * @author Kevin Moreno, Alex Llamas
 */
public class NumericResponse extends Response {
    /** 
     * @brief The numeric value that the user has input.
     */
    private Double num;
    
    /**
     * @brief Normalized numeric value in the range [0, 1].
     * 
     * This value will be null until a normalization is performed, in which case 
     * the value will be computed using a min-max (value - min) / (max - min)
     */
    private Double normalized_num;

    /**
     * @brief Constructs a NumericResponse with the given numeric value.
     * @param num The numeric value of the response.
     * @param u Username associated with the response.
     */
    public NumericResponse(Double num, String u) {
        this.num = num;
        this.normalized_num = null;
        this.username = u;
    }

    /**
     * @brief Calculates the normalized distance between this & response r.
     * @param r is another Response to compare with.
     * @return The computed distance as a normalized Double.
     */
    @Override
    public Double calculateDistance(Response r) {
        if (!(r instanceof NumericResponse)) {
            throw new AppExceptions.TypeRuntimeException();
            // The class that calls calculateDistance must handle this exception
        }
        Double r2 = ((NumericResponse) r).normalized_num;
        if (this.normalized_num == null && r2 == null) {
            return 0.0;
        }
        if (this.normalized_num == null) {
            return Math.abs(r2);
        }
        if (r2 == null) {
            return Math.abs(this.normalized_num);
        }

        return Math.abs(this.normalized_num - r2);
    }

    /**
     * @brief Computes a representative mean response from a set of responses. The
     *        representative response is the one with the smallest total distance
     *        to all other candidates (medoid approach).
     * @param candidates A ArrayList of Response objects to consider.
     * @return The most representative Response from the
     *         candidates.
     */
    @Override
    public Response createMeanResponse(ArrayList<Response> candidates) {
        // Convert ArrayList<Response> to ArrayList<NumericResponse>
        ArrayList<NumericResponse> c = new ArrayList<>();
        for (Response r : candidates) {
            if (!(r instanceof NumericResponse)) {
                throw new AppExceptions.TypeRuntimeException();
                // The class that calls calculateDistance must handle this exception
            }
            c.add((NumericResponse) r);
        }
        int n = c.size(), min = 0;
        ArrayList<Double> totalDistances = computeTotalDistances(c);
        Double minSum = totalDistances.get(0);
        for (int i = 1; i < n; i++) {
            if (totalDistances.get(i) < minSum) {
                minSum = totalDistances.get(i);
                min = i;
            }
        }
        return c.get(min);
    }

    /**
     * @brief Returns the numerical value of this response.
     * @return The numeric value as a Double.
     */
    @Override
    public Double getNum() {
        return num;
    }

    /**
     * @brief Returns the numerical value of the response being normalized.
     * @return The numeric value normalized as a Double.
     */
    @Override
    public Double getNormalizedNum() {
        return normalized_num;
    }

    /**
     * @brief Sets the normalized value of this numeric response.
     *        Normalization maps the value to the range [0, 1] based on the
     *        maximum and minimum values of all responses for the question.
     * @param max The maximum numeric value among all responses.
     * @param min The minimum numeric value among all responses.
     */
    @Override
    public void setNormalizedNum(Double max, Double min) {
        if (this.num != null) {
            if (max.equals(min)) {
                this.normalized_num = 0.0;
            } else {
                this.normalized_num = (this.num - min) / (max - min);
            }
        }
    }

    /**
     * @brief Auxiliar function that computes the sum of distances from each
     *        NumericResponse to all others.
     *        It is used by createMeanResponse.
     * @param c A ArrayList of NumericResponse objects.
     * @return An array of doubles, where each element is the total distance of
     *         the corresponding response to all others.
     */
    private ArrayList<Double> computeTotalDistances(ArrayList<NumericResponse> c) {
        int n = c.size();
        ArrayList<Double> totalDistances = new ArrayList<Double>(n);
        // Computes the sum of the distances from each response
        for (int i = 0; i < n; i++) {
            NumericResponse ri = c.get(i);
            Double sum = 0.;
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    continue;
                }
                NumericResponse rj = c.get(j);
                sum += ri.calculateDistance(rj);
            }
            totalDistances.add(sum); // before totalDistances.set(i, sum)
        }
        return totalDistances;
    }

    /**
     * @brief Returns the number that corresponds to the response as an String
     * @return the Double num but as an String
     */
    @Override
    public String getPrintable() {
        return this.username + ": " + this.num;
    }

    /**
     * @brief Converts the numeric response to its json string representation.
     * @return Json string representation of the numeric response.
     */
    @Override
    public String toJson() {
        // \" --> writes a "
        return "{"
                    + "\"type\":\"NumericResponse\","
                    + "\"username\":\"" + (username != null ? username : "") + "\"," 
                    + "\"value\":" + (num != null ? num : "null") + "," 
                    + "\"normalized\":" + (normalized_num != null ? normalized_num : "null") +
               "}";
    }
}
package domain;

import java.util.ArrayList;


/**
 * @file TextResponse.java
 * @class TextResponse
 * @brief Represents a textual response to a question.
 * * This class allows calculating the distance between two text responses,
 * and computing a mean response from a set of candidate responses.
 * @author Kevin Moreno, Alex Llamas
 */
public class TextResponse extends Response {
    /**
     * @brief The correspoding String of the Response
     */
    private String text;

    /**
     * @brief Normalized version of the text.
     * * Normalization implies converting to lowercase, removing punctuation
     * and special character, reducing spaces and triming it at the end.
     * Also for MultipleChoiceQuestion this will be a string of '0' and '1'.
     */
    private String normalizedText;

    /**
     * @brief Constructs a TextResponse with the given text and username.
     * @param text The textual content of the response.
     * @param u    Username of the responder.
     */
    public TextResponse(String text, String u) {
        this.text = text;
        this.normalizedText = normalize(text);
        this.username = u;
    }
 
    /**
     * @brief Returns the textual content of this response.
     * @return The text as a String.
     */
    public String getText() {
        return text;
    }

    /**
     * @brief Returns the normalized textual content of this response.
     * @return The normalizedText as a String.
     */
    public String getNormalizedText() {
        return normalizedText;
    }

    /**
     * @brief Sets the normalized text as t.
     */
    public void setNormalizedText(String t) {
        normalizedText = t;
    }

    /**
     * @brief Normalizes the input text by converting to lowercase, removing
     * punctuation and special characters, and trimming whitespace.
     * The normalized text contains only lowercase letters, numbers and
     * spaces.
     * @param text The text to normalize.
     * @return The normalized text as a String. Returns empty string if input is
     * null.
     */
    private String normalize(String text) {
        if (text == null) {
            return "";
        }
        text = text.toLowerCase();
        // delete special characters
        text = text.replaceAll("[^a-z0-9\\s]", "");
        // delete white spaces
        text = text.replaceAll("\\s+", " ");
        // delete border white spaces
        text = text.trim();
        return text;
    }

    /**
     * @brief Calculates the distance between this response and another response.
     * @param r Another Response to compare with.
     * @return The computed distance as a Double.
     */
    @Override
    public Double calculateDistance(Response r) {
        if (!(r instanceof TextResponse)) {
            throw new AppExceptions.TypeRuntimeException();
            // The class that calls calculateDistance must handle this exception
        }

        String s1 = this.normalizedText;
        String s2 = ((TextResponse) r).normalizedText;
        // For multiple-choice binary strings, if one side is null, treat it as zeros
        if (s1 == null && s2 != null && s2.matches("[01]+")) {
            s1 = "0".repeat(s2.length());
        }
        if (s2 == null && s1 != null && s1.matches("[01]+")) {
            s2 = "0".repeat(s1.length());
        }
        // Fallback: avoid nulls in generic text comparison
        if (s1 == null)
            s1 = "";
        if (s2 == null)
            s2 = "";
        return distance(s1, s2);
    }

    /**
     * @brief Computes a representative ("mean") response from a set of candidate
     * responses.
     * The representative response is the one with the smallest total
     * distance
     * to all other candidates (medoid approach)
     * @param candidates A ArrayList of Response objects to consider.
     * @return The most representative Response from the candidates.
     */
    @Override
    public Response createMeanResponse(ArrayList<Response> candidates) {
        // Convert ArrayList<Response> to ArrayList<TextResponse>
        ArrayList<TextResponse> c = new ArrayList<>();
        for (Response r : candidates) {
            if (!(r instanceof TextResponse)) {
                throw new AppExceptions.TypeRuntimeException();
                // The class that calls createMeanResponse must handle this exception
            }
            c.add((TextResponse) r);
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
        // The mean response will be the one that is closest to the rest
        return c.get(min);
    }

    /**
     * @brief Auxiliar function that computes the distance between two strings.
     * The distance is computed as the different characters from the words.
     * It is used by calculateDistance
     * @param r1 First string.
     * @param r2 Second string.
     * @return The computed distance as a Double.
     */
    private Double distance(String r1, String r2) {
        // Detectar si son strings binarios (respuestas de multiple choice)
        if (r1.matches("[01]+") && r2.matches("[01]+")) {
            return hammingDistance(r1, r2);
        }
        return levenshteinDistance(r1, r2);
    }

    /**
     * @brief Computes the normalized Hamming distance between two strings.
     * @param r1 First string.
     * @param r2 Second string.
     * @return Normalized Hamming distance in the range [0, 1].
     */
    private Double hammingDistance(String r1, String r2) {
        if (r1.length() != r2.length()) {
            return 1.0;
        }
        Double differences = 0.;
        for (int i = 0; i < r1.length(); i++) {
            if (r1.charAt(i) != r2.charAt(i)) {
                differences++;
            }
        }
        return differences / r1.length();
    }

    /**
     * @brief Auxiliary function that computes the Levenshtein distance between two
     * strings.
     * The distance is defined as the minimum number of single-character
     * operations (insertions, deletions, or substitutions)
     * required to transform one string into the other.
     * @param r1 The first string.
     * @param r2 The second string.
     * @return The computed distance as a Double.
     */
    private Double levenshteinDistance(String r1, String r2) {
        int n = r1.length();
        int m = r2.length();
        // special cases
        if (n == 0 && m == 0) {
            return 0.0;
        } else if (n == 0 || m == 0) {
            return 1.0;
        }
        // represents the minimum case to convert one string to another (including empty
        // string, this is why +1). Initially we are in the worst case
        double[][] dp = new double[n + 1][m + 1];
        for (int i = 0; i <= n; ++i) {
            for (int j = 0; j <= m; ++j) {
                if (i == 0) {
                    // if r1 is empty, we will need the number of characters of r2 already seen
                    dp[i][j] = j;
                } else if (j == 0) {
                    // if r2 is empty, we will need the number of characters of r1 already seen
                    dp[i][j] = i;
                } else {
                    // p[i - 1][j] + 1 --> eliminate a character from r1
                    // dp[i][j - 1] + 1 --> add a character to r1
                    // dp[i - 1][j - 1] + costOfSubstitution(r1.charAt(i - 1), r2.charAt(j - 1)) -->
                    // substitution
                    dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                            dp[i - 1][j - 1] + costOfSubstitution(r1.charAt(i - 1), r2.charAt(j - 1)));
                }
            }
        }
        Double lev = dp[n][m];
        Double diff = (double) Math.abs(n - m);
        Double denom = Math.max(n, m) - diff;
        if (denom == 0) return 0.0;
        return (lev - diff) / denom;
    }

    /**
     * @brief Auxiliary function that calculates the cost of substitution between
     * two characters.
     * @param x The first character.
     * @param y The second character.
     * @return 0 if the characters are equal, 1 otherwise.
     */
    private int costOfSubstitution(char x, char y) {
        if (x == y) {
            return 0;
        } else {
            return 1;
        }
    }

    /**
     * @brief Auxiliar function that computes the sum of distances from each
     * TextResponse to all others.
     * It is used by createMeanResponse
     * @param c A ArrayList of TextResponse objects.
     * @return An array of doubles, where each element is the total distance of
     * the corresponding response to all others.
     */
    private ArrayList<Double> computeTotalDistances(ArrayList<TextResponse> c) {
        int n = c.size();
        ArrayList<Double> totalDistances = new ArrayList<Double>(n);
        // Computes the sum of the distances from each response
        for (int i = 0; i < n; i++) {
            TextResponse ri = c.get(i);
            Double sum = 0.;
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    continue;
                }
                TextResponse rj = c.get(j);
                sum += ri.calculateDistance(rj);
            }
            totalDistances.add(sum); // before totalDistances.set(i, sum)
        }
        return totalDistances;
    }

    /**
     * @brief Returns the text that corresponds to the response
     * @return An String that is the text of the response
     */
    @Override
    public String getPrintable() {
        return this.username + ": " + this.text;
    }

    /**
     * @brief Converts the TextResponse to its string representation.
     * @return A string representation of the response.
     */
    @Override
    public String toString() {
        // n-options
        if (normalizedText != null && !normalizedText.isEmpty() && normalizedText.matches("[01]+")) {
            return normalizedText;
        }
        // text
        if (text != null && !text.isEmpty()) {
            return text;
        }
        if (normalizedText != null && !normalizedText.isEmpty()) {
            return normalizedText;
        }
        return "";
    }
    
    /**
     * @brief Converts the TextResponse to its json representation.
     * @return A json representation of the response.
     */
    @Override
    public String toJson() {
        return "{" 
                    + "\"type\":\"TextResponse\","
                    + "\"username\":\"" + (username != null ? username : "") + "\","
                    + "\"text\":\"" + (text != null ? text.replace("\"", "\\\"") : "") + "\","
                    + "\"normalized\":\"" + (normalizedText != null ? normalizedText : "") + "\"" + 
                "}";
    }
}
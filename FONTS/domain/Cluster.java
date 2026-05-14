package domain;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

/**
 * @file Cluster.java
 * @class Cluster
 * @brief Abstract base class that implements shared utilities for clustering
 *        responders.
 *
 *        This class holds a collection of responders (each responder is modeled
 *        as a ArrayList<Response>)
 *        and provides common distance computations, centroid generation helpers
 *        and evaluation utilities
 *        used by concrete clustering algorithms implemented in subclasses.
 * 
 * @author Kevin Moreno Hidalgo, Victor Ariño, Roc Codina
 */
public abstract class Cluster {
    /**
     * @brief Unique identifier of the cluster generated at construction time.
     */
    private UUID id;

    /**
     * @brief Holds all responders in the cluster; each responder is a list of
     *        Response objects.
     */
    protected ArrayList<ArrayList<Response>> responses;

    /**
     * @brief Specifies the number of centroids/prototypes (k) for the clustering
     *        algorithm.
     */
    private int k; // Number of prototypes generated

    /**
     * @brief Stores the clustering result as a list of Prototype objects.
     */
    protected ArrayList<Prototype> result;

    /**
     * @brief Execution time of the clustering process in milliseconds.
     */
    protected Double executionTimeMs;

    /**
     * @brief Date when this cluster object was instantiated.
     */
    private LocalDateTime creationDate;

    /**
     * @brief Stores the Silhouette coefficient to measure clustering quality.
     */
    protected Double silhouetteScore;

    /**
     * @brief String representing the type of clustering algorithm used (e.g.,
     *        k-means, k-medoids).
     */
    protected String type;

    /**
     * @brief Determines the weight of the question, if not defined it has a default value of 1 on all positions.
     */
    private ArrayList<Double> weight;

    /**
     * @brief Strategy used to initialize centroids.
     */
    protected ClusterStrat strat;

    /**
     * @brief Image of the cluster.
     */
    private BufferedImage clusterImage;

    /**
     * @brief Protected constructor used exclusively by Builder.
     * @param builder Builder instance containing all configuration.
     */
    protected Cluster(Builder builder) {
        this.responses = Objects.requireNonNull(builder.responses, AppExceptions.NULL_RESPONSES);
        if (responses.isEmpty()) throw new AppExceptions.EmptyResponsesException();
        if (responses.get(0).isEmpty()) throw new AppExceptions.EmptyResponsesException();
        
        int numQuestions = responses.get(0).size();
        
        // Validate that all responders have the same number of questions
        for (ArrayList<Response> r : responses) {
            if (r.size() != numQuestions) {
                throw new AppExceptions.InvalidSurveyException();
            }
        }
        
        // Validate that all responses for each question are of the same type
        for (int i = 0; i < numQuestions; i++) {
            Class<?> expectedType = responses.get(0).get(i).getClass();
            for (int j = 1; j < responses.size(); j++) {
                Response currentResponse = responses.get(j).get(i);
                if (!expectedType.equals(currentResponse.getClass())) {
                    throw new AppExceptions.ResponseTypeMismatchException(
                        i, 
                        expectedType.getSimpleName(), 
                        currentResponse.getClass().getSimpleName(), 
                        j
                    );
                }
            }
        }
        
        // Set weights
        if (builder.weight == null || builder.weight.size() != numQuestions)
            this.weight = new ArrayList<>(Collections.nCopies(numQuestions, 1.0));
        else this.weight = builder.weight;

        // Initialize metadata
        this.id = UUID.randomUUID();
        this.result = new ArrayList<>();
        this.creationDate = LocalDateTime.now();
        this.executionTimeMs = 0.0;
        this.silhouetteScore = 0.0;
        this.clusterImage = null;

        // Set strategy (priority: strat > strategyType > default)
        if (builder.strat != null) this.strat = builder.strat;
        else if (builder.strategyType != null) this.strat = ClusterStratType.createStrategy(builder.strategyType);
        else this.strat = new StratRandom(); // default

        // Validate k range
        int minK = 1;
        int maxK = this.responses.size();
        if (builder.k < minK || builder.k > maxK) {
            throw new AppExceptions.InvalidKRangeException(builder.k, minK, maxK);
        }
        this.k = builder.k;
    }

    /**
     * @class Builder
     * @brief Builder pattern for constructing Cluster objects with optional parameters.
     */
    public static class Builder {
        // Required parameters
        private ArrayList<ArrayList<Response>> responses;
        private int k = 2; // default value

        // Optional parameters
        private ArrayList<Double> weight = null;
        private ClusterStrat strat = null;
        private Integer strategyType = null; // 0=RANDOM, 1=PLUS_PLUS

        /**
         * @brief Set the responses matrix (required).
         * @param responses Collection of responders.
         * @return This builder instance for chaining.
         */
        public Builder responses(ArrayList<ArrayList<Response>> responses) {
            this.responses = responses;
            return this;
        }

        /**
         * @brief Set the number of clusters (required).
         * @param k Number of prototypes to generate.
         * @return This builder instance for chaining.
         */
        public Builder k(int k) {
            this.k = k;
            return this;
        }

        /**
         * @brief Set custom weights for questions (optional).
         * @param weight Weight values for each question.
         * @return This builder instance for chaining.
         */
        public Builder weight(ArrayList<Double> weight) {
            this.weight = weight;
            return this;
        }

        /**
         * @brief Set initialization strategy directly (optional).
         * @param strat ClusterStrat implementation.
         * @return This builder instance for chaining.
         * @note If both strategy() and strategyType() are called, the last one takes precedence.
         */
        public Builder strategy(ClusterStrat strat) {
            this.strat = strat;
            this.strategyType = null; // override strategyType if both are set
            return this;
        }

        /**
         * @brief Set initialization strategy by integer code (optional).
         * @param strategyType Strategy code:
         *                     - 0 (ClusterStratType.RANDOM): Random initialization
         *                     - 1 (ClusterStratType.PLUS_PLUS): K-means++ initialization
         * @return This builder instance for chaining.
         * @note If both strategy() and strategyType() are called, the last one takes precedence.
         */
        public Builder strategyType(int strategyType) {
            this.strategyType = strategyType;
            this.strat = null; // override strat if both are set
            return this;
        }

        /**
         * @brief Set initialization strategy using enum (optional).
         * @param stratType ClusterStratType enum value (RANDOM or PLUS_PLUS).
         * @return This builder instance for chaining.
         */
        public Builder strategyType(ClusterStratType stratType) {
            this.strategyType = stratType.getValue();
            this.strat = null;
            return this;
        }

        /**
         * @brief Build the Cluster instance.
         * @return Constructed Cluster object.
         */
        public Cluster build() {
            throw new AppExceptions.AbstractClusterInstantiationException();
        }
    }

    // Getters

    /**
     * @brief Get the matrix of responses.
     * @return ArrayList of ArrayList of Response objects representing all responses.
     */
    public ArrayList<ArrayList<Response>> getResponses() {
        return this.responses;
    }

    /**
     * @brief Get the unique identifier of this cluster.
     * @return UUID identifier assigned at construction time.
     */
    public UUID getId() {
        return this.id;
    }

    /**
     * @brief Get the type of this cluster.
     * @return The String that corresponds to the type of the cluster
     */
    public String getType() {
        return this.type;
    }

    /**
     * @brief Get the k of the cluster
     * @return int corresponding to the k of the cluster
     */
    public int getK() {
        return this.k;
    }

    /**
     * @brief Get the computed clustering result.
     * @return ArrayList of Prototype objects representing the clustering result.
     */
    public ArrayList<Prototype> getResult() {
        return this.result;
    }

    /**
     * @brief Get the execution time of the last clustering computation.
     * @return Time spent computing the clustering result in milliseconds.
     */
    public Double getExecutionTimeMs() {
        return this.executionTimeMs;
    }

    /**
     * @brief Get the creation date of this cluster object.
     * @return LocalDateTime representing when this cluster was instantiated.
     */
    public LocalDateTime getCreationDate() {
        return this.creationDate;
    }

    /**
     * @brief Get the Silhouette quality score of the clustering result.
     * @return Silhouette coefficient in range [-1, 1], where higher values indicate
     *         better clustering quality.
     */
    public Double getSilhouetteScore() {
        return this.silhouetteScore;
    }

    /**
     * @brief Set the clustering strategy to be used.
     * @param strat The ClusterStrat strategy to set.
     */
    public void setStrat(ClusterStrat strat) {
        this.strat = strat;
    }

    /**
     * @brief Get the current clustering strategy.
     * @return The ClusterStrat strategy being used.
     */
    public ClusterStrat getStrat() {
        return this.strat;
    }

    /**
     * @return Total sum of the weights of every question
     */
    private static Double getTotalWeight(ArrayList<Double> w) {
        Double total = 0.;
        for (Double d : w) total += d;
        return total;
    }

    /**
     * @brief Calculate the average per-question distance between two responders.
     *
     *        The responders are compared position-wise. It sums the per-question
     *        distances (delegated to Response.calculateDistance) and returns the
     *        average.
     *
     * @pre r1 and r2 have the same size and same response types in the correct order
     * @pre w has the same size as r1 and r2
     * @param r1 First responder (ArrayList of Response objects).
     * @param r2 Second responder (ArrayList of Response objects).
     * @param w  Weight of the responses
     * @return Average distance between r1 and r2 in [0, 1]
     */
    public static Double calculateDistance(ArrayList<Response> r1, ArrayList<Response> r2, ArrayList<Double> w) {
        if (r1.isEmpty() || r2.isEmpty() || w.isEmpty()) 
            throw new AppExceptions.EmptyRespondersException();
        
        Double result = 0.;
        for (int i = 0; i < r1.size(); ++i) {
            result += r1.get(i).calculateDistance(r2.get(i)) * w.get(i);
        }
        return result / getTotalWeight(w);
    }

    /**
     * @brief Calculate the average per-question distance between two responders.
     *
     *        Delegates to the weighted version using the cluster's internal weight array.
     *
     * @pre r1 and r2 have the same size and same response types in the correct order
     * @param r1 First responder (ArrayList of Response objects).
     * @param r2 Second responder (ArrayList of Response objects).
     * @return Average distance between r1 and r2 in [0, 1]
     */
    public Double calculateDistance(ArrayList<Response> r1, ArrayList<Response> r2) {
        return calculateDistance(r1, r2, this.weight);
    }

    /**
     * @brief Build a synthetic "mean" responder from a cluster of responders.
     *
     *        For each question index i, collects the Response objects from every
     *        responder in the
     *        provided cluster and delegates to Response.createMeanResponse(...) to
     *        obtain a
     *        representative Response for that question. The resulting
     *        ArrayList<Response> represents
     *        a synthetic responder whose answers are the per-question means.
     *
     * @param cluster A collection of responders (each responder is a
     *                ArrayList<Response>).
     * @return A ArrayList<Response> representing the synthetic mean responder
     */
    public static ArrayList<Response> createMeanResponder(ArrayList<ArrayList<Response>> cluster) {
        if (cluster.isEmpty()) return new ArrayList<>();

        int nQuestions = cluster.get(0).size();
        ArrayList<Response> meanResponses = new ArrayList<>(nQuestions);

        for (int i = 0; i < nQuestions; ++i) {
            ArrayList<Response> candidates = new ArrayList<>(cluster.size());
            for (ArrayList<Response> owner : cluster)
                candidates.add(owner.get(i));
            Response representative = candidates.get(0).createMeanResponse(candidates);
            meanResponses.add(representative);
        }
        return meanResponses;
    }

    /**
     * @brief Find the closest real responder (centroid) from a set to a target
     *        responder.
     *
     *        Uses calculateDistance to compute distances and returns the centroid
     *        with minimum distance.
     *
     * @param r         Target responder.
     * @param centroids Candidate centroids (real responders).
     * @return The centroid (one of the ArrayLists in centroids) closest to r.
     */
    public ArrayList<Response> findCloserRealResponder(ArrayList<Response> r, ArrayList<ArrayList<Response>> centroids) {
        if (r.isEmpty() || centroids.isEmpty()) throw new AppExceptions.EmptyRespondersException();

        ArrayList<Response> result = centroids.get(0);
        Double minDist = calculateDistance(r, result);

        for (int i = 1; i < centroids.size(); ++i) {
            ArrayList<Response> responder = centroids.get(i);
            Double dist = calculateDistance(r, responder);
            if (dist < minDist) {
                result = responder;
                minDist = dist;
            }
        }
        return result;
    }

    /**
     * @brief Calculate clusters and prototypes.
     *
     *        Concrete subclasses implement this method to perform clustering (e.g.,
     *        k-means,
     *        k-medoids, k-means++). The returned ArrayList<Prototype> contains the
     *        clusters,
     *        where each Prototype encapsulates its centroid and member responders.
     *
     */
    public abstract void calculate();

    /**
     * @brief Compute the total intra-cluster squared distance (WCSS).
     *
     *        Calculates the Within-Cluster Sum of Squares by summing the squared
     *        Euclidean distances between each responder and its assigned cluster
     *        centroid across all prototypes. This metric measures cluster
     *        compactness:
     *        lower values indicate tighter, more cohesive clusters.
     * 
     * @param prototypes ArrayList of Prototype objects representing the current
     *                   clustering configuration.
     * @return Total WCSS value (sum of squared distances within all clusters).
     * @throws AppExceptions.TypeException If distance calculation encounters type
     *                                     mismatches between responses.
     * @throws AppExceptions.EmptyPrototypesException If the prototype is empty
     * @post return >= 0.0
     */
    private Double computeIntraClusterDistance(ArrayList<Prototype> prototypes) {
        if (prototypes.isEmpty()) throw new AppExceptions.EmptyPrototypesException();
        
        Double total = 0.0;
        for (Prototype p : prototypes) {
            ArrayList<Response> centroid = p.getCentroid();
            for (ArrayList<Response> r : p.getResponders()) {
                Double dist = calculateDistance(r, centroid);
                total += dist * dist;
            }
        }
        return total;
    }

    /**
     * @brief Logarithmic (binary) search for the local maximum of the silhouette score between leftK and rightK.
     *
     * This method recursively searches for the value of k that yields the highest silhouette score
     * within the interval [leftK, rightK] using a binary search approach. It avoids recalculating k values
     * already present in visitedK by using a cache. In case of ties, the smallest k is preferred.
     *
     * @param leftK The lower bound of the k interval (inclusive).
     * @param rightK The upper bound of the k interval (inclusive).
     * @param visitedK Map caching silhouette scores for each k already evaluated.
     * @return The k value with the highest silhouette score found in the interval. If there are ties, returns the smallest k.
     */
    private int logaritmicMaxSearch(int leftK, int rightK, Map<Integer, Double> visitedK) {
        int midK = (leftK + rightK) / 2;
        double leftQuality = visitedK.computeIfAbsent(leftK, k -> { this.k = k; calculate(); return this.silhouetteScore; });
        double rightQuality = visitedK.computeIfAbsent(rightK, k -> { this.k = k; calculate(); return this.silhouetteScore; });
        double midQuality = visitedK.computeIfAbsent(midK, k -> { this.k = k; calculate(); return this.silhouetteScore; });

        // Find the best quality and the smallest k with that quality
        if (rightK - leftK <= 2) {
            double bestQuality = leftQuality;
            int bestK = leftK;
            if (midQuality > bestQuality) {
                bestQuality = midQuality;
                bestK = midK;
            }
            if (rightQuality > bestQuality) {
                bestQuality = rightQuality;
                bestK = rightK;
            }
            return bestK;
        }

        // We found a max in between
        if (leftQuality < midQuality && midQuality > rightQuality) {
            int leftBest = logaritmicMaxSearch(leftK, midK, visitedK);
            int rightBest = logaritmicMaxSearch(midK, rightK, visitedK);
            double leftBestQ = visitedK.get(leftBest);
            double rightBestQ = visitedK.get(rightBest);
            if (rightBestQ > leftBestQ) return rightBest;
            return leftBest;
        }
        if (leftQuality < midQuality && midQuality < rightQuality) return logaritmicMaxSearch(midK, rightK, visitedK);
        return logaritmicMaxSearch(leftK, midK, visitedK);
    }

    /**
     * @brief Exponential search for the best silhouette score in one direction.
     *
     * This method searches for the best silhouette score by moving in one direction (increasing or decreasing k)
     * with exponentially increasing steps when ties are found. It updates the visitedK map with each evaluated k.
     *
     * @param iniK Initial k value to start the search from.
     * @param direction true for positive increments (increasing k), false for negative increments (decreasing k).
     * @param visitedK Map caching silhouette scores for each k already evaluated.
     * @return The k value with the highest silhouette score found in the search direction. In case of ties, returns the smallest k.
     */
    private int exponentialMaxSearch(int iniK, boolean direction, Map<Integer, Double> visitedK) {
        double bestQuality = visitedK.computeIfAbsent(iniK, k -> { this.k = k; calculate(); return this.silhouetteScore; });
        int bestK = iniK;
        int steps = (direction)? 1 : -1;  // we start at 1 and we exponentiate if we obtain the same quality
        boolean cont = true;
        int actualK = bestK;
        while (cont) {
            actualK += steps;
            if (direction) actualK = Math.min(actualK, responses.size());   // steps positivos
            if (!direction) actualK = Math.max(actualK, 1);   // steps negativos
            if (visitedK.containsKey(actualK)) return bestK;
            double actualQuality = visitedK.computeIfAbsent(actualK, k -> { this.k = k; calculate(); return this.silhouetteScore; });
            if (actualQuality == bestQuality) {
                if (actualK < bestK) bestK = actualK;
                steps *= 2;
                cont = true;
            }
            else if (actualQuality > bestQuality) {
                bestQuality = actualQuality;
                bestK = actualK;
                cont = true;
            }
            else {  // actualQuality < bestQuality
                cont = false;
                // Only to find the lowest K
                if (steps < -1) return logaritmicMaxSearch(actualK, bestK, visitedK);
            }
        }
        return bestK;
    }

    /**
     * @brief Find the closest local maximum of the silhouette score starting from a given k value.
     *
     * Explores both directions (incrementing and decrementing k) from the starting point
     * to find a local maximum based on the silhouette score. Stops when no improvement
     * is found in either direction. Updates the visitedK map to avoid redundant calculations.
     *
     * @param startK The starting k value from which to search for a local maximum.
     * @param visitedK Map caching silhouette scores for each k already evaluated.
     * @return The k value corresponding to the closest local maximum found.
     */
    private int findCloserMax(int startK, Map<Integer, Double> visitedK) {
        int rightK = exponentialMaxSearch(startK + 1, true, visitedK);
        double rightKQuality = visitedK.get(rightK);
        int leftK = exponentialMaxSearch(startK, false, visitedK);
        double leftKQuality = visitedK.get(leftK);
        return (leftKQuality < rightKQuality)? rightK : leftK;    // we prioritize low K
    }

    /**
     * @brief Find an "optimal" k using hill climbing with multiple random restarts.
     *
     * This method attempts to find the globally optimal k (number of clusters) by performing multiple
     * random restarts of a local search (hill climbing). The first iteration always starts from k=1.
     * Subsequent iterations use random starting points. From each starting point, it uses findCloserMax
     * to find the nearest local maximum by exploring both directions (increasing and decreasing k).
     * The method returns the k with the globally best silhouette score found across all local maxima.
     *
     * @param numRestarts Number of random starting points for hill climbing (the first is always k=1).
     * @return The selected optimal k value (the one with the highest silhouette score; in case of ties, the smallest k).
     */
    private int setOptimalK(int numRestarts) {
        if (this.responses.isEmpty()) throw new AppExceptions.EmptyResponsesException();
        
        final int MAX_K = this.responses.size();
        
        // Track visited k values
        Map<Integer, Double> visitedK = new HashMap<>();
        
        // Global best across all restarts
        Double globalBestQuality = Double.NEGATIVE_INFINITY;
        int optimalK = 1;
        
        // Random generator for subsequent iterations
        Random rand = new Random(0);
        
        for (int restart = 0; restart < numRestarts; restart++) {
            int startK;
            
            // First iteration: always start at k=1
            if (restart == 0) startK = 1;
            else {
                // Subsequent iterations: random start between 1 and MAX_K
                startK = 1 + rand.nextInt(MAX_K);
                
                // Skip if already visited
                if (visitedK.containsKey(startK)) {
                    continue;
                }
            }
            
            // Find local maximum from this starting point
            int localMaxK = findCloserMax(startK, visitedK);
            double localMaxQuality = visitedK.get(localMaxK);
            // Update global best if this local maximum is better or is the same but the k value is lower
            if (globalBestQuality < localMaxQuality || 
                (globalBestQuality == localMaxQuality && localMaxK < optimalK)) {
                globalBestQuality = localMaxQuality;
                optimalK = localMaxK;
            }
        }
        
        // Set the best result found
        this.k = optimalK;
        calculate();    // establish all the parameters correctly
        return this.k;
    }
    
    /**
     * @brief Default variant of setOptimalK using 5 random restarts.
     *
     * Calls setOptimalK with 5 random restarts to select the optimal k value.
     *
     * @return The optimal k value selected.
     */
    public int setOptimalK() {
        return setOptimalK(5);
    }

    /**
     * @brief Compute the average Silhouette coefficient for evaluating clustering quality.
    *
    * The Silhouette score s(i) for a data point i is calculated as:
    * s(i) = (b(i) - a(i)) / max(a(i), b(i))
    *
    * where:
    * - a(i): Average distance from i to all other points in the same cluster (Cohesion).
    * - b(i): Smallest average distance from i to all points in any other cluster (Separation).
    *
    * The global score is the mean of all s(i), in the range [-1, 1], where higher values indicate better separation.
    *
    * Special case handling (Rousseeuw convention):
    * - Single cluster (k=1): returns 0.0 (undefined).
    * - Singleton cluster (cluster size = 1): s(i) is explicitly set to 0.0 to avoid artificial inflation of the score when k is too high (avoiding s(i)=1.0).
    *   If the cluster has only one element, s(i) = 0.0 is assigned and the responder is counted, skipping the full calculation.
    *
    * @param prototypes ArrayList of computed Prototype objects.
    * @return The mean Silhouette score in the range [-1, 1].
    * @throws AppExceptions.EmptyResponsesException if responses is empty
     */

    private Double computeSilhouetteScore(ArrayList<Prototype> prototypes) {
        if (this.responses.isEmpty()) throw new AppExceptions.EmptyResponsesException();
        
        // Special case: k < 2, Silhouette is undefined or 0.0
        if (prototypes.size() < 2) return 0.0; 
        
        Double totalSilhouette = 0.0;
        int totalResponders = 0;

        // Iterate through all clusters
        for (Prototype currentPrototype : prototypes) {
            ArrayList<ArrayList<Response>> currentResponders = currentPrototype.getResponders();

            if (currentResponders.isEmpty()) continue;

            int clusterSize = currentResponders.size();
            
            for (ArrayList<Response> responder : currentResponders) {
                
                // --- ROUSSEEUW CONVENTION FOR SINGLETONS ---
                // If the cluster contains only one element, set s(i) = 0.0
                // Count the responder and skip the full silhouette calculation to avoid artificial score inflation.
                if (clusterSize == 1) {
                    totalResponders++;
                    continue; 
                }

                // --- a(i): intra-cluster cohesion (Average distance within the cluster) ---
                Double a = 0.0;
                
                // Calculation is safe because we already checked clusterSize > 1
                for (ArrayList<Response> other : currentResponders) {
                    // Check if 'responder' is the same object as 'other'
                    if (responder == other) continue; 
                    a += calculateDistance(responder, other);
                }
                a /= (clusterSize - 1);

                // --- b(i): nearest-cluster separation (Min average distance to nearest neighbor cluster) ---
                Double b = Double.MAX_VALUE;
                
                for (Prototype otherPrototype : prototypes) {
                    if (otherPrototype == currentPrototype) continue;
                    
                    ArrayList<ArrayList<Response>> otherResponders = otherPrototype.getResponders();
                    if (otherResponders.isEmpty()) continue;

                    Double distSum = 0.0;
                    for (ArrayList<Response> otherResp : otherResponders) {
                        distSum += calculateDistance(responder, otherResp);
                    }
                    
                    Double meanDist = distSum / otherResponders.size();
                    if (meanDist < b) b = meanDist;
                }

                // --- s(i): silhouette coefficient ---
                Double s;
                
                // Case 1: No other non-empty cluster found (shouldn't happen if prototypes.size() > 1)
                if (b == Double.MAX_VALUE) { 
                    s = 0.0; 
                } 
                // Case 2: Both distances are zero (e.g., highly compressed data, rare edge case)
                else if (a == 0.0 && b == 0.0) {
                     s = 0.0; 
                }
                // Standard calculation: s = (b - a) / max(a, b)
                else {
                    s = (b - a) / Math.max(a, b);
                }

                totalSilhouette += s;
                totalResponders++;
            }
        }

        // Avoid division by zero if all clusters were empty
        if (totalResponders == 0) return 0.0;

        return totalSilhouette / totalResponders;
    }

    /**
     * @brief Compute the average Silhouette coefficient for evaluating clustering quality.
    */
    protected Double computeSilhouetteScore() {
        this.silhouetteScore = computeSilhouetteScore(this.result);
        return this.silhouetteScore;
    }

     /**
     * @brief Generates a grafic version of the Cluster using PCA to transform it to 2D
     * @return BufferedImage The grafic that represents the cluster
     */
    public BufferedImage generateClusterGrafic() {
        PCA pca = new PCA(responses, weight); 

        if (responses == null || responses.isEmpty()) return null;
        int numQuestions = responses.get(0).size();
        
        double[][] coords;
        double var2D;
        int xAxisQuestion;
        int yAxisQuestion = -1;
        boolean is1D;

        // If only one questions
        if (numQuestions < 2) {
            is1D = true;
            var2D = 1.0; 
            xAxisQuestion = 0; 
            coords = new double[responses.size()][2];
            for (int i = 0; i < responses.size(); ++i) {
                // Y = 0
                coords[i][0] = calculateDistance(responses.get(i), responses.get(0));
                coords[i][1] = 0.0;
            }
        } 
        else {
            coords = pca.transform2D(); 
            var2D = pca.getVarianceExplained2D();
            xAxisQuestion = pca.getXQuestion() + 1;
            yAxisQuestion = pca.getYQuestion() + 1;
            is1D = pca.getIs1D();

            if (is1D) {
                for (int i = 0; i < coords.length; ++i) {
                    coords[i][1] = 0.0;
                }
            }
        }

        // Normalize to draw
        double maxAbsX = 0.0;
        double maxAbsY = 0.0;
        for (double[] c : coords) {
            maxAbsX = Math.max(maxAbsX, Math.abs(c[0]));
            maxAbsY = Math.max(maxAbsY, Math.abs(c[1]));
        }

        if (maxAbsX == 0) maxAbsX = 1;
        if (maxAbsY == 0) maxAbsY = 1;

        for (double[] c : coords) {
            c[0] /= maxAbsX;
            c[1] /= maxAbsY;
        }

        final int sizeCanvas = 2000;
        final int canvasWidth = sizeCanvas;
        final int canvasHeight = sizeCanvas;

        final int topTitleMargin = 120;         // title 
        final int bottomLegendReserved = 360;   // legend
        final int leftMargin = 150;
        final int rightMargin = 150;

        final int plotX = leftMargin;
        final int plotY = topTitleMargin;
        final int plotWidth = canvasWidth - leftMargin - rightMargin;
        final int plotHeight = canvasHeight - topTitleMargin - bottomLegendReserved;

        // Ireate image
        BufferedImage img = new BufferedImage(canvasWidth, canvasHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, canvasWidth, canvasHeight);
        double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        for (double[] c : coords) {
            if (Double.isFinite(c[0])) { minX = Math.min(minX, c[0]); maxX = Math.max(maxX, c[0]); }
            if (Double.isFinite(c[1])) { minY = Math.min(minY, c[1]); maxY = Math.max(maxY, c[1]); }
        }
        if (minX == Double.POSITIVE_INFINITY || maxX == Double.NEGATIVE_INFINITY) { minX = -1; maxX = 1; }
        if (minY == Double.POSITIVE_INFINITY || maxY == Double.NEGATIVE_INFINITY) { minY = -1; maxY = 1; }
        if (Math.abs(maxX - minX) < 1e-9) { maxX = minX + 1.0; minX = minX - 1.0; }
        if (Math.abs(maxY - minY) < 1e-9) { maxY = minY + 1.0; minY = minY - 1.0; }

        double scaleX = (double) plotWidth / (maxX - minX);
        double scaleY = (double) plotHeight / (maxY - minY);
        double scale = Math.min(scaleX, scaleY);
        double xOffset = plotX + (plotWidth - (maxX - minX) * scale) / 2.0;
        double yOffset = plotY + (plotHeight - (maxY - minY) * scale) / 2.0;

        // Axys
        g.setColor(Color.BLACK);
        int x0 = (int) Math.round(xOffset);
        int y0; 
        if (is1D) y0 = (int) Math.round(yOffset + maxY * scale) + 40;
        else      y0 = (int) Math.round(yOffset + (maxY - minY) * scale);
        int xMax = (int) Math.round(xOffset + (maxX - minX) * scale);
        int yMax = (int) Math.round(yOffset);

        g.drawLine(x0, y0, xMax, y0); // X
        if (!is1D) g.drawLine(x0, y0, x0, yMax); // Y
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        for (int t = 0; t <= 10; ++t) {
            int xt = x0 + t * (xMax - x0) / 10;
            double valX = minX + t * (maxX - minX) / 10.0;
            g.drawLine(xt, y0, xt, y0 + 8);
            String txtX = String.format("%.1f", valX);
            g.drawString(txtX, xt - g.getFontMetrics().stringWidth(txtX) / 2, y0 + 30);

            if (!is1D) {
                int yt = y0 - t * (y0 - yMax) / 10;
                double valY = minY + t * (maxY - minY) / 10.0;
                g.drawLine(x0 - 8, yt, x0, yt);
                String txtY = String.format("%.1f", valY);
                g.drawString(txtY, x0 - 12 - g.getFontMetrics().stringWidth(txtY), yt + g.getFontMetrics().getAscent() / 2);
            }
        }

        // Title
        g.setFont(new Font("Arial", Font.BOLD, 32));
        String title;
        if (is1D) {
            title = String.format("PCA Cluster (Variance of Q_%d: %.1f%%) [Only one relevant question]", xAxisQuestion, var2D * 100.0);
        } else {
            title = String.format("PCA Cluster (Variance of Q_%d + Q_%d: %.1f%%)", xAxisQuestion, yAxisQuestion, var2D * 100.0);
        }
        int titleW = g.getFontMetrics().stringWidth(title);
        g.setColor(Color.BLACK);
        g.drawString(title, (canvasWidth - titleW) / 2, topTitleMargin - 30);

        // The prototypes
        int nPrototypes = result.size();
        Color[] colors = new Color[nPrototypes];
        for (int i = 0; i < nPrototypes; ++i) {
            float hue = (float) i / Math.max(1, (nPrototypes - 1));  
            colors[i] = Color.getHSBColor(hue, 0.85f, 0.95f);        
        }

        // Points
        int pointSize = 22;
        for (int i = 0; i < coords.length; ++i) {
            int proto = 0;
            for (int j = 0; j < result.size(); ++j) {
                if (result.get(j).getResponders().contains(responses.get(i))) {
                    proto = j;
                    break;
                }
            }
            int px = (int) Math.round(xOffset + (coords[i][0] - minX) * scale);
            int py = (int) Math.round(yOffset + (maxY - coords[i][1]) * scale); 
            g.setColor(colors[proto]);
            switch (proto % 4) {
                case 0: // Circle
                    g.fillOval(px - pointSize / 2, py - pointSize / 2, pointSize, pointSize);
                    break;
                case 1: // Squere
                    g.fillRect(px - pointSize / 2, py - pointSize / 2, pointSize, pointSize);
                    break;
                case 2: // Triangle 
                    int half = pointSize / 2;
                    g.fillPolygon(
                        new int[]{px, px - half, px + half},
                        new int[]{py - half, py + half, py + half}, 3 
                    );
                    break;
                default: // Rectagle
                    g.fillRect(px - pointSize / 2, py - (int)(pointSize * 0.65), pointSize, (int)(pointSize * 1.3));
                    break;
            }
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            String uname = responses.get(i).get(0).getUsername();
            g.drawString(uname, px - pointSize, py + pointSize + 6);
        }

        // Legend
        final int legendAreaHeight = bottomLegendReserved - 20;
        final int legendTop = canvasHeight - legendAreaHeight + 20;
        final int legendLeft = leftMargin;
        final int legendRight = canvasWidth - rightMargin;
        final int availableWidth = legendRight - legendLeft;
        final int availableHeight = legendAreaHeight - 20;

        int legendHeight = Math.min(legendAreaHeight, canvasHeight - legendTop) - 10;
        g.setColor(Color.WHITE);
        g.fillRect(legendLeft, legendTop, availableWidth, legendHeight);
        g.setColor(Color.BLACK);
        g.drawRect(legendLeft, legendTop, availableWidth, legendHeight);

        if (nPrototypes == 0) {
            g.dispose();
        }

        int fontSize = 28;
        int shapeSize = 24;
        Font legendFont = new Font("Arial", Font.PLAIN, fontSize);
        g.setFont(legendFont);

        int cols = Math.max(1, Math.min(nPrototypes, availableWidth / 120));
        int rows = (int) Math.ceil((double) nPrototypes / cols);
        int rowHeight;
        int maxTextWidth;

        // We reduce the legend
        while (true) {
            g.setFont(new Font("Arial", Font.PLAIN, fontSize));
            java.awt.FontMetrics fm = g.getFontMetrics();
            maxTextWidth = 0;
            for (int i = 0; i < nPrototypes; ++i) {
                int w = fm.stringWidth("Proto " + (i + 1));
                if (w > maxTextWidth) maxTextWidth = w;
            }
            int cellWidth = maxTextWidth + shapeSize + 40;
            cols = Math.max(1, availableWidth / Math.max(1, cellWidth));
            cols = Math.min(cols, nPrototypes);
            rows = (int) Math.ceil((double) nPrototypes / cols);
            rowHeight = Math.max(fm.getHeight(), shapeSize + 6);
            int neededHeight = rows * rowHeight + 20;

            if (neededHeight <= availableHeight) break;
            fontSize -= 2;
            shapeSize = Math.max(8, shapeSize - 2);
            if (fontSize < 10) { fontSize = 10; shapeSize = 8; break; }
        }
        g.setFont(new Font("Arial", Font.PLAIN, fontSize));
        java.awt.FontMetrics fmFinal = g.getFontMetrics();
        int maxTextWFinal = 0;
        for (int i = 0; i < nPrototypes; ++i) {
            int w = fmFinal.stringWidth("Proto " + (i + 1));
            if (w > maxTextWFinal) maxTextWFinal = w;
        }
        int cellWFinal = maxTextWFinal + shapeSize + 40;
        cols = Math.max(1, availableWidth / Math.max(1, cellWFinal));
        cols = Math.min(cols, nPrototypes);
        int cellHFinal = Math.max(fmFinal.getHeight(), shapeSize + 6);

        int totalLegendWidth = cols * cellWFinal;
        int startX = legendLeft + Math.max(0, (availableWidth - totalLegendWidth) / 2);
        int startY = legendTop + 20;

        for (int idx = 0; idx < nPrototypes; ++idx) {
            int row = idx / cols;
            int col = idx % cols;
            int lx = startX + col * cellWFinal;
            int ly = startY + row * cellHFinal;

            g.setColor(colors[idx]);
            switch (idx % 4) {
                case 0: // Circle
                    g.fillOval(lx - shapeSize/2, ly - shapeSize/2, shapeSize, shapeSize); 
                    break;
                case 1: // Squere
                    g.fillRect(lx - shapeSize/2, ly - shapeSize/2, shapeSize, shapeSize); 
                    break;
                case 2: // Triangle 
                    int half = shapeSize / 2;
                    g.fillPolygon(
                        new int[]{lx, lx - half, lx + half},
                        new int[]{ly - half, ly + half, ly + half}, 3 
                    );
                    break;
                default: // Rectangel 
                    g.fillRect(lx - shapeSize/2, ly - (int)(shapeSize * 0.65), shapeSize, (int)(shapeSize * 1.3)); 
                    break;
            }
            g.setColor(Color.BLACK);
            String label = "Proto " + (idx + 1);
            g.drawString(label, lx + shapeSize + 12, ly + (fmFinal.getAscent() - fmFinal.getDescent()) / 2);
        }

        g.dispose();
        return img;
    }



    /**
     * @brief Convert the cluster information to a json string
     *        representation.
     *
     *        Generates a summary including:
     *        - Cluster UUID
     *        - Creation timestamp
     *        - Clustering method/algorithm type
     *        - Silhouette quality score
     *        - Execution time in milliseconds
     *        - Number of prototypes (k)
     *        - Detailed information for each prototype with numbered headers
     * 
     * @return Multi-line formatted string containing complete cluster information.
     */
    public String toJson() {
        StringBuilder json = new StringBuilder();
        json.append("{\"id\":\"").append(id).append("\",");
        json.append("\"type\":\"").append(type).append("\",");
        json.append("\"stratType\":").append(strat.toJson()).append(",");
        json.append("\"k\":").append(k).append(",");
        json.append("\"silhouetteScore\":").append(silhouetteScore).append(",");
        json.append("\"executionTime\":").append(executionTimeMs).append(",");
        json.append("\"prototypes\":[");
        
        for (int i = 0; i < result.size(); i++) {
            json.append(result.get(i).toJson());
            if (i < result.size() - 1) json.append(",");
        }
        
        json.append("]}");
        return json.toString();
    }

    /**
     * @brief Export cluster assignment data to CSV format.
     * @return CSV-formatted string with two columns: Username and
     *         PrototypeNumber.
     */
    public String toCsv() {
        StringBuilder resCsv = new StringBuilder();
        resCsv.append("Username,PrototypeNumber\n");
        int n = result.size();
        for (int i = 0; i < n; ++i) {
            Prototype p = result.get(i);
            ArrayList<ArrayList<Response>> responders = p.getResponders();
            for (ArrayList<Response> responder : responders) {
                String username = responder.get(0).getUsername();
                resCsv.append(username).append(",");
                resCsv.append(i + 1).append("\n");
            }
        }  
        return resCsv.toString();
    }

    /**
     * @brief Reconstruct a cluster from previously saved data.
     *
     *        This method restores a cluster's state from saved information, including
     *        grouped responders, metrics, and UUID. It recalculates centroids and
     *        rebuilds the prototype structure.
     *
     * @param groupedResponders ArrayList where each element is a group (prototype) 
     *                          containing responders.
     * @param savedSilhouette   The previously calculated silhouette score.
     * @param savedExecutionTime The previously recorded execution time in milliseconds.
     * @param originalId        The original UUID of the cluster.
     * @post The cluster is fully reconstructed with all prototypes and their responders.
     */
    public void reconstructFromSaved(ArrayList<ArrayList<ArrayList<Response>>> groupedResponders, double savedSilhouette,
                                    double savedExecutionTime, UUID originalId) {
        this.id = originalId;
        this.silhouetteScore = savedSilhouette;
        this.executionTimeMs = savedExecutionTime;
        this.result = new ArrayList<>();
        
        // Prototypes
        for (int i = 0; i < groupedResponders.size(); i++) {
            ArrayList<ArrayList<Response>> prototypeResponders = groupedResponders.get(i); // Prototype 0, 1...
            if (!prototypeResponders.isEmpty()) {
                // Calculate centroid of the prototype
                ArrayList<Response> centroid = createMeanResponder(prototypeResponders);
                Prototype prototype = new Prototype(centroid, prototypeResponders);
                this.result.add(prototype);
            }
        }
    }

    /**
     * @brief Set the visual representation image of the cluster.
     * @param image The BufferedImage containing the cluster visualization.
     */
    public void setClusterImage(BufferedImage image) {
        this.clusterImage = image;
    }

    /**
     * @brief Get the visual representation image of the cluster.
     * @return The BufferedImage containing the cluster visualization, or null if not set.
     */
    public BufferedImage getClusterImage() {
        return this.clusterImage;
    }
}
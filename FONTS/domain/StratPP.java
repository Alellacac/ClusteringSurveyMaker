package domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

/**
 * @file StratPP.java
 * @class StratPP
 * @brief PlusPlus centroid initialization strategy implementation.
 * @author Victor Ariño 
 */
public class StratPP implements ClusterStrat {
    /**
     * @brief Generate k centroids using k-means++ initialization strategy.
     *
     *        Implements the k-means++ algorithm for intelligent centroid
     *        initialization:
     *        1. Selects first centroid randomly with deterministic seed (0)
     *        2. For each subsequent centroid, selects points with probability
     *        proportional
     *        to the squared distance from the nearest existing centroid
     * 
     *        This approach spreads centroids across the data space, improving
     *        convergence speed and final clustering quality compared to random
     *        initialization.
     *        If k exceeds the number of available responders, uses the maximum
     *        possible
     *        number and prints a warning.
     * 
     * @pre cluster != null && !cluster.isEmpty()
     * @param cluster Subset of the responses from which to select centroids.
     * @param k number of clusters
     * @return ArrayList of k (or fewer if n < k) distinct responder ArrayLists
     *         selected using k-means++.
     * @throws AppExceptions.TypeException If distance calculation encounters type
     *                                     mismatches between responses.
     * @post returned.size() <= k
     * @post All elements in returned are distinct references from cluster
     * @post First centroid is selected uniformly at random; subsequent centroids
     *       favor distant points
     */
    @Override
    public ArrayList<ArrayList<Response>> initialize(ArrayList<ArrayList<Response>> cluster, int k) {
        ArrayList<ArrayList<Response>> centroids = new ArrayList<>();
        if (cluster.isEmpty()) return centroids;

        Random rand = new Random(0); // deterministic
        int n = cluster.size();
        HashSet<Integer> used = new HashSet<>();

        // Default weights (all 1.0)
        ArrayList<Double> weights = new ArrayList<>();
        if (!cluster.isEmpty() && !cluster.get(0).isEmpty()) {
            for (int i = 0; i < cluster.get(0).size(); i++) {
                weights.add(1.0);
            }
        }

        // 1. First centroid: random
        int idx = rand.nextInt(n);
        centroids.add(cluster.get(idx));
        used.add(idx);

        // 2. ++ selection
        while (centroids.size() < k) {
            ArrayList<Double> minDistancesSquared = new ArrayList<>(n);
            double sumDistances = 0.0;

            for (int i = 0; i < n; ++i) {
                ArrayList<Response> point = cluster.get(i);
                Double distMin = Double.MAX_VALUE;

                for (ArrayList<Response> c : centroids) {
                    distMin = Math.min(Cluster.calculateDistance(point, c, weights), distMin);
                }
                Double val = distMin * distMin;
                minDistancesSquared.add(val);
                sumDistances += val;
            }

            if (sumDistances == 0.0) break;

            Double r = rand.nextDouble() * sumDistances;
            Double accum = 0.0;

            for (int i = 0; i < n; ++i) {
                accum += minDistancesSquared.get(i);
                if (accum >= r && !used.contains(i)) {
                    centroids.add(cluster.get(i));
                    used.add(i);
                    break;
                }
            }
        }
        return centroids;
    }

    /**
     * @brief Convert the strategy type to JSON string representation
     * @return String "PlusPlus" wrapped in quotes for JSON compatibility
     */
    @Override
    public String toJson() {
        return "\"PlusPlus\"";
    }
}
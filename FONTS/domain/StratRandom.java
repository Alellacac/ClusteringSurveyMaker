package domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

/**
 * @file StratRandom.java
 * @class StratRandom
 * @brief Random centroid initialization strategy implementation.
 * @author Victor Ariño 
 */
public class StratRandom implements ClusterStrat {
    /**
     * @brief Generate k distinct random centroids by sampling real responders.
     *
     *        Uses a deterministic Random seed (0) for reproducible initialization.
     * 
     * @param cluster subset of the responses of the cluster
     * @param k number of clusters
     * @return A ArrayList of k distinct responder ArrayLists selected from the
     *         dataset.
     */
    @Override
    public ArrayList<ArrayList<Response>> initialize(ArrayList<ArrayList<Response>> cluster, int k) {
        ArrayList<ArrayList<Response>> centroids = new ArrayList<>();
        if (cluster.isEmpty()) return centroids;

        Random rand = new Random(0); // deterministic seed for reproducibility
        int n = cluster.size();
        int maxCentroids = Math.min(k, n);

        HashSet<Integer> usedIndices = new HashSet<>();
        while (centroids.size() < maxCentroids) {
            int idx = rand.nextInt(n);
            if (usedIndices.add(idx)) {
                centroids.add(cluster.get(idx));
            }
        }
        return centroids;
    }

    /**
     * @brief Convert the strategy type to JSON string representation
     * @return String "Random" wrapped in quotes for JSON compatibility
     */
    @Override
    public String toJson() {
        return "\"Random\"";
    }
}

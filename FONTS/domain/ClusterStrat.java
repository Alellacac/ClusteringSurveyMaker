package domain;

import java.util.ArrayList;

/**
 * @file ClusterStrat.java
 * @class ClusterStrat
 * @brief Strategy interface for centroid initialization in clustering algorithms.
 * @author Victor Ariño
 */
public interface ClusterStrat {
    /**
     * @brief Initialize centroids for a given cluster using a particular strategy.
     * @param cluster List of responders (each responder is ArrayList<Response>).
     * @param k       Number of centroids to generate.
     * @return List of centroids (each centroid is a responder = ArrayList<Response>).
     */
    ArrayList<ArrayList<Response>> initialize(ArrayList<ArrayList<Response>> cluster, int k);

    /**
     * @brief Convert the strategy type to a string representation for JSON serialization
     * 
     *        This method returns the name of the strategy (e.g., "Random", "PlusPlus")
     *        to be used when serializing cluster metadata to JSON format.
     * 
     * @return String representation of the strategy type
     * @post Returns a non-null string identifying the strategy
     */
    public String toJson();
}

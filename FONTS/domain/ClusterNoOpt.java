package domain;

import java.util.ArrayList;

/**
 * @file ClusterNoOpt.java
 * @class ClusterNoOpt
 * @brief Non-optimized base class for clustering algorithms.
 * @author Victor Ariño, Kevin Moreno
 */
public class ClusterNoOpt extends Cluster {

    /**
     * @brief Protected constructor used exclusively by Builder.
     */
    protected ClusterNoOpt(Builder builder) {
        super(builder);
        this.type = "nooptimize";
    }

    /**
     * @brief Executes the non-optimized clustering algorithm in a single iteration.
     * 
     * @pre The responses collection must be initialized and contain valid data
     * @pre The initialization strategy (strat) must be set
     * @pre K (number of clusters) must be greater than 0
     * 
     * @post result contains K prototypes with responders assigned to their closest centroid
     * @post The silhouette score is computed and stored for quality evaluation
    */
    @Override
    public void calculate() {
        result.clear();
        
        // Initialize centroids using the strategy
        ArrayList<ArrayList<Response>> centroids = this.strat.initialize(this.responses, this.getK());
        
        // Create empty prototypes, one per centroid
        for (ArrayList<Response> centroid : centroids) {
            result.add(new Prototype(centroid, new ArrayList<>()));
        }
        
        // Assign each responder to the closest centroid
        for (ArrayList<Response> responder : this.responses) {
            ArrayList<Response> closestCentroid = findCloserRealResponder(responder, centroids);
            
            // Find the index of the closest centroid in the centroids list
            int centroidIndex = centroids.indexOf(closestCentroid);
            
            // Add responder to the corresponding prototype's responders list
            result.get(centroidIndex).getResponders().add(responder);
        }
        computeSilhouetteScore();
    }
    
    /**
     * @brief Builder for NoOpt instances.
     */
    public static class Builder extends Cluster.Builder {
        @Override
        public ClusterNoOpt build() {
            return new ClusterNoOpt(this);
        }
    }
}

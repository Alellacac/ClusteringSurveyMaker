package domain;

/**
 * @file ClusterOpt.java
 * @class ClusterOpt
 * @brief Optimized base class for clustering algorithms.
 * @author Victor Ariño
 */
public abstract class ClusterOpt extends Cluster {

    /**
     * @brief Protected constructor used exclusively by Builder.
     */
    protected ClusterOpt(Builder builder) {
        super(builder);
    }

    /**
     * @brief Execute the clustering algorithm to group responders.
     * 
     *        Abstract method that must be implemented by concrete clustering
     *        algorithms (e.g., KMeans, KMedoids). The implementation
     *        calculate clusters, assign responders to prototypes, and compute
     *        relevant metrics such as silhouette score and execution time.
     * 
     * @post The cluster result is populated with prototypes and their assigned responders.
     * @post Execution time and quality metrics are calculated and stored.
     */
    @Override
    public abstract void calculate();
}

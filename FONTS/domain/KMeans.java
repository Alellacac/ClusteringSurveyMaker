package domain;

import java.util.ArrayList;

/**
 * @file KMeans.java
 * @class KMeans
 * @brief Implementation of KMeans algorithm.
 * @author Roc Codina, Víctor Ariño
 */
public class KMeans extends ClusterOpt {
    /**
     * @brief Private constructor used exclusively by Builder.
     */
    private KMeans(Builder builder) {
        super(builder);
        this.type = "k-means";
    }

    /**
     * @brief calculates the prototypes using KMeans algorithm.
     */
    @Override
    public void calculate() {
        if (this.responses.isEmpty()) throw new AppExceptions.EmptyResponsesException();
        long start = System.currentTimeMillis();

        // Use strategy to initialize centroids
        ArrayList<ArrayList<Response>> centroids = strat.initialize(this.responses, this.getK());
        if (centroids.isEmpty()) throw new AppExceptions.EmptyResponsesException();

        boolean changed = true;

        // Mutable structure during the algorithm
        ArrayList<ArrayList<ArrayList<Response>>> respondersPerCluster = new ArrayList<>();
        java.util.HashSet<ArrayList<ArrayList<Response>>> visitedCentroids = new java.util.HashSet<>();

        for (int i = 0; i < centroids.size(); i++)
            respondersPerCluster.add(new ArrayList<>());

        while (changed) {
            // Clear responders
            for (var clusterList : respondersPerCluster)
                clusterList.clear();

            // Assign each responder to its closest centroid
            for (ArrayList<Response> r : this.responses) {
                ArrayList<Response> closest = findCloserRealResponder(r, centroids);
                int idx = centroids.indexOf(closest);
                if (idx < 0) idx = 0;
                respondersPerCluster.get(idx).add(r);
            }

            // Compute new centroids
            ArrayList<ArrayList<Response>> newCentroids = new ArrayList<>();

            for (int i = 0; i < centroids.size(); i++) {
                var cluster = respondersPerCluster.get(i);

                if (cluster.isEmpty()) {
                    newCentroids.add(centroids.get(i));
                    continue;
                }

                ArrayList<Response> mean = createMeanResponder(cluster);
                newCentroids.add(mean);
            }

            // Save historial and check repetitions
            if (visitedCentroids.contains(newCentroids)) {
                changed = false;
            } else {
                visitedCentroids.add(newCentroids);
                changed = hasChanged(centroids, newCentroids);
                centroids = newCentroids;
            }
        }

        // build immutable Prototypes
        ArrayList<Prototype> finalPrototypes = new ArrayList<>();

        for (int i = 0; i < centroids.size(); i++) {
            Prototype p = new Prototype(centroids.get(i),
                    respondersPerCluster.get(i));
            finalPrototypes.add(p);
        }

        this.result = finalPrototypes;

        // Measure time
        long end = System.currentTimeMillis();
        this.executionTimeMs = (double)(end - start);

        // Silhouette
        computeSilhouetteScore();
    }

    /**
     * @brief Checks if centroids have changed significantly
     * @param oldCentroids Previous centroids
     * @param newCentroids New centroids
     * @return true if centroids changed beyond threshold
     */
    private boolean hasChanged(ArrayList<ArrayList<Response>> oldCentroids,
            ArrayList<ArrayList<Response>> newCentroids)
            {

        Double threshold = 0.0001; // Convergence threshold

        if (oldCentroids.size() != newCentroids.size()) {
            return true;
        }

        for (int i = 0; i < oldCentroids.size(); i++) {
            ArrayList<Response> oldCentroid = oldCentroids.get(i);
            ArrayList<Response> newCentroid = newCentroids.get(i);

            // Calculate distance between oldCentroid and newCentroid
            Double totalDistance = 0.0;

            for (int j = 0; j < oldCentroid.size(); j++) {
                Response oldResp = oldCentroid.get(j);
                Response newResp = newCentroid.get(j);

                Double dist = oldResp.calculateDistance(newResp);
                totalDistance += dist * dist; // Euclidean distance squared
            }

            Double distance = Math.sqrt(totalDistance);

            // If any centroid changed more than the threshold, it has not converged.
            if (distance > threshold) {
                return true; // changed
            }
        }

        return false; // no changed (converged)
    }

    /**
     * @brief Builder for KMeans instances.
     */
    public static class Builder extends Cluster.Builder {
        @Override
        public KMeans build() {
            return new KMeans(this);
        }
    }
}

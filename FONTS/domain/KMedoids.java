package domain;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * @file KMedoids.java
 * @class KMedoids
 * @brief Implementation of the K-Medoids algorithm.
 * @author Roc Codina, Víctor Ariño
 */
public class KMedoids extends ClusterOpt {
    /**
     * @brief Private constructor used exclusively by Builder.
     */
    private KMedoids(Builder builder) {
        super(builder);
        this.type = "k-medoids";
    }

    /**
     * @brief calculates the prototypes using KMedoids.
     */
    @Override
    public void calculate() {
        if (this.responses.isEmpty()) throw new AppExceptions.EmptyResponsesException();
        long start = System.currentTimeMillis();

        // Use strategy to initialize medoids
        ArrayList<ArrayList<Response>> medoids = strat.initialize(this.responses, this.getK());
        if (medoids.isEmpty()) throw new AppExceptions.EmptyResponsesException();

        boolean changed = true;

        // responders per cluster
        ArrayList<ArrayList<ArrayList<Response>>> respondersPerCluster = new ArrayList<>();
        HashSet<ArrayList<ArrayList<Response>>> visitedMedoids = new java.util.HashSet<>();

        for (int i = 0; i < medoids.size(); i++)
            respondersPerCluster.add(new ArrayList<>());

        // MAIN LOOP
        while (changed) {
            // Clear previous assignments
            for (var list : respondersPerCluster)
                list.clear();

            // Assign each responder to the closest centroid
            for (ArrayList<Response> r : this.responses) {
                ArrayList<Response> closest = findCloserRealResponder(r, medoids);
                int idx = medoids.indexOf(closest);
                if (idx < 0)
                    idx = 0;
                respondersPerCluster.get(idx).add(r);
            }

            // Compute new centroids
            ArrayList<ArrayList<Response>> newCentroids = new ArrayList<>();

            for (int i = 0; i < medoids.size(); i++) {
                var cluster = respondersPerCluster.get(i);

                if (cluster.isEmpty()) {
                    newCentroids.add(medoids.get(i));
                    continue;
                }

                // Compute mean synthetic responder
                ArrayList<Response> mean = createMeanResponder(cluster);

                // Find the closest REAL responder → the medoid
                ArrayList<Response> medoid = findCloserRealResponder(mean, cluster);

                newCentroids.add(medoid);
            }

            // Save historial and check repetitions
            if (visitedMedoids.contains(newCentroids)) {
                changed = false;
            } else {
                visitedMedoids.add(newCentroids);
                changed = true;
                medoids = newCentroids;
            }
        }

        // build immutable Prototypes

        ArrayList<Prototype> finalPrototypes = new ArrayList<>();

        for (int i = 0; i < medoids.size(); i++) {
            Prototype p = new Prototype(
                    medoids.get(i),
                    respondersPerCluster.get(i));
            finalPrototypes.add(p);
        }

        this.result = finalPrototypes;

        // Measure time
        long end = System.currentTimeMillis();
        this.executionTimeMs = (double)(end - start);

        computeSilhouetteScore();
    }

    /**
     * @brief Builder for KMedoids instances.
     */
    public static class Builder extends Cluster.Builder {
        @Override
        public KMedoids build() {
            return new KMedoids(this);
        }
    }
}

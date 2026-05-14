package domain;

import java.util.ArrayList;
import java.util.UUID;

/**
 * @file ClusterFactory.java
 * @class ClusterFactory
 * @brief Factory for reconstructing clusters from saved data
 * @author Kevin Moreno
 */
public class ClusterFactory {
    
    /**
     * @brief Create a cluster from saved data without recalculating
     * @param type Type of cluster
     * @param k Number of prototypes
     * @param allResponses All responses from the survey
     * @param groupedResponders Pre-assigned responders for each prototype
     * @param silhouetteScore Previously calculated silhouette score
     * @param executionTime Recorded execution time
     * @param originalId Original UUID of the cluster
     * @param stratType Inicialization strategy
     * @return Reconstructed Cluster object
     */
    public static Cluster createClusterFromSaved(String type, int k, ArrayList<ArrayList<Response>> allResponses,
                                                 ArrayList<ArrayList<ArrayList<Response>>> groupedResponders,
                                                 double silhouetteScore, double executionTime,
                                                 UUID originalId, String stratType) throws domain.AppExceptions.ImportException {
        
        Cluster cluster = null;
        String typeNormalized = type.toLowerCase().trim();
        
        // Create instance according to the type
        try {
            switch (typeNormalized) {
                case "k-means": 
                    if ("PlusPlus".equals(stratType)) {
                        cluster = new KMeans.Builder()
                            .responses(allResponses)
                            .k(k)
                            .strategyType(ClusterStratType.PLUS_PLUS)
                            .build();
                    } else {
                        cluster = new KMeans.Builder()
                            .responses(allResponses)
                            .k(k)
                            .build();
                    }
                    break;
                case "k-medoids":
                    if ("PlusPlus".equals(stratType)) {
                        cluster = new KMedoids.Builder()
                            .responses(allResponses)
                            .k(k)
                            .strategyType(ClusterStratType.PLUS_PLUS)
                            .build();
                    } else {
                        cluster = new KMedoids.Builder()
                            .responses(allResponses)
                            .k(k)
                            .build();
                    }
                    break;
                case "nooptimize":
                    if ("PlusPlus".equals(stratType)) {
                        cluster = new ClusterNoOpt.Builder()
                            .responses(allResponses)
                            .k(k)
                            .strategyType(ClusterStratType.PLUS_PLUS)
                            .build();
                    } else {
                        cluster = new ClusterNoOpt.Builder()
                            .responses(allResponses)
                            .k(k)
                            .build();
                    }
                    break;
                default:
                    throw new AppExceptions.InvalidMethod();
            }
            cluster.reconstructFromSaved(groupedResponders, silhouetteScore, executionTime, originalId);
            return cluster;
        } catch (Exception e) {
            throw new AppExceptions.ImportException();
        }
    }
}
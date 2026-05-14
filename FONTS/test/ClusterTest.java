package test;

import static org.junit.Assert.*;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

import domain.NumericResponse;
import domain.Response;
import domain.TextResponse;
import stubs.ClusterStub;

/**
 * @file ClusterTest.java
 * @class ClusterTest
 * @brief JUnit test class for the Cluster class and its core functionalities.
 * @author Victor Ariño
 */
public class ClusterTest {

    private ArrayList<ArrayList<Response>> data;
    private ArrayList<ArrayList<Response>> clusterData;

    @Before
    public void setUp() {
        data = new ArrayList<>();

        // Responder 1
        ArrayList<Response> r1 = new ArrayList<>();
        r1.add(new NumericResponse(1.0, "user1"));
        r1.add(new NumericResponse(2.0, "user1"));
        data.add(r1);

        // Responder 2
        ArrayList<Response> r2 = new ArrayList<>();
        r2.add(new NumericResponse(1.5, "user2"));
        r2.add(new NumericResponse(2.5, "user2"));
        data.add(r2);

        // Responder 3
        ArrayList<Response> r3 = new ArrayList<>();
        r3.add(new NumericResponse(5.0, "user3"));
        r3.add(new NumericResponse(6.0, "user3"));
        data.add(r3);

        // For cluster data tests
        clusterData = new ArrayList<>();

        ArrayList<Response> c1 = new ArrayList<>();
        c1.add(new NumericResponse(1.0, "user1"));
        c1.add(new TextResponse("A", "user1"));
        clusterData.add(c1);

        ArrayList<Response> c2 = new ArrayList<>();
        c2.add(new NumericResponse(2.0, "user2"));
        c2.add(new TextResponse("B", "user2"));
        clusterData.add(c2);

        ArrayList<Response> c3 = new ArrayList<>();
        c3.add(new NumericResponse(3.0, "user3"));
        c3.add(new TextResponse("C", "user3"));
        clusterData.add(c3);
    }

    @Test
    public void testCalculateDistanceSameResponder() {
        ClusterStub cluster = new ClusterStub.Builder()
            .responses(data)
            .k(2)
            .build();

        ArrayList<Response> r1 = data.get(0);
        Double distance = cluster.calculateDistance(r1, r1);
        assertEquals(0.0, distance, 1e-9);
    }

    @Test
    public void testCalculateDistanceDifferentResponders() {
        ClusterStub cluster = new ClusterStub.Builder()
            .responses(clusterData)
            .k(2)
            .build();

        ArrayList<Response> r1 = clusterData.get(0);
        ArrayList<Response> r2 = clusterData.get(1);

        Double distance = cluster.calculateDistance(r1, r2);
        assertTrue(distance > 0.0);
    }

    @Test
    public void testCreateMeanResponder() {
        ArrayList<ArrayList<Response>> centroids = new ArrayList<>();
        centroids.add(data.get(0));
        centroids.add(data.get(1));

        ClusterStub cluster = new ClusterStub.Builder()
            .responses(centroids)
            .k(1)
            .build();

        ArrayList<Response> mean = cluster.createMeanResponder(centroids);

        assertNotNull(mean);
        assertEquals(2, mean.size());
        assertTrue(mean.get(0) instanceof NumericResponse);
        //assertEquals(1.25, ((NumericResponse) mean.get(0)).getResponse(), 1e-9);
    }

    @Test
    public void testFindCloserRealResponder() {
        ClusterStub cluster = new ClusterStub.Builder()
            .responses(data)
            .k(2)
            .build();

        ArrayList<Response> target = data.get(0);
        ArrayList<ArrayList<Response>> candidates = new ArrayList<>();
        candidates.add(data.get(1));
        candidates.add(data.get(2));

        ArrayList<Response> closest = cluster.findCloserRealResponder(target, candidates);
        assertEquals(data.get(1), closest);
    }

    @Test
    public void testGetKValue() {
        ClusterStub cluster = new ClusterStub.Builder()
            .responses(data)
            .k(3)
            .build();

        assertEquals(3, cluster.getK());
    }

    @Test
    public void testKClampedToDataSize() {
        // k > data.size() should be clamped during construction
        try {
            ClusterStub cluster = new ClusterStub.Builder()
                .responses(data)
                .k(10) // data.size() = 3
                .build();
            fail("Should throw InvalidKRangeException");
        } catch (Exception e) {
            // Expected: k out of range
            assertTrue(e.getMessage().contains("Invalid k parameter"));
        }
    }

    @Test
    public void testKMinimumValue() {
        // k < 1 should throw exception
        try {
            ClusterStub cluster = new ClusterStub.Builder()
                .responses(data)
                .k(0)
                .build();
            fail("Should throw InvalidKRangeException");
        } catch (Exception e) {
            // Expected: k out of range
            assertTrue(e.getMessage().contains("Invalid k parameter"));
        }
    }

    @Test
    public void testGetIdNotNull() {
        ClusterStub cluster = new ClusterStub.Builder()
            .responses(data)
            .k(2)
            .build();

        assertNotNull(cluster.getId());
    }

    @Test
    public void testCreateMeanResponderEmptyCluster() {
        ArrayList<ArrayList<Response>> empty = new ArrayList<>();
        ClusterStub cluster = new ClusterStub.Builder()
            .responses(data)
            .k(1)
            .build();

        ArrayList<Response> mean = cluster.createMeanResponder(empty);
        assertTrue(mean.isEmpty());
    }

    @Test
    public void testFindCloserRealResponderEmptyCandidates() {
        ArrayList<ArrayList<Response>> centroids = new ArrayList<>();
        centroids.add(data.get(0));

        ClusterStub cluster = new ClusterStub.Builder()
            .responses(centroids)
            .k(1)
            .build();

        ArrayList<Response> target = data.get(0);
        ArrayList<ArrayList<Response>> emptyCandidates = new ArrayList<>();

        try {
            cluster.findCloserRealResponder(target, emptyCandidates);
            fail("Should throw EmptyRespondersException");
        } catch (Exception e) {
            // Expected
        }
    }

    @Test
    public void testCalculateDistanceMixedTypes() {
        ClusterStub cluster = new ClusterStub.Builder()
            .responses(data)
            .k(3)
            .build();

        ArrayList<Response> r1 = clusterData.get(0);
        ArrayList<Response> r2 = clusterData.get(1);

        Double distance = cluster.calculateDistance(r1, r2);
        assertTrue(distance >= 0.0);
    }

    @Test
    public void testGettersReturnCorrectValues() {
        ClusterStub cluster = new ClusterStub.Builder()
            .responses(data)
            .k(2)
            .build();

        assertEquals(data, cluster.getResponses());
        assertEquals(2, cluster.getK());
        assertNotNull(cluster.getCreationDate());
        assertNotNull(cluster.getResult());
        assertEquals(0.0, cluster.getExecutionTimeMs(), 1e-9);
        assertEquals(0.0, cluster.getSilhouetteScore(), 1e-9);
    }

    @Test
    public void testCalculateDistanceSingleQuestion() {
        ArrayList<ArrayList<Response>> singleQuestion = new ArrayList<>();

        ArrayList<Response> r1 = new ArrayList<>();
        r1.add(new NumericResponse(10.0, "user1"));
        singleQuestion.add(r1);

        ArrayList<Response> r2 = new ArrayList<>();
        r2.add(new NumericResponse(10.0, "user2"));
        singleQuestion.add(r2);

        ClusterStub cluster = new ClusterStub.Builder()
            .responses(singleQuestion)
            .k(2)
            .build();

        Double distance = cluster.calculateDistance(r1, r2);
        assertEquals(0, distance, 1e-9);
    }

    @Test
    public void testCreateMeanResponderSingleResponder() {
        ArrayList<ArrayList<Response>> single = new ArrayList<>();
        single.add(data.get(0));

        ClusterStub cluster = new ClusterStub.Builder()
            .responses(single)
            .k(1)
            .build();

        ArrayList<Response> mean = cluster.createMeanResponder(single);
        assertNotNull(mean);
        assertEquals(data.get(0).size(), mean.size());
    }

    @Test
    public void testFindCloserRealResponderSingleCandidate() {
        ArrayList<ArrayList<Response>> centroids = new ArrayList<>();
        centroids.add(data.get(0));

        ClusterStub cluster = new ClusterStub.Builder()
            .responses(centroids)
            .k(1)
            .build();

        ArrayList<Response> target = data.get(1);
        ArrayList<ArrayList<Response>> singleCandidate = new ArrayList<>();
        singleCandidate.add(data.get(0));

        ArrayList<Response> closest = cluster.findCloserRealResponder(target, singleCandidate);
        assertEquals(data.get(0), closest);
    }

    @Test
    public void testBuilderWithCustomWeights() {
        ArrayList<Double> weights = new ArrayList<>();
        weights.add(2.0);
        weights.add(1.0);

        ClusterStub cluster = new ClusterStub.Builder()
            .responses(data)
            .k(2)
            .weight(weights)
            .build();

        assertNotNull(cluster);
        assertEquals(2, cluster.getK());
    }

    @Test
    public void testBuilderWithStrategy() {
        ClusterStub cluster = new ClusterStub.Builder()
            .responses(data)
            .k(2)
            .strategyType(1) // PLUS_PLUS
            .build();

        assertNotNull(cluster);
        assertNotNull(cluster.getStrat());
    }
}

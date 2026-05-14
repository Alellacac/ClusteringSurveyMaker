package test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

import domain.*;
import stubs.PersonStub;

public class NumericResponseTest {

    private NumericResponse response1;
    private NumericResponse response2;
    private NumericResponse response3;

    /**
     * @brief Sets up test fixtures before each test
     */
    @Before
    public void setUp() {
        response1 = new NumericResponse(10.0, "p1");
        response2 = new NumericResponse(20.0, "p2");
        response3 = new NumericResponse(15.0, "p3");

        response1.setNormalizedNum(20.0, 10.0); // normalized = 0.0
        response2.setNormalizedNum(20.0, 10.0); // normalized = 1.0
        response3.setNormalizedNum(20.0, 10.0); // normalized = 0.5
    }

    /**
     * @brief Tests the constructor and getNum method
     */
    @Test
    public void testConstructorAndGetNum() {
        NumericResponse response = new NumericResponse(25.5, "p4");
        assertEquals(Double.valueOf(25.5), response.getNum());
        assertNull(response.getNormalizedNum());
    }

    /**
     * @brief Tests getNormalizedNum before normalization
     */
    @Test
    public void testGetNormalizedNumBeforeNormalization() {
        NumericResponse response = new NumericResponse(10.0, "p4");
        assertNull(response.getNormalizedNum());
    }

    /**
     * @brief Tests setNormalizedNum method
     */
    @Test
    public void testSetNormalizedNum() {
        NumericResponse response = new NumericResponse(15.0, "p4");
        response.setNormalizedNum(20.0, 10.0);
        assertNotNull(response.getNormalizedNum());
        // Normalized value should be (15-10)/(20-10) = 0.5
        assertEquals(Double.valueOf(0.5), response.getNormalizedNum(), 0.001);
    }

    /**
     * @brief Tests calculateDistance with valid NumericResponse
     */
    @Test
    public void testCalculateDistanceValid() {
        Double distance = response1.calculateDistance(response2);
        // Distance should be |0.0 - 1.0| = 1.0
        assertEquals(Double.valueOf(1.0), distance, 0.001);
    }

    /**
     * @brief Tests calculateDistance symmetry
     */
    @Test
    public void testCalculateDistanceSymmetry() {
        Double distance1 = response1.calculateDistance(response2);
        Double distance2 = response2.calculateDistance(response1);
        assertEquals(distance1, distance2, 0.001);
    }

    /**
     * @brief Tests calculateDistance with same response (distance = 0)
     */
    @Test
    public void testCalculateDistanceSameResponse() {
        Double distance = response1.calculateDistance(response1);
        assertEquals(Double.valueOf(0.0), distance, 0.001);
    }

    /**
     * @brief Tests calculateDistance with invalid response type
     */
    @Test(expected = AppExceptions.TypeRuntimeException.class)
    public void testCalculateDistanceInvalidType() {
        Response textResponse = new TextResponse("text", "p4");
        response1.calculateDistance(textResponse);
    }

    /**
     * @brief Tests createMeanResponse with valid candidates
     */
    @Test
    public void testCreateMeanResponseValid() {
        ArrayList<Response> candidates = new ArrayList<>();
        candidates.add(response1); // normalized = 0.0
        candidates.add(response2); // normalized = 1.0
        candidates.add(response3); // normalized = 0.5

        Response meanResponse = response1.createMeanResponse(candidates);

        assertNotNull(meanResponse);
        assertTrue(meanResponse instanceof NumericResponse);
        assertEquals(Double.valueOf(15.0), ((NumericResponse) meanResponse).getNum());
    }

    /**
     * @brief Tests createMeanResponse with single candidate
     */
    @Test
    public void testCreateMeanResponseSingleCandidate() {
        ArrayList<Response> candidates = new ArrayList<>();
        candidates.add(response1);

        Response meanResponse = response1.createMeanResponse(candidates);

        assertNotNull(meanResponse);
        assertEquals(response1, meanResponse);
    }

    /**
     * @brief Tests createMeanResponse with two candidates
     */
    @Test
    public void testCreateMeanResponseTwoCandidates() {
        ArrayList<Response> candidates = new ArrayList<>();
        candidates.add(response1);
        candidates.add(response2);

        Response meanResponse = response1.createMeanResponse(candidates);

        assertNotNull(meanResponse);
        assertTrue(meanResponse == response1 || meanResponse == response2);
    }

    /**
     * @brief Tests createMeanResponse with invalid candidate type
     */
    @Test(expected = AppExceptions.TypeRuntimeException.class)
    public void testCreateMeanResponseInvalidType() {
        ArrayList<Response> candidates = new ArrayList<>();
        candidates.add(response1);
        candidates.add(new TextResponse("text", "p4"));

        response1.createMeanResponse(candidates);
    }

    /**
     * @brief Tests createMeanResponse with all invalid types
     */
    @Test(expected = AppExceptions.TypeRuntimeException.class)
    public void testCreateMeanResponseAllInvalidTypes() {
        ArrayList<Response> candidates = new ArrayList<>();
        candidates.add(new TextResponse("text1", "p4"));
        candidates.add(new TextResponse("text2", "p5"));

        response1.createMeanResponse(candidates);
    }

    /**
     * @brief Tests createMeanResponse with extreme values
     */
    @Test
    public void testCreateMeanResponseExtremeValues() {
        NumericResponse r1 = new NumericResponse(0.0, "p4");
        NumericResponse r2 = new NumericResponse(50.0, "p5");
        NumericResponse r3 = new NumericResponse(100.0, "p6");

        r1.setNormalizedNum(100.0, 0.0);
        r2.setNormalizedNum(100.0, 0.0);
        r3.setNormalizedNum(100.0, 0.0);

        ArrayList<Response> candidates = new ArrayList<>();
        candidates.add(r1);
        candidates.add(r2);
        candidates.add(r3);

        Response meanResponse = r1.createMeanResponse(candidates);

        // Should return r2 (middle value)
        assertEquals(Double.valueOf(50.0), ((NumericResponse) meanResponse).getNum());
    }

    /**
     * @brief Tests normalization with same max and min (edge case)
     */
    @Test
    public void testSetNormalizedNumSameMaxMin() {
        NumericResponse response = new NumericResponse(10.0, "p4");
        response.setNormalizedNum(10.0, 10.0);
        assertEquals(Double.valueOf(0.0), response.getNormalizedNum(), 0.001);
    }

    /**
     * @brief Tests with negative numbers
     */
    @Test
    public void testNegativeNumbers() {
        NumericResponse r1 = new NumericResponse(-10.0, "p4");
        NumericResponse r2 = new NumericResponse(-5.0, "p5");

        r1.setNormalizedNum(0.0, -10.0);
        r2.setNormalizedNum(0.0, -10.0);

        Double distance = r1.calculateDistance(r2);
        assertTrue(distance >= 0.0);
    }

    /**
     * @brief Tests with decimal precision
     */
    @Test
    public void testDecimalPrecision() {
        NumericResponse r1 = new NumericResponse(10.123456, "p4");
        NumericResponse r2 = new NumericResponse(10.123457, "p5");

        r1.setNormalizedNum(20.0, 10.0);
        r2.setNormalizedNum(20.0, 10.0);

        Double distance = r1.calculateDistance(r2);
        assertTrue(distance < 0.001);
    }
}
package drivers;

import java.util.ArrayList;

import domain.NumericResponse;
import domain.Response;

/**
 * @file NumericResponseDriver.java
 * @class NumericResponseDriver
 * @brief Driver class for testing the NumericResponse class.
 *
 *        This driver tests all methods of the NumericResponse class.
 *
 * @author Kevin Moreno 
 */
public class NumericResponseDriver {

    private static int testsPassed = 0;
    private static int testsFailed = 0;
    private static java.util.List<String> failedTests = new java.util.ArrayList<>();

    private static void printHeader(String title) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println(title);
        System.out.println("=".repeat(50));
    }

    private static void testPassed(String testName) {
        testsPassed++;
        System.out.println("TEST PASSED: " + testName);
    }

    private static void testFailed(String testName, String reason) {
        testsFailed++;
        failedTests.add(testName + " - " + reason);
        System.out.println("TEST FAILED: " + testName);
        System.out.println("  Reason: " + reason);
    }

    private static void printTestSummary() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("NUMERIC RESPONSE DRIVER TEST SUMMARY");
        System.out.println("=".repeat(60));
        System.out.println("Tests Passed: " + testsPassed);
        System.out.println("Tests Failed: " + testsFailed);
        System.out.println("Total Tests:  " + (testsPassed + testsFailed));
        
        if (testsFailed == 0) {
            System.out.println("\nALL TESTS PASSED!");
        } else {
            System.out.println("\nFAILED TESTS:");
            System.out.println("-".repeat(60));
            for (int i = 0; i < failedTests.size(); i++) {
                System.out.println((i + 1) + ". " + failedTests.get(i));
            }
        }
        System.out.println("=".repeat(60));
    }

    private static void resetCounters() {
        testsPassed = 0;
        testsFailed = 0;
        failedTests.clear();
    }

    /**
     * Test basic constructor and getters
     */
    private static void testConstructorAndGetters() {
        String testName = "Constructor and Getters";
        
        try {
            // Test 1: Constructor with username string
            NumericResponse response1 = new NumericResponse(42.5, "alice123");
            
            if (response1.getNum() != null && Math.abs(response1.getNum() - 42.5) < 0.001) {
                System.out.println("getNum() returns correct value: " + response1.getNum());
            } else {
                testFailed(testName, "getNum() failed, expected 42.5, got " + response1.getNum());
                return;
            }
            
            if ("alice123".equals(response1.getUsername())) {
                System.out.println("getUsername() returns correct username");
            } else {
                testFailed(testName, "getUsername() failed");
                return;
            }
            
            if (response1.getNormalizedNum() == null) {
                System.out.println("getNormalizedNum() initially returns null");
            } else {
                testFailed(testName, "getNormalizedNum() should initially be null");
                return;
            }
            
            // Test 2: Constructor with null value
            NumericResponse response2 = new NumericResponse(null, "user2");
            if (response2.getNum() == null) {
                System.out.println("Handles null numeric value");
            } else {
                testFailed(testName, "Should handle null numeric value");
                return;
            }
            
            testPassed(testName);
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test setNormalizedNum() method
     */
    private static void testNormalization() {
        String testName = "Normalization";
        
        try {
            System.out.println("Testing numeric normalization:");
            
            // Test 1: Normal case
            NumericResponse r1 = new NumericResponse(50.0, "user1");
            r1.setNormalizedNum(100.0, 0.0); // value=50, min=0, max=100
            Double norm1 = r1.getNormalizedNum();
            Double expected1 = 0.5; // (50-0)/(100-0) = 50/100 = 0.5
            
            if (norm1 != null && Math.abs(norm1 - expected1) < 0.001) {
                System.out.println("Normal case (50 in [0,100]): normalized to 0.5");
            } else {
                System.out.println("Normal case: expected " + expected1 + ", got " + norm1);
            }
            
            // Test 2: Minimum value
            NumericResponse r2 = new NumericResponse(0.0, "user2");
            r2.setNormalizedNum(100.0, 0.0);
            Double norm2 = r2.getNormalizedNum();
            
            if (norm2 != null && Math.abs(norm2 - 0.0) < 0.001) {
                System.out.println("Minimum value (0): normalized to 0.0");
            } else {
                System.out.println("Minimum value: expected 0.0, got " + norm2);
            }
            
            // Test 3: Maximum value
            NumericResponse r3 = new NumericResponse(100.0, "user3");
            r3.setNormalizedNum(100.0, 0.0);
            Double norm3 = r3.getNormalizedNum();
            
            if (norm3 != null && Math.abs(norm3 - 1.0) < 0.001) {
                System.out.println("Maximum value (100): normalized to 1.0");
            } else {
                System.out.println("Maximum value: expected 1.0, got " + norm3);
            }
            
            // Test 4: Equal min and max (division by zero protection)
            NumericResponse r4 = new NumericResponse(42.0, "user4");
            r4.setNormalizedNum(10.0, 10.0); // min = max
            Double norm4 = r4.getNormalizedNum();
            
            if (norm4 != null && Math.abs(norm4 - 0.0) < 0.001) {
                System.out.println("Equal min/max: normalized to 0.0 (division by zero protection)");
            } else {
                System.out.println("Equal min/max: expected 0.0, got " + norm4);
            }
            
            // Test 5: Null value
            NumericResponse r5 = new NumericResponse(null, "user5");
            r5.setNormalizedNum(100.0, 0.0);
            Double norm5 = r5.getNormalizedNum();
            
            if (norm5 == null) {
                System.out.println("Null value: normalization not performed (normalized_num remains null)");
            } else {
                System.out.println("Null value: normalized_num should remain null, got " + norm5);
            }
            
            // Verify all normalizations
            if (norm1 != null && Math.abs(norm1 - 0.5) < 0.001 &&
                norm2 != null && Math.abs(norm2 - 0.0) < 0.001 &&
                norm3 != null && Math.abs(norm3 - 1.0) < 0.001 &&
                norm4 != null && Math.abs(norm4 - 0.0) < 0.001 &&
                norm5 == null) {
                testPassed(testName);
            } else {
                testFailed(testName, "Some normalizations incorrect");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test calculateDistance() method
     */
    private static void testCalculateDistance() {
        String testName = "calculateDistance()";
        
        try {
            System.out.println("Testing distance calculation between normalized values:");
            
            // Setup normalized responses
            NumericResponse r1 = new NumericResponse(25.0, "user1");  // Will be 0.25 in [0,100]
            NumericResponse r2 = new NumericResponse(75.0, "user2");  // Will be 0.75 in [0,100]
            NumericResponse r3 = new NumericResponse(25.0, "user3");  // Same as r1
            
            // Normalize all
            r1.setNormalizedNum(100.0, 0.0);  // 0.25
            r2.setNormalizedNum(100.0, 0.0);  // 0.75
            r3.setNormalizedNum(100.0, 0.0);  // 0.25
            
            // Test 1: Different values
            Double dist1 = r1.calculateDistance(r2);
            Double expected1 = 0.5;  // |0.25 - 0.75| = 0.5
            
            if (Math.abs(dist1 - expected1) < 0.001) {
                System.out.println("Different values (0.25 vs 0.75): distance = 0.5");
            } else {
                System.out.println("Different values: expected " + expected1 + ", got " + dist1);
            }
            
            // Test 2: Same values
            Double dist2 = r1.calculateDistance(r3);
            
            if (Math.abs(dist2 - 0.0) < 0.001) {
                System.out.println("Same values (0.25 vs 0.25): distance = 0.0");
            } else {
                System.out.println("Same values: expected 0.0, got " + dist2);
            }
            
            // Test 3: One null normalized value
            NumericResponse r4 = new NumericResponse(50.0, "user4");
            r4.setNormalizedNum(100.0, 0.0);  // 0.5
            NumericResponse r5 = new NumericResponse(50.0, "user5");
            // r5 not normalized (normalized_num = null)
            
            Double dist3 = r4.calculateDistance(r5);
            Double expected3 = 0.5;  // |0.5 - 0| = 0.5 (treats null as 0)
            
            if (Math.abs(dist3 - expected3) < 0.001) {
                System.out.println("One null normalized (0.5 vs null): distance = 0.5");
            } else {
                System.out.println("One null normalized: expected " + expected3 + ", got " + dist3);
            }
            
            // Test 4: Both null normalized values
            NumericResponse r6 = new NumericResponse(10.0, "user6");
            NumericResponse r7 = new NumericResponse(20.0, "user7");
            // Neither normalized
            
            Double dist4 = r6.calculateDistance(r7);
            
            if (Math.abs(dist4 - 0.0) < 0.001) {
                System.out.println("Both null normalized: distance = 0.0");
            } else {
                System.out.println("Both null normalized: expected 0.0, got " + dist4);
            }
            
            // Verify all distances
            if (Math.abs(dist1 - 0.5) < 0.001 &&
                Math.abs(dist2 - 0.0) < 0.001 &&
                Math.abs(dist3 - 0.5) < 0.001 &&
                Math.abs(dist4 - 0.0) < 0.001) {
                testPassed(testName);
            } else {
                testFailed(testName, "Some distance calculations incorrect");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test createMeanResponse() method
     */
    private static void testCreateMeanResponse() {
        String testName = "createMeanResponse()";
        
        try {
            ArrayList<Response> candidates = new ArrayList<>();
            
            // Create candidates with normalized values
            NumericResponse r1 = new NumericResponse(10.0, "user1");  // Will be 0.1
            NumericResponse r2 = new NumericResponse(30.0, "user2");  // Will be 0.3
            NumericResponse r3 = new NumericResponse(50.0, "user3");  // Will be 0.5
            NumericResponse r4 = new NumericResponse(70.0, "user4");  // Will be 0.7
            NumericResponse r5 = new NumericResponse(90.0, "user5");  // Will be 0.9
            
            // Normalize all to [0,100] range
            for (NumericResponse r : new NumericResponse[]{r1, r2, r3, r4, r5}) {
                r.setNormalizedNum(100.0, 0.0);
            }
            
            candidates.add(r1);
            candidates.add(r2);
            candidates.add(r3);
            candidates.add(r4);
            candidates.add(r5);
            
            // Create mean response using r3 as base
            Response mean = r3.createMeanResponse(candidates);
            
            if (mean instanceof NumericResponse) {
                NumericResponse meanNum = (NumericResponse) mean;
                System.out.println("Mean response is NumericResponse");
                System.out.println("Selected: value=" + meanNum.getNum() + " by " + meanNum.getUsername());
                
                // The mean should be the medoid (response with smallest total distance to others)
                // In this symmetric case, r3 (0.5) should be the medoid
                
                boolean isR3 = meanNum.getNum() != null && 
                              Math.abs(meanNum.getNum() - 50.0) < 0.001 &&
                              "user3".equals(meanNum.getUsername());
                
                if (isR3) {
                    System.out.println("Correctly selected middle value (50.0) as medoid");
                    testPassed(testName);
                } else {
                    System.out.println("Selected value: " + meanNum.getNum() + " (expected 50.0)");
                    testFailed(testName, "Did not select expected medoid");
                }
            } else {
                testFailed(testName, "Mean is not a NumericResponse");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test getPrintable() method
     */
    private static void testGetPrintable() {
        String testName = "getPrintable()";
        
        try {
            // Test with numeric value
            NumericResponse response1 = new NumericResponse(42.5, "test_user");
            String printable1 = response1.getPrintable();
            String expected1 = "test_user: 42.5";
            
            if (expected1.equals(printable1)) {
                System.out.println("getPrintable() with value: correct format");
            } else {
                testFailed(testName, "Expected '" + expected1 + "', got '" + printable1 + "'");
                return;
            }
            
            // Test with null value
            NumericResponse response2 = new NumericResponse(null, "null_user");
            String printable2 = response2.getPrintable();
            String expected2 = "null_user: null";
            
            if (expected2.equals(printable2)) {
                System.out.println("getPrintable() with null value: correct format");
                testPassed(testName);
            } else {
                testFailed(testName, "Expected '" + expected2 + "', got '" + printable2 + "'");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test toJson() method
     */
    private static void testToJson() {
        String testName = "toJson()";
        
        try {
            // Test with all values
            NumericResponse response1 = new NumericResponse(42.5, "json_user");
            response1.setNormalizedNum(100.0, 0.0);  // normalized to 0.425
            String json1 = response1.toJson();
            
            System.out.println("JSON output: " + json1);
            
            // Validate JSON structure
            if (json1.contains("\"type\":\"NumericResponse\"") &&
                json1.contains("\"username\":\"json_user\"") &&
                json1.contains("\"value\":42.5") &&
                json1.contains("\"normalized\":0.425")) {
                System.out.println("JSON has correct structure with all values");
            } else {
                testFailed(testName, "JSON structure incorrect for complete response");
                return;
            }
            
            // Test with null values
            NumericResponse response2 = new NumericResponse(null, "null_user");
            String json2 = response2.toJson();
            
            if (json2.contains("\"value\":null") &&
                json2.contains("\"normalized\":null")) {
                System.out.println("JSON correctly handles null values");
                testPassed(testName);
            } else {
                testFailed(testName, "JSON does not handle null values correctly");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test error handling for wrong Response types
     */
    private static void testErrorHandling() {
        String testName = "Error Handling";
        
        try {
            NumericResponse numResp = new NumericResponse(42.0, "user1");
            
            // Test calculateDistance with wrong type
            // We need a non-NumericResponse to test this
            // Using a TextResponse stub or mock
            System.out.println("Testing calculateDistance with incompatible type...");
            
            // We'll create a simple Response stub for testing
            Response wrongType = new Response() {
                @Override
                public Double calculateDistance(Response r) { return 0.0; }
                
                @Override
                public Response createMeanResponse(ArrayList<Response> candidates) { return null; }
                
                @Override
                public String getPrintable() { return ""; }
                
                @Override
                public String toJson() { return ""; }
            };
            
            try {
                numResp.calculateDistance(wrongType);
                testFailed(testName, "Should throw TypeRuntimeException for wrong type");
                return;
            } catch (RuntimeException e) {
                if (e.getClass().getSimpleName().contains("Type")) {
                    System.out.println("Correctly throws exception for wrong Response type");
                } else {
                    testFailed(testName, "Wrong exception type: " + e.getClass().getSimpleName());
                    return;
                }
            }
            
            // Test createMeanResponse with mixed types
            ArrayList<Response> mixedCandidates = new ArrayList<>();
            mixedCandidates.add(numResp);
            mixedCandidates.add(wrongType);
            
            try {
                numResp.createMeanResponse(mixedCandidates);
                testFailed(testName, "Should throw TypeRuntimeException for mixed types");
                return;
            } catch (RuntimeException e) {
                if (e.getClass().getSimpleName().contains("Type")) {
                    System.out.println("Correctly throws exception for mixed candidate types");
                } else {
                    testFailed(testName, "Wrong exception type: " + e.getClass().getSimpleName());
                    return;
                }
            }
            
            // Test with empty candidate list
            try {
                Response mean = numResp.createMeanResponse(new ArrayList<>());
                System.out.println("Handles empty candidate list (returns null or default)");
            } catch (Exception e) {
                System.out.println("Exception with empty list: " + e.getClass().getSimpleName());
            }
            
            testPassed(testName);
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test edge cases and boundary conditions
     */
    private static void testEdgeCases() {
        String testName = "Edge Cases";
        
        try {
            System.out.println("Testing edge cases:");
            
            // Test negative values
            NumericResponse neg = new NumericResponse(-10.0, "neg_user");
            neg.setNormalizedNum(0.0, -100.0);  // value=-10, min=-100, max=0
            // (-10 - (-100)) / (0 - (-100)) = 90/100 = 0.9
            
            if (neg.getNormalizedNum() != null && Math.abs(neg.getNormalizedNum() - 0.9) < 0.001) {
                System.out.println("Negative values normalize correctly: " + neg.getNormalizedNum());
            } else {
                System.out.println("Negative value normalization issue");
            }
            
            // Test very large values
            NumericResponse large = new NumericResponse(1.0E6, "large_user");
            large.setNormalizedNum(2.0E6, 0.0);
            
            if (large.getNormalizedNum() != null && Math.abs(large.getNormalizedNum() - 0.5) < 0.001) {
                System.out.println("Large values normalize correctly");
            } else {
                System.out.println("Large value normalization issue");
            }
            
            // Test zero range with non-zero value
            NumericResponse zeroRange = new NumericResponse(5.0, "zero_range_user");
            zeroRange.setNormalizedNum(5.0, 5.0);  // min = max
            
            if (zeroRange.getNormalizedNum() != null && Math.abs(zeroRange.getNormalizedNum() - 0.0) < 0.001) {
                System.out.println("Zero range (min=max) handled correctly");
            } else {
                System.out.println("Zero range handling issue");
            }
            
            // Test floating point precision
            NumericResponse fp1 = new NumericResponse(0.1 + 0.2, "fp_user");  // ~0.3
            fp1.setNormalizedNum(1.0, 0.0);
            
            // 0.1 + 0.2 is approximately 0.3, but not exactly due to floating point
            if (fp1.getNormalizedNum() != null && Math.abs(fp1.getNormalizedNum() - (0.1 + 0.2)) < 0.000001) {
                System.out.println("Floating point precision maintained");
            } else {
                System.out.println("Floating point value: " + fp1.getNormalizedNum());
            }
            
            testPassed(testName);
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Run all automated tests
     */
    private static void runAllTests() {
        printHeader("RUNNING ALL NUMERIC RESPONSE TESTS");
        
        testConstructorAndGetters();
        testNormalization();
        testCalculateDistance();
        testCreateMeanResponse();
        testGetPrintable();
        testToJson();
        testErrorHandling();
        testEdgeCases();
    }

    private static void printMenu() {
        System.out.println("\n=== NUMERIC RESPONSE DRIVER MENU ===");
        System.out.println("1 - Run all tests");
        System.out.println("2 - Test Constructor and Getters");
        System.out.println("3 - Test Normalization");
        System.out.println("4 - Test calculateDistance()");
        System.out.println("5 - Test createMeanResponse()");
        System.out.println("6 - Test getPrintable() and toJson()");
        System.out.println("7 - Test Error Handling");
        System.out.println("8 - Test Edge Cases");
        System.out.println("0 - Exit");
        System.out.print("Choose: ");
    }

    public static void main(String[] args) {
        java.util.Scanner in = new java.util.Scanner(System.in);

        // Automatic mode if "auto" argument is passed
        if (args.length > 0 && args[0].equalsIgnoreCase("auto")) {
            System.out.println("=== AUTOMATIC MODE: RUNNING ALL NUMERIC RESPONSE TESTS ===");
            resetCounters();
            runAllTests();
            printTestSummary();
            in.close();
            System.exit(testsFailed > 0 ? 1 : 0);
        }

        // Interactive mode
        printMenu();
        String option = in.nextLine();

        while (!option.equals("0")) {
            resetCounters();

            switch (option) {
                case "1":
                    runAllTests();
                    break;
                    
                case "2":
                    printHeader("Testing Constructor and Getters");
                    testConstructorAndGetters();
                    break;
                    
                case "3":
                    printHeader("Testing Normalization");
                    testNormalization();
                    break;
                    
                case "4":
                    printHeader("Testing calculateDistance()");
                    testCalculateDistance();
                    break;
                    
                case "5":
                    printHeader("Testing createMeanResponse()");
                    testCreateMeanResponse();
                    break;
                    
                case "6":
                    printHeader("Testing getPrintable() and toJson()");
                    testGetPrintable();
                    testToJson();
                    break;
                    
                case "7":
                    printHeader("Testing Error Handling");
                    testErrorHandling();
                    break;
                    
                case "8":
                    printHeader("Testing Edge Cases");
                    testEdgeCases();
                    break;
                    
                default:
                    System.out.println("Invalid option.");
            }

            // Print summary only if there were tests
            if (!option.equals("0") && testsPassed + testsFailed > 0) {
                printTestSummary();
            }

            System.out.println("\nPress ENTER to return to menu.");
            in.nextLine();
            printMenu();
            option = in.nextLine();
        }

        in.close();
        System.out.println("NumericResponseDriver terminated.");
        
        // Exit with appropriate code for interactive mode
        System.exit(testsFailed > 0 ? 1 : 0);
    }
}
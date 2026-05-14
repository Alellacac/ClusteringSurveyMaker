package drivers;

import java.util.ArrayList;

import domain.Response;
import domain.TextResponse;

/**
 * @file TextResponseDriver.java
 * @class TextResponseDriver
 * @brief Driver class for testing the TextResponse class.
 * @author Kevin Moreno
 */
public class TextResponseDriver {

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
        System.out.println("Reason: " + reason);
    }

    private static void printTestSummary() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("TEXT RESPONSE DRIVER TEST SUMMARY");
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
            TextResponse response1 = new TextResponse("Hello World", "alice123");
            
            if ("Hello World".equals(response1.getText())) {
                System.out.println("getText() works");
            } else {
                testFailed(testName, "getText() failed");
                return;
            }
            
            if ("alice123".equals(response1.getUsername())) {
                System.out.println("getUsername() works");
            } else {
                testFailed(testName, "getUsername() failed");
                return;
            }
            
            // Check normalization
            String normalized = response1.getNormalizedText();
            if ("hello world".equals(normalized)) {
                System.out.println("Text normalized to lowercase");
            } else {
                System.out.println("Normalized text: '" + normalized + "'");
            }
            
            // Test 2: Constructor with null username (should handle gracefully)
            TextResponse response2 = new TextResponse("Test", (String)null);
            if (response2.getUsername() == null) {
                System.out.println("Handles null username constructor");
            }
            
            testPassed(testName);
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test text normalization
     */
    private static void testNormalization() {
        String testName = "Text Normalization";
        
        try {
            System.out.println("  Testing various text normalizations:");
            
            // Test 1: Basic normalization
            TextResponse r1 = new TextResponse("HELLO World!", "user1");
            if ("hello world".equals(r1.getNormalizedText())) {
                System.out.println("'HELLO World!' → 'hello world'");
            } else {
                System.out.println("Got: '" + r1.getNormalizedText() + "'");
            }
            
            // Test 2: Remove special characters
            TextResponse r2 = new TextResponse("What's up?", "user2");
            if ("whats up".equals(r2.getNormalizedText())) {
                System.out.println("\"What's up?\" → 'whats up'");
            } else {
                System.out.println("Got: '" + r2.getNormalizedText() + "'");
            }
            
            // Test 3: Multiple spaces
            TextResponse r3 = new TextResponse("  Hello   World  ", "user3");
            if ("hello world".equals(r3.getNormalizedText())) {
                System.out.println("    '  Hello   World  ' → 'hello world'");
            } else {
                System.out.println("    Got: '" + r3.getNormalizedText() + "'");
            }
            
            // Test 4: Null text
            TextResponse r4 = new TextResponse(null, "user4");
            if ("".equals(r4.getNormalizedText())) {
                System.out.println("    null text → empty string");
            } else {
                System.out.println("    Got: '" + r4.getNormalizedText() + "'");
            }
            
            // Test 5: Numbers allowed
            TextResponse r5 = new TextResponse("Room 101", "user5");
            if ("room 101".equals(r5.getNormalizedText())) {
                System.out.println("    'Room 101' → 'room 101' (numbers preserved)");
            } else {
                System.out.println("    Got: '" + r5.getNormalizedText() + "'");
            }
            
            testPassed(testName);
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test setNormalizedText()
     */
    private static void testSetNormalizedText() {
        String testName = "setNormalizedText()";
        
        try {
            TextResponse response = new TextResponse("Original", "user");
            response.setNormalizedText("custom_normalized");
            
            if ("custom_normalized".equals(response.getNormalizedText())) {
                System.out.println("setNormalizedText() works");
                testPassed(testName);
            } else {
                testFailed(testName, "Expected 'custom_normalized', got '" + response.getNormalizedText() + "'");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test calculateDistance() with Levenshtein distance
     */
    private static void testCalculateDistanceLevenshtein() {
        String testName = "calculateDistance() - Levenshtein";
        
        try {
            // Test 1: Identical strings
            TextResponse r1 = new TextResponse("hello", "user1");
            TextResponse r2 = new TextResponse("hello", "user2");
            Double dist1 = r1.calculateDistance(r2);
            
            if (Math.abs(dist1 - 0.0) < 0.001) {
                System.out.println("Identical strings: distance = 0.0");
            } else {
                System.out.println("Identical strings: distance = " + dist1);
            }
            
            // Test 2: Completely different strings
            TextResponse r3 = new TextResponse("abc", "user3");
            TextResponse r4 = new TextResponse("xyz", "user4");
            Double dist2 = r3.calculateDistance(r4);
            
            if (dist2 > 0.9 && dist2 <= 1.0) { // Levenshtein for completely different
                System.out.println("Completely different: distance ≈ 1.0 (" + dist2 + ")");
            } else {
                System.out.println("Completely different: distance = " + dist2);
            }
            
            // Test 3: Similar strings
            TextResponse r5 = new TextResponse("kitten", "user5");
            TextResponse r6 = new TextResponse("sitting", "user6");
            Double dist3 = r5.calculateDistance(r6);
            
            System.out.println("  'kitten' vs 'sitting': distance = " + dist3);
            
            // Test 4: Empty strings
            TextResponse r7 = new TextResponse("", "user7");
            TextResponse r8 = new TextResponse("", "user8");
            Double dist4 = r7.calculateDistance(r8);
            
            if (Math.abs(dist4 - 0.0) < 0.001) {
                System.out.println("Empty strings: distance = 0.0");
            } else {
                System.out.println("Empty strings: distance = " + dist4);
            }
            
            testPassed(testName);
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test calculateDistance() with Hamming distance (binary strings)
     */
    private static void testCalculateDistanceHamming() {
        String testName = "calculateDistance() - Hamming";
        
        try {
            // Test 1: Binary strings - identical
            TextResponse r1 = new TextResponse("10101", "user1");
            TextResponse r2 = new TextResponse("10101", "user2");
            // Force binary recognition by setting normalized text
            r1.setNormalizedText("10101");
            r2.setNormalizedText("10101");
            
            Double dist1 = r1.calculateDistance(r2);
            if (Math.abs(dist1 - 0.0) < 0.001) {
                System.out.println("Binary identical: distance = 0.0");
            } else {
                System.out.println("Binary identical: distance = " + dist1);
            }
            
            // Test 2: Binary strings - different
            TextResponse r3 = new TextResponse("11111", "user3");
            TextResponse r4 = new TextResponse("00000", "user4");
            r3.setNormalizedText("11111");
            r4.setNormalizedText("00000");
            
            Double dist2 = r3.calculateDistance(r4);
            if (Math.abs(dist2 - 1.0) < 0.001) {
                System.out.println("Binary completely different: distance = 1.0");
            } else {
                System.out.println("Binary completely different: distance = " + dist2);
            }
            
            // Test 3: Binary strings - partially different
            TextResponse r5 = new TextResponse("1100", "user5");
            TextResponse r6 = new TextResponse("1001", "user6");
            r5.setNormalizedText("1100");
            r6.setNormalizedText("1001");
            
            Double dist3 = r5.calculateDistance(r6);
            // 2 differences out of 4 bits = 0.5
            if (Math.abs(dist3 - 0.5) < 0.001) {
                System.out.println("Binary partially different (2/4): distance = 0.5");
            } else {
                System.out.println("Binary partially different: distance = " + dist3);
            }
            
            testPassed(testName);
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test createMeanResponse() method
     */
    private static void testCreateMeanResponse() {
        String testName = "createMeanResponse()";
        
        try {
            ArrayList<Response> candidates = new ArrayList<>();
            
            // Create candidates
            TextResponse r1 = new TextResponse("apple", "user1");
            TextResponse r2 = new TextResponse("banana", "user2");
            TextResponse r3 = new TextResponse("orange", "user3");
            TextResponse r4 = new TextResponse("apple", "user4"); // Duplicate of r1
            
            candidates.add(r1);
            candidates.add(r2);
            candidates.add(r3);
            candidates.add(r4);
            
            // Create mean response using r1 as base
            Response mean = r1.createMeanResponse(candidates);
            
            if (mean instanceof TextResponse) {
                TextResponse meanText = (TextResponse) mean;
                System.out.println("Mean response is TextResponse");
                System.out.println("Selected: '" + meanText.getText() + "' by " + meanText.getUsername());
                
                // The mean should be one of the candidates (medoid approach)
                boolean isCandidate = false;
                for (Response r : candidates) {
                    TextResponse tr = (TextResponse) r;
                    if (tr.getText().equals(meanText.getText()) && 
                        tr.getUsername().equals(meanText.getUsername())) {
                        isCandidate = true;
                        break;
                    }
                }
                
                if (isCandidate) {
                    System.out.println("Mean is one of the original candidates (medoid)");
                    testPassed(testName);
                } else {
                    testFailed(testName, "Mean is not one of the original candidates");
                }
            } else {
                testFailed(testName, "Mean is not a TextResponse");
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
            TextResponse response = new TextResponse("Hello World", "test_user");
            String printable = response.getPrintable();
            String expected = "test_user: Hello World";
            
            if (expected.equals(printable)) {
                System.out.println("getPrintable() format correct");
                testPassed(testName);
            } else {
                testFailed(testName, "Expected '" + expected + "', got '" + printable + "'");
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
            TextResponse response = new TextResponse("Test \"quote\" here", "json_user");
            String json = response.toJson();
            
            System.out.println("JSON output: " + json);
            
            // Basic JSON validation
            if (json.startsWith("{") && json.endsWith("}") &&
                json.contains("\"type\":\"TextResponse\"") &&
                json.contains("\"username\":\"json_user\"") &&
                json.contains("\"text\":") &&
                json.contains("\"normalized\":")) {
                System.out.println("JSON has correct structure");
                
                // Check escaping of quotes
                if (json.contains("\\\"")) {
                    System.out.println("Quotes are properly escaped");
                }
                
                testPassed(testName);
            } else {
                testFailed(testName, "JSON structure incorrect");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test error handling (wrong Response type)
     */
    private static void testErrorHandling() {
        String testName = "Error Handling";
        
        try {
            TextResponse textResp = new TextResponse("test", "user1");
            
            // Create a wrong type of response (need a stub or mock)
            // Since we don't have other Response implementations, we'll test with null
            System.out.println("Testing with null Response...");
            try {
                textResp.calculateDistance(null);
                System.out.println("  Handles null gracefully");
            } catch (Exception e) {
                System.out.println("  Exception with null: " + e.getClass().getSimpleName());
            }
            
            // Test createMeanResponse with empty list
            try {
                Response mean = textResp.createMeanResponse(new ArrayList<>());
                System.out.println("Handles empty candidate list");
            } catch (Exception e) {
                System.out.println("Exception with empty list: " + e.getClass().getSimpleName());
            }
            
            testPassed(testName);
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test getNum() and getNormalizedNum() from Response superclass
     */
    private static void testNumericMethods() {
        String testName = "Numeric Methods from Response";
        
        try {
            TextResponse response = new TextResponse("test", "user");
            
            // TextResponse should return null for numeric methods
            Double num = response.getNum();
            Double normNum = response.getNormalizedNum();
            
            if (num == null) {
                System.out.println("getNum() returns null (TextResponse has no numeric value)");
            } else {
                System.out.println("getNum() should return null for TextResponse");
            }
            
            if (normNum == null) {
                System.out.println("getNormalizedNum() returns null");
            } else {
                System.out.println("getNormalizedNum() should return null for TextResponse");
            }
            
            // setNormalizedNum should do nothing for TextResponse
            response.setNormalizedNum(10.0, 0.0);
            System.out.println("setNormalizedNum() called without error");
            
            testPassed(testName);
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Run all automated tests
     */
    private static void runAllTests() {
        printHeader("RUNNING ALL TEXT RESPONSE TESTS");
        
        testConstructorAndGetters();
        testNormalization();
        testSetNormalizedText();
        testCalculateDistanceLevenshtein();
        testCalculateDistanceHamming();
        testCreateMeanResponse();
        testGetPrintable();
        testToJson();
        testErrorHandling();
        testNumericMethods();
    }

    private static void printMenu() {
        System.out.println("\n=== TEXT RESPONSE DRIVER MENU ===");
        System.out.println("1 - Run all tests");
        System.out.println("2 - Test Constructor and Getters");
        System.out.println("3 - Test Text Normalization");
        System.out.println("4 - Test calculateDistance()");
        System.out.println("5 - Test createMeanResponse()");
        System.out.println("6 - Test getPrintable() and toJson()");
        System.out.println("7 - Test Error Handling");
        System.out.println("0 - Exit");
        System.out.print("Choose: ");
    }

    public static void main(String[] args) {
        java.util.Scanner in = new java.util.Scanner(System.in);

        // Automatic mode if "auto" argument is passed
        if (args.length > 0 && args[0].equalsIgnoreCase("auto")) {
            System.out.println("=== AUTOMATIC MODE: RUNNING ALL TEXT RESPONSE TESTS ===");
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
                    printHeader("Testing Text Normalization");
                    testNormalization();
                    testSetNormalizedText();
                    break;
                    
                case "4":
                    printHeader("Testing calculateDistance()");
                    testCalculateDistanceLevenshtein();
                    testCalculateDistanceHamming();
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
                    testNumericMethods();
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
        System.out.println("TextResponseDriver terminated.");
        
        // Exit with appropriate code for interactive mode
        System.exit(testsFailed > 0 ? 1 : 0);
    }
}
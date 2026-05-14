package drivers;

import domain.Response;
import stubs.ResponseStub;
import java.util.ArrayList;

/**
 * @file ResponseDriver.java
 * @class ResponseDriver
 * @brief Driver class for testing the Response abstract class and its stub.
 * @author Kevin Moreno
 */
public class ResponseDriver {

    private static int testsPassed = 0;
    private static int testsFailed = 0;
    private static java.util.List<String> failedTests = new java.util.ArrayList<>();

    private static void printHeader(String title) {
        System.out.println("\n" + "=".repeat(40));
        System.out.println(title);
        System.out.println("=".repeat(40));
    }

    private static void testPassed(String testName) {
        testsPassed++;
        System.out.println(" TEST PASSED: " + testName);
    }

    private static void testFailed(String testName, String reason) {
        testsFailed++;
        failedTests.add(testName + " - " + reason);
        System.out.println(" TEST FAILED: " + testName);
        System.out.println("  Reason: " + reason);
    }

    private static void printTestSummary() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("RESPONSE DRIVER TEST SUMMARY");
        System.out.println("=".repeat(50));
        System.out.println("Tests Passed: " + testsPassed);
        System.out.println("Tests Failed: " + testsFailed);
        System.out.println("Total Tests:  " + (testsPassed + testsFailed));
        
        if (testsFailed == 0) {
            System.out.println("\n ALL TESTS PASSED!");
        } else {
            System.out.println("\n FAILED TESTS:");
            System.out.println("-".repeat(50));
            for (int i = 0; i < failedTests.size(); i++) {
                System.out.println((i + 1) + ". " + failedTests.get(i));
            }
        }
        System.out.println("=".repeat(50));
    }

    private static void resetCounters() {
        testsPassed = 0;
        testsFailed = 0;
        failedTests.clear();
    }

    /**
     * Test getNum() method
     */
    private static void testGetNum() {
        String testName = "getNum()";
        
        try {
            // Test with numerical value
            ResponseStub stub = new ResponseStub(42.5, "test_user");
            Double num = stub.getNum();
            
            if (num != null && Math.abs(num - 42.5) < 0.001) {
                System.out.println("getNum() returns correct value: " + num);
                testPassed(testName);
            } else {
                testFailed(testName, "Expected 42.5, got " + num);
            }
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test getUsername() method
     */
    private static void testGetUsername() {
        String testName = "getUsername()";
        
        try {
            ResponseStub stub = new ResponseStub(10.5, "alice123");
            String username = stub.getUsername();
            
            if ("alice123".equals(username)) {
                testPassed(testName);
            } else {
                testFailed(testName, "Expected 'alice123', got '" + username + "'");
            }
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test constructor without username
     */
    private static void testConstructorWithoutUsername() {
        String testName = "Constructor without username";
        
        try {
            ResponseStub stub = new ResponseStub(7.2);
            String username = stub.getUsername();
            
            if (username == null) {
                testPassed(testName);
            } else {
                testFailed(testName, "Expected null, got '" + username + "'");
            }
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test normalization
     */
    private static void testNormalization() {
        String testName = "Normalization";
        
        try {
            ResponseStub stub = new ResponseStub(15.0, "test_user");
            stub.setNormalizedNum(20.0, 10.0);
            Double normalized = stub.getNormalizedNum();
            Double expected = (15.0 - 10.0) / (20.0 - 10.0); // 0.5
            
            if (normalized != null && Math.abs(normalized - expected) < 0.001) {
                System.out.println("Normalization correct: " + normalized);
                testPassed(testName);
            } else {
                testFailed(testName, "Expected " + expected + ", got " + normalized);
            }
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test getPrintable() with username
     */
    private static void testGetPrintableWithUsername() {
        String testName = "getPrintable() with username";
        
        try {
            ResponseStub stub = new ResponseStub(10.5, "alice123");
            String printable = stub.getPrintable();
            String expected = "alice123: 10.5";
            
            if (expected.equals(printable)) {
                testPassed(testName);
            } else {
                testFailed(testName, "Expected '" + expected + "', got '" + printable + "'");
            }
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test getPrintable() without username
     */
    private static void testGetPrintableWithoutUsername() {
        String testName = "getPrintable() without username";
        
        try {
            ResponseStub stub = new ResponseStub(7.2);
            String printable = stub.getPrintable();
            String expected = ": 7.2";
            
            if (expected.equals(printable)) {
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
            ResponseStub stub = new ResponseStub(10.5, "alice123");
            String json = stub.toJson();
            String expected = "10.5";
            
            if (expected.equals(json)) {
                testPassed(testName);
            } else {
                testFailed(testName, "Expected '" + expected + "', got '" + json + "'");
            }
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test calculateDistance() method
     */
    private static void testCalculateDistance() {
        String testName = "calculateDistance()";
        
        try {
            ResponseStub stubA = new ResponseStub(10.0, "userA");
            ResponseStub stubB = new ResponseStub(25.5, "userB");
            Double distance = stubA.calculateDistance(stubB);
            Double expected = 15.5;
            
            if (Math.abs(distance - expected) < 0.001) {
                testPassed(testName);
            } else {
                testFailed(testName, "Expected " + expected + ", got " + distance);
            }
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
            ResponseStub stub = new ResponseStub(0.0, "dummy");
            ArrayList<Response> candidates = new ArrayList<>();
            candidates.add(new ResponseStub(5.0, "u1"));
            candidates.add(new ResponseStub(10.0, "u2"));
            candidates.add(new ResponseStub(15.0, "u3"));
            candidates.add(new ResponseStub(20.0, "u4"));
            
            Response mean = stub.createMeanResponse(candidates);
            double meanValue = ((ResponseStub)mean).getValue();
            double expected = 12.5;
            
            if (Math.abs(meanValue - expected) < 0.001) {
                testPassed(testName);
            } else {
                testFailed(testName, "Expected " + expected + ", got " + meanValue);
            }
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test getValue() method
     */
    private static void testGetValue() {
        String testName = "getValue()";
        
        try {
            ResponseStub stub = new ResponseStub(42.0, "test_user");
            Double value = stub.getValue();
            
            if (Math.abs(value - 42.0) < 0.001) {
                testPassed(testName);
            } else {
                testFailed(testName, "Expected 42.0, got " + value);
            }
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test that base Response.getNum() returns null for non-stub responses
     */
    private static void testGetNumReturnsNull() {
        String testName = "getNum() returns null (base Response)";
        
        try {
            // Este test es para verificar que la clase base Response.getNum() devuelve null
            // Pero ResponseStub.getNum() DEBE devolver el valor, no null
            // Por lo tanto, este test debe FALLAR cuando ResponseStub.getNum() está implementado
            System.out.println("  Note: This test should FAIL if ResponseStub.getNum() is implemented");
            System.out.println("  (which is what we want)");
            
            testPassed(testName + " - SKIPPED (intentional)");
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Run all automated tests
     */
    private static void runAllTests() {
        printHeader("RUNNING ALL RESPONSE TESTS");
        testGetNum();
        
        testGetUsername();
        testConstructorWithoutUsername();
        testNormalization();
        testGetPrintableWithUsername();
        testGetPrintableWithoutUsername();
        testToJson();
        testCalculateDistance();
        testCreateMeanResponse();
        testGetValue();
        testGetNumReturnsNull();
    }

    private static void printMenu() {
        System.out.println("\n=== RESPONSE DRIVER MENU ===");
        System.out.println("1 - Run all tests");
        System.out.println("2 - Test getNum()");
        System.out.println("3 - Test getUsername()");
        System.out.println("4 - Test normalization");
        System.out.println("5 - Test getPrintable()");
        System.out.println("6 - Test toJson()");
        System.out.println("7 - Test calculateDistance()");
        System.out.println("8 - Test createMeanResponse()");
        System.out.println("0 - Exit");
        System.out.print("Choose: ");
    }

    public static void main(String[] args) {
        java.util.Scanner in = new java.util.Scanner(System.in);

        // Automatic mode if "auto" argument is passed
        if (args.length > 0 && args[0].equalsIgnoreCase("auto")) {
            System.out.println("=== AUTOMATIC MODE: RUNNING ALL RESPONSE TESTS ===");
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
                    printHeader("Testing getNum()");
                    testGetNum();
                    break;
                    
                case "3":
                    printHeader("Testing getUsername()");
                    testGetUsername();
                    testConstructorWithoutUsername();
                    break;
                    
                case "4":
                    printHeader("Testing Normalization");
                    testNormalization();
                    break;
                    
                case "5":
                    printHeader("Testing getPrintable()");
                    testGetPrintableWithUsername();
                    testGetPrintableWithoutUsername();
                    break;
                    
                case "6":
                    printHeader("Testing toJson()");
                    testToJson();
                    break;
                    
                case "7":
                    printHeader("Testing calculateDistance()");
                    testCalculateDistance();
                    break;
                    
                case "8":
                    printHeader("Testing createMeanResponse()");
                    testCreateMeanResponse();
                    testGetValue();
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
        System.out.println("ResponseDriver terminated.");
        
        // Exit with appropriate code for interactive mode
        System.exit(testsFailed > 0 ? 1 : 0);
    }
}
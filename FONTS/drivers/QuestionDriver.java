package drivers;

import java.util.ArrayList;

import domain.Response;
import stubs.QuestionStub;
import stubs.ResponseStub;

/**
 * @file QuestionDriver.java
 * @class QuestionDriver
 * @brief Driver class for testing the Question abstract class.
 *
 *        This driver tests the concrete methods of the Question class
 *        using the QuestionStub for instantiation.
 *
 * @author Kevin Moreno
 */
public class QuestionDriver {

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
        System.out.println(" TEST PASSED: " + testName);
    }

    private static void testFailed(String testName, String reason) {
        testsFailed++;
        failedTests.add(testName + " - " + reason);
        System.out.println("TEST FAILED: " + testName);
        System.out.println("Reason: " + reason);
    }

    private static void printTestSummary() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("QUESTION DRIVER TEST SUMMARY");
        System.out.println("=".repeat(60));
        System.out.println("Tests Passed: " + testsPassed);
        System.out.println("Tests Failed: " + testsFailed);
        System.out.println("Total Tests:  " + (testsPassed + testsFailed));
        
        if (testsFailed == 0) {
            System.out.println("\n ALL TESTS PASSED!");
        } else {
            System.out.println("\n FAILED TESTS:");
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
            // Test 1: Constructor with weight
            QuestionStub question1 = new QuestionStub("What is your age?", 2.5, 1);
            
            if (question1.getText().equals("What is your age?")) {
                System.out.println("getText() works");
            } else {
                testFailed(testName, "getText() failed");
                return;
            }
            
            if (Math.abs(question1.getPonderation() - 2.5) < 0.001) {
                System.out.println("getPonderation() works");
            } else {
                testFailed(testName, "getPonderation() failed");
                return;
            }
            
            if (question1.getId() != null) {
                System.out.println("getId() returns non-null UUID");
            } else {
                testFailed(testName, "getId() returned null");
                return;
            }
            
            if (question1.getTypeQuestion() == 1) {
                System.out.println("getTypeQuestion() works");
            } else {
                testFailed(testName, "getTypeQuestion() failed");
                return;
            }
            
            // Test 2: Constructor without weight (default should be 1.0)
            QuestionStub question2 = new QuestionStub("Test question", null, 0);
            if (Math.abs(question2.getPonderation() - 1.0) < 0.001) {
                System.out.println("Default weight is 1.0");
                testPassed(testName);
            } else {
                testFailed(testName, "Default weight should be 1.0, got " + question2.getPonderation());
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test setPonderation() and setText()
     */
    private static void testSetters() {
        String testName = "Setters (setPonderation, setText)";
        
        try {
            QuestionStub question = new QuestionStub("Original text", 1.0, -1);
            
            // Test setPonderation
            question.setPonderation(3.5);
            if (Math.abs(question.getPonderation() - 3.5) < 0.001) {
                System.out.println("setPonderation() works");
            } else {
                testFailed(testName, "setPonderation() failed");
                return;
            }
            
            // Test setText
            question.setText("Updated text");
            if (question.getText().equals("Updated text")) {
                System.out.println("setText() works");
                testPassed(testName);
            } else {
                testFailed(testName, "setText() failed");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test answerQuestion() method
     */
    private static void testAnswerQuestion() {
        String testName = "answerQuestion()";
        
        try {
            QuestionStub question = new QuestionStub("Test question", 1.0, 0);
            
            // Add first response
            ResponseStub response1 = new ResponseStub(25.0, "user1");
            question.answerQuestion(response1);
            
            ArrayList<String> responders = question.getResponders();
            if (responders.size() == 1 && responders.contains("user1")) {
                System.out.println("First response added correctly");
            } else {
                testFailed(testName, "First response not added properly");
                return;
            }
            
            // Add second response
            ResponseStub response2 = new ResponseStub(30.0, "user2");
            question.answerQuestion(response2);
            
            responders = question.getResponders();
            if (responders.size() == 2 && responders.contains("user2")) {
                System.out.println("Second response added correctly");
            } else {
                testFailed(testName, "Second response not added properly");
                return;
            }
            
            // Update existing response
            ResponseStub response1Updated = new ResponseStub(28.0, "user1");
            question.answerQuestion(response1Updated);
            
            responders = question.getResponders();
            if (responders.size() == 2) {
                System.out.println("Response update works (no duplicate users)");
            } else {
                testFailed(testName, "Response update created duplicate");
                return;
            }
            
            // Test with null response (should be ignored)
            question.answerQuestion(null);
            if (question.getResponders().size() == 2) {
                System.out.println("Null response correctly ignored");
                testPassed(testName);
            } else {
                testFailed(testName, "Null response was not ignored");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test getResponseByUsername() method
     */
    private static void testGetResponseByUsername() {
        String testName = "getResponseByUsername()";
        
        try {
            QuestionStub question = new QuestionStub("Test question", 1.0, 3);
            
            // Add responses
            ResponseStub response1 = new ResponseStub(10.0, "alice");
            ResponseStub response2 = new ResponseStub(20.0, "bob");
            question.answerQuestion(response1);
            question.answerQuestion(response2);
            
            // Test existing user
            Response found = question.getResponseByUsername("alice");
            if (found != null && "alice".equals(found.getUsername())) {
                System.out.println("Found response for existing user 'alice'");
            } else {
                testFailed(testName, "Could not find response for 'alice'");
                return;
            }
            
            // Test non-existing user
            Response notFound = question.getResponseByUsername("charlie");
            if (notFound == null) {
                System.out.println("Correctly returned null for non-existing user");
            } else {
                testFailed(testName, "Should return null for non-existing user");
                return;
            }
            
            // Test null username
            Response nullUser = question.getResponseByUsername(null);
            if (nullUser == null) {
                System.out.println("Correctly returned null for null username");
                testPassed(testName);
            } else {
                testFailed(testName, "Should return null for null username");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test getNormalizedResponses() method
     */
    private static void testGetNormalizedResponses() {
        String testName = "getNormalizedResponses()";
        
        try {
            QuestionStub question = new QuestionStub("Rate from 1-10", 1.0, -1);
            
            // Add numeric responses
            ResponseStub r1 = new ResponseStub(1.0, "user1");
            ResponseStub r2 = new ResponseStub(5.0, "user2");
            ResponseStub r3 = new ResponseStub(10.0, "user3");
            
            question.answerQuestion(r1);
            question.answerQuestion(r2);
            question.answerQuestion(r3);
            
            ArrayList<Response> normalized = question.getNormalizedResponses();
            
            if (normalized.size() == 3) {
                System.out.println("Returns correct number of responses");
            } else {
                testFailed(testName, "Expected 3 responses, got " + normalized.size());
                return;
            }
            
            // Check that normalization values are set
            boolean allNormalized = true;
            for (Response r : normalized) {
                Double norm = r.getNormalizedNum();
                if (norm == null) {
                    allNormalized = false;
                    break;
                }
            }
            
            if (allNormalized) {
                System.out.println("All responses have normalized values");
                for (Response r : normalized) {
                    if ("user1".equals(r.getUsername())) {
                        if (Math.abs(r.getNormalizedNum() - 0.0) < 0.001) {
                            System.out.println("user1 correctly normalized to 0.0");
                        }
                    } else if ("user3".equals(r.getUsername())) {
                        if (Math.abs(r.getNormalizedNum() - 1.0) < 0.001) {
                            System.out.println("user3 correctly normalized to 1.0");
                        }
                    }
                }
                
                testPassed(testName);
            } else {
                testFailed(testName, "Not all responses were normalized");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test getPrintableAnswers() method
     */
    private static void testGetPrintableAnswers() {
        String testName = "getPrintableAnswers()";
        
        try {
            QuestionStub question = new QuestionStub("What is your name?", 1.0, 0);
            
            ResponseStub r1 = new ResponseStub(null, "alice");
            ResponseStub r2 = new ResponseStub(null, "bob");
            question.answerQuestion(r1);
            question.answerQuestion(r2);
            
            ArrayList<String> printable = question.getPrintableAnswers();
            
            if (printable.size() == 2) {
                System.out.println("Returns correct number of printable answers");
            } else {
                testFailed(testName, "Expected 2 printable answers, got " + printable.size());
                return;
            }
            
            // Check format
            boolean correctFormat = true;
            for (String p : printable) {
                if (!p.contains(":")) {
                    correctFormat = false;
                    break;
                }
            }
            
            if (correctFormat) {
                System.out.println("Printable answers have correct format");
                testPassed(testName);
            } else {
                testFailed(testName, "Printable answers have incorrect format");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test getResponders() and getResponses() methods
     */
    private static void testRespondersAndResponses() {
        String testName = "getResponders() and getResponses()";
        
        try {
            QuestionStub question = new QuestionStub("Test question", 1.0, 2);
            
            // Add responses
            String[] users = {"userA", "userB", "userC"};
            for (String user : users) {
                question.answerQuestion(new ResponseStub(100.0, user));
            }
            
            // Test getResponders()
            ArrayList<String> responders = question.getResponders();
            if (responders.size() == 3) {
                System.out.println("   getResponders() returns correct count");
                
                boolean allUsersFound = true;
                for (String user : users) {
                    if (!responders.contains(user)) {
                        allUsersFound = false;
                        break;
                    }
                }
                
                if (allUsersFound) {
                    System.out.println("All usernames are in responders list");
                } else {
                    testFailed(testName, "Not all usernames found in responders");
                    return;
                }
            } else {
                testFailed(testName, "getResponders() returned " + responders.size() + " instead of 3");
                return;
            }
            
            // Test getResponses()
            ArrayList<Response> responses = question.getResponses();
            if (responses.size() == 3) {
                System.out.println("getResponses() returns correct count");
                
                boolean allResponsesValid = true;
                for (Response r : responses) {
                    if (r == null || r.getUsername() == null) {
                        allResponsesValid = false;
                        break;
                    }
                }
                
                if (allResponsesValid) {
                    System.out.println("All responses are valid");
                    testPassed(testName);
                } else {
                    testFailed(testName, "Some responses are invalid");
                }
            } else {
                testFailed(testName, "getResponses() returned " + responses.size() + " instead of 3");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
        }
    }

    /**
     * Test min/max tracking with numeric responses
     */
    private static void testMinMaxFixed() {
        String testName = "Min/Max Fixed Test";
        
        try {
            QuestionStub question = new QuestionStub("Fixed test", 1.0, -1);
            
            // Ahora debería funcionar
            ResponseStub minResp = new ResponseStub(0.0, "min");
            ResponseStub maxResp = new ResponseStub(100.0, "max");
            
            question.answerQuestion(minResp);
            question.answerQuestion(maxResp);
            
            ArrayList<Response> normalized = question.getNormalizedResponses();
            
            System.out.println("Testing normalization with getNum() implemented:");
            System.out.println("  min: 0.0, max: 100.0");
            
            boolean ok = true;
            for (Response r : normalized) {
                ResponseStub stub = (ResponseStub) r;
                Double norm = r.getNormalizedNum();
                
                System.out.println("  " + stub.getUsername() + 
                                ": value=" + stub.getValue() + 
                                ", norm=" + norm +
                                ", getNum()=" + r.getNum());  // Verificar getNum()
                
                if ("min".equals(stub.getUsername())) {
                    if (Math.abs(norm - 0.0) > 0.001) {
                        ok = false;
                        System.out.println("Should be 0.0");
                    } else {
                        System.out.println("Correctly normalized to 0.0");
                    }
                }
                if ("max".equals(stub.getUsername())) {
                    if (Math.abs(norm - 1.0) > 0.001) {
                        ok = false;
                        System.out.println("Should be 1.0");
                    } else {
                        System.out.println("Correctly normalized to 1.0");
                    }
                }
            }
            
            if (ok) {
                testPassed(testName);
            } else {
                testFailed(testName, "Normalization still incorrect even with getNum()");
            }
            
        } catch (Exception e) {
            testFailed(testName, "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Run all automated tests
     */
    private static void runAllTests() {
        printHeader("RUNNING ALL QUESTION TESTS");
        
        testConstructorAndGetters();
        testSetters();
        testAnswerQuestion();
        testGetResponseByUsername();
        testGetNormalizedResponses();
        testGetPrintableAnswers();
        testRespondersAndResponses();
        testMinMaxFixed();
    }

    private static void printMenu() {
        System.out.println("\n=== QUESTION DRIVER MENU ===");
        System.out.println("1 - Run all tests");
        System.out.println("2 - Test Constructor and Getters");
        System.out.println("3 - Test Setters");
        System.out.println("4 - Test answerQuestion()");
        System.out.println("5 - Test getResponseByUsername()");
        System.out.println("6 - Test getNormalizedResponses()");
        System.out.println("7 - Test getPrintableAnswers()");
        System.out.println("8 - Test Responders and Responses");
        System.out.println("9 - Test Min/Max Tracking");
        System.out.println("0 - Exit");
        System.out.print("Choose: ");
    }

    public static void main(String[] args) {
        java.util.Scanner in = new java.util.Scanner(System.in);

        // Automatic mode if "auto" argument is passed
        if (args.length > 0 && args[0].equalsIgnoreCase("auto")) {
            System.out.println("=== AUTOMATIC MODE: RUNNING ALL QUESTION TESTS ===");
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
                    printHeader("Testing Setters");
                    testSetters();
                    break;
                    
                case "4":
                    printHeader("Testing answerQuestion()");
                    testAnswerQuestion();
                    break;
                    
                case "5":
                    printHeader("Testing getResponseByUsername()");
                    testGetResponseByUsername();
                    break;
                    
                case "6":
                    printHeader("Testing getNormalizedResponses()");
                    testGetNormalizedResponses();
                    break;
                    
                case "7":
                    printHeader("Testing getPrintableAnswers()");
                    testGetPrintableAnswers();
                    break;
                    
                case "8":
                    printHeader("Testing Responders and Responses");
                    testRespondersAndResponses();
                    break;
                    
                case "9":
                    printHeader("Testing Min/Max Tracking");
                    testMinMaxFixed();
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
        System.out.println("QuestionDriver terminated.");
        
        // Exit with appropriate code for interactive mode
        System.exit(testsFailed > 0 ? 1 : 0);
    }
}
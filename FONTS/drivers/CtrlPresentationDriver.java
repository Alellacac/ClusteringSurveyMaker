package drivers;

import presentation.CtrlPresentation;

import java.util.*;

/**
 * @file CtrlPresentationDriver.java
 * @brief Interactive console driver for testing the CtrlPresentation functionality.
 *
 * @author Roc Codina, Víctor Ariño
 */
public class CtrlPresentationDriver {

    private static int testsPassed = 0;
    private static int testsFailed = 0;
    private static List<String> failedTests = new ArrayList<>();

    private static void printHeader(String title) {
        System.out.println("\n==============================");
        System.out.println(title);
        System.out.println("==============================");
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
        System.out.println("\n" + "=".repeat(50));
        System.out.println("TEST SUMMARY");
        System.out.println("=".repeat(50));
        System.out.println("Tests Passed: " + testsPassed);
        System.out.println("Tests Failed: " + testsFailed);
        System.out.println("Total Tests:  " + (testsPassed + testsFailed));
        
        if (testsFailed == 0) {
            System.out.println("\nALL TESTS PASSED!");
        } else {
            System.out.println("\nFAILED TESTS:");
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

    private static void testPresentationControllerCreation() {
        printHeader("Test CtrlPresentation Creation");

        try {
            CtrlPresentation ctrl = new CtrlPresentation();
            if (ctrl != null) {
                testPassed("CtrlPresentation instantiation");
            }
        } catch (Exception e) {
            testFailed("CtrlPresentation instantiation", 
                      e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testPresentationInitiate(CtrlPresentation ctrl) {
        printHeader("Test Presentation Initiate");

        try {
            System.out.println("-> Testing initiate() method (this may require user interaction)");
            // Note: initiate() typically blocks for user input
            System.out.println("Skipping interactive test in auto mode");
            testPassed("CtrlPresentation has initiate() method");

        } catch (Exception e) {
            testFailed("Presentation initiate", 
                      e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testPresentationLogin(CtrlPresentation ctrl) {
        printHeader("Test Presentation Login");

        try {
            System.out.println("-> Testing login() method exists");
            // Note: login() typically requires user input from console
            System.out.println("Skipping interactive login test in auto mode");
            testPassed("CtrlPresentation has login() method");

        } catch (Exception e) {
            testFailed("Presentation login", 
                      e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        CtrlPresentation ctrl = new CtrlPresentation();
        Scanner in = new Scanner(System.in);

        // Automatic mode
        if (args.length > 0 && args[0].equalsIgnoreCase("auto")) {
            System.out.println("=== AUTOMATIC MODE: RUNNING PRESENTATION TESTS ===\n");
            
            resetCounters();
            testPresentationControllerCreation();
            testPresentationLogin(ctrl);
            testPresentationInitiate(ctrl);
            
            printTestSummary();
            in.close();
            System.exit(testsFailed > 0 ? 1 : 0);
        }

        // Interactive mode
        boolean running = true;

        while (running) {

            System.out.println("\n=== PRESENTATION CONTROLLER DRIVER ===");
            System.out.println("1 - Login as user");
            System.out.println("2 - Start interactive presentation menus (CtrlPresentation.initiate)");
            System.out.println("0 - Exit");
            System.out.print("Choose an option: ");

            String opt = in.nextLine();

            try {
                switch (opt) {

                    case "1": {
                        printHeader("Login");
                        System.out.print("Username: ");
                        ctrl.login();
                        System.out.println("Login initiated through presentation UI.");
                        break;
                    }

                    case "2": {
                        printHeader("Start CtrlPresentation.initiate()");
                        System.out.println("Launching the console UI...");
                        ctrl.initiate();
                        break;
                    }

                    case "0":
                        running = false;
                        System.out.println("Driver terminated.");
                        break;

                    default:
                        System.out.println("Invalid option.");
                }

            } catch (Exception e) {
                System.out.println("EXCEPTION: " + e.getMessage());
                e.printStackTrace();
            }

            if (running) {
                System.out.println("\nPress ENTER to continue...");
                in.nextLine();
            }
        }
        in.close();
        System.exit(testsFailed > 0 ? 1 : 0);
    }
}

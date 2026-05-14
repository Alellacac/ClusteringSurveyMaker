package drivers;

import domaincontrollers.CtrlPerson;
import domain.Person;

import java.util.*;

/**
 * @file CtrlPersonDriver.java
 * @class CtrlPersonDriver
 * @brief Driver for testing the CtrlPerson domain controller.
 *
 *        This driver allows interactive and automated testing of person
 *        management.
 *        It tests creation, lookup, existence checking, and deletion of Person
 *        objects.
 * 
 * @author Roc Cordina, Víctor Ariño
 */
public class CtrlPersonDriver {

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

    private static void testCreatePerson(CtrlPerson ctrl) {
        printHeader("Test createPerson");

        try {
            System.out.println("-> Creating person 'prop1'");
            Person p1 = ctrl.createPerson("prop1");
            
            if ("prop1".equals(p1.getUsername())) {
                testPassed("Create person 'prop1'");
            } else {
                testFailed("Create person 'prop1'", "Username mismatch");
            }

            System.out.println("-> Creating person 'prop2'");
            Person p2 = ctrl.createPerson("prop2");
            
            if ("prop2".equals(p2.getUsername())) {
                testPassed("Create person 'prop2'");
            } else {
                testFailed("Create person 'prop2'", "Username mismatch");
            }

            System.out.println("-> Trying to create 'prop1' again (should throw exception)");
            try {
                ctrl.createPerson("prop1");
                testFailed("Duplicate person detection", "Expected exception not thrown");
            } catch (IllegalArgumentException e) {
                System.out.println("Caught expected exception: " + e.getMessage());
                testPassed("Duplicate person detection");
            }

        } catch (Exception e) {
            testFailed("Create person", e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testObtainPerson(CtrlPerson ctrl) {
        printHeader("Test obtainPerson");

        try {
            Person p = ctrl.obtainPerson("prop1");
            if (p != null && "prop1".equals(p.getUsername())) {
                testPassed("Obtain existing person 'prop1'");
            } else {
                testFailed("Obtain existing person 'prop1'", "Person not found or username mismatch");
            }

            Person notFound = ctrl.obtainPerson("Nonexistent");
            if (notFound == null) {
                testPassed("Obtain non-existing person returns null");
            } else {
                testFailed("Obtain non-existing person", "Should return null");
            }

        } catch (Exception e) {
            testFailed("Obtain person", e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testExistsPerson(CtrlPerson ctrl) {
        printHeader("Test existsPerson");

        try {
            if (ctrl.existsPerson("prop1")) {
                testPassed("Exists check for existing person 'prop1'");
            } else {
                testFailed("Exists check for 'prop1'", "Should return true");
            }

            if (!ctrl.existsPerson("Nonexistent")) {
                testPassed("Exists check for non-existing person");
            } else {
                testFailed("Exists check for non-existing person", "Should return false");
            }

        } catch (Exception e) {
            testFailed("Exists person", e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testDeletePerson(CtrlPerson ctrl) {
        printHeader("Test deletePerson");

        try {
            if (ctrl.deletePerson("prop1")) {
                testPassed("Delete existing person 'prop1'");
            } else {
                testFailed("Delete person 'prop1'", "Should return true");
            }

            if (!ctrl.deletePerson("Nonexistent")) {
                testPassed("Delete non-existing person returns false");
            } else {
                testFailed("Delete non-existing person", "Should return false");
            }

            if (!ctrl.existsPerson("prop1")) {
                testPassed("Verify person 'prop1' no longer exists");
            } else {
                testFailed("Verify deletion", "Person 'prop1' still exists");
            }

        } catch (Exception e) {
            testFailed("Delete person", e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printMenu() {
        System.out.println("\n=== CTRL PERSON DRIVER MENU ===");
        System.out.println("1 - Test createPerson");
        System.out.println("2 - Test obtainPerson");
        System.out.println("3 - Test existsPerson");
        System.out.println("4 - Test deletePerson");
        System.out.println("0 - Exit");
        System.out.print("Choose: ");
    }

    public static void main(String[] args) {
        CtrlPerson ctrl = new CtrlPerson();
        Scanner in = new Scanner(System.in);

        // Modo automático
        if (args.length > 0 && args[0].equalsIgnoreCase("auto")) {
            System.out.println("=== MODO AUTOMÁTICO: EJECUTANDO TODOS LOS TESTS ===\n");
            
            resetCounters();
            testCreatePerson(ctrl);
            testObtainPerson(ctrl);
            testExistsPerson(ctrl);
            testDeletePerson(ctrl);
            
            printTestSummary();
            in.close();
            System.exit(testsFailed > 0 ? 1 : 0);
            return;
        }

        // Modo interactivo
        printMenu();
        String option = in.nextLine();

        while (!option.equals("0")) {
            resetCounters();

            switch (option) {
                case "1":
                    testCreatePerson(ctrl);
                    break;
                case "2":
                    testObtainPerson(ctrl);
                    break;
                case "3":
                    testExistsPerson(ctrl);
                    break;
                case "4":
                    testDeletePerson(ctrl);
                    break;
                default:
                    System.out.println("Invalid option.");
            }

            if (!option.equals("0") && testsPassed + testsFailed > 0) {
                printTestSummary();
            }

            System.out.println("\nPress ENTER to return to menu.");
            in.nextLine();
            printMenu();
            option = in.nextLine();
        }

        in.close();
        System.out.println("Driver terminated.");
        System.exit(testsFailed > 0 ? 1 : 0);
    }
}

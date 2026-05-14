package drivers;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

import domain.AppExceptions;
import domaincontrollers.CtrlDomainGeneral;
import persistence.Config;

/**
 * @file CtrlDomainGeneralDriver.java
 * @class CtrlDomainGeneralDriver
 * @brief Driver class for testing the CtrlDomainGeneral functionalities.
 *
 *        This driver allows manual and automated testing of the domain
 *        controller, including surveys, questions, answers, and clustering.
 *
 * @author Roc Codina, Víctor Ariño
 */

public class CtrlDomainGeneralDriver {

    // Contadores por estrategia (excepto kmeans++)
    private static final int STRATEGY_COUNT = 6;
    private static final String[] algNames = {"K-Means (Random)", "K-Means++", "K-Medoids (Random)", "K-Medoids++", "NoOpt (Random)", "NoOpt++"};
    private static int[] stratTestsPassed = new int[STRATEGY_COUNT];
    private static int[] stratTestsTotal = new int[STRATEGY_COUNT];

    private static int testsPassed = 0;
    private static int testsFailed = 0;
    private static List<String> failedTests = new ArrayList<>();
    private static final String EXAMPLES_DIR = "./" + Config.getDataPath() + "testSurveys/";
    private static final String EXPECTED_DIR = "./" + Config.getDataPath() + "expectedResults/";
    private static final String DEFAULT_DATASET = "./" + Config.getDataPath() + "testSurveys/dataset1.csv";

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

        // Mostrar resumen de tests de estrategias que no son kmeans++
        System.out.println("\nResumen de tests por estrategia:");
        for (int i = 0; i < STRATEGY_COUNT; ++i) {
            System.out.println("  " + algNames[i] + ": " + stratTestsPassed[i] + "/" + stratTestsTotal[i]);
        }
    }

    private static void resetCounters() {
        testsPassed = 0;
        testsFailed = 0;
        failedTests.clear();
        for (int i = 0; i < STRATEGY_COUNT; ++i) {
            stratTestsPassed[i] = 0;
            stratTestsTotal[i] = 0;
        }
    }

    /**
     * Create a clean controller instance, handling any initialization errors
     */
    private static CtrlDomainGeneral createCleanController() {
        try {
            return new CtrlDomainGeneral();
        } catch (Exception e) {
            // Si falla al cargar datos, intentar una vez más
            try {
                return new CtrlDomainGeneral();
            } catch (Exception e2) {
                throw new RuntimeException("Failed to create controller", e2);
            }
        }
    }

    private static List<File> getAllCSVFiles() {
        List<File> csvFiles = new ArrayList<>();
        File examplesDir = new File(EXAMPLES_DIR);
        
        if (!examplesDir.exists() || !examplesDir.isDirectory()) {
            System.err.println("ERROR: Examples directory not found: " + EXAMPLES_DIR);
            return csvFiles;
        }
        
        File[] files = examplesDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));
        
        if (files != null) {
            Arrays.sort(files);
            csvFiles.addAll(Arrays.asList(files));
        }
        
        return csvFiles;
    }

    private static String importDataset(CtrlDomainGeneral ctrl, String datasetPath) throws Exception {
        File file = new File(datasetPath);
        if (!file.exists()) {
            throw new Exception("Dataset file not found at: " + datasetPath);
        }
        
        System.out.println("-> Importing dataset from: " + datasetPath);
        String surveyName = file.getName().replace(".csv", "");
        
        try {
            ctrl.importSurvey(datasetPath, surveyName);
            String surveyTitle = ctrl.getActiveSurveyTitle();
            if (surveyTitle == null) {
                throw new Exception("Survey title is null after import");
            }
            System.out.println("-> Survey imported successfully with ID: " + surveyTitle);
            return surveyTitle;
        } catch (Exception e) {
            System.err.println("Failed to import survey: " + e.getMessage());
            e.printStackTrace();
            System.exit(-1);
            return null; // Unreachable, but required by Java
        }
    }

    /**
     * Compare cluster CSV outputs
     */
    private static boolean compareClusterCSV(String actual, String expected) {
        // Normalize line endings and trim whitespace
        String normalizedActual = actual.replaceAll("\\r\\n", "\n").trim();
        String normalizedExpected = expected.replaceAll("\\r\\n", "\n").trim();
        
        return normalizedActual.equals(normalizedExpected);
    }

    /**
     * Test with expected output comparison using Optimal K and K-means++
     */
    private static void testWithExpectedOutput(String datasetPath, int type) {
        String datasetName = new File(datasetPath).getName();
        String algName = (type >= 0 && type < algNames.length) ? algNames[type] : ("AlgType " + type);
        try {
            CtrlDomainGeneral ctrl = createCleanController();
            ctrl.login("admin", true);
            String title = importDataset(ctrl, datasetPath);
            ctrl.consultSurvey(title);
            UUID clusterId = ctrl.calculateCluster(type, 2);
            if (type >= 0 && type < STRATEGY_COUNT) stratTestsTotal[type]++;
            if (clusterId == null) {
                if (type == 1) testFailed("K-Means++ Optimal K - " + datasetName, "Cluster ID is null");
                else System.out.println("[WARNING] " + algName + " - Cluster ID is null");
                return;
            }
            System.out.println("[" + algName + "] -> Calculating optimal K");
            int optimalK = ctrl.setOptimalK(clusterId);
            System.out.println("-> Optimal K determined: " + optimalK);
            String tempPath = "./EXE/temp_cluster_" + System.currentTimeMillis() + ".csv";
            ctrl.exportCluster(clusterId, tempPath);
            String actualCSV = new String(Files.readAllBytes(Paths.get(tempPath)));
            new File(tempPath).delete();
            String expectedPath = EXPECTED_DIR + datasetName;
            File expectedFile = new File(expectedPath);
            if (!expectedFile.exists()) {
                if (type == 1) testFailed("K-Means++ Optimal K - " + datasetName, "Expected result file not found at: " + expectedPath);
                else System.out.println("[WARNING] " + algName + " - Expected result file not found at: " + expectedPath);
                return;
            }
            String expectedCSV = new String(Files.readAllBytes(Paths.get(expectedPath)));
            if (compareClusterCSV(actualCSV, expectedCSV)) {
                if (type == 1) {
                    testPassed("K-Means++ Optimal K (K=" + optimalK + ") - " + datasetName);
                }
                if (type >= 0 && type < STRATEGY_COUNT) {
                    System.out.println("[INFO] " + algName + " output matches expected");
                    stratTestsPassed[type]++;
                }
            } else {
                if (type == 1) {
                    testFailed("K-Means++ Optimal K - " + datasetName, "Output differs from expected (Optimal K=" + optimalK + ")");
                    System.out.println("\n=== EXPECTED ===");
                    System.out.println(expectedCSV);
                    System.out.println("\n=== ACTUAL ===");
                    System.out.println(actualCSV);
                } else if (type >= 0 && type < STRATEGY_COUNT) {
                    System.out.println("[WARNING] " + algName + " output differs from expected (Optimal K=" + optimalK + ")");
                    System.out.println("\n=== EXPECTED ===");
                    System.out.println(expectedCSV);
                    System.out.println("\n=== ACTUAL ===");
                    System.out.println(actualCSV);
                }
            }
        } catch (AppExceptions.KException e) {
            if (type == 1) System.out.println("SKIPPED: " + e.getMessage());
            else System.out.println("[WARNING] " + algName + " - SKIPPED: " + e.getMessage());
        } catch (Exception e) {
            if (type == 1) testFailed("K-Means++ Optimal K - " + datasetName, e.getClass().getSimpleName() + ": " + e.getMessage());
            else System.out.println("[WARNING] " + algName + " - Exception: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    /**
     * Generate expected results using K-means++ and Optimal K
     */
    private static void generateExpectedResults() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("GENERATING EXPECTED RESULTS WITH K-MEANS++ AND OPTIMAL K");
        System.out.println("=".repeat(70));
        
        List<File> csvFiles = getAllCSVFiles();
        
        for (File csvFile : csvFiles) {
            String datasetName = csvFile.getName();
            String datasetPath = csvFile.getAbsolutePath();
            
            System.out.println("\n" + "-".repeat(70));
            System.out.println("Processing: " + datasetName);
            
            try {
                CtrlDomainGeneral ctrl = createCleanController();
                ctrl.login("admin", true);
                String title = importDataset(ctrl, datasetPath);
                ctrl.consultSurvey(title);
                
                // Use K-means with initial k=5
                System.out.println("-> Running K-means++ with initial k=2");
                UUID clusterId = ctrl.calculateCluster(1, 2);
                
                if (clusterId == null) {
                    System.err.println(" Failed: Cluster ID is null");
                    continue;
                }

                // Calculate optimal K
                System.out.println("-> Calculating optimal K");
                int optimalK = ctrl.setOptimalK(clusterId);
                System.out.println("-> Optimal K determined: " + optimalK);

                // Export to expected results folder
                String expectedPath = EXPECTED_DIR + datasetName;
                ctrl.exportCluster(clusterId, expectedPath);
                
                String clusterInfo = ctrl.stringCluster(clusterId);
                System.out.println("\nCluster Info:");
                System.out.println(clusterInfo);
                
                System.out.println("Saved expected result to: " + expectedPath);
                
            } catch (AppExceptions.KException e) {
                System.err.println("Skipped: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println("\n" + "=".repeat(70));
        System.out.println("GENERATION COMPLETED");
        System.out.println("Expected files saved to: " + EXPECTED_DIR);
        System.out.println("=".repeat(70));
    }

    /**
     * Run all automatic tests using K-means++ and Optimal K
     */
    private static void runAllAutomaticTests() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("RUNNING ALL AUTOMATIC TESTS");
        System.out.println("=".repeat(70));
        
        resetCounters();
        
        List<File> csvFiles = getAllCSVFiles();
        
        for (File csvFile : csvFiles) {
            String datasetPath = csvFile.getAbsolutePath();
            for (int i = 0; i <= 5; ++i) testWithExpectedOutput(datasetPath, i);
        }
        
        printTestSummary();
    }

    private static void printMenu() {
        System.out.println("\n=== DRIVER MENU ===");
        System.out.println("Dataset: " + DEFAULT_DATASET);
        System.out.println("1 - Generar resultados esperados para todos los datasets");
        System.out.println("2 - Ejecutar todos los tests automáticos");
        System.out.println("0 - Salir");
        System.out.print("Elige una opción: ");
    }

    public static void main(String[] args) {

        Scanner in = new Scanner(System.in);

        // Generate expected results mode
        if (args.length > 0 && args[0].equalsIgnoreCase("generate")) {
            generateExpectedResults();
            in.close();
            System.exit(0);
        }

        // Automatic mode - run all tests
        if (args.length > 0 && args[0].equalsIgnoreCase("auto")) {
            runAllAutomaticTests();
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
                    generateExpectedResults();
                    break;

                case "2":
                    runAllAutomaticTests();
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

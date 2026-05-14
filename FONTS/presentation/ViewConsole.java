package presentation;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * @file ViewConsole.java
 * @class ViewConsole
 * @brief Console-based interface for interacting with the application.
 * 
 * It shows the different menus, reads the inputs, validates them and  it prints some 
 * output messages. It is responsible for only the I/O logic and delegates all the actions
 * to the presentation controller.
 * @author Alex Llamas
 */
public class ViewConsole {
    /**
     * @brief Scanner used in the application.
     */
    private Scanner scanner;

    /**
     * @brief Scanner used to read the console inputs given by the user.
     */
    public ViewConsole() {
        scanner = new Scanner(System.in);
    }
    /**
     * @brief Shows the main menu options to the user.
     * @return The selected option as an integer. 
     */
    public int showMainMenu() {
        System.out.println("\n===========================");
        System.out.println("======== MAIN MENU ========");
        System.out.println("===========================");
        System.out.println("1. Login");
        System.out.println("2. Exit");
        return readInt("Choose an option:");
    }

    /**
     * @brief Shows the login menu options to the user.
     * @return The selected option as an integer. 
     */
    public int showLoginMenu() {
        System.out.println("\n===========================");
        System.out.println("========== Login ==========");
        System.out.println("===========================");
        System.out.println("1. Respondedor");
        System.out.println("2. Admin");
        System.out.println("3. Return");
        System.out.println("4. Exit");
        return readInt("Choose an option:");
    }

    /**
     * @brief Shows the responder menu options to the user.
     * @return The selected option as an integer. 
     */
    public int showResponderMenu() {
        System.out.println("\n===========================");
        System.out.println("======== Responder ========");
        System.out.println("===========================");
        System.out.println("1. Consult Survey");
        System.out.println("2. Save all data");
        System.out.println("3. Delete all data");
        System.out.println("4. Return");
        System.out.println("5. Exit");
        return readInt("Choose an option:");
    }

    /**
     * @brief Shows the admin menu options to the user.
     * @return The selected option as an integer. 
     */
    public int showAdminMenu() {
        System.out.println("\n===========================");
        System.out.println("========== Admin ==========");
        System.out.println("===========================");
        System.out.println("1. Consult Survey");
        System.out.println("2. Create Survey");
        System.out.println("3. Modify Survey");
        System.out.println("4. Import Survey");
        System.out.println("5. Save all data");
        System.out.println("6. Delete all data");
        System.out.println("7. Return");
        System.out.println("8. Exit");
        return readInt("Choose an option:");
    }

    /**
     * @brief Shows the consult survey menu options to the user.
     * @return The selected option as an integer. 
     */
    public int showConsultSurveyMenu() {
        System.out.println("\n===========================");
        System.out.println("====== Consult Survey =====");
        System.out.println("===========================");
        System.out.println("1. Clusters");
        System.out.println("2. Respond Question");
        System.out.println("3. View All Responses");
        System.out.println("4. Return");
        System.out.println("5. Exit");
        return readInt("Choose an option:");
    }

    /**
     * @brief Shows the cluster menu options to the user.
     * @return The selected option as an integer. 
     */
    public int showClusterMenu() {
        System.out.println("\n===========================");
        System.out.println("========= Cluster =========");
        System.out.println("===========================");
        System.out.println("1. Select an Old Cluster");
        System.out.println("2. Calculate New Cluster");
        System.out.println("3. Calculate Cluster with the Optimal K");
        System.out.println("4. Export Cluster");
        System.out.println("5. Graficate an existing cluster with PCA");
        System.out.println("6. Return");
        System.out.println("7. Exit");

        return readInt("Choose an option:");
    }
    /**
     * @brief Shows the modification survey menu options to the user.
     * @return The selected options as an integer.
     */
    public int showModifySurveyMenu() {
        System.out.println("\n===========================");
        System.out.println("====== Modify Survey ======");
        System.out.println("===========================");
        System.out.println("1. Delete");
        System.out.println("2. Create Question");
        System.out.println("3. Set Question Weight");
        System.out.println("4. Export Survey");
        System.out.println("5. Return");
        System.out.println("6. Exit");
        return readInt("Choose an option:");
    }

    /**
     * @brief Prints a list of strings, one per line. 
     * @param list The list of string to print. 
     * @pre The list must not be null.
     */
    public void printArrayListString(ArrayList<String> list) {
        for (String s : list) {
            System.out.println(s);
        }
    }

    /**
     * @brief Reads an Integer from the console. 
     * @param text Message displayed before reading. 
     * @return The integer sent as an input by the user.
     * @throws NumberFormatException If the user input is non-integer.
     */
    public Integer readInt(String text) {
        Integer value = 0;
        boolean valid = false;
        System.out.println(text + " ");
        while (!valid) {
            String line = scanner.nextLine().trim();
            try {
                value = Integer.parseInt(line);
                valid = true;
            } catch (NumberFormatException e) {
                System.out.println("The input needs to be a number, try again: ");
            }
        }
        return value;
    }

    /**
     * @brief Reads an optional integer from the console. 
     * @param text Message displayed before reading. 
     * @return The integer entered or null if user pressed enter. 
     * @throws NumberFormatException If the user input is not empty and non-integer.
     */
    public Integer readOptionalInteger(String text) {
        Integer value = null;
        boolean valid = false;
        System.out.println(text + " (Press Enter to skip)");
        while (!valid) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                value = null;
                valid = true;
            } else {
                try {
                    value = Integer.parseInt(line);
                    valid = true;
                } catch (NumberFormatException e) {
                    System.out.println("The input needs to be a number, try again: ");
                }
            }
        }
        return value;
    }

    /**
     * @brief Reads a Double value from the console. 
     * @param text Message displayed before reading. 
     * @return The Double sent as an input by the user.
     * @throws NumberFormatException If the user input isn't a valid Double.
     */
    public Double readDouble(String text) {
        Double value = 0.0;
        boolean valid = false;
        System.out.println(text + " ");
        while (!valid) {
            String line = scanner.nextLine().trim();
            try {
                value = Double.parseDouble(line);
                valid = true;
            } catch (NumberFormatException e) {
                System.out.println("The input needs to be a decimal number, try again: ");
            }
        }
        return value;
    }

    /**
     * @brief Reads an optional Double value from the console. 
     * @param text Message displayed before reading. 
     * @return The Double sent as an input by the user or null if enter was pressed.
     * @throws NumberFormatException If the user input isn't non-empty and not a valid Double.
     */
    public Double readOptionalDouble(String text) {
        Double value = null;
        boolean valid = false;
        System.out.println(text + " (Press Enter to skip):");
        while (!valid) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                value = null;
                valid = true;
            } else {
                try {
                    value = Double.parseDouble(line);
                    valid = true;
                } catch (NumberFormatException e) {
                    System.out.println("The input needs to be a decimal number, try again: ");
                }
            }
        }
        return value;
    }

    /**
     * @brief Reads an non-empty String from the console.
     * @param text Message displayed before reading. 
     * @return The entered String. 
     */
    public String readString(String text) {
        String line = "";
        boolean valid = false;
        System.out.println(text + " ");

        while (!valid) {
            line = scanner.nextLine().trim();
            if (!line.isEmpty())
                valid = true;
            else
                System.out.println("The input needs to a non-empty text, try again: ");
        }
        return line;
    }

    /**
     * @brief Reads an optional String from the console. 
     * @param text Message displayed before reading. 
     * @return The entered String or null if skipped by pressing enter. 
     */
    public String readOptionalString(String text) {
        System.out.println(text + " (Press Enter to skip):");
        String line = scanner.nextLine().trim();
        if (line.isEmpty())
            return null;
        else
            return line;
    }

    /**
     * @brief Reads and Integer representing and index in the range [1..max]
     * 
     * It is used to simplify the selection of the UUID of the survey, 
     * question and cluster.
     * @param text Message that is shown before the read of the input.
     * @param max  Maximum valid index.
     * @return An index between 1..max
     * @throws NumberFormatException If input is non-Integer. 
     */
    public Integer readIndex(String text, Integer max) {
        int value = -1;
        boolean valid = false;
        System.out.println(text + " between 1 and " + max + ": ");

        while (!valid) {
            String line = scanner.nextLine().trim();
            try {
                value = Integer.parseInt(line);
                if (value >= 1 && value <= max)
                    valid = true;
                else
                    System.out.println("Invalid index, the number has to be between 1 and " + max + ". Try again: ");
            } catch (NumberFormatException e) {
                System.out.println("The input need to be an integer, try again:");
            }
        }
        return value;
    }
    /**
     * @brief Asks for the confirmation before deleting a survey.
     * @return True if the user types "delete", false otherwise. 
     */
    public boolean confirmationDelete() {
        System.out.println("\n===========================");
        System.out.println("     YOUR ARE GOING TO     ");
        System.out.println("       DELETE SURVEY       ");
        System.out.println("       ARE YOU SURE ?      ");
        System.out.println("===========================");
        String confirmation = readString("Write 'delete' to confirm:");
        if (confirmation.equals("delete"))
            return true;

        else
            return false;
    }

    /**
     * @brief Shows the menu to choose the question type. 
     * @return The selected option. 
     */
    public int showSelectQuestionType() {
        System.out.println("1. Numerical question");
        System.out.println("2. TextFree question");
        System.out.println("3. N-ary question");
        return readInt("Choose an option:");
    }

    /**
     * @brief Shows the menu to choose the clustering method. 
     * @return The chosen option. 
     */
    public int showSelectClusterType() {
        System.out.println("\n Select the method of the cluster that you to use");
        System.out.println("1. K-means");
        System.out.println("2. K-means++");
        System.out.println("3. K-medoids");
        System.out.println("4. K-medoids++");
        System.out.println("5. Not Optimized Random");
        System.out.println("6. Not Optimized++");
        return readInt("Choose an option:");
    }

    /**
     * @brief Prints a message in the console. 
     * @param text The message to display. 
     */
    public void showMessage(String text) {
        System.out.println(text);
    }
}

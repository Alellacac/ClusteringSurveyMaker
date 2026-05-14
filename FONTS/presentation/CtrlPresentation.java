package presentation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import domain.AppExceptions;
import domain.AppExceptions.SurveyAlreadyExistsException;
import domaincontrollers.CtrlDomainGeneral;
import persistence.Config;
import presentation.dtos.ClusterPresentationDTO;
import presentation.dtos.QuestionPresentationDTO;
import presentation.dtos.SurveyPresentationDTO;

/**
 * @file CtrlPresentation.java
 * @class CtrlPresentation
 * @brief Presentation controller that manages user interactions through console
 *        menus.
 * 
 *        It handles the navegatios, the inputs and also handles all the
 *        domain-layer exceptions.
 * @author Alex Llamas and Alvaro Franco
 */
public class CtrlPresentation {
    /**
     * @brief General domain controller that manages all the domain-level classes of
     *        our project.
     */
    private CtrlDomainGeneral ctrlDom;

    /**
     * @brief View that manages the interaction of the user with the terminal.
     */
    private ViewConsole view;

    /**
     * @brief Private flag that indicates rather the user wants to exit the
     *        execution or not.
     */
    private boolean exit;

    // HTTP session state (shared with REST API)
    /** @brief HTTP session username currently logged in. */
    private String currentUsername;
    /** @brief Current session role (admin/responder). */
    private Mode currentMode;

    /**
     * @brief Creates the presentation controller and initializes it.
     * @post A new domain controller and a view console has been cretead and the
     *       flag has been set to false.
     */
    public CtrlPresentation() {
        ctrlDom = new CtrlDomainGeneral();
        System.out.println("Data loaded successfully!");
        view = new ViewConsole();
        exit = false;
        currentMode = Mode.RESPONDER;

    }

    /**
     * @brief Stats the main program loop and displays the main menu until the user
     *        chooses to exit.
     */
    public void initiate() {
        while (!exit) {
            int option = view.showMainMenu();
            switch (option) {
                case 1:
                    login();
                    break;
                case 2:
                    exit = true;
                    ctrlDom.exit();
                    break;
                default:
                    view.showMessage("Invalid option, the number has to be in the range [1,2]");
                    break;
            }
        }
    }

    /**
     * @brief Handles the login use case and its flow by redirecting to the
     *        appropiate submenu.
     * 
     *        Also it catches and handles the PersonException thrown by the domain.
     * @throws AppExceptions.PersonException Captures it and shows to the user if
     *                                       the person creation fails.
     */
    public void login() {
        boolean goback = false;
        while (!goback && !exit) {
            int option = view.showLoginMenu();
            String username;
            switch (option) {
                case 1:
                    username = view.readString("Username:");
                    try {
                        ctrlDom.login(username, false);
                        responder();
                    } catch (AppExceptions.PersonException e) {
                        showHandleDomainError("It wasn't possible to create/obtain the person", e);
                    }
                    break;
                case 2:
                    username = view.readString("Username:");
                    try {
                        ctrlDom.login(username, true);
                        admin();
                    } catch (AppExceptions.PersonException e) {
                        showHandleDomainError("It wasn't possible to create/obtain the person", e);
                    }
                    break;
                case 3:
                    goback = true;
                    break;
                case 4:
                    exit = true;
                    ctrlDom.exit();

                    break;
                default:
                    view.showMessage("Invalid option, the number has to be in the range [1,4]");
                    break;
            }
        }
    }

    /**
     * @brief Handles the responder use case and its flow by showing its
     *        corresponding menu.
     * 
     *        Also it catches and handles the SurveyException exceptions thrown by
     *        the domain level.
     * @throws AppExceptions.SurveyException Captures it and shows to the user if
     *                                       the survey access fails.
     */
    public void responder() {
        boolean goback = false;
        while (!goback && !exit) {
            int option = view.showResponderMenu();
            switch (option) {
                case 1:
                    view.showMessage("===========================");
                    view.showMessage("List of all the different surveys:");
                    if (ctrlDom.getMaxSurveys() == 0) {
                        view.showMessage("No surveys available");
                    } else {
                        view.printArrayListString(ctrlDom.surveysOptions());
                        int index = view.readIndex("Select a survey:", ctrlDom.getMaxSurveys());
                        try {
                            ctrlDom.setActualSurvey(index);
                            consultSurvey();
                        } catch (AppExceptions.SurveyException e) {
                            showHandleDomainError("The selected survey doesn't exist", e);
                        }
                    }
                    break;
                case 2:
                    try {
                        ctrlDom.saveAllData();
                        System.out.println("Data saved successfully!");
                    } catch (AppExceptions.ExportException e) {
                        System.err.println("Error saving data: " + e.getMessage());
                    } 
                    break;
                case 3:
                    try {
                        ctrlDom.deleteAllData();
                        System.out.println("Data deleted successfully!");
                    } catch (AppExceptions.FileReadException e) {
                        e.printStackTrace();
                    } 
                    break;
                case 4:
                    goback = true;
                    break;
                case 5:
                    exit = true;
                    ctrlDom.exit();
                    break;
                default:
                    view.showMessage("Invalid option, the number has to be in the range [1,5]");
                    break;
            }
        }
    }

    /**
     * @brief Handles the admin use case and shows it corresponding menu.
     * 
     *        It manages actions such as creation, modification, importation or
     *        viewing surveys.
     *        It also catches and handles the invalid modifications, missing surveys
     *        or import failures
     *        thrown by the domain.
     * @throws AppExceptions.SurveyException Captures it and shows to the user if
     *                                       the selected survey
     *                                       does not exist.
     * @throws AppExceptions.ModException    Captures it and shows to the user if
     *                                       the user lacks
     *                                       permission to modify the survey.
     * @throws AppExceptions.ImportException Captures it and shows to the user when
     *                                       importing a survey
     *                                       fails.
     * @throws SurveyAlreadyExistsException  If a survey with that same title already
     *                                       exists
     */
    public void admin() {
        boolean goback = false;
        while (!goback && !exit) {
            int option = view.showAdminMenu();
            int index;
            String location;
            switch (option) {
                // ConsultSurvey
                case 1:
                    view.showMessage("===========================");
                    view.showMessage("List of all the different surveys:");
                    if (ctrlDom.getMaxSurveys() == 0) {
                        view.showMessage("No surveys available");
                    } else {
                        view.printArrayListString(ctrlDom.surveysOptions());
                        index = view.readIndex("Select a survey:", ctrlDom.getMaxSurveys());
                        try {
                            ctrlDom.setActualSurvey(index);
                            consultSurvey();
                        } catch (AppExceptions.SurveyException e) {
                            showHandleDomainError("The selected survey doesn't exist", e);
                        }
                    }
                    break;
                // CreateSurvey -> ModifySurvey
                case 2:
                    String title = view.readString("Survey title:");
                    try {
                        ctrlDom.createSurvey(title);
                        modifySurvey();
                    } catch (AppExceptions.SurveyAlreadyExistsException e) {
                        showHandleDomainError("There already exists a survey with that same name", e); 
                    }
                    break; 
                // ModifySurvey
                case 3:
                    view.showMessage("===========================");
                    view.showMessage("List of all the different surveys:");
                    if (ctrlDom.getMaxSurveys() == 0) {
                        view.showMessage("No surveys available");
                    } else {
                        view.printArrayListString(ctrlDom.surveysOptions());
                        index = view.readIndex("Select a survey", ctrlDom.getMaxSurveys());
                        try {
                            ctrlDom.setActualSurvey(index);
                            modifySurvey();
                        } catch (AppExceptions.SurveyException e) {
                            showHandleDomainError("The survey does not exist", e);
                        }
                    }
                    break;

                // Import Survey
                case 4:
                    view.showMessage("===========================");
                    view.showMessage("Available surveys/:");

                    java.io.File examplesDir = new java.io.File(Config.getDataPath() + "surveysInCsv/");
                    java.io.File[] csvFiles = examplesDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));

                    if (csvFiles == null || csvFiles.length == 0) {
                        view.showMessage("No .csv files found");
                        location = view.readString("Introduce the local location of the survey .csv file:");
                    } else {
                        ArrayList<String> fileNames = new ArrayList<>();
                        for (int i = 0; i < csvFiles.length; i++) {
                            fileNames.add((i + 1) + ". " + csvFiles[i].getName());
                        }
                        view.printArrayListString(fileNames);
                        view.showMessage((csvFiles.length + 1) + ". Enter custom path");

                        int fileChoice = view.readIndex("Select a file or enter custom path:", csvFiles.length + 1);

                        if (fileChoice <= csvFiles.length) {
                            location = csvFiles[fileChoice - 1].getPath();
                        } else {
                            location = view.readString("Introduce the local location of the survey .csv file:");
                        }
                    }

                    try {
                        ctrlDom.importSurvey(location, null);
                        view.showMessage("Survey imported successfully");
                    } catch (AppExceptions.ImportException e) {
                        showHandleDomainError("The program wasn't able to import the survey", e);
                    } catch (AppExceptions.QuestionException e) {
                        showHandleDomainError("The survey contains invalid question data", e);
                    } catch (AppExceptions.ModException e) {
                        showHandleDomainError("You don't have rights to delete this survey", e);
                    } catch (AppExceptions.PersonException e) {
                        showHandleDomainError("It wasn't possible to create/obtain the person", e);
                    } catch (AppExceptions.SurveyAlreadyExistsException e) {
                        showHandleDomainError("There exists already a survey with the same title", e);
                    }
                    break;
                case 5:
                    try {
                        ctrlDom.saveAllData();
                        System.out.println("Data saved successfully!");
                    } catch (AppExceptions.ExportException e) {
                        e.printStackTrace();
                    } 
                    break;
                case 6:
                    try {
                        ctrlDom.deleteAllData();
                        System.out.println("Data deleted successfully!");
                    } catch (AppExceptions.FileReadException e) {
                        e.printStackTrace();
                    } 
                    break;
                case 7:
                    goback = true;
                    break;
                case 8: 
                    exit = true;
                    ctrlDom.exit();
                    break;
                default:
                    view.showMessage("Invalid option, the number has to be in the range [1,8]");
                    break;
            }
        }
    }

    /**
     * @brief Handles the consult survey use case and shows it corresponding menu.
     * 
     *        It allows the user to enter tu the cluster menu, answer the survey and
     *        view all the responses.
     */
    public void consultSurvey() {
        boolean goback = false;
        view.showMessage("===========================");
        view.showMessage("List of all the questions of the survey:");
        view.printArrayListString(ctrlDom.stringSurveyQuestionResponses(false));
        while (!goback && !exit) {
            int option = view.showConsultSurveyMenu();
            switch (option) {
                // Cluster
                case 1:
                    cluster();
                    break;
                // Respond the questions
                case 2:
                    procedeWithTheAnswer();
                    break;
                // View responses
                case 3:
                    view.showMessage("===========================");
                    view.showMessage("List of all the questions of the survey with responses:");
                    view.printArrayListString(ctrlDom.stringSurveyQuestionResponses(true));
                    break;
                case 4:
                    goback = true;
                    break;
                case 5:
                    exit = true;
                    ctrlDom.exit();
                    break;
                default:
                    view.showMessage("Invalid option, the number has to be in the range [1,5]");
                    break;
            }
        }
    }

    /**
     * @brief Handles the cluster use case and shows it corresponding menu.
     * 
     *        It allows the user to view the existing clusters, create new ones with
     *        a choosen or optimal k and
     *        export them.
     *        Also it catches and handles the ClusterNotFound, InvalidMethod,
     *        KException,
     *        ExportException, SurveyException and other exceptions thrown by the
     *        domain.
     * @throws AppExceptions.ClusterNotFound Captures it and shows to the user when
     *                                        trying to visualize an non-exisitng
     *                                        cluster.
     * @throws AppExceptions.InvalidMethod    Captures it and shows to the user when
     *                                        the cluster
     *                                        method is invalid.
     * @throws AppExceptions.KException       Captures it and shows to the user when
     *                                        an invalid
     *                                        K value is being used at the cluster.
     * @throws AppExceptions.ExportException  Captures it and shows to the user when
     *                                        the cluster
     *                                        export fails.
     * @throws AppExceptions.SurveyException  Captures it and shows to the user when
     *                                        there is no
     *                                        actual survey selected.
     * @throws AppExceptions.AppException     Captures it and shows to the user when
     *                                        it detects
     *                                        a generic domain exception.
     */
    public void cluster() {
        boolean goback = false;
        while (!goback && !exit) {
            int option = view.showClusterMenu();
            int index;
            UUID uuid;
            switch (option) {
                // Select a cluster to visualize it
                case 1:
                    try {
                        view.showMessage("===========================");
                        view.showMessage("List of all the clusters of the survey:");
                        if (ctrlDom.getMaxClustersOfActualSurvey() == 0) {
                            view.showMessage("No clusters available");
                        } else {
                            view.printArrayListString(ctrlDom.oldClustersInfo());
                            index = view.readIndex("Select a cluster", ctrlDom.getMaxClustersOfActualSurvey());
                            uuid = ctrlDom.getClusterByIndex(index);
                            view.showMessage(ctrlDom.stringCluster(uuid));
                        }
                    } catch (AppExceptions.ClusterNotFound e) {
                        showHandleDomainError("The selected cluster doesn't exist", e);
                    } catch (AppExceptions.SurveyException e) {
                        showHandleDomainError("There is no survey currently selected", e);
                    } 
                    break;

                // Calculate new cluster
                case 2:
                    try {
                        int type = view.showSelectClusterType() - 1;
                        Boolean valid = false; 
                        int k = 1; 
                        while (!valid) {
                            k = view.readInt("Select the k that you want to use:");
                            if (k <= 0) view.showMessage("The value of k must be graeter than 0, try again.");
                            else valid = true; 
                        }
                        uuid = ctrlDom.calculateCluster(type, k);
                        view.showMessage(ctrlDom.stringCluster(uuid));
                        try {
                            String path = ctrlDom.drawCluster(uuid); 
                            view.showMessage("The PCA grafic has been succesfully created in "+ path);  
                        } catch (AppExceptions.ClusterNotFound e) {
                            showHandleDomainError("The selected cluster doesn't exist", e);
                        } catch (AppExceptions.AppException e) {
                            showHandleDomainError("Error when trying to draw the cluster", e);
                        }
                    } catch (AppExceptions.KException e) {
                        showHandleDomainError("The value of k was invalid", e);
                    } catch (AppExceptions.InvalidMethod e) {
                        showHandleDomainError("The selected method was invalid", e);
                    } catch (AppExceptions.AppException e) {
                        showHandleDomainError("Error when calculating the cluster", e);
                    }
                    break;

                // Calculate cluster with the optimal K
                case 3:
                    try {
                        int type = view.showSelectClusterType() - 1;
                        uuid = ctrlDom.calculateCluster(type, 1);
                        ctrlDom.setOptimalK(uuid);
                        view.showMessage(ctrlDom.stringCluster(uuid));
                        try {
                            String path = ctrlDom.drawCluster(uuid); 
                            view.showMessage("The PCA grafic has been succesfully created in "+ path);  
                        } catch (AppExceptions.ClusterNotFound e) {
                            showHandleDomainError("The selected cluster doesn't exist", e);
                        } catch (AppExceptions.AppException e) {
                            showHandleDomainError("Error when trying to draw the cluster", e);
                        }
                    } catch (AppExceptions.KException e) {
                        showHandleDomainError("The value of k was invalid", e);
                    } catch (AppExceptions.InvalidMethod e) {
                        showHandleDomainError("The selected method was invalid", e);
                    } catch (AppExceptions.AppException e) {
                        showHandleDomainError("Error when calculating the cluster", e);
                    }
                    break;

                // Export the cluster
                case 4:
                    try {
                        view.showMessage("===========================");
                        view.showMessage("List of all the clusters of the survey:");
                        if (ctrlDom.getMaxClustersOfActualSurvey() == 0) {
                            view.showMessage("No clusters available");
                        } else {
                            view.printArrayListString(ctrlDom.oldClustersInfo());
                            index = view.readIndex("Select a cluster to export",
                                    ctrlDom.getMaxClustersOfActualSurvey());
                            uuid = ctrlDom.getClusterByIndex(index);
                            String location = view
                                    .readString("Introduce the file route and name where you want to export it:");
                            ctrlDom.exportCluster(uuid, location);
                            view.showMessage("Cluster exported successfully");
                        }
                    } catch (AppExceptions.ClusterException e) {
                        showHandleDomainError("Invalid cluster to export", e);
                    } catch (AppExceptions.ExportException e) {
                        showHandleDomainError("The program wasn't able to export the cluster", e);
                    } catch (AppExceptions.AppException e) {
                        showHandleDomainError("Error when trying to export the program", e);
                    }
                    break;
                
                //Generate the corresponding jpg of the PCA of the cluster
                case 5: 
                    try {
                        view.showMessage("===========================");
                        view.showMessage("List of all the clusters of the survey:");
                        if (ctrlDom.getMaxClustersOfActualSurvey() == 0) {
                            view.showMessage("No clusters available");
                        } else {
                            view.printArrayListString(ctrlDom.oldClustersInfo());
                            index = view.readIndex("Select a cluster to generate the grafic", ctrlDom.getMaxClustersOfActualSurvey());
                            uuid = ctrlDom.getClusterByIndex(index);

                            // An implementation to draw the cluster with PCA
                            String path = ctrlDom.drawCluster(uuid); 
                            view.showMessage("The PCA grafic has been succesfully created in "+ path);
                        }
                    } catch (AppExceptions.ClusterNotFound e) {
                        showHandleDomainError("The selected cluster doesn't exist", e);
                    } catch (AppExceptions.SurveyException e) {
                        showHandleDomainError("There is no survey currently selected", e);
                    } catch (AppExceptions.AppException e) {
                        showHandleDomainError("Error when trying to draw the cluster", e);
                    }
                    break;
                case 6:
                    goback = true;
                    break;

                case 7:
                    exit = true;
                    ctrlDom.exit();
                    break;

                default:
                    view.showMessage("Invalid option, the number has to be in the range [1,7]");
                    break;
            }
        }
    }

    /**
     * @brief Handles the export response question use case.
     * 
     *        Currently persistence is not implemented
     */
    public void exportResponses() {
        view.showMessage("\nPersistance not yet implemented");
    }

    /**
     * @brief Handles the modify survey use case and shows it corresponding menu.
     * 
     *        It allows the user to delete the survey, add questions and exporting
     *        it.
     *        Also it catches and handles the ModException, SurveyException,
     *        ImportException,
     *        ExportException and other exceptions thrown by the domain
     * @throws AppExceptions.ModException    Captures it and shows to the user when
     *                                       the modification of the survey is not
     *                                       allowed.
     * @throws AppExceptions.SurveyException Captures it and shows to the user when
     *                                       the
     *                                       survey is invalid.
     * @throws AppExceptions.ImportException Captures it and shows to the user if
     *                                       the
     *                                       import fails.
     * @throws AppExceptions.ExportException Captures it and shows to the user if
     *                                       the
     *                                       export fails.
     */
    public void modifySurvey() {
        boolean goback = false;
        while (!goback && !exit) {
            int option = view.showModifySurveyMenu();
            ArrayList<String> q_options = new ArrayList<>();
            String location;
            switch (option) {
                // Delete Survey
                case 1:
                    boolean confirmation = view.confirmationDelete();
                    try {
                        if (confirmation) {
                            ctrlDom.deleteSurvey();
                            view.showMessage("Survey deleted");
                        }
                    } catch (AppExceptions.ModException e) {
                        showHandleDomainError("You don't have rights to delete this survey", e);
                    }
                    break;

                // Create Question
                // type == -1 => Numerical
                // type == 0 => String
                // type == N => N options
                case 2:
                    int type = view.showSelectQuestionType();
                    
                    // Ask for weight (optional)
                    Double w = null;
                    boolean validWeight = false;
                    while (!validWeight) {
                        w = view.readOptionalDouble("Enter the weight of the question (press Enter for default 1.0):");
                        if (w == null) {
                            w = 1.0;
                            validWeight = true;
                        } else if (w >= 0) {
                            validWeight = true;
                        } else {
                            view.showMessage("Invalid weight, must be >= 0. Try again");
                        }
                    }
                    
                    // If type 1 => addQuestionNumerical
                    if (type == 1) {
                        String title = view.readString("Introduce the title:");
                        try {
                            ctrlDom.addQuestionNumerical(title, w);
                            view.showMessage("Question added successfully");
                        } catch (AppExceptions.ModException e) {
                            showHandleDomainError("You don't have the rights to add questions", e);
                        }
                    }
                    // If type 2 => addQuestionsString
                    else if (type == 2) {
                        String title = view.readString("Introduce the title:");
                        try {
                            ctrlDom.addQuestionFree(title, w);
                            view.showMessage("Question added successfully");
                        } catch (AppExceptions.ModException e) {
                            showHandleDomainError("You don't have the rights to add questions", e);
                        }
                    }
                    // If type 3 => addQuestionN-ary
                    else if (type == 3) {
                        String title = view.readString("Introduce the title:");
                        Boolean correct = false;
                        int n = -1;
                        while (!correct) {
                            n = view.readInt("Quantity of different options:");
                            if (n > 0)
                                correct = true;
                            else
                                view.showMessage("Invalid value, the number has to be greater than 0. Try again");
                        }
                        int i = 1;
                        while (i <= n) {
                            String q = view.readString("Option number " + i + ":");
                            if (q_options.contains(q)) {
                                view.showMessage("You already added this option. Choose a different one");
                            } else {
                                i++;
                                q_options.add(q);
                            }
                        }
                        int maxCorrectAnswers = 0;
                        correct = false;
                        while (!correct) {
                            maxCorrectAnswers = view
                                    .readInt("Quantity of maximum simultaneous answers of the question:");

                            if (maxCorrectAnswers < 1 || maxCorrectAnswers > n)
                                view.showMessage("Invalid value, the number has to be in the range [1, " + n + "]");
                            else
                                correct = true;
                        }
                        try {
                            ctrlDom.addQuestionOptions(title, q_options, maxCorrectAnswers, w);
                            view.showMessage("Question added successfully");
                        } catch (AppExceptions.ModException e) {
                            showHandleDomainError("You don't have the rights to add questions", e);
                        } catch (AppExceptions.QuestionException e) {
                            showHandleDomainError("Invalid question parameters", e);
                        }
                    } else {
                        view.showMessage("Invalid option, the number has to be in the range [1,3]");
                    }
                    break;
                // Export Survey
                case 3: // Set Question Weight
                    try {
                        if (ctrlDom.getNumberOfQuestionsOfActualSurvey() == 0) {
                            view.showMessage("No questions available");
                        } else {
                            view.showMessage("===========================");
                            view.showMessage("List of all the questions of the survey:");
                            view.printArrayListString(ctrlDom.stringSurveyQuestionResponses(false));
                            int qIndex = view.readIndex("Select a question", ctrlDom.getNumberOfQuestionsOfActualSurvey());
                            UUID qId = ctrlDom.getQuestionByIndex(qIndex);
                            Double newWeight = null;
                            boolean valid = false;
                            while (!valid) {
                                newWeight = view.readDouble("Introduce the new weight (>0):");
                                if (newWeight != null && newWeight > 0) {
                                    valid = true;
                                } else {
                                    view.showMessage("Invalid weight, must be > 0");
                                }
                            }
                            ctrlDom.setQuestionWeight(qId, newWeight);
                            view.showMessage("Weight updated successfully");
                        }
                    } catch (AppExceptions.SurveyException e) {
                        showHandleDomainError("There is no survey currently selected", e);
                    } catch (AppExceptions.ModException e) {
                        showHandleDomainError("You don't have the rights to modify weights", e);
                    } catch (AppExceptions.QuestionNotFoundException e) {
                        showHandleDomainError("The question doesn't exist", e);
                    }
                    break;
                case 4: // Export Survey
                    location = view.readString("Introduce the file route and name where you want to export it:");
                    try {
                        ctrlDom.exportSurvey(location);
                        view.showMessage("Survey exported successfully");
                    } catch (AppExceptions.SurveyException e) {
                        showHandleDomainError("There is no survey currently selected", e);
                    } catch (AppExceptions.ExportException e) {
                        showHandleDomainError("The program wasn't able to export the survey", e);
                    }
                    break;
                case 5:
                    goback = true;
                    break;
                case 6:
                    exit = true;
                    ctrlDom.exit();
                    break;
                default:
                    view.showMessage("Invalid option, the number has to be in the range [1,6]");
                    break;
            }
        }
    }

    /**
     * @brief Guides the user throught answering every question.
     * 
     *        Also it catches and handles the QuestionNotFoundException,
     *        QuestionException and
     *        SurveyException thrown by the domain.
     * 
     * @throws AppExceptions.QuestionException         Captures it and shows to the
     *                                                 user when the response
     *                                                 cannot be saved.
     * @throws AppExceptions.SurveyException           Captures it and shows to the
     *                                                 user if the survey access
     *                                                 fails.
     * @throws AppExceptions.QuestionNotFoundException Captures it and shows to the
     *                                                 user if the question
     *                                                 doesnt exist
     */
    public void procedeWithTheAnswer() {
        view.showMessage("===========================");
        view.showMessage("List of all the questions of the survey:");
        try {
            if (ctrlDom.getNumberOfQuestionsOfActualSurvey() == 0) {
                view.showMessage("No questions available");
            } else {
                view.printArrayListString(ctrlDom.stringSurveyQuestionResponses(false));
                int index = view.readIndex("Select a question", ctrlDom.getNumberOfQuestionsOfActualSurvey());
                UUID uuid = ctrlDom.getQuestionByIndex(index);

                view.showMessage(ctrlDom.getPerson().getUsername());
                if (ctrlDom.hasAnsweredQuestion(ctrlDom.getPerson().getUsername())) {
                    view.showMessage("You have already answered this question. You cannot answer it again.");
                    return;
                }

                int type = ctrlDom.questionGetTypeOf(uuid);
                // type == -1 => Numerical
                // type == 0 => String
                // type == N => N options
                if (type == -1) {
                    Double value = view.readOptionalDouble("Introduce a Double value:");
                    try {
                        ctrlDom.answerQuestionNumeric(uuid, value);
                        view.showMessage("Response correctly sent");
                    } catch (AppExceptions.QuestionException e) {
                        showHandleDomainError("The program wasn't able to save your numeric response", e);
                    }
                } else if (type == 0) {
                    String text = view.readOptionalString("Introduce a String value:");
                    try {
                        ctrlDom.answerQuestionText(uuid, text);
                        view.showMessage("Response correctly sent");
                    } catch (AppExceptions.QuestionException e) {
                        showHandleDomainError("The program wasn't able to save your text response", e);
                    }
                } else if (type > 0) {
                    ArrayList<Integer> options = new ArrayList<>();
                    int max = ctrlDom.questionGetMaxCorrectAnswers(uuid);
                    ArrayList<String> optionTexts = ctrlDom.getOptionsOfQuestions(uuid);
                    ArrayList<String> selectedTexts = new ArrayList<>();

                    Boolean selected = false;
                    Integer n = -1;
                    while (!selected) {
                        n = view.readOptionalInteger(
                                "Quantity of options you want to select (maximum of " + max + "):");
                        if (n == null)
                            selected = true;
                        else if (n > max)
                            view.showMessage(
                                    "Option out of bounds, the number has to be in the range [0, " + max + "]");
                        else
                            selected = true;
                    }
                    if (n != null && n > 0) {
                        int i = 1;
                        while (i <= n) {
                            Integer q = view.readInt("Answer number " + i + ":");
                            if (options.contains(q)) {
                                view.showMessage("You already selected this option. Choose a different one");
                            } else if (q < 1 || q > type) {
                                view.showMessage(
                                        "Option out of bounds, the number has to be in the range [1, " + type + "]");
                            } else {
                                i++;
                                options.add(q);
                            }
                        }
                    }

                    for (Integer optIndex : options) {
                        selectedTexts.add(optionTexts.get(optIndex - 1));
                    }
                    String answerText = String.join(", ", selectedTexts);
                    try {
                        ctrlDom.answerQuestionText(uuid, answerText);
                        view.showMessage("Response correctly sent");
                    } catch (AppExceptions.QuestionException e) {
                        showHandleDomainError("The program wasn't able to save your N-ary response", e);
                    }
                } else {
                    view.showMessage("Internal Error");
                }
            }
        } catch (AppExceptions.QuestionNotFoundException e) {
            showHandleDomainError("The question doesn't exist", e);
        } catch (AppExceptions.SurveyException e) {
            showHandleDomainError("The selected survey doesn't exist", e);
        }
    }

    // =========================
    // HTTP REST API FACADE
    // =========================

    // Session helpers
    /** @brief Checks whether an HTTP user is authenticated. */
    private boolean requireLogin() {
        return currentUsername != null;
    }

    /** @brief Checks whether the current session belongs to an admin. */
    private boolean requireAdmin() {
        return requireLogin() && currentMode == Mode.ADMIN;
    }

    // REST endpoints logic
    /**
     * @brief Starts a session (responder/admin) and returns the initial survey list.
     * @param request payload with username and mode.
     * @return ControllerResult with surveys and session metadata.
     * @pre username and mode present; mode in {RESPONDER, ADMIN}.
     * @post currentUsername/currentMode updated; session active.
     */
    public ControllerResult login(LoginRequest request) {
        String username = request != null ? request.getUsername() : null;
        if (username == null || username.isBlank()) {
            return ControllerResult.of(400, ApiResponse.error("username is required"));
        }
        Mode requestedMode = Mode.from(request != null ? request.getMode() : null);
        if (requestedMode == null) {
            return ControllerResult.of(400, ApiResponse.error("mode must be RESPONDER or ADMIN"));
        }
        try {
            if (ctrlDom.existsPerson(username)) {
                ctrlDom.setPerson(ctrlDom.obtainPerson(username));
            } else {
                ctrlDom.setPerson(ctrlDom.createPerson(username));
            }
            currentUsername = username;
            /// AAA /// modified to make surveys function with title not id
            currentMode = requestedMode;
            ArrayList<SurveySummary> surveys = collectSurveySummaries(SurveyFilter.ALL, SurveyOrder.RECENT);
            Map<String, Object> payload = new HashMap<>();
            payload.put("user", currentUsername);
            payload.put("role", requestedMode.label());
            payload.put("filter", SurveyFilter.ALL.key());
            payload.put("order", SurveyOrder.RECENT.key());
            payload.put("surveys", surveys);
            payload.put("count", ctrlDom.getMaxSurveys());
            int responded = 0;
            if (currentUsername != null) {
                for (SurveySummary s : surveys) {
                    if (ctrlDom.hasUserAnsweredSurvey(s.title, currentUsername)) {
                        responded++;
                    }
                }
            }
            payload.put("respondedCount", responded);
            return ControllerResult.of(200, ApiResponse.success(payload));
        } catch (AppExceptions.PersonException e) {
            return ControllerResult.of(500, ApiResponse.error("unable to create person"));
        }
    }

    /**
     * @brief Lists surveys applying filter and order, returning responded count.
     * @param rawFilter filter key (all/withQuestions/withoutQuestions).
     * @param rawOrder order key (recent/oldest/titleAsc/titleDesc).
     * @return ControllerResult with filtered surveys and metadata.
     * @pre Logged-in user.
     */
    public ControllerResult listSurveys(String rawFilter, String rawOrder) {
        SurveyFilter filter = SurveyFilter.from(rawFilter);
        SurveyOrder order = SurveyOrder.from(rawOrder);
        ArrayList<SurveySummary> surveys = collectSurveySummaries(filter, order);
        Map<String, Object> payload = new HashMap<>();
        payload.put("total", ctrlDom.getMaxSurveys());
        payload.put("visible", surveys.size());
        payload.put("filter", filter.key());
        payload.put("order", order.key());
        payload.put("surveys", surveys);
        int responded = 0;
        if (currentUsername != null) {
            for (SurveySummary s : surveys) {
                if (ctrlDom.hasUserAnsweredSurvey(s.title, currentUsername)) {
                    responded++;
                }
            }
        }
        payload.put("respondedCount", responded);
        return ControllerResult.of(200, ApiResponse.success(payload));
    }

    /**
     * @brief Creates a new survey (admin) and returns updated context.
     * @param request survey title.
     * @return ControllerResult with message and admin context.
     * @pre Admin user; non-empty title.
     * @post Survey selected for modification.
     */
    public ControllerResult createSurvey(CreateSurveyRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        String title = request != null ? request.getTitle() : null;
        if (title == null || title.isBlank()) {
            return ControllerResult.of(400, ApiResponse.error("title is required"));
        }
        try {
            ctrlDom.createSurvey(title.strip());
            return ControllerResult.of(201, ApiResponse.success(Map.of(
                    "message", "survey created",
                    "title", title.strip(),
                    "context", buildAdminContext())));
        } catch (AppExceptions.SurveyAlreadyExistsException e) {
            return ControllerResult.of(400, ApiResponse.error("There already exists a survey with that same title"));
        }
    }

    /**
     * @brief Selects a survey to answer/view (responder mode).
     * @param request survey index or title.
     * @return ControllerResult with selection context.
     * @pre Logged-in user; request has index or title.
     * @post Survey active in read mode.
     */
    public ControllerResult selectSurvey(SelectSurveyRequest request) {
        if (!requireLogin()) {
            return ControllerResult.of(401, ApiResponse.error("login first"));
        }

        Integer index = request != null ? request.getIndex() : null;
        /// AAA /// modified to make surveys function with string title
        String title = request != null ? request.getTitle() : null;

        if ((index == null || index < 1) && (title == null || title.isBlank())) {
            return ControllerResult.of(400, ApiResponse.error("index or title is required"));
        }

        try {
            /// AAA /// modified to make surveys function with string title
            String targetTitle;
            if (title != null && !title.isBlank()) {
                targetTitle = title.strip();
            } else {
                targetTitle = ctrlDom.getSurveyTitleByIndex(index); // new helper in ctrlDom
            }

            ctrlDom.consultSurvey(targetTitle);

            Map<String, Object> payload = new HashMap<>();
            payload.put("selectedTitle", targetTitle);
            payload.put("selectedIndex", index);
            payload.put("context", buildAdminContext());

            return ControllerResult.of(200, ApiResponse.success(payload));

        } catch (AppExceptions.SurveyException e) {
            return ControllerResult.of(404, ApiResponse.error("survey not found"));
        }
    }

    /**
     * @brief Prepares a survey for edit/admin (by title or index).
     * @param request index or title.
     * @return ControllerResult with admin context.
     * @pre Admin user; index or title provided.
     * @post Survey set to modification mode.
     */
    public ControllerResult modifySurvey(ModifySurveyRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }

        String titleRaw = request != null ? request.getTitle() : null;
        Integer index = request != null ? request.getIndex() : null;

        if ((titleRaw == null || titleRaw.isBlank()) && index == null) {
            return ControllerResult.of(400, ApiResponse.error("index or title required"));
        }

        try {
            /// AAA ///
            String targetTitle;
            if (titleRaw != null && !titleRaw.isBlank()) {
                targetTitle = titleRaw.strip();
            } else {
                targetTitle = ctrlDom.getSurveyTitleByIndex(index); // new helper in CtrlDomainGeneral
            }

            ctrlDom.modifySurvey(targetTitle);

            return ControllerResult.of(200, ApiResponse.success(Map.of(
                    "message", "survey ready for modification",
                    "title", targetTitle,
                    "context", buildAdminContext()
            )));

        } catch (AppExceptions.SurveyException e) {
            return ControllerResult.of(404, ApiResponse.error("survey not found"));
        }
    }


    /**
     * @brief Imports a survey from CSV in the admin panel.
     * @param request CSV content and filename.
     * @return ControllerResult with message and context.
     * @pre Admin user; non-empty content.
     * @post Creates and selects the imported survey.
     */
    public ControllerResult importContent(ImportContentRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        String content = request != null ? request.getContent() : null;
        String filename = request != null ? request.getFilename() : null;
        if (content == null || content.isBlank()) {
            return ControllerResult.of(400, ApiResponse.error("content is required"));
        }
        try {
            Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"));
            String safeName = (filename != null && !filename.isBlank()) ? filename : "imported.csv";
            Path tempFile = tempDir.resolve("survey_import_" + System.currentTimeMillis() + "_" + safeName);
            Files.writeString(tempFile, content, StandardCharsets.UTF_8);
            try {
                String surveyName = deriveSurveyName(filename);
                ctrlDom.importSurvey(tempFile.toString(), surveyName);
                return ControllerResult.of(200, ApiResponse.success(Map.of(
                        "message", "survey imported",
                        "filename", safeName,
                        "context", buildAdminContext())));
            } finally {
                Files.deleteIfExists(tempFile);
            }
        } catch (AppExceptions.ImportException e) {
            return ControllerResult.of(400, ApiResponse.error("import failed: invalid CSV format"));
        } catch (AppExceptions.PersonException | AppExceptions.QuestionException | AppExceptions.ModException e) {
            return ControllerResult.of(500, ApiResponse.error("unable to import survey"));
        } catch (IOException io) {
            return ControllerResult.of(500, ApiResponse.error("unable to store temporary file"));
        } catch (AppExceptions.SurveyAlreadyExistsException e) {
            /// AAA /// 
            return ControllerResult.of(400, ApiResponse.error("import failed: there exists already a survey with the same title"));
        }
    }

    /**
     * @brief Returns full context of the active survey in admin mode.
     * @return ControllerResult with survey, questions and clusters.
     * @pre Admin user.
     */
    public ControllerResult adminContext() {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        return ControllerResult.of(200, ApiResponse.success(buildAdminContext()));
    }

    /**
     * @brief Deletes the active survey (requires confirmation).
     * @param request confirm must be true.
     * @return ControllerResult with message and resulting context.
     * @pre Admin user; survey in modification mode; positive confirmation.
     * @post Survey is deleted and active selection cleared.
     */
    public ControllerResult deleteSurvey(DeleteSurveyRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        if (!ctrlDom.canModifySurvey()) {
            return ControllerResult.of(400, ApiResponse.error("prepare a survey for modification first"));
        }
        Boolean confirm = request != null ? request.getConfirm() : null;
        if (!Boolean.TRUE.equals(confirm)) {
            return ControllerResult.of(400, ApiResponse.error("confirmation required"));
        }
        try {
            ctrlDom.deleteSurvey();
            return ControllerResult.of(200, ApiResponse.success(Map.of(
                    "message", "survey deleted",
                    "context", buildAdminContext())));
        } catch (AppExceptions.ModException e) {
            return ControllerResult.of(403, ApiResponse.error("not allowed to delete survey"));
        }
    }

    /**
     * @brief Creates a question in the active survey (admin).
     * @param request type, title, options, maxSelections, weight.
     * @return ControllerResult with message and updated context.
     * @pre Admin user; survey in modification; valid parameters.
     * @post Question added to the survey.
     */
    public ControllerResult createQuestion(CreateQuestionRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        if (!ctrlDom.canModifySurvey()) {
            return ControllerResult.of(400, ApiResponse.error("prepare a survey for modification first"));
        }
        String type = request != null ? request.getType() : null;
        String title = request != null ? request.getTitle() : null;
        if (type == null || type.isBlank() || title == null || title.isBlank()) {
            return ControllerResult.of(400, ApiResponse.error("type and title are required"));
        }
        String normalizedType = type.trim().toLowerCase();
        Double weight = request.getWeight();
        if (weight == null) {
            weight = 1.0;
        } else if (weight < 0) {
            return ControllerResult.of(400, ApiResponse.error("weight must be >= 0"));
        }
        try {
            switch (normalizedType) {
                case "numeric" -> ctrlDom.addQuestionNumerical(title.trim(), weight);
                case "text" -> ctrlDom.addQuestionFree(title.trim(), weight);
                case "choice" -> {
                    ArrayList<String> options = request.getOptions();
                    if (options == null) {
                        options = new ArrayList<>();
                    }
                    ArrayList<String> sanitized = new ArrayList<>();
                    for (String option : options) {
                        if (option != null && !option.isBlank()) {
                            sanitized.add(option.trim());
                        }
                    }
                    if (sanitized.isEmpty()) {
                        return ControllerResult.of(400, ApiResponse.error("at least one option is required"));
                    }
                    Integer max = request.getMaxSelections();
                    if (max == null || max < 1 || max > sanitized.size()) {
                        return ControllerResult.of(400, ApiResponse.error("invalid max selections"));
                    }
                    ctrlDom.addQuestionOptions(title.trim(), sanitized, max, weight);
                }
                default -> {
                    return ControllerResult.of(400, ApiResponse.error("unsupported question type"));
                }
            }
            return ControllerResult.of(201, ApiResponse.success(Map.of(
                    "message", "question created",
                    "context", buildAdminContext())));
        } catch (AppExceptions.ModException e) {
            return ControllerResult.of(403, ApiResponse.error("not allowed to add questions"));
        } catch (AppExceptions.QuestionException e) {
            return ControllerResult.of(400, ApiResponse.error("invalid question parameters"));
        }
    }

    /**
     * @brief Updates question weight (admin).
     * @param request question uuid and new weight.
     * @return ControllerResult with message and context.
     * @pre Admin user; survey in modification; weight provided.
     * @post Weight updated.
     */
    public ControllerResult updateQuestionWeight(UpdateWeightRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        if (!ctrlDom.canModifySurvey()) {
            return ControllerResult.of(400, ApiResponse.error("prepare a survey for modification first"));
        }
        String uuidRaw = request != null ? request.getUuid() : null;
        Double weight = request != null ? request.getWeight() : null;
        if (uuidRaw == null || uuidRaw.isBlank() || weight == null || weight < 0) {
            return ControllerResult.of(400, ApiResponse.error("uuid and weight >= 0 are required"));
        }
        try {
            UUID questionId = UUID.fromString(uuidRaw.trim());
            ctrlDom.setQuestionWeight(questionId, weight);
            return ControllerResult.of(200, ApiResponse.success(Map.of(
                    "message", "weight updated",
                    "context", buildAdminContext())));
        } catch (IllegalArgumentException e) {
            return ControllerResult.of(400, ApiResponse.error("invalid uuid"));
        } catch (AppExceptions.ModException e) {
            return ControllerResult.of(403, ApiResponse.error("not allowed to change weight"));
        } catch (AppExceptions.SurveyException | AppExceptions.QuestionNotFoundException e) {
            return ControllerResult.of(404, ApiResponse.error("question not found"));
        }
    }

    /**
     * @brief Exports the active survey to CSV.
     * @return ControllerResult with content and filename.
     * @pre Admin user; survey prepared for modification.
     */
    public ControllerResult exportContent() {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        if (!ctrlDom.canModifySurvey()) {
            return ControllerResult.of(400, ApiResponse.error("prepare a survey for modification first"));
        }
        try {
            Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"));
            String filename = buildSurveyExportName(ctrlDom.getActiveSurveyTitle());
            Path tempFile = tempDir.resolve(filename);
            ctrlDom.exportSurvey(tempFile.toString());
            try {
                String content = Files.readString(tempFile, StandardCharsets.UTF_8);
                return ControllerResult.of(200, ApiResponse.success(Map.of(
                        "content", content,
                        "filename", filename)));
            } finally {
                Files.deleteIfExists(tempFile);
            }
        } catch (AppExceptions.SurveyException e) {
            return ControllerResult.of(400, ApiResponse.error("no survey selected"));
        } catch (AppExceptions.ExportException e) {
            return ControllerResult.of(500, ApiResponse.error("export failed"));
        } catch (IOException io) {
            return ControllerResult.of(500, ApiResponse.error("unable to read exported content"));
        }
    }

    /**
     * @brief Returns aggregated responses of the active survey.
     * @return ControllerResult with list of questions and answers.
     * @pre Admin user; survey selected.
     */
    public ControllerResult adminResponses() {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        if (!ctrlDom.hasActiveSurvey()) {
            return ControllerResult.of(400, ApiResponse.error("no survey selected"));
        }
        SurveyPresentationDTO survey = ctrlDom.getActiveSurveyDTO();
        ArrayList<QuestionResponseDetails> responses = new ArrayList<>();
        if (survey != null && survey.getQuestions() != null) {
            int index = 1;
            for (QuestionPresentationDTO question : survey.getQuestions()) {
                responses.add(new QuestionResponseDetails(index++, question));
            }
        }
        return ControllerResult.of(200, ApiResponse.success(Map.of("responses", responses)));
    }

    /**
     * @brief Lists clusters of the active survey.
     * @return ControllerResult with cluster summaries.
     * @pre Admin user; survey selected.
     */
    public ControllerResult adminClusters() {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        if (!ctrlDom.hasActiveSurvey()) {
            return ControllerResult.of(400, ApiResponse.error("prepare a survey for modification first"));
        }
        SurveyPresentationDTO survey = ctrlDom.getActiveSurveyDTO();
        return ControllerResult.of(200, ApiResponse.success(Map.of("clusters", collectClusterSummaries(survey))));
    }

    /**
     * @brief Creates a cluster with the provided k.
     * @param request k, algorithm and strategy.
     * @return ControllerResult with the created cluster.
     * @pre Admin user; active survey; k > 0.
     * @post Cluster calculated and stored.
     */
    public ControllerResult createCluster(ClusterCreateRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        if (!ctrlDom.hasActiveSurvey()) {
            return ControllerResult.of(400, ApiResponse.error("prepare a survey for modification first"));
        }
        int k = request != null && request.getK() != null ? request.getK() : 0;
        if (k <= 0) {
            return ControllerResult.of(400, ApiResponse.error("k must be greater than 0"));
        }
        try {
            int type = resolveClusterType(request);
            UUID id = ctrlDom.calculateCluster(type, k);
            SurveyPresentationDTO survey = ctrlDom.getActiveSurveyDTO();
            return ControllerResult.of(200, ApiResponse.success(Map.of(
                    "cluster", clusterSummaryFor(survey, id))));
        } catch (AppExceptions.KException e) {
            return ControllerResult.of(400, ApiResponse.error("invalid k for this survey"));
        } catch (AppExceptions.InvalidMethod e) {
            return ControllerResult.of(400, ApiResponse.error("invalid clustering method"));
        } catch (Exception e) {
            return ControllerResult.of(500, ApiResponse.error("unable to calculate cluster"));
        }
    }

    /**
     * @brief Returns detailed JSON of a cluster.
     * @param request cluster uuid.
     * @return ControllerResult with JSON.
     * @pre Admin user; valid uuid; active survey.
     */
    public ControllerResult clusterDetails(ClusterActionRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        UUID id = parseClusterId(request);
        if (id == null) {
            return ControllerResult.of(400, ApiResponse.error("cluster uuid required"));
        }
        try {
            String json = ctrlDom.stringCluster(id);
            return ControllerResult.of(200, ApiResponse.success(Map.of("json", json)));
        } catch (AppExceptions.ClusterNotFound e) {
            return ControllerResult.of(404, ApiResponse.error("cluster not found"));
        }
    }

    /**
     * @brief Computes optimal k for an existing cluster.
     * @param request cluster uuid.
     * @return ControllerResult with optimal k and updated summary.
     * @pre Admin user; active survey; valid uuid.
     * @post Cluster updates its k to the optimal value found.
     */
    public ControllerResult clusterOptimalK(ClusterActionRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        UUID id = parseClusterId(request);
        if (id == null) {
            return ControllerResult.of(400, ApiResponse.error("cluster uuid required"));
        }
        SurveyPresentationDTO survey = ctrlDom.getActiveSurveyDTO();
        int totalResponses = 0;
        if (survey != null && survey.getQuestions() != null) {
            for (QuestionPresentationDTO q : survey.getQuestions()) {
                totalResponses += q.getAnswers() != null ? q.getAnswers().size() : 0;
            }
        }
        if (totalResponses == 0) {
            return ControllerResult.of(400, ApiResponse.error("cannot compute optimal k: survey has no responses yet"));
        }
        try {
            int k = ctrlDom.setOptimalK(id);
            return ControllerResult.of(200, ApiResponse.success(Map.of(
                    "k", k,
                    "cluster", clusterSummaryFor(survey, id))));
        } catch (AppExceptions.SurveyException e) {
            return ControllerResult.of(400, ApiResponse.error("no survey selected"));
        } catch (AppExceptions.ClusterNotFound e) {
            return ControllerResult.of(404, ApiResponse.error("cluster not found"));
        } catch (AppExceptions.EmptyResponsesException e) {
            return ControllerResult.of(400, ApiResponse.error("cannot compute optimal k: survey has no responses yet"));
        } catch (Exception e) {
            return ControllerResult.of(500, ApiResponse.error("unable to compute optimal k"));
        }
    }

    /**
     * @brief Exports a cluster to CSV.
     * @param request cluster uuid.
     * @return ControllerResult with content and filename.
     * @pre Admin user; active survey; existing cluster.
     */
    public ControllerResult exportCluster(ClusterActionRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        UUID id = parseClusterId(request);
        if (id == null) {
            return ControllerResult.of(400, ApiResponse.error("cluster uuid required"));
        }
        try {
            Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"));
            SurveyPresentationDTO survey = ctrlDom.getActiveSurveyDTO();
            ClusterSummary summary = clusterSummaryFor(survey, id);
            String filename = buildClusterExportName(survey, summary);
            Path tempFile = tempDir.resolve(filename);
            ctrlDom.exportCluster(id, tempFile.toString());
            try {
                String content = Files.readString(tempFile, StandardCharsets.UTF_8);
                return ControllerResult.of(200, ApiResponse.success(Map.of(
                        "content", content,
                        "filename", filename)));
            } finally {
                Files.deleteIfExists(tempFile);
            }
        } catch (AppExceptions.SurveyException e) {
            return ControllerResult.of(400, ApiResponse.error("no survey selected"));
        } catch (AppExceptions.ClusterNotFound e) {
            return ControllerResult.of(404, ApiResponse.error("cluster not found"));
        } catch (AppExceptions.ClusterException e) {
            return ControllerResult.of(404, ApiResponse.error("cluster not found"));
        } catch (AppExceptions.ExportException e) {
            return ControllerResult.of(500, ApiResponse.error("export failed"));
        } catch (IOException io) {
            return ControllerResult.of(500, ApiResponse.error("unable to read exported content"));
        }
    }

    /**
     * @brief Generates and returns the PCA image of a cluster.
     * @param request cluster uuid.
     * @return ControllerResult with base64 image and mime.
     * @pre Admin user; active survey; existing cluster.
     */
    public ControllerResult clusterPcaImage(ClusterActionRequest request) {
        if (!requireAdmin()) {
            return ControllerResult.of(403, ApiResponse.error("admin role required"));
        }
        UUID id = parseClusterId(request);
        if (id == null) {
            return ControllerResult.of(400, ApiResponse.error("cluster uuid required"));
        }
        try {
            String path = ctrlDom.drawCluster(id); // generates and saves image
            byte[] bytes = Files.readAllBytes(Paths.get(path));
            String base64 = Base64.getEncoder().encodeToString(bytes);
            return ControllerResult.of(200, ApiResponse.success(Map.of(
                    "imageBase64", base64,
                    "mime", "image/jpeg",
                    "path", path
            )));
        } catch (AppExceptions.ClusterNotFound e) {
            return ControllerResult.of(404, ApiResponse.error("cluster not found"));
        } catch (AppExceptions.TypeException | AppExceptions.ExportException e) {
            return ControllerResult.of(500, ApiResponse.error("unable to render PCA image"));
        } catch (IOException io) {
            return ControllerResult.of(500, ApiResponse.error("unable to read PCA image"));
        }
    }

    /**
     * @brief Returns context for answering (active survey, questions).
     * @return ControllerResult with survey details to answer.
     * @pre Logged-in user; survey selected.
     */
    public ControllerResult respondContext() {
        if (!requireLogin()) {
            return ControllerResult.of(401, ApiResponse.error("login first"));
        }
        return ControllerResult.of(200, ApiResponse.success(buildRespondContext()));
    }

    /**
     * @brief Stores a response from the current user.
     * @param request question uuid and value (numeric/text/selection).
     * @return ControllerResult with message and context.
     * @pre Logged-in user; active survey; valid uuid.
     * @post Answer stored.
     */
    public ControllerResult respondAnswer(RespondAnswerRequest request) {
        if (!requireLogin()) {
            return ControllerResult.of(401, ApiResponse.error("login first"));
        }
        if (!ctrlDom.hasActiveSurvey()) {
            return ControllerResult.of(400, ApiResponse.error("prepare a survey first"));
        }
        String uuidRaw = request != null ? request.getUuid() : null;
        if (uuidRaw == null || uuidRaw.isBlank()) {
            return ControllerResult.of(400, ApiResponse.error("question uuid required"));
        }
        try {
            UUID questionId = UUID.fromString(uuidRaw.trim());
            String username = currentUsername;
            if (ctrlDom.hasUserAnsweredQuestion(questionId, username)) {
                return ControllerResult.of(409, ApiResponse.error("user already responded to this survey"));
            }
            int type = ctrlDom.questionGetTypeOf(questionId);
            switch (type) {
                case -1 -> ctrlDom.answerQuestionNumeric(questionId, request != null ? request.getNumeric() : null);
                case 0 -> ctrlDom.answerQuestionText(questionId, normalizeTextAnswer(request != null ? request.getText() : null));
                default -> {
                    ArrayList<String> options = ctrlDom.getOptionsOfQuestions(questionId);
                    ArrayList<Integer> selection = request != null ? request.getSelection() : null;
                    ArrayList<String> chosen = new ArrayList<>();
                    if (selection != null) {
                        for (Integer idx : selection) {
                            if (idx == null) {
                                continue;
                            }
                            int zeroBased = idx - 1;
                            if (zeroBased >= 0 && zeroBased < options.size()) {
                                chosen.add(options.get(zeroBased));
                            }
                        }
                    }
                    // Store empty answers too so they appear when reviewing
                    String stored = chosen.isEmpty() ? "(no selection)" : String.join(", ", chosen);
                    ctrlDom.answerQuestionText(questionId, stored);
                }
            }
            return ControllerResult.of(200, ApiResponse.success(Map.of(
                    "message", "answer stored",
                    "context", buildRespondContext())));
        } catch (IllegalArgumentException e) {
            return ControllerResult.of(400, ApiResponse.error("invalid uuid"));
        } catch (AppExceptions.QuestionNotFoundException e) {
            return ControllerResult.of(404, ApiResponse.error("question not found"));
        } catch (AppExceptions.QuestionException e) {
            return ControllerResult.of(400, ApiResponse.error("unable to save answer"));
        } catch (AppExceptions.SurveyException e) {
            return ControllerResult.of(400, ApiResponse.error("no survey selected"));
        }
    }

    /**
     * @brief Closes the HTTP session and clears presentation state.
     * @return ControllerResult indicating shutdown.
     * @post currentUsername and currentMode reset.
     */
    public ControllerResult exitSession() {
        if (!requireLogin()) {
            return ControllerResult.of(401, ApiResponse.error("login first"));
        }
        ctrlDom.exit();
        currentUsername = null;
        currentMode = null;
        return ControllerResult.shutdown(200, ApiResponse.success(Map.of("message", "session terminated")));
    }

    // Helpers used by HTTP facade
    /**
     * @brief Normalizes text answers trimming spaces and returning null if empty.
     * @param raw original text.
     * @return normalized text or null.
     */
    private String normalizeTextAnswer(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * @brief Builds the full context used by admin views (includes respond).
     * @return Map with user info, role, survey, questions and clusters.
     */
    private Map<String, Object> buildAdminContext() {
        Map<String, Object> payload = buildRespondContext();
        payload.put("user", currentUsername);
        payload.put("role", currentMode != null ? currentMode.label() : null);
        boolean canModify = ctrlDom.canModifySurvey();
        payload.put("canModify", canModify);
        if (!canModify) {
            payload.put("questions", new ArrayList<>());
        }
        return payload;
    }

    /**
     * @brief Builds context for response views.
     * @return Map with active survey, questions, clusters and flags.
     */
    private Map<String, Object> buildRespondContext() {
        Map<String, Object> payload = new HashMap<>();
        boolean hasSurvey = ctrlDom.hasActiveSurvey();
        payload.put("hasSurvey", hasSurvey);
        String activeTitle = ctrlDom.getActiveSurveyTitle();
        boolean alreadyAnswered = hasSurvey && currentUsername != null
                && ctrlDom.hasUserAnsweredSurvey(activeTitle, currentUsername);
        payload.put("alreadyAnswered", alreadyAnswered);
        if (hasSurvey) {
            SurveyPresentationDTO survey = ctrlDom.getActiveSurveyDTO();
            payload.put("survey", new ActiveSurveyDetails(survey));
            payload.put("questions", collectQuestionDetails(survey));
            payload.put("clusters", collectClusterSummaries(survey));
        } else {
            payload.put("survey", null);
            payload.put("questions", new ArrayList<>());
            payload.put("clusters", new ArrayList<>());
        }
        return payload;
    }

    /**
     * @brief Builds question details for context.
     * @param survey active survey.
     * @return list of QuestionDetails.
     */
    private ArrayList<QuestionDetails> collectQuestionDetails(SurveyPresentationDTO survey) {
        ArrayList<QuestionDetails> result = new ArrayList<>();
        if (survey == null || survey.getQuestions() == null) {
            return result;
        }
        int index = 1;
        for (QuestionPresentationDTO question : survey.getQuestions()) {
            result.add(new QuestionDetails(index++, question));
        }
        return result;
    }

    /**
     * @brief Generates cluster summaries for a given survey.
     * @param survey source survey.
     * @return list of ClusterSummary (may be empty).
     */
    private ArrayList<ClusterSummary> collectClusterSummaries(SurveyPresentationDTO survey) {
        ArrayList<ClusterSummary> list = new ArrayList<>();
        if (survey == null || survey.getClusters() == null) {
            return list;
        }
        int index = 1;
        for (ClusterPresentationDTO cluster : survey.getClusters()) {
            list.add(new ClusterSummary(index++, cluster));
        }
        return list;
    }

    /**
     * @brief Finds the summary of a cluster by id.
     * @param survey source survey.
     * @param id cluster UUID.
     * @return ClusterSummary or null if not found.
     */
    private ClusterSummary clusterSummaryFor(SurveyPresentationDTO survey, UUID id) {
        if (survey == null || survey.getClusters() == null) return null;
        int index = 1;
        for (ClusterPresentationDTO cluster : survey.getClusters()) {
            if (cluster.getId() != null && cluster.getId().equals(id)) {
                return new ClusterSummary(index, cluster);
            }
            index++;
        }
        return null;
    }

    /**
     * @brief Averages responses per question in a survey.
     * @param survey source survey.
     * @return rounded average responses per question.
     */
    private static int averageResponses(SurveyPresentationDTO survey) {
        if (survey == null || survey.getQuestions() == null || survey.getQuestions().isEmpty()) {
            return 0;
        }
        int total = 0;
        for (QuestionPresentationDTO question : survey.getQuestions()) {
            total += question.getAnswers() != null ? question.getAnswers().size() : 0;
        }
        return (int) Math.round((double) total / survey.getQuestions().size());
    }

    /** @brief Generates filename for exporting a survey. */
    private static String buildSurveyExportName(String surveyTitle) {
        String safeTitle = normalizedSurveyTitle(surveyTitle);
        String date = java.time.LocalDate.now().toString();
        return safeTitle + "_export_" + date + ".csv";
    }

    /**
     * @brief Builds filename for exporting a cluster.
     * @param survey source survey.
     * @param summary cluster summary.
     * @return suggested CSV filename.
     */
    private static String buildClusterExportName(SurveyPresentationDTO survey, ClusterSummary summary) {
        String safeTitle = normalizedSurveyTitle(survey != null ? survey.getTitle() : null);
        String type = summary != null ? summary.type : "cluster";
        type = sanitizeName(type.toLowerCase());
        String kPart = summary != null ? "k" + summary.k : "k";
        return safeTitle + "_cluster_" + type + "_" + kPart + ".csv";
    }

    /**
     * @brief Sanitizes a name by removing invalid filename characters.
     * @param raw raw text.
     * @return safe text.
     */
    private static String sanitizeName(String raw) {
        if (raw == null) return "encuesta";
        String normalized = Normalizer.normalize(raw, Normalizer.Form.NFKC);
        String safe = normalized.replaceAll("[\\\\/:*?\"<>|]", "_");
        safe = safe.replaceAll("\\s+", " ").trim();
        return safe.isEmpty() ? "encuesta" : safe;
    }

    /**
     * @brief Normalizes survey title for filename usage.
     * @param surveyTitle original title.
     * @return normalized title.
     */
    private static String normalizedSurveyTitle(String surveyTitle) {
        String base = surveyTitle != null ? surveyTitle : "encuesta";
        base = base.replaceFirst("(?i)^survey_import_\\d+_", "");
        base = base.replaceFirst("(?i)^survey_import_", "");
        base = base.replaceFirst("(?i)^encuesta_import_\\d+_", "");
        base = base.replaceFirst("(?i)^encuesta_import_", "");
        base = base.isBlank() ? "encuesta" : base;
        return sanitizeName(base);
    }

    /**
     * @brief Derives survey name from filename.
     * @param filename name with extension.
     * @return name without extension or null if empty.
     */
    private String deriveSurveyName(String filename) {
        if (filename == null || filename.isBlank()) {
            return null; // let CSV title decide
        }
        String base = filename;
        int dot = base.lastIndexOf('.');
        if (dot > 0) {
            base = base.substring(0, dot);
        }
        base = base.trim();
        return base.isEmpty() ? null : base;
    }

    /**
     * @brief Parses cluster id from the request.
     * @param request ClusterActionRequest with uuid as string.
     * @return valid UUID or null if invalid.
     */
    private UUID parseClusterId(ClusterActionRequest request) {
        String raw = request != null ? request.getUuid() : null;
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * @brief Determines cluster type code from algorithm and strategy.
     * @param request ClusterCreateRequest.
     * @return type code (0-5).
     * @throws AppExceptions.InvalidMethod if values are unsupported.
     */
    private int resolveClusterType(ClusterCreateRequest request) throws AppExceptions.InvalidMethod {
        String algorithm = request != null ? request.getAlgorithm() : null;
        String strategy = request != null ? request.getStrategy() : null;
        String normalizedAlgo = algorithm == null ? "" : algorithm.trim().toLowerCase();
        String normalizedStrat = strategy == null ? "" : strategy.trim().toLowerCase();

        boolean plusPlus = normalizedStrat.equals("plusplus") || normalizedStrat.equals("plus_plus")
                || normalizedStrat.equals("++") || normalizedStrat.equals("plus");

        return switch (normalizedAlgo) {
            case "kmeans", "k-means" -> plusPlus ? 1 : 0;
            case "kmedoids", "k-medoids" -> plusPlus ? 3 : 2;
            case "noopt", "nooptimize", "no-opt" -> plusPlus ? 5 : 4;
            default -> throw new AppExceptions.InvalidMethod();
        };
    }

    /**
     * @brief Builds the filtered/ordered survey list.
     * @param filter applied filter.
     * @param order applied ordering.
     * @return surveys summarized per filter and order.
     */
    private ArrayList<SurveySummary> collectSurveySummaries(SurveyFilter filter, SurveyOrder order) {
        ArrayList<SurveyPresentationDTO> snapshot = ctrlDom.getSurveyDTOs();
        String activeTitle = ctrlDom.getActiveSurveyTitle();
        ArrayList<SurveySummary> base = new ArrayList<>();
        int index = 1;
        for (SurveyPresentationDTO survey : snapshot) {
            boolean active = activeTitle != null && activeTitle.equals(survey.getTitle());
            boolean answered = ctrlDom.hasUserAnsweredSurvey(survey.getTitle(), currentUsername);
            base.add(new SurveySummary(index++, survey, active, answered));
        }
        ArrayList<SurveySummary> filtered = new ArrayList<>();
        for (SurveySummary summary : base) {
            if (filter.accepts(summary)) {
                filtered.add(summary);
            }
        }
        filtered.sort(order.comparator());
        return filtered;
    }

    // DTOs and helper enums used by both console and HTTP layers
    /** @brief Survey filter options for listings. */
    public enum SurveyFilter {
        ALL("all"),
        ACTIVE_ONLY("active"),
        WITH_QUESTIONS("withQuestions"),
        WITHOUT_QUESTIONS("withoutQuestions");

        private final String key;

        SurveyFilter(String key) {
            this.key = key;
        }

        /**
         * @brief Parses the received filter key.
         * @param raw incoming text (nullable/blank allowed).
         * @return matching filter or ALL if it does not match.
         */
        public static SurveyFilter from(String raw) {
            if (raw == null || raw.isBlank()) {
                return ALL;
            }
            String normalized = raw.trim();
            return switch (normalized) {
                case "active" -> ACTIVE_ONLY;
                case "withQuestions" -> WITH_QUESTIONS;
                case "withoutQuestions" -> WITHOUT_QUESTIONS;
                default -> ALL;
            };
        }

        /**
         * @brief Returns the key associated with the filter.
         * @return identification string.
         */
        public String key() {
            return key;
        }

        /**
         * @brief Indicates if a summary satisfies the current filter.
         * @param summary survey summary evaluated.
         * @return true if it passes the filter.
         */
        boolean accepts(SurveySummary summary) {
            return switch (this) {
                case ALL -> true;
                case ACTIVE_ONLY -> summary.active;
                case WITH_QUESTIONS -> summary.questions > 0;
                case WITHOUT_QUESTIONS -> summary.questions == 0;
            };
        }
    }

    /** @brief Ordering criteria for survey listings. */
    public enum SurveyOrder {
        RECENT("recent"),
        OLDEST("oldest"),
        TITLE_ASC("titleAsc"),
        TITLE_DESC("titleDesc");

        private final String key;

        SurveyOrder(String key) {
            this.key = key;
        }

        /**
         * @brief Parses the received order key.
         * @param raw incoming text (nullable/blank allowed).
         * @return order criterion; RECENT by default.
         */
        public static SurveyOrder from(String raw) {
            if (raw == null || raw.isBlank()) {
                return RECENT;
            }
            String normalized = raw.trim();
            return switch (normalized) {
                case "oldest" -> OLDEST;
                case "titleAsc" -> TITLE_ASC;
                case "titleDesc" -> TITLE_DESC;
                default -> RECENT;
            };
        }

        /**
         * @brief Returns the key associated with the order.
         * @return identification string.
         */
        public String key() {
            return key;
        }

        /**
         * @brief Comparator that implements the requested order.
         * @return Comparator for SurveySummary.
         */
        Comparator<SurveySummary> comparator() {
            return switch (this) {
                case RECENT -> Comparator.comparingLong((SurveySummary s) -> s.createdOnEpoch).reversed();
                case OLDEST -> Comparator.comparingLong(s -> s.createdOnEpoch);
                case TITLE_ASC -> Comparator.comparing((SurveySummary s) -> s.title, String.CASE_INSENSITIVE_ORDER);
                case TITLE_DESC -> Comparator.comparing((SurveySummary s) -> s.title, String.CASE_INSENSITIVE_ORDER)
                        .reversed();
            };
        }
    }

    /** @brief HTTP session mode (responder or admin). */
    public enum Mode {
        RESPONDER("Responder"),
        ADMIN("Admin");

        private final String label;

        Mode(String label) {
            this.label = label;
        }

        /**
         * @brief Human-readable label.
         * @return name for UI.
         */
        String label() {
            return label;
        }

        /**
         * @brief Parses mode from text.
         * @param raw raw string.
         * @return corresponding mode or null if not recognized.
         */
        public static Mode from(String raw) {
            if (raw == null) {
                return null;
            }
            return switch (raw.trim().toUpperCase()) {
                case "RESPONDER" -> RESPONDER;
                case "ADMIN" -> ADMIN;
                default -> null;
            };
        }
    }

    /** @brief Survey summary DTO for REST responses. */
    public static final class SurveySummary {
        /** @brief Position in the list (1-based). */
        public final int index;
        /** @brief Survey title. */
        public final String title;
        /** @brief Survey creator. */
        public final String creator;
        /** @brief Formatted creation date. */
        public final String createdOn;
        /** @brief Number of questions. */
        public final int questions;
        /** @brief Average responses per question. */
        public final int responses;
        /** @brief Indicates if it is the active survey. */
        public final boolean active;
        /** @brief Indicates if the current user already answered. */
        public final boolean answered;
        final transient long createdOnEpoch;

        /**
         * @brief Builds a survey summary for REST response.
         * @param index position in listing.
         * @param survey base survey DTO.
         * @param active whether it is the active survey.
         * @param answered whether the current user already answered.
         */
        SurveySummary(int index, SurveyPresentationDTO survey, boolean active, boolean answered) {
            this.index = index;
            String rawTitle = survey.getTitle();
            this.title = (rawTitle == null || rawTitle.isBlank()) ? "Encuesta sin titulo" : rawTitle;
            String rawCreator = survey.getCreator();
            this.creator = (rawCreator == null || rawCreator.isBlank()) ? "Autor desconocido" : rawCreator;
            LocalDateTime createdAt = survey.getCreatedOn();
            if (createdAt != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                this.createdOn = createdAt.format(formatter);
                    this.createdOnEpoch = createdAt
                    .atZone(ZoneId.systemDefault())
                    .toEpochSecond();
            } else {
                this.createdOn = "";
                this.createdOnEpoch = Long.MIN_VALUE;
            }
            this.questions = survey.questionCount();
            this.responses = averageResponses(survey);
            this.active = active;
            this.answered = answered;
        }
    }

    /** @brief Question detail DTO for admin context. */
    public static final class QuestionDetails {
        /** @brief Position in the list. */
        public final int index;
        /** @brief Unique identifier of the question. */
        public final String uuid;
        /** @brief Question text. */
        public final String title;
        /** @brief Question type (NUMERIC/TEXT/CHOICE). */
        public final String type;
        /** @brief Weight assigned to the question. */
        public final double weight;
        /** @brief Options if type is CHOICE. */
        public final ArrayList<String> options;
        /** @brief Maximum allowed selections. */
        public final int maxSelections;

        /**
         * @brief Builds details of a question for admin context.
         * @param index position in survey.
         * @param question presentation DTO.
         */
        QuestionDetails(int index, QuestionPresentationDTO question) {
            this.index = index;
            this.uuid = question.getId().toString();
            this.title = question.getText();
            this.weight = question.getWeight();
            int typeCode = question.getTypeCode();
            if (typeCode == -1) {
                this.type = "NUMERIC";
                this.options = new ArrayList<>();
                this.maxSelections = 1;
            } else if (typeCode == 0) {
                this.type = "TEXT";
                this.options = new ArrayList<>();
                this.maxSelections = 1;
            } else {
                this.type = "CHOICE";
                this.options = new ArrayList<>(question.getOptions());
                this.maxSelections = question.getMaxSelections();
            }
        }
    }

    /** @brief DTO with aggregated answers per question. */
    public static final class QuestionResponseDetails {
        /** @brief Position in the survey. */
        public final int index;
        /** @brief Question identifier. */
        public final String uuid;
        /** @brief Question text. */
        public final String title;
        /** @brief Question type. */
        public final String type;
        /** @brief List of stored answers. */
        public final ArrayList<String> answers;

        /**
         * @brief Builds aggregated responses for a question.
         * @param index position in survey.
         * @param question presentation DTO with answers.
         */
        QuestionResponseDetails(int index, QuestionPresentationDTO question) {
            this.index = index;
            this.uuid = question.getId().toString();
            this.title = question.getText();
            int typeCode = question.getTypeCode();
            if (typeCode == -1) {
                this.type = "NUMERIC";
            } else if (typeCode == 0) {
                this.type = "TEXT";
            } else {
                this.type = "CHOICE";
            }
            this.answers = new ArrayList<>(question.getAnswers());
        }
    }

    /** @brief Lightweight DTO with active survey metadata. */
    public static final class ActiveSurveyDetails {
        /** @brief Survey title. */
        public final String title;
        /** @brief Survey author. */
        public final String creator;
        /** @brief Formatted creation date. */
        public final String createdOn;
        /** @brief Question count. */
        public final int questionCount;

        /**
         * @brief Builds metadata for active survey.
         * @param survey active survey DTO.
         */
        ActiveSurveyDetails(SurveyPresentationDTO survey) {
            this.title = survey != null ? survey.getTitle() : null;
            this.creator = survey != null ? survey.getCreator() : null;
            LocalDateTime created = survey != null ? survey.getCreatedOn() : null;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            this.createdOn = created != null ? created.format(formatter) : "";
            this.questionCount = survey != null && survey.getQuestions() != null ? survey.getQuestions().size() : 0;
        }
    }

    /** @brief Cluster summary DTO (for listings and export). */
    public static final class ClusterSummary {
        /** @brief Position in the list. */
        public final int index;
        /** @brief Unique identifier of the cluster. */
        public final String uuid;
        /** @brief Type/algorithm used. */
        public final String type;
        /** @brief Cluster k value. */
        public final int k;
        /** @brief Silhouette value (if available). */
        public final double silhouette;
        /** @brief Execution time in ms (if available). */
        public final double executionMs;
        /** @brief Formatted creation date. */
        public final String createdOn;

        /**
         * @brief Builds a lightweight cluster summary.
         * @param index position in listing.
         * @param cluster cluster DTO.
         */
        ClusterSummary(int index, ClusterPresentationDTO cluster) {
            this.index = index;
            this.uuid = cluster.getId().toString();
            this.type = cluster.getTypeLabel();
            this.k = cluster.getK();
            this.silhouette = cluster.getSilhouette() != null ? cluster.getSilhouette() : 0.0;
            this.executionMs = cluster.getExecutionMs() != null ? cluster.getExecutionMs() : 0.0;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            this.createdOn = cluster.getCreatedOn() != null ? cluster.getCreatedOn().format(formatter) : "";
        }
    }

    // Request DTOs
    /** @brief REST login payload. */
    public static final class LoginRequest {
        /** @brief Requested username. */
        private String username;
        /** @brief Requested session mode. */
        private String mode;

        /** @brief Returns the provided username. */
        public String getUsername() {
            return username;
        }

        /** @brief Returns the requested mode. */
        public String getMode() {
            return mode;
        }
    }

    /** @brief Payload to create surveys. */
    public static final class CreateSurveyRequest {
        /** @brief Desired title for the new survey. */
        private String title;

        /** @brief Proposed title for the survey. */
        public String getTitle() {
            return title;
        }
    }

    /** @brief Payload to select a survey (responder/admin). */
    public static final class SelectSurveyRequest {
        /** @brief Survey position (1-based). */
        private Integer index;
        /** @brief Survey title. */
        private String title;

        /** @brief Position (1-based) of the survey. */
        public Integer getIndex() {
            return index;
        }

        /** @brief Title of the survey to select. */
        public String getTitle() {
            return title;
        }
    }

    /** @brief Payload to delete a survey (confirmation). */
    public static final class DeleteSurveyRequest {
        /** @brief Explicit confirmation. */
        private Boolean confirm;

        /** @brief Explicit confirmation flag. */
        public Boolean getConfirm() {
            return confirm;
        }
    }

    /** @brief Payload to register an answer. */
    public static final class RespondAnswerRequest {
        /** @brief Question UUID. */
        private String uuid;
        /** @brief Numeric value. */
        private Double numeric;
        /** @brief Free text. */
        private String text;
        /** @brief Selected indices. */
        private ArrayList<Integer> selection;

        /** @brief Question UUID. */
        public String getUuid() {
            return uuid;
        }

        /** @brief Numeric value (if applicable). */
        public Double getNumeric() {
            return numeric;
        }

        /** @brief Free text value (if applicable). */
        public String getText() {
            return text;
        }

        /** @brief Selected indices for multiple-choice questions. */
        public ArrayList<Integer> getSelection() {
            return selection;
        }
    }

    /** @brief Payload to create a question. */
    public static final class CreateQuestionRequest {
        /** @brief Question type. */
        private String type;
        /** @brief Question statement. */
        private String title;
        /** @brief Options (for choice questions). */
        private ArrayList<String> options;
        /** @brief Maximum selections. */
        private Integer maxSelections;
        /** @brief Weight. */
        private Double weight;

        /** @brief Question type (numeric/text/choice). */
        public String getType() {
            return type;
        }

        /** @brief Question text. */
        public String getTitle() {
            return title;
        }

        /** @brief Options if question is of type choice. */
        public ArrayList<String> getOptions() {
            return options;
        }

        /** @brief Maximum options to select. */
        public Integer getMaxSelections() {
            return maxSelections;
        }

        /** @brief Weight assigned to the question. */
        public Double getWeight() {
            return weight;
        }
    }

    /** @brief Payload to update question weight. */
    public static final class UpdateWeightRequest {
        /** @brief Question UUID. */
        private String uuid;
        /** @brief New weight. */
        private Double weight;

        /** @brief Question UUID. */
        public String getUuid() {
            return uuid;
        }

        /** @brief Requested new weight. */
        public Double getWeight() {
            return weight;
        }
    }

    /** @brief Payload to prepare a survey in admin mode. */
    public static final class ModifySurveyRequest {
        /** @brief Survey position. */
        private Integer index;
        /** @brief Survey title. */
        private String title;

        /** @brief 1-based position of the survey to prepare. */
        public Integer getIndex() {
            return index;
        }

        /** @brief Title of the survey to prepare. */
        public String getTitle() {
            return title;
        }
    }

    /** @brief Payload to import a survey from CSV. */
    public static final class ImportContentRequest {
        /** @brief CSV content. */
        private String content;
        /** @brief Original filename. */
        private String filename;

        /** @brief CSV content as plain text. */
        public String getContent() {
            return content;
        }

        /** @brief Original filename (optional). */
        public String getFilename() {
            return filename;
        }
    }

    /** @brief Payload to create a cluster. */
    public static final class ClusterCreateRequest {
        /** @brief Requested k value. */
        private Integer k;
        /** @brief Desired algorithm. */
        private String algorithm;
        /** @brief Initialization strategy. */
        private String strategy;

        /** @brief Number of clusters requested. */
        public Integer getK() {
            return k;
        }

        /** @brief Algorithm (kmeans/kmedoids/noopt). */
        public String getAlgorithm() {
            return algorithm;
        }

        /** @brief Initialization strategy (plusplus/plain). */
        public String getStrategy() {
            return strategy;
        }
    }

    /** @brief Generic payload carrying a cluster uuid. */
    public static final class ClusterActionRequest {
        /** @brief Cluster identifier. */
        private String uuid;

        /** @brief Cluster UUID. */
        public String getUuid() {
            return uuid;
        }

        /** @brief Setter to support serialization/deserialization. */
        public void setUuid(String uuid) {
            this.uuid = uuid;
        }
    }

    // Response wrappers
    /**
     * @brief Container for simulated HTTP response.
     * @param statusCode simulated HTTP code.
     * @param body response payload.
     * @param shutdown indicates if the server should shut down.
     */
    public record ControllerResult(int statusCode, ApiResponse body, boolean shutdown) {
        /**
         * @brief Creates a standard result without shutting down the server.
         * @return ControllerResult with shutdown=false.
         */
        public static ControllerResult of(int statusCode, ApiResponse body) {
            return new ControllerResult(statusCode, body, false);
        }

        /**
         * @brief Creates a result that signals server shutdown.
         * @return ControllerResult with shutdown=true.
         */
        public static ControllerResult shutdown(int statusCode, ApiResponse body) {
            return new ControllerResult(statusCode, body, true);
        }
    }

    /**
     * @brief Standard API response structure.
     * @param success indicates if the operation succeeded.
     * @param data response data (may be null).
     * @param error error message (null if success=true).
     */
    public record ApiResponse(boolean success, Object data, String error) {
        /**
         * @brief Successful response with data.
         * @return ApiResponse marking success=true.
         */
        public static ApiResponse success(Object data) {
            return new ApiResponse(true, data, null);
        }

        /**
         * @brief Error response.
         * @return ApiResponse marking success=false.
         */
        public static ApiResponse error(String error) {
            return new ApiResponse(false, null, error);
        }
    }

    /**
     * @brief REST: save persistent data.
     * @return ControllerResult with result message.
     */
    public ControllerResult handleSave() {
        try {
            ctrlDom.saveAllData();
            return ControllerResult.of(200, ApiResponse.success(Map.of("message", "Datos guardados exitosamente")));
        } catch (AppExceptions.ExportException e) {
            return ControllerResult.of(500, ApiResponse.error("Error al guardar: " + e.getMessage()));
        }
    }

    /**
     * @brief REST: load persistent data.
     * @return ControllerResult with result message.
     */
    public ControllerResult handleLoad() {
        try {
            String result = ctrlDom.loadData();
            return ControllerResult.of(200, ApiResponse.success(Map.of("message", result)));
        } catch (Exception e) {
            return ControllerResult.of(500, ApiResponse.error("Error al cargar: " + e.getMessage()));
        }
    }

    /** @brief Helper to display domain errors in console. */
    private void showHandleDomainError(String message, AppExceptions.AppException e) {
        view.showMessage(message + " (" + e.getMessage() + ")");
    }
}

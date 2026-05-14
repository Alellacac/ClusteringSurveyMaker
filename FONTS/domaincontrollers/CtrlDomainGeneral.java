package domaincontrollers;

import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import domain.AppExceptions;
import domain.Cluster;
import domain.ClusterFactory;
import domain.MultipleChoiceQuestion;
import domain.NumericResponse;
import domain.Person;
import domain.Question;
import domain.Response;
import domain.Survey;
import domain.TextResponse;
import persistence.Config;
import persistence.CtrlPersistence;
import persistence.CtrlPersistence.ClusterMetadata;
import persistence.CtrlPersistence.ClusterReconstructionDTO;
import persistence.dtos.ApplicationDataDTO;
import persistence.dtos.ClusterPersistanceDTO;
import persistence.dtos.PersonDataDTO;
import persistence.dtos.SurveyDataDTO;
import persistence.dtos.SurveyImportDTO;
import presentation.dtos.ClusterPresentationDTO;
import presentation.dtos.QuestionPresentationDTO;
import presentation.dtos.SurveyPresentationDTO;

/**
 * @file CtrlDomainGeneral.java
 * @class CtrlDomainGeneral
 * @brief General domain controller that coordinates persons, surveys and
 *        clustering.
 * @author Kevin Moreno Hidalgo, Alvaro Franco, Alex Llamas, Victor Ariño, Roc Codina
 */
public class CtrlDomainGeneral {
    /** @brief Controller of the Person */
    private CtrlPerson ctrlPerson;

    /** @brief Persistence Controller */
    private CtrlPersistence ctrlPersistence;

    /** @brief HashMap that associates UUID -> Survey */
    private HashMap<String, Survey> surveys;

    /** @brief Corresponds to the Survey that is being work on at the moment */
    private Survey actualSurvey;

    /**
     * @brief Corresponds to the Person that has the username that the user has made
     *        login
     */
    private Person actualPerson;

    /** @brief Permission flag for modification operations */
    private boolean modPermission;

    /**
     * @brief Creates and initializes controllers and internal state.
     *
     *        Constructs the person and persistence controllers and initializes
     *        internal collections and flags.
     */
    public CtrlDomainGeneral() {
        ctrlPerson = new CtrlPerson();
        ctrlPersistence = new CtrlPersistence();
        actualSurvey = null;
        actualPerson = null;
        surveys = new HashMap<>();
        modPermission = false;
        // Comentado: ahora se carga explícitamente desde el servidor
        try {
            loadSavedData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Create and register a new Person with given username.
     * @param username The username for the new Person.
     * @return The newly created Person instance.
     * @throws AppExceptions.PersonException If username is null or already exists.
     */
    public Person createPerson(String username) throws AppExceptions.PersonException {
        if (username == null || existsPerson(username)) {
            throw new AppExceptions.PersonException();
        }
        return ctrlPerson.createPerson(username);
    }

    /**
     * @brief Obtain a Person by username.
     * @param username The username to look up.
     * @return The Person if found, otherwise null.
     */
    public Person obtainPerson(String username) {
        return ctrlPerson.obtainPerson(username);
    }

    /**
     * @brief Check if a Person with the given username exists.
     * @param username The username to check.
     * @return true if the person exists, false otherwise.
     */
    public boolean existsPerson(String username) {
        return ctrlPerson.existsPerson(username);
    }

    /**
     * @brief Set the currently active person (session user).
     * @param p The Person to set as active.
     */
    public void setPerson(Person p) {
        actualPerson = p;
    }

    /**
     * @brief Returns the actualPerson that is using the system.
     */
    public Person getPerson() {
        return actualPerson;
    }

    /**
     * @brief Set the currently active survey by its index in the surveys list.
     * @param index 1-based index of the survey to set as active.
     * @throws AppExceptions.SurveyException If the survey does not exist.
     */
    public void setActualSurvey(int index) throws AppExceptions.SurveyException {
        String title = getSurveyTitleByIndex(index);
        if (!surveys.containsKey(title)) {
            throw new AppExceptions.SurveyException(title);
        }
        actualSurvey = surveys.get(title);
    }

    /**
     * @brief Get the number of surveys stored in the system.
     * @return Number of surveys.
     */
    public int getMaxSurveys() {
        return surveys.size();
    }

    /**
     * @brief Obtain an ordered snapshot of the surveys currently loaded in memory.
     * @return List copy preserving the internal iteration order.
     */
    public ArrayList<Survey> getSurveySnapshots() {
        return new ArrayList<>(surveys.values());
    }

    /**
     * @brief Obtain DTO snapshots of the surveys currently loaded in memory.
     * @return List of survey DTOs.
     */
    public ArrayList<SurveyPresentationDTO> getSurveyDTOs() {
        ArrayList<SurveyPresentationDTO> dtos = new ArrayList<>();
        for (Survey s : surveys.values()) {
            dtos.add(buildSurveyPresentationDTO(s));
        }
        return dtos;
    }

    /**
     * @brief Retrieve the String title for the survey that is currently active, if
     *        any.
     * @return String of the active survey or null when no survey is active.
     */
    public String getActiveSurveyTitle() {
        return (actualSurvey != null) ? actualSurvey.getTitle() : null;
    }

    /**
     * @brief Returns whether there is an active survey selected.
     * @return true if actualSurvey is not null.
     */
    public boolean hasActiveSurvey() {
        return actualSurvey != null;
    }

    /**
     * @brief Provides read-only access to the currently active survey instance.
     * @return The active survey reference or null when none is selected.
     */
    public Survey getActualSurveySnapshot() {
        return actualSurvey;
    }

    /**
     * @brief Provides a DTO view of the currently active survey.
     * @return SurveyPresentationDTO of the active survey or null if none selected.
     */
    public SurveyPresentationDTO getActiveSurveyDTO() {
        return actualSurvey != null ? buildSurveyPresentationDTO(actualSurvey) : null;
    }

    /**
     * @brief Indicates whether the current user has modification rights over the
     *        active survey.
     * @return true if modification operations are allowed.
     */
    public boolean canModifySurvey() {
        return modPermission;
    }

    /**
     * @brief Get the number of clusters in the currently active survey.
     * @return Number of clusters, or 0 if no survey is active.
     */
    public int getMaxClustersOfActualSurvey() {
        int totalClusters = 0;
        if (actualSurvey != null) {
            ArrayList<UUID> clusters = actualSurvey.getClustersUUIDs();
            if (clusters != null) {
                totalClusters = clusters.size();
            }
        }
        return totalClusters;
    }

    /**
     * @brief Get the number of questions in the currently active survey.
     * @return Number of questions, or 0 if no survey is active.
     */
    public int getNumberOfQuestionsOfActualSurvey() {
        int total = 0;
        if (actualSurvey != null) {
            total = actualSurvey.getAllQuestionsId().size();
        }
        return total;
    }

    /**
     * @brief Get the options of a MultipleChoiceQuestion.
     * @param questionId UUID of the question.
     * @return List of option strings.
     * @throws AppExceptions.QuestionNotFoundException If question not found or not
     *                                                 MC.
     */
    public ArrayList<String> getOptionsOfQuestions(UUID questionId) throws AppExceptions.QuestionNotFoundException {
        Question q = actualSurvey.getQuestionById(questionId);
        if (q instanceof MultipleChoiceQuestion) {
            return ((MultipleChoiceQuestion) q).getOptions();
        } else {
            throw new AppExceptions.QuestionNotFoundException(questionId);
        }
    }

    //////////////////////////////////////////////////
    ///////////////// ALL USE CASES //////////////////
    //////////////////////////////////////////////////

    /**
     * @brief Log in a user by username. If user does not exist, create it.
     * @param username Username to log in.
     * @param isAdmin true if the user is admin, false otherwise
     * @throws AppExceptions.PersonException If creation fails.
     */
    public void login(String username, boolean isAdmin) throws AppExceptions.PersonException {
        if (existsPerson(username)) {
            actualPerson = obtainPerson(username);
        } else {
            actualPerson = createPerson(username);
        }
        actualPerson.updateLastLogin();
        actualPerson.setAdmin(isAdmin);
    }

    /**
     * @brief End the current session.
     *
     *        Clears active survey and person and revokes modification permission.
     *        System data (surveys and persons) is preserved.
     */
    public void exit() {
        actualSurvey = null;
        actualPerson = null;
        modPermission = false;
    }

    /**
     * @brief Create a new survey authored by the active person and set it to
     *        modification mode.
     * @param title Title of the new survey.
     * @pre actualPerson must be non-null (user logged in).
     */
    public void createSurvey(String title) throws AppExceptions.SurveyAlreadyExistsException {
        if (title == null || title.isEmpty()) {
            throw new IllegalArgumentException("Survey title cannot be null or empty");
        }
        if (surveys.containsKey(title)) {
            throw new AppExceptions.SurveyAlreadyExistsException(title);
        }
        Survey s = new Survey(title, actualPerson.getUsername());
        surveys.put(title, s);
        actualSurvey = s;
        modPermission = true;
        actualPerson.incrementSurveysCreated();
    }

    /**
     * @brief Set a survey into consultation (read-only) mode as the active survey.
     * @param title Title of the survey to consult.
     * @throws AppExceptions.SurveyException If the survey id does not exist.
     */
    public void consultSurvey(String title) throws AppExceptions.SurveyException {
        if (!surveys.containsKey(title)) { // Survey id does not exist
            throw new AppExceptions.SurveyException(title);
        }
        actualSurvey = surveys.get(title);
        modPermission = false;
    }

    /**
     * @brief Add a numerical question to the active survey with custom weight.
     * @param title  Text of the question.
     * @param weight Weight of the question (must be > 0, defaults to 1 if invalid).
     * @return UUID of the created question.
     * @throws AppExceptions.ModException If modification permission is not granted.
     */
    public UUID addQuestionNumerical(String title, Double weight) throws AppExceptions.ModException {
        validatePermission();
        return actualSurvey.addQuestionNumerical(title, weight);
    }

    /**
     * @brief Add a free-text question to the active survey with custom weight.
     * @param title  Text of the question.
     * @param weight Weight of the question (must be > 0, defaults to 1 if invalid).
     * @return UUID of the created question.
     * @throws AppExceptions.ModException If modification permission is not granted.
     */
    public UUID addQuestionFree(String title, Double weight) throws AppExceptions.ModException {
        validatePermission();
        return actualSurvey.addQuestionFree(title, weight);
    }

    /**
     * @brief Add a multiple-choice question with options to the active survey with
     *        custom weight.
     * @param title             Question text.
     * @param options           List of option strings.
     * @param maxCorrectAnswers Maximum selectable answers.
     * @param weight            Weight of the question (must be > 0, defaults to 1
     *                          if invalid).
     * @return UUID of the created question.
     * @throws AppExceptions.ModException      If modification permission is not
     *                                         granted.
     * @throws AppExceptions.QuestionException If question creation fails.
     */
    public UUID addQuestionOptions(String title, ArrayList<String> options, int maxCorrectAnswers, Double weight)
            throws AppExceptions.ModException, AppExceptions.QuestionException {
        validatePermission();
        return actualSurvey.addQuestionOptions(title, options, maxCorrectAnswers, weight);
    }

    /**
     * @brief Set an existing survey to modification mode as the active survey.
     * @param title title of the survey.
     * @throws AppExceptions.SurveyException If the survey id does not exist.
     */
    public void modifySurvey(String title) throws AppExceptions.SurveyException {
        if (!surveys.containsKey(title)) { // Survey id does not exist
            throw new AppExceptions.SurveyException(title);
        }
        actualSurvey = surveys.get(title);
        modPermission = true;
    }

    /**
     * @brief Delete the active survey from the system.
     * @throws AppExceptions.ModException If modification permission is not granted.
     * @post actualSurvey is cleared and modPermission set to false.
     */
    public void deleteSurvey() throws AppExceptions.ModException {
        validatePermission();
        surveys.remove(actualSurvey.getTitle());
        actualSurvey = null;
        modPermission = false;
    }

    /**
     * @brief Answer a text question in the active survey on behalf of the active
     *        person.
     * @param questionId UUID of the question.
     * @param answer     Textual answer provided.
     * @throws AppExceptions.QuestionException If the question does not exist.
     */
    public void answerQuestionText(UUID questionId, String answer) throws AppExceptions.QuestionException {
        String username = (actualPerson != null) ? actualPerson.getUsername() : null;
        boolean firstAnswerInSurvey = !actualSurvey.hasUserAnswered(username);
        TextResponse r = new TextResponse(answer, username);
        actualSurvey.answerQuestion(questionId, r);
        if (firstAnswerInSurvey && actualPerson != null) {
            actualPerson.incrementSurveysAnswered();
        }
    }

    /**
     * @brief Answer a numeric question in the active survey on behalf of the active
     *        person.
     * @param questionId UUID of the question.
     * @param num        Numeric answer (may be null).
     * @throws AppExceptions.QuestionException If the question does not exist.
     */
    public void answerQuestionNumeric(UUID questionId, Double num) throws AppExceptions.QuestionException {
        String username = (actualPerson != null) ? actualPerson.getUsername() : null;
        boolean firstAnswerInSurvey = !actualSurvey.hasUserAnswered(username);
        NumericResponse r = new NumericResponse(num, username);
        actualSurvey.answerQuestion(questionId, r);
        if (firstAnswerInSurvey && actualPerson != null) {
            actualPerson.incrementSurveysAnswered();
        }
    }

    /**
     * @brief Calculate a clustering for the active survey using chosen algorithm.
     * @param type Algorithm type: 0 = KMeans, 1 = KMeans++, 2 = KMedoids, 3 =
     *             KMedoids++, 4 = NoOpt, 5 = NoOpt++.
     * @param k    Number of clusters to create (must be > 0).
     * @return UUID of the created cluster.
     * @throws AppExceptions.KException    If k is invalid
     * @throws AppExceptions.InvalidMethod If type is not 0-5
     */
    public UUID calculateCluster(int type, int k) throws AppExceptions.KException, AppExceptions.InvalidMethod {
        if (k <= 0)
            throw new AppExceptions.KException();

        ArrayList<ArrayList<Response>> responses = actualSurvey.getResponsesMatrixTransposed();
        UUID clusterId;

        if (k > responses.size())
            throw new AppExceptions.KException();

        switch (type) {
            case 0: // k-means (random)
                clusterId = actualSurvey.createKMeans(responses, k);
                break;

            case 1: // k-means++
                clusterId = actualSurvey.createKMeansPlusPlus(responses, k);
                break;

            case 2: // k-medoids (random)
                clusterId = actualSurvey.createKMedoids(responses, k);
                break;

            case 3: // k-medoids++
                clusterId = actualSurvey.createKMedoidsPlusPlus(responses, k);
                break;

            case 4: // non-optimized cluster (random)
                clusterId = actualSurvey.createClusterNoOpt(responses, k);
                break;

            case 5: // non-optimized cluster (++)
                clusterId = actualSurvey.createClusterNoOptPlusPlus(responses, k);
                break;

            default:
                throw new AppExceptions.InvalidMethod();
        }

        return clusterId;
    }

    /**
     * @brief Compute and set the optimal k for a given cluster.
     * @param clusterId UUID of the cluster to optimize.
     * @return Optimal k value determined.
     * @throws AppExceptions.SurveyException If no survey is active.
     * @throws AppExceptions.ClusterNotFound If cluster not found.
     * @throws AppExceptions.TypeException   If there are type-related errors during
     *                                       computation.
     * @post The cluster's k value is updated.
     */
    public int setOptimalK(UUID clusterId)
            throws AppExceptions.SurveyException, AppExceptions.ClusterNotFound {
        if (actualSurvey == null) {
            throw new AppExceptions.SurveyException();
        }
        Cluster cluster = actualSurvey.getClusterById(clusterId);
        Integer k = cluster.setOptimalK();
        return k;
    }

    /**
     * @brief Get a formatted list of available surveys for selection.
     * @return List of strings describing each survey (index, title, creator, UUID).
     */
    public ArrayList<String> surveysOptions() {
        ArrayList<String> options = new ArrayList<>();
        if (surveys == null || surveys.isEmpty()) {
            options.add("No surveys available");
            return options;
        }
        int index = 1;
        for (Survey survey : surveys.values()) {
            String title = survey.getTitle();
            String creator = survey.getCreator();
            String option = index + ". " + title + " (created by " + creator + ")";
            options.add(option);
            ++index;
        }
        return options;
    }

    /**
     * @brief Retrieve survey UUID by its 1-based index in the internal list.
     * @param index 1-based index of the survey.
     * @return UUID of the survey.
     * @throws AppExceptions.SurveyException If there are no surveys or index is out
     *                                       of range.
     */
    public String getSurveyTitleByIndex(int index) throws AppExceptions.SurveyException {
        ArrayList<String> list = new ArrayList<>();
        if (surveys == null || surveys.isEmpty()) {
            throw new AppExceptions.SurveyException(null);
        }
        for (Survey survey : surveys.values()) {
            list.add(survey.getTitle());
        }
        if (index < 1 || index > list.size()) {
            throw new AppExceptions.SurveyException(null);
        }
        return list.get(index - 1);
    }

    /**
     * @brief Retrieve cluster UUID by its 1-based index in the active survey.
     * @param index 1-based index of the cluster.
     * @return UUID of the cluster.
     * @throws AppExceptions.SurveyException If there are no surveys or index
     *                                       invalid.
     */
    public UUID getClusterByIndex(int index) throws AppExceptions.SurveyException {
        ArrayList<UUID> clusterUUIDs = new ArrayList<>();

        if (surveys == null || surveys.isEmpty()) {
            throw new AppExceptions.SurveyException();
        }

        ArrayList<UUID> surveyClusters = actualSurvey.getClustersUUIDs();
        if (surveyClusters != null) {
            for (UUID clusterId : surveyClusters) {
                clusterUUIDs.add(clusterId);
            }
        }
        return clusterUUIDs.get(index - 1);
    }

    /**
     * @brief Retrieve question UUID by its 1-based index in the active survey.
     * @param index 1-based index of the question.
     * @return UUID of the question.
     * @throws AppExceptions.SurveyException If there are no surveys or index
     *                                       invalid.
     */
    public UUID getQuestionByIndex(int index) throws AppExceptions.SurveyException {
        ArrayList<UUID> clusterUUIDs = new ArrayList<>();

        if (surveys == null || surveys.isEmpty()) {
            throw new AppExceptions.SurveyException();
        }
        clusterUUIDs = actualSurvey.getAllQuestionsId();
        return clusterUUIDs.get(index - 1);
    }

    /**
     * @brief Set the weight (ponderation) of a question in the active survey.
     * @param questionId UUID of the question.
     * @param weight     New weight (> 0).
     * @throws AppExceptions.ModException              If modification is not
     *                                                 allowed.
     * @throws AppExceptions.SurveyException           If there is no active survey.
     * @throws AppExceptions.QuestionNotFoundException If the question does not
     *                                                 exist.
     */
    public void setQuestionWeight(UUID questionId, Double weight)
            throws AppExceptions.ModException, AppExceptions.SurveyException, AppExceptions.QuestionNotFoundException {
        if (actualSurvey == null)
            throw new AppExceptions.SurveyException();
        if (!modPermission)
            throw new AppExceptions.ModException();
        actualSurvey.setQuestionWeight(questionId, weight);
    }

    /**
     * @brief Get the weight of a question in the active survey.
     * @param questionId UUID of the question.
     * @return Weight value.
     * @throws AppExceptions.SurveyException           If there is no active survey.
     * @throws AppExceptions.QuestionNotFoundException If the question does not
     *                                                 exist.
     */
    public Double getQuestionWeight(UUID questionId)
            throws AppExceptions.SurveyException, AppExceptions.QuestionNotFoundException {
        if (actualSurvey == null)
            throw new AppExceptions.SurveyException();
        return actualSurvey.getQuestionWeight(questionId);
    }

    /**
     * @brief Get a formatted representation of the active survey, its questions and
     *        responses.
     * @param print_answers If true, include answers in the output.
     * @return List of formatted strings representing the survey.
     */
    public ArrayList<String> stringSurveyQuestionResponses(Boolean print_answers) {
        return actualSurvey.stringSurveyQuestionResponses(print_answers);
    }

    /**
     * @brief Return formatted info for all clusters across the active survey.
     * @return List of cluster descriptions; empty list if none available.
     * @throws AppExceptions.ClusterNotFound If a cluster cannot be found during
     *                                       retrieval.
     */
    public ArrayList<String> oldClustersInfo() throws AppExceptions.ClusterNotFound {
        ArrayList<String> clusterInfo = new ArrayList<>();
        if (surveys == null || surveys.isEmpty()) {
            return clusterInfo;
        }
        ArrayList<UUID> surveyClusters = actualSurvey.getClustersUUIDs();
        int i = 1;
        if (surveyClusters != null) {
            for (UUID clusterId : surveyClusters) {
                Cluster c = actualSurvey.getClusterById(clusterId);
                String info;
                info = "Cluster " + i + ":\n"
                        + "   UUID: " + c.getId() + "\n"
                        + "   Type: " + c.getType() + "\n"
                        + "   Strat: " + c.getStrat().toJson() + "\n"
                        + "   k: " + c.getK() + "\n"
                        + "   Date of creation: " + c.getCreationDate() + "\n"
                        + "   Time to compute (ms): " + c.getExecutionTimeMs().toString() + "\n"
                        + "   Silhouette Score: " + c.getSilhouetteScore();
                clusterInfo.add(info);
                i++;
            }
        }
        return clusterInfo;
    }

    /**
     * @brief Get a formatted representation of a cluster by UUID.
     * @param clusterId UUID of the cluster.
     * @return String representation produced by Cluster.toJson().
     * @throws AppExceptions.ClusterNotFound If the cluster is not present in any
     *                                       survey.
     */
    public String stringCluster(UUID clusterId) throws AppExceptions.ClusterNotFound {
        if (surveys == null || surveys.isEmpty()) {
            throw new AppExceptions.ClusterNotFound(clusterId);
        }
        // Search for the cluster in actual survey
        Cluster cluster = actualSurvey.getClusterById(clusterId);
        if (cluster != null) {
            String jsonString = cluster.toJson();

            // Fromate using gson
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            JsonObject jsonObject = JsonParser.parseString(jsonString).getAsJsonObject();
            return gson.toJson(jsonObject);
        }
        throw new AppExceptions.ClusterNotFound(clusterId);
    }

    /**
     * @brief Generate and save a PCA visualization of a cluster.
     * @param clusterID UUID of the cluster to visualize.
     * @return String containing the path where the image was saved.
     * @throws AppExceptions.ClusterNotFound If the cluster with the given ID
     *                                       doesn't exist
     *                                       or if there are no surveys loaded.
     * @throws AppExceptions.TypeException   If there are type mismatches during PCA
     *                                       calculation.
     * @throws AppExceptions.ExportException If the image cannot be saved to disk.
     * @pre actualSurvey must be set and contain the specified cluster.
     * @post A JPG image file is created at
     *       {PathOfConfig}/surveys/{surveyTitle}/{clusterID}/ & The cluster's internal image 
     *       reference is updated with the generated image.
     */
    public String drawCluster(UUID clusterID)
            throws AppExceptions.ClusterNotFound, AppExceptions.TypeException, AppExceptions.ExportException {
        if (surveys == null || surveys.isEmpty()) {
            throw new AppExceptions.ClusterNotFound(clusterID);
        }

        // Obtener el cluster en la encuesta activa
        Cluster cluster = actualSurvey.getClusterById(clusterID);
        if (cluster != null) {
            // Generar la imagen del cluster
            BufferedImage img = cluster.generateClusterGrafic();
            cluster.setClusterImage(img);

            // Guardar la imagen usando la capa de persistencia
            ctrlPersistence.saveClusterImage(actualSurvey.getTitle(), clusterID, img);
            return Config.getDataPath() + "surveys/" + actualSurvey.getTitle() + "/" + clusterID
                    + "/2D_PCA_Of_Cluster.jpg";
        } else {
            throw new AppExceptions.ClusterNotFound(clusterID);
        }
    }

    /**
     * @brief Export the active survey to a CSV file via persistence controller.
     * @param location Destination file path.
     * @throws AppExceptions.SurveyException If no survey is active.
     * @throws AppExceptions.ExportException If persistence layer fails to write.
     */
    public void exportSurvey(String location)
            throws AppExceptions.SurveyException, AppExceptions.ExportException {
        ctrlPersistence.exportSurvey(actualSurvey.toCsv(), location);
    }

    /**
     * @brief Export a specific cluster to a file via persistence controller.
     * @param clusterId UUID of the cluster to export.
     * @param location  Destination file path.
     * @throws AppExceptions.SurveyException  If no survey is active.
     * @throws AppExceptions.ClusterException If cluster errors occur.
     * @throws AppExceptions.ClusterNotFound  If the cluster does not exist.
     * @throws AppExceptions.ExportException  If persistence layer fails to write.
     */
    public void exportCluster(UUID clusterId, String location) throws AppExceptions.ClusterException,
            AppExceptions.SurveyException, AppExceptions.ClusterNotFound,
            AppExceptions.ExportException {
        Cluster cluster = actualSurvey.getClusterById(clusterId);
        ctrlPersistence.exportCluster(cluster.toCsv(), location);
    }

    /**
     * @brief Get the numeric type code of a question in the active survey.
     * @param questionId UUID of the question.
     * @return Integer representing the question type.
     * @throws AppExceptions.QuestionNotFoundException If the question is not found.
     */
    public int questionGetTypeOf(UUID questionId) throws AppExceptions.QuestionNotFoundException {
        return actualSurvey.getTypeQuestion(questionId);
    }

    /**
     * @brief Get the maximum selectable answers for a MultipleChoiceQuestion.
     * @param questionId UUID of the question.
     * @return Maximum number of selectable answers.
     * @throws AppExceptions.QuestionNotFoundException If the question is not found.
     */
    public int questionGetMaxCorrectAnswers(UUID questionId) throws AppExceptions.QuestionNotFoundException {
        return actualSurvey.getMaxCorrectAnswers(questionId);
    }

    /**
     * @brief Convert Survey domain object to presentation DTO.
     * @param survey Survey to convert.
     * @return DTO containing survey metadata, questions, and clusters.
     */
    private SurveyPresentationDTO buildSurveyPresentationDTO(Survey survey) {
        SurveyPresentationDTO dto = new SurveyPresentationDTO();
        dto.setTitle(survey.getTitle());
        dto.setCreator(survey.getCreator());
        dto.setCreatedOn(survey.getDia());
        dto.setQuestions(buildQuestionPresentationDTOs(survey));
        dto.setClusters(buildClusterPresentationDTOs(survey));
        return dto;
    }

    /**
     * @brief Convert survey questions to presentation DTOs.
     * @param survey Survey containing questions.
     * @return List of question DTOs with metadata and answers.
     */
    private ArrayList<QuestionPresentationDTO> buildQuestionPresentationDTOs(Survey survey) {
        ArrayList<QuestionPresentationDTO> list = new ArrayList<>();
        for (Question question : survey.getAllQuestions()) {
            QuestionPresentationDTO dto = new QuestionPresentationDTO();
            dto.setId(question.getId());
            dto.setText(question.getText());
            dto.setTypeCode(question.getTypeQuestion());
            dto.setWeight(question.getPonderation());

            if (question instanceof MultipleChoiceQuestion mcq) {
                dto.setOptions(mcq.getOptions());
                dto.setMaxSelections(mcq.getMaxCorrectAnswers());
            } else {
                dto.setOptions(new ArrayList<>());
                dto.setMaxSelections(1);
            }
            dto.setAnswers(question.getPrintableAnswers());
            list.add(dto);
        }
        return list;
    }

    /**
     * @brief Convert survey clusters to presentation DTOs.
     * @param survey Survey containing clusters.
     * @return List of cluster DTOs with metrics and metadata.
     */
    private ArrayList<ClusterPresentationDTO> buildClusterPresentationDTOs(Survey survey) {
        ArrayList<ClusterPresentationDTO> list = new ArrayList<>();
        ArrayList<Cluster> clusterList = survey.getClusterInstances();
        if (clusterList == null) {
            return list;
        }
        for (Cluster cluster : clusterList) {
            ClusterPresentationDTO dto = new ClusterPresentationDTO();
            dto.setId(cluster.getId());
            String baseType = cluster.getType();
            String strategyJson = cluster.getStrat() != null ? cluster.getStrat().toJson() : "";
            String strategy = strategyJson == null ? "" : strategyJson;
            boolean plusPlus = strategy.toLowerCase().contains("plus");
            dto.setType(baseType);
            dto.setTypeLabel(plusPlus ? baseType + "++" : baseType);
            dto.setStrategy(strategy);
            dto.setK(cluster.getK());
            dto.setSilhouette(cluster.getSilhouetteScore());
            dto.setExecutionMs(cluster.getExecutionTimeMs());
            dto.setCreatedOn(cluster.getCreationDate());
            list.add(dto);
        }
        return list;
    }

    /**
     * @brief Validate that modification permission is granted for current survey.
     * @throws AppExceptions.ModException If modification permission is not granted.
     */
    private void validatePermission() throws AppExceptions.ModException {
        if (!modPermission) {
            throw new AppExceptions.ModException();
        }
    }

    /**
     * @brief Setter for persistence controller (used for testing/mocking).
     * @param p Persistence controller instance to set.
     */
    public void setPersistence(CtrlPersistence p) {
        this.ctrlPersistence = p;
    }

    // ----------------------------------------------------------
    // IMPORT SURVEY (ENTIRE LOGIC IS HERE)
    // ----------------------------------------------------------

    /**
     * @brief Import a survey from an external CSV (via persistence) and construct
     *        domain objects.
     * @param location File path or URI of the survey to import.
     * @param name Identifier of the person who imports the survey
     * @throws AppExceptions.ImportException   If the import data is invalid or
     *                                         cannot be parsed.
     * @throws AppExceptions.PersonException   If creating persons during import
     *                                         fails.
     * @throws AppExceptions.QuestionException If question creation fails.
     * @throws AppExceptions.ModException      If modification permission required
     *                                         is not available.
     *
     *                                         The method performs:
     *                                         1) Load cleaned DTO from persistence.
     *                                         2) Create a new survey and set it to
     *                                         modification mode.
     *                                         3) Create questions according to DTO
     *                                         types (using
     *                                         cleanedQuestions/options/maxResponses).
     *                                         4) Create persons and record their
     *                                         answers.
     */
    public void importSurvey(String location, String name)
            throws AppExceptions.ImportException, AppExceptions.PersonException,
            AppExceptions.QuestionException, AppExceptions.ModException,
            AppExceptions.SurveyAlreadyExistsException {

        Survey snapshotBefore = actualSurvey;
        HashMap<String, Survey> surveysBefore = new HashMap<>(surveys);
        boolean modBefore = modPermission;
        Person originalPerson = actualPerson;

        try {
            // fully parsed DTO
            SurveyImportDTO dto = ctrlPersistence.importSurvey(location);

            String rawCsvContent = readFileContent(location);

            if (name != null) {
                createSurvey(name);
            } else {
                createSurvey(dto.title);
            }

            actualSurvey.setRawCsvContent(rawCsvContent);

            UUID[] qIds = new UUID[dto.questions.size()];

            // create questions (start at 1) WITH WEIGHTS
            for (int i = 1; i < dto.questions.size(); i++) {

                String type = dto.types.get(i).trim();
                String text = dto.cleanedQuestions.get(i);
                ArrayList<String> opts = dto.options.get(i);
                int max = dto.maxResponses.get(i);
                Double weight = dto.weights.get(i); // Get weight from DTO

                switch (type) {
                    case "TEXT":
                        qIds[i] = addQuestionFree(text, weight);
                        break;

                    case "NUM":
                        qIds[i] = addQuestionNumerical(text, weight);
                        break;

                    case "MC":
                        qIds[i] = addQuestionOptions(text, opts, max, weight);
                        break;

                    default:
                        throw new AppExceptions.ImportException();
                }
            }

            for (SurveyImportDTO.ResponseRow row : dto.responses) {

                if (!existsPerson(row.username))
                    createPerson(row.username);

                Person aux = ctrlPerson.obtainPerson(row.username);

                if (existsPerson(row.username)) {
                    actualPerson = obtainPerson(row.username);
                } else {
                    actualPerson = createPerson(row.username);
                }
                actualPerson.setAdmin(aux.isAdmin());

                for (int i = 1; i < row.answers.size() + 1; i++) {
                    String ans = row.answers.get(i - 1); // may be null
                    if (ans == null)
                        ans = ""; // <-- avoids NPE

                    String type = dto.types.get(i).trim();

                    switch (type) {
                        case "TEXT":
                            answerQuestionText(qIds[i], ans);
                            break;
                        case "MC":
                            answerQuestionText(qIds[i], ans);
                            break;
                        case "NUM":
                            answerQuestionNumeric(qIds[i],
                                    ans.isEmpty() ? null : Double.parseDouble(ans));
                            break;
                        default:
                            throw new AppExceptions.ImportException();
                    }
                }
            }

            modPermission = true;
        } catch (Exception e) {
            // rollback any partially created survey if import fails
            this.surveys = surveysBefore;
            this.actualSurvey = snapshotBefore;
            this.modPermission = modBefore;
            this.actualPerson = originalPerson;
            throw e;
        } finally {
            actualPerson = originalPerson;
        }
    }

    // ----------------------------------------------------------
    // SAVE ALL DATA (ENTIRE LOGIC IS HERE)
    // ----------------------------------------------------------

    /**
     * @brief Save all application data to persistent storage.
     * @throws AppExceptions.ExportException If the data cannot be written to disk
     * @post All surveys, clusters, and persons are persisted to the path that is
     *       specified in .config
     * @post Existing data in the path specified in .config is updated
     */
    public void saveAllData() throws AppExceptions.ExportException {
        ApplicationDataDTO allData = new ApplicationDataDTO();

        // Convert surveys to DTOs
        for (Survey survey : surveys.values()) {
            SurveyDataDTO surveyDTO = new SurveyDataDTO();
            surveyDTO.name = survey.getTitle();
            surveyDTO.creator = survey.getCreator();
            LocalDateTime created = survey.getDia();
            surveyDTO.createdOn = created != null ? created.toString() : null;
            surveyDTO.csvContent = survey.getCsvForPersistence();

            ArrayList<UUID> clusterIDs = survey.getClustersUUIDs();
            if (clusterIDs != null) {
                for (UUID clusterID : clusterIDs) {
                    try {
                        Cluster cluster = survey.getClusterById(clusterID);
                        ClusterPersistanceDTO clusterDTO = new ClusterPersistanceDTO();
                        clusterDTO.name = cluster.getId().toString();
                        clusterDTO.info = cluster.toJson();
                        clusterDTO.csvContent = cluster.toCsv();
                        BufferedImage image = cluster.getClusterImage();
                        if (image != null) {
                            clusterDTO.image = image;
                        }
                        surveyDTO.clusters.add(clusterDTO);
                    } catch (Exception e) {
                        // Skip
                    }
                }
            }
            allData.surveys.add(surveyDTO);
        }

        // Convert persons to DTOs
        ArrayList<Person> allPersons = ctrlPerson.getAllPersons();
        for (Person person : allPersons) {
            PersonDataDTO personDTO = new PersonDataDTO();
            personDTO.name = person.getUsername();
            personDTO.info = person.toJson();
            allData.persons.add(personDTO);
        }

        ctrlPersistence.saveAll(allData);
    }

    /**
     * @brief Load previously saved application data from persistent storage.
     * @throws AppExceptions.ImportException If data cannot be read or parsed from
     *                                       disk.
     * @post All previously saved surveys, clusters, and persons are restored.
     * @post actualPerson is set to null after loading completes.
     * @note If no saved data exists, starts with a fresh application state.
     * @note Errors during individual survey/cluster loading are logged but don't
     *       stop
     *       the overall loading process.
     */
    private void loadSavedData() throws AppExceptions.ImportException {
        try {
            ApplicationDataDTO data = ctrlPersistence.loadAll();

            // Persons
            for (PersonDataDTO personDTO : data.persons) {
                if (!ctrlPerson.existsPerson(personDTO.name)) {
                    Person person = ctrlPerson.createPerson(personDTO.name);
                    restorePersonAttributes(person, personDTO.info);
                }
            }

            // Surveys
            for (SurveyDataDTO surveyDTO : data.surveys) {
                try {
                    Person creator = ctrlPerson.obtainPerson(surveyDTO.creator);
                    if (creator == null) {
                        creator = ctrlPerson.createPerson(surveyDTO.creator);
                    }
                    actualPerson = creator;

                    String csvPath = Config.getDataPath() + "surveys/" + surveyDTO.name + "/survey.csv";
                    importSurvey(csvPath, surveyDTO.name);
                    if (surveyDTO.createdOn != null && actualSurvey != null) {
                        try {
                            LocalDateTime parsed = LocalDateTime.parse(surveyDTO.createdOn);
                            actualSurvey.setDia(parsed);
                        } catch (Exception ignore) {
                            // ignore parse errors, keep default date
                        }
                    }

                    // Load clusters
                    if (surveyDTO.clusters != null && !surveyDTO.clusters.isEmpty()) {
                        ArrayList<ArrayList<Response>> allResponses = actualSurvey.getResponsesMatrixTransposed();
                        // For each cluster
                        for (ClusterPersistanceDTO clusterDTO : surveyDTO.clusters) {
                            try {
                                CtrlPersistence.ClusterReconstructionDTO dto = ctrlPersistence.importClusterData(surveyDTO.name, clusterDTO.name);

                                Cluster cluster = reconstructClusterFromDTO(dto, allResponses);

                                if (cluster != null) {
                                    actualSurvey.addCluster(cluster.getId(), cluster);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
                actualPerson = null;
        } catch (Exception e) {
            throw new AppExceptions.ImportException();
        }
    }

    /**
     * @brief Restore person attributes from serialized JSON information.
     * @param person The Person object to update with restored attributes.
     * @param info   JSON string containing serialized person information.
     * @post person's admin status is restored from the saved data.
     * @note Parsing errors are caught and logged but don't throw exceptions.
     */
    private void restorePersonAttributes(Person person, String info) {
        try {
            String[] lines = info.split("\n");
            for (String line : lines) {
                line = line.trim();

                if (line.startsWith("Role:")) {
                    String role = line.split(":")[1].trim();
                    boolean isAdmin = role.equalsIgnoreCase("Admin");
                    person.setAdmin(isAdmin);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Read the complete content of a file as a string.
     * @param location Path to the file to read.
     * @return String containing the entire file content.
     * @throws AppExceptions.ImportException If the file cannot be read or doesn't
     *                                       exist.
     */
    private String readFileContent(String location) throws AppExceptions.ImportException {
        try {
            return new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(location)));
        } catch (Exception e) {
            throw new AppExceptions.ImportException();
        }
    }

    /**
     * @brief Delete all saved application data and reset application state.
     * @throws AppExceptions.FileReadException If the data directory doesn't exist.
     * @post All controllers reinitialized, active state cleared, data directory deleted.
     * @warning This operation is irreversible - all data will be permanently lost.
     */
    public void deleteAllData() throws AppExceptions.FileReadException {
        ctrlPerson = new CtrlPerson();
        ctrlPersistence = new CtrlPersistence();
        actualSurvey = null;
        actualPerson = null;
        surveys = new HashMap<>();
        modPermission = false;
        File dataDir = new File(Config.getDataPath());
        if (dataDir.exists()) {
            deleteDirectory(dataDir);
        } else {
            throw new AppExceptions.FileReadException();
        }
    }

    /**
     * @brief Delete all saved application data and reset the application state.
     * @throws AppExceptions.FileReadException If the data directory doesn't exist.
     * @post ctrlPerson and ctrlPersistence are reinitialized.
     * @post actualSurvey, actualPerson are set to null.
     * @post surveys map is emptied.
     * @post modPermission is set to false.
     * @post path data directory and all its contents are deleted.
     * @warning This operation is irreversible - all data will be permanently lost.
     */
    private void deleteDirectory(File directory) {
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            directory.delete();
        }
    }

    /**
     * @brief Save the complete application state to disk.
     * @return Confirmation message with the location of saved data.
     * @throws Exception If the save operation fails.
     */
    public String saveData() throws Exception {
        saveAllData();
        return "Datos guardados exitosamente";
    }

    /**
     * @brief Load the complete application state from disk.
     * @return Confirmation message with the number of loaded items.
     * @throws Exception If the load operation fails.
     */
    public String loadData() throws Exception {
        loadSavedData();
        int personCount = ctrlPerson.getAllPersons().size();
        int surveyCount = surveys.size();
        return "Cargadas " + personCount + " personas y " + surveyCount + " encuestas (incluyendo clusters)";
    }

    /**
     * @brief Load and reconstruct a complete cluster from persistent storage.
     * @param surveyName Name of the survey containing the cluster.
     * @param clusterName UUID string of the cluster to load.
     * @param allResponses All survey responses for cluster reconstruction.
     * @return Fully reconstructed Cluster instance.
     * @throws AppExceptions.ImportException If cluster data cannot be loaded or reconstructed.
     */
    public Cluster loadClusterComplete(String surveyName, String clusterName,
                                   ArrayList<ArrayList<Response>> allResponses) 
                                   throws AppExceptions.ImportException {
        // Step 1: Persistence reads and parses the files
        ClusterReconstructionDTO dto = ctrlPersistence.importClusterData(surveyName, clusterName);
        
        // Step 2: Domain reconstructs the business object
        return reconstructClusterFromDTO(dto, allResponses);
    }

    /**
     * @brief Reconstruct Cluster object from persistence DTO and survey responses.
     * @param dto Cluster reconstruction data containing metadata and assignments.
     * @param allResponses All survey responses for responder lookup and grouping.
     * @return Reconstructed Cluster instance with original configuration and assignments.
     * @throws AppExceptions.ImportException If reconstruction fails or data is invalid.
     * @note Logs warnings for missing responders or invalid prototype assignments.
     */
    private Cluster reconstructClusterFromDTO(ClusterReconstructionDTO dto, 
                                          ArrayList<ArrayList<Response>> allResponses) 
                                          throws AppExceptions.ImportException {
        ClusterMetadata meta = dto.metadata;
        HashMap<String, Integer> assignments = dto.assignments;
        
        // Step 1: Create a map of username -> responder for quick lookup
        HashMap<String, ArrayList<Response>> responderMap = new HashMap<>();
        for (ArrayList<Response> responder : allResponses) {
            if (!responder.isEmpty()) {
                String username = responder.get(0).getUsername();
                responderMap.put(username, responder);
            }
        }
        
        // Step 2: Group responders by their assigned prototype
        ArrayList<ArrayList<ArrayList<Response>>> groupedResponders = new ArrayList<>();
        for (int i = 0; i < meta.k; i++) {
            groupedResponders.add(new ArrayList<>());
        }
        
        // Step 3: Assign each responder to their prototype group
        for (String username : assignments.keySet()) {
            int prototypeNum = assignments.get(username);
            ArrayList<Response> responder = responderMap.get(username);
            
            if (responder != null && prototypeNum > 0 && prototypeNum <= meta.k) {
                // prototypeNum is 1-indexed, so subtract 1 for array access
                groupedResponders.get(prototypeNum - 1).add(responder);
            } else {
                // Handle missing responder or invalid prototype number
                if (responder == null) {
                    System.err.println("Warning: User '" + username + "' not found in survey responses");
                } else {
                    System.err.println("Warning: Invalid prototype number " + prototypeNum + 
                                    " for user '" + username + "'");
                }
            }
        }
        
        // Step 4: Use ClusterFactory to create the cluster with saved data
        try {
            return ClusterFactory.createClusterFromSaved(
                meta.type,           // Cluster type (e.g., "KMeans", "Hierarchical")
                meta.k,              // Number of prototypes
                allResponses,        // All survey responses
                groupedResponders,   // Responders grouped by prototype
                meta.silhouetteScore,// Quality metric
                meta.executionTime,  // Execution time
                meta.id,             // Original UUID
                meta.stratType       // Strategy type (e.g., "Random", "KMeans++")
            );
        } catch (Exception e) {
            throw new AppExceptions.ImportException();
        }
    }

    /**
     * Verifies if the current person has already answered a specific question
     * @param username Identifier of the person
     * @return true if the person has already answered, false otherwise
     */
    public boolean hasAnsweredQuestion(String username) {
        return actualSurvey.hasUserAnswered(username);
    }

    /**
     * @brief Checks if a given user has already answered any question in the specified survey.
     * @param surveyTitle Title of the survey.
     * @param username    Username to check.
     * @return True if a response exists for that user in the survey, false otherwise.
     */
    public boolean hasUserAnsweredSurvey(String surveyTitle, String username) {
        if (surveyTitle == null || username == null) return false;
        Survey survey = surveys.get(surveyTitle);
        if (survey == null) return false;
        return survey.hasUserAnswered(username);
    }

    /**
     * @brief Checks if a user already answered a specific question of the active survey.
     * @param questionId Question UUID.
     * @param username   Username to check.
     * @return true when the question already has a response from that user.
     * @throws AppExceptions.SurveyException           If no survey is selected.
     * @throws AppExceptions.QuestionNotFoundException If the question does not exist.
     */
    public boolean hasUserAnsweredQuestion(UUID questionId, String username)
            throws AppExceptions.SurveyException, AppExceptions.QuestionNotFoundException {
        if (actualSurvey == null) {
            throw new AppExceptions.SurveyException("No active survey selected");
        }
        return actualSurvey.hasUserAnsweredQuestion(questionId, username);
    }
}

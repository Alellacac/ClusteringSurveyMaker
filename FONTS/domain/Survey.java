package domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

/**
 * @file Survey.java
 * @class Survey
 * @brief Domain model for a Survey.
 *
 * Represents a survey with questions and responses of different types,
 * including support for clustering (K-Means/K-Medoids and variants).
 * Provides utilities to add questions, record responses, retrieve normalized
 * response matrices, and export the survey in CSV format.
 *
 * @author Alvaro Franco
 */
public class Survey {
    /**
     * @brief Csv content of the survey.
     */
    private String rawCsvContent;

    /**
     * @brief Unique string descriptive title of the survey.
     */
    private String title;

    /**
     * @brief Survey creation date.
     */
    private LocalDateTime date;

    /**
     * @brief Person who created the survey.
     */
    private String creator;

    /**
     * @brief Ordered map of questions by UUID, preserving insertion order.
     */
    private LinkedHashMap<UUID, Question> questions;

    /**
     * @brief Map of computed clusters associated with the survey, keyed by UUID.
     */
    private LinkedHashMap<UUID, Cluster> clusters;

    /**
     * @brief Default constructor.
     *
     * Initializes internal collections and default values: generates a random UUID,
     * sets an empty title, current date, and creates question and cluster maps.
     */
    public Survey() {
        this.title = "";
        this.date = LocalDateTime.now();
        this.questions = new LinkedHashMap<>();
        this.clusters = new LinkedHashMap<>();
        this.creator = null;
        this.rawCsvContent = null;
    }

    /**
     * @brief Set the raw CSV content of the survey.
     * @param csv Raw CSV string content to store.
     * @post The survey's rawCsvContent is updated with the provided CSV string.
     */
    public void setRawCsvContent(String csv) {
        this.rawCsvContent = csv;
    }

    /**
     * @brief Get CSV content for persistence, preferring raw content if available.
     * @return CSV string ready for persistence.
     */
    public String getCsvForPersistence() {
        // Always regenerate CSV to include latest answers; rawCsvContent (imported) may be stale.
        return toCsv();
    }

    /**
     * @brief Minimal constructor used by controllers.
     *
     * @param title   Survey title.
     * @param creator Person who creates the survey.
     */
    public Survey(String title, String creator) {
        this();
        this.title = title;
        this.creator = creator;
    }

    /**
     * @brief Returns the survey title.
     * @return Title string.
     */
    public String getTitle() {
        return title;
    }

    /**
     * @brief Returns the survey creator username.
     * @return {@link Person} who created the survey, or {@code null} if unset.
     */
    public String getCreator() {
        return creator;
    }

    /**
     * @brief Returns the creation date of the survey.
     * @return LocalDateTime of creation.
     */
    public LocalDateTime getDia() {
        return date;
    }

    /**
     * @brief Set creation date (used when restoring from persistence).
     * @param dia LocalDate to set as creation date.
     */
    public void setDia(LocalDateTime dia) {
        if (dia != null) {
            this.date = dia;
        }
    }

    /**
     * @brief Retrieves a question by its identifier.
     * @param questionId Question UUID.
     * @return The corresponding question.
     * @throws AppExceptions.QuestionNotFoundException if the question does not exist.
     */
    public Question getQuestionById(UUID questionId) throws AppExceptions.QuestionNotFoundException {
        Question question = questions.get(questionId);
        if (question == null) {
            throw new AppExceptions.QuestionNotFoundException(questionId);
        }
        return question;
    }

    /**
     * @brief Checks if a given user has already responded to the specified question.
     * @param questionId Question UUID.
     * @param username   Username to check.
     * @return True if a response from that user already exists for the question.
     * @throws AppExceptions.QuestionNotFoundException If the question does not exist.
     */
    public boolean hasUserAnsweredQuestion(UUID questionId, String username)
            throws AppExceptions.QuestionNotFoundException {
        Question question = getQuestionById(questionId);
        return question.hasResponseFrom(username);
    }

    /**
     * @brief Retrieves a cluster by its identifier.
     * @param clusterId Cluster UUID.
     * @return The corresponding cluster.
     * @throws AppExceptions.ClusterNotFound if the cluster does not exist.
     */
    public Cluster getClusterById(UUID clusterId) throws AppExceptions.ClusterNotFound {
        Cluster cluster = clusters.get(clusterId);
        if (cluster == null) {
            throw new AppExceptions.ClusterNotFound(clusterId);
        }
        return cluster;
    }

    /**
     * @brief Returns a list with the UUIDs of all questions.
     * @return List with question identifiers.
     */
    public ArrayList<UUID> getAllQuestionsId() {
        return new ArrayList<>(questions.keySet());
    }

    /**
     * @brief Returns an ordered list of all questions.
     * @return List of questions preserving insertion order.
     */
    public ArrayList<Question> getAllQuestions() {
        return new ArrayList<>(questions.values());
    }

    /**
     * @brief Returns the list of all clusters associated with this survey.
     * @return List of clusters (unordered).
     */
    public ArrayList<Cluster> getClusterInstances() {
        return new ArrayList<>(clusters.values());
    }

    /**
     * @brief Adds a response to the specified question.
     * @param questionId UUID of the question to answer.
     * @param r Response to record.
     * @throws AppExceptions.QuestionException if the question does not exist or the response is invalid.
     */
    public void answerQuestion(UUID questionId, Response r) throws AppExceptions.QuestionException {
        Question question = questions.get(questionId);
        if (question == null) {
            throw new AppExceptions.QuestionNotFoundException(questionId);
        }
        question.answerQuestion(r);
    }

    /**
     * @brief Adds a free-text question with a custom weight.
     * @param text Question prompt.
     * @param weight Question weight (defaults to 1 if invalid).
     * @return UUID of the created question.
     */
    public UUID addQuestionFree(String text, Double weight) {
        Double w = (weight != null) ? weight : 1.0;
        FreeTextQuestion q = new FreeTextQuestion(text, w);
        UUID qId = q.getId();
        questions.put(q.getId(), q);
        return qId;
    }
    
    /**
     * @brief Adds a multiple-choice question with custom weight.
     * @param text Question prompt.
     * @param options Options list (initialized empty if {@code null}).
     * @param maxCorrectAnswers Maximum number of simultaneous answers allowed.
     * @param weight Question weight (defaults to 1 if invalid).
     * @return UUID of the created question.
     * @throws AppExceptions.QuestionException if the question configuration is invalid.
     */
    public UUID addQuestionOptions(String text, ArrayList<String> options, int maxCorrectAnswers, Double weight)
            throws AppExceptions.QuestionException {
        if (options == null)
            options = new ArrayList<>();
        Double w = (weight != null) ? weight : 1.0;
        MultipleChoiceQuestion q = new MultipleChoiceQuestion(text, w, options, maxCorrectAnswers);
        UUID qId = q.getId();
        questions.put(q.getId(), q);
        return qId;
    }

    /**
     * @brief Adds a numerical question with custom weight.
     * @param text Question prompt.
     * @param weight Question weight (defaults to 1 if invalid).
     * @return UUID of the created numerical question.
     */
    public UUID addQuestionNumerical(String text, Double weight) {
        Double w = (weight != null) ? weight : 1.0;
        NumericalQuestion q = new NumericalQuestion(text, w);
        UUID qId = q.getId();
        questions.put(q.getId(), q);
        return qId;
    }

    /**
     * @brief Generates a matrix of normalized responses.
     *
     * Each row represents a question and contains, in a deterministic order of
     * responders, the response of each person (or a placeholder if unanswered).
     *
     * @return Response matrix with shape (questions × responders).
     */
    public ArrayList<ArrayList<Response>> getResponsesMatrix() {
        ArrayList<ArrayList<Response>> responsesMatrix = new ArrayList<>();

        // Collect all responders across all questions (by username for stability)
        LinkedHashMap<String, String> respondersByUsername = new LinkedHashMap<>();
        for (Question q : questions.values()) {
            // Ensure normalization data is up-to-date
            q.getNormalizedResponses();
            for (String username : q.getResponders()) {
                if (username == null || username.isEmpty()) continue;
                respondersByUsername.putIfAbsent(username, username);
            }
        }

        // Deterministic order: sort by username
        List<String> orderedResponders = new ArrayList<>(respondersByUsername.keySet());
        orderedResponders.sort(Comparator.naturalOrder());

        // Build matrix: for each question, align responses by ordered responders
        for (Question q : questions.values()) {
            ArrayList<Response> row = new ArrayList<>();
            for (String username : orderedResponders) {
                Response r = q.getResponseByUsername(username);
                if (r == null) {
                    // Create a placeholder response of the appropriate type with null content
                    if (q instanceof NumericalQuestion) {
                        r = new NumericResponse(null, username);
                    } else if (q instanceof MultipleChoiceQuestion) {
                        TextResponse tr = new TextResponse(null, username);
                        // Keep normalized text as null to indicate unanswered MC
                        tr.setNormalizedText(null);
                        r = tr;
                    } else { // FreeTextQuestion or other text-based
                        r = new TextResponse(null, username);
                    }
                }
                row.add(r);
            }
            responsesMatrix.add(row);
        }

        return responsesMatrix;
    }

    /**
     * @brief Get the list of question weights.
     * @return ArrayList of weight values for all questions, preserving insertion order.
     */
    public ArrayList<Double> getPonderation() {
        ArrayList<Double> pond = new ArrayList<>();
        for (Question q : questions.values()) {
            pond.add(q.getPonderation());
        }
        return pond;
    }

    /**
     * @brief Set the weight for a given question.
     * @param questionId UUID of the question.
     * @param weight New weight (>= 0). If null or negative, ignores update.
     * @throws AppExceptions.QuestionNotFoundException if the question does not exist.
     */
    public void setQuestionWeight(UUID questionId, Double weight) throws AppExceptions.QuestionNotFoundException {
        Question q = questions.get(questionId);
        if (q == null) throw new AppExceptions.QuestionNotFoundException(questionId);
        if (weight != null) q.setPonderation(weight);
    }

    /**
     * @brief Gets the weight of a specific question.
     * @param questionId UUID of the question.
     * @return Weight value.
     * @throws AppExceptions.QuestionNotFoundException if the question does not exist.
     */
    public Double getQuestionWeight(UUID questionId) throws AppExceptions.QuestionNotFoundException {
        Question q = questions.get(questionId);
        if (q == null) throw new AppExceptions.QuestionNotFoundException(questionId);
        return q.getPonderation();
    }

    /**
     * @brief Creates and computes a cluster with specified algorithm and strategy.
     * 
     * @param algorithm Algorithm type: "k-means", "k-medoids", or "noOptimize"
     * @param strategyType Strategy type: ClusterStratType.RANDOM or ClusterStratType.PLUS_PLUS
     * @param k Desired number of clusters.
     * @return UUID of the created cluster.
     */
    private UUID createCluster(String algorithm, ClusterStratType strategyType, int k) {
        Cluster cluster;
        
        switch (algorithm.toLowerCase()) {
            case "k-means":
                cluster = new KMeans.Builder()
                    .responses(getResponsesMatrixTransposed())
                    .k(k)
                    .weight(getPonderation())
                    .strategyType(strategyType)
                    .build();
                break;
                
            case "k-medoids":
                cluster = new KMedoids.Builder()
                    .responses(getResponsesMatrixTransposed())
                    .k(k)
                    .weight(getPonderation())
                    .strategyType(strategyType)
                    .build();
                break;
            
            case "nooptimize":
                cluster = new ClusterNoOpt.Builder()
                    .responses(getResponsesMatrixTransposed())
                    .k(k)
                    .weight(getPonderation())
                    .strategyType(strategyType)
                    .build();
                break;
                
            default:
                throw new AppExceptions.InvalidAlgorithm(algorithm);
        }
        
        clusters.put(cluster.getId(), cluster);
        calculateCluster(cluster);
        return cluster.getId();
    }

    /**
     * @brief Creates and computes a non-optimized cluster with random initialization.
     * 
     * @param responsesMatrix Normalized responses matrix (unused, kept for backward compatibility).
     * @param k Desired number of clusters.
     * @return UUID of the created cluster.
     */
    public UUID createClusterNoOpt(ArrayList<ArrayList<Response>> responsesMatrix, int k) {
        return createCluster("nooptimize", ClusterStratType.RANDOM, k);
    }

    /**
     * @brief Creates and computes a non-optimized cluster with K-means++ initialization.
     * 
     * @param responsesMatrix Normalized responses matrix (unused, kept for backward compatibility).
     * @param k Desired number of clusters.
     * @return UUID of the created cluster.
     */
    public UUID createClusterNoOptPlusPlus(ArrayList<ArrayList<Response>> responsesMatrix, int k) {
        return createCluster("nooptimize", ClusterStratType.PLUS_PLUS, k);
    }

    /**
     * @brief Creates and computes a K-Means cluster with random initialization.
     * 
     * @param responsesMatrix Normalized responses matrix (unused, kept for backward compatibility).
     * @param k Desired number of clusters.
     * @return UUID of the created cluster.
     */
    public UUID createKMeans(ArrayList<ArrayList<Response>> responsesMatrix, int k) {
        return createCluster("k-means", ClusterStratType.RANDOM, k);
    }

    /**
     * @brief Creates and computes a K-Medoids cluster with random initialization.
     * 
     * @param responsesMatrix Normalized responses matrix (unused, kept for backward compatibility).
     * @param k Desired number of clusters.
     * @return UUID of the created cluster.
     */
    public UUID createKMedoids(ArrayList<ArrayList<Response>> responsesMatrix, int k) {
        return createCluster("k-medoids", ClusterStratType.RANDOM, k);
    }

    /**
     * @brief Creates and computes a K-Means cluster with K-means++ initialization.
     * 
     * Uses intelligent centroid seeding (K-means++) for potentially better convergence.
     * 
     * @param responsesMatrix Normalized responses matrix (unused, kept for backward compatibility).
     * @param k Desired number of clusters.
     * @return UUID of the created cluster.
     */
    public UUID createKMeansPlusPlus(ArrayList<ArrayList<Response>> responsesMatrix, int k) {
        return createCluster("k-means", ClusterStratType.PLUS_PLUS, k);
    }

    /**
     * @brief Creates and computes a K-Medoids cluster with K-medoids++ initialization.
     * 
     * Uses intelligent medoid seeding (K-means++ adapted for medoids) for potentially better convergence.
     * 
     * @param responsesMatrix Normalized responses matrix (unused, kept for backward compatibility).
     * @param k Desired number of clusters.
     * @return UUID of the created cluster.
     */
    public UUID createKMedoidsPlusPlus(ArrayList<ArrayList<Response>> responsesMatrix, int k) {
        return createCluster("k-medoids", ClusterStratType.PLUS_PLUS, k);
    }

    /**
     * @brief Computes the provided cluster and stores it.
     *
     * The cluster is expected to have normalized data. If computation succeeds,
     * the cluster is saved into the survey's cluster map.
     *
     * @param cl Cluster instance to compute and store.
     */
    public void calculateCluster(Cluster cl) {
        try {
            cl.calculate();
            clusters.put(cl.getId(), cl);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Returns the type code of a question.
     *
     * Codes:
     * -1 => Numerical
     *  0 => Free text
     *  N => Multiple choice with N options
     *
     * @param questionId Question UUID.
     * @return Type code of the question.
     * @throws AppExceptions.QuestionNotFoundException if the question does not exist.
     */
    public int getTypeQuestion(UUID questionId) throws AppExceptions.QuestionNotFoundException {
        Question question = questions.get(questionId);
        if (question == null) {
            throw new AppExceptions.QuestionNotFoundException(questionId);
        }
        return question.getTypeQuestion();
    }

    /**
     * @brief Returns the maximum number of simultaneous answers allowed.
     * @pre The indicated question is of type MultipleChoiceQuestion.
     * @param questionId Question UUID.
     * @return Maximum number of simultaneous answers.
     * @throws AppExceptions.QuestionNotFoundException if the question does not exist.
     */
    public int getMaxCorrectAnswers(UUID questionId) throws AppExceptions.QuestionNotFoundException {
        Question question = questions.get(questionId);
        if (question == null) {
            throw new AppExceptions.QuestionNotFoundException(questionId);
        }
        MultipleChoiceQuestion mcq = (MultipleChoiceQuestion) question;
        return mcq.getMaxCorrectAnswers();
    }

    /**
     * @brief Printable representation of the survey and optionally its responses.
     *
     * @param print_answers If {@code true}, includes the responses.
     * @return List of formatted lines suitable for terminal output.
     */
    public ArrayList<String> stringSurveyQuestionResponses(Boolean print_answers) {
        ArrayList<String> result = new ArrayList<>();

        // Header: title, creator, date
        result.add("===========================");
        result.add("Title: " + title);
        result.add("Creator: " + creator);
        result.add("Date: " + date.toString());
        result.add("===========================");

        // Questions and options
        int i = 1;
        for (Question question : questions.values()) {
            int type = question.getTypeQuestion();
            String sType = switch (type) {
                case -1 -> "Type: Numerical";
                case 0 -> "Type: FreeTextQuestion";
                default -> "Type: Multiple Choice";
            };
            result.add(i + ". " + question.getText() + " " + sType);
            if (question instanceof MultipleChoiceQuestion mcq) {
                int k = 1;
                for (String option : mcq.getOptions()) {
                    result.add("  Option " + k + ": " + option);
                    k++;
                }
            }
            result.add("===========================");
            if (print_answers) {
                result.add("Answers for the question");
                int j = 1;
                ArrayList<String> answers = question.getPrintableAnswers();
                for (String ans : answers) {
                    result.add(j + ". " + ans);
                    j++;
                }
            }
            i++;
            result.add("===========================");

        }
        return result;
    }

    /**
     * @brief Lists the UUIDs of clusters computed in this survey.
     * @return List of cluster UUIDs (empty if none).
     */
    public ArrayList<UUID> getClustersUUIDs() {
        if (clusters == null)
            return new ArrayList<>();
        return new ArrayList<>(clusters.keySet());
    }

    /**
     * @brief Returns the transposed responses matrix.
     *
     * Each row represents a responder and contains their answers to all
     * questions in the same order as getResponsesMatrix().
     *
     * @return Transposed matrix (responders × questions).
     */
    public ArrayList<ArrayList<Response>> getResponsesMatrixTransposed() {
        ArrayList<ArrayList<Response>> matrix = getResponsesMatrix();

        if (matrix.isEmpty()) {
            return new ArrayList<>();
        }

        int numQuestions = matrix.size();
        int numResponders = matrix.get(0).size();

        // Crear matriz transpuesta
        ArrayList<ArrayList<Response>> transposed = new ArrayList<>();

        for (int j = 0; j < numResponders; j++) {
            ArrayList<Response> responderAnswers = new ArrayList<>();
            for (int i = 0; i < numQuestions; i++) {
                responderAnswers.add(matrix.get(i).get(j));
            }
            transposed.add(responderAnswers);
        }

        return transposed;
    }

    /**
     * @brief Exports the survey to CSV format including question types and weights.
     *
     * Format:
     * - Row 1: question types (MC, NUM, TEXT).
     * - Row 2: prompts (for MC includes inline options and [max], all include weight).
     * - Rows 3+: data, with username as the first column.
     *
     * @return CSV-formatted string.
     */
    public String toCsv() {
        StringBuilder csv = new StringBuilder();
        ArrayList<Question> questionsList = new ArrayList<>(questions.values());
        
        // Row 1: Types
        csv.append(""); // First column
        for (Question question : questionsList) {
            csv.append(",");
            int type = question.getTypeQuestion();
            String typeStr;
            if (type == -1) {
                typeStr = "NUM";
            } else if (type == 0) {
                typeStr = "TEXT";
            } else {
                typeStr = "MC";
            }
            csv.append(typeStr);
        }
        csv.append("\n");
        
        // Row 2: Questions with options, max, and weights
        csv.append("");
        for (Question question : questionsList) {
            csv.append(",");
            String questionText = question.getText().replace(",", " ").replace("\"", "");
            
            if (question instanceof MultipleChoiceQuestion mcq) {
                // Format: QuestionText(Option1|Option2)[max]weight
                csv.append(questionText).append("(");
                ArrayList<String> options = mcq.getOptions();
                for (int j = 0; j < options.size(); j++) {
                    csv.append(options.get(j).replace("|", " "));
                    if (j < options.size() - 1) {
                        csv.append("|");
                    }
                }
                csv.append(")[").append(mcq.getMaxCorrectAnswers()).append("]");
                
                // Add weight
                Double weight = question.getPonderation();
                if (weight != null && weight != 1.0) {
                    csv.append("<").append(weight).append(">");
                }
            } else {
                // Format: QuestionText [weight]
                csv.append(questionText);
                
                // Add weight
                Double weight = question.getPonderation();
                if (weight != null && weight != 1.0) {
                    csv.append("<").append(weight).append(">");
                }
            }
        }
        csv.append("\n");
        
        // Rows 3+: Data
        ArrayList<ArrayList<Response>> transposed = getResponsesMatrixTransposed();
        for (ArrayList<Response> responder : transposed) {
            if (responder.isEmpty()) {
                continue;
            }
            String username = null;
            for (Response response : responder) {
                if (response != null) { username = response.getUsername(); break; }
            }
            if (username == null) username = "";
            csv.append(username);
            for (Response response : responder) {
                csv.append(",");
                String responseValue;
                try {
                    if (response == null) {
                        responseValue = "";
                    } else if (response instanceof TextResponse) {
                        responseValue = ((TextResponse) response).getText();
                    } else if (response instanceof NumericResponse) {
                        Double val = ((NumericResponse) response).getNum();
                        responseValue = val != null ? val.toString() : "";
                    } else {
                        responseValue = response.toString();
                    }
                    if (responseValue == null) {
                        responseValue = "";
                    }
                    responseValue = responseValue.replace(",", ";").replace("\"", "");
                } catch (NullPointerException e) {
                    responseValue = "";
                }
                csv.append(responseValue);
            }
            csv.append("\n");
        }
        return csv.toString();
    }

    /**
     * @brief Check if a user has answered at least one question in this survey.
     * @param username Username to check.
     * @return true if the user has answered at least one question, false otherwise.
     */
    public boolean hasUserAnswered(String username) {
        if (username == null) return false;
        
        for (Question question : questions.values()) {
            ArrayList<Response> responses = question.getResponses();
            for (Response r : responses) {
                if (username.equals(r.getUsername())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * @brief Add a pre-existing cluster to the survey.
     * @param clusterId UUID to use as the cluster's key in the map.
     * @param cluster Cluster instance to add.
     * @post The cluster is added to the survey's cluster map with the specified UUID.
     */
    public void addCluster(UUID clusterId, Cluster cluster) {
        this.clusters.put(clusterId, cluster);
    }
}

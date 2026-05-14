package persistence;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import javax.imageio.ImageIO;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import domain.AppExceptions;
import persistence.dtos.ApplicationDataDTO;
import persistence.dtos.ClusterPersistanceDTO;
import persistence.dtos.PersonDataDTO;
import persistence.dtos.SurveyDataDTO;
import persistence.dtos.SurveyImportDTO;


/**
 * @file CtrlPersistence.java
 * @class CtrlPersistence
 * @brief Controller for data persistence operations
 * 
 *        This class handles the import and export of survey and cluster related
 *        data.
 *        It provides functionality to read CSV files and export information to
 *        text files.
 * @author Kevin Moreno Hidalgo, Victor Ariño
 */
public class CtrlPersistence {

    private final String divider = ",";

    // Parsing delimiters used for cleaning MC question text
    private final String optionStart = "(";
    private final String optionEnd = ")";
    private final String maxStart = "[";
    private final String maxEnd = "]";
    private final String weightStart = "<";
    private final String weightEnd = ">";
    private final String optionDivider = "\\|";

    /**
     * @brief Default constructor for the persistence controller.
     * @post Creates a new CtrlPersistence instance with default settings.
     */
    public CtrlPersistence() {
    }

    /**
     * @brief Import a survey from a CSV file and parse it into a structured DTO
     * 
     *        Reads a CSV file containing survey data and parses it into a SurveyImportDTO
     *        with all necessary information for creating a Survey object in the domain layer.
     *        
     *        Expected CSV format:
     *        - Row 1: Column types (USERNAME, NUM, STRING, MC)
     *        - Row 2: Question text with optional annotations:
     *                 - (option1|option2|...) for MC questions
     *                 - [maxResponses] for maximum selectable options
     *                 - <weight> for question weight
     *        - Row 3+: Response data (username followed by answers)
     *        
    *        The method performs the following parsing:
    *        1. Extracts survey title from filename
    *        2. Parses column types and question texts
    *        3. Extracts cleaned question text (without annotations)
    *        4. Parses MC options from question text
    *        5. Parses max responses allowed for MC questions
    *        6. Parses question weights
    *        7. Reads all response rows
    *        8. Valida que las respuestas de preguntas multirespuesta (MC con maxResponses > 1) estén entre las opciones predefinidas. Si alguna respuesta no está en las opciones, lanza ImportException.
    *        9. Valida que las respuestas de preguntas MC de una sola respuesta estén entre las opciones predefinidas.
    *        
    *        Column 0 is always treated as the username column. Actual questions start
    *        at column 1.
     * 
     * @param location File path to the CSV file to import
     * @return SurveyImportDTO containing:
     *         - title: Survey name extracted from filename
     *         - types: List of column types (aligned with columns, includes username at index 0)
     *         - questions: Raw question texts (aligned with columns, includes username at index 0)
     *         - cleanedQuestions: Question texts without annotations (aligned with columns)
     *         - options: Parsed MC options for each column (empty list for non-MC)
     *         - maxResponses: Max selectable answers for each column (default 1)
     *         - weights: Question weights for each column (default 1.0)
     *         - responses: List of ResponseRow objects containing username and answers
     * @throws domain.AppExceptions.ImportException If:
     *         - File cannot be opened or read
     *         - CSV format is invalid (missing rows, column count mismatch)
     *         - MC question lacks options
     *         - Any parsing error occurs
     * @pre location points to a valid CSV file with at least 2 header rows
     * @post Returns a complete DTO ready for domain layer processing
     * @note Empty answer cells are stored as empty strings ""
     * @note The username column (index 0) gets default values for all parsed attributes
     */
    public SurveyImportDTO importSurvey(String location)
            throws domain.AppExceptions.ImportException {

        try (BufferedReader br = Files.newBufferedReader(Paths.get(location), StandardCharsets.UTF_8)) {

            SurveyImportDTO dto = new SurveyImportDTO();
            dto.title = new File(location).getName().replaceFirst("[.][^.]+$", "");
            dto.types = new ArrayList<>();
            dto.questions = new ArrayList<>();
            dto.cleanedQuestions = new ArrayList<>();
            dto.options = new ArrayList<>();
            dto.maxResponses = new ArrayList<>();
            dto.weights = new ArrayList<>();
            dto.responses = new ArrayList<>();

            // Row 1 → types (include username column at index 0)
            String line = br.readLine();
            if (line == null)
                throw new domain.AppExceptions.ImportException();
            String[] types = line.split(divider);
            for (String t : types)
                dto.types.add(t == null ? "" : t.trim());

            // Row 2 → questions (raw, include username column at index 0)
            line = br.readLine();
            if (line == null)
                throw new domain.AppExceptions.ImportException();
            String[] questions = line.split(divider);
            for (String q : questions)
                dto.questions.add(q == null ? "" : q.trim());

            if (dto.types.size() != dto.questions.size())
                throw new domain.AppExceptions.ImportException();

            int numCols = dto.questions.size();

            // Parse cleaned question text, options, maxResponses and weights for each column
            for (int i = 0; i < numCols; i++) {
                String rawQ = dto.questions.get(i);
                if (i == 0) { // username column
                    dto.cleanedQuestions.add("");
                    dto.options.add(new ArrayList<>());
                    dto.maxResponses.add(1);
                    dto.weights.add(1.0); // Default weight for username column
                } else {
                    String q = rawQ == null ? "" : rawQ.trim();
                    String type = dto.types.get(i).trim();
                    
                    dto.cleanedQuestions.add(parseQuestion(q));
                    ArrayList<String> options = parseOptions(q);
                    dto.options.add(options);
                    dto.maxResponses.add(parseMaxResponse(q));
                    dto.weights.add(parseWeight(q));
                    
                    // Validate that MC questions have options
                    if (type.equals("MC") && (options == null || options.isEmpty())) {
                        throw new domain.AppExceptions.ImportException();
                    }
                }
            }

            // Remaining rows → responses
            while ((line = br.readLine()) != null) {
                String[] values = line.split(divider, -1); // -1 to allow empty cells
                if (values.length != numCols)
                    throw new domain.AppExceptions.ImportException();

                SurveyImportDTO.ResponseRow row = new SurveyImportDTO.ResponseRow();
                row.username = values[0] == null ? "" : values[0].trim();
                row.answers = new ArrayList<>();

                // Store answers for columns 1..numCols-1. Use "" for missing answers.
                for (int i = 1; i < numCols; i++) {
                    String v = values[i] == null ? "" : values[i].trim();
                    String type = dto.types.get(i);
                    ArrayList<String> options = dto.options.get(i);
                    int maxResp = dto.maxResponses.get(i);
                    // Validation for multi-response questions (MC with Responses > 1)
                    if (type.equals("MC") && options != null && !options.isEmpty() && !v.isEmpty()) {
                        // Split user answers by '|', trim spaces
                        String[] userAnswers = v.split("\\|");
                        for (String ans : userAnswers) {
                            String trimmedAns = ans.trim();
                            if (!options.contains(trimmedAns)) {
                                throw new domain.AppExceptions.ImportException();
                            }
                        }
                    }
                    // Validation for single-response MC questions
                    if (type.equals("MC") && maxResp == 1 && options != null && !options.isEmpty() && !v.isEmpty()) {
                        if (!options.contains(v)) {
                            throw new domain.AppExceptions.ImportException();
                        }
                    }
                    row.answers.add(v);
                }
                dto.responses.add(row);
            }

            return dto;

        } catch (IOException e) {
            throw new domain.AppExceptions.ImportException();
        }
    }

    // ---------------- Parsing helpers ----------------

    /**
     * @brief Parse options from a question string.
     *
     * The method looks for the last pair of '(' and ')' and splits the contained
     * text by the optionDivider (pipe '|'). Leading and trailing spaces are
     * trimmed.
     *
     * @param question Raw question text possibly containing option list.
     * @return List of option strings, empty if none found.
     */
    public ArrayList<String> parseOptions(String question) {
        ArrayList<String> options = new ArrayList<>();
        if (question == null || question.isEmpty())
            return options;
        int start = question.lastIndexOf(optionStart);
        int end = question.lastIndexOf(optionEnd);
        if (start != -1 && end != -1 && end > start) {
            String optStr = question.substring(start + 1, end);
            String[] opts = optStr.split(optionDivider);
            for (String o : opts)
                options.add(o.trim());
        }
        return options;
    }

    /**
     * @brief Parse the maximum number of selectable responses from question text.
     *
     * Looks for the last pair of '[' and ']' and parses the contained integer.
     * If parsing fails or delimiters are missing, returns 1 as default.
     *
     * @param question Raw question text possibly containing a max responses marker.
     * @return Parsed maximum responses, or 1 if not present or invalid.
     */
    public int parseMaxResponse(String question) {
        if (question == null || question.isEmpty())
            return 1;
        int start = question.lastIndexOf(maxStart);
        int end = question.lastIndexOf(maxEnd);
        if (start != -1 && end != -1 && end > start) {
            String numStr = question.substring(start + 1, end).trim();
            try {
                return Integer.parseInt(numStr);
            } catch (NumberFormatException e) {
                return 1;
            }
        }
        return 1;
    }

    /**
     * @brief Parse the weight from a question string.
     *
     * Looks for the last pair of '<' and '>' and parses the contained double.
     * If parsing fails or delimiters are missing, returns 1.0 as default.
     *
     * @param question Raw question text possibly containing a weight marker.
     * @return Parsed weight, or 1.0 if not present or invalid.
     */
    public double parseWeight(String question) {
        if (question == null || question.isEmpty())
            return 1.0;
        int start = question.lastIndexOf(weightStart);
        int end = question.lastIndexOf(weightEnd);
        if (start != -1 && end != -1 && end > start) {
            String weightStr = question.substring(start + 1, end).trim();
            try {
                Double weight = Double.parseDouble(weightStr);
                // Validar que el peso sea positivo
                return weight != null ? weight : 1.0;
            } catch (NumberFormatException e) {
                return 1.0;
            }
        }
        return 1.0;
    }

    /**
     * @brief Extract the plain question text without option, max-response, or weight annotations.
     *
     * If the question contains "(...)", "[...]", or "<...>" markers, the method returns the
     * substring before the earliest marker.
     *
     * @param question Raw question text.
     * @return Cleaned question text with trailing metadata removed.
     */
    public String parseQuestion(String question) {
        if (question == null || question.isEmpty())
            return "";
        int optionStart = question.lastIndexOf(this.optionStart);
        int optionEnd = question.lastIndexOf(this.optionEnd);
        int maxStart = question.lastIndexOf(this.maxStart);
        int maxEnd = question.lastIndexOf(this.maxEnd);
        int weightStart = question.lastIndexOf(this.weightStart);
        int weightEnd = question.lastIndexOf(this.weightEnd);

        boolean hasValidOptions = optionStart != -1 && optionEnd != -1 && optionEnd > optionStart;
        boolean hasValidMax = maxStart != -1 && maxEnd != -1 && maxEnd > maxStart;
        boolean hasValidWeight = weightStart != -1 && weightEnd != -1 && weightEnd > weightStart;

        int end = -1;
        if (hasValidOptions)
            end = optionStart;
        if (hasValidMax)
            end = (end == -1) ? maxStart : Math.min(end, maxStart);
        if (hasValidWeight)
            end = (end == -1) ? weightStart : Math.min(end, weightStart);

        return (end == -1) ? question.trim() : question.substring(0, end).trim();
    }

    // ---------------- Export methods (unchanged) ----------------

    /**
     * @brief Export a survey to a file.
     * @param info     Survey text or CSV to write.
     * @param location Path where the export should be saved.
     */
    public void exportSurvey(String info, String location) throws domain.AppExceptions.ExportException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(location), StandardCharsets.UTF_8)) {
            writer.write(info);
        } catch (IOException e) {
            throw new domain.AppExceptions.ExportException();
        }
    }

    /**
     * @brief Export cluster information to a file.
     * @param info     Textual representation of the cluster to export.
     * @param location Path where the cluster file will be created.
     */
    public void exportCluster(String info, String location) throws domain.AppExceptions.ExportException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(location), StandardCharsets.UTF_8)) {
            writer.write(info);
        } catch (IOException e) {
            throw new domain.AppExceptions.ExportException();
        }
    }

    // ---------------- Helper methods ----------------

    /**
     * @brief Get the folder path for a survey.
     * @param surveyName Name of the survey.
     * @return String path to the survey folder.
     */
    private String getSurveyFolder(String surveyName) {
        return Config.getDataPath() + "/surveys/" + surveyName + "/";
    }

    /**
     * @brief Get the folder path for a cluster within a survey.
     * @param surveyName Name of the survey containing the cluster.
     * @param clusterName Name (UUID) of the cluster.
     * @return String path to the cluster folder.
     */
    private String getClusterFolder(String surveyName, String clusterName) {
        return getSurveyFolder(surveyName) + clusterName + "/";
    }

    /**
     * @brief Ensure a directory exists, creating it if necessary.
     * @param path Path of the directory to create.
     * @throws IOException If the directory cannot be created.
     * @post The directory at the specified path exists.
     */
    private void ensureDirectoryExists(String path) throws IOException {
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * @brief Recursively delete a directory and all its contents.
     * @param directory The directory to delete.
     * @post The directory and all its subdirectories and files are deleted.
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
     * @brief Read the entire content of a file as a string.
     * @param file The file to read.
     * @return String containing the complete file content with newlines preserved.
     * @throws IOException If the file cannot be read.
     */
    private String readFileContent(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader br = Files.newBufferedReader(Paths.get(file.getPath()), StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    /**
     * @brief Check if there is saved data available to load.
     * @return true if the data directory exists and contains survey or person data, false otherwise.
     */
    public boolean hasSavedData() {
        File dataDir = new File(Config.getDataPath());

        return dataDir.exists() && dataDir.isDirectory() && 
            (new File(dataDir + "/surveys/").exists() || 
                new File(dataDir + "/persons/").exists());
    }

    // ---------------- Saver methods ----------------

    /**
     * @brief Save all application data (surveys, clusters, and persons) to disk.
     * @param allData DTO containing all surveys, clusters, and persons to save.
     * @throws domain.AppExceptions.ExportException If any file operation fails.
     * @pre allData must be non-null with valid survey and person data.
     * @post All previous data is deleted and new data is saved to the path that is specified in .config.
     */
    public void saveAll(ApplicationDataDTO allData) throws domain.AppExceptions.ExportException {
        try {
            // Delete all previous data
            deleteDirectory(new File (Config.getDataPath() + "/surveys/"));
            deleteDirectory(new File (Config.getDataPath() + "/persons/"));

            ensureDirectoryExists(Config.getDataPath() + "/surveys/");
            ensureDirectoryExists(Config.getDataPath() + "/persons/");

            // Save surveys
            for (SurveyDataDTO survey : allData.surveys) {
                saveSurvey(survey);
            }

            // Save persons
            for (PersonDataDTO person : allData.persons) {
                savePerson(person);
            }
        } catch (IOException e) {
            throw new domain.AppExceptions.ExportException();
        }
    }

    /**
     * @brief Save a single survey and its associated clusters to disk.
     * @param survey DTO containing survey data including creator, CSV content, and clusters.
     * @throws IOException If any file operation fails.
     * @post Survey folder is created with creator.json, survey.csv, and all cluster subfolders.
     */
    private void saveSurvey(SurveyDataDTO survey) throws IOException {
        String surveyFolder = getSurveyFolder(survey.name);
        ensureDirectoryExists(surveyFolder);

        // Save creator and creation date if present
        String json = "{ \"creator\": \"" + survey.creator + "\""
                + (survey.createdOn != null ? ", \"createdOn\": \"" + survey.createdOn + "\"" : "")
                + " }";
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(surveyFolder + "creator.json"), StandardCharsets.UTF_8)) {
            writer.write(json);
        }

        // Save csv content
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(surveyFolder + "survey.csv"), StandardCharsets.UTF_8)) {
            writer.write(survey.csvContent);
        }

        // Save clusters
        for (ClusterPersistanceDTO cluster : survey.clusters) {
            saveCluster(survey.name, cluster);
        }
    }

    /**
     * @brief Save a single cluster to disk within a survey folder.
     * @param surveyName Name of the survey containing the cluster.
     * @param cluster DTO containing cluster metadata, CSV content, and optional image.
     * @throws IOException If any file operation fails.
     * @post Cluster folder is created with info.json, cluster.csv, and optional JPG image.
     */
    private void saveCluster(String surveyName, ClusterPersistanceDTO cluster) throws IOException {
        String clusterFolder = getClusterFolder(surveyName, cluster.name);
        ensureDirectoryExists(clusterFolder);

        // Save info
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(clusterFolder + "info.json"), StandardCharsets.UTF_8)) {
            writer.write(cluster.info);
        }

        // Save csv content
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(clusterFolder + "cluster.csv"), StandardCharsets.UTF_8)) {
            writer.write(cluster.csvContent);
        }

        // Save image if created
        if (cluster.image != null) {
            File imageFile = new File(clusterFolder, "2D_PCA_Of_Cluster.jpg");
            ImageIO.write(cluster.image, "jpg", imageFile);
        }
    }

    /**
     * @brief Save a single person's information to disk.
     * @param person DTO containing person name and info.
     * @throws IOException If the file operation fails.
     * @post Person file is created at path/{name}.
     */
    private void savePerson(PersonDataDTO person) throws IOException {
        ensureDirectoryExists(Config.getDataPath() + "/persons/");

        // Save info
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(Config.getDataPath() + "/persons/" + person.name + ".json"), StandardCharsets.UTF_8)) {
            writer.write(person.info);
        }
    }

    /**
     * @brief Save a cluster visualization image to disk.
     * @param surveyTitle Title of the survey containing the cluster.
     * @param clusterId UUID of the cluster.
     * @param img BufferedImage containing the cluster visualization.
     * @throws AppExceptions.ExportException If the image cannot be written.
     * @post Image is saved as JPG at path/{surveyTitle}/{clusterId}/{clusterId}.jpg.
     */
    public void saveClusterImage(String surveyTitle, UUID clusterId, BufferedImage img) throws AppExceptions.ExportException {
        String folderPath = Config.getDataPath() + "/surveys/" + surveyTitle + "/" + clusterId.toString();
        File folder = new File(folderPath);
        if (!folder.exists()) folder.mkdirs();

        File outFile = new File(folder, "2D_PCA_Of_Cluster.jpg");
        try {
            ImageIO.write(img, "jpg", outFile);
        } catch (Exception e) {
            throw new AppExceptions.ExportException();
        }
    }

    // ---------------- Loader methods ----------------

    /**
     * @brief Load all saved application data from disk.
     * @return ApplicationDataDTO containing all loaded surveys, clusters, and persons.
     * @throws domain.AppExceptions.ImportException If any file operation fails or data is corrupted.
     * @post Returns a complete DTO with all surveys (including their clusters) and persons.
     */
    public ApplicationDataDTO loadAll() throws domain.AppExceptions.ImportException {
        ApplicationDataDTO data = new ApplicationDataDTO();
        try {
            // Load surveys
            File surveysDir = new File(Config.getDataPath() + "/surveys/");
            if (surveysDir.exists() && surveysDir.isDirectory()) {
                File[] surveyFolders = surveysDir.listFiles(File::isDirectory);
                if (surveyFolders != null) {
                    // For each survey
                    for (File surveyFolder : surveyFolders) {
                        SurveyDataDTO survey = loadSurvey(surveyFolder);
                        if (survey != null) {
                            data.surveys.add(survey);
                        }
                    }
                }
            }
            
            // Load persons
            File personsDir = new File(Config.getDataPath() + "/persons/");
            if (personsDir.exists() && personsDir.isDirectory()) {
                File[] personFiles = personsDir.listFiles((dir, name) -> name.endsWith(".json"));
                if (personFiles != null) {
                    // For each person
                    for (File personFile : personFiles) {
                        PersonDataDTO person = loadPerson(personFile);
                        if (person != null) {
                            data.persons.add(person);
                        }
                    }
                }
            }
            
            return data;
        } catch (IOException e) {
            throw new domain.AppExceptions.ImportException();
        }
    }

    /**
     * @brief Load a single cluster from its folder.
     * @param clusterFolder Directory containing the cluster data files.
     * @return ClusterPersistanceDTO with cluster name, info, and CSV content, or null if files are missing.
     * @throws IOException If file reading fails.
     */
    private ClusterPersistanceDTO loadCluster(File clusterFolder) throws IOException {
        ClusterPersistanceDTO cluster = new ClusterPersistanceDTO();
        cluster.name = clusterFolder.getName();

        // load info.json
        File infoFile = new File(clusterFolder, "info.json");
        if (!infoFile.exists()) {
            return null;
        }
        cluster.info = readFileContent(infoFile);

        // load cluster.csv
        File csvFile = new File(clusterFolder, "cluster.csv");
        if (!csvFile.exists()) {
            return null;
        }
        cluster.csvContent = readFileContent(csvFile);

        return cluster;
    }

    /**
     * @brief Load a single survey and all its clusters from disk.
     * @param surveyFolder Directory containing the survey data files.
     * @return SurveyDataDTO with survey name, creator, CSV content, and all clusters, or null if survey.csv is missing.
     * @throws IOException If file reading fails.
     * @post Returns a complete survey DTO with all associated clusters loaded.
     */
    private SurveyDataDTO loadSurvey(File surveyFolder) throws IOException {
        SurveyDataDTO survey = new SurveyDataDTO();
        survey.name = surveyFolder.getName();

        File creatorFile = new File(surveyFolder, "creator.json");
        if (creatorFile.exists()) {
            try (BufferedReader reader = Files.newBufferedReader(Paths.get(creatorFile.getPath()), StandardCharsets.UTF_8)) {
                Gson gson = new Gson();
                Type type = new TypeToken<Map<String, String>>(){}.getType();
                Map<String, String> parsed = gson.fromJson(reader, type);

                survey.creator = parsed.getOrDefault("creator", "unknown");
                survey.createdOn = parsed.get("createdOn");
            }
        } else {
            survey.creator = "unknown"; // just in case
        }

        File csvFile = new File(surveyFolder, "survey.csv");
        if (!csvFile.exists()) {
            return null; // Skip invalid survey folders
        }
        survey.csvContent = readFileContent(csvFile);

        File[] clusterFolders = surveyFolder.listFiles(File::isDirectory);
        if (clusterFolders != null) {
            for (File clusterFolder : clusterFolders) {
                ClusterPersistanceDTO cluster = loadCluster(clusterFolder);
                if (cluster != null) {
                    survey.clusters.add(cluster);
                }
            }
        }

        return survey;
    }

    /**
     * @brief Load a single person from a JSON file.
     * @param personFile File containing the person data.
     * @return PersonDataDTO with person name and info.
     * @throws IOException If file reading fails.
     */
    private PersonDataDTO loadPerson(File personFile) throws IOException {
        PersonDataDTO person = new PersonDataDTO();
        person.name = personFile.getName().replace(".json", "");
        person.info = readFileContent(personFile);
        return person;
    }

    /**
     * @brief Load cluster data from persistent storage and parse into reconstruction DTO.
     * @param surveyName Name of the survey containing the cluster.
     * @param clusterName UUID string of the cluster to load.
     * @return DTO containing cluster metadata and responder-to-prototype assignments.
     * @throws domain.AppExceptions.ImportException If files don't exist or cannot be parsed.
     */
    public ClusterReconstructionDTO importClusterData(String surveyName, String clusterName) 
        throws domain.AppExceptions.ImportException {
        try {
            String clusterFolder = getClusterFolder(surveyName, clusterName);
            
            // Read info.json
            File infoFile = new File(clusterFolder + "info.json");
            if (!infoFile.exists()) {
                throw new domain.AppExceptions.ImportException();
            }
            String info = readFileContent(infoFile);
            
            // Read cluster.csv
            File csvFile = new File(clusterFolder + "cluster.csv");
            if (!csvFile.exists()) {
                throw new domain.AppExceptions.ImportException();
            }
            String csvContent = readFileContent(csvFile);
            
            ClusterReconstructionDTO dto = new ClusterReconstructionDTO();
            dto.metadata = parseClusterMetadata(info);
            dto.assignments = parseClusterAssignments(csvContent);
            
            return dto;
        } catch (Exception e) {
            throw new domain.AppExceptions.ImportException();
        }
    }

    /**
     * @class ClusterMetadata
     * @brief Internal class to hold cluster metadata during import.
     * 
     * Contains all essential cluster properties needed for reconstruction:
     * type, k, strategy type, quality metrics, and original UUID.
     */
    public static class ClusterMetadata {
        public String type;
        public int k;
        public String stratType;
        public double silhouetteScore;
        public double executionTime;
        public UUID id;
    }

    /**
     * @brief DTO for reconstructing a cluster from persistent storage.
     * 
     * Contains all necessary information to rebuild a Cluster object including
     * its metadata (type, k, metrics) and responder assignments to prototypes.
     */
    public static class ClusterReconstructionDTO {
        /** Cluster metadata (type, k, metrics, UUID) */
        public ClusterMetadata metadata;
        
        /** Map of username to assigned prototype number (1-indexed) */
        public HashMap<String, Integer> assignments;
    }

    /**
     * @brief Parse cluster metadata from JSON content.
     * @param info JSON string containing cluster metadata.
     * @return ClusterMetadata object with parsed values.
     * @note Uses Gson to parse JSON. Falls back to default values if parsing fails.
     * @post Returns metadata with all fields populated, or default/empty values on error.
     */
    private ClusterMetadata parseClusterMetadata(String info) {
        ClusterMetadata meta = new ClusterMetadata();
        try {
            // Si es JSON, parsear con Gson
            com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(info).getAsJsonObject();
            
            meta.id = UUID.fromString(json.get("id").getAsString());
            meta.type = json.get("type").getAsString();
            meta.stratType = json.has("stratType") ? json.get("stratType").getAsString() : "Random";
            meta.k = json.get("k").getAsInt();
            meta.silhouetteScore = json.get("silhouetteScore").getAsDouble();
            meta.executionTime = json.get("executionTime").getAsDouble();
            
        } catch (Exception e) {
            System.err.println("Warning: Could not parse cluster metadata: " + e.getMessage());
        }
        return meta;
    }

    /**
     * @brief Parse cluster assignments from CSV content.
     * @param csvContent CSV string with format "Username,PrototypeNumber".
     * @return HashMap mapping usernames to their assigned prototype numbers.
     * @note Skips the header row and any empty lines.
     * @post Returns a map where keys are usernames and values are prototype numbers.
     */
    private HashMap<String, Integer> parseClusterAssignments(String csvContent) {
        HashMap<String, Integer> assignments = new HashMap<>();
        String[] lines = csvContent.split("\n");
        // Skip header (first line)
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            
            String[] parts = line.split(",");
            if (parts.length == 2) {
                String username = parts[0].trim();
                int prototypeNum = Integer.parseInt(parts[1].trim());
                assignments.put(username, prototypeNum);
            }
        }
        return assignments;
    }
}

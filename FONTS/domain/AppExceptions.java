package domain;

import java.util.UUID;

/**
 * @file AppExceptions.java
 * @class AppExceptions
 * @brief Centralizes all the custom exceptions of the project and their
 *        corresponding error messages.
 * @author Kevin Moreno
 */
public class AppExceptions {
    // Predefined messages
    public static final String FILE_NOT_FOUND = "The file could not be found.";
    public static final String INVALID_NUMERIC_RESPONSE = "Invalid numerical response.";
    public static final String INVALID_TEXT_RESPONSE = "Invalid textual response.";
    public static final String DIVISION_BY_ZERO = "Division by zero";
    public static final String GENERIC_ERROR = "Generic error";
    public static final String TYPE_ERROR = "Type is incorrect";
    public static final String MOD_PERMISSION = "You do not have modification permission";
    public static final String SURVEY_NOT_FOUND = "Survey was not found";
    public static final String EMPTY_CLUSTER = "The input cluster is empty";
    public static final String SURVEY_NOT_SELECTED = "No survey selected";
    public static final String QUESTION_NOT_FOUND = "Question was not found";
    public static final String QUESTION_TYPE_UNSUPPORTED = "Question type is unsupported";
    public static final String ANSWER_REQUIRED = "Answer is required";
    public static final String PERSON_EXCEPTION = "Person does not exist or is null";
    public static final String IMPORT_EXCEPTION = "Import";
    public static final String EXPORT_EXCEPTION = "Export";
    public static final String INVALID_K = "Invalid k to calculate cluster";
    public static final String INVALID_METHOD = "Invalid method to calculate cluster";
    public static final String EMPTY_RESPONDERS = "The responders are empty";
    public static final String EMPTY_PROTOTYPES = "Prototypes can't be null";
    public static final String EMPTY_RESPONSES = "Responses can't be empty";
    public static final String INVALID_K_RANGE = "Invalid k parameter";
    public static final String NULL_RESPONSES = "Responses shouldn't be null";
    public static final String SURVEY_EXCEPTION = "Survey has an incorrect format";
    public static final String ABSTRACT_CLUSTER_INSTANTIATION = "Cannot instantiate abstract Cluster directly. Use a concrete subclass builder";
    public static final String RESPONSE_TYPE_MISMATCH = "Response type mismatch in question";
    public static final String UNKNOWN_ALGORITHM = "Unknown clustering algorithm";

    /**
     * @class AppException
     * @brief Base class for all custom exceptions in the project.
     */
    public static class AppException extends Exception {
        /**
         * @brief Constructs a new AppException with a specific message.
         * @param message The explanatory message of the exception.
         */
        public AppException(String message) {
            super(message);
        }
    }

    /**
     * @class FileReadException
     * @brief Exception thrown when a file cannot be read or found.
     */
    public static class FileReadException extends AppException {
        /**
         * @brief Constructs a FileReadException with the default message.
         */
        public FileReadException() {
            super(FILE_NOT_FOUND);
        }
    }

    /**
     * @class NumericResponseException
     * @brief Exception thrown when a numeric response is invalid.
     */
    public static class NumericResponseException extends AppException {
        /**
         * @brief Constructs a NumericResponseException with the default message.
         */
        public NumericResponseException() {
            super(INVALID_NUMERIC_RESPONSE);
        }
    }

    /**
     * @class TextResponseException
     * @brief Exception thrown when a text response is invalid.
     */
    public static class TextResponseException extends AppException {
        /**
         * @brief Constructs a TextResponseException with the default message.
         */
        public TextResponseException() {
            super(INVALID_TEXT_RESPONSE);
        }
    }

    /**
     * @class ArithmeticAppException
     * @brief Exception thrown when an arithmetic error occurs, such as division by
     *        zero.
     */
    public static class ArithmeticAppException extends AppException {
        /**
         * @brief Constructs an ArithmeticAppException with the default message.
         */
        public ArithmeticAppException() {
            super(DIVISION_BY_ZERO);
        }
    }

    /**
     * @class TypeException
     * @brief Exception thrown when a type mismatch or incorrect type is detected.
     */
    public static class TypeException extends AppException {
        /**
         * @brief Constructs a TypeException with a generic type error message.
         * @post Creates exception with message "Type is incorrect".
         */
        public TypeException() {
            super(TYPE_ERROR);
        }

        /**
         * @brief Constructs a TypeException with a specific type name in the message.
         * @param name The name of the type that caused the error.
         * @post Creates exception with message "Type of {name} is incorrect".
         */
        public TypeException(String name) {
            super("Type of " + name + " is incorrect");
        }
    }

    /**
     * @class ModException
     * @brief Exception thrown when modification permissions are violated.
     */
    public static class ModException extends AppException {
        /**
         * @brief Constructs a ModException with the default message.
         * @post Creates exception with message TYPE_ERROR.
         */
        public ModException() {
            super(MOD_PERMISSION);
        }
    }

    /**
     * @class SurveyException
     * @brief Exception thrown when a survey cannot be found or accessed.
     */
    public static class SurveyException extends AppException {
        /**
         * @brief Constructs a SurveyException with a generic message.
         * @post Creates exception with message SURVEY_NOT_FOUND.
         */
        public SurveyException() {
            super(SURVEY_NOT_FOUND);
        }

        /**
         * @brief Constructs a SurveyException with a specific survey ID.
         * @param name The name of the survey that was not found.
         * @post Creates exception with message "Survey {id} was not found".
         */
        public SurveyException(String name) {
            super("Survey " + name + " was not found");
        }
    }

    /**
     * @class ClusterException
     * @brief Exception thrown when cluster operations fail due to empty input.
     */
    public static class ClusterException extends AppException {
        /**
         * @brief Constructs a ClusterException with the default message.
         * @post Creates exception with message EMPTY_CLUSTER.
         */
        public ClusterException() {
            super(EMPTY_CLUSTER);
        }
    }

    /**
     * @class SurveySelectionException
     * @brief Exception thrown when no survey has been selected for an operation.
     */
    public static class SurveySelectionException extends AppException {
        /**
         * @brief Constructs a SurveySelectionException with the default message.
         * @post Creates exception with message SURVEY_NOT_SELECTED.
         */
        public SurveySelectionException() {
            super(SURVEY_NOT_SELECTED);
        }
    }

    /**
     * @class QuestionException
     * @brief Base exception for all question-related errors.
     */
    public static class QuestionException extends AppException {
        /**
         * @brief Constructs a QuestionException with a custom message.
         * @param message The specific error message describing the question error.
         * @post Creates exception with the provided message.
         */
        public QuestionException(String message) {
            super(message);
        }
    }

    /**
     * @class QuestionNotFoundException
     * @brief Exception thrown when a requested question cannot be found.
     */
    public static class QuestionNotFoundException extends QuestionException {
        /**
         * @brief Constructs a QuestionNotFoundException with a generic message.
         * @post Creates exception with message QUESTION_NOT_FOUND.
         */
        public QuestionNotFoundException() {
            super(QUESTION_NOT_FOUND);
        }

        /**
         * @brief Constructs a QuestionNotFoundException with a specific question ID.
         * @param questionId The UUID of the question that was not found.
         * @post Creates exception with message "Question {questionId} was not found".
         */
        public QuestionNotFoundException(UUID questionId) {
            super("Question " + questionId + " was not found");
        }
    }

    /**
     * @class QuestionTypeUnsupportedException
     * @brief Exception thrown when an unsupported question type is encountered.
     */
    public static class QuestionTypeUnsupportedException extends QuestionException {
        /**
         * @brief Constructs a QuestionTypeUnsupportedException with a generic message.
         * @post Creates exception with message QUESTION_TYPE_UNSUPPORTED.
         */
        public QuestionTypeUnsupportedException() {
            super(QUESTION_TYPE_UNSUPPORTED);
        }

        /**
         * @brief Constructs a QuestionTypeUnsupportedException with a specific type.
         * @param questionType The name of the unsupported question type.
         * @post Creates exception with message "{questionType}:
         *       {QUESTION_TYPE_UNSUPPORTED}".
         */
        public QuestionTypeUnsupportedException(String questionType) {
            super(questionType + ": " + QUESTION_TYPE_UNSUPPORTED);
        }
    }

    /**
     * @class AnswerRequiredException
     * @brief Exception thrown when a required answer is missing.
     */
    public static class AnswerRequiredException extends QuestionException {
        /**
         * @brief Constructs an AnswerRequiredException with the default message.
         * @post Creates exception with message ANSWER_REQUIRED.
         */
        public AnswerRequiredException() {
            super(ANSWER_REQUIRED);
        }
    }

    /**
     * @class PersonException
     * @brief Exception thrown when person-related operations fail.
     */
    public static class PersonException extends AppException {
        /**
         * @brief Constructs a PersonException with the default message.
         * @post Creates exception with message ANSWER_REQUIRED.
         */
        public PersonException() {
            super(PERSON_EXCEPTION);
        }
    }

    /**
     * @class ClusterNotFound
     * @brief Exception thrown when a requested cluster cannot be found.
     */
    public static class ClusterNotFound extends AppException {
        /**
         * @brief Constructs a ClusterNotFound exception with a specific cluster ID.
         * @param id The UUID of the cluster that was not found.
         * @post Creates exception with message "The cluster {id} does not exist".
         */
        public ClusterNotFound(UUID id) {
            super("The cluster " + id + " does not exist");
        }
    }

    /**
     * @class SurveyAlreadyExistsException
     * @brief Exception thrown when a survey already exists 
     */
    public static class SurveyAlreadyExistsException extends AppException {
        /**
         * @brief Constructs a SurveyAlreadyExistsException for a duplicate survey.
         * @param name The survey name that already exists.
         */
        public SurveyAlreadyExistsException(String name) {
            super("Survey '" + name + "' already exists");
        }
    }

    /**
     * @class ImportException
     * @brief Exception thrown when data import operations fail.
     */
    public static class ImportException extends AppException {
        /**
         * @brief Constructs an ImportException with the default message.
         * @post Creates exception with message IMPORT_EXCEPTION.
         */
        public ImportException() {
            super(IMPORT_EXCEPTION);
        }
    }

    /**
     * @class ExportException
     * @brief Exception thrown when data export operations fail.
     */
    public static class ExportException extends AppException {
        /**
         * @brief Constructs an ExportException with the default message.
         * @post Creates exception with message EXPORT_EXCEPTION.
         */
        public ExportException() {
            super(EXPORT_EXCEPTION);
        }
    }

    /**
     * @class KException
     * @brief Exception thrown when an invalid k value is provided for clustering.
     */
    public static class KException extends AppException {
        /**
         * @brief Constructs a KException with the default message.
         * @post Creates exception with message INVALID_K.
         */
        public KException() {
            super(INVALID_K);
        }
    }

    /**
     * @class InvalidMethod
     * @brief Exception thrown when an invalid clustering method is specified.
     */
    public static class InvalidMethod extends AppException {
        public InvalidMethod() {
            super(INVALID_METHOD);
        }
        
        public InvalidMethod(String algorithm) {
            super(UNKNOWN_ALGORITHM + ": " + algorithm);
        }
    }

    /**
     * @class RuntimeAppException
     * @brief Base class for all unchecked custom exceptions in the project.
     */
    public static class RuntimeAppException extends RuntimeException {
        /**
         * @brief Constructs a new RuntimeAppException with a specific message.
         * @param message The explanatory message of the exception.
         */
        public RuntimeAppException(String message) {
            super(message);
        }
    }

    /**
     * @class TypeRuntimeException
     * @brief Unchecked exception thrown when a type mismatch or incorrect type is detected.
     */
    public static class TypeRuntimeException extends RuntimeAppException {
        /**
         * @brief Constructs a TypeRuntimeException with a generic type error message.
         * @post Creates exception with message "Type is incorrect".
         */
        public TypeRuntimeException() {
            super(TYPE_ERROR);
        }

        /**
         * @brief Constructs a TypeRuntimeException with a specific type name in the message.
         * @param name The name of the type that caused the error.
         * @post Creates exception with message "Type of {name} is incorrect".
         */
        public TypeRuntimeException(String name) {
            super("Type of " + name + " is incorrect");
        }
    }

    /**
     * @class InvalidParameterAppException
     * @brief Exception thrown when an invalid parameter is provided.
     */
    public static class InvalidParameterAppException extends RuntimeAppException {
        /**
         * @brief Constructs an InvalidParameterAppException with a specific message.
         * @param message The explanatory message of the exception.
         */
        public InvalidParameterAppException(String message) {
            super(message);
        }
    }

    /**
     * @class EmptyRespondersException
     * @brief Exception thrown when responders list is empty.
     */
    public static class EmptyRespondersException extends InvalidParameterAppException {
        /**
         * @brief Constructs an EmptyRespondersException with the default message.
         */
        public EmptyRespondersException() {
            super(EMPTY_RESPONDERS);
        }
    }

    /**
     * @class EmptyPrototypesException
     * @brief Exception thrown when prototypes list is empty or null.
     */
    public static class EmptyPrototypesException extends InvalidParameterAppException {
        /**
         * @brief Constructs an EmptyPrototypesException with the default message.
         */
        public EmptyPrototypesException() {
            super(EMPTY_PROTOTYPES);
        }
    }

    /**
     * @class EmptyResponsesException
     * @brief Exception thrown when responses list is empty.
     */
    public static class EmptyResponsesException extends InvalidParameterAppException {
        /**
         * @brief Constructs an EmptyResponsesException with the default message.
         */
        public EmptyResponsesException() {
            super(EMPTY_RESPONSES);
        }
    }

    /**
     * @class InvalidKRangeException
     * @brief Exception thrown when k parameter is out of valid range.
     */
    public static class InvalidKRangeException extends InvalidParameterAppException {
        /**
         * @brief Constructs an InvalidKRangeException with specific k value and range.
         * @param k The invalid k value provided.
         * @param min Minimum valid value.
         * @param max Maximum valid value.
         */
        public InvalidKRangeException(int k, int min, int max) {
            super(INVALID_K_RANGE + ", parameter value: " + k + ", valid range: [" + min + "-" + max + "]");
        }
    }

    /**
     * @class InvalidSurveyException
     * @brief Exception thrown when k parameter is out of valid range.
     */
    public static class InvalidSurveyException extends InvalidParameterAppException {
        /**
         * @brief Constructs an InvalidKRangeException.
         */
        public InvalidSurveyException() {
            super(SURVEY_EXCEPTION);
        }
    }

    /**
     * @class NullResponsesException
     * @brief Exception thrown when responses parameter is null.
     */
    public static class NullResponsesException extends InvalidParameterAppException {
        /**
         * @brief Constructs a NullResponsesException with the default message.
         */
        public NullResponsesException() {
            super(NULL_RESPONSES);
        }
    }

    /**
     * @class AbstractClusterInstantiationException
     * @brief Exception thrown when trying to instantiate abstract Cluster directly.
     */
    public static class AbstractClusterInstantiationException extends UnsupportedOperationException {
        /**
         * @brief Constructs an AbstractClusterInstantiationException with the default message.
         */
        public AbstractClusterInstantiationException() {
            super(ABSTRACT_CLUSTER_INSTANTIATION + " (e.g., KMeans.Builder).");
        }
    }

    /**
     * @class ResponseTypeMismatchException
     * @brief Exception thrown when responses have mismatched types for the same question.
     */
    public static class ResponseTypeMismatchException extends InvalidParameterAppException {
        /**
         * @brief Constructs a ResponseTypeMismatchException with question details.
         * @param questionIndex Index of the question with type mismatch.
         * @param expectedType Expected response type.
         * @param foundType Found response type.
         * @param responderIndex Index of the responder with wrong type.
         */
        public ResponseTypeMismatchException(int questionIndex, String expectedType, String foundType, int responderIndex) {
            super(RESPONSE_TYPE_MISMATCH + " " + questionIndex + ": Expected " + expectedType + 
                  " but found " + foundType + " for responder " + responderIndex);
        }
    }
    /**
     * @class InvalidAlgorithm
     * @brief Exception thrown when an invalid clustering algorithm is specified.
     */
    public static class InvalidAlgorithm extends InvalidParameterAppException {
        /**
         * @brief Constructs an InvalidAlgorithm with the default message.
         */
        public InvalidAlgorithm() {
            super(UNKNOWN_ALGORITHM);
        }
        
        /**
         * @brief Constructs an InvalidAlgorithm with a specific algorithm name.
         * @param algorithm The name of the invalid algorithm.
         */
        public InvalidAlgorithm(String algorithm) {
            super(UNKNOWN_ALGORITHM + ": " + algorithm);
        }
    }
}
package stubs;

import domain.Question;

/**
 * @class QuestionStub
 * @brief Stub implementation of Question for testing purposes.
 */
public class QuestionStub extends Question {
    
    private int questionType;

    public QuestionStub(String text, Double weight, int questionType) {
        super(text, weight);
        this.questionType = questionType;
    }
    
    public QuestionStub(String text, int questionType) {
        this(text, null, questionType);
    }

    @Override
    public int getTypeQuestion() {
        return questionType;
    }
    
    // Método auxiliar para testing
    public int getStubQuestionType() {
        return questionType;
    }
    
    // Método auxiliar para acceder a respuestas directamente
    public int getResponseCount() {
        return responses.size();
    }
    
    // Método auxiliar para verificar dirtybit
    public boolean isDirtyBitSet() {
        // Necesitamos acceder al dirtybit que es privado en Question
        // En su lugar, probaremos a través del comportamiento observable
        return true; // Esto es solo para compilación
    }
}
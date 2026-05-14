package presentation.dtos;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Simple DTO for question data in the presentation layer.
 */
public class QuestionPresentationDTO {
    private UUID id;
    private String text;
    /**
     * typeCode == -1 => numeric, 0 => text, >0 => multi-option
     */
    private int typeCode;
    private double weight;
    private ArrayList<String> options = new ArrayList<>();
    private int maxSelections;
    private ArrayList<String> answers = new ArrayList<>();

    public QuestionPresentationDTO() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(int typeCode) {
        this.typeCode = typeCode;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public ArrayList<String> getOptions() {
        return new ArrayList<>(options);
    }

    public void setOptions(ArrayList<String> options) {
        this.options = options != null ? new ArrayList<>(options) : new ArrayList<>();
    }

    public int getMaxSelections() {
        return maxSelections;
    }

    public void setMaxSelections(int maxSelections) {
        this.maxSelections = maxSelections;
    }

    public ArrayList<String> getAnswers() {
        return new ArrayList<>(answers);
    }

    public void setAnswers(ArrayList<String> answers) {
        this.answers = answers != null ? new ArrayList<>(answers) : new ArrayList<>();
    }
}

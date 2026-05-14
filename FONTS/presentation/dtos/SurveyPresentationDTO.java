package presentation.dtos;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Simple DTO for survey data in the presentation layer.
 */
public class SurveyPresentationDTO {
    private String title;
    private String creator;
    private LocalDateTime createdOn;
    private ArrayList<QuestionPresentationDTO> questions = new ArrayList<>();
    private ArrayList<ClusterPresentationDTO> clusters = new ArrayList<>();

    public SurveyPresentationDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public LocalDateTime getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(LocalDateTime createdOn) {
        this.createdOn = createdOn;
    }

    public ArrayList<QuestionPresentationDTO> getQuestions() {
        return new ArrayList<>(questions);
    }

    public void setQuestions(ArrayList<QuestionPresentationDTO> questions) {
        this.questions = questions != null ? new ArrayList<>(questions) : new ArrayList<>();
    }

    public ArrayList<ClusterPresentationDTO> getClusters() {
        return new ArrayList<>(clusters);
    }

    public void setClusters(ArrayList<ClusterPresentationDTO> clusters) {
        this.clusters = clusters != null ? new ArrayList<>(clusters) : new ArrayList<>();
    }

    public int questionCount() {
        return questions.size();
    }
}

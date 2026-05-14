package domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @file Person.java
 * @class Person
 * @brief Represents a user who can answer or create surveys in our project.
 * 
 *        This class contains a unique username for each person, which is
 *        guaranteed by the
 *        controller CtrlPerson and the list.
 * 
 * @author Alex Llamas, Kevin Moreno
 */
public class Person {
    /**
     * @brief Unique username associated with the person
     */
    private String username;

    /**
     * @brief Timestamp of the person's last login to the system
     */
    private LocalDateTime lastLogin;

    /**
     * @brief Counter of surveys created by this person
     */
    private int surveysCreated;

    /**
     * @brief Counter of surveys answered by this person
     */
    private int surveysAnswered;

    /**
     * @brief Boolean indicating whether this person has administrator privileges
     */
    private boolean isAdmin;

    /**
     * @brief Function that creates a new Person
     * @post Creates a new Person with the specified username
     * @param username Is the username of the Person. It cannot be null or empty
     * @throws AppExceptions.PersonException If username is null or empty
     */
    public Person(String username) {
        if (username == null || username.isEmpty())
            throw new IllegalArgumentException("username cannot be null or empty");
        this.username = username;
        this.lastLogin = null;
        this.surveysCreated = 0;
        this.surveysAnswered = 0;
        this.isAdmin = false;
    }

    /**
     * @brief Get the corresponding username of the Person.
     * @return The unique username asssociated with the Person.
     */
    public String getUsername() {
        return username;
    }

    /**
     * @brief Get the timestamp of the person's last login
     * @return LocalDateTime representing when the person last logged in
     */
    public LocalDateTime getLastLogin() {
        return lastLogin;
    }
    
    /**
     * @brief Update the last login timestamp to the current time
     * @post lastLogin is set to local date time
     */
    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
    }
    
    /**
     * @brief Get the number of surveys created by this person
     * @return Count of surveys created
     */
    public int getSurveysCreated() {
        return surveysCreated;
    }
    
    /**
     * @brief Increment the counter of surveys created by this person
     * @post surveysCreated is incremented by 1
     */
    public void incrementSurveysCreated() {
        this.surveysCreated++;
    }
    
    /**
     * @brief Get the number of surveys answered by this person
     * @return Count of surveys this person has responded to
     */
    public int getSurveysAnswered() {
        return surveysAnswered;
    }
    
    /**
     * @brief Increment the counter of surveys answered by this person
     * @post surveysAnswered is incremented by 1
     */
    public void incrementSurveysAnswered() {
        this.surveysAnswered++;
    }
    
    /**
     * @brief Check if this person has administrator privileges
     * @return true if the person is an admin, false otherwise
     */
    public boolean isAdmin() {
        return isAdmin;
    }
    
    /**
     * @brief Set the administrator status of this person
     * @param isAdmin true to grant admin privileges, false to revoke them
     * @post The person's admin status is updated to the specified value
     */
    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    /**
     * @brief Convert the person's information to a JSON string representation
     * 
     *        Serializes the person's data including username, last login timestamp,
     *        activity counters, and role into a JSON format suitable for persistence
     *        or data transfer.
     * 
     * @return JSON string containing all person information
     */
    public String toJson() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "{"
                    + "\"username\":\"" + username + "\","
                    + "\"lastLogin\":\"" + (lastLogin != null ? lastLogin.format(formatter) : "") + "\","
                    + "\"surveysCreated\":" + surveysCreated + ","
                    + "\"surveysAnswered\":" + surveysAnswered + ","
                    + "\"role\":\"" + (isAdmin ? "Admin" : "Responder") + "\"" +
               "}";
    }
}

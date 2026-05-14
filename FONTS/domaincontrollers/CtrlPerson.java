package domaincontrollers;

import java.util.ArrayList;
import java.util.HashMap;

import domain.Person;
import persistence.dtos.PersonDataDTO;

/**
 * @file CtrlPerson.java
 * @class CtrlPerson
 * @brief Controller responsible for the managing of a group of Person.
 * 
 *        This class makes sure that each Person instance has a unique username.
 * @author Alex Llamas
 */
public class CtrlPerson {
    /**
     * @brief Internal map that associates each username with its Person.
     */
    private HashMap<String, Person> people;

    /**
     * @brief Creates an empty controller with no instance of username - Person on
     *        it.
     * @post An empty map is correctly initialized.
     */
    public CtrlPerson() {
        people = new HashMap<>();
    }

    /**
     * @brief Creates and record a new Person with the provided username.
     * @pre The username must be non-null, non-empty, and doesn't exists in the
     *      controller.
     * @post A new instance of Person is created, stored and returned.
     * @param username is the unique identifier for the new Person. It cannot be
     *                 null or empty.
     * @return The new Person that has been created.
     * @throws IllegalArgumentException If username is null, empty or already
     *                                  exists.
     */
    public Person createPerson(String username) {
        if (username == null || username.isEmpty())
            throw new IllegalArgumentException("username cannot be null or empty");
        if (people.containsKey(username)) {
            throw new IllegalArgumentException("username already exists in the controller: " + username);
        }
        Person p = new Person(username);
        people.put(username, p);
        return p;
    }

    /**
     * @brief Returns the Person corresponding with the given username.
     * @param username Is the username of the Person.
     * @return Returns the Person if it exists, null otherwise.
     */
    public Person obtainPerson(String username) {
        return people.get(username);
    }

    /**
     * @brief Checks rather the Person with the given username exists or not.
     * @param username Is the username of the Person that you want to check.
     * @return True if the Person with the given username exists, false otherwise.
     */
    public boolean existsPerson(String username) {
        return people.containsKey(username);
    }

    /**
     * @brief Deletes the Person associated with the given username from the map.
     * @param username The username of the Person that you want to delete.
     * @return True if the Person was successfully deleted, false if there exists
     *         no Person with that username associated.
     */
    public boolean deletePerson(String username) {
        return people.remove(username) != null;
    }

    /**
     * @brief Get all persons in the system.
     * @return ArrayList of all Person objects.
     */
    public ArrayList<Person> getAllPersons() {
        return new ArrayList<>(people.values());
    }

    /**
     * @brief Export all persons to a list of DTOs.
     * @return List of PersonDataDTO containing all person data.
     */
    public ArrayList<PersonDataDTO> exportAllPersons() {
        ArrayList<PersonDataDTO> result = new ArrayList<>();
        for (Person person : people.values()) {
            PersonDataDTO dto = new PersonDataDTO();
            dto.name = person.getUsername();
            dto.info = ""; // Info adicional si fuera necesario
            result.add(dto);
        }
        return result;
    }

    /**
     * @brief Import persons from a list of DTOs.
     * @param personList List of PersonDataDTO to import.
     */
    public void importAllPersons(ArrayList<PersonDataDTO> personList) {
        if (personList == null) {
            return;
        }
        
        for (PersonDataDTO dto : personList) {
            if (dto.name != null && !dto.name.isEmpty()) {
                if (!people.containsKey(dto.name)) {
                    Person person = new Person(dto.name);
                    people.put(dto.name, person);
                }
            }
        }
    }
}

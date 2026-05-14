package persistence.dtos;

/**
 * @file PersonDataDTO.java
 * @class PersonDataDTO
 * @brief Data Transfer Object for person persistence
 */
public class PersonDataDTO {
    /** @brief Username identifier */
    public String name;

    /** @brief Serialized person attributes (role, surveys created/answered, last login) */
    public String info;
}

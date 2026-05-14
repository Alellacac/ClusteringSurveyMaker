package persistence;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * @file Config.java
 * @class Config
 * @brief Class responsible for loading application configurations from the external file.  
 * 
 * This class reads the "config.properties" file from the application.
 * @author Alex Llamas
 */
public class Config {
    /**
     * @brief Stores the loaded properties
     */
    private static Properties properties = new Properties();

    /**
     * @brief Load of the different properties
     */
    static {
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            properties.load(fis);
        } catch (IOException e) {
            System.err.println("No se encontró config.properties, usando valores por defecto.");
        }
    }
    /**
     * @brief Get the base path for application data storage.
     * 
     *        Reads the "data.path" property from the config file. 
     *        If not found, defaults to "EXE/data/".
     * 
     * @return String containing the base path for data files.
     */
    public static String getDataPath() {
        return properties.getProperty("data.path", "EXE/data/"); // valor por defecto
    }
}



package utils;

import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getProperty(String key, String defaultValue) {
        // Приоритет 1: Command Line (-Dkey=value)
        String cliValue = System.getProperty(key);
        if (cliValue != null && !cliValue.isBlank()) {
            return cliValue;
        }
        // Приоритет 2: config.properties
        // Приоритет 3: defaultValue
        return properties.getProperty(key, defaultValue);
    }

    public static String getBaseUrl() {
        String env = getProperty("env", "local");
        return getProperty("baseUrl." + env, "http://localhost:4000/fashionhub/");
    }
}
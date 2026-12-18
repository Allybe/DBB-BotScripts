package tech.allydoes.config;

import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.lang.reflect.Field;
import java.nio.file.Files;

public class ConfigManager {
    private final Logger LOGGER;
    private final Gson gson;
    private Config config;

    public ConfigManager(File configFile) throws ConfigException {
        LOGGER = LogManager.getLogger(ConfigManager.class);
        gson = new Gson();
        config = null;
        if (configFile == null) throw new NullPointerException("Config file is null");

        if (!configFile.exists()) {
            try {
                Files.createFile(configFile.toPath());
                String newConfig = gson.toJson(new Config("", "", true, true));
                Files.write(configFile.toPath(), newConfig.getBytes());
                LOGGER.info("Config file did not exist, created config file.");
                System.exit(0);
            } catch (IOException e) {
                LOGGER.error("Could not create config file", e);
                System.exit(-1);
            }
        }

        try {
            config = gson.fromJson(Files.readString(configFile.toPath()), Config.class);
        } catch (IOException e) {
            LOGGER.error("Could not read config file", e);
            System.exit(-1);
        }

        try {
            int configStatus = validateConfig();
            if (configStatus != 0) {
                throw new ConfigException("Invalid config status: " + configStatus);
            }
        } catch (IllegalAccessException e) {
            LOGGER.error("Could not read config file", e);
            System.exit(-1);
        }
    }

    private int validateConfig() throws IllegalAccessException {
        if (config == null) {
            return 1;
        }

        Field[] fields = config.getClass().getDeclaredFields();
        for (Field field : fields) {
            Object value = field.get(config);
            if (value == null) {
                return 2;
            }

            if (value instanceof String) {
                if (((String) value).isBlank()) {
                    return 3;
                }
            }
        }

        return 0;
    }

    public Config getConfig() {
        return config;
    }

    public record Config(String token, String guildId, boolean isProduction, boolean displayPromo) { }
}

package tech.allydoes;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tech.allydoes.client.ClientManager;
import tech.allydoes.config.ConfigManager;
import tech.allydoes.modules.ModuleManager;

import java.io.File;

public class MainManager {
    private static final Logger LOGGER = LogManager.getLogger(MainManager.class);

    private static ConfigManager configManager;
    private static ModuleManager moduleManager;
    private static ClientManager clientManager;

    private static final String promoText = "Made with Unity";

    public static void main(String[] args) throws InterruptedException {
        String configFilePath = args[0];
        if (!Helpers.isValidPath(configFilePath)) {
            System.exit(-1);
        }

        configManager = new ConfigManager(new File(configFilePath));
        moduleManager = new ModuleManager();
        clientManager = new ClientManager();
    }

    public static ConfigManager getConfigManager() {
        return configManager;
    }

    public static ConfigManager.Config getConfig() {
        return configManager.getConfig();
    }


    public static ModuleManager getModuleManager() {
        return moduleManager;
    }

    public static ClientManager getClientManager() {
        return clientManager;
    }

    public static String getPromoText() {
        return promoText;
    }
}
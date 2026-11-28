package keystrokesmod.client.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import keystrokesmod.client.main.Raven;
import keystrokesmod.client.module.Module;
import keystrokesmod.client.module.modules.config.ConfigModuleManager;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Class responsible for choosing which config is currently being used
 */
@SuppressWarnings("ResultOfMethodCallIgnored")
public class ConfigManager {

    public final ConfigModuleManager configModuleManager;
    public static boolean applyingConfig;
    private final File configDirectory = new File(
            Minecraft.getMinecraft().mcDataDir + File.separator + "keystrokes" + File.separator + "configs");
    private Config config;
    private final ArrayList<Config> configs = new ArrayList<>();

    public ConfigManager() {
        if (!configDirectory.isDirectory()) {
            configDirectory.mkdirs();
        }
        File defaultFile = new File(configDirectory, "default.bplus");
        boolean existed = defaultFile.exists();
        this.config = new Config(defaultFile);
        if (!existed || isOutdated(defaultFile)) {
            save();
        }
        discoverConfigs();
        configModuleManager = new ConfigModuleManager();
    }

    /**
     * Function that checks if the config in a given file can be loaded Check is
     * done by simply trying to parse the file as if it contains json data
     *
     * @param file File you want to check for being outdated
     * @return boolean whether the file is outdated
     */
    @SuppressWarnings("unused")
    public static boolean isOutdated(File file) {
        if (file == null || !file.exists() || file.length() == 0) {
            return true;
        }
        JsonParser jsonParser = new JsonParser();
        try (java.io.BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            com.google.gson.JsonElement obj = jsonParser.parse(reader);
            return obj == null || !obj.isJsonObject();
        } catch (JsonSyntaxException | ClassCastException | IOException e) {
            return true;
        }
        return true;
    }

    /**
     * Parses through all the files in the cfg dir and creates a new config class
     * for each one
     */
    // need to change this so that it only creates a new config class when loading
    // the config so its quicker
    public void discoverConfigs() {
        configs.clear();
        File[] files = configDirectory.listFiles();
        if (files == null || files.length == 0) {
            if (configModuleManager != null) {
                configModuleManager.updater(configs);
            }
            return;
        }

        for (File file : files) {
            if (file.getName().endsWith(".bplus")) {
                if (!isOutdated(file)) {
                    configs.add(new Config(new File(file.getPath())));
                }
            }
        }
        if (configModuleManager != null)
            configModuleManager.updater(configs);
    }

    public Config getConfig() {
        return config;
    }

    public void save() {
        JsonObject data = config.getData();
        if (data == null) {
            data = new JsonObject();
        }

        data.addProperty("version", Raven.versionManager.getClientVersion().getVersion());
        data.addProperty("author", "Unknown");
        data.addProperty("notes", "");
        data.addProperty("intendedServer", "");
        data.addProperty("usedFor", 0);
        data.addProperty("lastEditTime", System.currentTimeMillis());

        JsonObject modules = new JsonObject();
        for (Module module : Raven.moduleManager.getConfigModules()) {
            modules.add(module.getName(), module.getConfigAsJson());
        }
        data.add("modules", modules);

        config.save(data);
    }

    public void setConfig(Config config) {
        applyingConfig = true;
        try {
            this.config = config;
            JsonObject root = config.getData();
            if (root == null || !root.has("modules")) {
                return;
            }
            if (!root.get("modules").isJsonObject()) {
                return;
            }

            JsonObject data = root.getAsJsonObject("modules");
            List<Module> knownModules = new ArrayList<>(Raven.moduleManager.getConfigModules());
            for (Module module : knownModules) {
                if (!module.isClientConfig()) {
                    com.google.gson.JsonElement moduleData = data.get(module.getName());
                    if (moduleData != null && moduleData.isJsonObject()) {
                        module.applyConfigFromJson(moduleData.getAsJsonObject());
                    } else {
                        module.resetToDefaults();
                    }
                }
            }
        } finally {
            applyingConfig = false;
        }

        // System.gc(); 
        // to whoever said configs memory leak, no they don't, but fuck you this is here now - sigma
        // bro you you made configs take like 1289370471289 morbillion years to load how tf do i toggle
    }

    public void loadConfigByName(String replace) {
        discoverConfigs(); // re-parsing the config folder to make sure we know which configs exist
        for (Config config : configs) {
            if (config.getName().equals(replace))
                setConfig(config);
        }
    }

    public ArrayList<Config> getConfigs() {
        discoverConfigs();
        return configs;
    }

    public boolean copyConfig(Config source, String fileName) {
        if (source == null || fileName == null) {
            return false;
        }

        String safeName = fileName.trim();
        if (!safeName.matches("[A-Za-z0-9][A-Za-z0-9 _.-]{0,63}\\.bplus")) {
            return false;
        }

        try {
            File directory = configDirectory.getCanonicalFile();
            File target = new File(directory, safeName).getCanonicalFile();
            if (!directory.equals(target.getParentFile())) {
                return false;
            }

            JsonObject data = source.getData();
            if (data == null) {
                return false;
            }

            Config newConfig = new Config(target);
            newConfig.save(data);
            return !isOutdated(target);
        } catch (IOException exception) {
            return false;
        }
    }

    public void resetConfig() {
        for (Module module : Raven.moduleManager.getConfigModules())
            if (!module.isClientConfig())
                module.resetToDefaults();
        save();
    }

    public void deleteConfig(Config config) {
        config.file.delete();
        if (config.getName().equals(this.config.getName())) {
            discoverConfigs();
            if (this.configs.size() < 2) {
                this.resetConfig();
                File defaultFile = new File(configDirectory, "default.bplus");
                this.config = new Config(defaultFile);
                save();
            } else {
                this.config = this.configs.get(0);
            }

            this.save();
        }
    }
}

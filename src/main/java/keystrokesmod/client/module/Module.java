package keystrokesmod.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.lwjgl.input.Keyboard;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import keystrokesmod.client.clickgui.raven.components.ModuleComponent;
import keystrokesmod.client.main.Raven;
import keystrokesmod.client.module.setting.Setting;
import keystrokesmod.client.notifications.NotificationRenderer;
import net.minecraft.client.Minecraft;

public class Module {
    protected ArrayList<Setting> settings;
    private final String moduleName;
    private final ModuleCategory moduleCategory;
    protected boolean hasBind = true, showInHud = true, clientConfig, enabled;
    protected boolean defaultEnabled = enabled;
    protected int keycode;
    protected int defualtKeyCode = keycode;

    protected ModuleComponent component;

    protected static Minecraft mc;
    private boolean isToggled;

    private String description = "";

    protected boolean registered;

    public void guiUpdate() {

    }

    public Module(String name, ModuleCategory moduleCategory) {
        this.moduleName = name;
        this.moduleCategory = moduleCategory;
        this.settings = new ArrayList<>();
        mc = Minecraft.getMinecraft();
    }

    protected <E extends Module> E withKeycode(int i) {
        this.keycode = i;
        this.defualtKeyCode = i;
        return (E) this;
    }

    protected <E extends Module> E withEnabled(boolean i) {
        this.defaultEnabled = i;
        try {
            setToggled(i);
        } catch (Exception e) {
        }
        return (E) this;
    }

    public <E extends Module> E withDescription(String i) {
        this.description = i;
        return (E) this;
    }

    public JsonObject getConfigAsJson() {
        JsonObject settings = new JsonObject();

        for (Setting setting : this.settings)
            if (setting != null) {
                JsonObject settingData = setting.getConfigAsJson();
                settings.add(setting.settingName, settingData);
            }

        JsonObject data = new JsonObject();
        data.addProperty("enabled", enabled);
        if (hasBind)
            data.addProperty("keycode", keycode);
        data.addProperty("showInHud", showInHud);
        data.add("settings", settings);

        return data;
    }

    public void applyConfigFromJson(JsonObject data) {
        if (data == null) {
            return;
        }

        JsonElement keycodeData = data.get("keycode");
        if (hasBind && isNumber(keycodeData)) {
            this.keycode = keycodeData.getAsInt();
        }

        JsonElement enabledData = data.get("enabled");
        if (isBoolean(enabledData)) {
            setToggled(enabledData.getAsBoolean());
        }

        JsonElement settingsElement = data.get("settings");
        if (settingsElement != null && settingsElement.isJsonObject()) {
            JsonObject settingsData = settingsElement.getAsJsonObject();
            for (Setting setting : getSettings()) {
                if (setting == null || !settingsData.has(setting.getName())) {
                    continue;
                }

                JsonElement settingData = settingsData.get(setting.getName());
                if (settingData != null && settingData.isJsonObject()) {
                    try {
                        setting.applyConfigFromJson(settingData.getAsJsonObject());
                    } catch (RuntimeException ignored) {
                        // Ignore one malformed setting without aborting the rest of the config.
                    }
                }
            }
        }

        JsonElement showInHudData = data.get("showInHud");
        if (isBoolean(showInHudData)) {
            this.showInHud = showInHudData.getAsBoolean();
        }

        postApplyConfig();
    }

    private static boolean isNumber(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) {
            return false;
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        return primitive.isNumber();
    }

    private static boolean isBoolean(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) {
            return false;
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        return primitive.isBoolean();
    }

    public void postApplyConfig() {

    }

    public void keybind() {
        if ((this.keycode != 0) && this.canBeEnabled())
            if (!this.isToggled && Keyboard.isKeyDown(this.keycode)) {
                this.toggle();
                this.isToggled = true;
            } else if (!Keyboard.isKeyDown(this.keycode))
                this.isToggled = false;
    }

    public boolean canBeEnabled() {
        return true;
    }

    public boolean showInHud() {
        return showInHud;
    }

    public void enable() {
        if (!canBeEnabled() || enabled) {
            return;
        }

        enabled = true;
        try {
            onEnable();

            // Some modules intentionally disable themselves from onEnable().
            if (enabled && !registered) {
                Raven.eventBus.register(this);
                registered = true;
            }
        } catch (RuntimeException | Error exception) {
            enabled = false;

            // Unregister even when register() failed part-way through.
            try {
                Raven.eventBus.unregister(this);
                registered = false;
            } catch (RuntimeException | Error cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            try {
                onDisable();
            } catch (RuntimeException | Error cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }

        NotificationRenderer.moduleStateChanged(this);
    }

    public void disable() {
        if (!enabled && !registered) {
            return;
        }

        enabled = false;
        try {
            if (registered) {
                // Clear our state before calling the bus so cleanup stays idempotent.
                registered = false;
                Raven.eventBus.unregister(this);
            }
        } finally {
            try {
                onDisable();
            } finally {
                NotificationRenderer.moduleStateChanged(this);
            }
        }
    }

    public void setToggled(boolean enabled) {
        if (enabled) {
            enable();
        } else {
            disable();
        }
    }

    public boolean isBindable() {
        return hasBind;
    }

    public String getName() {
        return this.moduleName;
    }

    public ArrayList<Setting> getSettings() {
        return this.settings;
    }

    public Setting getSettingByName(String name) {
        if (name == null) {
            return null;
        }

        for (Setting setting : this.settings) {
            if (setting != null && setting.getName() != null
                    && setting.getName().equalsIgnoreCase(name)) {
                return setting;
            }
        }
        return null;
    }

    public void registerSetting(Setting setting) {
        if (setting != null) {
            this.settings.add(setting);
        }
    }

    public void registerSettings(Setting... settings) {
        if (settings == null) {
            return;
        }

        for (Setting setting : settings) {
            registerSetting(setting);
        }
    }

    public void setVisableInHud(boolean vis) {
        this.showInHud = vis;
    }

    public ModuleCategory moduleCategory() {
        return this.moduleCategory;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void toggle() {
        if (this.enabled)
            this.disable();
        else
            this.enable();
    }

    public void guiButtonToggled(Setting b) {

    }

    public int getKeycode() {
        return this.keycode;
    }

    public void setbind(int keybind) {
        this.keycode = keybind;
    }

    public void resetToDefaults() {
        this.keycode = defualtKeyCode;
        this.setToggled(defaultEnabled);

        for (Setting setting : this.settings) {
            if (setting != null) {
                setting.resetToDefaults();
            }
        }
    }

    public void setModuleComponent(ModuleComponent component) {
        this.component = component;
    }

    public void onGuiClose() {

    }

    public String getBindAsString() {
        return keycode == 0 ? "None" : Keyboard.getKeyName(keycode);
    }

    public void clearBinds() {
        this.keycode = 0;
    }

    public boolean isClientConfig() {
        return clientConfig;
    }

    public boolean isRegistered() {
        return registered;
    }

    public void unRegister() {
        if (registered || enabled) {
            this.enabled = false;
            if (registered) {
                registered = false;
                Raven.eventBus.unregister(this);
            }
            onDisable();
        }
    }

    public enum ModuleCategory {
        category(true, null, "YU+"),
        combat(false, category, "Combat"),
        movement(false, category, "Movement"),
        player(false, category, "Player"),
        world(false, category, "World"),
        render(false, category, "Render"),
        minigames(false, category, "Minigames"),
        other(false, category, "Other"),
        client(false, category, "Client"),
        hotkey(false, category, "Hotkey"),
        config(false, client, "Config"),
        sumo(false, minigames, "Sumo");

        private final boolean defaultShown;
        private final ModuleCategory topCategory;
        private final String name;
        private List<ModuleCategory> childCategories = new ArrayList<ModuleCategory>();

        ModuleCategory(boolean defaultShown, ModuleCategory topCategory, String name) {
            if(topCategory != null)
                topCategory.addChildCategory(this);
            this.defaultShown = defaultShown;
            this.topCategory = topCategory;
            this.name = name;
        }

        public void addChildCategory(ModuleCategory moduleCategory) {
            childCategories.add(moduleCategory);
        }

        public List<ModuleCategory> getChildCategories() {
            return childCategories;
        }

        public String getName() {
            return name;
        }

        public boolean isShownByDefault() {
            return defaultShown;
        }

        public ModuleCategory getParentCategory() {
            return topCategory;
        }
    }
}

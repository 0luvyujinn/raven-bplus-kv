package keystrokesmod.client.module.modules.client;

import keystrokesmod.client.main.Raven;
import keystrokesmod.client.module.Module;
import keystrokesmod.client.notifications.NotificationRenderer;
import net.minecraftforge.common.MinecraftForge;

public class SelfDestruct extends Module {

    public static boolean selfDestructed;

    public SelfDestruct() {
        super("Self Destruct", ModuleCategory.client);
    }

    @Override
    public void onEnable() {
        this.disable();
        selfDestructed = true;
        mc.displayGuiScreen(null);

        // One broken module must not prevent the remaining modules from being unloaded.
        for (Module module : Raven.moduleManager.getModules()) {
            try {
                module.unRegister();
            } catch (RuntimeException | Error exception) {
                exception.printStackTrace();
            }
        }

        // Keep unloading independent: a stale Forge registration should not stop cleanup.
        for (Object obj : Raven.registered) {
            try {
                MinecraftForge.EVENT_BUS.unregister(obj);
            } catch (RuntimeException | Error exception) {
                exception.printStackTrace();
            }
        }

        try {
            Raven.eventBus.unregister(NotificationRenderer.notificationRenderer);
        } catch (RuntimeException | Error exception) {
            exception.printStackTrace();
        }
    }
}

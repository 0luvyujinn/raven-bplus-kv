package keystrokesmod.client.module.modules.client;

import com.google.common.eventbus.Subscribe;
import keystrokesmod.client.event.impl.GameLoopEvent;
import keystrokesmod.client.main.Raven;
import keystrokesmod.client.module.Module;
import keystrokesmod.client.module.setting.impl.DescriptionSetting;
import keystrokesmod.client.module.setting.impl.TickSetting;
import keystrokesmod.client.utils.Utils;
import keystrokesmod.client.utils.version.Version;


public class UpdateCheck extends Module {
    public static DescriptionSetting howToUse;
    public static TickSetting copyToClipboard;
    public static TickSetting openLink;

    private boolean checked;

    public UpdateCheck() {
        super("Update", ModuleCategory.client);

        this.registerSetting(howToUse = new DescriptionSetting(Utils.Java.capitalizeWord("command") + ": update"));
        this.registerSetting(copyToClipboard = new TickSetting("Copy to clipboard", true));
        this.registerSetting(openLink = new TickSetting("Open dl in browser", true));

    }

    @Override
    public void onEnable() {
        checked = false;
    }

    @Subscribe
    public void onGameLoop(GameLoopEvent e) {
        if (checked || !Raven.versionManager.isRemoteCheckComplete()) {
            return;
        }
        checked = true;

        Version latest = Raven.versionManager.getLatestVersion();
        Version current = Raven.versionManager.getClientVersion();

        if (latest.isNewerThan(current)) {
            Utils.Player.sendMessageToSelf(
                    "The current version of YU+ is outdated. Download the latest release:");
            Utils.Player.sendMessageToSelf(Raven.downloadLocation);
        } else if (current.isNewerThan(latest)) {
            Utils.Player.sendMessageToSelf("You are running a development build of YU+.");
            Utils.Player.sendMessageToSelf(Raven.sourceLocation);
        } else {
            Utils.Player.sendMessageToSelf("You are on the latest public version of YU+.");
        }

        if (copyToClipboard.isToggled()
                && Utils.Client.copyToClipboard(Raven.downloadLocation)) {
            Utils.Player.sendMessageToSelf("Successfully copied the YU+ download page to clipboard!");
        }

        if (openLink.isToggled()) {
            Utils.Client.openWebpage(Raven.sourceLocation);
            Utils.Client.openWebpage(Raven.downloadLocation);
        }

        disable();
    }
}

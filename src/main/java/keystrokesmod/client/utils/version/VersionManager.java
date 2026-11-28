package keystrokesmod.client.utils.version;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Scanner;

public class VersionManager {
	private final String versionFilePath = "/assets/keystrokesmod/version";
	private final String branchFilePath = "/assets/keystrokesmod/branch";
    private final String versionUrl = "https://raw.githubusercontent.com/0luvyujinn/raven-bplus-kv/main/src/main/resources/assets/keystrokesmod/version";
    private final String branchUrl = "https://raw.githubusercontent.com/0luvyujinn/raven-bplus-kv/main/src/main/resources/assets/keystrokesmod/branch";

    private volatile Version latestVersion;
    private Version clientVersion;
    private volatile boolean remoteCheckComplete;

    public VersionManager() {
        createClientVersion();
        latestVersion = new Version(clientVersion.getVersion(), clientVersion.getBranchName(),
                clientVersion.getBranchCommit());

        Thread versionCheck = new Thread(this::createLatestVersion, "YU+-version-check");
        versionCheck.setDaemon(true);
        versionCheck.start();
    }

    private void createLatestVersion() {
        String version = "2.0.0";
        String branch = "";
        int branchCommit = 0;

        try {
            URL url = new URL(versionUrl);
            java.net.URLConnection conn = url.openConnection();
            conn.setConnectTimeout(2500);
            conn.setReadTimeout(2500);
            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                 Scanner scanner = new Scanner(bufferedReader)) {
                if (scanner.hasNextLine()) {
                    version = scanner.nextLine().trim();
                }
            }
        } catch (IOException ignored) {
            // Keep the bundled version when the client is offline.
        }

        try {
            URL url = new URL(branchUrl);
            java.net.URLConnection conn = url.openConnection();
            conn.setConnectTimeout(2500);
            conn.setReadTimeout(2500);
            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                 Scanner scanner = new Scanner(bufferedReader)) {
                if (scanner.hasNextLine()) {
                    String branchValue = scanner.nextLine().trim();
                    int separator = branchValue.lastIndexOf('-');
                    if (separator >= 0) {
                        branch = branchValue.substring(0, separator);
                        branchCommit = Integer.parseInt(branchValue.substring(separator + 1));
                    } else {
                        branch = branchValue;
                    }
                }
            }
        } catch (IOException | NumberFormatException ignored) {
            // A malformed or unavailable branch marker must not interrupt startup.
        }

        this.latestVersion = new Version(version, branch, branchCommit);
        this.remoteCheckComplete = true;
    }

    private void createClientVersion() {
        String version = "2.0.0";
        String branch = "";
        int branchCommit = 0;

        try (InputStream input = VersionManager.class.getResourceAsStream(versionFilePath)) {
            if (input != null) {
                try (Scanner scanner = new Scanner(input)) {
                    if (scanner.hasNextLine()) {
                        version = scanner.nextLine().trim();
                    }
                }
            }
        } catch (IOException ignored) {
        }

        try (InputStream input = VersionManager.class.getResourceAsStream(branchFilePath)) {
            if (input != null) {
                try (Scanner scanner = new Scanner(input)) {
                    if (scanner.hasNextLine()) {
                        String branchValue = scanner.nextLine().trim();
                        int separator = branchValue.lastIndexOf('-');
                        if (separator >= 0) {
                            branch = branchValue.substring(0, separator);
                            branchCommit = Integer.parseInt(branchValue.substring(separator + 1));
                        } else {
                            branch = branchValue;
                        }
                    }
                }
            }
        } catch (IOException | NumberFormatException ignored) {
        }

        this.clientVersion = new Version(version, branch, branchCommit);
    }

    public Version getClientVersion() {
        return clientVersion;
    }

    public Version getLatestVersion() {
        return latestVersion;
    }

    public boolean isRemoteCheckComplete() {
        return remoteCheckComplete;
    }
}

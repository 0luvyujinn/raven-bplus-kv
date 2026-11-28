package keystrokesmod.client.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class Config {
    public final File file;
    public final long creationDate;

    @SuppressWarnings("ResultOfMethodCallIgnored")
    public Config(File pathToFile) {
        long creationDate1;
        this.file = pathToFile;

        if (!file.exists()) {
            creationDate1 = System.currentTimeMillis();
            try {
                file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            try {
                JsonObject data = getData();
                creationDate1 = (data != null && data.has("creationTime")) ? data.get("creationTime").getAsLong() : 0L;
            } catch (Exception e) {
                creationDate1 = 0L;
            }
        }
        this.creationDate = creationDate1;
    }

    public String getName() {
        return file.getName().replace(".bplus", "");
    }

    public JsonObject getData() {
        JsonParser jsonParser = new JsonParser();
        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            JsonElement obj = jsonParser.parse(reader);
            return (obj == null || !obj.isJsonObject()) ? null : obj.getAsJsonObject();
        } catch (JsonSyntaxException | ClassCastException | IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void save(JsonObject data) {
        JsonObject safeData = data == null ? new JsonObject() : data;
        safeData.addProperty("creationTime", creationDate);

        Path temporaryFile = null;
        try {
            Path target = file.toPath().toAbsolutePath();
            Path parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            temporaryFile = Files.createTempFile(parent, file.getName(), ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8)) {
                writer.write(safeData.toString());
            }

            try {
                Files.move(temporaryFile, target, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryFile, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }
            exception.printStackTrace();
        }
    }
}

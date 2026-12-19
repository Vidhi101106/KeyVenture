package ca.western.cs2212.keyventure.data;

import ca.western.cs2212.keyventure.account.Player;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Persists KeyVenture data locally in JSON using Jackson (declared in pom.xml).
 * Planned files: playerProfile.json, levelsConfig.json and highScores.json.
 *
 * @author Team 5
 */
public class JsonDataStore {
    // Target filename for saved player profiles
    private static final String PLAYERS_FILE = "playerProfile.json";

    // File name used to persist supervisor password salt and hash
    private static final String SUPERVISOR_FILE = "supervisor.json";

    // Storage folder and configured Jackson JSON serializer/deserializer
    private final Path directory;
    private final ObjectMapper mapper;

    /**
     * Initializes the data directory and configures JSON output.
     *
     * @param directory folder where JSON persistence files are stored
     */
    public JsonDataStore(Path directory) {
        this.directory = Objects.requireNonNull(directory, "directory must not be null");
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT); // Format saved JSON for readability
    }

    /** Holds persisted supervisor salt and password hash. */
    public record SupervisorCredentials(String passwordSalt, String passwordHash) {}

    // AI assistance: helped implement JSON persistence for supervisor password salt and hash in supervisor.json.
    /**
     * Saves supervisor password credentials to supervisor.json.
     *
     * @param salt random salt used for hashing
     * @param hash derived password hash
     * @throws IOException if writing fails
     */
    public void saveSupervisorCredentials(String salt, String hash) throws IOException {
        Objects.requireNonNull(salt, "salt must not be null");
        Objects.requireNonNull(hash, "hash must not be null");
        Files.createDirectories(directory);
        Path file = directory.resolve(SUPERVISOR_FILE);
        SupervisorCredentials creds = new SupervisorCredentials(salt, hash);
        mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), creds);
    }

    /**
     * Loads supervisor credentials from supervisor.json, or returns null if none are configured yet.
     *
     * @return stored SupervisorCredentials, or null if file does not exist or is blank
     * @throws IOException if JSON cannot be parsed
     */
    public SupervisorCredentials loadSupervisorCredentials() throws IOException {
        Path file = directory.resolve(SUPERVISOR_FILE);
        if (!Files.exists(file)) {
            return null;
        }
        String content = Files.readString(file).trim();
        if (content.isEmpty()) {
            return null;
        }
        return mapper.readValue(file.toFile(), SupervisorCredentials.class);
    }

    // AI assistance: helped handle missing or empty profile files, deserialize JSON into a List<Player> with TypeReference, copy results into a mutable ArrayList, and wrap read errors in an IOException.
    /**
     * Loads saved player profiles from JSON, returning an empty list when the file is missing
     * or empty and wrapping malformed JSON errors in an IOException.
     *
     * @return mutable list of loaded player profiles, or an empty list if none exist yet
     * @throws IOException if the file cannot be read or contains invalid JSON
     */
    public List<Player> loadPlayers() throws IOException {
        Path file = directory.resolve(PLAYERS_FILE);

        if (Files.notExists(file)) {
            return new ArrayList<>();
        }

        if (Files.size(file) == 0) {
            return new ArrayList<>();
        }

        try {
            List<Player> loaded = mapper.readValue(file.toFile(), new TypeReference<List<Player>>() {});
            return loaded != null ? new ArrayList<>(loaded) : new ArrayList<>();
        } catch (IOException e) {
            throw new IOException("Failed to read player profiles from " + file, e);
        }
    }

    // AI assistance: helped create missing parent directories, write JSON to a temporary file first, and replace the target file using an atomic move with a fallback move.
    /**
     * Ensures the target directory exists, writes serialized player data to a temporary file,
     * and replaces the target profile file atomically (with a standard move fallback).
     *
     * @param players list of player profiles to serialize and save
     * @throws IOException if directory creation, serialization, or file replacement fails
     */
    public void savePlayers(List<Player> players) throws IOException {
        Objects.requireNonNull(players, "players list must not be null");

        Files.createDirectories(directory);

        Path targetFile = directory.resolve(PLAYERS_FILE);
        Path tempFile = directory.resolve(PLAYERS_FILE + ".tmp");

        mapper.writeValue(tempFile.toFile(), players); // Write to temporary file before replacing target

        try {
            Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING); // Fall back if atomic move is unsupported
        }
    }

    /**
     * Returns the directory path used for local JSON persistence.
     *
     * @return directory path for JSON storage files
     */
    public Path getDirectory() {
        return directory;
    }
}

package ca.western.cs2212.keyventure.account;

import ca.western.cs2212.keyventure.data.JsonDataStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression tests for per-player settings persistence.
 * @author Vidhi (settings persistence integration)
 * AI assistance: ChatGPT provided the test implementation.
 */
class PlayerSettingsTest {
    @TempDir Path directory;

    /** Verifies preferences survive storage and remain independent between players. */
    @Test
    void settingsSurviveReloadForEachPlayer() throws Exception {
        Player first = new Player("first");
        Player second = new Player("second");
        PlayerSettings custom = new PlayerSettings(false, 25, true);
        first.setSettings(custom);
        second.setSettings(new PlayerSettings(true, 90, false));
        new JsonDataStore(directory).savePlayers(List.of(first, second));

        List<Player> loaded = new JsonDataStore(directory).loadPlayers();
        assertEquals(custom, loaded.get(0).getSettings());
        assertEquals(second.getSettings(), loaded.get(1).getSettings());
    }

    /** Verifies profiles created before settings persistence still load with defaults. */
    @Test
    void olderProfilesKeepDefaultSettings() throws Exception {
        Files.writeString(directory.resolve("playerProfile.json"),
                "[{\"username\":\"existing\",\"points\":40}]");
        Player loaded = new JsonDataStore(directory).loadPlayers().get(0);
        assertEquals(PlayerSettings.defaults(), loaded.getSettings());
        assertEquals(40, loaded.getPoints());
    }
}

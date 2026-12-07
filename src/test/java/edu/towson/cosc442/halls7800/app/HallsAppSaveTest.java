package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.persist.SaveStore;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HallsAppSaveTest {

    @Test
    void failedSaveKeepsThePlayerInTheGame(@TempDir Path directory) throws Exception {
        Path blockedDirectory = directory.resolve("not-a-directory");
        Files.writeString(blockedDirectory, "block saves");
        HallsApp app = new HallsApp(new SaveStore(blockedDirectory));
        GameSession game = newGame();

        app.quitToTitle(game);

        assertTrue(game.messages().lastText().contains("Could not save the game"));
        assertFalse(Files.exists(blockedDirectory.resolve(SaveStore.CURRENT_RUN)));
    }

    @Test
    void successfulSaveWritesTheCurrentRun(@TempDir Path directory) {
        SaveStore store = new SaveStore(directory);
        HallsApp app = new HallsApp(store);

        assertTrue(app.saveInProgress(newGame()));
        assertTrue(store.hasSavedRun());
    }

    private static GameSession newGame() {
        return new GameSession(7L,
                new FixedFloorSource().add("Hub", "#####", "#@..#", "#####"), "Tester");
    }
}

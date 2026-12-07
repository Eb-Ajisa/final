package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.ui.audio.AudioPlayer;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

class GameViewOverlayTest {

    @Test
    void movementStillWorksWhileReadingHelpAndJournal() throws Exception {
        CompletableFuture<Void> finished = new CompletableFuture<>();
        Platform.startup(() -> {
            AudioPlayer audio = null;
            try {
                GameSession game = new GameSession(7L,
                        new FixedFloorSource().add("Hub", "#######", "#@....#", "#######"), "Tester");
                audio = new AudioPlayer();
                GameView view = new GameView(game, new GameView.Listener() {
                    @Override
                    public void quitToTitle(GameSession session) {
                    }

                    @Override
                    public void runFinished(GameSession session) {
                    }
                }, audio);

                view.keyPressed(KeyCode.F1);
                view.keyPressed(KeyCode.RIGHT);
                assertEquals(new Position(2, 1), game.player().position());
                assertEquals(1, game.turn());

                view.keyPressed(KeyCode.ESCAPE);
                view.keyPressed(KeyCode.J);
                view.keyPressed(KeyCode.RIGHT);
                assertEquals(new Position(3, 1), game.player().position());
                assertEquals(2, game.turn());
                finished.complete(null);
            } catch (Throwable error) {
                finished.completeExceptionally(error);
            } finally {
                if (audio != null) {
                    audio.close();
                }
                Platform.exit();
            }
        });
        finished.get(15, TimeUnit.SECONDS);
    }
}

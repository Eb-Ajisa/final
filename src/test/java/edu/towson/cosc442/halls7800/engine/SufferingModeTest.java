package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.persist.ReplayRunner;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import edu.towson.cosc442.halls7800.persist.SaveStore;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SufferingModeTest {

    @Test
    void fourNamesActivateTheChallenge() {
        for (String name : new String[] {
                "Josh", "Tiger", "Software", "Quality", "JOSH", "tIgEr", "sOfTwArE", "qUaLiTy"}) {
            GameSession game = newGame(name, Difficulty.UNDERGRADUATE);
            assertTrue(game.player().sufferingMode(), name);
            assertEquals(15, game.player().hp(), name);
            assertEquals(15, game.player().maxHp(), name);
            assertEquals("Suffering mode acrivate", game.messages().lastText(), name);
        }
    }

    @Test
    void otherNamesKeepNormalHealth() {
        GameSession game = newGame("Ada", Difficulty.UNDERGRADUATE);

        assertFalse(game.player().sufferingMode());
        assertEquals(30, game.player().hp());
        assertEquals(30, game.player().maxHp());
        assertFalse(game.messages().all().stream()
                .anyMatch(message -> message.text().equals("Suffering mode acrivate")));
    }

    @Test
    void healthStaysHalvedAfterDifficultyLevelAndPotionBonuses() {
        assertEquals(20, newGame("Tiger", Difficulty.FRESHMAN).player().maxHp());
        assertEquals(12, newGame("Tiger", Difficulty.GRADUATE).player().maxHp());

        GameSession game = newGame("Tiger", Difficulty.UNDERGRADUATE);
        game.player().gainExperience(8, new SplitMixRng(7L));
        assertEquals(17, game.player().maxHp());

        Potion potion = new Potion(Potion.Kind.VITALITY, 1);
        game.player().inventory().add(potion);
        game.submit(new UseItemCommand(game.player().inventory().indexOf(potion)));
        assertEquals(20, game.player().maxHp());
        game.player().heal(100);
        assertEquals(20, game.player().hp());
    }

    @Test
    void saveAndContinuePreserveTheChallenge(@TempDir Path directory) {
        GameSession original = GameFactory.newGame(42L, "Software", Difficulty.UNDERGRADUATE);
        original.submit(new WaitCommand());
        SaveStore store = new SaveStore(directory);
        store.saveRun(RunRecord.of(original));

        GameSession restored = ReplayRunner.replay(store.loadRun().orElseThrow());

        assertEquals(original.player().hp(), restored.player().hp());
        assertEquals(original.player().maxHp(), restored.player().maxHp());
        assertEquals(original.turn(), restored.turn());
        assertTrue(restored.messages().all().stream()
                .anyMatch(message -> message.text().equals("Suffering mode acrivate")));
    }

    private static GameSession newGame(String name, Difficulty difficulty) {
        return new GameSession(7L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), name, difficulty);
    }
}

package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class ScoreCalculatorTest {

    @Test
    void difficultyMultipliesTheWholeVictoryScore() {
        assertEquals(4005, victoryScore(Difficulty.FRESHMAN));
        assertEquals(8010, victoryScore(Difficulty.UNDERGRADUATE));
        assertEquals(16020, victoryScore(Difficulty.GRADUATE));
    }

    private int victoryScore(Difficulty difficulty) {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Hub", "#####", "#@..#", "#####"), "Tester", difficulty);
        game.stats().addGoldCollected(11);
        game.submit(new WaitCommand());
        game.submit(new WaitCommand());
        game.endGame(GamePhase.VICTORY, "Finished");
        return ScoreCalculator.score(game);
    }
}

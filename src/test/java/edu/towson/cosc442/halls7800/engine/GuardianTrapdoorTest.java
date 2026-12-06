package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.gen.ProceduralFloorSource;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class GuardianTrapdoorTest {

    @Test
    void livingGuardianStopsTrapdoorDescent() {
        GameSession game = new GameSession(4L, new ProceduralFloorSource(4L), "Tester");
        game.changeFloor(3);
        Monster guardian = game.livingBoss();
        assertNotNull(guardian);

        Trap trapdoor = new Trap(Trap.Type.TRAPDOOR, true);
        int healthBefore = game.player().hp();
        Traps.trigger(game, trapdoor);

        assertEquals(3, game.depth());
        assertEquals(healthBefore - 3, game.player().hp());
        assertFalse(trapdoor.isHidden());

        game.killMonster(guardian, null);
        Traps.trigger(game, trapdoor);
        assertEquals(4, game.depth());
    }
}

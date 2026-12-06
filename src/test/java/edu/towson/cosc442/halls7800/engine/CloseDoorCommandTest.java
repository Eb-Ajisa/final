package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class CloseDoorCommandTest {

    @Test
    void cannotCloseDoorWhileDocIsStandingInIt() {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#####", "#@'.#", "#####"), "Tester");
        Position door = new Position(2, 1);
        game.recruitCompanion();
        game.companion().setPosition(door);

        CommandResult result = game.submit(new CloseDoorCommand(Direction.EAST));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
        assertEquals(Terrain.DOOR_OPEN, game.floor().terrainAt(door));
        assertEquals(door, game.companion().position());
    }
}

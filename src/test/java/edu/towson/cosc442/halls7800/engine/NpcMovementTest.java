package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class NpcMovementTest {

    @Test
    void cannotTalkToNpcThroughAWallCorner() {
        GameSession game = game("#@#.#");
        List<GameEvent.Type> events = new ArrayList<>();
        game.events().subscribe(event -> events.add(event.type()));

        CommandResult result = game.submit(new MoveCommand(Direction.SOUTH_EAST));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
        assertEquals(new Position(1, 1), game.player().position());
        assertFalse(events.contains(GameEvent.Type.TALKED));
    }

    @Test
    void canTalkToNpcAcrossAnOpenDiagonal() {
        GameSession game = game("#@..#");
        List<GameEvent.Type> events = new ArrayList<>();
        game.events().subscribe(event -> events.add(event.type()));

        CommandResult result = game.submit(new MoveCommand(Direction.SOUTH_EAST));

        assertTrue(result.performed());
        assertEquals(1, game.turn());
        assertEquals(new Position(1, 1), game.player().position());
        assertTrue(events.contains(GameEvent.Type.TALKED));
    }

    @Test
    void confusedStumbleDoesNotMoveOntoNpc() {
        GameSession game = game("#@..#");
        game.player().applyEffect(EffectType.CONFUSED, 3, 0);
        game.setRng(RandomStream.EFFECTS, new ScriptedRng(0, Direction.SOUTH_EAST.ordinal()));
        List<GameEvent.Type> events = new ArrayList<>();
        game.events().subscribe(event -> events.add(event.type()));

        CommandResult result = game.submit(new MoveCommand(Direction.EAST));

        assertTrue(result.performed());
        assertEquals(1, game.turn());
        assertEquals(new Position(1, 1), game.player().position());
        assertFalse(events.contains(GameEvent.Type.TALKED));
    }

    private static GameSession game(String playerRow) {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#####", playerRow, "#...#", "#####"), "Tester");
        game.contents().addNpc(new Npc(Npc.Role.ZOMBIE_KID, new Position(2, 2)));
        return game;
    }
}

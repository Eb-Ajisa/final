package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TeleporterArrivalTest {

    @Test
    void teleportingOntoGoldCollectsItAndReportsOtherItems() {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Room", "###########", "#@.......##", "###########"), "Tester");
        Position destination = new Position(8, 1);
        game.placeItem(destination, new Gold(7));
        game.placeItem(destination, new Food(Food.Kind.ENERGY_BAR, 1));
        int startingGold = game.player().gold();

        Traps.trigger(game, new Trap(Trap.Type.TELEPORTER, true));

        assertEquals(destination, game.player().position());
        assertEquals(startingGold + 7, game.player().gold());
        assertEquals(1, game.itemsAt(destination).size());
        assertTrue(game.itemsAt(destination).get(0) instanceof Food);
        assertTrue(game.messages().all().stream().anyMatch(entry -> entry.text().contains("energy bar")));
    }
}

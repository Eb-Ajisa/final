package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.Potion;
import org.junit.jupiter.api.Test;

class PickUpCommandTest {

    @Test
    void mergedPickupShowsTheExistingStackLetter() {
        GameSession game = newGame();
        Potion healing = game.player().inventory().ofType(Potion.class).get(0);
        int slot = game.player().inventory().indexOf(healing);
        int sizeBefore = game.player().inventory().size();
        game.contents().addItem(game.player().position(), new Potion(Potion.Kind.HEALING, 1));

        CommandResult result = game.submit(new PickUpCommand());

        assertTrue(result.performed());
        assertTrue(result.message().endsWith("(" + Inventory.letterFor(slot) + ")."));
        assertEquals(sizeBefore, game.player().inventory().size());
        assertEquals(2, healing.quantity());
    }

    @Test
    void newPickupShowsItsNewSlotLetter() {
        GameSession game = newGame();
        int newSlot = game.player().inventory().size();
        game.contents().addItem(game.player().position(), new Potion(Potion.Kind.POISON, 1));

        CommandResult result = game.submit(new PickUpCommand());

        assertTrue(result.performed());
        assertTrue(result.message().endsWith("(" + Inventory.letterFor(newSlot) + ")."));
        assertEquals(newSlot + 1, game.player().inventory().size());
    }

    private static GameSession newGame() {
        return new GameSession(7L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
    }
}

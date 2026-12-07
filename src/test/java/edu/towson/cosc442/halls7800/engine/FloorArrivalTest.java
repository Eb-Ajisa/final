package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class FloorArrivalTest {

    private GameSession newGame() {
        FixedFloorSource floors = new FixedFloorSource()
                .add("Hub", "#######", "#@..>.#", "#######")
                .add("Below", "#######", "#<....#", "#######");
        return new GameSession(7L, floors, "Tester");
    }

    @Test
    void returningToOccupiedStairsUsesNearbyFreeTile() {
        GameSession game = newGame();
        game.changeFloor(1);
        Position stairs = game.floor().entrance();
        FloorContents below = game.contents();
        game.changeFloor(0);
        below.addMonster(new Monster(MonsterType.GIANT_RAT, stairs, true));

        game.changeFloor(1);

        assertEquals(new Position(2, 1), game.player().position());
        assertFalse(game.player().position().equals(game.monsterAt(stairs).position()));
    }

    @Test
    void returningToStairsCollectsGoldAndReportsItems() {
        GameSession game = newGame();
        game.changeFloor(1);
        Position stairs = game.floor().entrance();
        FloorContents below = game.contents();
        game.changeFloor(0);
        below.addItem(stairs, new Gold(7));
        below.addItem(stairs, new Food(Food.Kind.ENERGY_BAR, 1));
        int startingGold = game.player().gold();

        game.changeFloor(1);

        assertEquals(stairs, game.player().position());
        assertEquals(startingGold + 7, game.player().gold());
        assertEquals(1, game.itemsAt(stairs).size());
        assertTrue(game.messages().all().stream().anyMatch(entry -> entry.text().contains("energy bar")));
    }

    @Test
    void arrivingBesideOccupiedStairsAppliesTerrainEffects() {
        GameSession game = newGame();
        game.changeFloor(1);
        Position stairs = game.floor().entrance();
        FloorContents below = game.contents();
        Position nearby = new Position(2, 1);
        game.floor().setTerrain(nearby, Terrain.TALL_GRASS);
        below.addFire(nearby, 3);
        game.changeFloor(0);
        below.addMonster(new Monster(MonsterType.GIANT_RAT, stairs, true));

        game.changeFloor(1);

        assertEquals(nearby, game.player().position());
        assertTrue(game.player().effects().has(EffectType.BURNING));
    }
}

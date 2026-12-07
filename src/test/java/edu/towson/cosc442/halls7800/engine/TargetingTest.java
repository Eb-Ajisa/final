package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class TargetingTest {

    @Test
    void wandCanReachOneTileFartherThanAPotion() {
        GameSession game = newGame();
        Monster monster = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(9, 1), true);
        game.addMonster(monster);
        Potion potion = new Potion(Potion.Kind.CONFUSION, 1);
        game.player().inventory().add(potion);

        CommandResult thrown = new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertFalse(thrown.performed());
        assertEquals(1, potion.quantity());

        Wand wand = new Wand(Wand.Kind.THROTTLING, 1);
        game.player().inventory().add(wand);
        CommandResult zapped = WandZapper.zap(game, wand);

        assertTrue(zapped.performed());
        assertEquals(0, wand.charges());
        assertTrue(monster.effects().has(EffectType.SLOWED));
    }

    @Test
    void potionStillReachesAVisibleMonsterAtItsRangeLimit() {
        GameSession game = newGame();
        Monster monster = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(8, 1), true);
        game.addMonster(monster);
        Potion potion = new Potion(Potion.Kind.CONFUSION, 1);
        game.player().inventory().add(potion);

        CommandResult thrown = new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertTrue(thrown.performed());
        assertTrue(monster.effects().has(EffectType.CONFUSED));
    }

    private static GameSession newGame() {
        return new GameSession(7L,
                new FixedFloorSource().add("Room", "############", "#@.........#", "############"), "Tester");
    }
}

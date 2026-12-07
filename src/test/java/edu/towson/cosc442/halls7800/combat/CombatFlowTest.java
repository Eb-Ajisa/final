package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatFlowTest {

    @Test
    void missedMeleeAttackIsReturnedAndReported() {
        GameSession game = new GameSession(9L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(2, 1), false);
        game.addMonster(rat);
        game.setRng(RandomStream.COMBAT, new ScriptedRng(99));

        AttackResult result = Combat.attack(game, game.player(), rat, false);

        assertFalse(result.hit());
        assertEquals(MonsterType.GIANT_RAT.maxHp(), rat.hp());
        assertTrue(game.messages().lastText().contains("miss"));
    }

    @Test
    void attacksWakeTheMonsterAndRecordItsDefeat() {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
        Position target = new Position(2, 1);
        Monster rat = new Monster(MonsterType.GIANT_RAT, target, true);
        game.addMonster(rat);
        game.setRng(RandomStream.COMBAT, new ScriptedRng(0, 0, 99, 0));

        AttackResult first = Combat.attackWith(game, game.player(), rat,
                AttackProfile.basic(100, 1, 1, 0, "hit"), false);

        assertTrue(first.hit());
        assertEquals(Monster.State.HUNTING, rat.state());
        assertEquals(game.player().position(), rat.lastKnownPlayerPosition());
        assertEquals(2, game.stats().damageDealt());

        AttackResult second = Combat.attackWith(game, game.player(), rat,
                AttackProfile.basic(100, 4, 4, 0, "hit"), false);

        assertTrue(second.killed());
        assertNull(game.monsterAt(target));
        assertEquals(6, game.stats().damageDealt());
        assertEquals(1, game.stats().totalKills());
        assertEquals(1, game.player().kills());
    }
}

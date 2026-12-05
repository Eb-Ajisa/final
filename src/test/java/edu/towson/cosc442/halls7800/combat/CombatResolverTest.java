package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatResolverTest {

    private final Player player = new Player("Tester", new Position(1, 1));
    private final Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);

    @Test
    void hitDealsRolledDamageMinusArmor() {
        // hit roll 10, no crit (50), damage roll index 3 -> 4, armor roll 1
        ScriptedRng rng = new ScriptedRng(10, 50, 3, 1);

        AttackResult result = CombatResolver.resolve(player, goblin, player.meleeAttack(), rng);

        assertTrue(result.hit());
        assertEquals(3, result.damage());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 3, goblin.hp());
    }

    @Test
    void hitChanceStaysWithinFiveAndNinetyFivePercent() {
        assertEquals(70, CombatResolver.hitChance(4, 4));
        assertEquals(5, CombatResolver.hitChance(0, 20));
        assertEquals(95, CombatResolver.hitChance(20, 0));
    }

    @Test
    void missedAttackLeavesDefenderUnharmed() {
        AttackProfile attack = AttackProfile.basic(0, 4, 4, 0, "hit");

        AttackResult result = CombatResolver.resolve(player, goblin, attack, new ScriptedRng(99));

        assertEquals(AttackResult.miss(), result);
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp(), goblin.hp());
    }

    @Test
    void criticalHitIgnoresArmor() {
        AttackProfile attack = AttackProfile.basic(6, 4, 4, 100, "hit");

        AttackResult result = CombatResolver.resolve(player, goblin, attack, new ScriptedRng(0, 0, 0));

        assertTrue(result.critical());
        assertEquals(6, result.damage());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 6, goblin.hp());
    }

    @Test
    void sleepingDefenderIsAlwaysHitCritically() {
        Monster sleepingGoblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), true);
        AttackProfile attack = AttackProfile.basic(0, 2, 2, 0, "hit");

        AttackResult result = CombatResolver.resolve(player, sleepingGoblin, attack, new ScriptedRng(0));

        assertTrue(result.hit());
        assertTrue(result.critical());
        assertEquals(3, result.damage());
    }

    @Test
    void immuneDefenderTakesNoDamage() {
        Monster dummy = new Monster(MonsterType.TRAINING_DUMMY, new Position(2, 1), false);
        AttackProfile poison = new AttackProfile(6, 4, 4, DamageType.POISON, 0,
                null, 0, 0, 0, "splash");

        AttackResult result = CombatResolver.resolve(player, dummy, poison, new ScriptedRng(0, 50, 0));

        assertTrue(result.hit());
        assertTrue(result.immune());
        assertEquals(0, result.damage());
        assertEquals(MonsterType.TRAINING_DUMMY.maxHp(), dummy.hp());
    }

    @Test
    void armorCannotReduceDamageBelowZero() {
        Monster armored = new Monster(MonsterType.STACK_OVERFLOW_CONSTRUCT, new Position(2, 1), false);
        AttackProfile weakHit = AttackProfile.basic(6, 1, 1, 0, "hit");

        AttackResult result = CombatResolver.resolve(player, armored, weakHit,
                new ScriptedRng(0, 50, 0, 5));

        assertTrue(result.hit());
        assertEquals(0, result.damage());
        assertEquals(MonsterType.STACK_OVERFLOW_CONSTRUCT.maxHp(), armored.hp());
    }
}

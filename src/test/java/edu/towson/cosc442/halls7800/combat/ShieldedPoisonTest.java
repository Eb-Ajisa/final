package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.UseItemCommand;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.quest.Conversations;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ShieldedPoisonTest {

    @Test
    void shieldingPotionBlocksPoisonWhenItAbsorbsTheWholeBite() {
        GameSession game = newGame();
        Player player = game.player();
        Potion potion = new Potion(Potion.Kind.SHIELDING, 1);
        player.inventory().add(potion);
        int slot = player.inventory().indexOf(potion);
        new UseItemCommand(slot).execute(game);

        assertEquals(12, player.effects().magnitude(EffectType.SHIELDED));
        int hpBefore = player.hp();
        AttackResult hit = poisonBite(player);
        assertEquals(4, hit.absorbed());
        assertEquals(0, hit.damage());
        assertEquals(hpBefore, player.hp());
        assertFalse(player.effects().has(EffectType.POISONED));
    }

    @Test
    void tigerBlessingBlocksPoisonWhenItAbsorbsTheWholeBite() {
        GameSession game = newGame();
        Player player = game.player();
        Conversations.talk(game, new Npc(Npc.Role.TIGER_STATUE, new Position(2, 1)));

        assertEquals(10, player.effects().magnitude(EffectType.SHIELDED));
        int hpBefore = player.hp();
        AttackResult hit = poisonBite(player);
        assertEquals(4, hit.absorbed());
        assertEquals(0, hit.damage());
        assertEquals(hpBefore, player.hp());
        assertFalse(player.effects().has(EffectType.POISONED));
    }

    @Test
    void partiallyAbsorbedBiteCanStillPoison() {
        Player player = new Player("Tester", new Position(1, 1));
        player.applyEffect(EffectType.SHIELDED, 10, 2);

        AttackResult hit = poisonBite(player);

        assertEquals(2, hit.absorbed());
        assertEquals(2, hit.damage());
        assertTrue(player.effects().has(EffectType.POISONED));
    }

    private static GameSession newGame() {
        return new GameSession(7L, new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
    }

    private static AttackResult poisonBite(Player defender) {
        // Keep armor out of the test so only the shield changes the bite's damage.
        defender.setWornArmor(null);
        Monster centipede = new Monster(MonsterType.LINKED_LIST_CENTIPEDE, new Position(2, 1), false);
        // Hit, no critical hit, 4 damage, and poison if damage gets through.
        return CombatResolver.resolve(centipede, defender, centipede.meleeAttack(),
                new ScriptedRng(0, 99, 2, 0));
    }
}

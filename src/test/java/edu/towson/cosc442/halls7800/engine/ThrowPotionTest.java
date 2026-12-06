package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import edu.towson.cosc442.halls7800.persist.SaveStore;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ThrowPotionTest {

    private static final Position TARGET = new Position(5, 1);

    @Test
    void successfulThrowUsesOneTurnAndOnePotionFromTheStack() {
        GameSession game = newGame(MonsterType.TRAINING_DUMMY, TARGET);
        Potion stack = new Potion(Potion.Kind.VITALITY, 2);
        game.player().inventory().add(stack);
        int slot = game.player().inventory().items().indexOf(stack);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertEquals(1, game.turn());
        assertEquals(1, stack.quantity());
        assertTrue(game.itemsAt(TARGET).isEmpty());
        assertFalse(game.identification().isKnown(Potion.Kind.VITALITY));
        assertTrue(game.messages().lastText().contains("wasted"));
        assertEquals(Monster.State.HUNTING, game.monsterAt(TARGET).state());
    }

    @Test
    void noVisibleTargetRefusesTheThrowWithoutUsingAPotionOrTurn() {
        GameSession game = newGame(null, TARGET);
        Potion stack = new Potion(Potion.Kind.POISON, 2);
        game.player().inventory().add(stack);
        int slot = game.player().inventory().items().indexOf(stack);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
        assertEquals(2, stack.quantity());
    }

    @Test
    void aWallBetweenThePlayerAndMonsterRefusesTheThrow() {
        GameSession game = newGame(MonsterType.OFF_BY_ONE_GOBLIN, TARGET);
        game.floor().setTerrain(new Position(3, 1), Terrain.WALL);
        game.refreshVisibility();
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(potion);

        CommandResult result = game.submit(new ThrowCommand(game.player().inventory().items().indexOf(potion)));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
        assertEquals(1, potion.quantity());
    }

    @Test
    void aMonsterBeyondMissileRangeRefusesTheThrow() {
        GameSession game = newGame(MonsterType.OFF_BY_ONE_GOBLIN, new Position(9, 1));
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(potion);

        CommandResult result = game.submit(new ThrowCommand(game.player().inventory().items().indexOf(potion)));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
        assertEquals(1, potion.quantity());
    }

    @Test
    void theClosestVisibleMonsterIsTheTarget() {
        GameSession game = newGame(MonsterType.OFF_BY_ONE_GOBLIN, TARGET);
        Position closer = new Position(3, 1);
        game.addMonster(new Monster(MonsterType.OFF_BY_ONE_GOBLIN, closer, true));

        throwPotion(game, Potion.Kind.POISON);

        assertTrue(game.monsterAt(closer).effects().has(EffectType.POISONED));
        assertFalse(game.monsterAt(TARGET).effects().has(EffectType.POISONED));
    }

    @Test
    void harmfulPotionsApplyTheirFullEffectsAndIdentifyThemselves() {
        Potion.Kind[] kinds = {Potion.Kind.POISON, Potion.Kind.CONFUSION, Potion.Kind.BLINDNESS,
                Potion.Kind.LIQUID_FIRE};
        EffectType[] effects = {EffectType.POISONED, EffectType.CONFUSED, EffectType.BLINDED,
                EffectType.BURNING};
        int[] durations = {6, 8, 10, 4};
        int[] strengths = {2, 0, 0, 2};

        for (int i = 0; i < kinds.length; i++) {
            GameSession game = newGame(MonsterType.OFF_BY_ONE_GOBLIN, TARGET);
            throwPotion(game, kinds[i]);

            assertEquals(durations[i], game.monsterAt(TARGET).effects().remaining(effects[i]), kinds[i].name());
            assertEquals(strengths[i], game.monsterAt(TARGET).effects().magnitude(effects[i]), kinds[i].name());
            assertTrue(game.identification().isKnown(kinds[i]), kinds[i].name());
            assertEquals(Monster.State.HUNTING, game.monsterAt(TARGET).state());
            assertEquals(game.player().position(), game.monsterAt(TARGET).lastKnownPlayerPosition());
            assertTrue(game.itemsAt(TARGET).isEmpty());
        }
    }

    @Test
    void poisonStacksUsingTheExistingEffectRule() {
        GameSession game = newGame(MonsterType.OFF_BY_ONE_GOBLIN, TARGET);

        throwPotion(game, Potion.Kind.POISON);
        throwPotion(game, Potion.Kind.POISON);

        assertEquals(6, game.monsterAt(TARGET).effects().remaining(EffectType.POISONED));
        assertEquals(4, game.monsterAt(TARGET).effects().magnitude(EffectType.POISONED));
    }

    @Test
    void everyBeneficialPotionIsWastedAndDoesNotBecomeIdentified() {
        for (Potion.Kind kind : Potion.Kind.values()) {
            if (!kind.isBeneficial()) {
                continue;
            }
            GameSession game = newGame(MonsterType.TRAINING_DUMMY, TARGET);
            boolean knownBefore = game.identification().isKnown(kind);

            throwPotion(game, kind);

            assertEquals(knownBefore, game.identification().isKnown(kind), kind.name());
            assertTrue(game.monsterAt(TARGET).effects().active().isEmpty(), kind.name());
            assertTrue(game.messages().lastText().contains("wasted"), kind.name());
        }
    }

    @Test
    void immunityAndWetStatusPreventEffectsAndIdentification() {
        GameSession poisonImmune = newGame(MonsterType.MEMORY_LEAK_OOZE, TARGET);
        throwPotion(poisonImmune, Potion.Kind.POISON);
        assertFalse(poisonImmune.monsterAt(TARGET).effects().has(EffectType.POISONED));
        assertFalse(poisonImmune.identification().isKnown(Potion.Kind.POISON));

        GameSession fireImmune = newGame(MonsterType.FIREWALL_ELEMENTAL, TARGET);
        fireImmune.floor().setTerrain(TARGET, Terrain.TALL_GRASS);
        fireImmune.refreshVisibility();
        throwPotion(fireImmune, Potion.Kind.LIQUID_FIRE);
        assertFalse(fireImmune.monsterAt(TARGET).effects().has(EffectType.BURNING));
        assertFalse(fireImmune.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertTrue(fireImmune.contents().fireAt(TARGET) > 0);

        GameSession wet = newGame(MonsterType.OFF_BY_ONE_GOBLIN, TARGET);
        wet.monsterAt(TARGET).applyEffect(EffectType.WET, 5, 0);
        throwPotion(wet, Potion.Kind.LIQUID_FIRE);
        assertFalse(wet.monsterAt(TARGET).effects().has(EffectType.BURNING));
        assertFalse(wet.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void aBlockedPotionFallsShortWithoutAffectingTheMonster() {
        Position distantTarget = new Position(6, 1);
        GameSession game = newGame(MonsterType.OFF_BY_ONE_GOBLIN, distantTarget);
        game.floor().setTerrain(new Position(4, 1), Terrain.CHASM);
        game.refreshVisibility();

        throwPotion(game, Potion.Kind.POISON);

        assertFalse(game.monsterAt(distantTarget).effects().has(EffectType.POISONED));
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(game.itemsAt(new Position(3, 1)).isEmpty());
        assertTrue(game.messages().lastText().contains("falls short"));
    }

    @Test
    void liquidFireIgnitesGrassWhereItShatters() {
        GameSession game = newGame(MonsterType.OFF_BY_ONE_GOBLIN, TARGET);
        game.floor().setTerrain(TARGET, Terrain.TALL_GRASS);
        game.refreshVisibility();

        throwPotion(game, Potion.Kind.LIQUID_FIRE);

        assertTrue(game.contents().fireAt(TARGET) > 0);
        assertTrue(game.monsterAt(TARGET).effects().has(EffectType.BURNING));
    }

    @Test
    void dartsStillLandOnTheFloor() {
        GameSession game = newGame(MonsterType.TRAINING_DUMMY, TARGET);
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 2);
        game.player().inventory().add(darts);
        int slot = game.player().inventory().items().indexOf(darts);

        new ThrowCommand(slot).execute(game);

        assertEquals(1, darts.quantity());
        assertEquals(1, game.itemsAt(TARGET).size());
        assertTrue(game.itemsAt(TARGET).get(0) instanceof ThrownWeapon);
    }

    @Test
    void potionThrowSavesAndReplaysTheSameState(@TempDir Path saveDirectory) {
        GameSession original = gameReadyToThrow();
        Potion stack = original.player().inventory().ofType(Potion.class).stream()
                .filter(p -> p.kind() == Potion.Kind.CONFUSION).findFirst().orElseThrow();
        int slot = original.player().inventory().items().indexOf(stack);
        original.submit(new ThrowCommand(slot));

        SaveStore store = new SaveStore(saveDirectory);
        store.saveRun(RunRecord.of(original));
        RunRecord saved = store.loadRun().orElseThrow();
        GameSession restored = gameReadyToThrow();
        for (String action : saved.actions()) {
            CommandCodec.apply(restored, action);
        }

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.render(), restored.render());
        assertEquals(original.monsterAt(TARGET).state(), restored.monsterAt(TARGET).state());
        assertEquals(original.monsterAt(TARGET).effects().remaining(EffectType.CONFUSED),
                restored.monsterAt(TARGET).effects().remaining(EffectType.CONFUSED));
        assertEquals(1, restored.player().inventory().ofType(Potion.class).stream()
                .filter(p -> p.kind() == Potion.Kind.CONFUSION).findFirst().orElseThrow().quantity());
        assertEquals(original.identification().knownPotions(), restored.identification().knownPotions());
        assertEquals(saved.actions(), restored.recording());
        assertTrue(restored.itemsAt(TARGET).isEmpty());
    }

    private static void throwPotion(GameSession game, Potion.Kind kind) {
        Potion potion = new Potion(kind, 1);
        game.player().inventory().add(potion);
        Potion stack = game.player().inventory().ofType(Potion.class).stream()
                .filter(p -> p.kind() == kind).findFirst().orElseThrow();
        int slot = game.player().inventory().items().indexOf(stack);
        new ThrowCommand(slot).execute(game);
    }

    private static GameSession gameReadyToThrow() {
        GameSession game = newGame(MonsterType.TRAINING_DUMMY, TARGET);
        game.player().inventory().add(new Potion(Potion.Kind.CONFUSION, 2));
        return game;
    }

    private static GameSession newGame(MonsterType type, Position target) {
        GameSession game = new GameSession(42L,
                new FixedFloorSource().add("Room", "###########", "#@........#", "###########"),
                "Tester");
        if (type != null) {
            game.addMonster(new Monster(type, target, true));
        }
        return game;
    }
}

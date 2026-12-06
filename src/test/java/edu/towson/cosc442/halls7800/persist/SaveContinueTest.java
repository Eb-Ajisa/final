package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.CommandCodec;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.StairsCommand;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaveContinueTest {

    private static final Position SNARE_POSITION = new Position(2, 1);
    private static final Position MONSTER_POSITION = new Position(4, 1);

    @Test
    void saveAfterSnareRestoresTheSameRun(@TempDir Path saveDirectory) {
        GameSession original = newGame();
        original.submit(new MoveCommand(Direction.EAST));
        original.submit(StairsCommand.descend());
        original.submit(new MoveCommand(Direction.EAST));
        original.submit(new MoveCommand(Direction.EAST));
        original.submit(StairsCommand.descend());
        assertEquals(2, original.depth());

        original.submit(new MoveCommand(Direction.EAST));
        assertEquals(SNARE_POSITION, original.player().position());
        assertTrue(original.player().effects().has(EffectType.STUNNED));

        int turnBefore = original.turn();
        int actionsBefore = original.recording().size();
        original.submit(new MoveCommand(Direction.EAST));
        assertEquals(SNARE_POSITION, original.player().position());
        assertEquals(turnBefore + 1, original.turn());
        assertEquals(actionsBefore + 1, original.recording().size());

        original.submit(new MoveCommand(Direction.EAST));
        for (int attempt = 0; attempt < 20 && original.monsterAt(MONSTER_POSITION) != null; attempt++) {
            original.submit(new MoveCommand(Direction.EAST));
        }
        assertNull(original.monsterAt(MONSTER_POSITION));
        original.submit(new MoveCommand(Direction.EAST));
        assertEquals(MONSTER_POSITION, original.player().position());
        assertTrue(original.player().hp() < original.player().maxHp());

        SaveStore store = new SaveStore(saveDirectory);
        store.saveRun(RunRecord.of(original));
        RunRecord saved = store.loadRun().orElseThrow();
        assertEquals(61L, saved.seed());
        assertEquals(Difficulty.GRADUATE, saved.difficulty());

        GameSession restored = newGame();
        for (String action : saved.actions()) {
            CommandCodec.apply(restored, action);
        }

        assertEquals(original.depth(), restored.depth());
        assertEquals(original.turn(), restored.turn());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.player().hp(), restored.player().hp());
        assertFalse(restored.player().effects().has(EffectType.STUNNED));
        assertNull(restored.monsterAt(MONSTER_POSITION));
        assertEquals(original.render(), restored.render());
    }

    private static GameSession newGame() {
        FixedFloorSource floors = new FixedFloorSource() {
            @Override
            public FloorContents populate(Floor floor) {
                FloorContents contents = new FloorContents();
                if (floor.depth() == 2) {
                    contents.addTrap(SNARE_POSITION, new Trap(Trap.Type.SNARE, true));
                    contents.addTrap(new Position(3, 1), new Trap(Trap.Type.POISON_NEEDLE, true));
                    Monster dummy = new Monster(MonsterType.TRAINING_DUMMY, MONSTER_POSITION, true);
                    dummy.setMaxHp(1);
                    contents.addMonster(dummy);
                }
                return contents;
            }
        };
        floors.add("Atrium", "#####", "#@>.#", "#####")
                .add("Floor 1", "#####", "#<.>#", "#####")
                .add("Floor 2", "#######", "#<....#", "#######");
        return new GameSession(61L, floors, "Tester", Difficulty.GRADUATE);
    }
}

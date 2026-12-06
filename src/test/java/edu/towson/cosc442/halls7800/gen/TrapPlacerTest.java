package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapPlacerTest {

    @Test
    void trapdoorsCannotAppearOnGuardianFloorsOrTheFloorBeforeThem() {
        for (int depth : new int[] {2, 3, 5, 6, 8, 9}) {
            assertEquals(0, TrapPlacer.tableFor(depth).weightOf(Trap.Type.TRAPDOOR),
                    "depth " + depth);
        }
        assertTrue(TrapPlacer.tableFor(1).weightOf(Trap.Type.TRAPDOOR) > 0);
    }
}

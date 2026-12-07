package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Position;

/** Shared target selection for thrown items and wands. */
final class Targeting {

    private Targeting() {
    }

    /** Returns the nearest visible monster with a clear line, within the given range. */
    static Monster nearestVisibleMonster(GameSession session, int range) {
        Position from = session.player().position();
        Monster best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Monster monster : session.monsters()) {
            int distance = from.distanceTo(monster.position());
            if (distance <= range && distance < bestDistance
                    && session.currentFloor().isVisible(monster.position())
                    && LineOfSight.isClear(session.floor(), from, monster.position())) {
                best = monster;
                bestDistance = distance;
            }
        }
        return best;
    }
}

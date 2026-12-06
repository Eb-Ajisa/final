package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void countsItemsInsideStacksForEachQuestItemKind() {
        Inventory pack = new Inventory();
        pack.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1));
        pack.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 2));
        pack.add(new QuestItem(QuestItem.Kind.DIPLOMA, 1));

        assertEquals(2, pack.size());
        assertEquals(3, QuestLog.countQuestItems(pack, QuestItem.Kind.REQUIREMENTS_PAGE));
        assertEquals(1, QuestLog.countQuestItems(pack, QuestItem.Kind.DIPLOMA));
    }

    @Test
    void threeStackedPagesCanBeTurnedInToTheArchivist() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource().add("Hub", "#####", "#@..#", "#####"), "Tester");
        Npc archivist = new Npc(Npc.Role.ARCHIVIST, new Position(2, 1));
        Conversations.talk(game, archivist);
        game.player().inventory().add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1));
        game.player().inventory().add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 2));

        game.quests().update(game);
        assertEquals(3, game.quests().get(Quest.Id.LOST_REQUIREMENTS).progress());
        assertEquals(Quest.State.READY, game.quests().state(Quest.Id.LOST_REQUIREMENTS));

        int goldBefore = game.player().gold();
        String reply = Conversations.talk(game, archivist);

        assertTrue(reply.contains("All three pages"));
        assertEquals(Quest.State.COMPLETED, game.quests().state(Quest.Id.LOST_REQUIREMENTS));
        assertEquals(0, QuestLog.countQuestItems(game.player().inventory(), QuestItem.Kind.REQUIREMENTS_PAGE));
        assertEquals(goldBefore + Conversations.REQUIREMENTS_GOLD, game.player().gold());
    }
}

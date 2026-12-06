package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import java.util.List;
import org.junit.jupiter.api.Test;

class ShopPurchaseTest {

    @Test
    void fullPackRefusesArmorWithoutTakingGoldOrStock() {
        GameSession game = newGame();
        Inventory pack = game.player().inventory();
        fillPack(pack);
        Shop shop = game.shop();
        int armorIndex = findArmor(shop);
        Item armor = shop.stock().get(armorIndex);
        int goldBefore = game.player().gold();
        List<Item> stockBefore = List.copyOf(shop.stock());
        List<Item> packBefore = List.copyOf(pack.items());
        List<Item> floorBefore = List.copyOf(game.itemsAt(game.player().position()));

        String message = game.buy(armorIndex);

        assertTrue(message.contains("pack's full"));
        assertEquals(goldBefore, game.player().gold());
        assertEquals(stockBefore, shop.stock());
        assertEquals(packBefore, pack.items());
        assertEquals(floorBefore, game.itemsAt(game.player().position()));
        assertFalse(pack.contains(armor));
    }

    @Test
    void fullPackCanStillBuyPotionThatStacks() {
        GameSession game = newGame();
        Inventory pack = game.player().inventory();
        pack.add(new Potion(Potion.Kind.HEALING, 1));
        fillPack(pack);
        Shop shop = game.shop();
        int potionIndex = findHealingPotion(shop);
        Potion owned = (Potion) pack.items().stream()
                .filter(item -> item instanceof Potion p && p.kind() == Potion.Kind.HEALING)
                .findFirst().orElseThrow();
        int quantityBefore = owned.quantity();
        int goldBefore = game.player().gold();
        int price = Shop.buyPrice(shop.stock().get(potionIndex));
        int stockSizeBefore = shop.stock().size();

        String message = game.buy(potionIndex);

        assertTrue(message.startsWith("You buy"));
        assertEquals(quantityBefore + 1, owned.quantity());
        assertEquals(goldBefore - price, game.player().gold());
        assertEquals(stockSizeBefore - 1, shop.stock().size());
        assertEquals(Inventory.DEFAULT_CAPACITY, pack.size());
    }

    private static GameSession newGame() {
        GameSession game = new GameSession(11L,
                new FixedFloorSource().add("Hub", "#####", "#@..#", "#####"),
                "Tester", Difficulty.FRESHMAN);
        game.player().addGold(1000);
        game.openShop();
        return game;
    }

    private static void fillPack(Inventory pack) {
        while (pack.size() < Inventory.DEFAULT_CAPACITY) {
            pack.add(new Armor(Armor.Kind.LEATHER, 0, true));
        }
    }

    private static int findArmor(Shop shop) {
        for (int i = 0; i < shop.stock().size(); i++) {
            if (shop.stock().get(i) instanceof Armor) {
                return i;
            }
        }
        throw new AssertionError("Shop should stock armor");
    }

    private static int findHealingPotion(Shop shop) {
        for (int i = 0; i < shop.stock().size(); i++) {
            if (shop.stock().get(i) instanceof Potion p && p.kind() == Potion.Kind.HEALING) {
                return i;
            }
        }
        throw new AssertionError("Shop should stock a healing potion");
    }
}

package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class HelpLayoutTest {

    @Test
    void helpAndSymbolsRemainReachableInASmallWindow() {
        List<List<String>> pages = GameView.helpPages(330, 350);
        String allHelp = String.join(" ", pages.stream().flatMap(List::stream).toList());

        assertTrue(pages.size() > 1);
        assertTrue(pages.stream().allMatch(page -> page.size() <= 12));
        assertTrue(allHelp.contains("Save and quit to title"));
        assertTrue(SymbolLegend.pageCount(330, 350) > 1);
    }
}

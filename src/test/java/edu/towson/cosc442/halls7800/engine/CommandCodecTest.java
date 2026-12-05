package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CommandCodecTest {

    @Test
    void validCommandAndMenuTokensStillDecode() {
        for (String token : new String[] {"M:NORTH", "X:*", "X:EAST", "R:2", "U:3", "T:4"}) {
            assertEquals(token, CommandCodec.decode(token).encode());
        }
        assertNull(CommandCodec.decode("BUY:3"));
    }

    @Test
    void missingCommandArgumentsAreReportedAsMalformedTokens() {
        for (String token : new String[] {"M", "M:", "X", "R", "U", "T"}) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                    () -> CommandCodec.decode(token));
            assertTrue(error.getMessage().contains("Malformed token '" + token + "'"));
        }
    }

    @Test
    void nullTokenIsReportedAsMalformed() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> CommandCodec.decode(null));
        assertEquals("Malformed token 'null'", error.getMessage());
    }
}

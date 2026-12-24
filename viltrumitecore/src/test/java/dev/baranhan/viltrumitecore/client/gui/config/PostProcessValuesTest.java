package dev.baranhan.viltrumitecore.client.gui.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PostProcessValuesTest {
   @Test void invalidAndNonfiniteAreRejected() {
      for (String invalid : new String[]{"", ".", "-", "NaN", "Infinity", "-1"}) {
         assertThrows(NumberFormatException.class, () -> PostProcessConfigScreen.parseMultiplier(invalid, false));
      }
      assertThrows(NumberFormatException.class, () -> PostProcessConfigScreen.parseMultiplier("1.1", true));
      assertEquals(0.0f, PostProcessConfigScreen.parseMultiplier("0", true));
      assertEquals(1.0f, PostProcessConfigScreen.parseMultiplier("1", true));
      assertEquals(3.0f, PostProcessConfigScreen.parseMultiplier("3", false));
   }
}

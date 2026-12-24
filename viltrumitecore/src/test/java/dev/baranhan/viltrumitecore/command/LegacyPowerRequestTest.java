package dev.baranhan.viltrumitecore.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import dev.baranhan.viltrumitecore.hero.HeroId;
import org.junit.jupiter.api.Test;

class LegacyPowerRequestTest {
   @Test
   void normalLegacySwitchesAndRepeatedCommands() {
      assertEquals(LegacyPowerRequest.Decision.CHANGE, LegacyPowerRequest.decide(HeroId.HUMAN, true));
      assertEquals(LegacyPowerRequest.Decision.CHANGE, LegacyPowerRequest.decide(HeroId.HOMELANDER, false));
      assertEquals(LegacyPowerRequest.Decision.ALREADY, LegacyPowerRequest.decide(HeroId.HUMAN, false));
      assertEquals(LegacyPowerRequest.Decision.ALREADY, LegacyPowerRequest.decide(HeroId.HOMELANDER, true));
      assertEquals(LegacyPowerRequest.Decision.CHANGE, LegacyPowerRequest.decide(HeroId.VILTRUMITE, true));
      assertEquals(LegacyPowerRequest.Decision.CHANGE, LegacyPowerRequest.decide(HeroId.VILTRUMITE, false));
   }

   @Test
   void otherHeroesAreNeverChangedByTheLegacyCommands() {
      for (HeroId current : HeroId.values()) {
         if (current == HeroId.HUMAN || current == HeroId.HOMELANDER || current == HeroId.VILTRUMITE) {
            continue;
         }
         assertEquals(LegacyPowerRequest.Decision.OTHER_HERO, LegacyPowerRequest.decide(current, true));
         assertEquals(LegacyPowerRequest.Decision.OTHER_HERO, LegacyPowerRequest.decide(current, false));
      }
   }
}

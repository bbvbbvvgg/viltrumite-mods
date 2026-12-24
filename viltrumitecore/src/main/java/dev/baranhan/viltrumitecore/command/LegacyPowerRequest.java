package dev.baranhan.viltrumitecore.command;

import dev.baranhan.viltrumitecore.hero.HeroId;

/** Legacy power commands may only switch the human/Homelander identity. */
final class LegacyPowerRequest {
   enum Decision { CHANGE, ALREADY, OTHER_HERO }

   private LegacyPowerRequest() {}

   static Decision decide(HeroId current, boolean enable) {
      HeroId requested = HeroId.legacySet(current, enable);
      if (requested != current) {
         return Decision.CHANGE;
      }
      return current == HeroId.fromLegacyBoolean(enable) ? Decision.ALREADY : Decision.OTHER_HERO;
   }
}

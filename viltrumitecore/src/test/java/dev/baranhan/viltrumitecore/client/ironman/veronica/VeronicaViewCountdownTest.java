package dev.baranhan.viltrumitecore.client.ironman.veronica;

import dev.baranhan.viltrumitecore.hero.ironman.mark.*;
import dev.baranhan.viltrumitecore.hero.ironman.veronica.VeronicaView;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VeronicaViewCountdownTest {
   @Test void repairBecomesAvailableWhenCooldownEnds() {
      MarkId id = MarkId.values()[0];
      int n = MarkId.count();
      int[] location = new int[n], cooldown = new int[n];
      float[] durability = new float[n];
      location[id.ordinal()] = MarkLocation.STORED.ordinal();
      cooldown[id.ordinal()] = 24;
      VeronicaView view = new VeronicaView(location, durability, cooldown, -1, 24, 100);
      assertFalse(view.elapsed(23).choosable(id));
      VeronicaView ready = view.elapsed(24);
      assertTrue(ready.choosable(id));
      assertEquals(0, ready.hulkbuster());
      assertEquals(76, ready.podTicksLeft());
      assertEquals(24, view.cooldown(id));
      assertEquals(0, view.durability(id));
   }

   @Test void sentinelStatesAreNotCountdowns() {
      VeronicaView view = new VeronicaView(new int[0], new float[0], new int[0], -1, VeronicaView.HULKBUSTER_ON, VeronicaView.POD_STAYS);
      assertEquals(VeronicaView.HULKBUSTER_ON, view.elapsed(100).hulkbuster());
      assertEquals(VeronicaView.POD_STAYS, view.elapsed(100).podTicksLeft());
   }
}

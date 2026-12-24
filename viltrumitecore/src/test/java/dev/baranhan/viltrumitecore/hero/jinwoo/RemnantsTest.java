package dev.baranhan.viltrumitecore.hero.jinwoo;

import static org.junit.jupiter.api.Assertions.*;
import dev.baranhan.viltrumitecore.entity.jinwoo.ShadowKind;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class RemnantsTest {
   private static Remnants.Remnant soul(int id, double x, UUID owner) {
      return new Remnants.Remnant(id, new Vec3(x, 0, 0), ShadowKind.INFANTRY, JinwooRules.tierOf(20, false), owner);
   }

   @Test
   void oldHeldSoulSurvivesCapacityAndForeignSoulIsNotChosen() {
      UUID self = UUID.randomUUID(), other = UUID.randomUUID();
      Remnants.Remnant held = soul(1, 0, self);
      held.busy = true;
      Remnants.Remnant foreign = soul(2, 1, other);
      Remnants.Remnant own = soul(3, 5, self);
      var list = List.of(held, foreign, own);
      assertSame(foreign, Remnants.oldestFree(list));
      assertNull(Remnants.oldestFree(List.of(held)));
      assertSame(own, Remnants.nearest(list, Vec3.ZERO, 10, self));
      assertSame(foreign, Remnants.nearest(list, Vec3.ZERO, 10, other));
      assertNull(Remnants.nearest(list, Vec3.ZERO, 3, self));
   }

   @Test
   void cancelReleasesTheHeldObjectWithoutLookingItUpInTheCurrentLevel() {
      Remnants.Remnant held = soul(1, 0, UUID.randomUUID());
      held.busy = true;
      JinwooState state = new JinwooState();
      state.extractRemnant = held;
      state.extractReplaceElite = true;
      assertSame(held, state.releaseExtraction());
      assertFalse(held.busy);
      assertNull(state.extractRemnant);
      assertFalse(state.extractReplaceElite);
      assertNull(state.releaseExtraction());
   }
}

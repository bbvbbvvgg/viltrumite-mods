package dev.baranhan.viltrumitecore.hero.thor;

import static org.junit.jupiter.api.Assertions.*;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ThorHandsTest {
   @BeforeAll static void bootstrap() {
      SharedConstants.tryDetectVersion();
      Bootstrap.bootStrap();
   }
   @Test void offhandCanBeFreedIntoHotbarWithoutChangingSelectedSlot() {
      NonNullList<ItemStack> items = NonNullList.withSize(36, ItemStack.EMPTY);
      for (int i = 9; i < items.size(); i++) items.set(i, new ItemStack(Items.STONE));
      assertEquals(0, ThorHands.emptyInventorySlot(items));
      items.set(12, ItemStack.EMPTY);
      assertEquals(12, ThorHands.emptyInventorySlot(items), "prefer the backpack");
      for (int i = 0; i < items.size(); i++) items.set(i, new ItemStack(Items.STONE));
      assertEquals(-1, ThorHands.emptyInventorySlot(items));
   }
}

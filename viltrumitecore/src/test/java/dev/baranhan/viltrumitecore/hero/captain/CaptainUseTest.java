package dev.baranhan.viltrumitecore.hero.captain;

import static org.junit.jupiter.api.Assertions.*;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CaptainUseTest {
   @BeforeAll static void bootstrap() {
      SharedConstants.tryDetectVersion();
      Bootstrap.bootStrap();
   }
   @Test void inertVanillaItemsDoNotStealCombatButRealUsesDo() {
      assertFalse(CaptainUse.usable(ItemStack.EMPTY, false));
      assertFalse(CaptainUse.usable(new ItemStack(Items.STICK), false));
      assertFalse(CaptainUse.usable(new ItemStack(Items.STICK), true));
      assertTrue(CaptainUse.usable(new ItemStack(Items.BREAD), false));
      assertTrue(CaptainUse.usable(new ItemStack(Items.BOW), false));
      assertTrue(CaptainUse.usable(new ItemStack(Items.STONE), true));
      assertTrue(CaptainUse.usable(new ItemStack(Items.IRON_AXE), true));
   }
}

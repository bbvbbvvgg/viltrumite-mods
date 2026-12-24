package dev.baranhan.viltrumitecore.hero.ghostrider;

import static org.junit.jupiter.api.Assertions.*;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

class PenanceLedgerTest {
   @Test void mobPressureNeverErasesPlayersEvenAfterReload() {
      UUID player = new UUID(1, 0);
      PenanceLedger ledger = new PenanceLedger();
      ledger.addHarm(player, true, 70.0F);
      for (int i = 0; i <= PenanceLedger.MAX_MOB_ENTRIES; i++) ledger.addHarm(new UUID(2, i), false, 10.0F);
      assertEquals(70.0F, ledger.recorded(player).harm());
      assertEquals(0.0F, ledger.recorded(new UUID(2, 0)).harm(), "oldest mob evicted");
      ledger = PenanceLedger.load(ledger.save(new CompoundTag()));
      ledger.addHarm(new UUID(3, 0), false, 10.0F);
      assertEquals(70.0F, ledger.recorded(player).harm());
      assertEquals(10.0F, ledger.recorded(new UUID(3, 0)).harm());
   }
   @Test void legacyUnknownSoulIsNotDiscardedOnMigration() {
      UUID old = new UUID(8, 8);
      CompoundTag soul = new CompoundTag(); soul.putUUID("Id", old); soul.putFloat("Harm", 75.0F);
      ListTag list = new ListTag(); list.add(soul);
      CompoundTag root = new CompoundTag(); root.put("Souls", list);
      PenanceLedger ledger = PenanceLedger.load(root);
      for (int i = 0; i <= PenanceLedger.MAX_MOB_ENTRIES; i++) ledger.addHarm(new UUID(2, i), false, 10.0F);
      assertEquals(75.0F, ledger.recorded(old).harm());
      ledger.addHarm(old, true, 5.0F);
      assertEquals(80.0F, PenanceLedger.load(ledger.save(new CompoundTag())).recorded(old).harm());
   }
}

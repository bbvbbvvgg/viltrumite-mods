package dev.baranhan.viltrumitecore.hero.ghostrider;

import dev.baranhan.viltrumitecore.entity.Bystander;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The record the Penance Stare reads: only deeds that really happened. A player's kills come from his vanilla
 * statistics (players killed; villagers, traders, allays and city folk killed); everything else - a mob's kills, the
 * pets a player killed, the damage anyone dealt to players and innocents - is journaled here from the death and damage
 * events since the mod first saw them (saved with the world). Killing monsters is no sin. No record, no sin.
 */
public final class PenanceLedger extends SavedData {
   private static final String DATA = "viltrumitecore_penance";
   /** Mob deeds are bounded separately; players' deeds must not be lost to transient mobs. */
   static final int MAX_MOB_ENTRIES = 4096;

   /** One soul's record. */
   public record Deeds(int playerKills, int innocentKills, float harm) {
      public static final Deeds NONE = new Deeds(0, 0, 0.0F);

      public int sins() {
         return GhostRiderRules.sins(this.playerKills, this.innocentKills, this.harm);
      }

      public boolean innocent() {
         return this.sins() <= 0;
      }
   }

   private static final class Entry {
      int playerKills;
      int innocentKills;
      float harm;
   }

   // Old saves lack a soul-kind marker. Keep those unknown UUIDs safe until the entity is seen and classified.
   private final Map<UUID, Entry> persistent = new HashMap<>();
   private final Map<UUID, Entry> mobs = new LinkedHashMap<>(16, 0.75F, true);

   public PenanceLedger() {
   }

   public static PenanceLedger load(CompoundTag tag) {
      PenanceLedger ledger = new PenanceLedger();
      ListTag list = tag.getList("Souls", Tag.TAG_COMPOUND);
      for (int i = 0; i < list.size(); i++) {
         CompoundTag c = list.getCompound(i);
         if (!c.hasUUID("Id")) {
            continue;
         }
         Entry e = new Entry();
         e.playerKills = c.getInt("Players");
         e.innocentKills = c.getInt("Innocents");
         e.harm = c.getFloat("Harm");
         // Never evict an unidentified entry from a pre-fix world: it may belong to an offline player.
         UUID id = c.getUUID("Id");
         if (!c.contains("Persistent", Tag.TAG_BYTE) || c.getBoolean("Persistent")) {
            ledger.persistent.put(id, e);
         } else {
            ledger.mobs.put(id, e);
            ledger.trimMobs();
         }
      }
      return ledger;
   }

   @Override
   public CompoundTag save(CompoundTag tag) {
      ListTag list = new ListTag();
      saveEntries(list, this.persistent, true);
      saveEntries(list, this.mobs, false);
      tag.put("Souls", list);
      return tag;
   }

   private static void saveEntries(ListTag list, Map<UUID, Entry> entries, boolean keep) {
      for (Map.Entry<UUID, Entry> en : entries.entrySet()) {
         CompoundTag c = new CompoundTag();
         c.putUUID("Id", en.getKey());
         c.putInt("Players", en.getValue().playerKills);
         c.putInt("Innocents", en.getValue().innocentKills);
         c.putFloat("Harm", en.getValue().harm);
         c.putBoolean("Persistent", keep);
         list.add(c);
      }
   }

   @Nullable
   public static PenanceLedger get(@Nullable MinecraftServer server) {
      if (server == null) {
         return null;
      }
      ServerLevel overworld = server.overworld();
      return overworld == null ? null : overworld.getDataStorage().computeIfAbsent(PenanceLedger::load, PenanceLedger::new, DATA);
   }

   /** Innocents: villagers and traders, city folk, tamed pets, allays. */
   public static boolean innocent(LivingEntity e) {
      return e instanceof AbstractVillager || Bystander.is(e) || e instanceof TamableAnimal pet && pet.isTame() || e instanceof Allay;
   }

   private void trimMobs() {
      while (this.mobs.size() > MAX_MOB_ENTRIES) {
         var it = this.mobs.keySet().iterator();
         it.next();
         it.remove(); // oldest recently touched mob, never a player
      }
   }

   private Entry entry(UUID id, boolean player) {
      Map<UUID, Entry> target = player ? this.persistent : this.mobs;
      Map<UUID, Entry> source = player ? this.mobs : this.persistent;
      Entry old = source.remove(id);
      Entry result = target.computeIfAbsent(id, k -> old != null ? old : new Entry());
      this.trimMobs();
      return result;
   }

   // Pure storage seam so a world-save regression can fill the journal without spawning thousands of mobs.
   void addHarm(UUID id, boolean player, float amount) {
      this.entry(id, player).harm += amount;
      this.setDirty();
   }

   Deeds recorded(UUID id) {
      Entry e = this.persistent.get(id);
      if (e == null) {
         e = this.mobs.get(id);
      }
      return e == null ? Deeds.NONE : new Deeds(e.playerKills, e.innocentKills, e.harm);
   }

   /** Damage dealt (after armor) by {@code attacker} to a player or an innocent. */
   public void recordHarm(LivingEntity attacker, LivingEntity victim, float amount) {
      if (attacker == victim || amount <= 0.0F || !(victim instanceof Player || innocent(victim))) {
         return;
      }
      this.addHarm(attacker.getUUID(), attacker instanceof Player, Math.min(amount, Math.max(0.0F, victim.getHealth())));
   }

   /** A death: count the killer's kill (players' own kills of players and villagers are already in their stats). */
   public void recordDeath(@Nullable LivingEntity killer, LivingEntity victim) {
      if (killer != null && killer != victim) {
         boolean victimPlayer = victim instanceof Player;
         boolean victimInnocent = innocent(victim);
         if (victimPlayer || victimInnocent) {
            boolean inStats = killer instanceof Player && (victimPlayer || statCounted(victim));
            if (!inStats) {
               Entry e = this.entry(killer.getUUID(), killer instanceof Player);
               if (victimPlayer) {
                  e.playerKills++;
               } else {
                  e.innocentKills++;
               }
               this.setDirty();
            }
         }
      }
      if (!(victim instanceof Player)) {
         boolean removed = this.mobs.remove(victim.getUUID()) != null;
         removed |= this.persistent.remove(victim.getUUID()) != null;
         if (removed) {
            this.setDirty();
         }
      }
   }

   /** Innocents a player's vanilla kill statistics already count. */
   private static boolean statCounted(LivingEntity victim) {
      EntityType<?> type = victim.getType();
      return type == EntityType.VILLAGER || type == EntityType.WANDERING_TRADER || type == EntityType.ALLAY
         || type == dev.baranhan.viltrumitecore.entity.ViltrumiteEntities.CITIZEN.get();
   }

   /** Everything known about {@code soul}: the journal plus, for a player, his statistics. */
   public Deeds deeds(LivingEntity soul) {
      Deeds recorded = this.recorded(soul.getUUID());
      int players = recorded.playerKills();
      int innocents = recorded.innocentKills();
      float harm = recorded.harm();
      if (soul instanceof ServerPlayer player) {
         var stats = player.getStats();
         players += stats.getValue(Stats.CUSTOM.get(Stats.PLAYER_KILLS));
         innocents += stats.getValue(Stats.ENTITY_KILLED.get(EntityType.VILLAGER));
         innocents += stats.getValue(Stats.ENTITY_KILLED.get(EntityType.WANDERING_TRADER));
         innocents += stats.getValue(Stats.ENTITY_KILLED.get(EntityType.ALLAY));
         innocents += stats.getValue(Stats.ENTITY_KILLED.get(dev.baranhan.viltrumitecore.entity.ViltrumiteEntities.CITIZEN.get()));
      }
      return new Deeds(players, innocents, harm);
   }
}

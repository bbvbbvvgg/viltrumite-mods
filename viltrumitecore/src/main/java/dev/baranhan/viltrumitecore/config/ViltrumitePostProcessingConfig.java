package dev.baranhan.viltrumitecore.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.io.IOException;
import net.minecraftforge.fml.loading.FMLPaths;

public class ViltrumitePostProcessingConfig {
   /** Local cinematic world-cut shake, 0 disables. Other heroes retain their old cap. */
   public float reinhardWorldCutShake = 1.0F;
   public float punchShakeMultiplier = 1.0F;
   public float punchEffectMultiplier = 1.0F;
   public float lockVignetteMultiplier = 1.0F;
   public float flashMultiplier = 1.0F;
   public static ViltrumitePostProcessingConfig INSTANCE = new ViltrumitePostProcessingConfig();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final File CONFIG_FILE = new File(FMLPaths.CONFIGDIR.get().toFile(), "viltrumitecore_post_processing.json");

   public static void load() {
      if (CONFIG_FILE.exists()) {
         try (FileReader reader = new FileReader(CONFIG_FILE)) {
            ViltrumitePostProcessingConfig loaded = (ViltrumitePostProcessingConfig)GSON.fromJson(reader, ViltrumitePostProcessingConfig.class);
            if (loaded != null) {
               INSTANCE = loaded;
            }
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      } else {
         save();
      }
   }

   public static void save() {
      saveAndApply(INSTANCE);
   }

   /** Write a complete candidate before making it visible to renderers. */
   public static boolean saveAndApply(ViltrumitePostProcessingConfig candidate) {
      Path target = CONFIG_FILE.toPath();
      Path temporary = null;
      try {
         temporary = Files.createTempFile(target.getParent(), "viltrumite-post-", ".json");
         try (var writer = Files.newBufferedWriter(temporary)) {
            GSON.toJson(candidate, writer);
         }
         try {
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (java.nio.file.AtomicMoveNotSupportedException unsupported) {
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
         }
         INSTANCE = candidate;
         return true;
      } catch (IOException failure) {
         com.mojang.logging.LogUtils.getLogger().warn("Could not save post-processing settings", failure);
         return false;
      } finally {
         if (temporary != null) {
            try { Files.deleteIfExists(temporary); } catch (IOException ignored) { }
         }
      }
   }
}

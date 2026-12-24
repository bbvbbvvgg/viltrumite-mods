package dev.baranhan.viltrumitecore.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class LegacySoundResourcesTest {
   @Test
   void unusedBrokenCoreTakeoffDoesNotShadowTheActualFlightEvent() throws Exception {
      assertFalse(ShippedSounds.merged().has("takeoff"));
      Path flight = Path.of("../viltrumiteflight/src/main/resources/assets/viltrumiteflight");
      var event = JsonParser.parseString(Files.readString(flight.resolve("sounds.json"))).getAsJsonObject().getAsJsonObject("takeoff");
      assertEquals("viltrumiteflight:takeoff2", event.getAsJsonArray("sounds").get(0).getAsString());
      assertTrue(Files.isRegularFile(flight.resolve("sounds/takeoff2.ogg")));
      assertFalse(Files.readString(Path.of("../.agents/skills/add_hero/assets/known_problems.txt")).contains("takeoff1.ogg"));
   }

   @Test
   void kenneyAttributionRemainsPackagedOutsideMinecraftAssetNamespace() throws Exception {
      Path original = Path.of("src/main/resources/assets/viltrumitecore/sounds/regulus/KENNEY_LICENSE.txt");
      Path licence = Path.of("src/main/resources/META-INF/licenses/kenney-regulus-LICENSE.txt");
      assertFalse(Files.exists(original));
      assertTrue(Files.isRegularFile(licence));
      String text = Files.readString(licence);
      assertTrue(text.contains("Kenney") && text.contains("Creative Commons Zero, CC0"));
   }
}

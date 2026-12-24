package dev.baranhan.viltrumiteflight.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class FlightFovTest {
   @Test
   void normalSettingsKeepTheOriginalResult() {
      for (float smooth : new float[]{1.0F, 10.0F, 200.0F}) {
         float raw = 1.0F + 0.7F * 0.5F;
         assertEquals((float)Math.round(raw * smooth) / smooth, FlightFov.apply(1.0F, 0.7F, 0.5F, smooth));
      }
   }

   @Test
   void zeroAndInvalidSmoothingAreUnquantized() {
      float raw = 1.0F + 0.7F * 0.5F;
      for (float smooth : new float[]{0.0F, -0.0F, -1.0F, Float.NaN, Float.POSITIVE_INFINITY}) {
         assertEquals(raw, FlightFov.apply(1.0F, 0.7F, 0.5F, smooth));
      }
   }

   @Test
   void extremeConfigurationNeverProducesInvalidProjection() {
      assertTrue(FlightFov.apply(1.0F, 0.7F, 0.5F, 0.001F) > 0.0F);
      assertEquals(1.0F, FlightFov.apply(1.0F, 1.0F, Float.POSITIVE_INFINITY, 200.0F));
      assertEquals(1.0F, FlightFov.apply(1.0F, 1.0F, -2.0F, 200.0F));
      assertEquals(1.5F, FlightFov.apply(1.0F, 1.0F, 0.5F, Float.MAX_VALUE));
   }
}

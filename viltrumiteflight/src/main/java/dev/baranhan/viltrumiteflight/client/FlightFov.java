package dev.baranhan.viltrumiteflight.client;

/** The flight FOV effect, including old configuration files with zero smoothing. */
public final class FlightFov {
   private FlightFov() {}

   public static float apply(float base, float throttle, float multiplier, float smooth) {
      float raw = base + throttle * multiplier;
      if (!Float.isFinite(raw) || raw <= 0.0F) {
         return Float.isFinite(base) && base > 0.0F ? base : 1.0F;
      }
      // A non-positive resolution means no quantization. It must not divide by zero.
      if (!Float.isFinite(smooth) || smooth <= 0.0F) {
         return raw;
      }
      float scaled = raw * smooth;
      // Preserve the established quantization for normal settings; avoid integer saturation.
      if (!Float.isFinite(scaled) || (double)scaled > Integer.MAX_VALUE) {
         return raw;
      }
      float quantized = (float)Math.round(scaled) / smooth;
      return Float.isFinite(quantized) && quantized > 0.0F ? quantized : raw;
   }
}

package dev.baranhan.viltrumitecore.client.jinwoo;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Continuous owner-camera clearance. No visibility through walls or targets is introduced. */
final class ShadowCameraOcclusion {
   private static final float MIN_ALPHA = 0.34F;
   private static final double SOFT_EDGE = 0.35;

   private ShadowCameraOcclusion() {
   }

   static float opacity(AABB body, Vec3 camera, Vec3 owner) {
      Vec3 ray = owner.subtract(camera);
      double distanceSquared = ray.lengthSqr();
      if (distanceSquared < 1.0E-6) return 1.0F;
      double t = body.getCenter().subtract(camera).dot(ray) / distanceSquared;
      if (t <= 0 || t >= 1) return 1.0F;
      Vec3 near = camera.add(ray.scale(t));
      double distance = Math.sqrt(body.distanceToSqr(near));
      double k = Mth.clamp(distance / SOFT_EDGE, 0.0, 1.0);
      // Actual ray-box crossings are at the minimum even if the body is oblique.
      if (body.clip(camera, owner).isPresent()) k = 0.0;
      k = k * k * (3.0 - 2.0 * k);
      return (float)(MIN_ALPHA + (1.0 - MIN_ALPHA) * k);
   }
}

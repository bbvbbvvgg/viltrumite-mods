package dev.baranhan.viltrumitecore.client.jinwoo;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShadowCameraOcclusionTest {
   @Test
   void onlyShadowsBetweenCameraAndOwnerFade() {
      Vec3 camera = new Vec3(0, 1.5, 0), owner = new Vec3(0, 1.5, 5);
      AABB inFront = new AABB(-0.4, 0, 2, 0.4, 2, 3);
      assertTrue(ShadowCameraOcclusion.opacity(inFront, camera, owner) < 0.5F);
      assertEquals(1.0F, ShadowCameraOcclusion.opacity(inFront.move(1.5, 0, 0), camera, owner));
      assertEquals(1.0F, ShadowCameraOcclusion.opacity(inFront.move(0, 0, 4), camera, owner));
      assertEquals(1.0F, ShadowCameraOcclusion.opacity(inFront, camera, camera));
      float partial = ShadowCameraOcclusion.opacity(inFront.move(0.55, 0, 0), camera, owner);
      assertTrue(partial > 0.34F && partial < 1.0F, "soft edge, not flashing between invisible and opaque");
   }
}

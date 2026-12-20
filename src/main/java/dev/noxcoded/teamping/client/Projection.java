package dev.noxcoded.teamping.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.phys.Vec3;

public final class Projection {
   private final Minecraft mc;
   private final Vec3 eye;
   private final Vec3 look;
   private final Vec3 right;
   private final double w;
   private final double h;

   public Projection(Minecraft mc, int guiWidth, int guiHeight, float partial) {
      this.mc = mc;
      Vec3 l = mc.player.getViewVector(partial);
      if (mc.options.getCameraType().isMirrored()) {
         l = l.scale((double)-1.0F);
      }

      Vec3 e = mc.player.getEyePosition(partial);
      if (!mc.options.getCameraType().isFirstPerson()) {
         e = e.subtract(l.scale((double)4.0F));
      }

      this.look = l;
      this.eye = e;
      Vec3 r = l.cross(new Vec3((double)0.0F, (double)1.0F, (double)0.0F));
      this.right = r.lengthSqr() < 1.0E-4 ? new Vec3((double)1.0F, (double)0.0F, (double)0.0F) : r.normalize();
      this.w = (double)guiWidth / (double)2.0F;
      this.h = (double)guiHeight / (double)2.0F;
   }

   public Projection(Minecraft mc, GuiGraphicsExtractor g, float partial) {
      this(mc, g.guiWidth(), g.guiHeight(), partial);
   }

   public double distance(Vec3 p) {
      return this.eye.distanceTo(p);
   }

   public boolean behind(Vec3 p) {
      return p.subtract(this.eye).dot(this.look) <= 0.05;
   }

   public double[] offset(Vec3 p) {
      Vec3 s = this.mc.gameRenderer.projectPointToScreen(p);
      return new double[]{s.x * this.w, -s.y * this.h};
   }

   public float[] point(Vec3 p) {
      if (this.behind(p)) {
         return null;
      } else {
         double[] o = this.offset(p);
         return new float[]{(float)(this.w + o[0]), (float)(this.h + o[1])};
      }
   }

   public boolean onScreen(Vec3 p) {
      float[] s = this.point(p);
      return s != null && s[0] >= 0.0F && s[1] >= 0.0F && (double)s[0] <= this.w * (double)2.0F && (double)s[1] <= this.h * (double)2.0F;
   }

   public float blockSize(Vec3 p) {
      float[] a = this.point(p);
      float[] b = this.point(p.add(this.right));
      return a != null && b != null ? (float)Math.hypot((double)(b[0] - a[0]), (double)(b[1] - a[1])) : 0.0F;
   }
}

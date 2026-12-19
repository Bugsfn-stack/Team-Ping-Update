package dev.noxcoded.teamping.client;

import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class Projection {
   private final class_310 mc;
   private final class_243 eye;
   private final class_243 look;
   private final class_243 right;
   private final double w;
   private final double h;

   public Projection(class_310 mc, int guiWidth, int guiHeight, float partial) {
      this.mc = mc;
      class_243 l = mc.field_1724.method_5828(partial);
      if (mc.field_1690.method_31044().method_31035()) {
         l = l.method_1021((double)-1.0F);
      }

      class_243 e = mc.field_1724.method_5836(partial);
      if (!mc.field_1690.method_31044().method_31034()) {
         e = e.method_1020(l.method_1021((double)4.0F));
      }

      this.look = l;
      this.eye = e;
      class_243 r = l.method_1036(new class_243((double)0.0F, (double)1.0F, (double)0.0F));
      this.right = r.method_1027() < 1.0E-4 ? new class_243((double)1.0F, (double)0.0F, (double)0.0F) : r.method_1029();
      this.w = (double)guiWidth / (double)2.0F;
      this.h = (double)guiHeight / (double)2.0F;
   }

   public Projection(class_310 mc, class_332 g, float partial) {
      this(mc, g.method_51421(), g.method_51443(), partial);
   }

   public double distance(class_243 p) {
      return this.eye.method_1022(p);
   }

   public boolean behind(class_243 p) {
      return p.method_1020(this.eye).method_1026(this.look) <= 0.05;
   }

   public double[] offset(class_243 p) {
      class_243 s = this.mc.field_1773.method_70778(p);
      return new double[]{s.field_1352 * this.w, -s.field_1351 * this.h};
   }

   public float[] point(class_243 p) {
      if (this.behind(p)) {
         return null;
      } else {
         double[] o = this.offset(p);
         return new float[]{(float)(this.w + o[0]), (float)(this.h + o[1])};
      }
   }

   public boolean onScreen(class_243 p) {
      float[] s = this.point(p);
      return s != null && s[0] >= 0.0F && s[1] >= 0.0F && (double)s[0] <= this.w * (double)2.0F && (double)s[1] <= this.h * (double)2.0F;
   }

   public float blockSize(class_243 p) {
      float[] a = this.point(p);
      float[] b = this.point(p.method_1019(this.right));
      return a != null && b != null ? (float)Math.hypot((double)(b[0] - a[0]), (double)(b[1] - a[1])) : 0.0F;
   }
}

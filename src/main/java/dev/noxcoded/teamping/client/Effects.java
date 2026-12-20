package dev.noxcoded.teamping.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.phys.Vec3;

public final class Effects {
   private static final int SEGMENTS = 32;
   private static final float RIPPLE_TICKS = 30.0F;

   private Effects() {
   }

   public static float bounce(float age) {
      return Math.abs((float)Math.sin((double)(age * 0.22F))) * 7.0F;
   }

   public static void world(GuiGraphicsExtractor g, Projection view, Style style, Vec3 at, Vec3 ground, float age, int color, float alpha) {
      float above = view.blockSize(at);
      if (style.beam() && above > 0.0F) {
         float[] a = view.point(at);
         double height = (double)(48.0F * Math.min(1.0F, age / 6.0F));

         float[] b;
         for(b = null; height > (double)0.5F && (b = view.point(at.add((double)0.0F, height, (double)0.0F))) == null; height /= (double)2.0F) {
         }

         if (b != null) {
            beam(g, a[0], a[1], b[0], b[1], Math.clamp(above * 0.2F, 2.0F, 12.0F), color, alpha, age);
         }
      }

      float block = view.blockSize(ground);
      if (style.ripple() && block > 0.0F) {
         double radius = (double)Math.max(2.0F, 9.0F / block);

         for(int ring = 0; ring < 2; ++ring) {
            float t = phase(age, ring);
            if (!(t < 0.0F)) {
               float[][] points = new float[32][];

               for(int i = 0; i < 32; ++i) {
                  double angle = (double)(i * 2) * Math.PI / (double)32.0F;
                  points[i] = view.point(ground.add(Math.cos(angle) * radius * (double)t, 0.05, Math.sin(angle) * radius * (double)t));
               }

               ring(g, points, Math.clamp(block * 0.12F, 1.2F, 6.0F), color, alpha * (1.0F - t));
            }
         }
      }

   }

   public static void flat(GuiGraphicsExtractor g, Style style, float x, float y, float size, float age, int color, float alpha) {
      if (style.beam()) {
         beam(g, x, y, x, y - 70.0F * size, 7.0F * size, color, alpha, age);
      }

      if (style.ripple()) {
         for(int ring = 0; ring < 2; ++ring) {
            float t = phase(age, ring);
            if (!(t < 0.0F)) {
               float[][] points = new float[32][];

               for(int i = 0; i < 32; ++i) {
                  double angle = (double)(i * 2) * Math.PI / (double)32.0F;
                  points[i] = new float[]{x + (float)Math.cos(angle) * 30.0F * size * t, y + (float)Math.sin(angle) * 8.0F * size * t};
               }

               ring(g, points, 2.0F * size, color, alpha * (1.0F - t));
            }
         }
      }

   }

   private static float phase(float age, int ring) {
      float t = age - (float)ring * 30.0F / 2.0F;
      return t < 0.0F ? -1.0F : t % 30.0F / 30.0F;
   }

   private static void beam(GuiGraphicsExtractor g, float x0, float y0, float x1, float y1, float width, int color, float alpha, float age) {
      float pulse = 0.85F + 0.15F * (float)Math.sin((double)(age * 0.3F));
      strip(g, x0, y0, x1, y1, width * 2.6F, color, alpha * 0.45F * pulse, "beam");
      strip(g, x0, y0, x1, y1, width, color, alpha * 0.9F * pulse, "beam");
      strip(g, x0, y0, x1, y1, width * 0.4F, 16777215, alpha * 0.8F * pulse, "beam");
   }

   private static void ring(GuiGraphicsExtractor g, float[][] p, float width, int color, float alpha) {
      for(int i = 0; i < p.length; ++i) {
         float[] a = p[i];
         float[] b = p[(i + 1) % p.length];
         if (a != null && b != null) {
            strip(g, a[0], a[1], b[0], b[1], width, color, alpha, "line");
         }
      }

   }

   private static void strip(GuiGraphicsExtractor g, float x0, float y0, float x1, float y1, float width, int color, float alpha, String texture) {
      float dx = x1 - x0;
      float dy = y1 - y0;
      float length = (float)Math.hypot((double)dx, (double)dy);
      if (!(length < 0.05F) && !(alpha <= 0.01F)) {
         g.pose().pushMatrix();
         g.pose().translate(x0, y0);
         g.pose().rotate((float)Math.atan2((double)dy, (double)dx) + ((float)Math.PI / 2F));
         g.pose().scale(width / 64.0F, length / 64.0F);
         g.blit(RenderPipelines.GUI_TEXTURED, TeamPing.id("textures/gui/" + texture + ".png"), -32, -64, 0.0F, 0.0F, 64, 64, 64, 64, 64, 64, Hud.argb(alpha, color));
         g.pose().popMatrix();
      }
   }

   public static enum Style {
      NONE("Off"),
      BOUNCE("Bounce"),
      RIPPLE("Ripple"),
      BEAM("Light beam"),
      ALL("All of them");

      public final String title;

      private Style(String title) {
         this.title = title;
      }

      public boolean bounce() {
         return this == BOUNCE || this == ALL;
      }

      public boolean ripple() {
         return this == RIPPLE || this == ALL;
      }

      public boolean beam() {
         return this == BEAM || this == ALL;
      }

      public Style next() {
         return values()[(this.ordinal() + 1) % values().length];
      }

      public static Style of(String name) {
         for(Style s : values()) {
            if (s.name().equals(name)) {
               return s;
            }
         }

         return BEAM;
      }

      // $FF: synthetic method
      private static Style[] $values() {
         return new Style[]{NONE, BOUNCE, RIPPLE, BEAM, ALL};
      }
   }
}

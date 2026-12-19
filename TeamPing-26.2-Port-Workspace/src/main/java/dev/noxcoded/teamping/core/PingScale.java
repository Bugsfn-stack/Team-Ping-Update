package dev.noxcoded.teamping.core;

public final class PingScale {
   public static final double FULL_SIZE_UNTIL = (double)8.0F;
   public static final float SMALLEST = 0.4F;
   public static final float SMALLEST_TEXT = 0.7F;

   private PingScale() {
   }

   public static float icon(double distance, boolean shrink) {
      return shrink && !(distance <= (double)8.0F) ? Math.max(0.4F, (float)Math.sqrt((double)8.0F / distance)) : 1.0F;
   }

   public static float text(float icon) {
      return Math.max(0.7F, icon);
   }
}

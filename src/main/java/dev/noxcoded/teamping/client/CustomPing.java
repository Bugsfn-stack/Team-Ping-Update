package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Wire;

public final class CustomPing {
   public static final int MAX_NAME = 16;
   public String name = "";
   public String item = "diamond";
   public int color = 4962559;

   public CustomPing() {
   }

   public CustomPing(String name, String item, int color) {
      this.name = cleanName(name);
      this.item = item;
      this.color = color;
   }

   public static String cleanName(String s) {
      String c = Wire.cleanLabel(s);
      return c.length() > 16 ? c.substring(0, 16).trim() : c;
   }

   boolean valid() {
      return this.name != null && this.item != null && !cleanName(this.name).isEmpty();
   }
}

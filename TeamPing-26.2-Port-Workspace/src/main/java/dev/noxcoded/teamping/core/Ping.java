package dev.noxcoded.teamping.core;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public record Ping(PingType type, double x, double y, double z, String dimension, String label, String item, int color) {
   private static final String ITEM = "[a-z0-9_.:/-]{1,48}";

   public Ping(PingType type, double x, double y, double z, String dimension, String label) {
      this(type, x, y, z, dimension, label, "", 0);
   }

   public static Ping custom(double x, double y, double z, String dimension, String name, String item, int color) {
      return new Ping(PingType.HERE, x, y, z, dimension, name, item, color);
   }

   public boolean isCustom() {
      return this.color != 0;
   }

   public String[] toArgs() {
      String[] a = new String[]{String.valueOf(this.type.code), num(this.x), num(this.y), num(this.z), this.dimension, Wire.cleanLabel(this.label)};
      if (!this.isCustom()) {
         return a;
      } else {
         String[] b = (String[])Arrays.copyOf(a, 8);
         b[6] = this.item.matches("[a-z0-9_.:/-]{1,48}") ? this.item : "";
         b[7] = String.format(Locale.ROOT, "%06x", this.color & 16777215);
         return b;
      }
   }

   public static Ping fromArgs(List<String> a) {
      if (a.size() < 6) {
         return null;
      } else {
         PingType t = PingType.byCode((String)a.get(0));
         if (t != null && ((String)a.get(4)).matches("[a-z0-9_.:/-]{1,64}")) {
            try {
               double x = coord((String)a.get(1));
               double y = coord((String)a.get(2));
               double z = coord((String)a.get(3));
               String label = Wire.cleanLabel((String)a.get(5));
               return a.size() >= 8 && ((String)a.get(7)).matches("[0-9a-f]{6}") ? new Ping(t, x, y, z, (String)a.get(4), label, ((String)a.get(6)).matches("[a-z0-9_.:/-]{1,48}") ? (String)a.get(6) : "", Integer.parseInt((String)a.get(7), 16)) : new Ping(t, x, y, z, (String)a.get(4), label);
            } catch (NumberFormatException var9) {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   private static double coord(String s) {
      if (!s.matches("-?\\d{1,8}(\\.\\d)?")) {
         throw new NumberFormatException(s);
      } else {
         return Double.parseDouble(s);
      }
   }

   private static String num(double d) {
      return String.format(Locale.ROOT, "%.1f", d);
   }
}

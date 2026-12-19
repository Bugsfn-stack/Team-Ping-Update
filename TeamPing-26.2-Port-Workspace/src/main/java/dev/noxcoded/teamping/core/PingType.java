package dev.noxcoded.teamping.core;

public enum PingType {
   HERE('H', "Look here", 0),
   ENEMY('E', "Enemy", 16730955),
   GOING('G', "Going here", 4962559),
   HELP('S', "Help", 16757820),
   LOOT('L', "Loot", 6022013);

   public final char code;
   public final String title;
   public final int color;

   private PingType(char code, String title, int color) {
      this.code = code;
      this.title = title;
      this.color = color;
   }

   public static PingType byCode(String s) {
      for(PingType t : values()) {
         if (s.length() == 1 && s.charAt(0) == t.code) {
            return t;
         }
      }

      return null;
   }

   // $FF: synthetic method
   private static PingType[] $values() {
      return new PingType[]{HERE, ENEMY, GOING, HELP, LOOT};
   }
}

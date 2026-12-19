package dev.noxcoded.teamping.core;

public enum Emote {
   GG('G', "GG"),
   LAUGH('L', "Laugh"),
   SKULL('S', "Skull"),
   THUMBS('T', "Thumbs up");

   public final char code;
   public final String title;

   private Emote(char code, String title) {
      this.code = code;
      this.title = title;
   }

   public static Emote byCode(String s) {
      for(Emote e : values()) {
         if (s.length() == 1 && s.charAt(0) == e.code) {
            return e;
         }
      }

      return null;
   }

   // $FF: synthetic method
   private static Emote[] $values() {
      return new Emote[]{GG, LAUGH, SKULL, THUMBS};
   }
}

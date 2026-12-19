package dev.noxcoded.teamping.client;

import java.util.function.Supplier;
import net.minecraft.class_3414;
import net.minecraft.class_3417;

public enum Sounds {
   DING("Ding", () -> class_3417.field_14627),
   BELL("Bell", () -> (class_3414)class_3417.field_14793.comp_349()),
   PLING("Pling", () -> (class_3414)class_3417.field_14622.comp_349()),
   CHIME("Chime", () -> (class_3414)class_3417.field_14725.comp_349()),
   BIT("8-bit", () -> (class_3414)class_3417.field_18311.comp_349());

   public final String title;
   private final Supplier<class_3414> event;

   private Sounds(String title, Supplier<class_3414> event) {
      this.title = title;
      this.event = event;
   }

   public class_3414 event() {
      return (class_3414)this.event.get();
   }

   public static Sounds of(String name) {
      for(Sounds s : values()) {
         if (s.name().equals(name)) {
            return s;
         }
      }

      return DING;
   }

   // $FF: synthetic method
   private static Sounds[] $values() {
      return new Sounds[]{DING, BELL, PLING, CHIME, BIT};
   }
}

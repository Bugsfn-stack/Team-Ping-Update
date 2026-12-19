package dev.noxcoded.teamping.client;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public enum Sounds {
   DING("Ding", () -> SoundEvents.EXPERIENCE_ORB_PICKUP),
   BELL("Bell", () -> (SoundEvent)SoundEvents.NOTE_BLOCK_BELL.comp_349()),
   PLING("Pling", () -> (SoundEvent)SoundEvents.NOTE_BLOCK_PLING.comp_349()),
   CHIME("Chime", () -> (SoundEvent)SoundEvents.NOTE_BLOCK_CHIME.comp_349()),
   BIT("8-bit", () -> (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.comp_349());

   public final String title;
   private final Supplier<SoundEvent> event;

   private Sounds(String title, Supplier<SoundEvent> event) {
      this.title = title;
      this.event = event;
   }

   public SoundEvent event() {
      return (SoundEvent)this.event.get();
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

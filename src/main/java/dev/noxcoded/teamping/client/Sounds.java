package dev.noxcoded.teamping.client;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public enum Sounds {
   DING("Ding", () -> SoundEvents.EXPERIENCE_ORB_PICKUP.value()),
   BELL("Bell", () -> SoundEvents.NOTE_BLOCK_BELL.value()),
   PLING("Pling", () -> SoundEvents.NOTE_BLOCK_PLING.value()),
   CHIME("Chime", () -> SoundEvents.NOTE_BLOCK_CHIME.value()),
   BIT("8-bit", () -> SoundEvents.NOTE_BLOCK_BIT.value());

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

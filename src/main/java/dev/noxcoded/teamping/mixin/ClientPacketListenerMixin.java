package dev.noxcoded.teamping.mixin;

import dev.noxcoded.teamping.client.TeamPing;
import net.minecraft.class_2663;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_634.class})
abstract class ClientPacketListenerMixin {
   @Inject(
      method = {"method_11148"},
      at = {@At("TAIL")}
   )
   private void teamping$event(class_2663 packet, CallbackInfo ci) {
      class_638 level = class_310.method_1551().field_1687;
      if (level != null && TeamPing.get() != null) {
         TeamPing.get().entityEvent(packet.method_11469(level), packet.method_11470());
      }

   }
}

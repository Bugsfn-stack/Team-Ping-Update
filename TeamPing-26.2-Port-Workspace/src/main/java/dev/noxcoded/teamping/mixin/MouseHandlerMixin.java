package dev.noxcoded.teamping.mixin;

import dev.noxcoded.teamping.client.TeamPing;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_312.class})
abstract class MouseHandlerMixin {
   @Shadow
   private double field_1789;
   @Shadow
   private double field_1787;

   @Inject(
      method = {"method_1606"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void teamping$wheel(double time, CallbackInfo ci) {
      TeamPing mod = TeamPing.get();
      if (mod != null && mod.wheel.open()) {
         mod.wheel.move(this.field_1789, this.field_1787);
         ci.cancel();
      }
   }
}

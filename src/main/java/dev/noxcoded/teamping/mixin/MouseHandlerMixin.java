package dev.noxcoded.teamping.mixin;

import dev.noxcoded.teamping.client.TeamPing;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MouseHandler.class})
abstract class MouseHandlerMixin {
   @Shadow
   private double accumulatedDX;
   @Shadow
   private double accumulatedDY;

   @Inject(
      method = {"turnPlayer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void teamping$wheel(double time, CallbackInfo ci) {
      TeamPing mod = TeamPing.get();
      if (mod != null && mod.wheel.open()) {
         mod.wheel.move(this.accumulatedDX, this.accumulatedDY);
         ci.cancel();
      }
   }
}

package dev.noxcoded.teamping.mixin;

import dev.noxcoded.teamping.client.Highlight;
import dev.noxcoded.teamping.client.TeamPing;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_310.class})
abstract class MinecraftMixin {
   @Inject(
      method = {"method_27022"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void teamping$outline(class_1297 entity, CallbackInfoReturnable<Boolean> cir) {
      if (!cir.getReturnValueZ() && Highlight.outlineColor(entity) >= 0) {
         cir.setReturnValue(true);
      }

   }

   @Inject(
      method = {"method_1555"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void teamping$hideCoordinates(CallbackInfoReturnable<Boolean> cir) {
      if (TeamPing.get() != null && TeamPing.get().config != null && TeamPing.get().config.streamerMode) {
         cir.setReturnValue(true);
      }

   }
}

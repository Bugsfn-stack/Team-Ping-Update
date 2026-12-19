package dev.noxcoded.teamping.mixin;

import dev.noxcoded.teamping.client.Highlight;
import dev.noxcoded.teamping.client.TeamPing;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Minecraft.class})
abstract class MinecraftMixin {
   @Inject(
      method = {"shouldEntityAppearGlowing"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void teamping$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
      if (!cir.getReturnValueZ() && Highlight.outlineColor(entity) >= 0) {
         cir.setReturnValue(true);
      }

   }

   @Inject(
      method = {"showOnlyReducedInfo"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void teamping$hideCoordinates(CallbackInfoReturnable<Boolean> cir) {
      if (TeamPing.get() != null && TeamPing.get().config != null && TeamPing.get().config.streamerMode) {
         cir.setReturnValue(true);
      }

   }
}

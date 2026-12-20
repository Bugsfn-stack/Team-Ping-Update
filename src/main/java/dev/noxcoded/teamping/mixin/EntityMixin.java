package dev.noxcoded.teamping.mixin;

import dev.noxcoded.teamping.client.Highlight;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
abstract class EntityMixin {
   @Inject(
      method = {"getTeamColor"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void teamping$color(CallbackInfoReturnable<Integer> cir) {
      int c = Highlight.outlineColor((Entity)(Object)this);
      if (c >= 0) {
         cir.setReturnValue(c);
      }

   }
}

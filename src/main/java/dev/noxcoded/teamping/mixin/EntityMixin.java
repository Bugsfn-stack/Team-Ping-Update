package dev.noxcoded.teamping.mixin;

import dev.noxcoded.teamping.client.Highlight;
import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1297.class})
abstract class EntityMixin {
   @Inject(
      method = {"method_22861"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void teamping$color(CallbackInfoReturnable<Integer> cir) {
      int c = Highlight.outlineColor((class_1297)this);
      if (c >= 0) {
         cir.setReturnValue(c);
      }

   }
}

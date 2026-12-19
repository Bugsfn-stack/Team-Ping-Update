package dev.noxcoded.teamping.mixin;

import dev.noxcoded.teamping.client.Highlight;
import dev.noxcoded.teamping.client.TeamPing;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1657.class})
abstract class PlayerMixin {
   @Inject(
      method = {"method_5476"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void teamping$name(CallbackInfoReturnable<class_2561> cir) {
      class_1657 self = (class_1657)this;
      int c = Highlight.nameColor(self);
      int team = Highlight.teamColor(self);
      if (team >= 0 && TeamPing.get().config.streamerMode) {
         cir.setReturnValue(class_2561.method_43470(TeamPing.get().shown(self.method_7334().name())).method_54663(c >= 0 ? c : 16777215));
      } else {
         if (c >= 0 && cir.getReturnValue() != null) {
            cir.setReturnValue(((class_2561)cir.getReturnValue()).method_27661().method_54663(c));
         }

      }
   }
}

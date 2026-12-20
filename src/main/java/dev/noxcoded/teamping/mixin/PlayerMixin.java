package dev.noxcoded.teamping.mixin;

import dev.noxcoded.teamping.client.Highlight;
import dev.noxcoded.teamping.client.TeamPing;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Player.class})
abstract class PlayerMixin {
   @Inject(
      method = {"getDisplayName"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void teamping$name(CallbackInfoReturnable<Component> cir) {
      Player self = (Player)(Object)this;
      int c = Highlight.nameColor(self);
      int team = Highlight.teamColor(self);
      if (team >= 0 && TeamPing.get().config.streamerMode) {
         cir.setReturnValue(Component.literal(TeamPing.get().shown(self.getGameProfile().name())).withColor(c >= 0 ? c : 16777215));
      } else {
         if (c >= 0 && cir.getReturnValue() != null) {
            cir.setReturnValue(((Component)cir.getReturnValue()).copy().withColor(c));
         }

      }
   }
}

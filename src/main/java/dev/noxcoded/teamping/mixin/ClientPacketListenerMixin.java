package dev.noxcoded.teamping.mixin;

import dev.noxcoded.teamping.client.TeamPing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPacketListener.class})
abstract class ClientPacketListenerMixin {
   @Inject(
      method = {"handleEntityEvent"},
      at = {@At("TAIL")}
   )
   private void teamping$event(ClientboundEntityEventPacket packet, CallbackInfo ci) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null && TeamPing.get() != null) {
         TeamPing.get().entityEvent(packet.getEntity(level), packet.getEventId());
      }

   }
}

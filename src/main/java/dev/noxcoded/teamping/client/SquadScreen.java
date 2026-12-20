package dev.noxcoded.teamping.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SquadScreen extends Screen {
   private static final int ROW = 22;
   private static final int GRAY = -7497816;
   private static final int WHITE = -1;
   private final TeamPing mod;
   private final Screen parent;
   private String typed = "";
   private int left;
   private int top;
   private int panelW;
   private int panelH;

   public SquadScreen(TeamPing mod, Screen parent) {
      super(Component.literal("Saved teams"));
      this.mod = mod;
      this.parent = parent;
   }

   protected void init() {
      this.panelW = Math.min(380, this.width - 16);
      this.panelH = Math.min(236, this.height - 8);
      this.left = (this.width - this.panelW) / 2;
      this.top = (this.height - this.panelH) / 2;
      EditBox name = new EditBox(this.font, this.left + 8, this.top + 22, this.panelW - 16 - 114, 16, Component.literal("Name"));
      name.setHint(Component.literal("Name this team"));
      name.setMaxLength(24);
      name.setValue(this.typed);
      this.addRenderableWidget(name);
      Button save = Button.builder(Component.literal("Save current team"), (b) -> {
         this.mod.saveSquad(this.typed.trim());
         this.typed = "";
         this.rebuildWidgets();
      }).bounds(this.left + this.panelW - 8 - 110, this.top + 22, 110, 16).build();
      Runnable update = () -> save.active = !this.typed.isBlank() && this.mod.team != null && !this.mod.team.members().isEmpty() && (this.mod.config.squads.size() < this.rows() || this.mod.config.squads.containsKey(this.typed.trim()));
      name.setResponder((s) -> {
         this.typed = s;
         update.run();
      });
      update.run();
      this.addRenderableWidget(save);
      int y = this.listTop();

      for(String squad : new ArrayList<>(this.mod.config.squads.keySet())) {
         if (y + 22 > this.top + this.panelH - 24) {
            break;
         }

         this.addRenderableWidget(Button.builder(Component.literal("Invite all"), (b) -> this.mod.inviteSquad(squad)).bounds(this.left + this.panelW - 8 - 80, y + 2, 60, 16).build());
         this.addRenderableWidget(Button.builder(Component.literal("x"), (b) -> {
            this.mod.config.squads.remove(squad);
            this.mod.config.save();
            this.rebuildWidgets();
         }).bounds(this.left + this.panelW - 8 - 18, y + 2, 16, 16).build());
         y += 22;
      }

      this.addRenderableWidget(Button.builder(Component.literal("Done"), (b) -> this.onClose()).bounds(this.left + 8, this.top + this.panelH - 22, this.panelW - 16, 16).build());
   }

   private int listTop() {
      return this.top + 44;
   }

   private int rows() {
      return Math.max(1, (this.top + this.panelH - 24 - this.listTop()) / 22);
   }

   public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
      g.fill(this.left, this.top, this.left + this.panelW, this.top + this.panelH, -535554532);
      g.fill(this.left, this.top, this.left + this.panelW, this.top + 2, -11814657);
      g.text(this.font, "Saved teams", this.left + 8, this.top + 9, -1, false);
      if (this.mod.config.squads.isEmpty()) {
         g.text(this.font, "Team up first, then save the team here.", this.left + 8, this.listTop() + 6, -7497816, false);
      }

      int y = this.listTop();

      for(Map.Entry<String, List<String>> e : this.mod.config.squads.entrySet()) {
         if (y + 22 > this.top + this.panelH - 24) {
            break;
         }

         g.fill(this.left + 8, y, this.left + this.panelW - 8, y + 22 - 2, -14736596);
         int w = this.panelW - 16 - 90;
         g.text(this.font, this.font.plainSubstrByWidth((String)e.getKey(), w), this.left + 13, y + 2, -1, false);
         int n = ((List)e.getValue()).size();
         String who = this.mod.config.streamerMode ? n + (n == 1 ? " player" : " players") : String.join(", ", (Iterable)e.getValue());
         g.text(this.font, this.font.plainSubstrByWidth(who, w), this.left + 13, y + 11, -7497816, false);
         y += 22;
      }

      super.extractRenderState(g, mouseX, mouseY, partial);
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void onClose() {
      this.minecraft.setScreenAndShow(this.parent);
   }
}

package dev.noxcoded.teamping.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;

public final class SquadScreen extends class_437 {
   private static final int ROW = 22;
   private static final int GRAY = -7497816;
   private static final int WHITE = -1;
   private final TeamPing mod;
   private final class_437 parent;
   private String typed = "";
   private int left;
   private int top;
   private int panelW;
   private int panelH;

   public SquadScreen(TeamPing mod, class_437 parent) {
      super(class_2561.method_43470("Saved teams"));
      this.mod = mod;
      this.parent = parent;
   }

   protected void method_25426() {
      this.panelW = Math.min(380, this.field_22789 - 16);
      this.panelH = Math.min(236, this.field_22790 - 8);
      this.left = (this.field_22789 - this.panelW) / 2;
      this.top = (this.field_22790 - this.panelH) / 2;
      class_342 name = new class_342(this.field_22793, this.left + 8, this.top + 22, this.panelW - 16 - 114, 16, class_2561.method_43470("Name"));
      name.method_47404(class_2561.method_43470("Name this team"));
      name.method_1880(24);
      name.method_1852(this.typed);
      this.method_37063(name);
      class_4185 save = class_4185.method_46430(class_2561.method_43470("Save current team"), (b) -> {
         this.mod.saveSquad(this.typed.trim());
         this.typed = "";
         this.method_41843();
      }).method_46434(this.left + this.panelW - 8 - 110, this.top + 22, 110, 16).method_46431();
      Runnable update = () -> save.field_22763 = !this.typed.isBlank() && this.mod.team != null && !this.mod.team.members().isEmpty() && (this.mod.config.squads.size() < this.rows() || this.mod.config.squads.containsKey(this.typed.trim()));
      name.method_1863((s) -> {
         this.typed = s;
         update.run();
      });
      update.run();
      this.method_37063(save);
      int y = this.listTop();

      for(String squad : new ArrayList(this.mod.config.squads.keySet())) {
         if (y + 22 > this.top + this.panelH - 24) {
            break;
         }

         this.method_37063(class_4185.method_46430(class_2561.method_43470("Invite all"), (b) -> this.mod.inviteSquad(squad)).method_46434(this.left + this.panelW - 8 - 80, y + 2, 60, 16).method_46431());
         this.method_37063(class_4185.method_46430(class_2561.method_43470("x"), (b) -> {
            this.mod.config.squads.remove(squad);
            this.mod.config.save();
            this.method_41843();
         }).method_46434(this.left + this.panelW - 8 - 18, y + 2, 16, 16).method_46431());
         y += 22;
      }

      this.method_37063(class_4185.method_46430(class_2561.method_43470("Done"), (b) -> this.method_25419()).method_46434(this.left + 8, this.top + this.panelH - 22, this.panelW - 16, 16).method_46431());
   }

   private int listTop() {
      return this.top + 44;
   }

   private int rows() {
      return Math.max(1, (this.top + this.panelH - 24 - this.listTop()) / 22);
   }

   public void method_25394(class_332 g, int mouseX, int mouseY, float partial) {
      g.method_25294(this.left, this.top, this.left + this.panelW, this.top + this.panelH, -535554532);
      g.method_25294(this.left, this.top, this.left + this.panelW, this.top + 2, -11814657);
      g.method_51433(this.field_22793, "Saved teams", this.left + 8, this.top + 9, -1, false);
      if (this.mod.config.squads.isEmpty()) {
         g.method_51433(this.field_22793, "Team up first, then save the team here.", this.left + 8, this.listTop() + 6, -7497816, false);
      }

      int y = this.listTop();

      for(Map.Entry<String, List<String>> e : this.mod.config.squads.entrySet()) {
         if (y + 22 > this.top + this.panelH - 24) {
            break;
         }

         g.method_25294(this.left + 8, y, this.left + this.panelW - 8, y + 22 - 2, -14736596);
         int w = this.panelW - 16 - 90;
         g.method_51433(this.field_22793, this.field_22793.method_27523((String)e.getKey(), w), this.left + 13, y + 2, -1, false);
         int n = ((List)e.getValue()).size();
         String who = this.mod.config.streamerMode ? n + (n == 1 ? " player" : " players") : String.join(", ", (Iterable)e.getValue());
         g.method_51433(this.field_22793, this.field_22793.method_27523(who, w), this.left + 13, y + 11, -7497816, false);
         y += 22;
      }

      super.method_25394(g, mouseX, mouseY, partial);
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25419() {
      this.field_22787.method_1507(this.parent);
   }
}

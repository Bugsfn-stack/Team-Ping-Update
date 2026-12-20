package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Team;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

public final class TeamScreen extends Screen {
   private static final int ROW = 20;
   private static final int PANEL = -535554532;
   private static final int CARD = -14736596;
   private static final int GRAY = -7497816;
   private static final int WHITE = -1;
   private static final int BLUE = -13664298;
   private static final int GREEN = -13655210;
   private static final int RED = -5031366;
   private static final int OFF = -12959667;
   private final TeamPing mod;
   private final List<Hit> hits = new ArrayList<>();
   private EditBox search;
   private String query = "";
   private int scroll;
   private int left;
   private int top;
   private int panelW;
   private int panelH;

   public TeamScreen(TeamPing mod) {
      super(Component.literal("Team"));
      this.mod = mod;
   }

   protected void init() {
      this.panelW = Math.min(380, this.width - 16);
      this.panelH = Math.min(236, this.height - 16);
      this.left = (this.width - this.panelW) / 2;
      this.top = (this.height - this.panelH) / 2;
      int col = this.panelW / 2;
      this.search = new EditBox(this.font, this.left + 8, this.top + 22, col - 14, 16, Component.literal("Search"));
      this.search.setHint(Component.literal("Search players"));
      this.search.setValue(this.query);
      this.search.setResponder((s) -> {
         this.query = s;
         this.scroll = 0;
      });
      this.addRenderableWidget(this.search);
      int bw = (this.panelW - 16 - 8) / 3;
      int by = this.top + this.panelH - 26;
      this.addRenderableWidget(Button.builder(Component.literal("Settings"), (b) -> this.minecraft.setScreenAndShow(new SettingsScreen(this.mod, this))).bounds(this.left + 8, by, bw, 18).build());
      this.addRenderableWidget(Button.builder(Component.literal("Saved teams"), (b) -> this.minecraft.setScreenAndShow(new SquadScreen(this.mod, this))).bounds(this.left + 12 + bw, by, bw, 18).build());
      this.addRenderableWidget(Button.builder(Component.literal("Leave team"), (b) -> {
         if (this.mod.team != null) {
            this.mod.team.leave();
         }

      }).bounds(this.left + 16 + 2 * bw, by, bw, 18).build());
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
      this.hits.clear();
      g.fill(this.left, this.top, this.left + this.panelW, this.top + this.panelH, -535554532);
      g.fill(this.left, this.top, this.left + this.panelW, this.top + 2, -11814657);
      if (this.mod.team != null) {
         Map<String, PlayerInfo> infos = new HashMap();

         for(PlayerInfo p : TeamPing.players()) {
            infos.put(p.getProfile().name(), p);
         }

         this.online(g, infos, mouseX, mouseY);
         this.team(g, infos, mouseX, mouseY);
      }

      super.extractRenderState(g, mouseX, mouseY, partial);
   }

   private int listTop() {
      return this.top + 42;
   }

   private int rows() {
      return Math.max(1, (this.top + this.panelH - 30 - this.listTop()) / 20);
   }

   private void online(GuiGraphicsExtractor g, Map<String, PlayerInfo> infos, int mx, int my) {
      int x = this.left + 8;
      int w = this.panelW / 2 - 14;
      g.text(this.font, "Players online", x, this.top + 9, -1, false);
      List<String> names = new ArrayList<>();
      String self = this.minecraft.getGameProfile().name();
      String q = this.query.toLowerCase(Locale.ROOT);

      for(String n : this.mod.onlineNames()) {
         if (!n.equals(self) && this.mod.team.get(n) == null && n.toLowerCase(Locale.ROOT).contains(q)) {
            names.add(n);
         }
      }

      names.sort((a, b) -> {
         int c = Boolean.compare(this.mod.team.hasInviteFrom(b), this.mod.team.hasInviteFrom(a));
         return c != 0 ? c : a.compareToIgnoreCase(b);
      });
      int rows = this.rows();
      this.scroll = Math.max(0, Math.min(this.scroll, names.size() - rows));
      if (names.isEmpty()) {
         g.text(this.font, this.query.isEmpty() ? "Nobody else is here" : "No match", x, this.listTop() + 6, -7497816, false);
      }

      for(int i = 0; i < rows && i + this.scroll < names.size(); ++i) {
         String n = (String)names.get(i + this.scroll);
         int y = this.listTop() + i * 20;
         this.row(g, (PlayerInfo)infos.get(n), n, x, y, w, 0, w - 78);
         if (this.mod.team.hasInviteFrom(n)) {
            this.button(g, "Accept", x + w - 52, y + 2, 49, -13655210, mx, my, () -> this.mod.team.accept(n));
         } else if (this.mod.team.invited(n)) {
            this.button(g, "Invited", x + w - 52, y + 2, 49, -12959667, mx, my, (Runnable)null);
         } else {
            this.button(g, "Invite", x + w - 52, y + 2, 49, -13664298, mx, my, () -> this.mod.team.invite(n));
         }
      }

      if (names.size() > rows) {
         int h = rows * 20 - 2;
         int bar = Math.max(8, h * rows / names.size());
         int y = this.listTop() + (h - bar) * this.scroll / (names.size() - rows);
         g.fill(x + w + 1, y, x + w + 3, y + bar, -7497816);
      }

   }

   private void team(GuiGraphicsExtractor g, Map<String, PlayerInfo> infos, int mx, int my) {
      int x = this.left + this.panelW / 2 + 6;
      int w = this.panelW / 2 - 14;
      g.text(this.font, "Your team  " + (this.mod.team.members().size() + 1) + "/8", x, this.top + 9, -1, false);
      int y = this.top + 22;
      if (this.mod.team.members().isEmpty()) {
         g.text(this.font, "Invite someone to start", x, y + 6, -7497816, false);
      } else {
         for(Team.Member m : new ArrayList<>(this.mod.team.members())) {
            if (y + 20 > this.top + this.panelH - 28) {
               break;
            }

            boolean muted = this.mod.muted(m.name);
            this.row(g, this.mod.config.streamerMode ? null : (PlayerInfo)infos.get(m.name), this.mod.shown(m.name), x, y, w, -16777216 | TeamPing.color(m), w - 76);
            String var10000 = m.active() ? "Ready" : (m.online() ? "Waiting" : "Offline");
            String status = var10000 + (muted ? ", muted" : "");
            g.pose().pushMatrix();
            g.pose().translate((float)(x + 21), (float)(y + 11));
            g.pose().scale(0.75F, 0.75F);
            g.text(this.font, status, 0, 0, m.active() && !muted ? -10755203 : -7497816, false);
            g.pose().popMatrix();
            this.button(g, muted ? "Unmute" : "Mute", x + w - 55, y + 2, 37, muted ? -13664298 : -12959667, mx, my, () -> this.mod.toggleMute(m.name));
            this.button(g, "x", x + w - 16, y + 2, 13, -5031366, mx, my, () -> this.mod.team.remove(m.name));
            y += 20;
         }

      }
   }

   private void row(GuiGraphicsExtractor g, PlayerInfo info, String name, int x, int y, int w, int color, int nameW) {
      g.fill(x, y, x + w, y + 20 - 2, -14736596);
      if (color != 0) {
         g.fill(x, y, x + 2, y + 20 - 2, color);
      }

      if (info != null) {
         PlayerFaceExtractor.extractRenderState(g, info.getSkin(), x + 5, y + 3, 12);
      } else {
         g.fill(x + 5, y + 3, x + 17, y + 15, -12959667);
      }

      g.text(this.font, this.font.plainSubstrByWidth(name, nameW), x + 21, color != 0 ? y + 2 : y + 5, color != 0 ? color : -1, false);
   }

   private void button(GuiGraphicsExtractor g, String text, int x, int y, int w, int color, int mx, int my, Runnable action) {
      boolean hover = action != null && mx >= x && mx < x + w && my >= y && my < y + 14;
      g.fill(x, y, x + w, y + 14, color);
      if (hover) {
         g.fill(x, y, x + w, y + 14, 872415231);
      }

      g.text(this.font, text, x + (w - this.font.width(text) + 1) / 2, y + 3, action == null ? -7497816 : -1, false);
      if (action != null) {
         this.hits.add(new Hit(x, y, w, 14, action));
      }

   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (event.button() == 0) {
         for(Hit h : new ArrayList<>(this.hits)) {
            if (event.x() >= (double)h.x && event.x() < (double)(h.x + h.w) && event.y() >= (double)h.y && event.y() < (double)(h.y + h.h)) {
               h.action.run();
               return true;
            }
         }
      }

      return super.mouseClicked(event, doubleClick);
   }

   public boolean mouseScrolled(double x, double y, double dx, double dy) {
      if (x < (double)this.left + (double)this.panelW / (double)2.0F) {
         this.scroll -= (int)Math.signum(dy);
         return true;
      } else {
         return super.mouseScrolled(x, y, dx, dy);
      }
   }

   private static record Hit(int x, int y, int w, int h, Runnable action) {
   }
}

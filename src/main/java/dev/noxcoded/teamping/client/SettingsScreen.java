package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Ping;
import dev.noxcoded.teamping.core.PingScale;
import dev.noxcoded.teamping.core.PingType;
import dev.noxcoded.teamping.core.Team;
import dev.noxcoded.teamping.core.Wire;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

public final class SettingsScreen extends Screen {
   static final int[] PALETTE = new int[]{16730955, 16747068, 16757820, 16769355, 6022013, 5235670, 4962559, 5995519, 13073919, 16743096, 16777215, 10134709};
   private static final int SWATCH = 9;
   private static final int ROW = 20;
   private static final int GRAY = -7497816;
   private static final int WHITE = -1;
   private static final String[] TABS = new String[]{"Pings", "My pings", "Extras", "Colors", "Teammates"};
   private final TeamPing mod;
   private final Screen parent;
   private final List<Hit> hits = new ArrayList<>();
   private final long opened = System.currentTimeMillis();
   private int tab;
   private int left;
   private int top;
   private int panelW;
   private int panelH;
   private int colW;
   private static final int PING_ROW = 17;

   public SettingsScreen(TeamPing mod, Screen parent) {
      super(Component.literal("Team Ping settings"));
      this.mod = mod;
      this.parent = parent;
   }

   public void showTab(int index) {
      this.tab = index;
      this.rebuildWidgets();
   }

   protected void init() {
      this.panelW = Math.min(380, this.width - 16);
      this.panelH = Math.min(236, this.height - 8);
      this.left = (this.width - this.panelW) / 2;
      this.top = (this.height - this.panelH) / 2;
      this.colW = (this.panelW - 16 - 6) / 2;
      Config c = this.mod.config;
      int tw = (this.panelW - 16 - 4 * (TABS.length - 1)) / TABS.length;

      for(int i = 0; i < TABS.length; ++i) {
         int tabIndex = i;
         Button b = Button.builder(Component.literal(TABS[tabIndex]), (x) -> this.showTab(tabIndex)).bounds(this.left + 8 + tabIndex * (tw + 4), this.top + 7, tw, 16).build();
         b.active = tabIndex != this.tab;
         this.addRenderableWidget(b);
      }

      if (this.tab == 0) {
         this.slider(0, 0, "Size", 50, 200, 10, () -> c.pingSize, (v) -> c.pingSize = v, (v) -> v + "%");
         this.slider(0, 1, "Opacity", 20, 100, 5, () -> c.pingOpacity, (v) -> c.pingOpacity = v, (v) -> v + "%");
         this.slider(0, 2, "Stays for", 2, 30, 1, () -> c.pingSeconds, (v) -> c.pingSeconds = v, (v) -> v + "s");
         this.slider(0, 3, "Volume", 0, 100, 5, () -> c.volume, (v) -> c.volume = v, (v) -> v == 0 ? "OFF" : v + "%");
         this.cycle(0, 4, () -> {
            Font var10000 = this.font;
            return "Sound: " + var10000.plainSubstrByWidth(this.mod.soundTitle(), this.colW - 50);
         }, () -> {
            this.mod.nextSound();
            this.mod.sound(PingType.HERE);
         });
         this.cycle(1, 0, () -> "Far pings: " + (c.shrinkFar ? "Shrink" : "Full size"), () -> c.shrinkFar = !c.shrinkFar);
         this.toggle(1, 1, "Circle behind icon", () -> c.pingBackground, () -> c.pingBackground = !c.pingBackground);
         this.toggle(1, 2, "Show who pinged", () -> c.showSender, () -> c.showSender = !c.showSender);
         this.toggle(1, 3, "Show distance", () -> c.showDistance, () -> c.showDistance = !c.showDistance);
         this.toggle(1, 4, "Off-screen arrows", () -> c.edgeArrows, () -> c.edgeArrows = !c.edgeArrows);
      } else if (this.tab == 1) {
         this.myPingButtons(c);
      } else if (this.tab == 2) {
         this.cycle(0, 0, () -> "Animation: " + Effects.Style.of(c.animation).title, () -> c.animation = Effects.Style.of(c.animation).next().name());
         this.toggle(0, 1, "Streamer mode", () -> c.streamerMode, () -> c.streamerMode = !c.streamerMode);
         this.toggle(0, 2, "Teammates' emotes", () -> c.showEmotes, () -> c.showEmotes = !c.showEmotes);
         this.addRenderableWidget(Button.builder(Component.literal("Open icons and sounds folder"), (bx) -> Util.getPlatform().openFile(Custom.FOLDER.toFile())).bounds(this.x(0), this.y(3), this.colW, 17).build());
         this.addRenderableWidget(Button.builder(Component.literal("Reload files" + this.found()), (bx) -> {
            this.mod.custom.reload();
            this.rebuildWidgets();
         }).bounds(this.x(0), this.y(4), this.colW, 17).build());
         int row = 0;

         for(PingType t : PingType.values()) {
            this.cycle(1, row++, () -> {
               String file = (String)c.pingIcons.get(t.name());
               String name = this.mod.custom.icon(file) == null ? "Default" : file;
               return this.font.plainSubstrByWidth(t.title + " icon: " + name, this.colW - 8);
            }, () -> this.nextIcon(t));
         }
      } else if (this.tab == 3) {
         this.cycle(0, 0, () -> "Color pings by: " + (c.colorByPlayer ? "Player" : "Type"), () -> c.colorByPlayer = !c.colorByPlayer);
      } else {
         this.toggle(0, 0, "Outlines", () -> c.outlines, () -> c.outlines = !c.outlines);
         this.toggle(1, 0, "Through walls", () -> c.throughWalls, () -> c.throughWalls = !c.throughWalls);
         this.toggle(0, 1, "Colored names", () -> c.coloredNames, () -> c.coloredNames = !c.coloredNames);
         this.toggle(1, 1, "Totem alerts", () -> c.totemAlerts, () -> c.totemAlerts = !c.totemAlerts);
      }

      int by = this.top + this.panelH - 22;
      this.addRenderableWidget(Button.builder(Component.literal("Reset to default"), (bx) -> {
         c.resetLooks();
         c.save();
         this.rebuildWidgets();
      }).bounds(this.left + 8, by, this.colW, 16).build());
      this.addRenderableWidget(Button.builder(Component.literal("Done"), (bx) -> this.onClose()).bounds(this.left + 14 + this.colW, by, this.colW, 16).build());
   }

   private void myPingButtons(Config c) {
      int onWheel = c.wheel().size();
      int w = (this.panelW - 16 - 4 * (Wheel.PINGS.length - 1)) / Wheel.PINGS.length;

      for(int i = 0; i < Wheel.PINGS.length; ++i) {
         PingType t = Wheel.PINGS[i];
         boolean on = !c.hiddenPings.contains(t.name());
         Button b = Button.builder(Component.literal(t.title + ": " + (on ? "ON" : "OFF")), (x) -> {
            if (!c.hiddenPings.remove(t.name())) {
               c.hiddenPings.add(t.name());
            }

            c.save();
            this.rebuildWidgets();
         }).bounds(this.left + 8 + i * (w + 4), this.y(0), w, 16).build();
         b.active = on ? onWheel > 2 : onWheel < 8;
         this.addRenderableWidget(b);
      }

      int y = this.y(1);

      for(CustomPing p : new ArrayList<>(c.customPings)) {
         this.addRenderableWidget(Button.builder(Component.literal("Edit"), (bx) -> this.minecraft.setScreenAndShow(new PingEditScreen(this.mod, this, p))).bounds(this.left + this.panelW - 8 - 64, y, 44, 15).build());
         Button remove = Button.builder(Component.literal("x"), (bx) -> {
            c.customPings.remove(p);
            c.save();
            this.rebuildWidgets();
         }).bounds(this.left + this.panelW - 8 - 17, y, 15, 15).build();
         remove.active = onWheel > 2;
         this.addRenderableWidget(remove);
         y += 17;
      }

      Button add = Button.builder(Component.literal("Add a ping"), (bx) -> this.minecraft.setScreenAndShow(new PingEditScreen(this.mod, this, (CustomPing)null))).bounds(this.left + 8, y + 1, this.colW, 16).build();
      add.active = onWheel < 8;
      this.addRenderableWidget(add);
   }

   private void myPings(GuiGraphicsExtractor g) {
      int y = this.y(1);

      for(CustomPing p : this.mod.config.customPings) {
         g.fill(this.left + 8, y, this.left + this.panelW - 8 - 68, y + 15, -14736596);
         g.fill(this.left + 8, y, this.left + 10, y + 15, -16777216 | p.color);
         ItemStack item = ItemIcons.get(p.item);
         if (item != null) {
            g.item(item, this.left + 13, y);
         }

         g.text(this.font, p.name, this.left + 34, y + 4, -16777216 | p.color, false);
         y += 17;
      }

      int n = this.mod.config.wheel().size();
      g.text(this.font, n + "/8 on the wheel" + (n == 8 ? " (full)" : ""), this.x(1) + 2, y + 5, -7497816, false);
      if (this.mod.config.customPings.isEmpty()) {
         g.text(this.font, "Make your own pings with any name, color and block.", this.x(0), y + 26, -7497816, false);
         g.text(this.font, "Turn off ones you don't use to make room.", this.x(0), y + 38, -7497816, false);
      }

   }

   private String found() {
      int n = this.mod.custom.iconNames().size() + this.mod.custom.soundNames().size();
      int bad = this.mod.custom.skipped();
      return " (" + n + (bad > 0 ? " OK, " + bad + " bad" : "") + ")";
   }

   private void nextIcon(PingType t) {
      List<String> files = new ArrayList<>(this.mod.custom.iconNames());
      int i = files.indexOf(this.mod.config.pingIcons.get(t.name())) + 1;
      if (i < files.size()) {
         this.mod.config.pingIcons.put(t.name(), (String)files.get(i));
      } else {
         this.mod.config.pingIcons.remove(t.name());
      }

   }

   private int x(int col) {
      return this.left + 8 + col * (this.colW + 6);
   }

   private int y(int row) {
      return this.top + 28 + row * 20;
   }

   private void toggle(int col, int row, String name, BooleanSupplier value, Runnable flip) {
      this.cycle(col, row, () -> name + ": " + (value.getAsBoolean() ? "ON" : "OFF"), flip);
   }

   private void cycle(int col, int row, Supplier<String> text, Runnable next) {
      this.addRenderableWidget(Button.builder(Component.literal((String)text.get()), (b) -> {
         next.run();
         this.mod.config.save();
         b.setMessage(Component.literal((String)text.get()));
      }).bounds(this.x(col), this.y(row), this.colW, 17).build());
   }

   private void slider(int col, int row, final String name, final int min, final int max, final int step, final IntSupplier get, final IntConsumer set, final IntFunction<String> show) {
      this.addRenderableWidget(new AbstractSliderButton(this.x(col), this.y(row), this.colW, 17, Component.literal(name + ": " + (String)show.apply(get.getAsInt())), (double)(get.getAsInt() - min) / (double)(max - min)) {
         protected void updateMessage() {
            String var10001 = name;
            this.setMessage(Component.literal(var10001 + ": " + (String)show.apply(get.getAsInt())));
         }

         protected void applyValue() {
            set.accept(Math.clamp((long)min + Math.round(this.value * (double)(max - min) / (double)step) * (long)step, min, max));
         }
      });
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void onClose() {
      this.minecraft.setScreenAndShow(this.parent);
   }

   public void removed() {
      this.mod.config.save();
   }

   public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
      this.hits.clear();
      g.fill(this.left, this.top, this.left + this.panelW, this.top + this.panelH, -535554532);
      g.fill(this.left, this.top, this.left + this.panelW, this.top + 2, -11814657);
      super.extractRenderState(g, mouseX, mouseY, partial);
      if (this.tab != 0 && this.tab != 2) {
         if (this.tab == 1) {
            this.myPings(g);
         } else if (this.tab == 3) {
            this.colors(g, mouseX, mouseY);
         } else {
            this.teammates(g, mouseX, mouseY);
         }
      } else {
         this.preview(g);
      }

   }

   private void preview(GuiGraphicsExtractor g) {
      int y0 = this.y(5) + 2;
      int y1 = this.top + this.panelH - 26;
      if (y1 - y0 >= 30) {
         g.fill(this.left + 8, y0, this.left + this.panelW - 8, y1, -11904442);
         g.enableScissor(this.left + 8, y0, this.left + this.panelW - 8, y1);
         int[] distances = new int[]{5, 25, 100};
         PingType[] types = new PingType[]{PingType.ENEMY, PingType.GOING, PingType.LOOT};
         String me = this.minecraft.getGameProfile().name();

         for(int i = 0; i < 3; ++i) {
            float px = (float)this.left + (float)(this.panelW * (i * 2 + 1)) / 6.0F;
            float age = (float)(System.currentTimeMillis() - this.opened) / 50.0F;
            float size = PingScale.icon((double)distances[i], this.mod.config.shrinkFar) * (float)this.mod.config.pingSize / 100.0F;
            Effects.flat(g, Effects.Style.of(this.mod.config.animation), px, (float)(y1 - 4), size, age, this.mod.pingColor(types[i], me), (float)this.mod.config.pingOpacity / 100.0F);
            this.mod.hud.draw(g, this.font, px, (float)(y1 - 4), new Ping(types[i], (double)0.0F, (double)0.0F, (double)0.0F, "", ""), me, (double)distances[i], 1.0F, 1.0F, age);
         }

         g.disableScissor();
      }
   }

   private void colors(GuiGraphicsExtractor g, int mx, int my) {
      Config c = this.mod.config;
      int row = 1;

      for(PingType t : PingType.values()) {
         if (t != PingType.HERE) {
            this.swatches(g, t.title, this.y(row++), c.pingColor(t), (v) -> c.pingColors.put(t.name(), v), mx, my);
         }
      }

      this.swatches(g, "My color", this.y(row++), c.myColor, (v) -> c.myColor = v, mx, my);
      g.text(this.font, "Only you see these colors.", this.x(0), this.y(row) + 4, -7497816, false);
   }

   private void teammates(GuiGraphicsExtractor g, int mx, int my) {
      int row = 2;
      if (this.mod.team != null && !this.mod.team.members().isEmpty()) {
         int y = this.y(row);

         for(Team.Member m : new ArrayList<>(this.mod.team.members())) {
            this.swatches(g, this.mod.shown(m.name), y, TeamPing.color(m), (v) -> this.mod.config.playerColors.put(Wire.key(m.name), v), mx, my);
            y += 16;
         }

      } else {
         g.text(this.font, "Teammates show up here so you can pick their colors.", this.x(0), this.y(row) + 4, -7497816, false);
      }
   }

   private void swatches(GuiGraphicsExtractor g, String name, int y, int current, IntConsumer pick, int mx, int my) {
      int gap = 15;
      int x0 = this.left + this.panelW - 8 - PALETTE.length * gap;
      g.text(this.font, this.font.plainSubstrByWidth(name, x0 - this.x(0) - 4), this.x(0), y + 4, -16777216 | current, false);

      for(int i = 0; i < PALETTE.length; ++i) {
         int color = PALETTE[i];
         int x = x0 + i * gap;
         boolean hover = mx >= x - 2 && mx < x + 9 + 2 && my >= y + 1 && my < y + 9 + 5;
         if (color == current) {
            g.fill(x - 2, y + 1, x + 9 + 2, y + 9 + 5, -1);
         } else if (hover) {
            g.fill(x - 2, y + 1, x + 9 + 2, y + 9 + 5, -7497816);
         }

         if (color == current) {
            g.fill(x - 1, y + 2, x + 9 + 1, y + 9 + 4, -15460836);
         }

         g.fill(x, y + 3, x + 9, y + 3 + 9, -16777216 | color);
         this.hits.add(new Hit(x - 2, y + 1, 13, 13, () -> {
            pick.accept(color);
            this.mod.config.save();
         }));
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

   private static record Hit(int x, int y, int w, int h, Runnable action) {
   }
}

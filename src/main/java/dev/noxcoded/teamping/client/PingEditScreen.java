package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Ping;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class PingEditScreen extends Screen {
   private static final int CELL = 18;
   private static final int GRAY = -7497816;
   private static final int WHITE = -1;
   private final TeamPing mod;
   private final Screen parent;
   private final CustomPing original;
   private final long opened = System.currentTimeMillis();
   private final List<ItemIcons.Entry> all = ItemIcons.all();
   private List<ItemIcons.Entry> found;
   private String name;
   private String item;
   private int color;
   private String query;
   private int scroll;
   private Button save;
   private int left;
   private int top;
   private int panelW;
   private int panelH;
   private int half;

   public PingEditScreen(TeamPing mod, Screen parent, CustomPing original) {
      super(Component.literal(original == null ? "New ping" : "Edit ping"));
      this.found = this.all;
      this.query = "";
      this.mod = mod;
      this.parent = parent;
      this.original = original;
      CustomPing p = original == null ? new CustomPing() : original;
      this.name = p.name;
      this.item = p.item;
      this.color = p.color;
   }

   protected void init() {
      this.panelW = Math.min(380, this.width - 16);
      this.panelH = Math.min(236, this.height - 8);
      this.left = (this.width - this.panelW) / 2;
      this.top = (this.height - this.panelH) / 2;
      this.half = (this.panelW - 16 - 6) / 2;
      EditBox nameBox = new EditBox(this.font, this.left + 8, this.top + 22, this.half, 16, Component.literal("Name"));
      nameBox.setMaxLength(16);
      nameBox.setHint(Component.literal("Name, like Trap"));
      nameBox.setValue(this.name);
      nameBox.setResponder((s) -> {
         this.name = s;
         this.save.active = !CustomPing.cleanName(s).isEmpty();
      });
      EditBox search = new EditBox(this.font, this.left + 8, this.top + 60, this.half, 16, Component.literal("Search"));
      search.setHint(Component.literal("Search blocks and items"));
      search.setValue(this.query);
      search.setResponder((s) -> {
         this.query = s;
         this.search();
      });
      int by = this.top + this.panelH - 22;
      this.save = Button.builder(Component.literal("Save"), (b) -> this.save()).bounds(this.left + 8, by, this.half, 16).build();
      this.save.active = !CustomPing.cleanName(this.name).isEmpty();
      this.addRenderableWidget(nameBox);
      this.addRenderableWidget(search);
      this.addRenderableWidget(this.save);
      this.addRenderableWidget(Button.builder(Component.literal("Cancel"), (b) -> this.onClose()).bounds(this.left + 14 + this.half, by, this.half, 16).build());
      this.setInitialFocus(nameBox);
   }

   private void search() {
      String q = this.query.trim().toLowerCase(Locale.ROOT);
      this.found = q.isEmpty() ? this.all : this.all.stream().filter((e) -> e.matches(q)).toList();
      this.scroll = 0;
   }

   private void save() {
      CustomPing p = this.original == null ? new CustomPing() : this.original;
      p.name = CustomPing.cleanName(this.name);
      p.item = this.item;
      p.color = this.color;
      if (this.original == null) {
         this.mod.config.customPings.add(p);
      }

      this.mod.config.save();
      this.onClose();
   }

   private int gridTop() {
      return this.top + 80;
   }

   private int columns() {
      return Math.max(1, (this.panelW - 16 - 5) / 18);
   }

   private int rows() {
      return Math.max(1, (this.top + this.panelH - 26 - this.gridTop()) / 18);
   }

   private int totalRows() {
      return (this.found.size() + this.columns() - 1) / this.columns();
   }

   private ItemIcons.Entry at(double mx, double my) {
      int col = (int)Math.floor((mx - (double)this.left - (double)8.0F) / (double)18.0F);
      int row = (int)Math.floor((my - (double)this.gridTop()) / (double)18.0F);
      if (col >= 0 && row >= 0 && col < this.columns() && row < this.rows()) {
         int i = (row + this.scroll) * this.columns() + col;
         return i < this.found.size() ? (ItemIcons.Entry)this.found.get(i) : null;
      } else {
         return null;
      }
   }

   private int swatchAt(double mx, double my) {
      int i = (int)Math.floor((mx - (double)this.left - (double)8.0F) / (double)15.0F);
      return my >= (double)(this.top + 41) && my < (double)(this.top + 57) && i >= 0 && i < SettingsScreen.PALETTE.length ? i : -1;
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
      g.fill(this.left, this.top, this.left + this.panelW, this.top + this.panelH, -535554532);
      g.fill(this.left, this.top, this.left + this.panelW, this.top + 2, -11814657);
      g.drawString(this.font, this.getTitle(), this.left + 8, this.top + 9, -1, false);
      int hoverColor = this.swatchAt((double)mouseX, (double)mouseY);

      for(int i = 0; i < SettingsScreen.PALETTE.length; ++i) {
         int x = this.left + 9 + i * 15;
         int c = SettingsScreen.PALETTE[i];
         if (c == this.color || i == hoverColor) {
            g.fill(x - 1, this.top + 42, x + 12, this.top + 55, c == this.color ? -1 : -7497816);
         }

         if (c == this.color) {
            g.fill(x, this.top + 43, x + 11, this.top + 54, -15460836);
         }

         g.fill(x + 1, this.top + 44, x + 10, this.top + 53, -16777216 | c);
      }

      int px0 = this.left + 14 + this.half;
      int px1 = this.left + this.panelW - 8;
      g.fill(px0, this.top + 8, px1, this.top + 60, -11904442);
      g.enableScissor(px0, this.top + 8, px1, this.top + 60);
      String shown = CustomPing.cleanName(this.name);
      Ping ping = Ping.custom((double)0.0F, (double)0.0F, (double)0.0F, "", shown.isEmpty() ? "Name" : shown, this.item, this.color);
      String me = this.minecraft.getGameProfile().name();
      this.mod.hud.draw(g, this.font, (float)(px0 + px1) / 2.0F, (float)(this.top + 58), ping, me, (double)5.0F, 1.0F, 1.0F, (float)(System.currentTimeMillis() - this.opened) / 50.0F);
      g.disableScissor();
      ItemIcons.Entry hover = this.at((double)mouseX, (double)mouseY);
      ItemStack picked = ItemIcons.get(this.item);
      String label = hover != null ? hover.name() : (picked == null ? "" : picked.getHoverName().getString());
      g.drawString(this.font, this.font.plainSubstrByWidth(label, this.half), px0, this.top + 65, hover != null ? -1 : -7497816, false);
      int cols = this.columns();

      for(int i = 0; i < this.rows() * cols && i + this.scroll * cols < this.found.size(); ++i) {
         ItemIcons.Entry e = (ItemIcons.Entry)this.found.get(i + this.scroll * cols);
         int x = this.left + 8 + i % cols * 18;
         int y = this.gridTop() + i / cols * 18;
         g.fill(x, y, x + 18 - 1, y + 18 - 1, e.id().equals(this.item) ? -13664298 : (e == hover ? -11906462 : -14736596));
         g.renderItem(e.stack(), x, y);
      }

      if (this.found.isEmpty()) {
         g.drawString(this.font, "No match", this.left + 8, this.gridTop() + 6, -7497816, false);
      }

      if (this.totalRows() > this.rows()) {
         int h = this.rows() * 18;
         int bar = Math.max(10, h * this.rows() / this.totalRows());
         int y = this.gridTop() + (h - bar) * this.scroll / (this.totalRows() - this.rows());
         g.fill(this.left + this.panelW - 7, y, this.left + this.panelW - 4, y + bar, -7497816);
      }

      super.render(g, mouseX, mouseY, partial);
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (event.button() == 0) {
         ItemIcons.Entry e = this.at(event.comp_4798(), event.comp_4799());
         if (e != null) {
            this.item = e.id();
            return true;
         }

         int c = this.swatchAt(event.comp_4798(), event.comp_4799());
         if (c >= 0) {
            this.color = SettingsScreen.PALETTE[c];
            return true;
         }
      }

      return super.mouseClicked(event, doubleClick);
   }

   public boolean mouseScrolled(double x, double y, double dx, double dy) {
      this.scroll = Math.max(0, Math.min(this.totalRows() - this.rows(), this.scroll - (int)Math.signum(dy)));
      return true;
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}

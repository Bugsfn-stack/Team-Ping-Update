package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Ping;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_11909;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;

public final class PingEditScreen extends class_437 {
   private static final int CELL = 18;
   private static final int GRAY = -7497816;
   private static final int WHITE = -1;
   private final TeamPing mod;
   private final class_437 parent;
   private final CustomPing original;
   private final long opened = System.currentTimeMillis();
   private final List<ItemIcons.Entry> all = ItemIcons.all();
   private List<ItemIcons.Entry> found;
   private String name;
   private String item;
   private int color;
   private String query;
   private int scroll;
   private class_4185 save;
   private int left;
   private int top;
   private int panelW;
   private int panelH;
   private int half;

   public PingEditScreen(TeamPing mod, class_437 parent, CustomPing original) {
      super(class_2561.method_43470(original == null ? "New ping" : "Edit ping"));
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

   protected void method_25426() {
      this.panelW = Math.min(380, this.field_22789 - 16);
      this.panelH = Math.min(236, this.field_22790 - 8);
      this.left = (this.field_22789 - this.panelW) / 2;
      this.top = (this.field_22790 - this.panelH) / 2;
      this.half = (this.panelW - 16 - 6) / 2;
      class_342 nameBox = new class_342(this.field_22793, this.left + 8, this.top + 22, this.half, 16, class_2561.method_43470("Name"));
      nameBox.method_1880(16);
      nameBox.method_47404(class_2561.method_43470("Name, like Trap"));
      nameBox.method_1852(this.name);
      nameBox.method_1863((s) -> {
         this.name = s;
         this.save.field_22763 = !CustomPing.cleanName(s).isEmpty();
      });
      class_342 search = new class_342(this.field_22793, this.left + 8, this.top + 60, this.half, 16, class_2561.method_43470("Search"));
      search.method_47404(class_2561.method_43470("Search blocks and items"));
      search.method_1852(this.query);
      search.method_1863((s) -> {
         this.query = s;
         this.search();
      });
      int by = this.top + this.panelH - 22;
      this.save = class_4185.method_46430(class_2561.method_43470("Save"), (b) -> this.save()).method_46434(this.left + 8, by, this.half, 16).method_46431();
      this.save.field_22763 = !CustomPing.cleanName(this.name).isEmpty();
      this.method_37063(nameBox);
      this.method_37063(search);
      this.method_37063(this.save);
      this.method_37063(class_4185.method_46430(class_2561.method_43470("Cancel"), (b) -> this.method_25419()).method_46434(this.left + 14 + this.half, by, this.half, 16).method_46431());
      this.method_48265(nameBox);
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
      this.method_25419();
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

   public void method_25394(class_332 g, int mouseX, int mouseY, float partial) {
      g.method_25294(this.left, this.top, this.left + this.panelW, this.top + this.panelH, -535554532);
      g.method_25294(this.left, this.top, this.left + this.panelW, this.top + 2, -11814657);
      g.method_51439(this.field_22793, this.method_25440(), this.left + 8, this.top + 9, -1, false);
      int hoverColor = this.swatchAt((double)mouseX, (double)mouseY);

      for(int i = 0; i < SettingsScreen.PALETTE.length; ++i) {
         int x = this.left + 9 + i * 15;
         int c = SettingsScreen.PALETTE[i];
         if (c == this.color || i == hoverColor) {
            g.method_25294(x - 1, this.top + 42, x + 12, this.top + 55, c == this.color ? -1 : -7497816);
         }

         if (c == this.color) {
            g.method_25294(x, this.top + 43, x + 11, this.top + 54, -15460836);
         }

         g.method_25294(x + 1, this.top + 44, x + 10, this.top + 53, -16777216 | c);
      }

      int px0 = this.left + 14 + this.half;
      int px1 = this.left + this.panelW - 8;
      g.method_25294(px0, this.top + 8, px1, this.top + 60, -11904442);
      g.method_44379(px0, this.top + 8, px1, this.top + 60);
      String shown = CustomPing.cleanName(this.name);
      Ping ping = Ping.custom((double)0.0F, (double)0.0F, (double)0.0F, "", shown.isEmpty() ? "Name" : shown, this.item, this.color);
      String me = this.field_22787.method_53462().name();
      this.mod.hud.draw(g, this.field_22793, (float)(px0 + px1) / 2.0F, (float)(this.top + 58), ping, me, (double)5.0F, 1.0F, 1.0F, (float)(System.currentTimeMillis() - this.opened) / 50.0F);
      g.method_44380();
      ItemIcons.Entry hover = this.at((double)mouseX, (double)mouseY);
      class_1799 picked = ItemIcons.get(this.item);
      String label = hover != null ? hover.name() : (picked == null ? "" : picked.method_7964().getString());
      g.method_51433(this.field_22793, this.field_22793.method_27523(label, this.half), px0, this.top + 65, hover != null ? -1 : -7497816, false);
      int cols = this.columns();

      for(int i = 0; i < this.rows() * cols && i + this.scroll * cols < this.found.size(); ++i) {
         ItemIcons.Entry e = (ItemIcons.Entry)this.found.get(i + this.scroll * cols);
         int x = this.left + 8 + i % cols * 18;
         int y = this.gridTop() + i / cols * 18;
         g.method_25294(x, y, x + 18 - 1, y + 18 - 1, e.id().equals(this.item) ? -13664298 : (e == hover ? -11906462 : -14736596));
         g.method_51427(e.stack(), x, y);
      }

      if (this.found.isEmpty()) {
         g.method_51433(this.field_22793, "No match", this.left + 8, this.gridTop() + 6, -7497816, false);
      }

      if (this.totalRows() > this.rows()) {
         int h = this.rows() * 18;
         int bar = Math.max(10, h * this.rows() / this.totalRows());
         int y = this.gridTop() + (h - bar) * this.scroll / (this.totalRows() - this.rows());
         g.method_25294(this.left + this.panelW - 7, y, this.left + this.panelW - 4, y + bar, -7497816);
      }

      super.method_25394(g, mouseX, mouseY, partial);
   }

   public boolean method_25402(class_11909 event, boolean doubleClick) {
      if (event.method_74245() == 0) {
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

      return super.method_25402(event, doubleClick);
   }

   public boolean method_25401(double x, double y, double dx, double dy) {
      this.scroll = Math.max(0, Math.min(this.totalRows() - this.rows(), this.scroll - (int)Math.signum(dy)));
      return true;
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25419() {
      this.field_22787.method_1507(this.parent);
   }
}

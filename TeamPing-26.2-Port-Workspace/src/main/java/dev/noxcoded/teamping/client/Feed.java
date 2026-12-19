package dev.noxcoded.teamping.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_2960;

public final class Feed {
   public static final int LIFE = 80;
   private static final int MAX = 5;
   private final List<Entry> list = new ArrayList();

   public void add(class_2960 icon, String text, int color) {
      this.add(new Entry(icon, (class_1799)null, text, color));
   }

   public void add(class_1799 item, String text, int color) {
      this.add(new Entry((class_2960)null, item, text, color));
   }

   private void add(Entry e) {
      this.list.add(e);
      if (this.list.size() > 5) {
         this.list.remove(0);
      }

   }

   public void tick() {
      for(Entry e : this.list) {
         ++e.age;
      }

      this.list.removeIf((ex) -> ex.age >= 80);
   }

   public List<Entry> all() {
      return this.list;
   }

   public void clear() {
      this.list.clear();
   }

   public static final class Entry {
      public final class_2960 icon;
      public final class_1799 item;
      public final String text;
      public final int color;
      public int age;

      Entry(class_2960 icon, class_1799 item, String text, int color) {
         this.icon = icon;
         this.item = item;
         this.text = text;
         this.color = color;
      }
   }
}

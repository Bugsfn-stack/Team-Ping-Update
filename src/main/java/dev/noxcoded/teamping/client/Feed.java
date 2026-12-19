package dev.noxcoded.teamping.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class Feed {
   public static final int LIFE = 80;
   private static final int MAX = 5;
   private final List<Entry> list = new ArrayList();

   public void add(Identifier icon, String text, int color) {
      this.add(new Entry(icon, (ItemStack)null, text, color));
   }

   public void add(ItemStack item, String text, int color) {
      this.add(new Entry((Identifier)null, item, text, color));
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
      public final Identifier icon;
      public final ItemStack item;
      public final String text;
      public final int color;
      public int age;

      Entry(Identifier icon, ItemStack item, String text, int color) {
         this.icon = icon;
         this.item = item;
         this.text = text;
         this.color = color;
      }
   }
}

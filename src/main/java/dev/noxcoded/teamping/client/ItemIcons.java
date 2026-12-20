package dev.noxcoded.teamping.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class ItemIcons {
   private static final Map<String, ItemStack> CACHE = new HashMap();

   private ItemIcons() {
   }

   public static ItemStack get(String id) {
      if (id != null && !id.isEmpty()) {
         if (CACHE.size() > 500) {
            CACHE.clear();
         }

         ItemStack s = (ItemStack)CACHE.computeIfAbsent(id, (k) -> {
            Identifier i = Identifier.tryParse(k);
            return i == null ? ItemStack.EMPTY : new ItemStack((ItemLike)BuiltInRegistries.ITEM.getValue(i));
         });
         return s.isEmpty() ? null : s;
      } else {
         return null;
      }
   }

   public static List<Entry> all() {
      List<Entry> list = new ArrayList();
      BuiltInRegistries.ITEM.stream().forEach((item) -> {
         ItemStack s = new ItemStack(item);
         if (!s.isEmpty()) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            String text = id.getNamespace().equals("minecraft") ? id.getPath() : id.toString();
            list.add(new Entry(text, s, s.getHoverName().getString()));
         }
      });
      return list;
   }

   public static record Entry(String id, ItemStack stack, String name) {
      boolean matches(String query) {
         return this.name.toLowerCase(Locale.ROOT).contains(query) || this.id.contains(query.replace(' ', '_'));
      }
   }
}

package dev.noxcoded.teamping.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class ItemIcons {
   private static final Map<String, class_1799> CACHE = new HashMap();

   private ItemIcons() {
   }

   public static class_1799 get(String id) {
      if (id != null && !id.isEmpty()) {
         if (CACHE.size() > 500) {
            CACHE.clear();
         }

         class_1799 s = (class_1799)CACHE.computeIfAbsent(id, (k) -> {
            class_2960 i = class_2960.method_12829(k);
            return i == null ? class_1799.field_8037 : new class_1799((class_1935)class_7923.field_41178.method_63535(i));
         });
         return s.method_7960() ? null : s;
      } else {
         return null;
      }
   }

   public static List<Entry> all() {
      List<Entry> list = new ArrayList();
      class_7923.field_41178.method_10220().forEach((item) -> {
         class_1799 s = new class_1799(item);
         if (!s.method_7960()) {
            class_2960 id = class_7923.field_41178.method_10221(item);
            String text = id.method_12836().equals("minecraft") ? id.method_12832() : id.toString();
            list.add(new Entry(text, s, s.method_7964().getString()));
         }
      });
      return list;
   }

   public static record Entry(String id, class_1799 stack, String name) {
      boolean matches(String query) {
         return this.name.toLowerCase(Locale.ROOT).contains(query) || this.id.contains(query.replace(' ', '_'));
      }
   }
}

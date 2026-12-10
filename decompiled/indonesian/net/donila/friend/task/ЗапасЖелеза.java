package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2609;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_7923;

public final class ЗапасЖелеза {
   static final int СЧИТАТЬ = 20;
   static final int ВЕРНИ_ЖДЁТ = 200;
   static final long ДУЕТСЯ = 1200L;
   private ЖелезныеВещи.Расклад расклад = new ЖелезныеВещи.Расклад();
   private long раскладВ = -4611686018427387904L;
   private int вОкне;
   private boolean просил;
   private int просилНужно;
   private boolean просилКамень;
   private class_2338 печка;
   private boolean уличная;
   boolean ставитПечку;
   private class_2338 плавит;
   private int положил;
   private int забрал;
   private int чужого;
   private class_1792 топливо = class_1802.field_8162;
   private int былоРуды = -1;
   private int былоСлитков;
   private int былоТоплива;
   private class_1792 былоТопливо = class_1802.field_8162;
   private boolean сказалУПечки;
   private int долг;
   private ЗапасЖелеза.Что долгЧто = ЗапасЖелеза.Что.СЛИТКИ;
   private UUID долгКто;
   private class_1792 долгВещь = class_1802.field_8162;
   private int топливаЗабрали;
   private UUID топливоКто;
   private class_2338 сломана;
   private boolean сломанаСвоя;
   private UUID сломалКто;
   private int сЗемли;
   private int сЗемлиТоплива;
   private int сЗемлиБыло;
   private long виделДо = -9223372036854775808L;

   public ЗапасЖелеза() {
   }

   public ЖелезныеВещи.Расклад расклад(BoryaEntity who, class_3218 мир) {
      long сейчас = мир.method_8510();
      if (сейчас - this.раскладВ >= 20L || сейчас < this.раскладВ) {
         this.раскладВ = сейчас;
         this.расклад = ЖелезныеВещи.посчитать(who, мир);
      }

      return this.расклад;
   }

   public void пересчитать() {
      this.раскладВ = -4611686018427387904L;
   }

   public boolean нужноЖелезное() {
      return this.расклад.нужно > 0;
   }

   public int вОкне() {
      return this.вОкне;
   }

   boolean просил() {
      return this.просил && this.расклад.нужно <= this.просилНужно;
   }

   void попросил() {
      this.просил = true;
      this.просилНужно = this.расклад.нужно;
   }

   boolean просилКамень() {
      return this.просилКамень;
   }

   void попросилКамень() {
      this.просилКамень = true;
   }

   boolean каменьНаПечку(BoryaEntity who, class_3218 мир, BoryaEntity.Подобрал п) {
      if (!this.просилКамень || п == null || п.от() == null || !ДеревянныеВещи.камень(п.что()) || Печка.вМешке(who)) {
         return false;
      } else if (ЗапасДерева.камняНеХватало(who, п, who.запасДерева().нужны())) {
         return false;
      } else {
         int разом = 0;

         for (BoryaEntity.Подобрал д : who.подобрано()) {
            if (д.когда() == п.когда() && д.от() != null && ДеревянныеВещи.камень(д.что())) {
               разом += д.что().method_7947();
            }
         }

         return Math.max(0, ДеревянныеВещи.камняУНего(who) - разом) < 8 && this.печкуДелать(who, мир);
      }
   }

   private boolean печкуДелать(BoryaEntity who, class_3218 мир) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом == null
         ? false
         : ДелаетВещи.плавить(ЖелезныеВещи.посчитать(who, мир)) > 0
            && Печка.выбрать(who, мир, class_2338.method_49637(дом.x(), (double)дом.низ(), дом.z())) == null;
   }

   public class_2338 печка() {
      return this.печка;
   }

   void печка(class_2338 где, boolean наУлице) {
      this.печка = где == null ? null : где.method_10062();
      this.уличная = где != null && наУлице;
   }

   boolean уличная() {
      return this.печка != null && this.уличная;
   }

   public class_2338 плавит() {
      return this.плавит;
   }

   public int моёВПечке() {
      return this.плавит == null ? 0 : Math.max(0, this.положил - this.забрал);
   }

   boolean сказалУПечки() {
      return this.сказалУПечки;
   }

   void сказалУПечки(boolean да) {
      this.сказалУПечки = да;
   }

   void начать(class_3218 мир, class_2338 где) {
      this.плавит = где.method_10062();
      this.положил = 0;
      this.забрал = 0;
      this.чужого = 0;
      this.сказалУПечки = false;
      this.топливаЗабрали = 0;
      this.снять(мир);
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u043f\u043b\u0430\u0432\u043b\u044e \u0432 \u043f\u0435\u0447\u043a\u0435 {}",
            где.method_23854()
         );
   }

   void положилРуды(class_3218 мир, int сколько) {
      this.положил += сколько;
      this.снять(мир);
      this.пересчитать();
   }

   void положилТопливо(class_3218 мир, class_1792 что) {
      this.топливо = что;
      this.снять(мир);
   }

   void забралСлитки(class_3218 мир, int сколько) {
      this.забрал += сколько;
      this.снять(мир);
      this.пересчитать();
      if (this.моёВПечке() <= 0 && this.долг <= 0) {
         this.кончить();
      }
   }

   void кончить() {
      if (this.плавит != null) {
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u043f\u043b\u0430\u0432\u043a\u0430 \u0432 {} \u043a\u043e\u043d\u0447\u0435\u043d\u0430 (\u043f\u043e\u043b\u043e\u0436\u0438\u043b {}, \u0437\u0430\u0431\u0440\u0430\u043b {})",
               new Object[]{this.плавит.method_23854(), this.положил, this.забрал}
            );
      }

      this.плавит = null;
      this.положил = 0;
      this.забрал = 0;
      this.чужого = 0;
      this.былоРуды = -1;
      this.сказалУПечки = false;
      this.топливаЗабрали = 0;
      this.пересчитать();
   }

   private void снять(class_3218 мир) {
      class_2609 печь = this.плавит == null ? null : Печка.тут(мир, this.плавит);
      if (печь == null) {
         this.былоРуды = -1;
      } else {
         this.былоРуды = Печка.руды(печь);
         this.былоСлитков = Печка.слитков(печь);
         this.былоТоплива = печь.method_5438(1).method_7947();
         this.былоТопливо = печь.method_5438(1).method_7909();
      }
   }

   public int долг() {
      return this.долг;
   }

   ЗапасЖелеза.Что долгЧто() {
      return this.долгЧто;
   }

   class_1657 должник(class_3218 мир) {
      return this.долгКто == null ? null : мир.method_18470(this.долгКто);
   }

   class_2960 фразаВерни() {
      return switch (this.долгЧто) {
         case СЛИТКИ -> Lines.ПЕЧКА_ВЕРНИ_СЛИТКИ;
         case РУДА -> Lines.ПЕЧКА_ВЕРНИ_РУДУ;
         case ТОПЛИВО -> Lines.ПЕЧКА_ВЕРНИ_ТОПЛИВО;
      };
   }

   private boolean подходитДолгу(class_1799 s) {
      return this.долгЧто != ЗапасЖелеза.Что.ТОПЛИВО ? ЖелезныеВещи.железо(s) : s.method_31574(this.долгВещь) || class_2609.method_11195(s);
   }

   int топливаЗабрали() {
      return this.топливаЗабрали;
   }

   void топливоПодложил() {
      this.топливаЗабрали = 0;
   }

   void долгЗаТопливо() {
      if (this.топливаЗабрали > 0 && this.топливоКто != null) {
         this.долг = this.топливаЗабрали;
         this.долгЧто = ЗапасЖелеза.Что.ТОПЛИВО;
         this.долгКто = this.топливоКто;
         this.долгВещь = this.былоТопливо != class_1802.field_8162 ? this.былоТопливо : this.топливо;
         this.топливаЗабрали = 0;
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0442\u043e\u043f\u0438\u0442\u044c \u043d\u0435\u0447\u0435\u043c, \u043f\u0440\u043e\u0448\u0443 \u0432\u0435\u0440\u043d\u0443\u0442\u044c \u0442\u043e\u043f\u043b\u0438\u0432\u043e: {} \u0448\u0442.",
               this.долг
            );
      }
   }

   class_2338 сломана() {
      return this.сломана;
   }

   class_1657 сломалКто(class_3218 мир) {
      return this.сломалКто == null ? null : мир.method_18470(this.сломалКто);
   }

   void сломануЗабыть() {
      this.сломана = null;
      this.сЗемли = 0;
      this.сЗемлиТоплива = 0;
      this.сломалКто = null;
   }

   private void печкуСломали(BoryaEntity who, class_3218 мир) {
      this.сломана = this.плавит;
      this.сЗемлиБыло = ЖелезныеВещи.слитковУНего(who) + ЖелезныеВещи.сырьяУНего(who);
      this.сломанаСвоя = this.плавит.equals(this.печка);
      this.сЗемли = this.моёВПечке();
      this.сЗемлиТоплива = Math.max(0, this.былоТоплива);
      this.сломалКто = Печка.ктоСломал(мир, this.плавит);
      if (this.сломанаСвоя) {
         this.печка = null;
      }

      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u043f\u0435\u0447\u043a\u0438 {} \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435\u0442 ({}), \u043c\u043e\u0435\u0433\u043e \u0431\u044b\u043b\u043e: \u0436\u0435\u043b\u0435\u0437\u0430 {}, \u0442\u043e\u043f\u043b\u0438\u0432\u0430 {}; \u0441\u043b\u043e\u043c\u0430\u043b {}",
            new Object[]{
               this.плавит.method_23854(),
               this.сломанаСвоя ? "\u043c\u043e\u044f" : "\u043d\u0435 \u043c\u043e\u044f",
               this.сЗемли,
               this.сЗемлиТоплива,
               this.сломалКто == null ? "\u043d\u0435 \u0438\u0433\u0440\u043e\u043a" : "\u0438\u0433\u0440\u043e\u043a"
            }
         );
      class_1792 чем = this.былоТопливо;
      this.кончить();
      this.былоТопливо = чем;
   }

   void подобратьСЗемли(BoryaEntity who, class_3218 мир) {
      if (this.сломана != null) {
         List<class_1542> лежит = мир.method_8390(class_1542.class, new class_238(this.сломана).method_1014(5.0), class_1297::method_5805);
         int сам = Math.max(0, ЖелезныеВещи.слитковУНего(who) + ЖелезныеВещи.сырьяУНего(who) - this.сЗемлиБыло);
         int железа = Math.max(0, this.сЗемли - сам);
         int топлива = this.сЗемлиТоплива;
         boolean печка = false;

         for (class_1542 е : лежит) {
            class_1799 s = е.method_6983();
            int беру = 0;
            if (железа > 0 && ЖелезныеВещи.железо(s)) {
               беру = Math.min(железа, s.method_7947());
            } else if (топлива > 0 && this.былоТопливо != class_1802.field_8162 && s.method_31574(this.былоТопливо)) {
               беру = Math.min(топлива, s.method_7947());
            } else if (this.сломанаСвоя && !печка && s.method_31574(class_1802.field_8732)) {
               беру = 1;
            }

            if (беру > 0) {
               class_1799 взял = s.method_7971(беру);
               class_1799 остаток = who.stow(взял.method_7972());
               int легло = беру - остаток.method_7947();
               if (!остаток.method_7960()) {
                  s.method_7933(остаток.method_7947());
               }

               if (ЖелезныеВещи.железо(взял)) {
                  железа -= легло;
               } else if (взял.method_31574(class_1802.field_8732)) {
                  печка = легло > 0;
               } else {
                  топлива -= легло;
               }

               if (s.method_7960()) {
                  е.method_31472();
               } else {
                  е.method_6979(s);
               }
            }
         }

         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u043f\u043e\u0434\u043e\u0431\u0440\u0430\u043b \u0443 \u0441\u043b\u043e\u043c\u0430\u043d\u043d\u043e\u0439 \u043f\u0435\u0447\u043a\u0438: \u0436\u0435\u043b\u0435\u0437\u0430 {} \u0438\u0437 {} (\u0441\u0430\u043c \u043f\u043e \u0434\u043e\u0440\u043e\u0433\u0435 {}), \u0442\u043e\u043f\u043b\u0438\u0432\u0430 {} \u0438\u0437 {}, \u043f\u0435\u0447\u043a\u0443 {}",
               new Object[]{this.сЗемли - железа, this.сЗемли, сам, this.сЗемлиТоплива - топлива, this.сЗемлиТоплива, печка}
            );
         class_1657 кто = this.сломалКто(мир);
         if (железа > 0 && кто != null && кто.method_5805()) {
            this.долг = железа;
            this.долгЧто = ЗапасЖелеза.Что.РУДА;
            this.долгКто = кто.method_5667();
            this.долгВещь = class_1802.field_33400;
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 {} \u043c\u043e\u0435\u0433\u043e \u0436\u0435\u043b\u0435\u0437\u0430 \u0441 \u0437\u0435\u043c\u043b\u0438 \u043f\u043e\u0434\u043e\u0431\u0440\u0430\u043b \u0442\u044b: \u043f\u0440\u043e\u0448\u0443 \u0432\u0435\u0440\u043d\u0443\u0442\u044c",
                  железа
               );
         }

         if (this.сломанаСвоя && Печка.вМешке(who)) {
            class_2338 куда = ДеревянныеВещи.можноПоставить(мир, who, this.сломана) ? this.сломана : ДеревянныеВещи.гдеПоставить(мир, who, this.сломана);
            if (куда != null && Печка.поставить(who, мир, куда)) {
               this.печка = куда.method_10062();
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u043f\u043e\u0441\u0442\u0430\u0432\u0438\u043b \u0441\u0432\u043e\u044e \u043f\u0435\u0447\u043a\u0443 \u0441\u043d\u043e\u0432\u0430 {}",
                     куда.method_23854()
                  );
            }
         }

         this.сломануЗабыть();
         this.пересчитать();
      }
   }

   void наказать(BoryaEntity who, class_3218 мир, class_3222 кто) {
      int отнял = кто == null ? 0 : Печка.отнять(кто, this.долгЧто, this.долгВещь, this.долг);
      int моё = this.моёВПечке();
      int слитков = моё + (this.долгЧто == ЗапасЖелеза.Что.ТОПЛИВО ? 0 : this.долг);
      if (this.плавит != null && моё > 0) {
         Печка.убратьМоё(мир, this.плавит, моё);
      }

      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u043d\u0435 \u0432\u0435\u0440\u043d\u0443\u043b: \u0434\u043e\u043b\u0433 {} {}, \u043e\u0442\u043d\u044f\u043b \u0443 \u0442\u0435\u0431\u044f {}, \u0431\u0435\u0440\u0443 \u0432\u0441\u0451 \u0441\u043f\u043b\u0430\u0432\u043b\u0435\u043d\u043d\u043e\u0435: {} \u0441\u043b\u0438\u0442\u043a\u043e\u0432",
            new Object[]{this.долг, this.долгЧто, отнял, слитков}
         );
      int осталось = слитков;

      while (осталось > 0) {
         int n = Math.min(осталось, 64);
         class_1799 остаток = who.stow(new class_1799(class_1802.field_8620, n));
         if (!остаток.method_7960()) {
            who.method_5775(остаток);
         }

         осталось -= n;
      }

      this.долг = 0;
      this.долгКто = null;
      this.кончить();
      if (кто != null) {
         кто.method_7353(class_2561.method_43471("mcfriend.furnace.jerk"), false);
         long до = мир.method_8510() + 1200L;
         who.дуться(кто, до);
         who.обиделсяЗаПечку(до);
      }
   }

   public boolean просит(BoryaEntity who, class_1799 s) {
      return this.долг > 0 && this.подходитДолгу(s)
         ? true
         : ЖелезныеВещи.делает() && ЖелезныеВещи.железо(s) && this.расклад.нужно > this.расклад.слитков + this.расклад.сырья + this.расклад.вПечке;
   }

   private void подобрал(BoryaEntity who, class_3218 мир, List<BoryaEntity.Подобрал> новое) {
      int дали = 0;
      class_1657 кто = null;
      BoryaEntity.Подобрал камень = null;

      for (BoryaEntity.Подобрал п : новое) {
         class_1799 что = п.что();
         if (п.от() != null) {
            if (this.долг > 0 && this.долгКто != null && this.долгКто.equals(п.от().method_5667()) && this.подходитДолгу(что)) {
               int n = Math.min(this.долг, что.method_7947());
               this.долг -= n;
               this.пересчитать();
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0442\u044b \u0432\u0435\u0440\u043d\u0443\u043b \u0431\u0440\u043e\u0441\u043a\u043e\u043c {} {}, \u0434\u043e\u043b\u0433 \u0442\u0435\u043f\u0435\u0440\u044c {}",
                     new Object[]{n, что.method_7909(), this.долг}
                  );
            } else if (ЖелезныеВещи.делает() && ЖелезныеВещи.железо(что)) {
               дали += что.method_7947();
               кто = п.от();
            } else if (ДеревянныеВещи.камень(что)) {
               камень = п;
            }
         }
      }

      if (камень != null && this.каменьНаПечку(who, мир, камень)) {
         boolean мало = ДеревянныеВещи.камняУНего(who) < 8;
         who.ответить(мало ? Lines.ПЕЧКА_КАМЕНЬ_МАЛО : Lines.ПЕЧКА_КАМЕНЬ_СПАСИБО, камень.от());
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0442\u044b \u0434\u0430\u043b \u0431\u0443\u043b\u044b\u0436\u043d\u0438\u043a\u0430 \u043d\u0430 \u043f\u0435\u0447\u043a\u0443, \u0443 \u043d\u0435\u0433\u043e \u0442\u0435\u043f\u0435\u0440\u044c {} \u0438\u0437 {}, \u043e\u043d \u043f\u0440\u043e\u0441\u0438\u043b: {}",
               new Object[]{
                  ДеревянныеВещи.камняУНего(who),
                  8,
                  мало ? "\u0441\u043f\u0430\u0441\u0438\u0431\u043e, \u043d\u043e \u043c\u0430\u043b\u043e" : "\u0441\u043f\u0430\u0441\u0438\u0431\u043e"
               }
            );
      }

      if (дали > 0) {
         ЖелезныеВещи.Расклад р = ЖелезныеВещи.посчитать(who, мир);
         int было = Math.max(0, р.всего() - дали);
         if (было < р.нужно) {
            who.ответить(this.просил ? Lines.ЖЕЛЕЗО_СПАСИБО : Lines.ЖЕЛЕЗО_БЕЗ_ПРОСЬБЫ, кто);
         }

         this.пересчитать();
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0442\u044b \u0434\u0430\u043b \u0436\u0435\u043b\u0435\u0437\u0430 {}, \u0431\u044b\u043b\u043e {}, \u043d\u0443\u0436\u043d\u043e {}, {}",
               new Object[]{
                  дали,
                  было,
                  р.нужно,
                  this.просил ? "\u043e\u043d \u043f\u0440\u043e\u0441\u0438\u043b" : "\u043e\u043d \u043d\u0435 \u043f\u0440\u043e\u0441\u0438\u043b"
               }
            );
      }
   }

   public void тик(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         BoryaEntity.Подобрал последнее = who.подобрал();
         if (последнее != null && последнее.когда() > this.виделДо) {
            List<BoryaEntity.Подобрал> новое = new ArrayList<>();

            for (BoryaEntity.Подобрал п : who.подобрано()) {
               if (п.когда() > this.виделДо) {
                  новое.add(п);
               }
            }

            this.виделДо = последнее.когда();
            this.подобрал(who, мир, новое);
         }

         if (who.field_6012 % 20 == 0) {
            ЖелезныеВещи.Расклад р = this.расклад(who, мир);
            this.вОкне = ЖелезныеВещи.маска(р);
            if (р.неХватает() <= 0) {
               this.просил = false;
            }

            if (ДеревянныеВещи.камняУНего(who) >= 8 || Печка.вМешке(who)) {
               this.просилКамень = false;
            }
         }

         this.следить(who, мир);
      }
   }

   void проверить(BoryaEntity who, class_3218 мир) {
      this.следить(who, мир);
   }

   private void следить(BoryaEntity who, class_3218 мир) {
      if (this.плавит != null && мир.method_8477(this.плавит)) {
         class_2609 печь = Печка.тут(мир, this.плавит);
         if (печь == null) {
            this.печкуСломали(who, мир);
         } else if (this.былоРуды < 0) {
            this.снять(мир);
         } else {
            int руды = Печка.руды(печь);
            int слитков = Печка.слитков(печь);
            class_1799 вТопке = печь.method_5438(1);
            int дельта = руды + слитков - this.былоРуды - this.былоСлитков;
            if (дельта > 0) {
               int вернул = this.долг > 0 && this.долгЧто != ЗапасЖелеза.Что.ТОПЛИВО ? Math.min(this.долг, дельта) : 0;
               this.долг -= вернул;
               this.положил += вернул;
               this.чужого += дельта - вернул;
               this.пересчитать();
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0432 \u043c\u043e\u044e \u043f\u0435\u0447\u043a\u0443 \u043f\u043e\u0434\u043b\u043e\u0436\u0438\u043b\u0438 {}: \u0432\u0435\u0440\u043d\u0443\u043b \u0434\u043e\u043b\u0433 {}, \u0442\u0432\u043e\u0435\u0433\u043e \u0442\u0435\u043f\u0435\u0440\u044c {}",
                     new Object[]{дельта, вернул, this.чужого}
                  );
            } else if (дельта < 0) {
               int ушло = -дельта;
               int твоё = Math.min(this.чужого, ушло);
               this.чужого -= твоё;
               ушло -= твоё;
               if (ушло > 0) {
                  class_3222 кто = Печка.ктоУПечки(мир, this.плавит);
                  ушло = Math.min(ушло, this.моёВПечке());
                  this.положил -= ушло;
                  if (кто != null && ушло > 0) {
                     boolean слитки = слитков < this.былоСлитков;
                     this.долг = (this.долгЧто == ЗапасЖелеза.Что.ТОПЛИВО ? 0 : this.долг) + ушло;
                     this.долгЧто = слитки ? ЗапасЖелеза.Что.СЛИТКИ : ЗапасЖелеза.Что.РУДА;
                     this.долгКто = кто.method_5667();
                     this.долгВещь = слитки ? class_1802.field_8620 : class_1802.field_33400;
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0442\u044b \u0437\u0430\u0431\u0440\u0430\u043b \u0438\u0437 \u043c\u043e\u0435\u0439 \u043f\u0435\u0447\u043a\u0438 {} {}, \u0434\u043e\u043b\u0433 {}",
                           new Object[]{ушло, this.долгЧто, this.долг}
                        );
                  } else {
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0438\u0437 \u043c\u043e\u0435\u0439 \u043f\u0435\u0447\u043a\u0438 \u043f\u0440\u043e\u043f\u0430\u043b\u043e {} \u0436\u0435\u043b\u0435\u0437\u0430, \u0440\u044f\u0434\u043e\u043c \u043d\u0438\u043a\u043e\u0433\u043e",
                           ушло
                        );
                  }

                  this.пересчитать();
               }
            }

            if (вТопке.method_7947() < this.былоТоплива) {
               int ушло = this.былоТоплива - вТопке.method_7947();
               int полный = class_2609.method_11196().getOrDefault(this.былоТопливо, 0);
               int горит = Печка.горит(мир, печь);
               if (полный > 0 && горит >= полный - 2) {
                  ушло--;
               }

               class_3222 кто = ушло > 0 ? Печка.ктоУПечки(мир, this.плавит) : null;
               if (кто != null) {
                  this.топливаЗабрали += ушло;
                  this.топливоКто = кто.method_5667();
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0442\u044b \u0437\u0430\u0431\u0440\u0430\u043b \u0438\u0437 \u043c\u043e\u0435\u0439 \u043f\u0435\u0447\u043a\u0438 \u0442\u043e\u043f\u043b\u0438\u0432\u043e: {} \u0448\u0442.",
                        ушло
                     );
               }
            } else if (вТопке.method_7947() > this.былоТоплива && this.долг > 0 && this.долгЧто == ЗапасЖелеза.Что.ТОПЛИВО) {
               this.долг = Math.max(0, this.долг - (вТопке.method_7947() - this.былоТоплива));
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0442\u043e\u043f\u043b\u0438\u0432\u043e \u0432\u0435\u0440\u043d\u0443\u043b\u0438 \u0432 \u043f\u0435\u0447\u043a\u0443, \u0434\u043e\u043b\u0433 {}",
                     this.долг
                  );
            }

            this.былоРуды = руды;
            this.былоСлитков = слитков;
            this.былоТоплива = вТопке.method_7947();
            if (!вТопке.method_7960()) {
               this.былоТопливо = вТопке.method_7909();
            }
         }
      }
   }

   public void сброс() {
      this.кончить();
      this.печка = null;
      this.уличная = false;
      this.просил = false;
      this.просилНужно = 0;
      this.просилКамень = false;
      this.долг = 0;
      this.долгКто = null;
      this.топливаЗабрали = 0;
      this.топливоКто = null;
      this.сломануЗабыть();
      this.ставитПечку = false;
      this.пересчитать();
   }

   public void назначитьПечку(class_2338 где) {
      this.печка(где, false);
   }

   public void сохранить(class_2487 t) {
      t.method_10556("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0440\u043e\u0441\u0438\u043b", this.просил);
      t.method_10569("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0440\u043e\u0441\u0438\u043b\u041d\u0443\u0436\u043d\u043e", this.просилНужно);
      t.method_10556("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0440\u043e\u0441\u0438\u043b\u041a\u0430\u043c\u0435\u043d\u044c", this.просилКамень);
      if (this.печка != null) {
         t.method_10544("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0435\u0447\u043a\u0430", this.печка.method_10063());
         t.method_10556("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0435\u0447\u043a\u0430\u041d\u0430\u0423\u043b\u0438\u0446\u0435", this.уличная);
      }

      if (this.плавит != null) {
         t.method_10544("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u043b\u0430\u0432\u0438\u0442", this.плавит.method_10063());
         t.method_10569("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u043e\u043b\u043e\u0436\u0438\u043b", this.положил);
         t.method_10569("\u0416\u0435\u043b\u0435\u0437\u043e\u0417\u0430\u0431\u0440\u0430\u043b", this.забрал);
         t.method_10569("\u0416\u0435\u043b\u0435\u0437\u043e\u0427\u0443\u0436\u043e\u0433\u043e", this.чужого);
         t.method_10556("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u043a\u0430\u0437\u0430\u043b\u0423\u041f\u0435\u0447\u043a\u0438", this.сказалУПечки);
      }

      if (this.долг > 0 && this.долгКто != null) {
         t.method_10569("\u0416\u0435\u043b\u0435\u0437\u043e\u0414\u043e\u043b\u0433", this.долг);
         t.method_10569("\u0416\u0435\u043b\u0435\u0437\u043e\u0414\u043e\u043b\u0433\u0427\u0442\u043e", this.долгЧто.ordinal());
         t.method_25927("\u0416\u0435\u043b\u0435\u0437\u043e\u0414\u043e\u043b\u0433\u041a\u0442\u043e", this.долгКто);
         t.method_10582(
            "\u0416\u0435\u043b\u0435\u0437\u043e\u0414\u043e\u043b\u0433\u0412\u0435\u0449\u044c",
            class_7923.field_41178.method_10221(this.долгВещь).toString()
         );
      }

      if (this.сломана != null) {
         t.method_10544("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u043b\u043e\u043c\u0430\u043d\u0430", this.сломана.method_10063());
         t.method_10556("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u043b\u043e\u043c\u0430\u043d\u0430\u0421\u0432\u043e\u044f", this.сломанаСвоя);
         t.method_10569("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u0417\u0435\u043c\u043b\u0438", this.сЗемли);
         t.method_10569(
            "\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u0417\u0435\u043c\u043b\u0438\u0422\u043e\u043f\u043b\u0438\u0432\u0430", this.сЗемлиТоплива
         );
         t.method_10582(
            "\u0416\u0435\u043b\u0435\u0437\u043e\u0422\u043e\u043f\u043b\u0438\u0432\u043e", class_7923.field_41178.method_10221(this.былоТопливо).toString()
         );
         if (this.сломалКто != null) {
            t.method_25927("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u043b\u043e\u043c\u0430\u043b\u041a\u0442\u043e", this.сломалКто);
         }
      }
   }

   public void прочитать(class_2487 t) {
      this.просил = t.method_10577("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0440\u043e\u0441\u0438\u043b");
      this.просилНужно = t.method_10550("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0440\u043e\u0441\u0438\u043b\u041d\u0443\u0436\u043d\u043e");
      this.просилКамень = t.method_10577("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0440\u043e\u0441\u0438\u043b\u041a\u0430\u043c\u0435\u043d\u044c");
      this.печка = t.method_10545("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0435\u0447\u043a\u0430")
         ? class_2338.method_10092(t.method_10537("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0435\u0447\u043a\u0430"))
         : null;
      this.уличная = t.method_10577("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u0435\u0447\u043a\u0430\u041d\u0430\u0423\u043b\u0438\u0446\u0435");
      this.плавит = t.method_10545("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u043b\u0430\u0432\u0438\u0442")
         ? class_2338.method_10092(t.method_10537("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u043b\u0430\u0432\u0438\u0442"))
         : null;
      this.положил = t.method_10550("\u0416\u0435\u043b\u0435\u0437\u043e\u041f\u043e\u043b\u043e\u0436\u0438\u043b");
      this.забрал = t.method_10550("\u0416\u0435\u043b\u0435\u0437\u043e\u0417\u0430\u0431\u0440\u0430\u043b");
      this.чужого = t.method_10550("\u0416\u0435\u043b\u0435\u0437\u043e\u0427\u0443\u0436\u043e\u0433\u043e");
      this.сказалУПечки = t.method_10577("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u043a\u0430\u0437\u0430\u043b\u0423\u041f\u0435\u0447\u043a\u0438");
      this.былоРуды = -1;
      this.долг = t.method_25928("\u0416\u0435\u043b\u0435\u0437\u043e\u0414\u043e\u043b\u0433\u041a\u0442\u043e")
         ? t.method_10550("\u0416\u0435\u043b\u0435\u0437\u043e\u0414\u043e\u043b\u0433")
         : 0;
      this.долгЧто = ЗапасЖелеза.Что.values()[Math.floorMod(
         t.method_10550("\u0416\u0435\u043b\u0435\u0437\u043e\u0414\u043e\u043b\u0433\u0427\u0442\u043e"), ЗапасЖелеза.Что.values().length
      )];
      this.долгКто = t.method_25928("\u0416\u0435\u043b\u0435\u0437\u043e\u0414\u043e\u043b\u0433\u041a\u0442\u043e")
         ? t.method_25926("\u0416\u0435\u043b\u0435\u0437\u043e\u0414\u043e\u043b\u0433\u041a\u0442\u043e")
         : null;
      this.долгВещь = вещь(t.method_10558("\u0416\u0435\u043b\u0435\u0437\u043e\u0414\u043e\u043b\u0433\u0412\u0435\u0449\u044c"));
      this.сломана = t.method_10545("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u043b\u043e\u043c\u0430\u043d\u0430")
         ? class_2338.method_10092(t.method_10537("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u043b\u043e\u043c\u0430\u043d\u0430"))
         : null;
      this.сломанаСвоя = t.method_10577("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u043b\u043e\u043c\u0430\u043d\u0430\u0421\u0432\u043e\u044f");
      this.сЗемли = t.method_10550("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u0417\u0435\u043c\u043b\u0438");
      this.сЗемлиТоплива = t.method_10550("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u0417\u0435\u043c\u043b\u0438\u0422\u043e\u043f\u043b\u0438\u0432\u0430");
      this.былоТопливо = вещь(t.method_10558("\u0416\u0435\u043b\u0435\u0437\u043e\u0422\u043e\u043f\u043b\u0438\u0432\u043e"));
      this.сломалКто = t.method_25928("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u043b\u043e\u043c\u0430\u043b\u041a\u0442\u043e")
         ? t.method_25926("\u0416\u0435\u043b\u0435\u0437\u043e\u0421\u043b\u043e\u043c\u0430\u043b\u041a\u0442\u043e")
         : null;
      this.пересчитать();
   }

   private static class_1792 вещь(String имя) {
      class_2960 id = имя.isEmpty() ? null : class_2960.method_12829(имя);
      return id == null ? class_1802.field_8162 : (class_1792)class_7923.field_41178.method_10223(id);
   }

   public static enum Что {
      СЛИТКИ,
      РУДА,
      ТОПЛИВО;

      private Что() {
      }
   }
}

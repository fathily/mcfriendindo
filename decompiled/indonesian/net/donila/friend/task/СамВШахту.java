package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Surface;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1540;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2388;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;

public final class СамВШахту implements Task {
   static final int RANK = 2;
   public static final String ИМЯ = "\u0432 \u0441\u0432\u043e\u0435\u0439 \u0448\u0430\u0445\u0442\u0435";
   private static final int ПЕРЕГОН = 6;
   private static final int ВЗМАХ = 6;
   private static final int ИСКАТЬ_ЗА_ТИК = 1000;
   private static final int ДОЙТИ = 300;
   private static final int НЕ_ДОШЁЛ = 3;
   private static final double ТЫ_РЯДОМ = 60.0;
   private static final double ОТ_ДОМА = 36.0;
   private static final double ОТ_ДОМА_ДО = 64.0;
   private static final double БЕЗ_ДОМА_ОТ = 6.0;
   private static final double БЕЗ_ДОМА_ДО = 24.0;
   private static final double ГОЛОДЕН = 3.0;
   private boolean кончил;
   private String что = "";
   private int trip = -1;
   private class_2338 иду;
   private int послалВ;
   private int неДошёл;
   private Трасса поиск;
   private final Deque<class_2338> план = new ArrayDeque<>();
   private int безТрассы;
   private class_2338 кандидат;
   private final Set<Long> плохиеМеста = new HashSet<>();
   private final List<class_2338> неДойти = new ArrayList<>();
   private static final double НЕ_ДОЙТИ_РЯДОМ = 12.0;
   private static final int НЕ_ДОЙТИ_МЕСТ = 4;
   private long местаПохода = -1L;
   private Set<Long> назад;
   private ArrayDeque<class_2338> назадОчередь;
   private long назадПоход = -1L;
   private boolean назадГотов;
   private int назадТиков;
   private static final int НАЗАД_КЛЕТОК = 40000;
   private static final int НАЗАД_ЗА_ТИК = 500;
   private long голоденС = -1L;
   private static final long ГОЛОДЕН_ЖДАТЬ = 600L;
   private Добывает добыча;
   private Кирка.Жила добычаЖила;
   private int добычаС;
   private int добычаБыло;
   public static volatile boolean безДобычиНаСтенде;
   private static final int ДОБЫЧА_НЕ_ДОЛЬШЕ = 4800;
   private class_2338 бью;
   private double сделано;
   private int взмах;
   private int осмотрелНа = -2;
   private boolean выбираюсь;
   private Лаз лазПоиск;
   private final Deque<class_2338> лаз = new ArrayDeque<>();
   private int ходыВ = -1000;
   private int лазНеРаньше;
   private int лазСбоев;
   private boolean лазКопает;
   private int лазаНет;
   private boolean безЛаза;
   private int наЭтаже = -1;
   private Вылазка вылазка;
   private final Set<class_2338> дошёл = new HashSet<>();
   private class_2338 окноСмотрел;
   private boolean упёрлась;
   private final boolean[] этажПройден = new boolean[3];
   private class_2338 осмотрелТут;
   private int мостик;
   private boolean подложил;
   private static final int МОСТИК = 10;
   private static final int ПУСТО_НА_ЭТАЖЕ = 100;
   private int пустых;
   private class_2338 прерванГде;
   private int прерванЭтаж = -1;
   private boolean прерванВПещере;
   private long согналиВ = -4611686018427387904L;
   public static volatile boolean БЕЗ_МНОГО_ЗЛЫХ;
   private static final int ОТ_ЗЛЫХ_НЕ_ДОЛЬШЕ = 200;
   private static final int ОТ_ЗЛЫХ_НЕ_ЧАЩЕ = 200;
   private class_2338 отЗлыхКуда;
   private int отЗлыхС;
   private class_1308 отЗлыхОт;
   private static final double ОТ_ЗЛЫХ_ДЕРЖИТ = 24.0;
   private int отЗлыхНеРаньше;
   private boolean отЗлыхНазад;
   private static final int ОТ_ЗЛЫХ_НАЗАД = 1200;
   private class_2338 рудаНеВзял;
   static final int ОБОРАЧИВАЕТСЯ = 30;
   static final long ОБОРАЧИВАЕТСЯ_НЕ_ЧАЩЕ = 400L;
   static final int ГЛЯНУЛ = 20;
   private final Map<UUID, Long> слушал = new HashMap<>();
   private long обернулсяВ = -4611686018427387904L;
   private int слушаетДо = -1073741824;
   private class_243 глянулКуда;
   private int глянулДо;
   private static final int БЕЗ_ДЕЛА = 400;
   private static final int БЕЗ_ДЕЛА_НА_ХОДУ = 1800;
   private static final double ДЕЛО_ШАГОВ = 4.0;
   private int делоВ;
   private int местоВ;
   private class_243 делоГде;
   private int застрял;
   private static final double ГОСТЬ_БЛИЖЕ = 10.0;
   private static final double ГОСТЬ_РЯДОМ = 24.0;
   private static final double ГОСТЬ_ОТОШЁЛ = 12.0;
   private static final int ГОСТЬ_ЖДАТЬ = 100;
   private class_243 тыБыл;
   private int уходит;
   private static final String[] НЕ_ВХОД = new String[]{
      "\u0433\u043e\u0434\u0438\u0442\u0441\u044f",
      "\u043d\u0435 \u0437\u0435\u043c\u043b\u044f",
      "\u043f\u0435\u0441\u043e\u043a \u0438\u043b\u0438 \u0433\u0440\u0430\u0432\u0438\u0439",
      "\u043f\u043e\u0434 \u043b\u0438\u0441\u0442\u0432\u043e\u0439",
      "\u043d\u0435 \u0432\u0441\u0442\u0430\u0442\u044c",
      "\u0442\u0432\u043e\u0438 \u0431\u043b\u043e\u043a\u0438 \u0440\u044f\u0434\u043e\u043c",
      "\u0432\u043e\u0434\u0430 \u0438\u043b\u0438 \u043b\u0430\u0432\u0430 \u0440\u044f\u0434\u043e\u043c",
      "\u0443\u0436\u0435 \u0441\u043c\u043e\u0442\u0440\u0435\u043b",
      "\u0440\u044f\u0434\u043e\u043c \u0441 \u043c\u0435\u0441\u0442\u043e\u043c, \u043a\u0443\u0434\u0430 \u043d\u0435 \u0434\u043e\u0448\u0451\u043b",
      "\u043c\u0438\u0440 \u043d\u0435 \u0437\u0430\u0433\u0440\u0443\u0436\u0435\u043d",
      "\u043e\u0442\u0442\u0443\u0434\u0430 \u043f\u0435\u0448\u043a\u043e\u043c \u043d\u0430\u0437\u0430\u0434 \u043d\u0435 \u0434\u043e\u0439\u0442\u0438"
   };
   private static final int[] НАЗАД_ШАГИ = new int[]{0, -1, 1, 2, 3};
   private class_2338 кСтупени;
   private boolean кСтупениВход;
   private class_2338 жарДля;
   private boolean жарТам;
   private String плохоПочему = "";
   private class_2338 плохоГде;
   private static final int СРЫВОВ = 2;
   private boolean поЛестнице;
   private int срывов;
   private int дошёлДо = -1;
   private int вышеВсего = 2147483647;
   private int безПодъёма;
   private static final int НЕ_ПОДНИМАЮСЬ = 600;
   public static volatile boolean БЕЗ_СТОРОЖА_ПОДЪЁМА;
   private class_2338 неЧинится;
   private class_2338 чиню;
   private class_2338 крайСказал;
   private static final int ПОЛ_НЕ_ДОЛЬШЕ = 1200;
   private static final int ПОЛ_БЛОК = 8;
   private int полС = -1;
   private int полСтавилВ = -1073741824;
   private static final int ИЗНОС_КАМНЯ = 4;
   private int камней;
   public static volatile boolean НАВЕРХУ_ПО_СТАРОМУ;
   private int камня = 2;
   private class_2338 кКраюОткуда;
   private int кКраюСтоит;
   private boolean ямуСказал;
   private static final int КРАЙ_ВБОК = 3;
   private static final int КРАЙ_ВВЕРХ = 6;
   private static final int К_КРАЮ_РАЗ = 5;
   private static final double ДОНЕСТИ_ДО = 8.0;
   private static final int НЕСТИ_НЕ_ДОЛЬШЕ = 1800;
   private long несуС = -1L;
   private long несуПоход = -1L;
   private final Посылка кТебе = new Посылка();

   public СамВШахту() {
   }

   @Override
   public String name() {
      return "\u0432 \u0441\u0432\u043e\u0435\u0439 \u0448\u0430\u0445\u0442\u0435";
   }

   @Override
   public int rank() {
      return 2;
   }

   @Override
   public String doing() {
      return this.что;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир && !who.method_6113() && !who.вОбмороке()) {
         СвояШахта.Поход п = who.свояШахта().поход();
         if (п != null && !Tiredness.отдыхает(who)) {
            if (п.шаг != СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ) {
               return true;
            }

            return мир.method_8510() >= п.неРаньше && ты(мир, who, п) != null;
         }

         return false;
      }

      return false;
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.что = "";
      this.trip = -1;
      this.иду = null;
      this.неДошёл = 0;
      this.поиск = null;
      this.план.clear();
      if (this.отЗлыхКуда != null && (who.field_6012 - this.отЗлыхС > 200 || who.field_6012 < this.отЗлыхС)) {
         this.отЗлыхКуда = null;
         this.отЗлыхОт = null;
      }

      if (this.отЗлыхНазад && (who.field_6012 - this.отЗлыхС > 1200 || who.field_6012 < this.отЗлыхС)) {
         this.отЗлыхНазад = false;
      }

      this.лазПоиск = null;
      this.лаз.clear();
      this.лазНеРаньше = 0;
      this.лазСбоев = 0;
      this.камня = 2;
      if (who.свояШахта().поход() == null || who.свояШахта().поход().шаг != СвояШахта.Шаг.НАВЕРХ) {
         this.безЛаза = false;
         this.лазаНет = 0;
      }

      this.безТрассы = 0;
      this.кандидат = null;
      this.добыча = null;
      this.добычаЖила = null;
      this.бью = null;
      this.осмотрелНа = -2;
      this.выбираюсь = false;
      this.кСтупени = null;
      this.наЭтаже = -1;
      this.упёрлась = false;
      this.осмотрелТут = null;
      this.окноСмотрел = null;
      this.уходит = 0;
      this.делоГде = null;
      this.застрял = 0;
      this.поЛестнице = false;
      this.срывов = 0;
      this.дошёлДо = -1;
      this.неЧинится = null;
      this.чиню = null;
      this.кТебе.сброс();
      if (this.вылазка != null) {
         this.вылазка.назад = true;
      }

      Arrays.fill(this.этажПройден, false);
      СвояШахта.Поход п = who.свояШахта().поход();
      if (п == null || п.начат != this.несуПоход) {
         this.несуС = -1L;
      }

      if (п != null) {
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0431\u0435\u0440\u0443\u0441\u044c \u0437\u0430 \u043f\u043e\u0445\u043e\u0434: \u0448\u0430\u0433 {}, \u0440\u0443\u0434\u044b {} \u0438\u0437 {} ({}/{}/{}), \u0441\u0442\u0443\u043f\u0435\u043d\u0435\u0439 {}",
               new Object[]{п.шаг, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2], who.свояШахта().ступени().size()}
            );
      }
   }

   @Override
   public void end(BoryaEntity who) {
      this.прерванГде = who.method_24515().method_10062();
      this.прерванЭтаж = this.наЭтаже >= 0 ? this.наЭтаже : who.свояШахта().этажГде(who);
      this.прерванВПещере = this.вылазка != null;
      if (this.добыча != null) {
         this.добыча.end(who);
         this.добыча = null;
         this.добычаЖила = null;
      }

      this.полС = -1;
      who.кирка().самОт = null;
      this.стоять(who);
      who.пешком(false);
      if (this.бью != null && who.method_37908() instanceof class_3218 мир) {
         мир.method_8517(who.method_5628(), this.бью, -1);
      }

      this.бью = null;
      this.поиск = null;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || who.свояШахта().поход() == null;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         СвояШахта ш = who.свояШахта();
         СвояШахта.Поход п = ш.поход();
         if (п == null) {
            this.кончил = true;
         } else {
            СвояШахта.Согнали согнали = ш.взятьСогнали();
            if (согнали != null && (п.шаг == СвояШахта.Шаг.ВНИЗ || п.шаг == СвояШахта.Шаг.НАВЕРХ)) {
               this.послеОпасности(who, мир, ш, п, согнали);
            }

            if (ш.наверхСам() && п.шаг == СвояШахта.Шаг.НАВЕРХ && !this.выбираюсь) {
               this.вылазка = null;
               this.выбираюсь = true;
               this.послалВ = who.field_6012 - 20;
            }

            ш.окно(this.вылазка == null ? null : this.вылазка.окно);
            if (п.шаг != СвояШахта.Шаг.НАВЕРХ) {
               this.вышеВсего = 2147483647;
               this.безПодъёма = 0;
            }

            if (п.шаг != СвояШахта.Шаг.ВНИЗ) {
               this.отЗлыхКуда = null;
            } else if (this.отЗлых(who, мир, ш, п)) {
               return;
            }

            if (!this.слушает(who, мир)) {
               if (п.шаг == СвояШахта.Шаг.ВНИЗ) {
                  this.гость(who, мир, п);
                  this.сторож(who, мир, ш, п);
               }

               if (п.шаг == СвояШахта.Шаг.ВНИЗ || п.шаг == СвояШахта.Шаг.МЕСТО) {
                  String пора = this.пораДомой(who, мир, п);
                  if (пора != null && (this.добыча == null || !терпит(пора))) {
                     this.домой(who, мир, ш, п, пора);
                  }
               }

               if ((п.шаг == СвояШахта.Шаг.ВНИЗ || п.шаг == СвояШахта.Шаг.МЕСТО) && this.голоденС >= 0L && this.ждётЕды(who, мир)) {
                  this.стоять(who);
                  this.что = "\u0445\u043e\u0447\u0435\u0442 \u0435\u0441\u0442\u044c, \u0432 \u0448\u0430\u0445\u0442\u0443 \u043f\u043e\u043a\u0430 \u043d\u0435 \u0438\u0434\u0451\u0442";
                  this.дело(who);
               } else {
                  switch (п.шаг) {
                     case МЕСТО:
                        this.место(who, мир, ш, п);
                        break;
                     case ВНИЗ:
                        this.вниз(who, мир, ш, п);
                        break;
                     case НАВЕРХ:
                        this.наверх(who, мир, ш, п);
                        break;
                     case ОТДАТЬ:
                     case ПРИ_ВСТРЕЧЕ:
                        this.отдать(who, мир, ш, п);
                  }
               }
            }
         }
      }
   }

   private boolean отЗлых(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      if (БЕЗ_МНОГО_ЗЛЫХ) {
         return false;
      } else {
         if (this.отЗлыхНазад) {
            class_1308 от = this.отЗлыхОт;
            if (this.вылазка != null
               && !ш.место(who.method_24515())
               && от != null
               && от.method_5805()
               && от.method_37908() == мир
               && !(от.method_5858(who) > 576.0)
               && !ЗлойВШахте.заСтеной(who, от)
               && who.field_6012 - this.отЗлыхС <= 1200) {
               int стенБыло = ш.стены().size();
               if (who.field_6012 % 5 == 0 && ЗлойВШахте.заложить(who, мир, от)) {
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0443\u0445\u043e\u0434\u0438\u043b \u043e\u0442 \u0437\u043b\u044b\u0445 \u0438\u0437 \u043f\u0435\u0449\u0435\u0440\u044b{}; \u044f \u0432 {}",
                        ш.стены().size() > стенБыло
                           ? " \u0438 \u043f\u0440\u043e\u0445\u043e\u0434 \u0437\u0430 \u0441\u043e\u0431\u043e\u0439 \u0437\u0430\u043b\u043e\u0436\u0438\u043b"
                           : ": \u0434\u043e \u043c\u0435\u043d\u044f \u043e\u043d\u0438 \u0443\u0436\u0435 \u043d\u0435 \u0434\u043e\u0439\u0434\u0443\u0442",
                        who.method_24515().method_23854()
                     );
                  this.отЗлыхНазад = false;
                  this.стоять(who);
                  return true;
               }

               this.вылазка.назад = true;
               this.дело(who);
               return false;
            }

            this.отЗлыхНазад = false;
         }

         if (this.отЗлыхКуда == null) {
            if (who.field_6012 % 10 == 0 && who.field_6012 >= this.отЗлыхНеРаньше) {
               class_1308 от = ЗлойВШахте.многоЗлых(who, мир);
               if (от == null) {
                  return false;
               } else {
                  int сколько = ЗлойВШахте.злыхРядом(who);
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0437\u043b\u044b\u0445 \u0440\u044f\u0434\u043e\u043c {}, \u0431\u043b\u0438\u0436\u043d\u0438\u0439 {} \u0432 {} \u0431\u043b, \u043d\u0430 \u043c\u0435\u043d\u044f \u0435\u0449\u0451 \u043d\u0438\u043a\u0442\u043e \u043d\u0435 \u0438\u0434\u0451\u0442: \u0432 \u043f\u0435\u0449\u0435\u0440\u0443 \u043d\u0435 \u0432\u044b\u0445\u043e\u0436\u0443; \u044f \u0432 {}, \u043d\u0430 \u0441\u0442\u0443\u043f\u0435\u043d\u0438 {} \u0438\u0437 {}",
                        new Object[]{
                           сколько,
                           от.method_5864().method_5897().getString(),
                           String.format(Locale.ROOT, "%.1f", от.method_5739(who)),
                           who.method_24515().method_23854(),
                           ш.гдеЯ(who),
                           ш.ступени().size()
                        }
                     );
                  this.кончитьДобычу(who, мир, п, "\u0440\u044f\u0434\u043e\u043c \u0437\u043b\u044b\u0435");
                  this.дело(who);
                  if (ЗлойВШахте.заложить(who, мир, от)) {
                     this.стоять(who);
                     return true;
                  } else {
                     class_2338 куда = ЗлойВШахте.кудаБежать(who, мир, от, true);
                     if (куда == null && this.вылазка != null && !ш.место(who.method_24515())) {
                        this.вылазка.назад = true;
                        this.отЗлыхНазад = true;
                        this.отЗлыхОт = от;
                        this.отЗлыхС = who.field_6012;
                        McFriend.LOGGER
                           .info(
                              "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0437\u043b\u044b\u0445 \u0440\u044f\u0434\u043e\u043c {}, \u044f \u0432 \u043f\u0435\u0449\u0435\u0440\u0435, \u0441\u0432\u043e\u0439 \u0445\u043e\u0434 \u0434\u0430\u043b\u0435\u043a\u043e: \u0434\u0430\u043b\u044c\u0448\u0435 \u043d\u0435 \u0438\u0434\u0443, \u043f\u043e \u0441\u0432\u043e\u0438\u043c \u0442\u043e\u0447\u043a\u0430\u043c \u043d\u0430\u0437\u0430\u0434 \u043a \u043e\u043a\u043d\u0443 {}; \u044f \u0432 {}",
                              new Object[]{сколько, this.вылазка.окно.method_23854(), who.method_24515().method_23854()}
                           );
                        return false;
                     } else if (куда == null) {
                        this.неЗаложил(
                           who,
                           мир,
                           ш,
                           от,
                           "\u0442\u0443\u0442 \u043d\u0435 \u0437\u0430\u043b\u043e\u0436\u0438\u0442\u044c, \u0438 \u0441\u0432\u043e\u0435\u0433\u043e \u0445\u043e\u0434\u0430 \u0440\u044f\u0434\u043e\u043c \u043d\u0435\u0442"
                        );
                        return false;
                     } else {
                        this.отЗлыхКуда = куда;
                        this.отЗлыхОт = от;
                        this.отЗлыхС = who.field_6012;
                        this.стоять(who);
                        this.что = "\u043e\u0442\u0445\u043e\u0434\u0438\u0442 \u043e\u0442 \u0437\u043b\u044b\u0445";
                        this.идти(who, куда, true);
                        return true;
                     }
                  }
               }
            } else {
               return false;
            }
         } else {
            class_1308 от = this.отЗлыхОт;
            if (от == null || !от.method_5805() || от.method_37908() != мир || от.method_5858(who) > 576.0 || ЗлойВШахте.заСтеной(who, от)) {
               от = ЗлойВШахте.многоЗлых(who, мир);
               this.отЗлыхОт = от;
            }

            if (от == null) {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043e\u0442\u0445\u043e\u0434\u0438\u043b \u043e\u0442 \u0437\u043b\u044b\u0445, \u0430 \u043e\u043d\u0438 \u0443\u0448\u043b\u0438 \u0438\u043b\u0438 \u0434\u043e \u043c\u0435\u043d\u044f \u043d\u0435 \u0434\u043e\u0439\u0434\u0443\u0442: \u0434\u0430\u043b\u044c\u0448\u0435 \u0441\u0432\u043e\u0438\u043c \u0445\u043e\u0434\u043e\u043c; \u044f \u0432 {}",
                     who.method_24515().method_23854()
                  );
               this.отЗлыхКуда = null;
               return false;
            } else {
               this.дело(who);
               boolean дошёл = who.method_24515().method_19771(this.отЗлыхКуда, 1.5) && !this.иду(who);
               int стенБыло = ш.стены().size();
               if ((дошёл || who.field_6012 % 5 == 0) && ЗлойВШахте.заложить(who, мир, от)) {
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043e\u0442\u043e\u0448\u0451\u043b \u043e\u0442 \u0437\u043b\u044b\u0445{}; \u044f \u0432 {}",
                        ш.стены().size() > стенБыло
                           ? " \u0438 \u0445\u043e\u0434 \u0437\u0430\u043b\u043e\u0436\u0438\u043b"
                           : ": \u0434\u043e \u043c\u0435\u043d\u044f \u043e\u043d\u0438 \u0443\u0436\u0435 \u043d\u0435 \u0434\u043e\u0439\u0434\u0443\u0442",
                        who.method_24515().method_23854()
                     );
                  this.стоять(who);
                  this.отЗлыхКуда = null;
                  return true;
               } else {
                  if (дошёл && who.field_6012 - this.отЗлыхС <= 200) {
                     int k = ш.гдеЯ(who);
                     if (k < 0) {
                        k = ш.ближняя(who);
                     }

                     if (k > 0) {
                        this.отЗлыхКуда = ш.ступени().get(k - 1);
                        дошёл = false;
                     }
                  }

                  if (!дошёл && who.field_6012 - this.отЗлыхС <= 200) {
                     this.что = "\u043e\u0442\u0445\u043e\u0434\u0438\u0442 \u043e\u0442 \u0437\u043b\u044b\u0445";
                     this.идти(who, this.отЗлыхКуда, true);
                     return true;
                  } else {
                     this.неЗаложил(
                        who,
                        мир,
                        ш,
                        от,
                        дошёл
                           ? "\u043f\u043e\u0434\u043d\u044f\u043b\u0441\u044f \u0434\u043e \u0432\u0445\u043e\u0434\u0430, \u0430 \u0437\u0430\u043b\u043e\u0436\u0438\u0442\u044c \u0445\u043e\u0434 \u043d\u0435 \u0432\u044b\u0448\u043b\u043e"
                           : "\u043e\u0442\u0445\u043e\u0436\u0443 \u0434\u043e\u043b\u044c\u0448\u0435 \u0434\u0435\u0441\u044f\u0442\u0438 \u0441\u0435\u043a\u0443\u043d\u0434, \u0430 \u0437\u0430\u043b\u043e\u0436\u0438\u0442\u044c \u0445\u043e\u0434 \u043d\u0435 \u0432\u044b\u0448\u043b\u043e"
                     );
                     return false;
                  }
               }
            }
         }
      }
   }

   private void неЗаложил(BoryaEntity who, class_3218 мир, СвояШахта ш, class_1308 от, String почему) {
      class_2338 где = от.method_24515();
      ш.опасно(где);
      ш.согнал(где, List.of(), мир.method_8510());
      this.отЗлыхКуда = null;
      this.отЗлыхНеРаньше = who.field_6012 + 200;
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0437\u043b\u044b\u0445 \u0440\u044f\u0434\u043e\u043c \u043d\u0435\u0441\u043a\u043e\u043b\u044c\u043a\u043e, {}: \u043c\u0435\u0441\u0442\u043e \u0437\u0430\u043f\u043e\u043c\u043d\u0438\u043b, \u0442\u0443\u0434\u0430 \u043d\u0435 \u043f\u043e\u0439\u0434\u0443; \u0437\u043b\u043e\u0439 \u0432 {}, \u044f \u0432 {}",
            new Object[]{почему, где.method_23854(), who.method_24515().method_23854()}
         );
   }

   static boolean слушаетСам(BoryaEntity who) {
      return who.tasks().current() instanceof СамВШахту || ЗлойВШахте.свои(who);
   }

   private boolean слушает(BoryaEntity who, class_3218 мир) {
      if (this.глянулКуда != null && who.field_6012 >= this.глянулДо) {
         Gaze.отпустить(who, this.глянулКуда);
         this.глянулКуда = null;
      }

      if (who.field_6012 < this.слушаетДо) {
         this.что = "\u043e\u0431\u0435\u0440\u043d\u0443\u043b\u0441\u044f \u043d\u0430 \u0437\u0432\u0443\u043a";
         return true;
      } else if (ПодЗемлёй.слушаетСам(who)) {
         return false;
      } else {
         Enemies враги = who.враги();
         class_1308 м = враги.услышан(who);
         if (м == null) {
            return false;
         } else {
            враги.оглянулся(м);
            long сейчас = мир.method_8510();
            this.слушал.values().removeIf(когда -> сейчас - когда > 600L);
            boolean знает = this.слушал.containsKey(м.method_5667());
            class_243 где = м.method_33571();
            double даль = (double)м.method_5739(who);
            boolean близко = даль < 8.0;
            String кто = м.method_5864().method_5897().getString();
            if (!знает && сейчас - this.обернулсяВ >= 400L && who.method_24828() && !who.method_5799() && !who.method_6101()) {
               this.слушал.put(м.method_5667(), сейчас);
               this.обернулсяВ = сейчас;
               this.слушаетДо = who.field_6012 + 30;
               who.стоятьНаЗвук(30);
               who.eyes().выходка(близко ? 5 : 15, 1.0F);
               if (близко) {
                  who.eyes().вздрогнуть(где, 30);
               } else {
                  who.eyes().оглянуться(где, 30);
               }

               this.что = "\u043e\u0431\u0435\u0440\u043d\u0443\u043b\u0441\u044f \u043d\u0430 \u0437\u0432\u0443\u043a";
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0443\u0441\u043b\u044b\u0448\u0430\u043b \u0437\u043b\u043e\u0433\u043e \u2014 {} \u0432 {} \u0431\u043b: \u0432\u0441\u0442\u0430\u043b, \u043e\u0431\u043e\u0440\u0430\u0447\u0438\u0432\u0430\u044e\u0441\u044c{}",
                     new Object[]{кто, String.format(Locale.ROOT, "%.1f", даль), близко ? " \u0440\u044b\u0432\u043a\u043e\u043c" : ""}
                  );
               return true;
            } else {
               if (знает) {
                  this.слушал.put(м.method_5667(), сейчас);
               }

               if (близко) {
                  who.eyes().выходка(5, 1.0F);
               }

               this.глянулКуда = Gaze.вПределахЗрачков(who, где);
               this.глянулДо = who.field_6012 + 20;
               who.eyes().глянуть(this.глянулКуда);
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0443\u0441\u043b\u044b\u0448\u0430\u043b \u0437\u043b\u043e\u0433\u043e \u2014 {} \u0432 {} \u0431\u043b: \u0433\u043b\u044f\u0436\u0443 \u043d\u0430 \u0445\u043e\u0434\u0443",
                     кто,
                     String.format(Locale.ROOT, "%.1f", даль)
                  );
               return false;
            }
         }
      }
   }

   private void дело(BoryaEntity who) {
      this.делоВ = who.field_6012;
      this.местоВ = who.field_6012;
      this.делоГде = who.method_19538();
      this.застрял = 0;
   }

   private void сторож(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      if (this.делоГде != null && this.поиск == null) {
         if (who.method_19538().method_1022(this.делоГде) > 4.0) {
            this.местоВ = who.field_6012;
            this.делоГде = who.method_19538();
         }

         boolean стоит = who.field_6012 - this.местоВ >= 400;
         boolean ходит = who.field_6012 - this.делоВ >= 1800;
         if (стоит || ходит) {
            this.застрял++;
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0437\u0430\u0441\u0442\u0440\u044f\u043b ({} \u0440\u0430\u0437): {} \u0441 \u0431\u0435\u0437 \u0434\u0435\u043b\u0430 ({}), \u0434\u0435\u043b\u0430\u043b \u00ab{}\u00bb, \u0448\u0451\u043b \u043a {}, \u044f \u0432 {}, \u043d\u0430 \u0441\u0442\u0443\u043f\u0435\u043d\u0438 {} \u0438\u0437 {}, \u043d\u0438\u0437 {}, \u0442\u0440\u0430\u0441\u0441\u0430 {} \u0441\u0442\u0443\u043f\u0435\u043d\u0435\u0439, \u0436\u0438\u043b\u0430 {}, \u0432\u044b\u043b\u0430\u0437\u043a\u0430 {}",
                  new Object[]{
                     this.застрял,
                     (who.field_6012 - this.делоВ) / 20,
                     стоит ? "\u043d\u0430 \u043e\u0434\u043d\u043e\u043c \u043c\u0435\u0441\u0442\u0435" : "\u043d\u0430 \u0445\u043e\u0434\u0443",
                     this.что,
                     this.иду == null ? "\u2014" : this.иду.method_23854(),
                     who.method_24515().method_23854(),
                     ш.гдеЯ(who),
                     ш.ступени().size(),
                     ш.есть() ? ш.низ().method_23854() : "\u2014",
                     this.план.size(),
                     this.добыча != null,
                     this.вылазка != null
                  }
               );
            if (this.застрял >= 2) {
               this.домой(who, мир, ш, п, "\u0437\u0430\u0441\u0442\u0440\u044f\u043b");
            } else {
               this.кончитьДобычу(who, мир, п, "\u0437\u0430\u0441\u0442\u0440\u044f\u043b");
               this.стоять(who);
               this.иду = null;
               this.неДошёл = 0;
               this.план.clear();
               this.осмотрелНа = -2;
               this.осмотрелТут = null;
               this.наЭтаже = -1;
               if (this.вылазка != null) {
                  this.вылазка.назад = true;
               }

               this.делоВ = who.field_6012;
               this.местоВ = who.field_6012;
               this.делоГде = who.method_19538();
            }
         }
      } else {
         int было = this.застрял;
         this.дело(who);
         this.застрял = this.поиск != null ? 0 : было;
      }
   }

   private void гость(BoryaEntity who, class_3218 мир, СвояШахта.Поход п) {
      if (who.field_6012 % 10 == 0 && п.бросил.isEmpty()) {
         class_1657 ты = п.чей == null ? null : мир.method_18470(п.чей);
         if (ты != null && ты.method_5805() && !ты.method_7325()) {
            double даль = (double)ты.method_5739(who);
            if (!п.гость) {
               if (даль <= 10.0 && Where.подЗемлёй(мир, who.method_24515()) && Where.подЗемлёй(мир, ты.method_24515())) {
                  п.гость = true;
                  this.тыБыл = ты.method_19538();
                  this.уходит = 0;
                  who.ответить(Lines.САМ_В_ШАХТУ_ТЫ_ПРИШЁЛ, ты);
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0442\u044b \u043f\u0440\u0438\u0448\u0451\u043b \u043a\u043e \u043c\u043d\u0435 ({} \u0431\u043b): \u0440\u0430\u0434, \u043a\u043e\u043f\u0430\u044e \u0434\u0430\u043b\u044c\u0448\u0435; \u0443\u0439\u0434\u0451\u0448\u044c \u2014 \u043f\u043e\u0439\u0434\u0443 \u0441 \u0442\u043e\u0431\u043e\u0439",
                        (int)даль
                     );
               }
            } else if (!(даль <= 24.0) && this.тыБыл != null) {
               if (ты.method_19538().method_1022(this.тыБыл) < 12.0) {
                  this.уходит = 0;
               } else {
                  this.уходит += 10;
                  if (this.уходит >= 100) {
                     п.бросил = "\u0442\u044b \u0443\u0445\u043e\u0434\u0438\u0448\u044c";
                     п.заМной = true;
                     who.ответить(Lines.САМ_В_ШАХТУ_Я_С_ТОБОЙ, ты);
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0442\u044b \u0443\u0445\u043e\u0434\u0438\u0448\u044c ({} \u0431\u043b \u043e\u0442 \u043c\u0435\u043d\u044f): \u0438\u0434\u0443 \u0441 \u0442\u043e\u0431\u043e\u0439, \u043e\u0442\u0434\u0430\u043c, \u0447\u0442\u043e \u043d\u0430\u043a\u043e\u043f\u0430\u043b ({} \u0438\u0437 {})",
                           new Object[]{(int)даль, п.всего(), п.норма}
                        );
                  }
               }
            } else {
               this.тыБыл = ты.method_19538();
               this.уходит = 0;
            }
         } else {
            this.уходит = 0;
         }
      }
   }

   private static boolean терпит(String пора) {
      return "\u043d\u043e\u0440\u043c\u0430".equals(пора) || "20 \u043c\u0438\u043d\u0443\u0442".equals(пора);
   }

   private String пораДомой(BoryaEntity who, class_3218 мир, СвояШахта.Поход п) {
      if (!п.бросил.isEmpty()) {
         return п.бросил;
      } else if (п.набрал()) {
         return "\u043d\u043e\u0440\u043c\u0430";
      } else if (мир.method_8510() - п.начат >= 24000L) {
         return "20 \u043c\u0438\u043d\u0443\u0442";
      } else if (Tiredness.устал(who)) {
         return "\u0443\u0441\u0442\u0430\u043b";
      } else if (!who.естьКирка()) {
         return "\u043d\u0435\u0442 \u043a\u0438\u0440\u043a\u0438";
      } else {
         if (who.meters().value("\u0441\u044b\u0442\u043e\u0441\u0442\u044c") < 3.0) {
            if (Where.подЗемлёй(мир, who.method_24515())) {
               return "\u0433\u043e\u043b\u043e\u0434\u0435\u043d";
            }

            if (this.ждётЕды(who, мир) && мир.method_8510() - this.голоденС >= 600L) {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 {} \u0441 \u0433\u043e\u043b\u043e\u0434\u0435\u043d, \u0435\u0434\u044b \u0441 \u0441\u043e\u0431\u043e\u0439 \u043d\u0435\u0442: \u0432 \u0448\u0430\u0445\u0442\u0443 \u043d\u0435 \u043f\u043e\u0439\u0434\u0443",
                     30L
                  );
               return "\u0433\u043e\u043b\u043e\u0434\u0435\u043d";
            }
         } else {
            this.голоденС = -1L;
         }

         return who.method_6032() <= who.method_6063() / 2.0F ? "\u043c\u0430\u043b\u043e \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u044f" : null;
      }
   }

   private boolean ждётЕды(BoryaEntity who, class_3218 мир) {
      if (!(who.meters().value("\u0441\u044b\u0442\u043e\u0441\u0442\u044c") >= 3.0) && !Where.подЗемлёй(мир, who.method_24515()) && !естьЕда(who)) {
         if (this.голоденС < 0L) {
            this.голоденС = мир.method_8510();
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0433\u043e\u043b\u043e\u0434\u0435\u043d (\u0441\u044b\u0442\u043e\u0441\u0442\u044c {}), \u0435\u0434\u044b \u0441 \u0441\u043e\u0431\u043e\u0439 \u043d\u0435\u0442: \u0432 \u0448\u0430\u0445\u0442\u0443 \u043f\u043e\u043a\u0430 \u043d\u0435 \u0438\u0434\u0443, \u0436\u0434\u0443 \u0435\u0434\u044b",
                  String.format(Locale.ROOT, "%.1f", who.meters().value("\u0441\u044b\u0442\u043e\u0441\u0442\u044c"))
               );
         }

         return true;
      } else {
         this.голоденС = -1L;
         return false;
      }
   }

   private static boolean естьЕда(BoryaEntity who) {
      for (int i = 0; i < who.bag().method_5439(); i++) {
         class_1799 s = who.bag().method_5438(i);
         if (s.method_57826(class_9334.field_50075) && !s.method_31574(class_1802.field_8463) && !s.method_31574(class_1802.field_8367)) {
            return true;
         }
      }

      return false;
   }

   private void домой(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, String почему) {
      п.бросил = почему;
      п.шаг = ш.есть() ? СвояШахта.Шаг.НАВЕРХ : СвояШахта.Шаг.ОТДАТЬ;
      this.кончитьДобычу(who, мир, п, почему);
      who.кирка().самОт = null;
      this.поиск = null;
      this.план.clear();
      this.неДошёл = 0;
      this.иду = null;
      this.наЭтаже = -1;
      this.поЛестнице = false;
      this.срывов = 0;
      this.дошёлДо = -1;
      this.неЧинится = null;
      this.чиню = null;
      if (this.вылазка != null) {
         this.вылазка.назад = true;
      }

      if (this.бью != null) {
         мир.method_8517(who.method_5628(), this.бью, -1);
         this.бью = null;
      }

      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0434\u043e\u043c\u043e\u0439 ({}): \u0440\u0443\u0434\u044b {} \u0438\u0437 {} ({}/{}/{}), \u043f\u0440\u043e\u0448\u043b\u043e {} \u0441, \u044f \u0432 {}",
            new Object[]{
               почему, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2], (мир.method_8510() - п.начат) / 20L, who.method_24515().method_23854()
            }
         );
   }

   private void послеОпасности(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, СвояШахта.Согнали с) {
      if (мир.method_8510() - this.согналиВ >= 600L) {
         п.согнали++;
      }

      this.согналиВ = мир.method_8510();
      class_2338 я = who.method_24515();
      boolean былВПещере = this.прерванВПещере || this.вылазка != null;
      this.вылазка = null;
      class_2338 где = this.прерванГде != null ? this.прерванГде : я;
      Кирка к = who.кирка();
      if (к.жила != null) {
         class_2338 было = к.самОт;
         к.самОт = было != null ? было : я.method_10062();
         к.бросить(мир, "\u043e\u043f\u0430\u0441\u043d\u043e\u0435 \u043c\u0435\u0441\u0442\u043e");
         к.самОт = было;
      }

      int стенаНа = -1;
      class_2338 стенаКлетка = с.стена().isEmpty() ? null : с.стена().get(0);

      for (int i = 0; i < ш.ступени().size() && стенаНа < 0; i++) {
         class_2338 ст = ш.ступени().get(i);

         for (class_2338 кл : с.стена()) {
            if (ст.method_10263() == кл.method_10263()
               && ст.method_10260() == кл.method_10260()
               && кл.method_10264() >= ст.method_10264()
               && кл.method_10264() <= ст.method_10264() + 2) {
               стенаНа = i;
               стенаКлетка = кл;
               break;
            }
         }
      }

      int ступень = ш.гдеЯ(who);
      int этаж = ступень < 0 ? ш.этажГде(who) : -1;
      if (ступень < 0) {
         ступень = этаж >= 0 && ш.этаж(этаж).начат() ? ш.ступени().indexOf(ш.этаж(этаж).площадка()) : ш.ближняя(who);
      }

      boolean домЗаСтеной = стенаНа >= 0 && (стенаНа < ступень || стенаНа == ступень && стенаКлетка.method_10264() >= я.method_10264());
      if (!домЗаСтеной && стенаНа < 0 && стенаКлетка != null && этаж >= 0 && ш.этаж(этаж).начат()) {
         СвояШахта.Этаж э = ш.этаж(этаж);
         class_2338 п0 = э.площадка();
         домЗаСтеной = э.коридорГде(стенаКлетка) >= 0 && э.коридорГде(стенаКлетка) == э.коридорГде(я) && стенаКлетка.method_19455(п0) < я.method_19455(п0);
      }

      if (домЗаСтеной) {
         this.камня = 2;
         ЗлойВШахте.ходЗлых(who, мир, this.камня);
         int брошено = стенаНа >= 1 ? ш.обрезать(стенаНа - 1) : 0;
         if (этаж >= 0 && стенаНа < 0) {
            int коридор = ш.этаж(этаж).коридорГде(я);
            if (коридор >= 0) {
               ш.этаж(этаж).закрыть(коридор);
            }
         }

         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0442\u0443\u0442 \u043e\u043f\u0430\u0441\u043d\u043e (\u0437\u043b\u043e\u0439 \u0431\u044b\u043b \u0432 {}), \u043e\u043d \u043c\u0435\u0436\u0434\u0443 \u043c\u043d\u043e\u0439 \u0438 \u0432\u044b\u0445\u043e\u0434\u043e\u043c: \u0434\u043e\u043c\u043e\u0439, \u043d\u0430\u0432\u0435\u0440\u0445 \u0432\u044b\u0431\u0435\u0440\u0443\u0441\u044c \u0441\u0430\u043c{}; \u0441\u043e\u0433\u043d\u0430\u043b\u0438 {} \u0440\u0430\u0437 \u0437\u0430 \u043f\u043e\u0445\u043e\u0434; \u044f \u0432 {}",
               new Object[]{
                  с.злой().method_23854(),
                  брошено > 0
                     ? ", \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0443 \u043e\u0442 \u0441\u0442\u0435\u043d\u044b \u0432\u043d\u0438\u0437 \u0431\u0440\u043e\u0441\u0430\u044e (\u0441\u0442\u0443\u043f\u0435\u043d\u0435\u0439 "
                        + брошено
                        + ")"
                     : "",
                  п.согнали,
                  я.method_23854()
               }
            );
         this.вылазка = null;
         if (п.шаг == СвояШахта.Шаг.ВНИЗ) {
            this.домой(who, мир, ш, п, "\u0437\u043b\u044b\u0435");
         }

         this.вылазка = null;
         this.выбираюсь = true;
         ш.наверхСам(true);
         this.послалВ = who.field_6012 - 20;
      } else {
         int ниже = -1;

         for (int i = ступень + 1; стенаНа < 0 && !былВПещере && this.прерванЭтаж < 0 && i < ш.ступени().size() && ниже < 0; i++) {
            if (ш.ступени().get(i).method_19771(с.злой(), 8.0)) {
               ниже = i;
            }
         }

         String что;
         if (стенаНа < 0 && ниже < 0) {
            if (былВПещере) {
               что = "\u0432 \u0442\u0443 \u043f\u0435\u0449\u0435\u0440\u0443 \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u0437\u0430\u0433\u043b\u044f\u043d\u0443";
            } else if (this.прерванЭтаж >= 0 && ш.этаж(this.прерванЭтаж).начат()) {
               СвояШахта.Этаж э = ш.этаж(this.прерванЭтаж);
               int коридор = э.коридорГде(где);
               if (коридор < 0) {
                  СвояШахта.Забой з = э.следующий();
                  коридор = з == null ? -1 : з.коридор();
               }

               if (коридор >= 0) {
                  э.закрыть(коридор);
               }

               что = коридор < 0
                  ? "\u044d\u0442\u0430\u0436 " + (this.прерванЭтаж + 1) + " \u0438 \u0442\u0430\u043a \u043a\u043e\u043d\u0447\u0435\u043d"
                  : "\u043a\u043e\u0440\u0438\u0434\u043e\u0440 \u044d\u0442\u0430\u0436\u0430 "
                     + (this.прерванЭтаж + 1)
                     + (коридор == 0 ? " \u0432\u043f\u0440\u0430\u0432\u043e" : " \u0432\u043b\u0435\u0432\u043e")
                     + " \u043e\u0442 \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u044b \u0431\u0440\u043e\u0441\u0430\u044e, "
                     + (
                        э.следующий() == null
                           ? "\u044d\u0442\u0430\u0436 \u043a\u043e\u043d\u0447\u0435\u043d"
                           : "\u043a\u043e\u043f\u0430\u044e \u0432 \u0434\u0440\u0443\u0433\u0443\u044e \u0441\u0442\u043e\u0440\u043e\u043d\u0443"
                     );
            } else {
               что = "\u0442\u0443\u0434\u0430 \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u043f\u043e\u0439\u0434\u0443";
            }
         } else {
            int до = стенаНа >= 0 ? Math.max(0, стенаНа - 1) : Math.max(0, ступень);
            int брошеноx = ш.обрезать(до);
            this.план.clear();
            this.поиск = null;
            this.упёрлась = false;
            this.безТрассы = 0;
            что = "\u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0443 \u043d\u0438\u0436\u0435 \u0441\u0442\u0443\u043f\u0435\u043d\u0438 "
               + до
               + " \u0431\u0440\u043e\u0441\u0430\u044e (\u0441\u0442\u0443\u043f\u0435\u043d\u0435\u0439 "
               + брошеноx
               + "), \u043d\u043e\u0432\u0443\u044e \u043f\u043e\u0432\u0435\u0434\u0443 \u0432 \u0441\u0442\u043e\u0440\u043e\u043d\u0443";
         }

         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0442\u0443\u0442 \u043e\u043f\u0430\u0441\u043d\u043e (\u0437\u043b\u043e\u0439 \u0431\u044b\u043b \u0432 {}): {}; \u0441\u043e\u0433\u043d\u0430\u043b\u0438 {} \u0440\u0430\u0437 \u0437\u0430 \u043f\u043e\u0445\u043e\u0434; \u044f \u0432 {}",
               new Object[]{с.злой().method_23854(), что, п.согнали, я.method_23854()}
            );
         if (п.согнали >= 3 && п.шаг == СвояШахта.Шаг.ВНИЗ) {
            this.домой(who, мир, ш, п, "\u0437\u043b\u044b\u0435");
         }
      }
   }

   private void место(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      if (ш.есть()) {
         п.шаг = СвояШахта.Шаг.ВНИЗ;
      } else {
         if (this.местаПохода != п.начат) {
            this.местаПохода = п.начат;
            this.плохиеМеста.clear();
            this.неДойти.clear();
         }

         if (!this.назадСчитан(who, мир, п)) {
            this.что = "\u0438\u0449\u0435\u0442 \u043c\u0435\u0441\u0442\u043e \u0434\u043b\u044f \u0448\u0430\u0445\u0442\u044b";
            this.стоять(who);
         } else {
            if (this.кандидат == null) {
               this.кандидат = this.найтиМесто(who, мир);
               if (this.кандидат == null) {
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043c\u0435\u0441\u0442\u0430 \u0434\u043b\u044f \u0432\u0445\u043e\u0434\u0430 \u043d\u0435\u0442 (\u0441\u043c\u043e\u0442\u0440\u0435\u043b {} \u043c\u0435\u0441\u0442, \u043d\u0435 \u0434\u043e\u0448\u0451\u043b \u0434\u043e {})",
                        this.плохиеМеста.size(),
                        this.неДойти.size()
                     );
                  this.назад = null;
                  this.домой(who, мир, ш, п, "\u043d\u0435\u0442 \u043c\u0435\u0441\u0442\u0430");
                  return;
               }

               this.неДошёл = 0;
               HomeMemory.Дом дом = who.дом().дом();
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043c\u0435\u0441\u0442\u043e \u0432\u0445\u043e\u0434\u0430 {}, \u043e\u0442 \u043a\u0440\u0430\u044f \u0434\u043e\u043c\u0430 {}",
                     this.кандидат.method_23854(),
                     дом == null
                        ? "\u0434\u043e\u043c\u0430 \u043d\u0435\u0442"
                        : String.format(
                           Locale.ROOT,
                           "%.0f \u0431\u043b",
                           ЗапасБлоков.отКраяДома(дом, (double)this.кандидат.method_10263() + 0.5, (double)this.кандидат.method_10260() + 0.5)
                        )
                  );
            }

            this.что = "\u0438\u0449\u0435\u0442 \u043c\u0435\u0441\u0442\u043e \u0434\u043b\u044f \u0448\u0430\u0445\u0442\u044b";
            if (who.method_5707(class_243.method_24955(this.кандидат)) > 6.25) {
               this.идти(who, this.кандидат, false);
               if (this.неДошёл >= 6) {
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0434\u043e \u043c\u0435\u0441\u0442\u0430 {} \u043d\u0435 \u0434\u043e\u0439\u0442\u0438 (\u044f \u0432 {}): \u0440\u044f\u0434\u043e\u043c \u0441 \u043d\u0438\u043c \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u0438\u0449\u0443; \u0442\u0430\u043a\u0438\u0445 \u043c\u0435\u0441\u0442 {}",
                        new Object[]{this.кандидат.method_23854(), who.method_24515().method_23854(), this.неДойти.size() + 1}
                     );
                  this.плохиеМеста.add(this.кандидат.method_10063());
                  this.неДойти.add(this.кандидат);
                  this.кандидат = null;
                  this.иду = null;
                  this.неДошёл = 0;
                  if (this.неДойти.size() >= 4) {
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043c\u0435\u0441\u0442\u0430 \u0434\u043b\u044f \u0432\u0445\u043e\u0434\u0430 \u043d\u0435\u0442: \u043d\u0435 \u0434\u043e\u0448\u0451\u043b \u0434\u043e {} \u043c\u0435\u0441\u0442",
                           this.неДойти.size()
                        );
                     this.домой(who, мир, ш, п, "\u043d\u0435\u0442 \u043c\u0435\u0441\u0442\u0430");
                  }
               }
            } else {
               this.стоять(who);
               if (this.поиск == null) {
                  this.поиск = new Трасса(мир, who, ш, this.кандидат, -1, -58);
               }

               if (this.поиск.шаг(1000)) {
                  List<class_2338> путь = this.поиск.путь();
                  int узлов = this.поиск.узлов();
                  boolean доДна = this.поиск.доЦели();
                  this.поиск = null;
                  if (путь != null && !путь.isEmpty() && путь.get(путь.size() - 1).method_10264() <= СвояШахта.ЭТАЖИ[0]) {
                     ш.основать(this.кандидат);
                     this.назад = null;
                     this.план.clear();
                     this.план.addAll(путь);
                     п.шаг = СвояШахта.Шаг.ВНИЗ;
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0432\u0445\u043e\u0434 \u0432 {}, \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0430 {}: \u0441\u0442\u0443\u043f\u0435\u043d\u0435\u0439 {}, \u043f\u043e\u0432\u043e\u0440\u043e\u0442\u043e\u0432 {}, \u0443\u0437\u043b\u043e\u0432 \u043f\u043e\u0438\u0441\u043a\u0430 {}",
                           new Object[]{
                              this.кандидат.method_23854(),
                              доДна
                                 ? "\u0434\u043e \u0434\u043d\u0430"
                                 : "\u0434\u043e \u0432\u044b\u0441\u043e\u0442\u044b "
                                    + путь.get(путь.size() - 1).method_10264()
                                    + " (\u0434\u043e \u0434\u043d\u0430 \u043d\u0435 \u043f\u0440\u043e\u0439\u0442\u0438)",
                              путь.size(),
                              повороты(this.кандидат, путь),
                              узлов
                           }
                        );
                     this.кандидат = null;
                  } else {
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043e\u0442 {} \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0443 \u043d\u0435 \u043f\u0440\u043e\u043b\u043e\u0436\u0438\u0442\u044c (\u0443\u0437\u043b\u043e\u0432 {}): \u0438\u0449\u0443 \u0434\u0440\u0443\u0433\u043e\u0435 \u043c\u0435\u0441\u0442\u043e",
                           this.кандидат.method_23854(),
                           узлов
                        );
                     this.плохиеМеста.add(this.кандидат.method_10063());
                     this.кандидат = null;
                     if (this.плохиеМеста.size() >= 8) {
                        this.домой(who, мир, ш, п, "\u043d\u0435\u0442 \u043c\u0435\u0441\u0442\u0430");
                     }
                  }
               }
            }
         }
      }
   }

   private static int повороты(class_2338 от, List<class_2338> путь) {
      int повороты = 0;
      int было = -1;
      class_2338 прошлая = от;

      for (class_2338 с : путь) {
         int сторона = Трасса.сторона(прошлая, с);
         if (было >= 0 && сторона != было) {
            повороты++;
         }

         было = сторона;
         прошлая = с;
      }

      return повороты;
   }

   private class_2338 найтиМесто(BoryaEntity who, class_3218 мир) {
      Set<Long> назад = this.назад;
      class_2338 место = this.найтиМесто(who, мир, назад);
      if (назад == null) {
         return место;
      } else {
         class_2338 безПравила = this.найтиМесто(who, мир, (Set<Long>)null);
         if (место == null) {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043c\u0435\u0441\u0442 \u0432\u0445\u043e\u0434\u0430, \u043e\u0442\u043a\u0443\u0434\u0430 \u0434\u043e\u0439\u0434\u0443 \u043d\u0430\u0437\u0430\u0434 \u043f\u0435\u0448\u043a\u043e\u043c, \u043d\u0435\u0442 (\u043a\u043b\u0435\u0442\u043e\u043a \u043e\u0431\u0445\u043e\u0434\u0430 {}): \u0431\u0435\u0440\u0443, \u043a\u0430\u043a \u0440\u0430\u043d\u044c\u0448\u0435, {}",
                  назад.size(),
                  безПравила == null ? "\u0438 \u0442\u0430\u043a \u043c\u0435\u0441\u0442\u0430 \u043d\u0435\u0442" : безПравила.method_23854()
               );
            return безПравила;
         } else {
            if (!место.equals(безПравила)) {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043c\u0435\u0441\u0442\u043e \u0432\u0445\u043e\u0434\u0430 {} \u0432\u043c\u0435\u0441\u0442\u043e \u0431\u043b\u0438\u0436\u043d\u0435\u0433\u043e {}: \u043e\u0442 \u0431\u043b\u0438\u0436\u043d\u0435\u0433\u043e \u043f\u0435\u0448\u043a\u043e\u043c \u043d\u0430\u0437\u0430\u0434 \u043d\u0435 \u0434\u043e\u0439\u0442\u0438",
                     место.method_23854(),
                     безПравила == null ? "\u2014" : безПравила.method_23854()
                  );
            }

            return место;
         }
      }
   }

   private class_2338 найтиМесто(BoryaEntity who, class_3218 мир, Set<Long> назад) {
      int[] счёт = new int[НЕ_ВХОД.length];
      class_2338 место = this.найтиМесто(who, мир, true, счёт, назад);
      if (место != null) {
         return место;
      } else {
         int[] проще = new int[НЕ_ВХОД.length];
         место = this.найтиМесто(who, мир, false, проще, назад);
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0445\u043e\u0440\u043e\u0448\u0435\u0433\u043e \u043c\u0435\u0441\u0442\u0430 \u0434\u043b\u044f \u0432\u0445\u043e\u0434\u0430 \u043d\u0435\u0442 ({}); {}",
               почемуНет(счёт),
               место == null
                  ? "\u0438 \u043f\u043e\u043f\u0440\u043e\u0449\u0435 \u043d\u0435\u0442 (" + почемуНет(проще) + ")"
                  : "\u0431\u0435\u0440\u0443 \u043f\u043e\u043f\u0440\u043e\u0449\u0435, \u043d\u0430 \u0441\u044b\u043f\u0443\u0447\u0435\u043c \u0438\u043b\u0438 \u043f\u043e\u0434 \u043b\u0438\u0441\u0442\u0432\u043e\u0439: "
                     + место.method_23854()
            );
         return место;
      }
   }

   private boolean назадСчитан(BoryaEntity who, class_3218 мир, СвояШахта.Поход п) {
      if (this.назадПоход == п.начат && this.назадГотов) {
         return true;
      } else {
         HomeMemory.Дом дом = who.дом().дом();
         class_2338 я = who.method_24515();
         int cx = дом != null ? (int)Math.floor(дом.x()) : я.method_10263();
         int cz = дом != null ? (int)Math.floor(дом.z()) : я.method_10260();
         int размах = (дом != null ? 96 : 24) + 8;
         double рост = (double)who.method_17682();
         if (this.назадПоход != п.начат || this.назадОчередь == null) {
            this.назадПоход = п.начат;
            this.назадГотов = false;
            this.назадТиков = 0;
            this.назад = new HashSet<>();
            this.назадОчередь = new ArrayDeque<>();
            if (Terrain.standable(мир, я, рост) && this.назад.add(я.method_10063())) {
               this.назадОчередь.add(я);
            }

            for (int dx = -4; дом != null && dx <= 4; dx++) {
               for (int dz = -4; dz <= 4; dz++) {
                  for (int dy = -1; dy <= 1; dy++) {
                     class_2338 к = class_2338.method_49637(дом.x() + (double)dx, (double)(дом.низ() + dy), дом.z() + (double)dz);
                     if (Math.hypot((double)к.method_10263() + 0.5 - дом.x(), (double)к.method_10260() + 0.5 - дом.z()) <= 3.5
                        && мир.method_22340(к)
                        && !Terrain.wet(мир, к)
                        && Terrain.standable(мир, к, рост)
                        && this.назад.add(к.method_10063())) {
                        this.назадОчередь.add(к);
                     }
                  }
               }
            }
         }

         ArrayDeque<class_2338> очередь = this.назадОчередь;
         Set<Long> были = this.назад;
         int взято = 0;
         this.назадТиков++;

         while (!очередь.isEmpty() && были.size() < 40000 && взято++ < 500) {
            class_2338 сюда = очередь.poll();

            for (class_2350 сторона : class_2353.field_11062) {
               for (int dyx : НАЗАД_ШАГИ) {
                  class_2338 оттуда = сюда.method_10093(сторона).method_10086(dyx);
                  if (Math.abs(оттуда.method_10263() - cx) <= размах
                     && Math.abs(оттуда.method_10260() - cz) <= размах
                     && !были.contains(оттуда.method_10063())
                     && мир.method_22340(оттуда)
                     && !Terrain.wet(мир, оттуда)
                     && Terrain.standable(мир, оттуда, рост)) {
                     boolean пусто = true;

                     for (int y = 2; y <= dyx + 1 && пусто; y++) {
                        class_2338 над = сюда.method_10086(y);
                        пусто = мир.method_8320(над).method_26220(мир, над).method_1110();
                     }

                     if (пусто) {
                        были.add(оттуда.method_10063());
                        очередь.add(оттуда);
                     }
                  }
               }
            }
         }

         if (!очередь.isEmpty() && были.size() < 40000) {
            return false;
         } else {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043e\u0442\u043a\u0443\u0434\u0430 \u0434\u043e\u0439\u0434\u0443 \u043d\u0430\u0437\u0430\u0434 \u043f\u0435\u0448\u043a\u043e\u043c: \u043a\u043b\u0435\u0442\u043e\u043a {}{}, \u0441\u043e\u0441\u0447\u0438\u0442\u0430\u043d\u043e \u0437\u0430 {} \u0442\u0438\u043a\u043e\u0432",
                  new Object[]{
                     были.size(),
                     очередь.isEmpty() ? "" : " (\u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u0441\u0447\u0438\u0442\u0430\u044e)",
                     this.назадТиков
                  }
               );
            this.назадГотов = true;
            this.назадОчередь = null;
            return true;
         }
      }
   }

   private static String почемуНет(int[] счёт) {
      StringBuilder с = new StringBuilder();

      for (int i = 1; i < счёт.length; i++) {
         if (счёт[i] > 0) {
            с.append(с.length() == 0 ? "" : ", ").append(НЕ_ВХОД[i]).append(' ').append(счёт[i]);
         }
      }

      return с.length() == 0
         ? "\u043a\u043b\u0435\u0442\u043e\u043a \u0432 \u043a\u043e\u043b\u044c\u0446\u0435 \u043d\u0435\u0442"
         : "\u043a\u043b\u0435\u0442\u043e\u043a: " + с;
   }

   private class_2338 найтиМесто(BoryaEntity who, class_3218 мир, boolean строго, int[] счёт, Set<Long> назад) {
      HomeMemory.Дом дом = who.дом().дом();
      class_2338 я = who.method_24515();
      int cx = дом != null ? (int)Math.floor(дом.x()) : я.method_10263();
      int cz = дом != null ? (int)Math.floor(дом.z()) : я.method_10260();
      int размах = дом != null ? 96 : 24;
      class_2338 лучшее = null;
      double лучше = 1.7976931348623157E308;
      class_2339 p = new class_2339();

      for (int dx = -размах; dx <= размах; dx += 2) {
         for (int dz = -размах; dz <= размах; dz += 2) {
            int x = cx + dx;
            int z = cz + dz;
            p.method_10103(x, я.method_10264(), z);
            if (дом != null) {
               double край = ЗапасБлоков.отКраяДома(дом, (double)x + 0.5, (double)z + 0.5);
               if (край < 36.0 || край > 64.0) {
                  continue;
               }
            } else {
               double даль = Math.hypot((double)dx, (double)dz);
               if (даль < 6.0 || даль > 24.0) {
                  continue;
               }
            }

            if (!мир.method_8477(p)) {
               счёт[9]++;
            } else {
               int y = мир.method_8624(class_2903.field_13203, x, z);
               p.method_10103(x, y, z);
               double дальx = p.method_10262(я);
               if (!(дальx >= лучше)) {
                  if (this.плохиеМеста.contains(p.method_10063())) {
                     счёт[7]++;
                  } else {
                     boolean тотЖеБерег = false;

                     for (class_2338 н : this.неДойти) {
                        if (Math.hypot((double)(н.method_10263() - x), (double)(н.method_10260() - z)) < 12.0) {
                           тотЖеБерег = true;
                           break;
                        }
                     }

                     if (тотЖеБерег) {
                        счёт[8]++;
                     } else {
                        int почему = вход(мир, who, p, строго);
                        if (почему != 0) {
                           счёт[почему]++;
                        } else if (назад != null && !назад.contains(p.method_10063())) {
                           счёт[10]++;
                        } else {
                           лучшее = p.method_10062();
                           лучше = дальx;
                        }
                     }
                  }
               }
            }
         }
      }

      return лучшее;
   }

   private static int вход(class_3218 мир, BoryaEntity who, class_2338 ноги, boolean строго) {
      class_2338 пол = ноги.method_10074();
      class_2680 земля = мир.method_8320(пол);
      boolean природное = Terrain.natural(земля)
         || земля.method_26164(class_3481.field_36265)
         || земля.method_27852(class_2246.field_9979)
         || земля.method_27852(class_2246.field_10344);
      if (природное && земля.method_26206(мир, пол, class_2350.field_11036) && !земля.method_26164(class_3481.field_15503)) {
         if (строго && земля.method_26204() instanceof class_2346) {
            return 2;
         } else if (строго && !мир.method_8311(ноги)) {
            return 3;
         } else if (!Terrain.standable(мир, ноги, (double)who.method_17682())) {
            return 4;
         } else if (Placed.of(мир).естьРядом(ноги, 3)) {
            return 5;
         } else {
            for (class_2338 к : class_2338.method_10097(ноги.method_10069(-4, -3, -4), ноги.method_10069(4, 1, 4))) {
               if (!мир.method_8316(к).method_15769()) {
                  return 6;
               }
            }

            return 0;
         }
      } else {
         return 1;
      }
   }

   private void вниз(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      if (!ш.есть()) {
         п.шаг = СвояШахта.Шаг.МЕСТО;
      } else if (this.добывать(who, мир, ш, п)) {
         this.поЛестнице = false;
      } else if (this.вылазка != null) {
         this.поЛестнице = false;
         this.вылазка(who, мир, ш, п);
      } else {
         int я = ш.гдеЯ(who);
         int этаж = this.наЭтаже >= 0 ? this.наЭтаже : (я < 0 ? ш.этажГде(who) : -1);
         if (этаж >= 0 && this.этаж(who, мир, ш, п, этаж, я)) {
            this.поЛестнице = false;
         } else if (я < 0) {
            this.сорвался(who);
            if (this.кЛестнице(who, мир, ш)) {
               this.домой(who, мир, ш, п, "\u0434\u043e \u0448\u0430\u0445\u0442\u044b \u043d\u0435 \u0434\u043e\u0439\u0442\u0438");
            }
         } else {
            this.выбираюсь = false;
            this.кСтупени = null;
            if (я != this.осмотрелНа) {
               this.осмотрелНа = я;
               if (this.вПещеру(who, мир, ш, п)) {
                  return;
               }
            }

            class_2338 ступень = ш.ступени().get(я);
            int пояс = СвояШахта.пояс(ступень.method_10264());
            п.перенестиВниз(пояс);
            boolean конец = я == ш.ступени().size() - 1 && (ступень.method_10264() <= -58 || this.упёрлась);
            if (п.надо(пояс) && (СвояШахта.высотаЭтажа(пояс, ступень.method_10264()) || конец)) {
               СвояШахта.Этаж э = ш.этаж(пояс);
               boolean новый = !э.начат()
                  ? ступень.method_10264() == СвояШахта.ЭТАЖИ[пояс] || конец
                  : !э.площадка().equals(ступень)
                     && э.следующий() == null
                     && (пояс == 2 ? ступень.method_10264() > э.площадка().method_10264() : ступень.method_10264() < э.площадка().method_10264());
               if (новый) {
                  int вдоль = я > 0 ? Трасса.сторона(ш.ступени().get(я - 1), ступень) : 0;
                  ш.начатьЭтаж(пояс, ступень, Math.max(0, вдоль));
                  this.этажПройден[пояс] = false;
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043d\u0430\u0447\u0438\u043d\u0430\u044e \u044d\u0442\u0430\u0436 \u043f\u043e\u044f\u0441\u0430 {} \u043d\u0430 \u0432\u044b\u0441\u043e\u0442\u0435 {} \u043e\u0442 \u043f\u043b\u043e\u0449\u0430\u0434\u043a\u0438 {}",
                        new Object[]{пояс + 1, ступень.method_10264(), ступень.method_23854()}
                     );
               }

               if (э.начат() && э.площадка().equals(ступень) && !this.этажПройден[пояс]) {
                  if (э.следующий() != null) {
                     this.наЭтаже = пояс;
                     this.пустых = 0;
                     return;
                  }

                  this.этажПройден[пояс] = true;
               }
            }

            int низ = ш.ступени().size() - 1;
            if (я < низ) {
               if (я > this.дошёлДо) {
                  this.дошёлДо = я;
                  this.срывов = 0;
                  this.дело(who);
               }

               if (!this.чинить(who, мир, ш, п, я, я + 1)) {
                  this.что = "\u0441\u043f\u0443\u0441\u043a\u0430\u0435\u0442\u0441\u044f";
                  this.поЛестнице = true;
                  this.идти(who, ш.ступени().get(Math.min(низ, я + 6)), this.срывов < 2);
                  if (this.неДошёл >= 6 || this.срывов >= 6) {
                     this.домой(who, мир, ш, п, "\u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0443 \u0437\u0430\u0432\u0430\u043b\u0438\u043b\u043e");
                  }
               }
            } else if (ш.низ().method_10264() > -58 && !this.упёрлась) {
               this.копатьСтупень(who, мир, ш, п);
            } else {
               int последний = СвояШахта.пояс(ш.низ().method_10264());
               СвояШахта.Этаж нижний = ш.этаж(последний);
               if (п.надо(последний) && нижний.начат() && нижний.следующий() == null) {
                  int выше = нижний.площадка().method_10264() + 5;
                  int к = -1;

                  for (int i = ш.ступени().size() - 1; i >= 0 && СвояШахта.пояс(выше) == последний && выше <= ш.низ().method_10264() + 20; i--) {
                     if (ш.ступени().get(i).method_10264() == выше) {
                        к = i;
                        break;
                     }
                  }

                  if (к >= 0) {
                     this.что = "\u043f\u043e\u0434\u043d\u0438\u043c\u0430\u0435\u0442\u0441\u044f \u043d\u0430 \u044d\u0442\u0430\u0436 \u0432\u044b\u0448\u0435";
                     this.идти(who, ш.ступени().get(к), true);
                     return;
                  }
               }

               this.домой(
                  who,
                  мир,
                  ш,
                  п,
                  this.упёрлась ? "\u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0430 \u0443\u043f\u0451\u0440\u043b\u0430\u0441\u044c" : "\u0434\u043d\u043e"
               );
            }
         }
      }
   }

   private boolean вПещеру(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      class_2338 я = who.method_24515();
      if (я.equals(this.окноСмотрел) || !п.надо(СвояШахта.пояс(я.method_10264())) || !ш.место(я) || !Where.подЗемлёй(мир, я)) {
         return false;
      } else if (!БЕЗ_МНОГО_ЗЛЫХ && ЗлойВШахте.многоЗлых(who, мир) != null) {
         return false;
      } else {
         this.окноСмотрел = я.method_10062();
         class_2338 куда = Вылазка.дальше(мир, who, ш, я, this.дошёл, true);
         if (куда == null) {
            return false;
         } else {
            this.вылазка = new Вылазка(я, who.field_6012);
            this.вылазка.путь.add(куда);
            this.неДошёл = 0;
            this.осмотрелТут = null;
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0438\u0437 {} \u0432\u0438\u0434\u0435\u043d \u043f\u0440\u043e\u0445\u043e\u0434 \u0432 \u043f\u0435\u0449\u0435\u0440\u0443, \u0433\u0434\u0435 \u044f \u043d\u0435 \u0431\u044b\u043b: \u0437\u0430\u0433\u043b\u044f\u043d\u0443 (\u043f\u0435\u0440\u0432\u0430\u044f \u0442\u043e\u0447\u043a\u0430 {})",
                  я.method_23854(),
                  куда.method_23854()
               );
            return true;
         }
      }
   }

   private void вылазка(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      Вылазка в = this.вылазка;
      class_2338 я = who.method_24515();
      if (!в.назад) {
         String хватит = !п.надо(СвояШахта.пояс(в.окно.method_10264()))
            ? "\u0434\u043e\u043b\u044f \u043f\u043e\u044f\u0441\u0430 \u043d\u0430\u0431\u0440\u0430\u043d\u0430"
            : (
               who.field_6012 - в.начал > 3600
                  ? "\u0442\u0440\u0438 \u043c\u0438\u043d\u0443\u0442\u044b \u043f\u0440\u043e\u0448\u043b\u0438"
                  : (в.длина() > 48.0 ? "\u0434\u0430\u043b\u0435\u043a\u043e \u043e\u0442 \u0448\u0430\u0445\u0442\u044b" : null)
            );
         if (хватит != null) {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0438\u0437 \u043f\u0435\u0449\u0435\u0440\u044b \u043d\u0430\u0437\u0430\u0434 ({}); \u0442\u043e\u0447\u0435\u043a \u043f\u0443\u0442\u0438 {}, \u0440\u0443\u0434\u044b {} \u0438\u0437 {}",
                  new Object[]{хватит, в.путь.size(), п.всего(), п.норма}
               );
            в.назад = true;
         }
      }

      this.что = в.назад
         ? "\u0432\u043e\u0437\u0432\u0440\u0430\u0449\u0430\u0435\u0442\u0441\u044f \u0438\u0437 \u043f\u0435\u0449\u0435\u0440\u044b"
         : "\u043e\u0441\u043c\u0430\u0442\u0440\u0438\u0432\u0430\u0435\u0442 \u043f\u0435\u0449\u0435\u0440\u0443";
      class_2338 цель = в.путь.isEmpty() ? в.окно : в.путь.get(в.путь.size() - 1);
      boolean тут = Math.abs(я.method_10264() - цель.method_10264()) <= 1 && who.method_5707(class_243.method_24955(цель)) <= 1.6900000000000002;
      if (!тут) {
         this.идти(who, цель, true);
         if (this.неДошёл >= 3) {
            this.неДошёл = 0;
            this.иду = null;
            if (в.путь.isEmpty()) {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0438\u0437 \u043f\u0435\u0449\u0435\u0440\u044b \u043a \u043e\u043a\u043d\u0443 {} \u043d\u0435 \u043f\u0440\u043e\u0439\u0442\u0438; \u044f \u0432 {}",
                     в.окно.method_23854(),
                     я.method_23854()
                  );
               this.вылазка = null;
            } else {
               ш.крошка(в.путь.get(в.путь.size() - 1));
               в.путь.remove(в.путь.size() - 1);
            }
         }
      } else {
         this.неДошёл = 0;
         if (в.путь.isEmpty()) {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0432\u0435\u0440\u043d\u0443\u043b\u0441\u044f \u0438\u0437 \u043f\u0435\u0449\u0435\u0440\u044b \u0432 \u0441\u0432\u043e\u0439 \u0445\u043e\u0434 {}; \u0440\u0443\u0434\u044b {} \u0438\u0437 {}",
                  new Object[]{в.окно.method_23854(), п.всего(), п.норма}
               );
            this.вылазка = null;
            this.осмотрелНа = -2;
            this.осмотрелТут = null;
         } else if (в.назад) {
            ш.крошка(цель);
            в.путь.remove(в.путь.size() - 1);
         } else {
            ш.крошка(цель);
            this.дело(who);
            class_2338 дальше = Вылазка.дальше(мир, who, ш, я, this.дошёл, false);
            if (дальше == null) {
               в.путь.remove(в.путь.size() - 1);
            } else {
               в.путь.add(дальше);
            }
         }
      }
   }

   private boolean кЛестнице(BoryaEntity who, class_3218 мир, СвояШахта ш) {
      boolean наверху = Surface.outside(мир, who.method_24515());
      if (this.выбираюсь && !наверху) {
         this.что = "\u0432\u044b\u0431\u0438\u0440\u0430\u0435\u0442\u0441\u044f \u043d\u0430\u0432\u0435\u0440\u0445";
         if (!this.иду(who) && who.field_6012 - this.послалВ >= 20) {
            who.пешком(false);
            if (who.выбратьсяНаверх()) {
               this.trip = who.trip();
               this.послалВ = who.field_6012;
            }
         }

         return false;
      } else {
         if (this.выбираюсь) {
            this.выбираюсь = false;
            this.неДошёл = 0;
            this.кСтупени = null;
         }

         if (this.кСтупени == null || !ш.место(this.кСтупени)) {
            int ближняя = наверху ? 0 : ш.ближняя(who);
            this.кСтупени = ш.ступени().get(ближняя);
            this.кСтупениВход = ближняя == 0;
         }

         this.что = this.кСтупениВход
            ? "\u0438\u0434\u0451\u0442 \u043a \u0441\u0432\u043e\u0435\u0439 \u0448\u0430\u0445\u0442\u0435"
            : "\u0432\u043e\u0437\u0432\u0440\u0430\u0449\u0430\u0435\u0442\u0441\u044f \u043d\u0430 \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0443";
         this.идти(who, this.кСтупени, false);
         if (this.неДошёл >= 3) {
            this.кСтупени = null;
            if (наверху) {
               return true;
            }

            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0434\u043e \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u044b \u043e\u0442\u0441\u044e\u0434\u0430 \u043d\u0435 \u0434\u043e\u0439\u0442\u0438, \u0432\u044b\u0431\u0438\u0440\u0430\u044e\u0441\u044c \u043d\u0430\u0432\u0435\u0440\u0445 \u0438 \u043f\u043e\u0439\u0434\u0443 \u043a \u0432\u0445\u043e\u0434\u0443; \u044f \u0432 {}",
                  who.method_24515().method_23854()
               );
            this.выбираюсь = true;
            this.неДошёл = 0;
            this.стоять(who);
         }

         return false;
      }
   }

   private boolean этаж(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, int пояс, int наСтупени) {
      СвояШахта.Этаж э = ш.этаж(пояс);
      if (!э.начат()) {
         this.наЭтаже = -1;
         return false;
      } else {
         this.наЭтаже = пояс;
         class_2338 я = who.method_24515();
         if (!я.equals(this.осмотрелТут)) {
            this.осмотрелТут = я.method_10062();
            if (this.вПещеру(who, мир, ш, п)) {
               return true;
            }
         }

         boolean нижеНекуда = пояс == СвояШахта.пояс(ш.низ().method_10264()) && (ш.низ().method_10264() <= -58 || this.упёрлась);
         if (this.пустых >= 100 && !this.этажПройден[пояс] && !нижеНекуда) {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u044d\u0442\u0430\u0436 \u043f\u043e\u044f\u0441\u0430 {} \u043d\u0435 \u0434\u0430\u0451\u0442 \u043d\u0443\u0436\u043d\u043e\u0439 \u0440\u0443\u0434\u044b ({} \u0431\u043b\u043e\u043a\u043e\u0432 \u043a\u0430\u043c\u043d\u044f \u043f\u043e\u0434\u0440\u044f\u0434): \u0438\u0434\u0443 \u043d\u0438\u0436\u0435; \u0440\u0443\u0434\u044b {} \u0438\u0437 {} ({}/{}/{})",
                  new Object[]{пояс + 1, this.пустых, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2]}
               );
            this.этажПройден[пояс] = true;
         }

         СвояШахта.Забой з = п.надо(пояс) && !this.этажПройден[пояс] ? э.следующий() : null;
         if (з == null) {
            this.этажПройден[пояс] = true;
            if (наСтупени >= 0) {
               this.наЭтаже = -1;
               this.неДошёл = 0;
               this.мостик = 0;
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0441 \u044d\u0442\u0430\u0436\u0430 {} \u0432\u0435\u0440\u043d\u0443\u043b\u0441\u044f \u043d\u0430 \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0443; \u0440\u0443\u0434\u044b {} \u0438\u0437 {} ({}/{}/{})",
                     new Object[]{пояс + 1, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2]}
                  );
               return false;
            } else {
               this.что = "\u0432\u043e\u0437\u0432\u0440\u0430\u0449\u0430\u0435\u0442\u0441\u044f \u043d\u0430 \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0443";
               this.идти(who, э.площадка(), true);
               return true;
            }
         } else {
            this.что = з.ветка() < 0
               ? "\u043a\u043e\u043f\u0430\u0435\u0442 \u043a\u043e\u0440\u0438\u0434\u043e\u0440"
               : "\u043a\u043e\u043f\u0430\u0435\u0442 \u0432\u0435\u0442\u043a\u0443";
            if (я.equals(з.от()) || я.method_10264() == з.от().method_10264() && who.method_5707(class_243.method_24955(з.от())) <= 0.48999999999999994) {
               Placed твоё = Placed.of(мир);
               if (this.жарко(мир, з.к())) {
                  this.упёрся(э, з, "\u043b\u0430\u0432\u0430 \u0431\u043b\u0438\u0436\u0435 \u0442\u0440\u0451\u0445 \u043a\u043b\u0435\u0442\u043e\u043a");
                  return true;
               } else {
                  for (int i = 1; i >= 0; i--) {
                     class_2338 к = з.к().method_10086(i);
                     class_2680 s = мир.method_8320(к);
                     if (!s.method_26227().method_15769()) {
                        this.упёрся(э, з, "\u0432\u043e\u0434\u0430 \u0438\u043b\u0438 \u043b\u0430\u0432\u0430");
                        return true;
                     }

                     if (!Трасса.пусто(мир, к, s)) {
                        if (!Трасса.ломается(мир, who, ш, твоё, к, s)) {
                           this.упёрся(э, з, "\u043d\u0435\u043b\u044c\u0437\u044f \u043b\u043e\u043c\u0430\u0442\u044c");
                           return true;
                        }

                        this.стоять(who);
                        if (ПодЗемлёй.руда(s) != null) {
                           this.бить(who, мир, п, к, s);
                        } else {
                           this.копнуть(who, мир, к, s);
                        }

                        return true;
                     }

                     if (Трасса.вредит(s)) {
                        this.упёрся(э, з, "\u043e\u043f\u0430\u0441\u043d\u043e\u0435");
                        return true;
                     }
                  }

                  class_2338 пол = з.к().method_10074();
                  class_2680 подНогами = мир.method_8320(пол);
                  if (!подНогами.method_26227().method_15769()) {
                     this.упёрся(э, з, "\u043f\u043e\u0434 \u0445\u043e\u0434\u043e\u043c \u0432\u043e\u0434\u0430 \u0438\u043b\u0438 \u043b\u0430\u0432\u0430");
                     return true;
                  } else if (!подНогами.method_26206(мир, пол, class_2350.field_11036)) {
                     if (!Трасса.пусто(мир, пол, подНогами)) {
                        this.упёрся(э, з, "\u043f\u043e\u0434 \u0445\u043e\u0434\u043e\u043c \u043d\u0435 \u043f\u043e\u043b");
                        return true;
                     } else if (this.мостик >= 10) {
                        this.упёрся(
                           э, з, "\u043f\u0440\u043e\u0432\u0430\u043b \u0434\u043b\u0438\u043d\u043d\u0435\u0435 10 \u0431\u043b\u043e\u043a\u043e\u0432"
                        );
                        this.мостик = 0;
                        return true;
                     } else {
                        this.стоять(who);
                        if (!Burrow.поставить(who, мир, пол)) {
                           this.упёрся(э, з, "\u043f\u0440\u043e\u0432\u0430\u043b, \u0430 \u0431\u043b\u043e\u043a\u043e\u0432 \u043d\u0435\u0442");
                           return true;
                        } else {
                           this.мостик++;
                           this.подложил = true;
                           return true;
                        }
                     }
                  } else {
                     if (!this.подложил) {
                        this.мостик = 0;
                     }

                     this.подложил = false;
                     ш.прошёл(пояс, з);
                     this.дело(who);
                     return true;
                  }
               }
            } else {
               this.идти(who, з.от(), true);
               if (this.неДошёл >= 6) {
                  this.упёрся(э, з, "\u043a \u0437\u0430\u0431\u043e\u044e \u043d\u0435 \u043f\u0440\u043e\u0439\u0442\u0438");
               }

               return true;
            }
         }
      }
   }

   private boolean жарко(class_3218 мир, class_2338 ноги) {
      if (!ноги.equals(this.жарДля)) {
         Heat жар = Heat.of(мир);
         this.жарДля = ноги.method_10062();
         this.жарТам = Math.min(Трасса.жарПосле(мир, жар, ноги), Трасса.жарПосле(мир, жар, ноги.method_10084())) <= 3;
      }

      return this.жарТам;
   }

   private void упёрся(СвояШахта.Этаж э, СвояШахта.Забой з, String почему) {
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 {} \u0443\u043f\u0451\u0440\u0441\u044f \u0432 {}: {}",
            new Object[]{з.ветка() < 0 ? "\u043a\u043e\u0440\u0438\u0434\u043e\u0440" : "\u0432\u0435\u0442\u043a\u0430", з.к().method_23854(), почему}
         );
      э.упёрся(з);
      this.неДошёл = 0;
      this.иду = null;
   }

   private void копатьСтупень(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      class_2338 низ = ш.низ();
      if (this.план.isEmpty()) {
         this.стоять(who);
         this.что = "\u0434\u0443\u043c\u0430\u0435\u0442, \u043a\u0443\u0434\u0430 \u043a\u043e\u043f\u0430\u0442\u044c";
         if (this.поиск == null) {
            List<class_2338> ступени = ш.ступени();
            int сторона = ступени.size() >= 2 ? Трасса.сторона(ступени.get(ступени.size() - 2), низ) : -1;
            this.поиск = new Трасса(мир, who, ш, низ, сторона, -58);
         }

         if (!this.поиск.шаг(1000)) {
            return;
         }

         List<class_2338> путь = this.поиск.путь();
         int узлов = this.поиск.узлов();
         this.поиск = null;
         if (путь == null || путь.isEmpty()) {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043e\u0442 {} \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0443 \u0434\u0430\u043b\u044c\u0448\u0435 \u043d\u0435 \u043f\u0440\u043e\u043b\u043e\u0436\u0438\u0442\u044c (\u0443\u0437\u043b\u043e\u0432 {}): \u0442\u0443\u0442 \u0435\u0451 \u043a\u043e\u043d\u0435\u0446",
                  низ.method_23854(),
                  узлов
               );
            this.упёрлась = true;
            this.осмотрелНа = -2;
            return;
         }

         this.безТрассы = 0;
         this.план.addAll(путь);
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0442\u0440\u0430\u0441\u0441\u0430 \u043e\u0442 {}: \u0435\u0449\u0451 \u0441\u0442\u0443\u043f\u0435\u043d\u0435\u0439 {}, \u043f\u043e\u0432\u043e\u0440\u043e\u0442\u043e\u0432 {}, \u0443\u0437\u043b\u043e\u0432 \u043f\u043e\u0438\u0441\u043a\u0430 {}",
               new Object[]{низ.method_23854(), путь.size(), повороты(низ, путь), узлов}
            );
      }

      class_2338 след = this.план.peekFirst();
      if (Трасса.сторона(низ, след) >= 0 && след.method_10264() <= низ.method_10264() && низ.method_10264() - след.method_10264() <= 1) {
         this.что = "\u043a\u043e\u043f\u0430\u0435\u0442 \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0443";
         switch (this.готовить(who, мир, ш, п, низ, след)) {
            case РАБОТАЮ:
               return;
            case НЕЛЬЗЯ:
               this.переложить(who, this.плохоГде, this.плохоПочему);
               return;
            default:
               ш.добавить(след);
               this.план.pollFirst();
               this.дело(who);
         }
      } else {
         this.план.clear();
      }
   }

   private static String вокруг(class_3218 мир, BoryaEntity who, СвояШахта ш) {
      class_2338 я = who.method_24515();
      StringBuilder с = new StringBuilder("\u043d\u043e\u0433\u0438 ")
         .append(я.method_23854())
         .append(", \u043d\u0430 \u0437\u0435\u043c\u043b\u0435 ")
         .append(who.method_24828());

      for (int dy = 2; dy >= -2; dy--) {
         с.append(" | y").append(dy > 0 ? "+" : "").append(dy).append(":");

         for (int dz = -1; dz <= 1; dz++) {
            с.append(dz == -1 ? " " : " / ");

            for (int dx = -1; dx <= 1; dx++) {
               class_2338 к = я.method_10069(dx, dy, dz);
               class_2680 s = мир.method_8320(к);
               String имя = s.method_26215() ? "." : class_7923.field_41175.method_10221(s.method_26204()).method_12832();
               с.append(dx == -1 ? "" : " ").append(ш.место(к) ? "(\u0421)" : "").append(имя);
            }
         }
      }

      с.append(" | \u0440\u044f\u0434\u043e\u043c:");
      int рядом = 0;

      for (class_1297 кто : мир.method_8335(who, who.method_5829().method_1014(2.0))) {
         с.append(' ').append(class_7923.field_41177.method_10221(кто.method_5864()).method_12832()).append('@').append(кто.method_24515().method_23854());
         if (++рядом >= 8) {
            break;
         }
      }

      if (рядом == 0) {
         с.append(" \u043d\u0438\u043a\u043e\u0433\u043e");
      }

      if (who.method_5854() != null) {
         с.append(" | \u0441\u0438\u0434\u0438\u0442 \u0432 ").append(class_7923.field_41177.method_10221(who.method_5854().method_5864()).method_12832());
      }

      return с.toString();
   }

   private СамВШахту.Ступень нельзя(class_2338 где, String почему) {
      this.плохоГде = где;
      this.плохоПочему = почему;
      return СамВШахту.Ступень.НЕЛЬЗЯ;
   }

   private СамВШахту.Ступень готовить(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, class_2338 от, class_2338 след) {
      return this.готовить(who, мир, ш, п, от, след, false);
   }

   private СамВШахту.Ступень готовить(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, class_2338 от, class_2338 след, boolean запас) {
      Placed твоё = Placed.of(мир);
      int выше = след.method_10264() >= от.method_10264() && !запас ? 1 : 2;
      if (this.жарко(мир, след)) {
         return this.нельзя(след, "\u043b\u0430\u0432\u0430 \u0431\u043b\u0438\u0436\u0435 \u0442\u0440\u0451\u0445 \u043a\u043b\u0435\u0442\u043e\u043a");
      } else {
         List<class_2338> клетки = new ArrayList<>(4);
         if (след.method_10264() > от.method_10264()) {
            клетки.add(от.method_10086(2));
         }

         for (int i = выше; i >= 0; i--) {
            клетки.add(след.method_10086(i));
         }

         for (class_2338 к : клетки) {
            class_2680 s = мир.method_8320(к);
            if (!s.method_26227().method_15769()) {
               return this.нельзя(к, "\u0432\u043e\u0434\u0430 \u0438\u043b\u0438 \u043b\u0430\u0432\u0430");
            }

            if (!Трасса.пусто(мир, к, s)) {
               if (!Трасса.ломается(мир, who, ш, твоё, к, s, this.лазКопает)) {
                  return this.нельзя(к, "\u043d\u0435\u043b\u044c\u0437\u044f \u043b\u043e\u043c\u0430\u0442\u044c");
               }

               this.стоять(who);
               if (ПодЗемлёй.руда(s) != null) {
                  this.бить(who, мир, п, к, s);
               } else {
                  this.копнуть(who, мир, к, s);
               }

               return СамВШахту.Ступень.РАБОТАЮ;
            }

            if (Трасса.вредит(s)) {
               return this.нельзя(к, "\u043e\u043f\u0430\u0441\u043d\u043e\u0435");
            }
         }

         class_2338 верх = след.method_10086(выше);
         if (!мир.method_18467(
               class_1540.class,
               new class_238(
                  (double)след.method_10263(),
                  (double)след.method_10264(),
                  (double)след.method_10260(),
                  (double)след.method_10263() + 1.0,
                  (double)след.method_10264() + 16.0,
                  (double)след.method_10260() + 1.0
               )
            )
            .isEmpty()) {
            this.стоять(who);
            return СамВШахту.Ступень.РАБОТАЮ;
         } else {
            class_2338 над = верх.method_10084();
            class_2680 сверху = мир.method_8320(над);
            if (сверху.method_26204() instanceof class_2346
               && class_2346.method_10128(мир.method_8320(верх))
               && Трасса.ломается(мир, who, ш, твоё, над, сверху, this.лазКопает)) {
               this.стоять(who);
               this.копнуть(who, мир, над, сверху);
               return СамВШахту.Ступень.РАБОТАЮ;
            } else {
               class_2338 пол = след.method_10074();
               class_2680 подНогами = мир.method_8320(пол);
               if (!подНогами.method_26227().method_15769()) {
                  return this.нельзя(
                     пол,
                     "\u043f\u043e\u0434 \u0441\u0442\u0443\u043f\u0435\u043d\u044c\u044e \u0432\u043e\u0434\u0430 \u0438\u043b\u0438 \u043b\u0430\u0432\u0430"
                  );
               } else if (!подНогами.method_26206(мир, пол, class_2350.field_11036)) {
                  if (!Трасса.пусто(мир, пол, подНогами)) {
                     return this.нельзя(пол, "\u043f\u043e\u0434 \u0441\u0442\u0443\u043f\u0435\u043d\u044c\u044e \u043d\u0435 \u043f\u043e\u043b");
                  } else if (who.method_5829().method_994(new class_238(пол)) && !БЕЗ_СТОРОЖА_ПОДЪЁМА) {
                     if (!who.method_24515().equals(от) && !who.гдеСтоит().equals(от)) {
                        this.идти(who, от, true);
                     } else {
                        if (!who.method_24515().equals(от) && !от.equals(this.крайСказал)) {
                           this.крайСказал = от;
                           McFriend.LOGGER
                              .info(
                                 "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0441\u0442\u043e\u044e \u043d\u0430 \u043a\u0440\u0430\u044e \u0441\u0432\u043e\u0435\u0439 \u0441\u0442\u0443\u043f\u0435\u043d\u0438 {}, \u0441\u0435\u0440\u0435\u0434\u0438\u043d\u043e\u0439 \u043d\u0430\u0434 {}: \u0432\u0441\u0442\u0430\u044e \u043d\u0430 \u0441\u0435\u0440\u0435\u0434\u0438\u043d\u0443",
                                 от.method_23854(),
                                 who.method_24515().method_23854()
                              );
                        }

                        this.стоять(who);
                        class_243 v = who.method_18798();
                        who.method_18800(0.0, v.field_1351, 0.0);
                        who.method_5808(
                           (double)от.method_10263() + 0.5, who.method_23318(), (double)от.method_10260() + 0.5, who.method_36454(), who.method_36455()
                        );
                     }

                     return СамВШахту.Ступень.РАБОТАЮ;
                  } else {
                     this.стоять(who);
                     if (БЕЗ_СТОРОЖА_ПОДЪЁМА && who.method_5829().method_994(new class_238(пол))) {
                        if (who.method_24515().equals(от)) {
                           class_243 v = who.method_18798();
                           who.method_18800(0.0, v.field_1351, 0.0);
                           who.method_5808(
                              (double)от.method_10263() + 0.5, who.method_23318(), (double)от.method_10260() + 0.5, who.method_36454(), who.method_36455()
                           );
                        } else {
                           this.идти(who, от, true);
                        }

                        return СамВШахту.Ступень.РАБОТАЮ;
                     } else {
                        if (!Burrow.поставить(who, мир, пол)) {
                           McFriend.LOGGER
                              .info(
                                 "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043f\u043e\u0434 \u0441\u0442\u0443\u043f\u0435\u043d\u044c {} \u043d\u0435\u0447\u0435\u0433\u043e \u043f\u043e\u0434\u043b\u043e\u0436\u0438\u0442\u044c",
                                 след.method_23854()
                              );
                           this.домой(who, мир, ш, п, "\u043d\u0435\u0442 \u0431\u043b\u043e\u043a\u043e\u0432");
                        }

                        return СамВШахту.Ступень.РАБОТАЮ;
                     }
                  }
               } else {
                  return СамВШахту.Ступень.ГОТОВА;
               }
            }
         }
      }
   }

   private boolean чинить(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, int от, int к) {
      class_2338 тут = ш.ступени().get(от);
      class_2338 след = ш.ступени().get(к);
      if (!who.method_24515().method_19771(тут, 1.5)) {
         return false;
      } else {
         switch (this.готовить(who, мир, ш, п, тут, след)) {
            case РАБОТАЮ:
               if (!след.equals(this.чиню)) {
                  this.чиню = след;
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0441\u0442\u0443\u043f\u0435\u043d\u044c {} \u043d\u0435 \u043f\u0440\u043e\u0439\u0442\u0438: \u0447\u0438\u043d\u044e \u0435\u0451; \u044f \u043d\u0430 \u0441\u0442\u0443\u043f\u0435\u043d\u0438 {}",
                        след.method_23854(),
                        тут.method_23854()
                     );
               }

               this.что = "\u0447\u0438\u043d\u0438\u0442 \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0443";
               return true;
            case НЕЛЬЗЯ:
               if (!след.equals(this.неЧинится)) {
                  this.неЧинится = след;
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0441\u0442\u0443\u043f\u0435\u043d\u044c {} \u043d\u0435 \u043f\u043e\u0447\u0438\u043d\u0438\u0442\u044c: {} \u0432 {}",
                        new Object[]{след.method_23854(), this.плохоПочему, this.плохоГде.method_23854()}
                     );
               }

               return false;
            default:
               return false;
         }
      }
   }

   private void сорвался(BoryaEntity who) {
      if (this.поЛестнице) {
         this.поЛестнице = false;
         this.срывов++;
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0441\u043e\u0448\u0451\u043b \u0441 \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u044b, \u043d\u0435 \u0434\u043e\u0439\u0434\u044f ({} \u0440\u0430\u0437 \u043f\u043e\u0434\u0440\u044f\u0434); \u044f \u0432 {}",
               this.срывов,
               who.method_24515().method_23854()
            );
      }
   }

   private void переложить(BoryaEntity who, class_2338 где, String почему) {
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0441\u0442\u0443\u043f\u0435\u043d\u044c \u043d\u0435 \u0432\u044b\u043a\u043e\u043f\u0430\u0442\u044c, {} \u0432 {}: \u0438\u0449\u0443 \u0442\u0440\u0430\u0441\u0441\u0443 \u0437\u0430\u043d\u043e\u0432\u043e",
            почему,
            где.method_23854()
         );
      this.план.clear();
   }

   private boolean добывать(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      if (безДобычиНаСтенде) {
         return false;
      } else {
         Кирка к = who.кирка();
         if (this.добыча == null && this.чинитьПол(who, мир, ш)) {
            return true;
         } else {
            if (this.добыча == null) {
               class_2338 я = who.method_24515();
               if (ш.место(я) || this.вылазка != null && this.дошёл.contains(я)) {
                  к.самОт = я.method_10062();
               }

               if (к.самОт == null) {
                  return false;
               }

               if (к.жила != null) {
                  if (!к.докопать(мир, who)) {
                     к.бросить(мир, "\u0434\u043e\u043a\u0430\u043f\u044b\u0432\u0430\u0442\u044c \u043d\u0435\u043b\u044c\u0437\u044f");
                  } else if (!рядом(к.жила, к.самОт)) {
                     к.докопал(мир);
                  }
               }

               class_2338 начало = к.жила != null ? null : к.найти(мир, who);
               if (!БЕЗ_МНОГО_ЗЛЫХ && (к.жила != null || начало != null) && ЗлойВШахте.многоЗлых(who, мир) != null) {
                  class_2338 ближний = начало != null ? начало : к.следующий(мир, who, null);
                  if (ближний == null || !ближний.equals(this.рудаНеВзял)) {
                     this.рудаНеВзял = ближний == null ? null : ближний.method_10062();
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0440\u0443\u0434\u0430 \u0432 {}, \u0430 \u0437\u043b\u044b\u0445 \u0440\u044f\u0434\u043e\u043c {}: \u043d\u0435 \u0431\u0435\u0440\u0443",
                           ближний == null ? "\u2014" : ближний.method_23854(),
                           ЗлойВШахте.злыхРядом(who)
                        );
                  }

                  if (к.жила != null) {
                     к.бросить(мир, "\u0440\u044f\u0434\u043e\u043c \u0437\u043b\u044b\u0435");
                  } else if (ближний != null) {
                     к.недостать(мир, ближний);
                  }

                  return false;
               }

               boolean злыеЕсть = (к.жила != null || начало != null) && ЗлойВШахте.злойУ(who, who.method_24515(), 32.0) != null;
               if ((!ш.опасные().isEmpty() || злыеЕсть) && (к.жила != null || начало != null)) {
                  class_2338 ближнийx = начало != null ? начало : к.следующий(мир, who, null);
                  class_1308 злой = ближнийx != null && злыеЕсть ? ЗлойВШахте.злойУ(who, ближнийx, 10.0) : null;
                  if (ближнийx != null && (злой != null || ш.опасноБлиже(ближнийx, 10.0))) {
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0440\u0443\u0434\u0430 \u0432 {} \u0443 {}: \u043d\u0435 \u0431\u0435\u0440\u0443",
                           ближнийx.method_23854(),
                           злой != null
                              ? "\u0437\u043b\u043e\u0433\u043e ("
                                 + злой.method_5864().method_5897().getString()
                                 + " \u0432 "
                                 + злой.method_24515().method_23854()
                                 + ")"
                              : "\u043e\u043f\u0430\u0441\u043d\u043e\u0433\u043e \u043c\u0435\u0441\u0442\u0430"
                        );
                     if (к.жила != null) {
                        к.бросить(
                           мир,
                           злой != null
                              ? "\u0440\u044f\u0434\u043e\u043c \u0437\u043b\u043e\u0439"
                              : "\u0443 \u043e\u043f\u0430\u0441\u043d\u043e\u0433\u043e \u043c\u0435\u0441\u0442\u0430"
                        );
                     } else {
                        к.недостать(мир, ближнийx);
                     }

                     return false;
                  }
               }

               if (к.жила == null && начало == null) {
                  return false;
               }

               this.стоять(who);
               this.добыча = new Добывает();
               this.добыча.begin(who);
               this.добычаЖила = к.жила;
               this.добычаС = who.field_6012;
               this.добычаБыло = к.жила == null ? 0 : к.жила.добыто;
               if (this.добычаЖила != null) {
                  class_2338 где = начало != null ? начало : к.следующий(мир, who, null);
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0432\u0438\u0436\u0443 \u0440\u0443\u0434\u0443: {} \u0432 {}, \u0436\u0438\u043b\u0430 {} \u0431\u043b; \u044f \u0432 {}, \u0441\u043c\u043e\u0442\u0440\u044e \u043e\u0442 {}{}",
                        new Object[]{
                           this.добычаЖила.какая.метка,
                           где == null ? "\u2014" : где.method_23854(),
                           this.добычаЖила.блоки.size(),
                           я.method_23854(),
                           к.самОт.method_23854(),
                           начало == null
                              ? " (\u0434\u043e\u043a\u0430\u043f\u044b\u0432\u0430\u044e \u043f\u0440\u0435\u0436\u043d\u044e\u044e, \u043e\u0441\u0442\u0430\u043b\u043e\u0441\u044c "
                                 + к.осталось(мир)
                                 + ")"
                              : ""
                        }
                     );
               }
            }

            if (Лишнее.забит(who) && Лишнее.выкинуть(who).method_7960()) {
               п.бросил = "\u043c\u0435\u0448\u043e\u043a \u043f\u043e\u043b\u043e\u043d";
               this.кончитьДобычу(who, мир, п, "\u043c\u0435\u0448\u043e\u043a \u043f\u043e\u043b\u043e\u043d");
               return true;
            } else {
               int было = п.всего();
               this.добыча.tick(who);
               this.что = this.добыча.doing();
               this.дело(who);
               if (п.всего() > было) {
                  this.пустых = 0;
               }

               if (this.добыча.done(who)) {
                  this.кончитьДобычу(who, мир, п, null);
               } else if (who.field_6012 - this.добычаС > 4800) {
                  this.кончитьДобычу(who, мир, п, "\u0434\u043e\u043b\u0433\u043e");
               }

               return true;
            }
         }
      }
   }

   private boolean чинитьПол(BoryaEntity who, class_3218 мир, СвояШахта ш) {
      Кирка к = who.кирка();
      if (к.полВыбит.isEmpty()) {
         this.полС = -1;
         return false;
      } else {
         к.полВыбит.removeIf(пx -> мир.method_8320(пx).method_26206(мир, пx, class_2350.field_11036));
         if (к.полВыбит.isEmpty()) {
            this.полС = -1;
            return false;
         } else {
            if (this.полС < 0) {
               this.полС = who.field_6012;
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0447\u0438\u043d\u044e \u043f\u043e\u043b \u0441\u0432\u043e\u0435\u0433\u043e \u0445\u043e\u0434\u0430: \u0432\u044b\u0431\u0438\u0442\u043e {} \u0431\u043b, \u044f \u0432 {}",
                     к.полВыбит.size(),
                     who.method_24515().method_23854()
                  );
            }

            if (who.field_6012 - this.полС > 1200) {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043f\u043e\u043b \u0441\u0432\u043e\u0435\u0433\u043e \u0445\u043e\u0434\u0430 \u0437\u0430 {} \u0441 \u043d\u0435 \u043f\u043e\u0447\u0438\u043d\u0438\u043b, \u043e\u0441\u0442\u0430\u0432\u043b\u044f\u044e: {} \u0431\u043b, \u044f \u0432 {}",
                     new Object[]{60, к.полВыбит.size(), who.method_24515().method_23854()}
                  );
               к.полВыбит.clear();
               this.полС = -1;
               this.стоять(who);
               return false;
            } else {
               this.что = "\u0447\u0438\u043d\u0438\u0442 \u0441\u0432\u043e\u0439 \u0445\u043e\u0434";
               this.дело(who);
               class_2338 я = Кирка.гдеСтоит(мир, who);
               if (who.method_24828() && ш.место(я) && !к.полВыбит.contains(я.method_10074())) {
                  class_243 глаза = who.method_33571();

                  for (class_2338 п : к.полВыбит) {
                     class_238 клетка = new class_238(п);
                     if (!(клетка.method_49271(глаза) > 20.25) && !who.method_5829().method_994(клетка)) {
                        this.стоять(who);
                        if (who.field_6012 - this.полСтавилВ < 8) {
                           return true;
                        }

                        class_2680 там = мир.method_8320(п);
                        if (там.method_26227().method_15769() && Трасса.пусто(мир, п, там)) {
                           if (!Burrow.поставить(who, мир, п)) {
                              McFriend.LOGGER
                                 .info(
                                    "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0432\u044b\u0431\u0438\u0442\u044b\u0439 \u043f\u043e\u043b \u0432 {} \u043d\u0435\u0447\u0435\u043c \u0437\u0430\u0434\u0435\u043b\u0430\u0442\u044c, \u043e\u0441\u0442\u0430\u0432\u043b\u044f\u044e {} \u0431\u043b",
                                    п.method_23854(),
                                    к.полВыбит.size()
                                 );
                              к.полВыбит.clear();
                              this.полС = -1;
                              return false;
                           }

                           this.полСтавилВ = who.field_6012;
                           к.полВыбит.remove(п);
                           McFriend.LOGGER
                              .info(
                                 "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043f\u043e\u0441\u0442\u0430\u0432\u0438\u043b \u0431\u043b\u043e\u043a \u043d\u0430 \u043c\u0435\u0441\u0442\u043e \u0432\u044b\u0431\u0438\u0442\u043e\u0433\u043e \u043f\u043e\u043b\u0430 \u0432 {}, \u043e\u0441\u0442\u0430\u043b\u043e\u0441\u044c {}; \u044f \u0432 {}",
                                 new Object[]{п.method_23854(), к.полВыбит.size(), я.method_23854()}
                              );
                           return true;
                        }

                        McFriend.LOGGER
                           .info(
                              "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0432\u044b\u0431\u0438\u0442\u044b\u0439 \u043f\u043e\u043b \u0432 {} \u043d\u0435 \u043f\u043e\u0441\u0442\u0430\u0432\u0438\u0442\u044c: \u0442\u0430\u043c {}",
                              п.method_23854(),
                              там.method_26204()
                           );
                        к.полВыбит.remove(п);
                        return true;
                     }
                  }
               }

               class_2338 место = уДыры(who, мир, ш, к.полВыбит);
               if (место == null) {
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043a \u0432\u044b\u0431\u0438\u0442\u043e\u043c\u0443 \u043f\u043e\u043b\u0443 \u043d\u0435 \u043f\u043e\u0434\u043e\u0439\u0442\u0438, \u043e\u0441\u0442\u0430\u0432\u043b\u044f\u044e: {} \u0431\u043b, \u044f \u0432 {}",
                        к.полВыбит.size(),
                        я.method_23854()
                     );
                  к.полВыбит.clear();
                  this.полС = -1;
                  return false;
               } else {
                  this.идти(who, место, false);
                  return true;
               }
            }
         }
      }
   }

   private static class_2338 уДыры(BoryaEntity who, class_3218 мир, СвояШахта ш, Set<class_2338> дыры) {
      class_2338 лучшая = null;
      double лучше = 1.7976931348623157E308;
      double рука = 16.0;
      class_2338 я = who.method_24515();

      for (class_2338 п : дыры) {
         for (class_2338 к : class_2338.method_10097(п.method_10069(-4, -3, -4), п.method_10069(4, 4, 4))) {
            if (ш.место(к) && !дыры.contains(к.method_10074()) && !к.equals(п)) {
               double д = к.method_10262(я);
               if (!(д >= лучше) && !(new class_238(п).method_49271(Кирка.глазаВ(who, к)) > рука) && Terrain.standable(мир, к, (double)who.method_17682())) {
                  лучше = д;
                  лучшая = к.method_10062();
               }
            }
         }
      }

      return лучшая;
   }

   private static boolean рядом(Кирка.Жила жила, class_2338 от) {
      for (class_2338 б : жила.блоки) {
         if (б.method_10262(от) <= 256.0) {
            return true;
         }
      }

      return false;
   }

   private void кончитьДобычу(BoryaEntity who, class_3218 мир, СвояШахта.Поход п, String почему) {
      if (this.добыча != null) {
         Кирка к = who.кирка();
         Кирка.Жила жила = this.добычаЖила;
         if (почему != null && к.жила != null) {
            к.бросить(мир, почему);
         }

         this.добыча.end(who);
         this.добыча = null;
         this.добычаЖила = null;
         if (жила != null) {
            int[] счёт = Кирка.осталосьОткрыто(мир, who, жила);
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0441 \u0436\u0438\u043b\u043e\u0439 \u0432\u0441\u0451 ({}): \u0432\u0437\u044f\u043b {} \u0438\u0437 {} \u0431\u043b, \u043e\u0441\u0442\u0430\u043b\u043e\u0441\u044c {}, \u043e\u0442\u043a\u0440\u044b\u0442\u044b\u0445 {} (\u0443 \u043b\u0430\u0432\u044b \u0438\u043b\u0438 \u0432\u043e\u0434\u044b {}){}; \u0432 \u0441\u0447\u0451\u0442\u0435 \u043f\u043e\u0445\u043e\u0434\u0430 {} \u0438\u0437 {}",
                  new Object[]{
                     жила.какая.метка,
                     жила.добыто - this.добычаБыло,
                     жила.блоки.size(),
                     счёт[0],
                     счёт[1],
                     счёт[2],
                     почему == null ? "" : " (" + почему + ")",
                     п.всего(),
                     п.норма
                  }
               );
            if (счёт[1] > 0) {
               int разобрано = 0;

               for (class_2338 б : жила.блоки) {
                  if (разобрано >= 12) {
                     break;
                  }

                  if (Кирка.рудаЛи(мир, б, жила.какая) && Кирка.открыт(мир, б)) {
                     разобрано++;
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043e\u0441\u0442\u0430\u043b\u0441\u044f \u043e\u0442\u043a\u0440\u044b\u0442\u044b\u0439 \u0431\u043b\u043e\u043a: {} \u0432 {}; \u044f \u0432 {}: {}",
                           new Object[]{жила.какая.метка, б.method_23854(), who.method_24515().method_23854(), Кирка.почемуОстался(мир, who, б)}
                        );
                  }
               }
            }
         }

         this.иду = null;
         this.неДошёл = 0;
         this.осмотрелНа = -2;
         this.осмотрелТут = null;
      }
   }

   static void вСчётПохода(BoryaEntity who, class_2338 б, ПодЗемлёй.Руда какая) {
      СвояШахта.Поход п = who.свояШахта().поход();
      if (п != null) {
         int пояс = СвояШахта.пояс(б.method_10264());
         boolean вСчёт = п.вСчёт(пояс, какая);
         if (вСчёт) {
            п.выкопал(пояс, какая);
         }

         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0432\u044b\u043a\u043e\u043f\u0430\u043b {} \u0432 {} (\u043f\u043e\u044f\u0441 {}: {} \u0438\u0437 {}{}); \u0432\u0441\u0435\u0433\u043e {} \u0438\u0437 {}",
               new Object[]{
                  какая.метка,
                  б.method_23854(),
                  пояс + 1,
                  п.добыто[пояс],
                  п.доля[пояс],
                  вСчёт ? "" : ", \u0441\u0432\u0435\u0440\u0445 \u0441\u0447\u0451\u0442\u0430",
                  п.всего(),
                  п.норма
               }
            );
      }
   }

   private void бить(BoryaEntity who, class_3218 мир, СвояШахта.Поход п, class_2338 б, class_2680 s) {
      if (!б.equals(this.бью)) {
         this.новыйУдар(who, мир, б);
         Кирка к = who.кирка();
         к.другойКиркой = Кирка.хозяйкинаНеБерёт(who, s);
         who.инструментДля(s);
         к.другойКиркой = false;
      }

      class_1799 кирка = who.method_6047();
      if (!кирка.method_7951(s)) {
         this.бью = null;
      } else if (this.сделано == 0.0 && Лишнее.забит(who) && Лишнее.выкинуть(who).method_7960()) {
         п.бросил = "\u043c\u0435\u0448\u043e\u043a \u043f\u043e\u043b\u043e\u043d";
      } else if (this.удар(who, мир, б, s)) {
         Map<class_1792, Integer> было = Кирка.рудноеУНего(who);
         class_243 середина = class_243.method_24953(б);
         int удача = MineProgress.удача();
         if (удача > 0 && who.method_59922().method_43058() < Добывает.УДАЧА[удача]) {
            for (class_1799 вещь : class_2248.method_9609(s, мир, б, null, who, class_1799.field_8037)) {
               class_2248.method_9577(мир, б, вещь);
            }

            мир.method_14199(class_2398.field_11211, середина.field_1352, середина.field_1351, середина.field_1350, 14, 0.45, 0.45, 0.45, 0.0);
         }

         мир.method_8651(б, true, who);
         who.подобрать(б);
         if (кирка.method_7963()) {
            кирка.method_7970(1, who, class_1304.field_6173);
         }

         for (Entry<class_1792, Integer> е : Кирка.рудноеУНего(who).entrySet()) {
            int сколько = е.getValue() - было.getOrDefault(е.getKey(), 0);
            if (сколько > 0) {
               who.кирка().добыл(е.getKey(), сколько);
            }
         }

         ПодЗемлёй.Руда какая = ПодЗемлёй.руда(s);
         int пояс = СвояШахта.пояс(б.method_10264());
         boolean вСчёт = п.вСчёт(пояс, какая);
         if (вСчёт) {
            п.выкопал(пояс, какая);
            this.пустых = 0;
         }

         MineProgress.добавитьОпыт(Добывает.вес(какая));
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0432\u044b\u043a\u043e\u043f\u0430\u043b {} \u0432 {} (\u043f\u043e\u044f\u0441 {}: {} \u0438\u0437 {}{}); \u0432\u0441\u0435\u0433\u043e {} \u0438\u0437 {}",
               new Object[]{
                  какая.метка,
                  б.method_23854(),
                  пояс + 1,
                  п.добыто[пояс],
                  п.доля[пояс],
                  вСчёт ? "" : ", \u0441\u0432\u0435\u0440\u0445 \u0441\u0447\u0451\u0442\u0430",
                  п.всего(),
                  п.норма
               }
            );
      }
   }

   private void копнуть(BoryaEntity who, class_3218 мир, class_2338 где, class_2680 s) {
      if (!где.equals(this.бью)) {
         this.новыйУдар(who, мир, где);
         who.инструментДля(s);
      }

      float твёрдость = s.method_26214(мир, где);
      if (this.удар(who, мир, где, s)) {
         if (this.наЭтаже >= 0) {
            this.пустых++;
         }

         boolean взять = блокДляСтройки(s) && Burrow.блоков(who) < 128 && !Лишнее.забит(who);
         мир.method_8651(где, взять, who);
         if (взять) {
            who.подобрать(где);
         }

         class_1799 чем = who.method_6047();
         if (твёрдость > 0.0F && чем.method_7963() && ++this.камней % 4 == 0) {
            чем.method_7970(1, who, class_1304.field_6173);
         }
      }
   }

   private static boolean блокДляСтройки(class_2680 s) {
      return s.method_26164(class_3481.field_25806)
         || s.method_27852(class_2246.field_10445)
         || s.method_27852(class_2246.field_29031)
         || s.method_27852(class_2246.field_10566)
         || s.method_27852(class_2246.field_10219)
         || s.method_27852(class_2246.field_10253);
   }

   private void новыйУдар(BoryaEntity who, class_3218 мир, class_2338 где) {
      if (this.бью != null) {
         мир.method_8517(who.method_5628(), this.бью, -1);
      }

      this.бью = где.method_10062();
      this.сделано = 0.0;
      this.взмах = 0;
   }

   private boolean удар(BoryaEntity who, class_3218 мир, class_2338 где, class_2680 s) {
      class_243 середина = class_243.method_24953(где);
      Gaze.глазами(who, середина);
      who.копаетДелом();
      if (this.взмах++ % 6 == 0) {
         who.method_6104(class_1268.field_5808);
         class_2498 звук = s.method_26231();
         мир.method_8396(null, где, звук.method_10596(), class_3419.field_15245, (звук.method_10597() + 1.0F) / 8.0F, звук.method_10599() * 0.5F);
         мир.method_14199(new class_2388(class_2398.field_11217, s), середина.field_1352, середина.field_1351, середина.field_1350, 6, 0.3, 0.3, 0.3, 0.02);
      }

      double тиков = Math.max(1.0, Breaking.ticksКакНаЗемле(мир, где, s, who));
      this.сделано += 1.0 / тиков;
      мир.method_8517(who.method_5628(), где, Math.min(9, (int)(this.сделано * 10.0)));
      if (this.сделано < 1.0) {
         return false;
      } else {
         мир.method_8517(who.method_5628(), где, -1);
         this.бью = null;
         this.сделано = 0.0;
         this.дело(who);
         return true;
      }
   }

   private void наверх(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      if (this.вылазка != null) {
         this.вылазка.назад = true;
         this.вылазка(who, мир, ш, п);
      } else {
         this.что = "\u043f\u043e\u0434\u043d\u0438\u043c\u0430\u0435\u0442\u0441\u044f \u0438\u0437 \u0448\u0430\u0445\u0442\u044b";
         if (!ш.есть()) {
            п.шаг = СвояШахта.Шаг.ОТДАТЬ;
         } else {
            int я = ш.гдеЯ(who);
            if (я != 0 && (!Surface.outside(мир, who.method_24515()) || !who.method_24515().method_19771(ш.вход(), 6.0))) {
               if (this.выбираюсь || this.добыча != null || !this.чинитьПол(who, мир, ш)) {
                  if (this.выбираюсь) {
                     class_2338 тут = who.method_24515();
                     boolean небо = WalkerEntity.выбрался(мир, тут);
                     int земля = небо ? Where.рельеф(мир, тут.method_10263(), тут.method_10260(), class_2903.field_13195) : 0;
                     boolean наЗемле = небо && (НАВЕРХУ_ПО_СТАРОМУ || (double)земля - who.method_23318() <= 0.5);
                     if (наЗемле || !this.лазом(who, мир, ш, п)) {
                        boolean лезет = this.иду(who);
                        if (небо) {
                           int доЗемли = земля - тут.method_10264();
                           if (!наЗемле && лезет) {
                              if (!this.ямуСказал) {
                                 this.ямуСказал = true;
                                 McFriend.LOGGER
                                    .info(
                                       "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043d\u0430\u0434 \u0433\u043e\u043b\u043e\u0432\u043e\u0439 \u043d\u0435\u0431\u043e, \u0430 \u043b\u0430\u0437 \u043d\u0435 \u0434\u043e\u043a\u043e\u043f\u0430\u043d (\u0434\u043e \u0437\u0435\u043c\u043b\u0438 {} \u0431\u043b): \u043b\u0435\u0437\u0443 \u0434\u0430\u043b\u044c\u0448\u0435; \u044f \u0432 {}",
                                       доЗемли,
                                       тут.method_23854()
                                    );
                              }
                           } else {
                              class_2338 край = !наЗемле && this.кКраюСтоит < 5 ? край(мир, тут) : null;
                              if (край == null) {
                                 п.шаг = СвояШахта.Шаг.ОТДАТЬ;
                                 this.выбираюсь = false;
                                 this.кКраюОткуда = null;
                                 this.кКраюСтоит = 0;
                                 this.ямуСказал = false;
                                 McFriend.LOGGER
                                    .info(
                                       "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0432\u044b\u0431\u0440\u0430\u043b\u0441\u044f \u043d\u0430\u0432\u0435\u0440\u0445 \u043d\u0435 \u043f\u043e \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0435, \u0432 {}; \u0434\u043e \u0437\u0435\u043c\u043b\u0438 \u0442\u0443\u0442 {} \u0431\u043b, \u0445\u043e\u0434\u043e\u043a {}{}",
                                       new Object[]{
                                          тут.method_23854(),
                                          Math.max(0, доЗемли),
                                          лезет ? "\u0435\u0449\u0451 \u043b\u0435\u0437" : "\u0432\u0441\u0442\u0430\u043b",
                                          наЗемле
                                             ? ""
                                             : ", \u043a\u0440\u0430\u044f \u0440\u044f\u0434\u043e\u043c \u043d\u0435\u0442 \u0438\u043b\u0438 \u043d\u0435 \u0432\u0437\u044f\u0442\u044c"
                                       }
                                    );
                              } else {
                                 if (who.field_6012 - this.послалВ >= 20) {
                                    who.пешком(false);
                                    this.кКраюСтоит = тут.equals(this.кКраюОткуда) ? this.кКраюСтоит + 1 : 0;
                                    this.кКраюОткуда = тут;
                                    if (who.выбратьсяНаверх(край)) {
                                       this.trip = who.trip();
                                       this.послалВ = who.field_6012;
                                       McFriend.LOGGER
                                          .info(
                                             "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043b\u0430\u0437 \u043d\u0435 \u0434\u043e\u043a\u043e\u043f\u0430\u043d: \u043d\u0430\u0434 \u0433\u043e\u043b\u043e\u0432\u043e\u0439 \u043d\u0435\u0431\u043e, \u0430 \u0434\u043e \u0437\u0435\u043c\u043b\u0438 {} \u0431\u043b \u2014 \u0434\u043e\u043b\u0435\u0437\u0430\u044e \u0434\u043e \u043a\u0440\u0430\u044f {}; \u044f \u0432 {}, \u0440\u0430\u0437 \u0441 \u044d\u0442\u043e\u0433\u043e \u043c\u0435\u0441\u0442\u0430 {}",
                                             new Object[]{доЗемли, край.method_23854(), тут.method_23854(), this.кКраюСтоит + 1}
                                          );
                                    }
                                 }
                              }
                           }
                        } else {
                           this.кКраюОткуда = null;
                           this.кКраюСтоит = 0;
                           this.ямуСказал = false;
                           if (!лезет && who.field_6012 - this.послалВ >= 20) {
                              who.пешком(false);
                              if (who.выбратьсяНаверх()) {
                                 this.trip = who.trip();
                                 this.послалВ = who.field_6012;
                              }
                           }
                        }
                     }
                  } else {
                     int этаж = я < 0 ? ш.этажГде(who) : -1;
                     if (этаж >= 0 && ш.этаж(этаж).начат()) {
                        this.поЛестнице = false;
                        this.идти(who, ш.этаж(этаж).площадка(), true);
                     } else if (я < 0) {
                        this.сорвался(who);
                        if (this.кСтупени == null || !ш.место(this.кСтупени)) {
                           this.кСтупени = ближняяЦелая(who, мир, ш);
                        }

                        this.идти(who, this.кСтупени, false);
                     } else {
                        this.кСтупени = null;
                        if (this.дошёлДо < 0 || я < this.дошёлДо) {
                           this.дошёлДо = я;
                           this.срывов = 0;
                        }

                        if (я < this.вышеВсего) {
                           this.вышеВсего = я;
                           this.безПодъёма = 0;
                        }

                        if (!БЕЗ_СТОРОЖА_ПОДЪЁМА && ++this.безПодъёма > 600) {
                           McFriend.LOGGER
                              .info(
                                 "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 {} \u0441 \u0438\u0434\u0443 \u043f\u043e \u0441\u0432\u043e\u0435\u0439 \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0435, \u0430 \u0432\u044b\u0448\u0435 \u0441\u0442\u0443\u043f\u0435\u043d\u0438 {} \u043d\u0435 \u043f\u043e\u0434\u043d\u044f\u043b\u0441\u044f: \u0432\u044b\u0431\u0438\u0440\u0430\u044e\u0441\u044c \u0441\u0430\u043c; \u044f \u0432 {}",
                                 new Object[]{30, this.вышеВсего, who.method_24515().method_23854()}
                              );
                           McFriend.LOGGER
                              .info(
                                 "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0447\u0442\u043e \u0432\u043e\u043a\u0440\u0443\u0433 (\u0441\u0442\u043e\u0440\u043e\u0436 \u043f\u043e\u0434\u044a\u0451\u043c\u0430): {}",
                                 вокруг(мир, who, ш)
                              );
                           this.безПодъёма = 0;
                           this.выбираюсь = true;
                           this.кСтупени = null;
                           this.неДошёл = 0;
                           this.срывов = 0;
                           this.поЛестнице = false;
                           this.стоять(who);
                           return;
                        }

                        if (this.чинить(who, мир, ш, п, я, я - 1)) {
                           return;
                        }

                        this.поЛестнице = true;
                        this.идти(who, ш.ступени().get(Math.max(0, я - 6)), this.срывов < 2);
                     }

                     if (this.неДошёл >= (я < 0 && этаж < 0 ? 3 : 6) || this.срывов >= 6) {
                        McFriend.LOGGER
                           .info(
                              "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043f\u043e \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0435 \u043d\u0430\u0432\u0435\u0440\u0445 \u043d\u0435 \u043f\u0440\u043e\u0439\u0442\u0438, \u0432\u044b\u0431\u0438\u0440\u0430\u044e\u0441\u044c \u0441\u0430\u043c; \u044f \u0432 {}",
                              who.method_24515().method_23854()
                           );
                        McFriend.LOGGER
                           .info(
                              "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0447\u0442\u043e \u0432\u043e\u043a\u0440\u0443\u0433 (\u043d\u0435 \u043f\u0440\u043e\u0439\u0442\u0438): {}",
                              вокруг(мир, who, ш)
                           );
                        this.выбираюсь = true;
                        this.кСтупени = null;
                        this.неДошёл = 0;
                        this.срывов = 0;
                        this.поЛестнице = false;
                        this.стоять(who);
                     }
                  }
               }
            } else {
               п.шаг = СвояШахта.Шаг.ОТДАТЬ;
               this.выбираюсь = false;
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0432\u044b\u0448\u0435\u043b \u043d\u0430\u0432\u0435\u0440\u0445 \u0432 {}",
                     who.method_24515().method_23854()
                  );
            }
         }
      }
   }

   private boolean лазом(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      if (this.безЛаза) {
         return false;
      } else {
         class_2338 тут = who.method_24515();
         if (who.field_6012 - this.ходыВ >= 40) {
            this.ходыВ = who.field_6012;
            ЗлойВШахте.ходЗлых(who, мир, this.камня);
         }

         if (this.лаз.isEmpty() && this.лазПоиск == null) {
            if (!ЗлойВШахте.ходыЕсть()) {
               this.камня = 2;
               this.лазСбоев = 0;
               return false;
            }

            this.стоять(who);
            if (who.field_6012 < this.лазНеРаньше) {
               this.что = "\u0436\u0434\u0451\u0442 \u0432 \u0443\u043a\u0440\u044b\u0442\u0438\u0438";
               return true;
            }

            this.ходыВ = who.field_6012;
            ЗлойВШахте.ходЗлых(who, мир, this.камня);
            if (!ЗлойВШахте.ходыЕсть()) {
               return false;
            }

            this.лазПоиск = ЗлойВШахте.лаз(who, мир);
         }

         if (this.лазПоиск != null) {
            this.что = "\u0434\u0443\u043c\u0430\u0435\u0442, \u043a\u0443\u0434\u0430 \u043a\u043e\u043f\u0430\u0442\u044c";
            if (!this.лазПоиск.шаг(1000)) {
               return true;
            }

            List<class_2338> путь = this.лазПоиск.путь();
            int узлов = this.лазПоиск.узлов();
            boolean доЗемли = this.лазПоиск.доЗемли();
            this.лазПоиск = null;
            if (путь == null || путь.isEmpty()) {
               if (this.камня > 1) {
                  this.камня = 1;
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043b\u0430\u0437\u0430 \u043d\u0430\u0432\u0435\u0440\u0445 \u0441 \u0434\u0432\u0443\u043c\u044f \u0431\u043b\u043e\u043a\u0430\u043c\u0438 \u043a\u0430\u043c\u043d\u044f \u0434\u043e \u0445\u043e\u0434\u0430 \u0437\u043b\u044b\u0445 \u043d\u0435\u0442 (\u0443\u0437\u043b\u043e\u0432 {}): \u0442\u0435\u0441\u043d\u043e, \u0434\u0435\u0440\u0436\u0443 \u043e\u0434\u0438\u043d \u0431\u043b\u043e\u043a; \u044f \u0432 {}",
                        узлов,
                        тут.method_23854()
                     );
                  return true;
               } else {
                  this.камня = 2;
                  if (++this.лазаНет >= 3) {
                     this.безЛаза = true;
                     ш.запретить(Set.of());
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043b\u0430\u0437\u0430 \u043d\u0430\u0432\u0435\u0440\u0445 \u0432 \u043e\u0431\u0445\u043e\u0434 \u0445\u043e\u0434\u0430 \u0437\u043b\u044b\u0445 \u043d\u0435\u0442 \u0442\u0440\u0435\u0442\u0438\u0439 \u0440\u0430\u0437 \u043f\u043e\u0434\u0440\u044f\u0434 (\u0443\u0437\u043b\u043e\u0432 {}): \u0432\u044b\u0431\u0438\u0440\u0430\u044e\u0441\u044c \u043d\u0430\u043f\u0440\u044f\u043c\u0438\u043a, \u043a\u0430\u043a \u0443\u043c\u0435\u0435\u0442 \u0445\u043e\u0434\u043e\u043a; \u044f \u0432 {}",
                           узлов,
                           тут.method_23854()
                        );
                     return false;
                  } else {
                     this.лазНеРаньше = who.field_6012 + 200;
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043b\u0430\u0437\u0430 \u043d\u0430\u0432\u0435\u0440\u0445 \u0432 \u043e\u0431\u0445\u043e\u0434 \u0445\u043e\u0434\u0430 \u0437\u043b\u044b\u0445 \u043d\u0435\u0442 (\u0443\u0437\u043b\u043e\u0432 {}, \u0440\u0430\u0437 {}): \u043a\u0430\u043c\u043d\u044f \u0440\u044f\u0434\u043e\u043c \u043d\u0435\u0442, \u0436\u0434\u0443 \u0432 \u0443\u043a\u0440\u044b\u0442\u0438\u0438, \u0447\u0435\u0440\u0435\u0437 10 \u0441 \u043f\u043e\u043f\u0440\u043e\u0431\u0443\u044e \u0441\u043d\u043e\u0432\u0430; \u044f \u0432 {}",
                           new Object[]{узлов, this.лазаНет, тут.method_23854()}
                        );
                     return true;
                  }
               }
            }

            this.лазаНет = 0;
            int подСебя = 0;

            for (class_2338 к : путь) {
               if (к.method_10263() == тут.method_10263() && к.method_10260() == тут.method_10260() && к.method_10264() < тут.method_10264()) {
                  подСебя++;
               }
            }

            this.лаз.addAll(путь);
            class_2338 конец = путь.get(путь.size() - 1);
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043b\u0430\u0437 \u043d\u0430\u0432\u0435\u0440\u0445 \u0432 \u043e\u0431\u0445\u043e\u0434 \u0445\u043e\u0434\u0430 \u0437\u043b\u044b\u0445: \u043a\u043b\u0435\u0442\u043e\u043a {}, \u043f\u043e\u0434 \u0441\u0435\u0431\u044f {}, {} {}, \u0443\u0437\u043b\u043e\u0432 \u043f\u043e\u0438\u0441\u043a\u0430 {}, \u043a\u0430\u043c\u043d\u044f \u0434\u043e \u0445\u043e\u0434\u0430 \u0434\u0435\u0440\u0436\u0443 {} \u0431\u043b; \u044f \u0432 {}",
                  new Object[]{
                     путь.size(),
                     подСебя,
                     доЗемли
                        ? "\u0432\u044b\u0439\u0434\u0435\u0442 \u043d\u0430 \u0437\u0435\u043c\u043b\u044e \u0432"
                        : "\u043f\u043e\u043a\u0430 \u0434\u043e",
                     конец.method_23854(),
                     узлов,
                     this.камня,
                     тут.method_23854()
                  }
               );
         }

         class_2338 след;
         for (след = this.лаз.peekFirst(); след != null && тут.equals(след); след = this.лаз.peekFirst()) {
            this.лаз.pollFirst();
            this.лазСбоев = 0;
         }

         if (след == null) {
            return true;
         } else {
            this.что = "\u043a\u043e\u043f\u0430\u0435\u0442 \u043b\u0430\u0437 \u043d\u0430\u0432\u0435\u0440\u0445";
            if (след.method_10263() == тут.method_10263() && след.method_10260() == тут.method_10260() && след.method_10264() == тут.method_10264() - 1) {
               class_2680 s = мир.method_8320(след);
               if (!s.method_26227().method_15769()) {
                  this.лазЗаново(
                     who, след, "\u043f\u043e\u0434 \u043d\u043e\u0433\u0430\u043c\u0438 \u0432\u043e\u0434\u0430 \u0438\u043b\u0438 \u043b\u0430\u0432\u0430"
                  );
                  return true;
               } else if (Трасса.пусто(мир, след, s)) {
                  return true;
               } else if (!Трасса.ломается(мир, who, ш, Placed.of(мир), след, s, true)) {
                  this.лазЗаново(
                     who,
                     след,
                     "\u043f\u043e\u0434 \u043d\u043e\u0433\u0430\u043c\u0438 \u043d\u0435\u043b\u044c\u0437\u044f \u043b\u043e\u043c\u0430\u0442\u044c"
                  );
                  return true;
               } else {
                  this.стоять(who);
                  if (ПодЗемлёй.руда(s) != null) {
                     this.бить(who, мир, п, след, s);
                  } else {
                     this.копнуть(who, мир, след, s);
                  }

                  return true;
               }
            } else if (Трасса.сторона(тут, след) < 0 || Math.abs(след.method_10264() - тут.method_10264()) > 1) {
               this.лазЗаново(who, тут, "\u0441\u043e\u0448\u0451\u043b \u0441 \u043b\u0430\u0437\u0430");
               return true;
            } else if (this.иду(who)) {
               return true;
            } else {
               boolean запас = false;
               Iterator<class_2338> дальше = this.лаз.iterator();
               дальше.next();
               if (дальше.hasNext()) {
                  запас = дальше.next().method_10264() > след.method_10264();
               }

               this.лазКопает = true;

               СамВШахту.Ступень ступень;
               try {
                  ступень = this.готовить(who, мир, ш, п, тут, след, запас);
               } finally {
                  this.лазКопает = false;
               }

               switch (ступень) {
                  case РАБОТАЮ:
                     return true;
                  case НЕЛЬЗЯ:
                     this.лазЗаново(who, this.плохоГде, this.плохоПочему);
                     return true;
                  default:
                     if (след.equals(this.иду) && this.неДошёл >= 3) {
                        this.лазЗаново(
                           who,
                           след,
                           "\u043d\u0430 \u0433\u043e\u0442\u043e\u0432\u0443\u044e \u0441\u0442\u0443\u043f\u0435\u043d\u044c \u043d\u0435 \u0432\u0441\u0442\u0430\u043b"
                        );
                        return true;
                     } else {
                        this.идти(who, след, true);
                        return true;
                     }
               }
            }
         }
      }
   }

   private void лазЗаново(BoryaEntity who, class_2338 где, String почему) {
      this.лаз.clear();
      this.лазПоиск = null;
      this.стоять(who);
      this.лазСбоев++;
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043b\u0430\u0437 \u043d\u0430\u0432\u0435\u0440\u0445 \u0437\u0430\u043d\u043e\u0432\u043e ({} \u0440\u0430\u0437 \u043f\u043e\u0434\u0440\u044f\u0434): {} \u0432 {}; \u044f \u0432 {}",
            new Object[]{this.лазСбоев, почему, где == null ? "\u2014" : где.method_23854(), who.method_24515().method_23854()}
         );
      if (this.лазСбоев >= 4) {
         this.лазСбоев = 0;
         this.лазНеРаньше = who.field_6012 + 200;
      }
   }

   private static class_2338 край(class_3218 мир, class_2338 тут) {
      class_2338 лучший = null;
      double ближе = 1.7976931348623157E308;

      for (int dx = -3; dx <= 3; dx++) {
         for (int dz = -3; dz <= 3; dz++) {
            if (dx != 0 || dz != 0) {
               int x = тут.method_10263() + dx;
               int z = тут.method_10260() + dz;
               int верх = мир.method_8624(class_2903.field_13203, x, z);
               class_2338 клетка = new class_2338(x, верх, z);
               int ниже = Where.нижеРельефа(мир, клетка);
               if (верх >= тут.method_10264() - 3 && верх <= тут.method_10264() + 6 && ниже <= 0 && ниже >= -1 && встать(мир, клетка)) {
                  double даль = клетка.method_10262(тут);
                  if (даль < ближе) {
                     ближе = даль;
                     лучший = клетка;
                  }
               }
            }
         }
      }

      return лучший;
   }

   private static boolean встать(class_3218 мир, class_2338 клетка) {
      class_2338 под = клетка.method_10074();
      return !мир.method_8320(под).method_26220(мир, под).method_1110()
         && мир.method_8316(под).method_15769()
         && свободно(мир, клетка)
         && свободно(мир, клетка.method_10084());
   }

   private static boolean свободно(class_3218 мир, class_2338 клетка) {
      return мир.method_8320(клетка).method_26220(мир, клетка).method_1110() && мир.method_8316(клетка).method_15769();
   }

   private static class_2338 ближняяЦелая(BoryaEntity who, class_3218 мир, СвояШахта ш) {
      class_2338 лучшая = null;
      double ближе = 1.7976931348623157E308;

      for (class_2338 с : ш.ступени()) {
         double даль = who.method_5649((double)с.method_10263() + 0.5, (double)с.method_10264(), (double)с.method_10260() + 0.5);
         if (даль < ближе && Terrain.standable(мир, с, (double)who.method_17682())) {
            ближе = даль;
            лучшая = с;
         }
      }

      return лучшая != null ? лучшая : ш.ступени().get(ш.ближняя(who));
   }

   private void отдать(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
      this.что = "\u043d\u0435\u0441\u0451\u0442 \u0440\u0443\u0434\u0443";
      boolean руда = !who.кирка().своя(who).isEmpty();
      class_1657 ты = ты(мир, who, п);
      if (ты != null && руда && (double)who.method_5739(ты) > 8.0) {
         if (this.несуС < 0L) {
            this.несуС = мир.method_8510();
            this.несуПоход = п.начат;
            this.кТебе.сброс();
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043d\u0435\u0441\u0443 \u0440\u0443\u0434\u0443 \u0442\u0435\u0431\u0435: \u0434\u043e \u0442\u0435\u0431\u044f {} \u0431\u043b",
                  (int)who.method_5739(ты)
               );
         }

         if (мир.method_8510() - this.несуС <= 1800L) {
            who.пешком(false);
            if (this.кТебе.пора(who, ты.method_19538(), 2.0)) {
               class_2338 к = Spots.near(мир, Spots.of(мир), ты.method_24515(), 1, 2, 2, 2, who.method_24515(), (double)who.method_17682());
               this.кТебе.кТебе(who, к != null ? к : ты.method_24515(), ты.method_19538(), 2.0);
            }

            return;
         }

         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0434\u043e \u0442\u0435\u0431\u044f \u0441 \u0440\u0443\u0434\u043e\u0439 \u043d\u0435 \u0434\u043e\u0448\u0451\u043b \u0437\u0430 {} \u0441 (\u043e\u0441\u0442\u0430\u043b\u043e\u0441\u044c {} \u0431\u043b): \u043d\u0435\u0441\u0443, \u043a\u0430\u043a \u0431\u0443\u0434\u0442\u043e \u0442\u0435\u0431\u044f \u043d\u0435\u0442 \u0440\u044f\u0434\u043e\u043c",
               (мир.method_8510() - this.несуС) / 20L,
               (int)who.method_5739(ты)
            );
         ты = null;
      }

      this.стоять(who);
      if (this.кТебе.идёт(who)) {
         who.stop();
      }

      this.несуС = -1L;
      if (ты != null) {
         if (руда) {
            РудуТебе.нажал(who, ты);
         }

         if (п.заМной && !who.шахта().нельзяЗаТобой()) {
            who.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", true);
         }

         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043f\u043e\u0445\u043e\u0434 \u043a\u043e\u043d\u0447\u0435\u043d ({}), \u0442\u044b \u0440\u044f\u0434\u043e\u043c: {}; \u0440\u0443\u0434\u044b {} \u0438\u0437 {} ({}/{}/{}), \u0437\u0430 {} \u0441",
               new Object[]{
                  п.бросил.isEmpty() ? "\u043d\u043e\u0440\u043c\u0430" : п.бросил,
                  руда
                     ? "\u043e\u0442\u0434\u0430\u044e \u0442\u0435\u0431\u0435"
                     : "\u043e\u0442\u0434\u0430\u0432\u0430\u0442\u044c \u043d\u0435\u0447\u0435\u0433\u043e",
                  п.всего(),
                  п.норма,
                  п.добыто[0],
                  п.добыто[1],
                  п.добыто[2],
                  (мир.method_8510() - п.начат) / 20L
               }
            );
         ш.кончить(false);
         this.кончил = true;
      } else if (who.дом().дом() == null && руда) {
         if (п.шаг != СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ) {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043f\u043e\u0445\u043e\u0434 \u043a\u043e\u043d\u0447\u0435\u043d ({}), \u043d\u0438 \u0442\u0435\u0431\u044f, \u043d\u0438 \u0434\u043e\u043c\u0430: \u043d\u043e\u0448\u0443 \u0440\u0443\u0434\u0443 \u0441 \u0441\u043e\u0431\u043e\u0439, \u043e\u0442\u0434\u0430\u043c \u043f\u0440\u0438 \u0432\u0441\u0442\u0440\u0435\u0447\u0435",
                  п.бросил.isEmpty() ? "\u043d\u043e\u0440\u043c\u0430" : п.бросил
               );
         }

         п.шаг = СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ;
         п.неРаньше = мир.method_8510() + 100L;
         this.кончил = true;
      } else {
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u043f\u043e\u0445\u043e\u0434 \u043a\u043e\u043d\u0447\u0435\u043d ({}), \u0442\u0435\u0431\u044f \u0440\u044f\u0434\u043e\u043c \u043d\u0435\u0442: {}; \u0440\u0443\u0434\u044b {} \u0438\u0437 {} ({}/{}/{}), \u0437\u0430 {} \u0441",
               new Object[]{
                  п.бросил.isEmpty() ? "\u043d\u043e\u0440\u043c\u0430" : п.бросил,
                  руда
                     ? "\u043d\u0435\u0441\u0443 \u0434\u043e\u043c\u043e\u0439 \u0432 \u0441\u0443\u043d\u0434\u0443\u043a"
                     : "\u043d\u0435\u0441\u0442\u0438 \u043d\u0435\u0447\u0435\u0433\u043e",
                  п.всего(),
                  п.норма,
                  п.добыто[0],
                  п.добыто[1],
                  п.добыто[2],
                  (мир.method_8510() - п.начат) / 20L
               }
            );
         ш.кончить(п.заМной);
         this.кончил = true;
      }
   }

   private static class_1657 ты(class_3218 мир, BoryaEntity who, СвояШахта.Поход п) {
      class_1657 ты = п.чей == null ? null : мир.method_18470(п.чей);
      return ты != null && ты.method_5805() && !ты.method_7325() && (double)ты.method_5739(who) <= 60.0 ? ты : null;
   }

   private boolean иду(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip && who.цельХода() != null;
   }

   private void стоять(BoryaEntity who) {
      if (this.иду(who)) {
         who.stop();
      }

      this.trip = -1;
      this.иду = null;
   }

   private void идти(BoryaEntity who, class_2338 куда, boolean пешком) {
      boolean туда = куда.equals(this.иду);
      if (!туда) {
         this.неДошёл = 0;
      }

      if (!туда || !this.иду(who) || who.field_6012 - this.послалВ > 300) {
         if (!туда || who.field_6012 - this.послалВ >= 20) {
            if (туда) {
               this.неДошёл++;
            }

            who.пешком(пешком && this.неДошёл < 3);
            if (who.sendTo(куда)) {
               if (!туда) {
                  СвояШахта ш = who.свояШахта();
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u2014 \u0438\u0434\u0443 ({}) \u043a {}, \u044f \u0432 {}, \u043d\u0430 \u0441\u0442\u0443\u043f\u0435\u043d\u0438 {} \u0438\u0437 {}, \u043d\u0438\u0437 {}",
                        new Object[]{
                           this.что,
                           куда.method_23854(),
                           who.method_24515().method_23854(),
                           ш.гдеЯ(who),
                           ш.ступени().size(),
                           ш.есть() ? ш.низ().method_23854() : "\u2014"
                        }
                     );
               }

               this.trip = who.trip();
               this.иду = куда.method_10062();
               this.послалВ = who.field_6012;
            }
         }
      }
   }

   private static enum Ступень {
      ГОТОВА,
      РАБОТАЮ,
      НЕЛЬЗЯ;

      private Ступень() {
      }
   }
}

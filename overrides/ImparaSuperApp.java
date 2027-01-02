package com.germansilva.italianomaestro;

import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * PARLORA 3D Studio + 8 Tutoras IA independientes + Gemma Local.
 * Mantiene 100% compatibilidad con ChatBubbles.java y el chat original de Sofía.
 */
public final class ImparaSuperApp {
  private static final int INK = 0xFFFFFFFF;
  private static final int BG_DARK = 0xFF040711;
  private static final int CARD_TOP = 0xFF16203A;
  private static final int CARD_BOT = 0xFF090E1C;
  private static final int ACCENT = 0xFF38BDF8;
  private static final int ACCENT2 = 0xFF818CF8;
  private static final int MUTED = 0xFF94A3B8;
  private static final int STROKE = 0x33FFFFFF;

  private static final String FAB_TAG = "impara_studio_fab_3d_2027";
  private static final String HOME_BAR_TAG = "impara_home_bar_3d_2027";
  private static final String XP_KEY = "impara_xp_v1";
  private static final String STREAK_KEY = "impara_streak_v1";
  private static final String LAST_DAY_KEY = "impara_last_day_v1";
  private static final String FLASH_KEY = "impara_flashcards_srs_v1";
  private static final String SHOW_LAUNCH_KEY = "impara_show_launch_v2";

  private static final Handler UI = new Handler(Looper.getMainLooper());
  private static TextToSpeech ttsEngine;
  private static boolean ttsReady = false;
  private static long lastSpeakTs = 0L;
  private static boolean launchShown = false;
  private static Dialog activeStudioDialog = null;

  // ===== AUDIO TTS NATIVO OFFLINE =====
  private static Locale localeForCode(String code) {
    if ("TL".equals(code)) return new Locale("fil", "PH");
    if ("ID".equals(code)) return new Locale("id", "ID");
    if ("IT".equals(code)) return Locale.ITALIAN;
    if ("EN".equals(code)) return Locale.US;
    if ("DE".equals(code)) return Locale.GERMAN;
    if ("FR".equals(code)) return Locale.FRENCH;
    if ("PT".equals(code)) return new Locale("pt", "BR");
    return new Locale("es", "ES");
  }

  private static void speakRaw(
      MainActivity a, String text, Locale loc, float rate) {
    if (TextUtils.isEmpty(text)) return;
    long now = System.currentTimeMillis();
    if (now - lastSpeakTs < 450L) return;
    lastSpeakTs = now;
    try {
      String clean = text.replaceAll("[^\\p{L}\\p{N}\\s.,!?'’\\-]", " ")
        .replaceAll("\\s+", " ").trim();
      if (clean.isEmpty()) return;
      if (ttsEngine == null) {
        ttsEngine = new TextToSpeech(a.getApplicationContext(), status -> {
          ttsReady = (status == TextToSpeech.SUCCESS);
          if (ttsReady) {
            try {
              ttsEngine.setLanguage(loc);
              ttsEngine.setSpeechRate(rate);
              ttsEngine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "p3d");
            } catch (Throwable ignored) {}
          }
        });
      } else if (ttsReady) {
        ttsEngine.setLanguage(loc);
        ttsEngine.setSpeechRate(rate);
        ttsEngine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "p3d");
      }
    } catch (Throwable ignored) {}
  }

  public static void speakItalianOnly(MainActivity a, String raw, float rate) {
    if (TextUtils.isEmpty(raw)) return;
    String noParen = raw.replaceAll("\\([^)]*\\)", " ");
    speakRaw(a, noParen, Locale.ITALIAN, rate);
  }

  public static void startShadowingCycle(MainActivity a, String text) {
    a.toast("Shadowing: 1.0x → 0.75x");
    speakItalianOnly(a, text, 1.0f);
    UI.postDelayed(() -> {
      lastSpeakTs = 0L;
      speakItalianOnly(a, text, 0.75f);
    }, 3000L);
  }

  public static void saveFlashcardDirect(MainActivity a, String text) {
    if (TextUtils.isEmpty(text)) return;
    try {
      JSONArray arr = new JSONArray(a.prefs.getString(FLASH_KEY, "[]"));
      JSONObject card = new JSONObject();
      card.put("t", text.trim());
      card.put("box", 1);
      arr.put(card);
      a.prefs.edit().putString(FLASH_KEY, arr.toString()).apply();
      a.toast("Guardado en Flashcards");
    } catch (Throwable ignored) {}
  }

  public static void recordActivity(MainActivity a, int gainedXp) {
    try {
      int today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
      int last = a.prefs.getInt(LAST_DAY_KEY, -1);
      int streak = a.prefs.getInt(STREAK_KEY, 0);
      if (last != today) {
        streak = (last == today - 1) ? streak + 1 : 1;
        a.prefs.edit()
          .putInt(LAST_DAY_KEY, today)
          .putInt(STREAK_KEY, streak)
          .apply();
      }
      int nextXp = a.prefs.getInt(XP_KEY, 240) + Math.max(0, gainedXp);
      a.prefs.edit().putInt(XP_KEY, nextXp).apply();
    } catch (Throwable ignored) {}
  }

  // ===== PUNTO DE ENTRADA DESDE LA APP PRINCIPAL =====
  public static void attachStudioFab(MainActivity a) {
    try {
      if (a == null || a.root == null || !(a.root instanceof ViewGroup)) return;
      ViewGroup root = (ViewGroup) a.root;

      boolean showOnStart = a.prefs.getBoolean(SHOW_LAUNCH_KEY, true);
      if (!launchShown && showOnStart) {
        launchShown = true;
        UI.postDelayed(() -> open3DStudio(a), 80L);
      }

      String tag = (a.page == 0) ? HOME_BAR_TAG : FAB_TAG;
      if (root.findViewWithTag(tag) != null) return;

      TextView pill = new TextView(a);
      pill.setTag(tag);
      pill.setText("✦ PARLORA 3D · Idiomas");
      pill.setTextColor(0xFF040711);
      pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
      pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      pill.setPadding(a.dp(14), a.dp(9), a.dp(14), a.dp(9));
      pill.setBackground(accentBg(a, ACCENT, ACCENT2, 999));
      pill.setOnClickListener(v -> open3DStudio(a));

      if (root instanceof FrameLayout) {
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
          -2, -2, Gravity.BOTTOM | Gravity.END);
        flp.setMargins(a.dp(12), 0, a.dp(14), a.dp(76));
        root.addView(pill, flp);
      } else {
        root.addView(pill);
      }
    } catch (Throwable ignored) {}
  }

  public static void openLaunchLanguageWindow(MainActivity a) {
    open3DStudio(a);
  }

  public static void open3DStudio(MainActivity a) {
    try {
      if (a == null || a.isFinishing()) return;
      if (activeStudioDialog != null && activeStudioDialog.isShowing()) {
        activeStudioDialog.dismiss();
      }
      Dialog d = new Dialog(a, android.R.style.Theme_DeviceDefault_NoActionBar);
      final Dialog[] holder = new Dialog[] { d };

      FrameLayout wrap = new FrameLayout(a);
      wrap.setBackgroundColor(BG_DARK);
      wrap.setFitsSystemWindows(true);

      WebView wv = new WebView(a);
      wv.setBackgroundColor(BG_DARK);
      WebSettings ws = wv.getSettings();
      ws.setJavaScriptEnabled(true);
      ws.setDomStorageEnabled(true);
      ws.setAllowFileAccess(true);
      ws.setAllowContentAccess(true);
      ws.setBuiltInZoomControls(false);
      wv.addJavascriptInterface(new StudioBridge(a, holder), "AndroidStudio");
      wv.loadDataWithBaseURL(
        "https://parlora.local/", buildStudioHtml(), "text/html", "UTF-8", null);

      wrap.addView(wv, new FrameLayout.LayoutParams(-1, -1));
      d.setContentView(wrap, new ViewGroup.LayoutParams(-1, -1));
      d.setCancelable(true);
      Window w = d.getWindow();
      if (w != null) {
        w.setLayout(-1, -1);
        w.setBackgroundDrawable(new ColorDrawable(BG_DARK));
        w.setSoftInputMode(
          android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
      }
      activeStudioDialog = d;
      d.show();
    } catch (Throwable ignored) {}
  }

  // ===== PUENTE JAVASCRIPT <-> ANDROID NATIVO =====
  private static final class StudioBridge {
    private final MainActivity a;
    private final Dialog[] holder;

    StudioBridge(MainActivity a, Dialog[] holder) {
      this.a = a;
      this.holder = holder;
    }

    @JavascriptInterface
    public void speak(String text, String langCode) {
      UI.post(() -> speakRaw(a, text, localeForCode(langCode), 0.95f));
    }

    @JavascriptInterface
    public void speakSlow(String text, String langCode) {
      UI.post(() -> speakRaw(a, text, localeForCode(langCode), 0.72f));
    }

    @JavascriptInterface
    public void addXp(int n) {
      UI.post(() -> recordActivity(a, n));
    }

    @JavascriptInterface
    public int getXp() {
      return a.prefs.getInt(XP_KEY, 240);
    }

    @JavascriptInterface
    public void saveJson(String key, String json) {
      try {
        a.prefs.edit().putString("p3d_" + key, json).apply();
      } catch (Throwable ignored) {}
    }

    @JavascriptInterface
    public String loadJson(String key) {
      try {
        return a.prefs.getString("p3d_" + key, "");
      } catch (Throwable t) {
        return "";
      }
    }

    @JavascriptInterface
    public void toast(String msg) {
      UI.post(() -> a.toast(msg));
    }

    @JavascriptInterface
    public void closeToSofia() {
      UI.post(() -> {
        if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss();
      });
    }

    @JavascriptInterface
    public void askGemma(String prompt) {
      UI.post(() -> {
        if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss();
        if (!TextUtils.isEmpty(prompt)) {
          try {
            a.ask(prompt);
          } catch (Throwable ignored) {}
        }
      });
    }

    @JavascriptInterface
    public String askLanguageEngine(String langCode, String query) {
      return LanguageEngines.askEngineJson(langCode, query);
    }

    @JavascriptInterface
    public void askGemmaForLang(String langCode, String query) {
      String strictPrompt = LanguageEngines.buildGemmaPrompt(langCode, query);
      askGemma(strictPrompt);
    }
  }

  // ===== 8 MOTORES INDEPENDIENTES POR IDIOMA (INTEGRADOS) =====
  private static final class LanguageEngines {
    private static final class EngineSpec {
      final String engineTag, langName, teacherName, city;
      final int academyIdx, bankCol;
      final String grammarSummary, cultureRule, numbersSummary, pronounsSummary, slangSummary;

      EngineSpec(
          String engineTag, String langName, String teacherName, String city,
          int academyIdx, int bankCol, String grammarSummary, String cultureRule,
          String numbersSummary, String pronounsSummary, String slangSummary) {
        this.engineTag = engineTag;
        this.langName = langName;
        this.teacherName = teacherName;
        this.city = city;
        this.academyIdx = academyIdx;
        this.bankCol = bankCol;
        this.grammarSummary = grammarSummary;
        this.cultureRule = cultureRule;
        this.numbersSummary = numbersSummary;
        this.pronounsSummary = pronounsSummary;
        this.slangSummary = slangSummary;
      }
    }

    private static final Map<String, EngineSpec> ENGINES = new HashMap<>();

    static {
      ENGINES.put("TL", new EngineSpec(
        "MOTOR-TL · Tagalo", "Filipino / Tagalo", "Prof. Maya", "Manila", 7, 0,
        "• Pasado: Kumain ako (Comí) · Uminom ako (Bebí)\n• Presente: Kumakain ako (Como) · Umiinom ako (Bebo)\n• Futuro: Kakain ako (Comeré) · Iinom ako (Beberé)",
        "Agrega siempre 'po' para respeto (ej. Magandang umaga po). Usa 'Kuya' (hermano) y 'Ate' (hermana).",
        "1 Isa · 2 Dalawa · 3 Tatlo · 4 Apat · 5 Lima · 10 Sampu · 20 Dalawampu · 100 Isang daan",
        "Ako (Yo) · Ikaw/Ka (Tú) · Siya (Él/Ella) · Tayo (Nosotros incl.) · Kami (Nosotros excl.) · Sila (Ellos)",
        "Tara! (¡Vamos!) · Sige! (¡Dale!) · Lodi! (¡Crack!) · Petmalu! (¡Brutal!) · Ingat! (¡Cuídate!)"
      ));
      ENGINES.put("ID", new EngineSpec(
        "MOTOR-ID · Indonesio", "Indonesio (Bahasa Indonesia)", "Prof. Sari", "Bali", 6, 1,
        "¡Sin conjugaciones!\n• Pasado: Saya sudah minum (Ya bebí)\n• Presente: Saya sedang minum (Bebo ahora)\n• Futuro: Saya akan minum (Beberé)",
        "Usa 'Mas' para compañeros hombres y 'Mbak' para mujeres. 'Terima kasih banyak' abre todas las puertas.",
        "1 Satu · 2 Dua · 3 Tiga · 4 Empat · 5 Lima · 10 Sepuluh · 20 Dua puluh · 100 Seratus",
        "Saya/Aku (Yo) · Kamu/Anda (Tú/Usted) · Dia (Él/Ella) · Kita (Nosotros) · Mereka (Ellos)",
        "Siap! (¡Listo!) · Mantap! (¡Excelente!) · Santai aja (¡Tranquilo!) · Semangat! (¡Ánimo!) · Makasih!"
      ));
      ENGINES.put("IT", new EngineSpec(
        "MOTOR-IT · Italiano", "Italiano", "Prof. Sofía", "Roma", 1, 2,
        "• Pasado: Ho bevuto / Sono andato\n• Presente: Bevo / Preparo / Lavoro\n• Futuro: Berrò / Preparerò / Lavorerò",
        "Con huéspedes usa 'Lei' (usted) y 'Vorrei...' (quisiera) en vez de 'Voglio'.",
        "1 Uno · 2 Due · 3 Tre · 4 Quattro · 5 Cinque · 10 Dieci · 20 Venti · 100 Cento",
        "Io (Yo) · Tu (Tú) · Lui/Lei (Él/Ella/Usted) · Noi (Nosotros) · Voi (Vosotros) · Loro (Ellos)",
        "Figurati! (¡Faltaría más!) · Dai! (¡Vamos!) · Magari! (¡Ojalá!) · Boh! (¡Ni idea!) · Cin cin!"
      ));
      ENGINES.put("EN", new EngineSpec(
        "MOTOR-EN · Inglés", "Inglés", "Prof. Emma", "Londres", 2, 3,
        "• Pasado: I poured / I went / I served\n• Presente: I pour / I am pouring\n• Futuro: I will pour / I am going to pour",
        "Hospitalidad 5 estrellas: usa 'My pleasure', 'Would you care for...' y 'May I suggest...'.",
        "1 One · 2 Two · 3 Three · 4 Four · 5 Five · 10 Ten · 20 Twenty · 100 One hundred",
        "I (Yo) · You (Tú/Usted) · He/She (Él/Ella) · We (Nosotros) · They (Ellos)",
        "My pleasure! (¡Un placer!) · Coming right up! (¡Sale ya!) · No worries! · On the rocks"
      ));
      ENGINES.put("DE", new EngineSpec(
        "MOTOR-DE · Alemán", "Alemán", "Prof. Lena", "Múnich", 5, 4,
        "• Pasado: Ich habe getrunken / Ich habe gearbeitet\n• Presente: Ich trinke / Ich arbeite\n• Futuro: Ich werde trinken",
        "Todos los sustantivos llevan mayúscula. Usa siempre 'Sie' (formal) con huéspedes.",
        "1 Eins · 2 Zwei · 3 Drei · 4 Vier · 5 Fünf · 10 Zehn · 20 Zwanzig · 100 Hundert",
        "Ich (Yo) · Du (Tú) · Er/Sie (Él/Ella) · Wir (Nosotros) · Sie (Usted formal)",
        "Alles klar! (¡Todo claro!) · Feierabend! (¡Fin del turno!) · Genau! (¡Exacto!) · Prost!"
      ));
      ENGINES.put("FR", new EngineSpec(
        "MOTOR-FR · Francés", "Francés", "Prof. Camille", "París", 3, 5,
        "• Pasado: J'ai bu / Je suis allé\n• Presente: Je bois / Je prépare\n• Futuro: Je boirai / Je vais préparer",
        "Di siempre 'Bonjour' o 'Bonsoir' antes de empezar a hablar y usa 'Vous' con clientes.",
        "1 Un · 2 Deux · 3 Trois · 4 Quatre · 5 Cinq · 10 Dix · 20 Vingt · 100 Cent",
        "Je (Yo) · Tu (Tú) · Il/Elle (Él/Ella) · Nous (Nosotros) · Vous (Usted) · Ils/Elles (Ellos)",
        "Pas de souci ! (¡Sin problema!) · C'est nickel ! (¡Impecable!) · Ça marche ! · Santé !"
      ));
      ENGINES.put("PT", new EngineSpec(
        "MOTOR-PT · Portugués", "Portugués", "Prof. Clara", "Río de Janeiro", 4, 6,
        "• Pasado: Eu bebi / Eu preparei\n• Presente: Eu bebo / Eu preparo\n• Futuro: Eu vou beber / Eu vou preparar",
        "'Pois não' significa 'Con mucho gusto'. Obrigado (hombre) / Obrigada (mujer).",
        "1 Um · 2 Dois · 3 Três · 4 Quatro · 5 Cinco · 10 Dez · 20 Vinte · 100 Cem",
        "Eu (Yo) · Você (Tú/Usted) · Ele/Ela (Él/Ella) · Nós/A gente (Nosotros) · Eles/Elas (Ellos)",
        "Beleza! (¡Genial!) · Valeu! (¡Gracias!) · Bora! (¡Vamos!) · Show de bola! · Tranquilo!"
      ));
      ENGINES.put("ES", new EngineSpec(
        "MOTOR-ES · Español", "Español", "Prof. Nova", "Madrid", 0, 7,
        "• Pasado: Preparé / Serví / Viajé\n• Presente: Preparo / Sirvo / Viajo\n• Futuro: Prepararé / Voy a servir",
        "Hospitalidad latina: cercanía, energía positiva y trato VIP en barra.",
        "1 Uno · 2 Dos · 3 Tres · 4 Cuatro · 5 Cinco · 10 Diez · 20 Veinte · 100 Cien",
        "Yo · Tú / Usted · Él / Ella · Nosotros · Ellos / Ellas",
        "¡Pura vida! · ¡Qué chido! · ¡De una! · ¡Bárbaro! · ¡Sale enseguida!"
      ));
    }

    private static final String[][] CORE_INTENTS = {
      {"buenos dias|buen dia","Magandang umaga!","Selamat pagi!","Buongiorno!","Good morning!","Guten Morgen!","Bonjour !","Bom dia!","¡Buenos días!","Buenos días","En Tagalo agrega 'po' para respeto: Magandang umaga po!"},
      {"buenas tardes","Magandang hapon!","Selamat sore!","Buon pomeriggio!","Good afternoon!","Guten Tag!","Bon après-midi !","Boa tarde!","¡Buenas tardes!","Buenas tardes","Saludo cordial desde el mediodía hasta el atardecer."},
      {"buenas noches","Magandang gabi!","Selamat malam!","Buonasera! / Buonanotte!","Good evening! / Good night!","Guten Abend! / Gute Nacht!","Bonsoir ! / Bonne nuit !","Boa noite!","¡Buenas noches!","Buenas noches","Al llegar usa 'Buonasera/Good evening/Bonsoir'; al despedirte a dormir usa 'Buonanotte/Good night'."},
      {"como estas|que tal|como te va","Kumusta ka?","Apa kabar?","Come stai?","How are you?","Wie geht es dir?","Comment ça va ?","Tudo bem?","¿Cómo estás?","¿Cómo estás?","Pregunta base para iniciar cualquier conversación."},
      {"bien gracias|estoy bien|muy bien","Mabuti naman, salamat!","Baik, terima kasih!","Bene, grazie!","I am fine, thank you!","Mir geht es gut, danke!","Ça va bien, merci !","Tudo bem, obrigado!","¡Bien, gracias!","Bien, gracias","Respuesta amable y natural."},
      {"muchas gracias|gracias","Maraming salamat po!","Terima kasih banyak!","Grazie mille!","Thank you so much!","Vielen Dank!","Merci beaucoup !","Muito obrigado!","¡Muchas gracias!","Muchas gracias","Agradecimiento completo para compañeros y huéspedes."},
      {"de nada|por nada|con gusto","Walang anuman!","Sama-sama!","Prego! / Figurati!","My pleasure!","Gern geschehen!","De rien !","De nada! / Pois não!","¡De nada!","De nada","Ideal después de entregar una bebida."},
      {"por favor","Pakiusap / ... po","Tolong / Silakan","Per favore","Please","Bitte","S'il vous plaît","Por favor","Por favor","Por favor","Suaviza cualquier petición."},
      {"perdon|lo siento|disculpa|disculpe|permiso","Pasensya na po / Makikiraan po","Maaf / Permisi","Mi scusi / Permesso","Excuse me / Sorry","Entschuldigung","Excusez-moi / Pardon","Com licença / Desculpe","Disculpe / Perdón","Disculpe / Con permiso","Úsalo al pasar detrás en la barra."},
      {"adios|hasta luego|hasta manana|nos vemos|chao","Paalam! / Kita tayo bukas!","Sampai jumpa besok!","Arrivederci! / A domani!","Goodbye! / See you tomorrow!","Tschüss! / Bis morgen!","Au revoir ! / À demain !","Tchau! / Até amanhã!","¡Adiós! / ¡Hasta mañana!","Adiós / Hasta mañana","Despedida cordial."},
      {"me llamo|mi nombre|como te llamas","Ako si German. Ano ang pangalan mo?","Nama saya German. Siapa nama kamu?","Mi chiamo German. Come ti chiami?","My name is German. What is your name?","Ich heiße German. Wie heißt du?","Je m'appelle German. Comment vous appelez-vous ?","Meu nome é German. Qual é o seu nome?","Me llamo German. ¿Cómo te llamas?","Presentarse","Cambia el nombre para practicar."},
      {"no entiendo|mas despacio|despacio|repite","Hindi ko maintindihan. Dahan-dahan po.","Saya tidak mengerti. Pelan-pelan ya.","Non capisco. Più lentamente, per favore.","I don't understand. Please speak slowly.","Ich verstehe nicht. Langsamer, bitte.","Je ne comprends pas. Plus lentement, SVP.","Não entendo. Mais devagar, por favor.","No entiendo. Más despacio, por favor.","No entiendo / Más despacio","Frase salvavidas cuando hablan rápido."},
      {"cuanto cuesta|precio|la cuenta","Magkano ito? / Ang bill po.","Berapa harganya? / Minta tagihan.","Quanto costa? / Il conto, per favore.","How much is this? / The check, please.","Wie viel kostet das? / Die Rechnung, bitte.","Combien ça coûte ? / L'addition, SVP.","Quanto custa? / A conta, por favor.","¿Cuánto cuesta? / La cuenta, por favor.","¿Cuánto cuesta? / La cuenta","Clave en barra y puerto."},
      {"bano|sanitario","Nasaan ang banyo?","Di mana toiletnya?","Dov'è il bagno?","Where is the restroom?","Wo ist die Toilette?","Où sont les toilettes ?","Onde fica o banheiro?","¿Dónde está el baño?","¿Dónde está el baño?","Pregunta muy frecuente a bordo."},
      {"que hora es|la hora","Anong oras na?","Jam berapa sekarang?","Che ore sono?","What time is it?","Wie spät ist es?","Quelle heure est-il ?","Que horas são?","¿Qué hora es?","¿Qué hora es?","Útil para turnos y escalas."},
      {"agua|tengo sed","Tubig / Gusto ko ng tubig.","Air / Saya mau air minum.","Acqua / Vorrei dell'acqua.","Water / I would like some water.","Wasser / Ich hätte gern Wasser.","Eau / Je voudrais de l'eau.","Água / Quero água, por favor.","Agua / Quisiera agua.","Agua","Pídela fría o sin gas según el caso."},
      {"hielo","Yelo / Gusto mo ba ng yelo?","Es batu / Mau pakai es batu?","Ghiaccio / Con ghiaccio o liscio?","Ice / Neat or on the rocks?","Eis / Mit Eis oder ohne Eis?","Glaçons / Avec ou sans glaçons ?","Gelo / Com gelo ou sem gelo?","Hielo / ¿Con hielo o solo?","Hielo","Frase diaria indispensable en el bar."},
      {"salud|brindis","Mabuhay! / Tagay!","Bersulang!","Cin cin! / Alla salute!","Cheers!","Prost! / Zum Wohl!","Santé !","Saúde!","¡Salud!","¡Salud!","Brindis en cada idioma."},
      {"tengo hambre|vamos a comer|buen provecho","Gutom na ako / Kain na tayo!","Saya lapar / Ayo makan!","Ho fame / Buon appetito!","I am hungry / Enjoy your meal!","Ich habe Hunger / Guten Appetit!","J'ai faim / Bon appétit !","Estou com fome / Bom apetite!","Tengo hambre / ¡Buen provecho!","Hambre / Buen provecho","Ideal para el crew mess."},
      {"te amo|te quiero","Mahal kita!","Aku cinta kamu!","Ti amo!","I love you!","Ich liebe dich!","Je t'aime !","Eu te amo!","¡Te amo!","Te amo","Toca 🐢 para oírla despacio."},
      {"me gustas","Gusto kita!","Aku suka kamu!","Mi piaci tanto!","I really like you!","Ich mag dich sehr!","Tu me plais beaucoup !","Gosto muito de você!","¡Me gustas mucho!","Me gustas","Expresión directa y natural."},
      {"te extrano|me haces falta","Namimiss kita!","Aku kangen kamu!","Mi manchi!","I miss you!","Ich vermisse dich!","Tu me manques !","Sinto sua falta!","¡Te extraño!","Te extraño","Muy usada en mensajes."},
      {"hermosa|guapa|linda|bonita","Ang ganda mo!","Kamu cantik sekali!","Sei bellissima!","You look stunning!","Du bist wunderschön!","Tu es magnifique !","Você é linda!","¡Eres hermosa!","Eres hermosa","Cumplido cálido y natural."},
      {"ayuda|ayudame|me ayudas","Tulong! / Puwede bang patulong?","Tolong! / Bisa bantu saya?","Aiuto! / Può aiutarmi?","Help! / Can you help me?","Hilfe! / Können Sie mir helfen?","Au secours ! / Pouvez-vous m'aider ?","Socorro! / Pode me ajudar?","¡Ayuda! / ¿Me ayudas?","Ayuda / ¿Me ayudas?","Trabajo en equipo o emergencias."},
      {"cansado|descansar","Pagod na ako, magpapahinga muna ako.","Saya capek, mau istirahat dulu.","Sono stanco, vado a riposare.","I am tired, I am going to rest.","Ich bin müde, ich gehe mich ausruhen.","Je suis fatigué, je vais me reposer.","Estou cansado, vou descansar.","Estoy cansado, voy a descansar.","Estoy cansado","Frase real al terminar un turno."},
      {"feliz cumpleanos|cumpleanos","Maligayang kaarawan!","Selamat ulang tahun!","Buon compleanno!","Happy birthday!","Alles Gute zum Geburtstag!","Joyeux anniversaire !","Feliz aniversário!","¡Feliz cumpleaños!","¡Feliz cumpleaños!","Ideal para celebraciones a bordo."},
      {"si y no|como se dice si|como se dice no","Oo (Opo) / Hindi (Hindi po)","Ya / Tidak","Sì / No","Yes / No","Ja / Nein","Oui / Non","Sim / Não","Sí / No","Sí / No","En Tagalo usa 'Opo / Hindi po' por respeto."}
    };

    private static EngineSpec specFor(String code) {
      EngineSpec s = ENGINES.get(code != null ? code.toUpperCase(Locale.ROOT) : "IT");
      return s != null ? s : ENGINES.get("IT");
    }

    private static String norm(String raw) {
      if (raw == null) return "";
      return Normalizer.normalize(raw.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
        .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
        .replace("dis3", "dice").replace("dic3", "dice")
        .replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    private static String stripWrap(String qn) {
      return qn
        .replaceFirst("^(como se dice|como se escribe|como digo|como se pronuncia|que significa|traduce|traducir|dime|ensename|quiero decir)\\s+", "")
        .replaceFirst("\\s+(en\\s+)?(tagalo|filipino|indonesio|italiano|ingles|aleman|frances|portugues|espanol)$", "")
        .trim();
    }

    static String askEngineJson(String langCode, String userQuery) {
      EngineSpec E = specFor(langCode);
      String qn = norm(userQuery);
      String core = stripWrap(qn);
      JSONObject out = new JSONObject();
      try {
        out.put("engine", E.engineTag + " (" + E.teacherName + ")");
        for (String[] row : CORE_INTENTS) {
          for (String k : row[0].split("\\|")) {
            if (qn.contains(k) || core.equals(k)) {
              String target = row[1 + E.bankCol];
              out.put("phrase", target);
              out.put("tr", "«" + row[9] + "» en " + E.langName + ":");
              out.put("exp", "• Motor activo: " + E.engineTag
                + "\n• Respuesta exacta: " + target
                + "\n• Tip de " + E.teacherName + ": " + row[10]
                + "\n👉 Toca ▶ para oír normal o 🐢 lento (0.75x).");
              out.put("found", true);
              return out.toString();
            }
          }
        }
        if (qn.contains("gramat") || qn.contains("verbo") || qn.contains("pasado")
            || qn.contains("presente") || qn.contains("futuro") || qn.contains("conjug")) {
          out.put("phrase", E.langName + " · Gramática");
          out.put("tr", "Clase de " + E.teacherName + " (" + E.engineTag + "):");
          out.put("exp", E.grammarSummary + "\n\n• Pronombres:\n" + E.pronounsSummary);
          out.put("found", true);
          return out.toString();
        }
        if (qn.contains("numer") || qn.contains("contar") || qn.contains("matem")) {
          out.put("phrase", E.numbersSummary);
          out.put("tr", "Números base en " + E.langName + ":");
          out.put("exp", "• " + E.numbersSummary + "\n• Tip: " + E.cultureRule);
          out.put("found", true);
          return out.toString();
        }
        if (qn.contains("pronombre")) {
          out.put("phrase", E.pronounsSummary);
          out.put("tr", "Pronombres en " + E.langName + ":");
          out.put("exp", "• " + E.pronounsSummary + "\n\n" + E.grammarSummary);
          out.put("found", true);
          return out.toString();
        }
        if (qn.contains("slang") || qn.contains("calle") || qn.contains("modismo")) {
          out.put("phrase", E.slangSummary);
          out.put("tr", "Slang real de " + E.langName + ":");
          out.put("exp", "• " + E.slangSummary + "\n• Regla cultural: " + E.cultureRule);
          out.put("found", true);
          return out.toString();
        }

        ArrayList<String[]> academy = ImparaOfflineAcademy.getPhrases(E.academyIdx, null);
        Set<String> stop = new HashSet<>(Arrays.asList(
          "como","se","dice","en","el","la","los","las","un","una","de","del","al","que","es","por","para","con","mi","tu","su","me","te"));
        List<String> tokens = new ArrayList<>();
        for (String w : (core.isEmpty() ? qn : core).split("\\s+")) {
          if (w.length() >= 3 && !stop.contains(w)) tokens.add(w);
        }
        if (!tokens.isEmpty() && academy != null) {
          List<String[]> hits = new ArrayList<>();
          int best = 0;
          for (String[] item : academy) {
            String hay = norm(item[0] + " " + item[1] + " " + item[2]);
            int sc = 0;
            for (String tk : tokens) if (hay.contains(tk)) sc += (tk.length() >= 4 ? 3 : 1);
            if (sc > best) { best = sc; hits.clear(); hits.add(item); }
            else if (sc == best && sc > 0 && hits.size() < 3) hits.add(item);
          }
          if (best >= 3 && !hits.isEmpty()) {
            String[] top = hits.get(0);
            StringBuilder sb = new StringBuilder();
            sb.append("• Categoría: ").append(top[0]).append(" (").append(E.engineTag).append(")\n");
            for (int i = 1; i < hits.size(); i++) {
              sb.append("• ").append(hits.get(i)[1]).append(" → ").append(hits.get(i)[2]).append("\n");
            }
            sb.append("• Tip cultural: ").append(E.cultureRule);
            out.put("phrase", top[1]);
            out.put("tr", top[2]);
            out.put("exp", sb.toString().trim());
            out.put("found", true);
            return out.toString();
          }
        }
        out.put("phrase", "");
        out.put("tr", E.engineTag + " no encontró \"" + userQuery + "\" en el banco offline.");
        out.put("exp", "Toca «🧠 Preguntar a " + E.teacherName + " con Gemma Local» para que la IA te responda específicamente en " + E.langName + ".");
        out.put("found", false);
        return out.toString();
      } catch (Throwable t) {
        return "{\"engine\":\"MOTOR\",\"phrase\":\"\",\"tr\":\"\",\"exp\":\"\",\"found\":false}";
      }
    }

    static String buildGemmaPrompt(String langCode, String userQuery) {
      EngineSpec E = specFor(langCode);
      return "[MOTOR " + E.engineTag + "] Actua EXCLUSIVAMENTE como " + E.teacherName
        + " de " + E.city + ", profesora nativa de " + E.langName
        + ". NO respondas en italiano salvo que el idioma activo sea italiano. "
        + "Responde en " + E.langName + " con: 1) Frase exacta, 2) Traduccion al espanol, "
        + "3) Pronunciacion facil, 4) Regla clave (" + E.cultureRule + "). "
        + "Pregunta del alumno: " + userQuery;
    }
  }

  // ===== UTILIDADES DE COMPATIBILIDAD PARA ChatBubbles.java =====
  private static GradientDrawable cardBg(
      MainActivity a, int top, int bot, int stroke, int rDp) {
    GradientDrawable gd = new GradientDrawable(
      GradientDrawable.Orientation.TL_BR, new int[] { top, bot });
    gd.setCornerRadius(a.dp(rDp));
    gd.setStroke(Math.max(1, a.dp(1)), stroke);
    return gd;
  }

  private static GradientDrawable accentBg(
      MainActivity a, int c1, int c2, int rDp) {
    GradientDrawable gd = new GradientDrawable(
      GradientDrawable.Orientation.TL_BR, new int[] { c1, c2 });
    gd.setCornerRadius(a.dp(rDp));
    gd.setStroke(Math.max(1, a.dp(1)), 0x55FFFFFF);
    return gd;
  }

  static LinearLayout dialogHeader(MainActivity a, String tag, String title) {
    LinearLayout root = new LinearLayout(a);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(a.dp(16), a.dp(14), a.dp(16), a.dp(10));

    TextView tvTag = new TextView(a);
    tvTag.setText(tag);
    tvTag.setTextColor(ACCENT);
    tvTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
    tvTag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    root.addView(tvTag);

    TextView tvTitle = new TextView(a);
    tvTitle.setText(title);
    tvTitle.setTextColor(INK);
    tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
    tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.setMargins(0, a.dp(2), 0, a.dp(10));
    root.addView(tvTitle, lp);
    return root;
  }

  static void styleDialogWindow(MainActivity a, AlertDialog d, View content) {
    d.setView(content);
    d.show();
    try {
      Window w = d.getWindow();
      if (w != null) {
        w.setBackgroundDrawable(cardBg(a, CARD_TOP, BG_DARK, STROKE, 22));
      }
      int[] btns = {
        AlertDialog.BUTTON_POSITIVE,
        AlertDialog.BUTTON_NEGATIVE,
        AlertDialog.BUTTON_NEUTRAL
      };
      for (int id : btns) {
        android.widget.Button b = d.getButton(id);
        if (b != null) {
          b.setAllCaps(false);
          b.setTextColor(id == AlertDialog.BUTTON_POSITIVE ? ACCENT : MUTED);
          b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        }
      }
    } catch (Throwable ignored) {}
  }

  static EditText styledInput(MainActivity a, String hint, String init) {
    EditText et = new EditText(a);
    et.setHint(hint);
    et.setHintTextColor(MUTED);
    et.setTextColor(INK);
    et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
    et.setPadding(a.dp(12), a.dp(10), a.dp(12), a.dp(10));
    et.setBackground(cardBg(a, CARD_BOT, BG_DARK, STROKE, 14));
    if (!TextUtils.isEmpty(init)) {
      et.setText(init);
      et.setSelection(init.length());
    }
    return et;
  }

  static View buildGridTile(
      MainActivity a, String icon, String title, String sub, Runnable fn) {
    LinearLayout tile = new LinearLayout(a);
    tile.setOrientation(LinearLayout.VERTICAL);
    tile.setPadding(a.dp(12), a.dp(12), a.dp(12), a.dp(12));
    tile.setBackground(cardBg(a, CARD_TOP, CARD_BOT, STROKE, 16));
    tile.setOnClickListener(v -> { if (fn != null) fn.run(); });

    TextView ic = new TextView(a);
    ic.setText(icon);
    ic.setTextColor(ACCENT);
    ic.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
    ic.setTypeface(Typeface.DEFAULT_BOLD);
    tile.addView(ic);

    TextView t = new TextView(a);
    t.setText(title);
    t.setTextColor(INK);
    t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
    t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
    tlp.setMargins(0, a.dp(5), 0, a.dp(2));
    tile.addView(t, tlp);

    TextView s = new TextView(a);
    s.setText(sub);
    s.setTextColor(MUTED);
    s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
    tile.addView(s);
    return tile;
  }

  static LinearLayout buildTwoColRow(MainActivity a, View left, View right) {
    LinearLayout row = new LinearLayout(a);
    row.setOrientation(LinearLayout.HORIZONTAL);
    LinearLayout.LayoutParams lpL = new LinearLayout.LayoutParams(0, -1, 1f);
    lpL.setMarginEnd(a.dp(5));
    LinearLayout.LayoutParams lpR = new LinearLayout.LayoutParams(0, -1, 1f);
    lpR.setMarginStart(a.dp(5));
    row.addView(left, lpL);
    row.addView(right, lpR);
    return row;
  }

  // ===== CONSTRUCCIÓN DEL HTML 3D OFFLINE =====
  private static String buildStudioHtml() {
    StringBuilder sb = new StringBuilder(34000);
    sb.append(htmlPart1Styles());
    sb.append(htmlPart2BodyAnd3D());
    sb.append(htmlPart3Data());
    sb.append(htmlPart4AppLogic());
    return sb.toString();
  }

  private static String htmlPart1Styles() {
    return """
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1.0,maximum-scale=1.0,user-scalable=no">
<style>
:root{--acc:#38bdf8;--acc2:#facc15;--glow:rgba(56,189,248,.35);--bg:#040711;--ink:#f8fafc;--muted:#94a3b8;--bd:rgba(255,255,255,.13)}
*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}
html,body{margin:0;padding:0;width:100%;height:100%;overflow:hidden;background:var(--bg);color:var(--ink);font-family:-apple-system,BlinkMacSystemFont,"Segoe UI",Roboto,sans-serif}
#bg3d{position:fixed;inset:0;width:100%;height:100%;z-index:0;touch-action:none}
.shell{position:relative;z-index:10;width:100%;height:100%;display:flex;flex-direction:column}
.hud{padding:10px 12px;display:flex;align-items:center;gap:6px;border-bottom:1px solid var(--bd);background:rgba(6,10,24,.84);backdrop-filter:blur(12px)}
.orb{width:32px;height:32px;border-radius:11px;display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:900;flex-shrink:0}
.btitle{font-size:11.5px;font-weight:900;letter-spacing:1.2px;text-transform:uppercase;line-height:1.1}
.xp{font-size:9.8px;font-weight:700;color:var(--acc);margin-top:2px}
.sp{flex:1}
.g3d{background:linear-gradient(145deg,rgba(22,32,58,.86),rgba(9,14,28,.94));border:1px solid var(--bd);box-shadow:0 10px 24px rgba(0,0,0,.45),inset 0 1px 0 rgba(255,255,255,.12);color:var(--ink);transition:transform .16s ease}
.g3d:active{transform:perspective(600px) rotateX(2deg) scale(.98)}
.b3d{background:linear-gradient(135deg,var(--acc),var(--acc2));color:#040711;font-weight:800;border:1px solid rgba(255,255,255,.35);box-shadow:0 6px 18px var(--glow);cursor:pointer}
.b3d:active{transform:scale(.97)}
.pill{padding:6px 10px;border-radius:999px;font-size:11px;font-weight:700;cursor:pointer;display:inline-flex;align-items:center;gap:4px}
.main{flex:1;overflow-y:auto;padding:12px;display:flex;flex-direction:column;gap:11px}
.main::-webkit-scrollbar{display:none}
.hero{border-radius:22px;padding:14px}
.eye{font-size:10px;font-weight:800;letter-spacing:1.1px;text-transform:uppercase;color:var(--acc)}
.h1{margin:5px 0 4px;font-size:20px;font-weight:800;line-height:1.18}
.hp{margin:0;font-size:12px;color:#cbd5e1;line-height:1.4}
.g2{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:9px}
.stk{display:flex;flex-direction:column;gap:9px}
.mcard{border-radius:19px;padding:12px;text-align:left;cursor:pointer;display:flex;flex-direction:column;justify-content:space-between;min-height:98px}
.mtop{display:flex;align-items:center;justify-content:space-between;width:100%}
.mic{font-size:21px}
.mbdg{font-size:10px;font-weight:800;color:var(--acc);background:rgba(255,255,255,.08);padding:2px 7px;border-radius:999px}
.mtit{font-size:13px;font-weight:800;color:#fff;margin-top:6px;line-height:1.2}
.msub{font-size:10.8px;color:var(--muted);margin-top:2px;line-height:1.3}
.rcard{width:100%;border-radius:18px;padding:12px;text-align:left;cursor:pointer;display:flex;align-items:center;gap:11px}
.ric{width:40px;height:40px;border-radius:13px;background:rgba(255,255,255,.08);display:flex;align-items:center;justify-content:center;font-size:20px;flex-shrink:0}
.rbod{flex:1;min-width:0}
.rarr{color:var(--acc);font-size:18px;font-weight:800}
.abtn{padding:10px 12px;border-radius:14px;font-size:12px;font-weight:800;text-align:center;cursor:pointer;border:none}
.wf{width:100%}
.dock{padding:7px 6px 10px;background:rgba(6,10,24,.94);border-top:1px solid var(--bd);display:grid;grid-template-columns:repeat(6,1fr);gap:4px}
.ntab{padding:7px 2px;border-radius:14px;border:1px solid transparent;background:rgba(255,255,255,.05);color:var(--muted);font-size:9.2px;font-weight:700;display:flex;flex-direction:column;align-items:center;gap:2px;cursor:pointer}
.ntab .ic{font-size:15px;line-height:1}
.ntab.on{background:linear-gradient(135deg,var(--acc),var(--acc2));color:#040711;font-weight:900}
.tbar{display:flex;gap:7px;align-items:center;margin-top:8px}
.tmsg-u{align-self:flex-end;max-width:85%;padding:10px 13px;border-radius:18px 18px 4px 18px;background:linear-gradient(135deg,var(--acc),var(--acc2));color:#040711;font-size:13px;font-weight:800}
.tchat-wrap{display:flex;flex-direction:column;height:100%;min-height:0;gap:8px}
.tchat-head{display:flex;align-items:center;gap:10px;padding:10px 12px;border-radius:18px}
.tava{width:40px;height:40px;border-radius:999px;display:flex;align-items:center;justify-content:center;font-size:20px;border:2px solid var(--acc);background:rgba(15,23,42,.92);flex-shrink:0}
.tchat-list{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:9px;padding:2px 0 6px}
.tchat-list::-webkit-scrollbar{display:none}
.tbub-ai{align-self:flex-start;width:92%;padding:12px 13px 9px;border-radius:18px 18px 18px 6px;background:rgba(14,20,36,.92);border:1px solid rgba(255,255,255,.13);box-shadow:0 8px 20px rgba(0,0,0,.38)}
.tbub-who{font-size:10.5px;font-weight:800;color:var(--acc);letter-spacing:.4px;margin-bottom:5px;display:flex;justify-content:space-between}
.tbub-phrase{font-size:15.5px;font-weight:800;color:#fff;line-height:1.35}
.tbub-tr{font-size:13px;font-weight:600;color:#bae6fd;margin-top:4px;line-height:1.38}
.tbub-exp{font-size:12px;color:#cbd5e1;margin-top:6px;padding-top:6px;border-top:1px solid rgba(255,255,255,.09);line-height:1.45;white-space:pre-line}
.tact-row{display:flex;justify-content:flex-end;gap:5px;margin-top:8px}
.tact-btn{height:28px;min-width:30px;padding:0 8px;border-radius:999px;border:1px solid rgba(255,255,255,.16);background:rgba(255,255,255,.09);color:#e2e8f0;font-size:11.5px;font-weight:700;cursor:pointer;display:inline-flex;align-items:center;justify-content:center}
.tact-btn.del{color:#fda4af;border-color:rgba(244,63,94,.35);background:rgba(244,63,94,.12)}
.tchips{display:flex;gap:6px;overflow-x:auto;padding-bottom:2px}
.tchips::-webkit-scrollbar{display:none}
.tcomp{padding:8px;border-radius:18px;display:flex;flex-direction:column;gap:6px}
.flip-sc{perspective:1000px;width:100%;min-height:160px;cursor:pointer}
.flip-cd{position:relative;width:100%;min-height:160px;transform-style:preserve-3d;transition:transform .5s ease}
.flip-cd.fl{transform:rotateY(180deg)}
.flip-fc{position:absolute;inset:0;backface-visibility:hidden;-webkit-backface-visibility:hidden;border-radius:20px;padding:14px;display:flex;flex-direction:column;justify-content:space-between}
.flip-fr{background:linear-gradient(145deg,rgba(26,38,70,.95),rgba(11,16,33,.97));border:1px solid rgba(255,255,255,.16)}
.flip-bk{transform:rotateY(180deg);background:linear-gradient(145deg,rgba(14,28,48,.98),rgba(9,13,27,.99));border:1px solid var(--acc)}
.cbento{border-radius:20px;padding:13px;background:linear-gradient(160deg,rgba(20,29,54,.94),rgba(9,13,26,.97));border:1px solid rgba(255,255,255,.14)}
.bsub{margin-top:8px;padding:9px;border-radius:12px;background:rgba(0,0,0,.38);border:1px solid rgba(255,255,255,.08)}
.ccyber{border-radius:18px;padding:14px;background:linear-gradient(135deg,rgba(12,18,36,.95),rgba(24,16,48,.94));border:1px solid var(--acc);box-shadow:0 0 18px var(--glow)}
.cedit{border-radius:16px;padding:13px;background:rgba(15,23,42,.95);border:1px solid rgba(255,255,255,.1);border-left:5px solid var(--acc)}
.cimg{width:100%;height:126px;object-fit:cover;border-radius:13px;margin-bottom:7px;border:1px solid rgba(255,255,255,.15)}
.cimg-s{width:100%;height:70px;object-fit:cover;border-radius:11px;margin:4px 0;border:1px solid rgba(255,255,255,.15)}
.chead{display:flex;align-items:center;justify-content:space-between;gap:8px}
.ctag{font-size:9.8px;font-weight:800;text-transform:uppercase;color:var(--acc);background:rgba(255,255,255,.09);padding:3px 8px;border-radius:999px}
.cfr{font-size:16.5px;font-weight:800;color:#fff;line-height:1.25;margin:5px 0}
.cbk{font-size:13.5px;font-weight:700;color:#bae6fd}
.cnt{font-size:11.2px;color:#cbd5e1;margin-top:3px;line-height:1.38}
.maud{padding:5px 9px;border-radius:999px;border:1px solid rgba(255,255,255,.16);background:rgba(255,255,255,.12);color:#fff;font-size:11px;font-weight:700;cursor:pointer}
.flbl{display:block;font-size:10px;font-weight:800;text-transform:uppercase;color:var(--acc);margin-bottom:4px}
.finp,.farea{width:100%;padding:10px 12px;border-radius:14px;background:rgba(5,9,20,.92);border:1px solid rgba(255,255,255,.16);color:#fff;font-size:13px;font-family:inherit;outline:none}
.uzone{display:flex;flex-direction:column;align-items:center;justify-content:center;padding:14px;border-radius:16px;border:2px dashed rgba(56,189,248,.45);background:rgba(56,189,248,.07);cursor:pointer;text-align:center}
.pstrip{display:flex;gap:7px;overflow-x:auto;margin-top:7px}
.pthumb{width:58px;height:58px;border-radius:11px;object-fit:cover;border:1px solid var(--acc);flex-shrink:0}
.mov{position:fixed;inset:0;z-index:50;display:none;align-items:flex-end;justify-content:center;background:rgba(0,0,0,.8);padding:8px}
.mov.open{display:flex}
.mbox{width:100%;max-height:88%;border-radius:24px;display:flex;flex-direction:column;overflow:hidden}
.mhead{padding:12px 14px;border-bottom:1px solid var(--bd);display:flex;align-items:center;justify-content:space-between;gap:8px}
.mtit2{margin:2px 0 0;font-size:16px;font-weight:800;color:#fff}
.cx{width:32px;height:32px;border-radius:999px;border:none;background:rgba(255,255,255,.12);color:#fff;font-weight:800;cursor:pointer}
.mbod{flex:1;overflow-y:auto;padding:12px;display:flex;flex-direction:column;gap:10px}
.mfoot{padding:10px 12px;border-top:1px solid var(--bd);background:rgba(5,9,20,.75);display:flex;justify-content:flex-end;gap:7px}
.toast{position:fixed;bottom:78px;left:50%;transform:translateX(-50%);z-index:60;display:none;padding:8px 14px;border-radius:999px;background:rgba(15,23,42,.96);border:1px solid var(--acc);color:#fff;font-size:11.5px;font-weight:700;white-space:nowrap}
.toast.show{display:block}
</style>
</head>
""";
  }

  private static String htmlPart2BodyAnd3D() {
    return """
<body>
<canvas id="bg3d"></canvas>
<div class="shell">
  <header class="hud">
    <div class="orb b3d">3D</div>
    <div>
      <div class="btitle">PARLORA 3D</div>
      <div id="xpB" class="xp">⚡ 240 XP · Offline</div>
    </div>
    <div class="sp"></div>
    <button onclick="openLangs()" class="g3d pill"><span id="lFl">🇵🇭</span><span id="lNm">Tagalo</span>▾</button>
    <button onclick="nextCardStyle()" class="g3d pill" style="color:var(--acc)">✦<span id="cSt">Flip</span></button>
    <button onclick="setTab(5)" class="b3d pill" title="Abrir Tutora IA / Gemma">🤖 IA</button>
  </header>
  <main id="main" class="main"></main>
  <nav class="dock">
    <button id="t0" onclick="setTab(0)" class="ntab"><span class="ic">🎓</span><span>Escolar</span></button>
    <button id="t1" onclick="setTab(1)" class="ntab"><span class="ic">📚</span><span>Vocab</span></button>
    <button id="t2" onclick="setTab(2)" class="ntab"><span class="ic">🌎</span><span>Vida</span></button>
    <button id="t5" onclick="setTab(5)" class="ntab"><span class="ic">🤖</span><span>Tutora</span></button>
    <button id="t3" onclick="setTab(3)" class="ntab"><span class="ic">🗂️</span><span>Cursos</span></button>
    <button id="t4" onclick="setTab(4)" class="ntab"><span class="ic">🎮</span><span>Otros</span></button>
  </nav>
</div>
<div id="mov" class="mov" onclick="if(event.target===this)closeM()">
  <div class="mbox g3d">
    <div class="mhead">
      <div style="min-width:0"><div id="mEye" class="eye"></div><h2 id="mTit" class="mtit2"></h2></div>
      <button onclick="closeM()" class="cx">✕</button>
    </div>
    <div id="mBod" class="mbod"></div>
    <div id="mFt" class="mfoot"></div>
  </div>
</div>
<div id="tst" class="toast"></div>
<script>
const BR = window.AndroidStudio || null;
let rX=0.35, rY=0, tX=0.35, tY=0, drg=false, lx=0, ly=0, accHex='#38bdf8';
const stars = Array.from({length:110},()=>({x:(Math.random()-.5)*10,y:(Math.random()-.5)*10,z:(Math.random()-.5)*8}));

function init3D(){
  const cv=document.getElementById('bg3d'), cx=cv.getContext('2d');
  const rs=()=>{const d=Math.min(window.devicePixelRatio||1,2);cv.width=innerWidth*d;cv.height=innerHeight*d;cx.setTransform(d,0,0,d,0,0);};
  rs(); addEventListener('resize',rs);
  const dn=(x,y)=>{drg=true;lx=x;ly=y;};
  const mv=(x,y)=>{if(!drg)return;tY+=(x-lx)*.008;tX+=(y-ly)*.006;lx=x;ly=y;};
  const up=()=>{drg=false;};
  addEventListener('touchstart',e=>{if(e.touches[0])dn(e.touches[0].clientX,e.touches[0].clientY);},{passive:true});
  addEventListener('touchmove',e=>{if(e.touches[0])mv(e.touches[0].clientX,e.touches[0].clientY);},{passive:true});
  addEventListener('touchend',up);
  addEventListener('mousedown',e=>dn(e.clientX,e.clientY));
  addEventListener('mousemove',e=>mv(e.clientX,e.clientY));
  addEventListener('mouseup',up);
  const pj=(x,y,z,w,h,rx,ry)=>{
    const cy=Math.cos(ry),sy=Math.sin(ry),x1=x*cy-z*sy,z1=x*sy+z*cy;
    const c2=Math.cos(rx),s2=Math.sin(rx),y2=y*c2-z1*s2,z2=y*s2+z1*c2;
    const sc=400/(400+(z2+5.4)*56);
    return {x:w*.5+x1*110*sc,y:h*.34+y2*110*sc,s:sc};
  };
  function loop(ts){
    const w=innerWidth,h=innerHeight,t=ts*.001;
    tY+=.0035; rX+=(tX-rX)*.08; rY+=(tY-rY)*.08;
    cx.fillStyle='#040711'; cx.fillRect(0,0,w,h);
    const g=cx.createRadialGradient(w*.5,h*.34,8,w*.5,h*.34,Math.min(w,h)*.55);
    g.addColorStop(0,accHex+'38'); g.addColorStop(.6,accHex+'0a'); g.addColorStop(1,'rgba(4,7,17,0)');
    cx.fillStyle=g; cx.fillRect(0,0,w,h);
    cx.fillStyle='rgba(224,242,254,.65)';
    for(const st of stars){const p=pj(st.x,st.y,st.z,w,h,rX*.3,rY*.4+t*.05);if(p.s>0){cx.beginPath();cx.arc(p.x,p.y,Math.max(.8,2*p.s),0,6.28);cx.fill();}}
    cx.strokeStyle=accHex+'55'; cx.lineWidth=1;
    const R=1.6;
    for(let la=-60;la<=60;la+=30){const ph=la*Math.PI/180,rl=R*Math.cos(ph),yl=R*Math.sin(ph);cx.beginPath();for(let lo=0;lo<=360;lo+=20){const th=lo*Math.PI/180,p=pj(rl*Math.cos(th),yl,rl*Math.sin(th),w,h,rX,rY);lo===0?cx.moveTo(p.x,p.y):cx.lineTo(p.x,p.y);}cx.stroke();}
    for(let lo=0;lo<180;lo+=30){const th=lo*Math.PI/180;cx.beginPath();for(let la=0;la<=360;la+=20){const ph=la*Math.PI/180,p=pj(R*Math.cos(ph)*Math.cos(th),R*Math.sin(ph),R*Math.cos(ph)*Math.sin(th),w,h,rX,rY);la===0?cx.moveTo(p.x,p.y):cx.lineTo(p.x,p.y);}cx.stroke();}
    cx.strokeStyle=accHex+'88'; cx.lineWidth=1.5;
    [2.25,2.7].forEach((rd,ix)=>{cx.beginPath();for(let a=0;a<=360;a+=15){const th=a*Math.PI/180,p=pj(rd*Math.cos(th),Math.sin(th*2+t)*(ix?-.4:.32),rd*Math.sin(th),w,h,rX+(ix?-.7:.7),rY*(ix?-.6:1.1));a===0?cx.moveTo(p.x,p.y):cx.lineTo(p.x,p.y);}cx.stroke();});
    requestAnimationFrame(loop);
  }
  requestAnimationFrame(loop);
}
""";
  }

  private static String htmlPart3Data() {
    return """
const LANGS=[
  {id:'TL',name:'Filipino / Tagalo',short:'Tagalo',flag:'🇵🇭',acc:'#38bdf8',acc2:'#facc15',ct:'Filipinas',greet:'Kumusta ka!',wel:'Maligayang pagdating!',
   alpha:'A, B, K, D, E, G, H, I, L, M, N, NG, O, P, R, S, T, U, W, Y',vow:'A, E, I, O, U — Igual al español',syl:'BA-BE-BI-BO-BU · KA-KE-KI · NGA-NGE-NGI',
   col:[['Pula','Rojo'],['Asul','Azul'],['Dilaw','Amarillo'],['Berde','Verde'],['Puti','Blanco'],['Itim','Negro']],
   ani:[['Aso','Perro'],['Pusa','Gato'],['Ibon','Pájaro'],['Isda','Pez'],['Kalabaw','Búfalo']],
   num:[['1','Isa'],['2','Dalawa'],['3','Tatlo'],['4','Apat'],['5','Lima'],['10','Sampu'],['20','Dalawampu'],['50','Limampu'],['100','Isang daan']],
   math:[['1 + 1 = 2','Isa dagdag isa ay dalawa'],['5 - 2 = 3','Lima bawas dalawa ay tatlo'],['3 × 4 = 12','Tatlo beses apat ay labindalawa'],['10 ÷ 2 = 5','Sampu hatiin sa dalawa ay lima']],
   pro:[['Ako','Yo'],['Ikaw / Ka','Tú'],['Siya','Él / Ella'],['Tayo','Nosotros (incl.)'],['Kami','Nosotros (excl.)'],['Sila','Ellos']],
   gram:[['Pasado','Kumain ako (Comí) · Uminom ako (Bebí)'],['Presente','Kumakain ako (Como) · Umiinom ako (Bebo)'],['Futuro','Kakain ako (Comeré) · Iinom ako (Beberé)']],
   story:['Ang Bartender','Tuwing gabi, masayang nagtatrabaho si German sa barko at gumagawa ng masarap na inumin.','Cada noche, German trabaja feliz en el barco preparando bebidas deliciosas.'],
   sci:[['Araw','Sol'],['Dagat','Mar'],['Hangin','Viento'],['Ulan','Lluvia'],['Tubig','Agua']],
   cult:['Respeto con Po y Kuya','Agregar po muestra respeto. Kuya (hermano) y Ate (hermana) generan amistad inmediata a bordo.'],
   love:[['Mahal kita','Te amo'],['Gusto kita','Me gustas'],['Ang ganda mo','Qué hermosa eres'],['Namimiss kita','Te extraño']],
   slang:[['Tara!','¡Vamos!'],['Lodi!','¡Ídolo!'],['Sige!','¡Dale!'],['Petmalu!','¡Brutal!'],['Ingat!','¡Cuídate!']],
   bar:[['Gusto mo ba ng yelo?','¿Quieres hielo?'],['Puwede bang patulong sa baso?','¿Me ayudas con los vasos?'],['Heto na po ang inumin ninyo.','Aquí tiene su bebida.']]},
  {id:'ID',name:'Indonesio',short:'Indonesio',flag:'🇮🇩',acc:'#fb7185',acc2:'#f97316',ct:'Indonesia',greet:'Apa kabar?',wel:'Selamat datang!',
   alpha:'A–Z (C suena CH, G siempre suave)',vow:'A, E, I, O, U — Sonidos limpios',syl:'BA-BI-BU · CA(cha)-CI · NGA-NGI-NGU',
   col:[['Merah','Rojo'],['Biru','Azul'],['Kuning','Amarillo'],['Hijau','Verde'],['Putih','Blanco'],['Hitam','Negro']],
   ani:[['Anjing','Perro'],['Kucing','Gato'],['Burung','Pájaro'],['Ikan','Pez'],['Komodo','Dragón de Komodo']],
   num:[['1','Satu'],['2','Dua'],['3','Tiga'],['4','Empat'],['5','Lima'],['10','Sepuluh'],['20','Dua puluh'],['100','Seratus']],
   math:[['1 + 1 = 2','Satu tambah satu sama dengan dua'],['5 - 2 = 3','Lima kurang dua sama dengan tiga'],['3 × 4 = 12','Tiga kali empat sama dengan dua belas'],['10 ÷ 2 = 5','Sepuluh bagi dua sama dengan lima']],
   pro:[['Saya / Aku','Yo'],['Kamu / Anda','Tú / Usted'],['Dia','Él / Ella'],['Kita','Nosotros'],['Mereka','Ellos']],
   gram:[['Pasado','Saya sudah minum (Ya bebí)'],['Presente','Saya sedang minum (Bebo ahora)'],['Futuro','Saya akan minum (Beberé)']],
   story:['Teman di Kapal','German bekerja di bar kapal pesiar. Teman dari Indonesia selalu membantu dengan semangat.','German trabaja en el bar del crucero y sus amigos de Indonesia siempre ayudan con ánimo.'],
   sci:[['Matahari','Sol'],['Laut','Mar'],['Angin','Viento'],['Hujan','Lluvia'],['Air','Agua']],
   cult:['Cultura Mas y Mbak','Llama Mas o Mbak a compañeros y di Terima kasih banyak.'],
   love:[['Aku cinta kamu','Te amo'],['Kamu cantik sekali','Eres muy hermosa'],['Aku kangen kamu','Te extraño']],
   slang:[['Siap!','¡Listo!'],['Mantap!','¡Brutal!'],['Santai aja','¡Relájate!'],['Semangat!','¡Ánimo!']],
   bar:[['Mau pakai es batu?','¿Quiere con hielo?'],['Bisa bantu ambil gelas?','¿Me ayudas con los vasos?'],['Ini minumannya, silakan!','¡Aquí está su bebida!']]},
  {id:'IT',name:'Italiano',short:'Italiano',flag:'🇮🇹',acc:'#34d399',acc2:'#f43f5e',ct:'Italia',greet:'Ciao, come stai?',wel:'Benvenuto!',
   alpha:'21 letras. C+e/i=CH, G+e/i=Y, GN=Ñ, GLI=LLI',vow:'A, E, I, O, U — Abiertas y musicales',syl:'CIA(cha) · GHI(gui) · GNA(ña) · SCI(shi)',
   col:[['Rosso','Rojo'],['Blu','Azul'],['Giallo','Amarillo'],['Verde','Verde'],['Bianco','Blanco'],['Nero','Negro']],
   ani:[['Cane','Perro'],['Gatto','Gato'],['Uccello','Pájaro'],['Pesce','Pez'],['Lupo','Lobo']],
   num:[['1','Uno'],['2','Due'],['3','Tre'],['4','Quattro'],['5','Cinque'],['10','Dieci'],['20','Venti'],['100','Cento']],
   math:[['1 + 1 = 2','Uno più uno fa due'],['5 - 2 = 3','Cinque meno due fa tre'],['3 × 4 = 12','Tre per quattro fa dodici'],['10 ÷ 2 = 5','Dieci diviso due fa cinque']],
   pro:[['Io','Yo'],['Tu','Tú'],['Lui / Lei','Él / Ella / Usted'],['Noi','Nosotros'],['Loro','Ellos']],
   gram:[['Pasado','Ho bevuto / Sono andato'],['Presente','Bevo / Preparo'],['Futuro','Berrò / Preparerò']],
   story:['Una Sera al Bar','Stasera German prepara un Negroni perfetto con ghiaccio grande e scorza di arancia.','Esta noche German prepara un Negroni perfecto con hielo grande y naranja.'],
   sci:[['Sole','Sol'],['Mare','Mar'],['Vento','Viento'],['Pioggia','Lluvia'],['Acqua','Agua']],
   cult:['El Aperitivo','Usa Lei y Vorrei con huéspedes. Spritz y Negroni son tradición.'],
   love:[['Ti amo','Te amo'],['Mi piaci tanto','Me gustas mucho'],['Sei bellissima','Eres bellísima']],
   slang:[['Figurati!','¡Faltaría más!'],['Dai!','¡Vamos!'],['Magari!','¡Ojalá!'],['Boh!','¡Ni idea!']],
   bar:[['Desidera con ghiaccio o liscio?','¿Con hielo o solo?'],['Arriva subito!','¡Sale enseguida!'],['Le consiglio il nostro Negroni.','Le recomiendo nuestro Negroni.']]},
  {id:'EN',name:'Inglés',short:'Inglés',flag:'🇺🇸',acc:'#60a5fa',acc2:'#f43f5e',ct:'EE.UU./UK',greet:'Hey! How is it going?',wel:'Welcome aboard!',
   alpha:'A–Z (26 letras). Atención a TH, R suave y vocales largas',vow:'A(ei), E(i), I(ai), O(ou), U(iu)',syl:'SH(shake) · CH(cheers) · TH(thank)',
   col:[['Red','Rojo'],['Blue','Azul'],['Yellow','Amarillo'],['Green','Verde'],['White','Blanco'],['Black','Negro']],
   ani:[['Dog','Perro'],['Cat','Gato'],['Bird','Pájaro'],['Fish','Pez'],['Dolphin','Delfín']],
   num:[['1','One'],['2','Two'],['3','Three'],['4','Four'],['5','Five'],['10','Ten'],['20','Twenty'],['100','One hundred']],
   math:[['1 + 1 = 2','One plus one equals two'],['5 - 2 = 3','Five minus two equals three'],['3 × 4 = 12','Three times four equals twelve'],['10 ÷ 2 = 5','Ten divided by two equals five']],
   pro:[['I','Yo'],['You','Tú / Usted'],['He / She','Él / Ella'],['We','Nosotros'],['They','Ellos']],
   gram:[['Pasado','I poured / I went'],['Presente','I pour / I am pouring'],['Futuro','I will pour']],
   story:['Sunset on Deck','German crafts two crisp Espresso Martinis with a warm smile at sunset.','German prepara dos Espresso Martinis con una cálida sonrisa al atardecer.'],
   sci:[['Sun','Sol'],['Ocean','Océano'],['Wind','Viento'],['Rain','Lluvia'],['Water','Agua']],
   cult:['Servicio 5 Estrellas','Usa My pleasure, May I suggest y Would you care for.'],
   love:[['I love you','Te amo'],['I really like you','Me gustas mucho'],['You look stunning','Te ves increíble']],
   slang:[['My pleasure!','¡Un placer!'],['Coming right up!','¡Sale ya!'],['No worries!','¡Sin problema!']],
   bar:[['Neat or on the rocks?','¿Solo o con hielo?'],['Behind you!','¡Paso detrás!'],['May I suggest our reserve tequila?','¿Sugiero tequila reserva?']]},
  {id:'DE',name:'Alemán',short:'Alemán',flag:'🇩🇪',acc:'#fbbf24',acc2:'#ef4444',ct:'Alemania',greet:'Hallo! Wie geht es dir?',wel:'Herzlich willkommen!',
   alpha:'A–Z + Ä,Ö,Ü,ß. EI=ai, IE=i, W=v, V=f, SCH=sh',vow:'A, E, I, O, U + Ä, Ö, Ü',syl:'SCHA · EI(Eis) · IE(Bier)',
   col:[['Rot','Rojo'],['Blau','Azul'],['Gelb','Amarillo'],['Grün','Verde'],['Weiß','Blanco'],['Schwarz','Negro']],
   ani:[['Hund','Perro'],['Katze','Gato'],['Vogel','Pájaro'],['Fisch','Pez'],['Bär','Oso']],
   num:[['1','Eins'],['2','Zwei'],['3','Drei'],['4','Vier'],['5','Fünf'],['10','Zehn'],['20','Zwanzig'],['100','Hundert']],
   math:[['1 + 1 = 2','Eins plus eins ist zwei'],['5 - 2 = 3','Fünf minus zwei ist drei'],['3 × 4 = 12','Drei mal vier ist zwölf'],['10 ÷ 2 = 5','Zehn geteilt durch zwei ist fünf']],
   pro:[['Ich','Yo'],['Du','Tú'],['Er / Sie','Él / Ella'],['Wir','Nosotros'],['Sie','Usted']],
   gram:[['Pasado','Ich habe getrunken'],['Presente','Ich trinke'],['Futuro','Ich werde trinken']],
   story:['An der Bar','Die Gäste bestellen ein kaltes Bier und einen Gin Tonic.','Los huéspedes piden una cerveza fría y un Gin Tonic.'],
   sci:[['Sonne','Sol'],['Meer','Mar'],['Wind','Viento'],['Regen','Lluvia'],['Wasser','Agua']],
   cult:['Cortesía Alemana','Sustantivos con mayúscula y Sie formal con clientes.'],
   love:[['Ich liebe dich','Te amo'],['Ich mag dich sehr','Me gustas mucho'],['Du bist wunderschön','Eres hermosa']],
   slang:[['Alles klar!','¡Todo claro!'],['Feierabend!','¡Fin del turno!'],['Genau!','¡Exacto!'],['Prost!','¡Salud!']],
   bar:[['Mit Eis oder ohne Eis?','¿Con hielo o sin hielo?'],['Kommt sofort!','¡Sale enseguida!'],['Was möchten Sie trinken?','¿Qué desea beber?']]},
  {id:'FR',name:'Francés',short:'Francés',flag:'🇫🇷',acc:'#818cf8',acc2:'#f43f5e',ct:'Francia',greet:'Bonjour ! Comment ça va ?',wel:'Bienvenue à bord !',
   alpha:'A–Z con acentos. OU=u, OI=ua, EAU=o',vow:'A, E, I, O, U + nasales',syl:'CH(sh) · OI(ua) · OU(u) · GN(ñ)',
   col:[['Rouge','Rojo'],['Bleu','Azul'],['Jaune','Amarillo'],['Vert','Verde'],['Blanc','Blanco'],['Noir','Negro']],
   ani:[['Chien','Perro'],['Chat','Gato'],['Oiseau','Pájaro'],['Poisson','Pez'],['Lion','León']],
   num:[['1','Un'],['2','Deux'],['3','Trois'],['4','Quatre'],['5','Cinq'],['10','Dix'],['20','Vingt'],['100','Cent']],
   math:[['1 + 1 = 2','Un plus un égale deux'],['5 - 2 = 3','Cinq moins deux égale trois'],['3 × 4 = 12','Trois fois quatre égale douze'],['10 ÷ 2 = 5','Dix divisé par deux égale cinq']],
   pro:[['Je','Yo'],['Tu','Tú'],['Il / Elle','Él / Ella'],['Nous','Nosotros'],['Vous','Usted']],
   gram:[['Pasado','J’ai bu / Je suis allé'],['Presente','Je bois / Je prépare'],['Futuro','Je boirai']],
   story:['Service Élégant','German sourit et prépare un Espresso Martini avec élégance.','German sonríe y prepara un Espresso Martini con elegancia.'],
   sci:[['Soleil','Sol'],['Mer','Mar'],['Vent','Viento'],['Pluie','Lluvia'],['Eau','Agua']],
   cult:['Regla Bonjour','Di siempre Bonjour o Bonsoir antes de preguntar.'],
   love:[['Je t’aime','Te amo'],['Tu me plais beaucoup','Me gustas mucho'],['Tu es magnifique','Eres magnífica']],
   slang:[['Pas de souci !','¡Sin problema!'],['C’est nickel !','¡Impecable!'],['Santé !','¡Salud!']],
   bar:[['Avec glaçons ou sans glaçons ?','¿Con hielo o sin hielo?'],['Voici votre cocktail !','¡Aquí tiene su cóctel!'],['Que désirez-vous boire ?','¿Qué desea beber?']]},
  {id:'PT',name:'Portugués',short:'Portugués',flag:'🇧🇷',acc:'#22c55e',acc2:'#facc15',ct:'Brasil',greet:'Olá! Tudo bem?',wel:'Seja bem-vindo!',
   alpha:'A–Z + ç, ã, õ. D+i=YI, T+i=CHI',vow:'A, E, I, O, U + ÃO',syl:'DI(yi) · TI(chi) · LH(ll) · NH(ñ)',
   col:[['Vermelho','Rojo'],['Azul','Azul'],['Amarelo','Amarillo'],['Verde','Verde'],['Branco','Blanco'],['Preto','Negro']],
   ani:[['Cachorro','Perro'],['Gato','Gato'],['Pássaro','Pájaro'],['Peixe','Pez'],['Tucano','Tucán']],
   num:[['1','Um'],['2','Dois'],['3','Três'],['4','Quatro'],['5','Cinco'],['10','Dez'],['20','Vinte'],['100','Cem']],
   math:[['1 + 1 = 2','Um mais um é igual a dois'],['5 - 2 = 3','Cinco menos dois é igual a três'],['3 × 4 = 12','Três vezes quatro é igual a doze'],['10 ÷ 2 = 5','Dez dividido por dois é igual a cinco']],
   pro:[['Eu','Yo'],['Você','Tú / Usted'],['Ele / Ela','Él / Ella'],['Nós','Nosotros'],['Eles','Ellos']],
   gram:[['Pasado','Eu bebi / Eu preparei'],['Presente','Eu bebo / Eu preparo'],['Futuro','Eu vou beber']],
   story:['Noite no Deck','German prepara uma Caipirinha de limão bem gelada com alegria.','German prepara una Caipirinha bien fría con alegría.'],
   sci:[['Sol','Sol'],['Mar','Mar'],['Vento','Viento'],['Chuva','Lluvia'],['Água','Agua']],
   cult:['Calidez Brasileña','Pois não significa Con mucho gusto. Obrigado/Obrigada.'],
   love:[['Eu te amo','Te amo'],['Gosto muito de você','Me gustas mucho'],['Você é linda','Eres linda']],
   slang:[['Beleza!','¡Genial!'],['Valeu!','¡Gracias!'],['Bora!','¡Vamos!'],['Show de bola!','¡Excelente!']],
   bar:[['Com gelo ou sem gelo?','¿Con hielo o sin hielo?'],['Aqui está sua bebida!','¡Aquí está su bebida!'],['O que gostaria de beber?','¿Qué le gustaría beber?']]},
  {id:'ES',name:'Español',short:'Español',flag:'🇪🇸',acc:'#f59e0b',acc2:'#ef4444',ct:'Hispanoamérica',greet:'¡Hola! ¿Cómo estás?',wel:'¡Bienvenido a bordo!',
   alpha:'27 letras incluyendo la Ñ',vow:'A, E, I, O, U',syl:'BA-BE-BI · CHA-CHE · ÑA-ÑE',
   col:[['Rojo','Red'],['Azul','Blue'],['Amarillo','Yellow'],['Verde','Green'],['Blanco','White'],['Negro','Black']],
   ani:[['Perro','Dog'],['Gato','Cat'],['Pájaro','Bird'],['Pez','Fish'],['Delfín','Dolphin']],
   num:[['1','Uno'],['2','Dos'],['3','Tres'],['4','Cuatro'],['5','Cinco'],['10','Diez'],['20','Veinte'],['100','Cien']],
   math:[['1 + 1 = 2','Uno más uno igual a dos'],['5 - 2 = 3','Cinco menos dos igual a tres'],['3 × 4 = 12','Tres por cuatro igual a doce'],['10 ÷ 2 = 5','Diez entre dos igual a cinco']],
   pro:[['Yo','I'],['Tú / Usted','You'],['Él / Ella','He / She'],['Nosotros','We'],['Ellos','They']],
   gram:[['Pasado','Preparé / Serví'],['Presente','Preparo / Sirvo'],['Futuro','Prepararé / Voy a servir']],
   story:['Excelencia VIP','Cada turno es una oportunidad para crear una gran experiencia.','Every shift is a chance to create a great experience.'],
   sci:[['Sol','Sun'],['Mar','Sea'],['Viento','Wind'],['Lluvia','Rain'],['Agua','Water']],
   cult:['Hospitalidad Latina','Cercanía, energía positiva y profesionalismo a bordo.'],
   love:[['Te amo','I love you'],['Me encantas','I adore you'],['Eres increíble','You are amazing']],
   slang:[['¡Pura vida!','Todo genial'],['¡Qué chido!','Qué genial'],['¡De una!','¡Claro!']],
   bar:[['¿Con hielo grande o solo?','Large ice or neat?'],['¿Le recomiendo un Negroni?','May I recommend a Negroni?'],['¡Sale enseguida!','Coming right up!']]}
];

const SCH=[
  ['alpha','🔤','Abecedario','Letras y sonidos'],['syl','🧩','Sílabas','Bloques clave'],
  ['vow','🗣️','Vocales','Sonidos puros'],['col','🎨','Colores','Paleta visual'],
  ['ani','🐾','Animales','Fauna básica'],['num','🔢','Contar 1-100','Números y decenas'],
  ['rw','✍️','Leer y escribir','Lectura guiada'],['pro','👤','Pronombres','Yo, tú, él...'],
  ['sen','💬','Oraciones simples','Frases base'],['math','➗','Matemáticas','Sumas y cuentas'],
  ['gram','⏳','Pas-Pres-Fut','3 tiempos verbales'],['story','📖','Cuentos cortos','Lectura + voz'],
  ['sci','🌊','Ciencias','Mar, sol y clima'],['cult','🏛️','Cultura','Tradiciones reales'],
  ['adv','🚀','Avanzado','Fluidez natural'],['exam','🏆','Examen final','Quiz evaluado']
];

const VCAT=[
  ['verbs','⚡','Verbos más usados',[['Beber','Uminom','Minum','Bere','Drink','Trinken','Boire','Beber','Beber'],['Comer','Kumain','Makan','Mangiare','Eat','Essen','Manger','Comer','Comer'],['Trabajar','Magtrabaho','Kerja','Lavorare','Work','Arbeiten','Travailler','Trabalhar','Trabajar'],['Ayudar','Tumulong','Bantu','Aiutare','Help','Helfen','Aider','Ajudar','Ayudar']]],
  ['food','🍽️','Comida',[['Arroz','Kanin','Nasi','Riso','Rice','Reis','Riz','Arroz','Arroz'],['Pollo','Manok','Ayam','Pollo','Chicken','Hähnchen','Poulet','Frango','Pollo'],['Pescado','Isda','Ikan','Pesce','Fish','Fisch','Poisson','Peixe','Pescado']]],
  ['fruits','🥭','Frutas',[['Mango','Mangga','Mangga','Mango','Mango','Mango','Mangue','Manga','Mango'],['Lima','Kalamansi','Jeruk nipis','Lime','Lime','Limette','Citron vert','Limão','Lima'],['Piña','Pinya','Nanas','Ananas','Pineapple','Ananas','Ananas','Abacaxi','Piña']]],
  ['family','👨‍👩‍👧','Familia',[['Madre','Nanay','Ibu','Madre','Mother','Mutter','Mère','Mãe','Madre'],['Padre','Tatay','Ayah','Padre','Father','Vater','Père','Pai','Padre'],['Hermano','Kuya','Kakak','Fratello','Brother','Bruder','Frère','Irmão','Hermano']]],
  ['body','🧍','Cuerpo',[['Cabeza','Ulo','Kepala','Testa','Head','Kopf','Tête','Cabeça','Cabeza'],['Mano','Kamay','Tangan','Mano','Hand','Hand','Main','Mão','Mano'],['Ojos','Mata','Mata','Occhi','Eyes','Augen','Yeux','Olhos','Ojos']]],
  ['time','🕒','Tiempo / Hora',[['Ahora','Ngayon','Sekarang','Adesso','Now','Jetzt','Maintenant','Agora','Ahora'],['Hoy','Ngayong araw','Hari ini','Oggi','Today','Heute','Aujourd’hui','Hoje','Hoy'],['Noche','Gabi','Malam','Notte','Night','Nacht','Nuit','Noite','Noche']]],
  ['weather','⛅','Clima',[['Soleado','Maaraw','Cerah','Soleggiato','Sunny','Sonnig','Ensoleillé','Ensolarado','Soleado'],['Lluvia','Ulan','Hujan','Pioggia','Rain','Regen','Pluie','Chuva','Lluvia'],['Calor','Mainit','Panas','Caldo','Hot','Heiß','Chaud','Quente','Calor']]],
  ['money','💵','Dinero',[['Cuenta','Bill','Tagihan','Conto','Check','Rechnung','Addition','Conta','Cuenta'],['Precio','Presyo','Harga','Prezzo','Price','Preis','Prix','Preço','Precio'],['Propina','Tip','Tip','Mancia','Tip','Trinkgeld','Pourboire','Gorjeta','Propina']]],
  ['transport','🚢','Transporte',[['Crucero','Barko','Kapal pesiar','Nave','Cruise ship','Schiff','Paquebot','Navio','Crucero'],['Puerto','Pantalan','Pelabuhan','Porto','Port','Hafen','Port','Porto','Puerto'],['Taxi','Taksi','Taksi','Taxi','Taxi','Taxi','Taxi','Táxi','Taxi']]],
  ['emergency','🚨','Emergencia',[['¡Ayuda!','Tulong!','Tolong!','Aiuto!','Help!','Hilfe!','Au secours !','Socorro!','¡Ayuda!'],['Alergia','Allergy','Alergi','Allergia','Allergy','Allergie','Allergie','Alergia','Alergia'],['Médico','Doktor','Dokter','Dottore','Doctor','Arzt','Médecin','Médico','Médico']]],
  ['emotions','💫','Emociones',[['Feliz','Masaya','Senang','Felice','Happy','Glücklich','Heureux','Feliz','Feliz'],['Cansado','Pagod','Capek','Stanco','Tired','Müde','Fatigué','Cansado','Cansado'],['Tranquilo','Kalmado','Santai','Tranquillo','Calm','Ruhig','Calme','Tranquilo','Tranquilo']]],
  ['courtesy','🤝','Cortesía',[['Por favor','Pakiusap / Po','Tolong','Per favore','Please','Bitte','S’il vous plaît','Por favor','Por favor'],['Muchas gracias','Maraming salamat po','Terima kasih banyak','Grazie mille','Thank you so much','Vielen Dank','Merci beaucoup','Muito obrigado','Muchas gracias'],['Disculpe','Paumanhin po','Permisi','Mi scusi','Excuse me','Entschuldigung','Excusez-moi','Com licença','Disculpe']]]
];

const REAL=[
  ['greet','👋','Saludos','Buenos días, tardes y noches'],['intro','🪪','Presentarse','Nombre, país y puesto'],
  ['ask','❓','Cómo hacer una pregunta','Qué, dónde, cuándo'],['faq','💡','Preguntas frecuentes','Dudas diarias VIP'],
  ['bar','🍸','En el Bar','Cócteles, hielo y upselling'],['crew','🚢','Con compañeros (8 países)','Filipinos, Indonesios, Alemanes, Italianos, Ingleses, Franceses, Portugueses, Españoles'],
  ['love','❤️','Frases de amor / Ligar','Cumplidos y romance'],['slang','🔥','Slang en todos los idiomas','Modismos reales de calle y barco']
];
""";
  }

  private static String htmlPart4AppLogic() {
    return """
const STYLES=[['flip','Flip'],['bento','Bento'],['cyber','Cyber'],['edit','Edit']];
const TUTORS={
  TL:{n:'Prof. Maya',city:'Manila',intro:'Magandang araw! Ako si Maya, ang guro mo sa Tagalo.',ask:'Subukan mong sabihin: "Kumusta ka?"'},
  ID:{n:'Prof. Sari',city:'Bali',intro:'Halo! Saya Sari, guru bahasa Indonesia kamu.',ask:'Coba katakan: "Apa kabar?"'},
  IT:{n:'Prof. Sofía',city:'Roma',intro:'Ciao! Sono Sofía, la tua professoressa di italiano.',ask:'Prova a dire: "Ciao, come stai?"'},
  EN:{n:'Prof. Emma',city:'Londres',intro:'Hi! I am Emma, your English teacher.',ask:'Try saying: "How is it going?"'},
  DE:{n:'Prof. Lena',city:'Múnich',intro:'Hallo! Ich bin Lena, deine Deutschlehrerin.',ask:'Versuch zu sagen: "Wie geht es dir?"'},
  FR:{n:'Prof. Camille',city:'París',intro:'Bonjour ! Je suis Camille, ta professeure de français.',ask:'Essaie de dire : "Bonjour, comment ça va ?"'},
  PT:{n:'Prof. Clara',city:'Río',intro:'Olá! Eu sou a Clara, sua professora de português.',ask:'Tente dizer: "Olá, tudo bem?"'},
  ES:{n:'Prof. Nova',city:'Madrid',intro:'¡Hola! Soy Nova, tu profesora de español.',ask:'Practica diciendo: "¡Bienvenido a bordo!"'}
};
const S={l:0,tab:0,st:0,xp:BR?BR.getXp():240,dq:'',photos:[],folders:[],spk:[],chat:{},lstep:{}};

function loadF(){
  try{
    const raw=BR?BR.loadJson('folders'):localStorage.getItem('p3d_folders');
    if(raw){S.folders=JSON.parse(raw);return;}
  }catch(e){}
  S.folders=[{name:'Mi Carpeta VIP · Tagalo & Bar',lang:'🇵🇭 Tagalo',courses:[{
    title:'Turno de Barra con Compañeros',summary:'Tarjetas 3D organizadas automáticamente.',
    cards:[
      {tag:'Barra',front:'Puwede bang patulong sa yelo?',back:'¿Me ayudas con el hielo?',note:'Pronunciación: pué-de bang pa-tú-long sa yé-lo',img:''},
      {tag:'Cortesía',front:'Maraming salamat po, Kuya!',back:'¡Muchas gracias, hermano!',note:'Po + Kuya genera respeto inmediato.',img:''}
    ]}]}];
}
function saveF(){
  const str=JSON.stringify(S.folders);
  try{if(BR)BR.saveJson('folders',str);else localStorage.setItem('p3d_folders',str);}catch(e){tst('Memoria llena');}
}
let tTmr;
function tst(m){const el=document.getElementById('tst');el.textContent=m;el.classList.add('show');clearTimeout(tTmr);tTmr=setTimeout(()=>el.classList.remove('show'),2100);}
function xp(n){S.xp+=n;if(BR)BR.addXp(n);document.getElementById('xpB').textContent='⚡ '+S.xp+' XP · Offline';}
function goSofia(){if(BR)BR.closeToSofia();else tst('Modo Sofía / Gemma Local');}
function spkReg(txt,code){const i=S.spk.length;S.spk.push([txt,code||LANGS[S.l].id]);return i;}
function spkAt(i){const it=S.spk[i];if(!it)return;if(BR)BR.speak(it[0],it[1]);tst('🔊 '+it[0].slice(0,28));}
function spkSlowAt(i){const it=S.spk[i];if(!it)return;if(BR&&BR.speakSlow)BR.speakSlow(it[0],it[1]);else if(BR)BR.speak(it[0],it[1]);tst('🐢 Lento 0.75x');}
function copyTut(idx){const L=LANGS[S.l],it=S.chat[L.id]&&S.chat[L.id][idx];if(!it)return;const txt=(it.phrase||'')+(it.tr?' — '+it.tr:'');try{navigator.clipboard.writeText(txt);}catch(e){}tst('⧉ Copiado');}
function esc(x){return String(x||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');}
function theme(){
  const L=LANGS[S.l],r=document.documentElement.style;
  r.setProperty('--acc',L.acc);r.setProperty('--acc2',L.acc2);r.setProperty('--glow',L.acc+'55');accHex=L.acc;
  document.getElementById('lFl').textContent=L.flag;document.getElementById('lNm').textContent=L.short;
  document.getElementById('cSt').textContent=STYLES[S.st][1];
  document.getElementById('xpB').textContent='⚡ '+S.xp+' XP · Offline';
}
function nextCardStyle(){S.st=(S.st+1)%STYLES.length;theme();tst('Tarjetas: '+STYLES[S.st][1]);render();}

function mkCard(c,idx,code){
  const st=STYLES[S.st][0],si=spkReg(c.front,code);
  const img=c.img?'<img src="'+c.img+'" class="cimg">':'';
  const tg=esc(c.tag||LANGS[S.l].short),fr=esc(c.front),bk=esc(c.back),nt=esc(c.note||'');
  if(st==='flip'){
    const ims=c.img?'<img src="'+c.img+'" class="cimg-s">':'';
    return '<div class="flip-sc" onclick="this.firstElementChild.classList.toggle(\\'fl\\')"><div class="flip-cd">'
      +'<div class="flip-fc flip-fr"><div class="chead"><span class="ctag">'+tg+'</span><span style="font-size:10px;color:#94a3b8">↻ Girar 3D</span></div>'
      +ims+'<div class="cfr">'+fr+'</div><div class="chead"><button class="maud" onclick="event.stopPropagation();spkAt('+si+')">🔊 Oír</button><span style="font-size:11px;font-weight:800;color:var(--acc)">#'+(idx+1)+'</span></div></div>'
      +'<div class="flip-fc flip-bk"><div class="chead"><span class="eye">SIGNIFICADO</span><span style="font-size:10px;color:#cbd5e1">↻ Volver</span></div>'
      +'<div class="cbk" style="font-size:15.5px;color:#fff">'+bk+'</div><div class="cnt">'+(nt||'Toca Oír para pronunciar.')+'</div>'
      +'<div style="display:flex;justify-content:flex-end"><button class="b3d pill" onclick="event.stopPropagation();spkAt('+si+')">▶ Voz</button></div></div></div></div>';
  }
  if(st==='bento'){
    return '<div class="cbento">'+img+'<div class="chead"><span class="ctag">'+tg+'</span><button class="maud" onclick="spkAt('+si+')">🔊 Oír</button></div>'
      +'<div class="cfr">'+fr+'</div><div class="bsub"><div class="cbk">'+bk+'</div>'+(nt?'<div class="cnt">'+nt+'</div>':'')+'</div></div>';
  }
  if(st==='cyber'){
    return '<div class="ccyber">'+img+'<div class="chead"><span class="eye">◈ '+tg+'</span><button class="b3d pill" onclick="spkAt('+si+')">▶ AUDIO</button></div>'
      +'<div class="cfr">'+fr+'</div><div class="cbk" style="color:#fde047">→ '+bk+'</div>'+(nt?'<div class="cnt">'+nt+'</div>':'')+'</div>';
  }
  return '<div class="cedit">'+img+'<div class="chead" style="align-items:flex-start"><div><div class="eye" style="color:#94a3b8">'+tg+'</div>'
    +'<div class="cfr" style="font-size:15px">'+fr+'</div><div class="cbk">'+bk+'</div>'+(nt?'<div class="cnt">'+nt+'</div>':'')+'</div>'
    +'<button class="maud" onclick="spkAt('+si+')">🔊</button></div></div>';
}

function setTab(t){S.tab=t;render();}
function render(){
  S.spk=[]; theme();
  for(let i=0;i<6;i++) document.getElementById('t'+i).className='ntab'+(i===S.tab?' on':'');
  const m=document.getElementById('main'); m.scrollTop=0;
  const L=LANGS[S.l];
  if(S.tab===0){
    m.innerHTML='<div class="g3d hero"><div class="eye">'+L.flag+' CURSO ESCOLAR · 16 MÓDULOS</div><h1 class="h1">'+L.name+' de Cero a Avanzado</h1>'
      +'<p class="hp">Arrastra el fondo 3D. Incluye matemáticas en '+L.short+', ciencias, cultura de '+L.ct+' y examen final.</p>'
      +'<div class="g2" style="margin-top:10px"><button onclick="openSch(\\'math\\')" class="b3d abtn">➗ Matemáticas '+L.short+'</button>'
      +'<button onclick="setTab(3)" class="g3d abtn">🗂️ Crear Curso + Fotos</button></div></div>'
      +'<div class="g2">'+SCH.map((x,i)=>{
        const tt=x[0]==='math'?'Matemáticas en '+L.short:(x[0]==='cult'?'Cultura '+L.ct:x[2]);
        return '<button onclick="openSch(\\''+x[0]+'\\')" class="g3d mcard"><div class="mtop"><span class="mic">'+x[1]+'</span><span class="mbdg">'+(i+1)+'/16</span></div><div><div class="mtit">'+tt+'</div><div class="msub">'+x[3]+'</div></div></button>';
      }).join('')+'</div>';
  } else if(S.tab===1){
    m.innerHTML='<div class="g3d hero"><div class="eye">'+L.flag+' VOCABULARIO · 12 CARPETAS</div><h1 class="h1">Vocabulario en '+L.short+'</h1><p class="hp">Toca una carpeta para abrir tarjetas 3D con audio.</p></div>'
      +'<div class="g2">'+VCAT.map(c=>'<button onclick="openVoc(\\''+c[0]+'\\')" class="g3d rcard" style="padding:10px"><div class="ric" style="width:36px;height:36px;font-size:18px">'+c[1]+'</div><div class="rbod"><div class="mtit" style="margin:0;font-size:12px">'+c[2]+'</div><div class="msub" style="color:var(--acc)">'+c[3].length+' tarjetas ›</div></div></button>').join('')+'</div>';
  } else if(S.tab===2){
    m.innerHTML='<div class="g3d hero"><div class="eye">🌎 VIDA REAL · 8 BLOQUES</div><h1 class="h1">Bar, Compañeros y Calle</h1><p class="hp">Saludos, bar, compañeros de 8 países, amor/ligar y slang en todos los idiomas.</p></div>'
      +'<div class="stk">'+REAL.map(b=>'<button onclick="openReal(\\''+b[0]+'\\')" class="g3d rcard"><div class="ric">'+b[1]+'</div><div class="rbod"><div class="mtit" style="margin:0">'+b[2]+'</div><div class="msub">'+b[3]+'</div></div><span class="rarr">›</span></button>').join('')+'</div>';
  } else if(S.tab===3){
    m.innerHTML='<div class="g3d hero"><div class="eye">🗂️ CREADOR DE CURSOS CON FOTOS</div><h1 class="h1">Tus Carpetas Personalizadas</h1>'
      +'<p class="hp">Sube fotos ilustradas y pega textos para organizarlos en un curso profesional con tarjetas 3D.</p>'
      +'<button onclick="openCreator()" class="b3d abtn wf" style="margin-top:10px">＋ Crear Carpeta · Fotos y Textos</button></div>'
      +'<div class="stk">'+S.folders.map((f,fi)=>'<div class="g3d hero" style="padding:12px"><div class="chead" style="margin-bottom:7px"><div><div class="eye">📁 '+esc(f.lang)+'</div><div class="mtit" style="margin-top:2px;font-size:14.5px">'+esc(f.name)+'</div></div><button onclick="delF('+fi+')" class="maud" style="color:#fda4af">Borrar</button></div><div class="stk">'
      +f.courses.map((c,ci)=>'<button onclick="openCC('+fi+','+ci+')" class="rcard" style="background:rgba(255,255,255,.06);border:1px solid rgba(255,255,255,.1);padding:9px 11px"><div class="rbod"><div class="mtit" style="margin:0">✦ '+esc(c.title)+'</div><div class="msub">'+c.cards.length+' tarjetas</div></div><span class="b3d pill">Abrir</span></button>').join('')+'</div></div>').join('')+'</div>';
  } else if(S.tab===4){
    const si=spkReg(L.bar[0][0],L.id);
    m.innerHTML='<div class="g3d hero"><div class="eye" style="color:#fde047">✨ FRASE DEL DÍA · '+L.flag+' '+L.short+'</div><div class="cfr">«'+esc(L.bar[0][0])+'»</div><div class="cbk">'+esc(L.bar[0][1])+'</div><button onclick="spkAt('+si+')" class="b3d abtn" style="margin-top:9px">🔊 Escuchar frase</button></div>'
      +'<div class="g3d hero"><div class="eye">📖 DICCIONARIO ('+L.short+')</div><input class="finp" style="margin-top:7px" placeholder="Buscar palabra..." value="'+esc(S.dq)+'" oninput="S.dq=this.value;rDict()"><div id="dBox" class="stk" style="margin-top:8px"></div></div>'
      +'<div class="g2"><button onclick="openQuiz()" class="g3d mcard"><span class="mic">🎮</span><div><div class="mtit">Juegos / Quiz 3D</div><div class="msub">Adivina y gana XP</div></div></button>'
      +'<button onclick="openChal()" class="g3d mcard"><span class="mic">🔥</span><div><div class="mtit">Reto Diario</div><div class="msub">Misión +50 XP</div></div></button></div>';
    rDict();
  } else {
    renderTutor(m);
  }
}

function renderTutor(m){
  const L=LANGS[S.l], T=TUTORS[L.id]||TUTORS.IT, tn=T.n;
  if(!S.chat[L.id]){
    S.chat[L.id]=[{u:false,
      phrase:T.intro,
      tr:'¡Hola! Soy '+tn+' ('+L.name+' · '+T.city+').',
      exp:'Voy a enseñarte '+L.name+' paso a paso en su propio idioma:\\n1) Toca "🎓 Siguiente Lección" para tomar tu clase guiada (8 lecciones completas).\\n2) Escríbeme cualquier palabra, frase o tema (verbos, números, bar, amor, slang) y te respondo en '+L.short+' con explicación.\\n3) '+T.ask+' (toca ▶ para oírme o 🐢 lento 0.75x).'}];
  }
  const hist=S.chat[L.id], step=(S.lstep[L.id]||0)%8;
  m.innerHTML='<div class="tchat-wrap">'
    +'<div class="tchips" style="padding:2px 0 4px">'
    +LANGS.map((lg,i)=>{
      const tt=(TUTORS[lg.id]||TUTORS.IT).n.replace('Prof. ','');
      return '<button onclick="S.l='+i+';render();tst(\\''+lg.flag+' '+tt+' · '+lg.short+'\\')" class="'+(i===S.l?'b3d':'g3d')+' pill" style="flex-shrink:0">'+lg.flag+' '+tt+'</button>';
    }).join('')
    +'</div>'
    +'<div class="g3d tchat-head">'
    +'<div class="tava">'+L.flag+'</div>'
    +'<div style="flex:1;min-width:0"><div class="mtit" style="margin:0;font-size:14.5px">'+tn+' · '+L.short+'</div>'
    +'<div class="msub" style="margin-top:1px;color:var(--acc)">● MOTOR-'+L.id+' activo · Lección '+(step+1)+'/8</div></div>'
    +'<button onclick="clearTut()" class="tact-btn" title="Reiniciar clase">↺</button>'
    +'<button onclick="goSofia()" class="b3d pill" style="padding:5px 9px">🧠 Gemma</button>'
    +'</div>'
    +'<div id="tList" class="tchat-list">'
    +hist.map((it,idx)=>{
      if(it.u) return '<div class="tmsg-u">'+esc(it.txt)+'</div>';
      const si=spkReg(it.phrase||'',L.id);
      return '<div class="tbub-ai">'
        +'<div class="tbub-who"><span>'+L.flag+' '+tn+' · '+L.short+'</span><span style="color:#94a3b8">Profesora</span></div>'
        +(it.phrase?'<div class="tbub-phrase">'+esc(it.phrase)+'</div>':'')
        +(it.tr?'<div class="tbub-tr">'+esc(it.tr)+'</div>':'')
        +(it.exp?'<div class="tbub-exp">'+esc(it.exp)+'</div>':'')
        +'<div class="tact-row">'
        +'<button class="tact-btn" onclick="spkAt('+si+')" title="Oír">▶</button>'
        +'<button class="tact-btn" onclick="spkSlowAt('+si+')" title="Lento 0.75x">🐢</button>'
        +'<button class="tact-btn" onclick="explainMore('+idx+')" title="Explicar mejor">✦</button>'
        +'<button class="tact-btn" onclick="copyTut('+idx+')" title="Copiar">⧉</button>'
        +'<button class="tact-btn del" onclick="delTut('+idx+')" title="Borrar">✕</button>'
        +'</div></div>';
    }).join('')
    +'</div>'
    +'<div class="tchips">'
    +'<button onclick="teachNextLesson()" class="b3d pill" style="flex-shrink:0">🎓 Siguiente Lección</button>'
    +'<button onclick="quickTut(\\'saludo\\')" class="g3d pill" style="flex-shrink:0">👋 Saludos</button>'
    +'<button onclick="quickTut(\\'gram\\')" class="g3d pill" style="flex-shrink:0">⏳ Gramática</button>'
    +'<button onclick="quickTut(\\'bar\\')" class="g3d pill" style="flex-shrink:0">🍸 Bar VIP</button>'
    +'<button onclick="quickTut(\\'love\\')" class="g3d pill" style="flex-shrink:0">❤️ Amor</button>'
    +'<button onclick="quickTut(\\'slang\\')" class="g3d pill" style="flex-shrink:0">🔥 Slang</button>'
    +'<button onclick="quickTut(\\'math\\')" class="g3d pill" style="flex-shrink:0">➗ Mate</button>'
    +'</div>'
    +'<div class="g3d tcomp">'
    +'<div class="tbar" style="margin-top:0"><input id="tutInp" class="finp" placeholder="Pregunta a '+tn+' en '+L.short+' o español..." onkeydown="if(event.key===\\'Enter\\')sendTut(false)">'
    +'<button onclick="sendTut(false)" class="b3d abtn" style="flex-shrink:0;padding:10px 14px">➤</button></div>'
    +'<button onclick="sendTut(true)" class="g3d abtn wf" style="padding:7px;font-size:11px;color:var(--acc)">🧠 Preguntar a '+tn+' con Gemma Local</button>'
    +'</div></div>';
  setTimeout(()=>{const tl=document.getElementById('tList');if(tl)tl.scrollTop=tl.scrollHeight;},30);
}

function clearTut(){const L=LANGS[S.l];delete S.chat[L.id];S.lstep[L.id]=0;tst('Clase reiniciada');render();}
function delTut(idx){const L=LANGS[S.l];if(S.chat[L.id]){S.chat[L.id].splice(idx,1);render();}}

function teachNextLesson(){
  const L=LANGS[S.l], T=TUTORS[L.id]||TUTORS.IT;
  const st=(S.lstep[L.id]||0)%8;
  S.lstep[L.id]=st+1;
  const lessons=[
    {phrase:L.greet+' '+L.wel,tr:'Lección 1/8 · Saludos y Cortesía en '+L.name,exp:'• Saludo: '+L.greet+'\\n• Bienvenida: '+L.wel+'\\n• Regla cultural: '+L.cult[1]+'\\n\\n👉 Práctica: Toca ▶, repítelo en voz alta y luego toca "🎓 Siguiente Lección".'},
    {phrase:L.vow,tr:'Lección 2/8 · Abecedario y Vocales ('+L.short+')',exp:'• Alfabeto: '+L.alpha+'\\n• Sílabas clave: '+L.syl+'\\n\\n👉 Práctica: Escucha con 🐢 (0.75x) para fijar los sonidos base.'},
    {phrase:L.pro.map(p=>p[0]).join(' · '),tr:'Lección 3/8 · Pronombres Personales',exp:L.pro.map(p=>'• '+p[0]+' = '+p[1]).join('\\n')+'\\n\\n👉 Práctica: Combina tu pronombre con un saludo en '+L.short+'.'},
    {phrase:L.gram[1][1],tr:'Lección 4/8 · Pasado, Presente y Futuro',exp:'• Pasado: '+L.gram[0][1]+'\\n• Presente: '+L.gram[1][1]+'\\n• Futuro: '+L.gram[2][1]+'\\n\\n👉 Práctica: Observa cómo cambia la acción en los 3 tiempos.'},
    {phrase:L.num.slice(0,5).map(n=>n[1]).join(', '),tr:'Lección 5/8 · Números y Matemáticas en '+L.short,exp:'• Números: '+L.num.map(n=>n[0]+'='+n[1]).join(' · ')+'\\n• Operaciones:\\n'+L.math.map(x=>'  '+x[0]+' → '+x[1]).join('\\n')},
    {phrase:L.bar[0][0],tr:'Lección 6/8 · Servicio en el Bar VIP',exp:L.bar.map(b=>'• '+b[0]+' → '+b[1]).join('\\n')+'\\n\\n👉 Práctica: Úsalo hoy en tu turno con confianza.'},
    {phrase:L.col.slice(0,4).map(c=>c[0]).join(' · '),tr:'Lección 7/8 · Colores, Naturaleza y Lectura',exp:'• Colores: '+L.col.map(c=>c[0]+'='+c[1]).join(', ')+'\\n• Historia corta: '+L.story[1]+'\\n• Traducción: '+L.story[2]},
    {phrase:L.slang[0][0]+' · '+L.love[0][0],tr:'Lección 8/8 · Fluidez, Amor y Slang Real',exp:'• Amor: '+L.love.map(x=>x[0]+' ('+x[1]+')').join(' · ')+'\\n• Slang de '+L.ct+': '+L.slang.map(x=>x[0]+'='+x[1]).join(' · ')+'\\n\\n🎉 ¡Completaste el ciclo de 8 lecciones con '+T.n+'!'}
  ];
  S.chat[L.id].push({u:false,...lessons[st]});
  xp(15); render();
}

function explainMore(idx){
  const L=LANGS[S.l], tn=(TUTORS[L.id]||TUTORS.IT).n;
  const it=S.chat[L.id]&&S.chat[L.id][idx]; if(!it)return;
  S.chat[L.id].push({u:false,
    phrase:it.phrase,
    tr:'Explicación detallada de '+tn+':',
    exp:'1) Significado: '+(it.tr||'Frase práctica en '+L.name)+'.\\n2) Cómo pronunciarlo: toca 🐢 para escucharlo lento (0.75x) y repítelo en voz alta.\\n3) Gramática clave: '+L.gram[1][1]+'.\\n4) Tip cultural: '+L.cult[1]});
  xp(5); render();
}

function quickTut(k){
  const L=LANGS[S.l];
  let phrase=L.bar[0][0], tr=L.bar[0][1], exp='También puedes decir:\\n• '+L.bar[1][0]+' → '+L.bar[1][1]+'\\n• '+L.bar[2][0]+' → '+L.bar[2][1];
  if(k==='saludo'){phrase=L.greet+' '+L.wel;tr='¡Hola! ¿Cómo estás? ¡Bienvenido!';exp='Cómo usarlo: úsalo al recibir huéspedes o saludar compañeros.\\nTip cultural: '+L.cult[1];}
  else if(k==='gram'){phrase=L.gram[1][1];tr='Tiempos verbales en '+L.short+':';exp='• Pasado: '+L.gram[0][1]+'\\n• Presente: '+L.gram[1][1]+'\\n• Futuro: '+L.gram[2][1];}
  else if(k==='love'){phrase=L.love[0][0];tr=L.love[0][1];exp='Más frases de amor/ligar:\\n'+L.love.map(x=>'• '+x[0]+' → '+x[1]).join('\\n');}
  else if(k==='slang'){phrase=L.slang[0][0]+' · '+L.slang[1][0];tr=L.slang[0][1]+' / '+L.slang[1][1];exp='Slang real de '+L.ct+':\\n'+L.slang.map(x=>'• '+x[0]+' = '+x[1]).join('\\n');}
  else if(k==='math'){phrase=L.math[0][1];tr='Matemáticas en '+L.short+':';exp=L.math.map(x=>'• '+x[0]+' → '+x[1]).join('\\n');}
  S.chat[L.id].push({u:false,phrase,tr,exp});
  xp(5); render();
}

const PHRASES_8=[
  [['buenos dias','buen dia'],['Magandang umaga!','Selamat pagi!','Buongiorno!','Good morning!','Guten Morgen!','Bonjour !','Bom dia!','¡Buenos días!'],'Buenos días','En Tagalo agrega "po" para respeto: Magandang umaga po!'],
  [['buenas tardes'],['Magandang hapon!','Selamat sore!','Buon pomeriggio!','Good afternoon!','Guten Tag!','Bon après-midi !','Boa tarde!','¡Buenas tardes!'],'Buenas tardes','Se usa desde el mediodía hasta el atardecer.'],
  [['buenas noches'],['Magandang gabi!','Selamat malam!','Buonasera! / Buonanotte!','Good evening! / Good night!','Guten Abend! / Gute Nacht!','Bonsoir ! / Bonne nuit !','Boa noite!','¡Buenas noches!'],'Buenas noches','Ideal para recibir huéspedes en el turno de noche.'],
  [['como estas','que tal','como te va'],['Kumusta ka?','Apa kabar?','Come stai?','How are you?','Wie geht es dir?','Comment ça va ?','Tudo bem?','¿Cómo estás?'],'¿Cómo estás?','Formal: Kumusta po kayo? (TL) · Come sta? (IT) · Wie geht es Ihnen? (DE).'],
  [['bien gracias','estoy bien','muy bien'],['Mabuti naman, salamat!','Baik, terima kasih!','Bene, grazie!','I am fine, thank you!','Mir geht es gut, danke!','Ça va bien, merci !','Tudo bem, obrigado!','¡Bien, gracias!'],'Bien, gracias','Respuesta natural al saludo diario.'],
  [['muchas gracias','gracias'],['Maraming salamat po!','Terima kasih banyak!','Grazie mille!','Thank you so much!','Vielen Dank!','Merci beaucoup !','Muito obrigado!','¡Muchas gracias!'],'Muchas gracias','En portugués: obrigado (hombre) / obrigada (mujer).'],
  [['de nada','por nada'],['Walang anuman!','Sama-sama!','Prego! / Figurati!','You are welcome!','Gern geschehen!','De rien !','De nada!','¡De nada!'],'De nada','Muy útil después de servir una bebida.'],
  [['por favor'],['Pakiusap / ... po','Tolong / Silakan','Per favore','Please','Bitte','S’il vous plaît','Por favor','Por favor'],'Por favor','Hace cualquier petición más amable.'],
  [['perdon','lo siento','disculpa','disculpe','permiso'],['Pasensya na po / Makikiraan po','Maaf / Permisi','Mi scusi / Scusa','Excuse me / Sorry','Entschuldigung','Excusez-moi / Pardon','Com licença / Desculpe','Disculpe / Perdón'],'Disculpe / Perdón','Úsalo al pasar detrás en la barra o pedir paso.'],
  [['adios','hasta luego','hasta manana','chao','nos vemos'],['Paalam! / Kita tayo bukas!','Sampai jumpa besok!','Arrivederci! / A domani!','Goodbye! / See you tomorrow!','Tschüss! / Bis morgen!','Au revoir ! / À demain !','Tchau! / Até amanhã!','¡Adiós! / ¡Hasta mañana!'],'Adiós / Hasta mañana','Despedida amistosa para compañeros y huéspedes.'],
  [['me llamo','mi nombre','como te llamas'],['Ako si German. Ano ang pangalan mo?','Nama saya German. Siapa nama kamu?','Mi chiamo German. Come ti chiami?','My name is German. What is your name?','Ich heiße German. Wie heißt du?','Je m’appelle German. Comment tu t’appelles ?','Meu nome é German. Qual é o seu nome?','Me llamo German. ¿Cómo te llamas?'],'Presentación (Me llamo...)','Cambia el nombre si quieres practicar con otro.'],
  [['no entiendo','despacio','repite'],['Hindi ko maintindihan. Dahan-dahan po.','Saya tidak mengerti. Pelan-pelan ya.','Non capisco. Più lentamente, per favore.','I do not understand. Speak slowly, please.','Ich verstehe nicht. Langsamer, bitte.','Je ne comprends pas. Plus lentement, SVP.','Não entendo. Mais devagar, por favor.','No entiendo. Más despacio, por favor.'],'No entiendo / Más despacio','Frase salvavidas cuando alguien habla muy rápido.'],
  [['cuanto cuesta','precio','la cuenta'],['Magkano ito? / Ang bill po.','Berapa harganya? / Minta tagihan.','Quanto costa? / Il conto, per favore.','How much is this? / The check, please.','Wie viel kostet das? / Die Rechnung, bitte.','Combien ça coûte ? / L’addition, SVP.','Quanto custa? / A conta, por favor.','¿Cuánto cuesta? / La cuenta, por favor.'],'¿Cuánto cuesta? / La cuenta','Clave para compras y servicio en barra.'],
  [['bano','donde esta el bano'],['Nasaan ang banyo?','Di mana toiletnya?','Dov’è il bagno?','Where is the restroom?','Wo ist die Toilette?','Où sont les toilettes ?','Onde fica o banheiro?','¿Dónde está el baño?'],'¿Dónde está el baño?','Pregunta muy frecuente de los huéspedes.'],
  [['agua','tengo sed'],['Tubig / Gusto ko ng tubig.','Air / Saya mau air minum.','Acqua / Vorrei dell’acqua.','Water / I would like some water.','Wasser / Ich hätte gern Wasser.','Eau / Je voudrais de l’eau.','Água / Quero água, por favor.','Agua / Quisiera agua.'],'Agua','Pídela fría o sin gas según el idioma.'],
  [['hielo'],['Yelo / Gusto mo ba ng yelo?','Es batu / Mau pakai es batu?','Ghiaccio / Con ghiaccio?','Ice / With ice or neat?','Eis / Mit Eis oder ohne Eis?','Glaçons / Avec glaçons ?','Gelo / Com gelo ou sem gelo?','Hielo / ¿Con hielo?'],'Hielo','Frase diaria indispensable en el bar.'],
  [['cerveza','vino','cafe'],['Serbesa · Alak · Kape','Bir · Anggur · Kopi','Birra · Vino · Caffè','Beer · Wine · Coffee','Bier · Wein · Kaffee','Bière · Vin · Café','Cerveja · Vinho · Café','Cerveza · Vino · Café'],'Cerveza · Vino · Café','Las 3 bebidas más pedidas a bordo.'],
  [['salud','brindis'],['Mabuhay! / Tagay!','Bersulang!','Cin cin! / Alla salute!','Cheers!','Prost! / Zum Wohl!','Santé !','Saúde!','¡Salud!'],'¡Salud! (Brindis)','Perfecto para brindar con huéspedes y amigos.'],
  [['tengo hambre','hambre','vamos a comer'],['Gutom na ako / Kumain tayo!','Saya lapar / Ayo makan!','Ho fame / Mangiamo!','I am hungry / Let’s eat!','Ich habe Hunger / Essen wir!','J’ai faim / On mange !','Estou com fome / Vamos comer!','Tengo hambre / ¡Vamos a comer!'],'Tengo hambre / Vamos a comer','Muy útil para el crew mess con compañeros.'],
  [['te amo','te quiero'],['Mahal kita!','Aku cinta kamu!','Ti amo!','I love you!','Ich liebe dich!','Je t’aime !','Eu te amo!','¡Te amo!'],'Te amo','Dilo con calma y buena entonación.'],
  [['te extrano','me haces falta'],['Namimiss kita!','Aku kangen kamu!','Mi manchi!','I miss you!','Ich vermisse dich!','Tu me manques !','Sinto sua falta!','¡Te extraño!'],'Te extraño','Muy usado en mensajes y despedidas.'],
  [['hermosa','guapa','linda','bonita'],['Ang ganda mo!','Kamu cantik sekali!','Sei bellissima!','You are gorgeous!','Du bist wunderschön!','Tu es magnifique !','Você é linda!','¡Eres hermosa!'],'Eres hermosa / linda','Cumplido directo y natural.'],
  [['ayuda','ayudame'],['Tulong! / Puwede bang patulong?','Tolong! / Bisa bantu saya?','Aiuto! / Può aiutarmi?','Help! / Can you help me?','Hilfe! / Können Sie mir helfen?','Au secours ! / Pouvez-vous m’aider ?','Socorro! / Pode me ajudar?','¡Ayuda! / ¿Me ayudas?'],'Ayuda / ¿Me ayudas?','Sirve tanto para trabajo en equipo como emergencias.'],
  [['cansado','descansar','trabajo'],['Pagod na ako / Trabaho','Saya capek / Kerja','Sono stanco / Lavoro','I am tired / Work','Ich bin müde / Arbeit','Je suis fatigué / Travail','Estou cansado / Trabalho','Estoy cansado / Trabajo'],'Estoy cansado / Trabajo','Vocabulario diario después del turno.'],
  [['amigo','hermano','hermana'],['Kaibigan · Kuya · Ate','Teman · Mas · Mbak','Amico · Fratello · Sorella','Friend · Brother · Sister','Freund · Bruder · Schwester','Ami · Frère · Sœur','Amigo · Irmão · Irmã','Amigo · Hermano · Hermana'],'Amigo / Hermano / Hermana','En Filipinas "Kuya/Ate" y en Indonesia "Mas/Mbak" son señal de respeto.'],
  [['si y no','como se dice si','como se dice no'],['Oo (Opo) / Hindi (Hindi po)','Ya / Tidak','Sì / No','Yes / No','Ja / Nein','Oui / Non','Sim / Não','Sí / No'],'Sí / No','Respuestas básicas afirmativa y negativa.']
];

function normQ(s){
  return String(s||'').toLowerCase()
    .normalize('NFD').replace(/[\\u0300-\\u036f]/g,'')
    .replace(/[^a-z0-9\\s]/g,' ').replace(/\\s+/g,' ').trim();
}

function sendTut(useGemma){
  const inp=document.getElementById('tutInp');
  const q=(inp?inp.value:'').trim();
  if(!q){tst('Escribe una pregunta primero');return;}
  const L=LANGS[S.l], T=TUTORS[L.id]||TUTORS.IT, tn=T.n;
  if(useGemma){
    if(BR&&BR.askGemmaForLang){BR.askGemmaForLang(L.id,q);return;}
    const p='Eres '+tn+', profesora nativa de '+L.name+'. Enséñame en '+L.name+' con traducción al español, pronunciación fonética fácil y 1 mini-ejercicio para practicar: '+q;
    if(BR){BR.askGemma(p);return;}
    tst('Abriendo Gemma...'); return;
  }
  S.chat[L.id].push({u:true,txt:q});
  const qn=normQ(q);
  if(qn.includes('leccion')||qn.includes('clase')||qn.includes('empez')){
    teachNextLesson(); return;
  }
  if(BR&&BR.askLanguageEngine){
    try{
      const res=JSON.parse(BR.askLanguageEngine(L.id,q));
      if(res&&(res.found||res.tr)){
        S.chat[L.id].push({u:false,phrase:res.phrase||'',tr:res.tr||'',exp:res.exp||''});
        xp(10); render(); return;
      }
    }catch(e){}
  }
  const cq=qn
    .replace(/^(como se dic[e3]|como se dis[e3]|como se escribe|como digo|que significa|traduce|traducir|dime|ensename)\\s+/,'')
    .replace(/\\s+(en\\s+)?(tagalo|filipino|indonesio|italiano|ingles|aleman|frances|portugues|espanol)$/,'')
    .trim();

  const pHit=PHRASES_8.find(p=>p[0].some(k=>qn.includes(k)||cq===k));
  const dHit=!pHit&&cq.length>=2?allD().find(x=>{
    const fb=normQ(x.f), bb=normQ(x.b);
    return bb.includes(cq)||fb.includes(cq)||(cq.length>=3&&(qn.includes(bb)||qn.includes(fb)));
  }):null;

  let msg;
  if(pHit){
    const ans=pHit[1][S.l]||pHit[1][0];
    msg={phrase:ans,
      tr:'«'+pHit[2]+'» en '+L.name+' se dice así:',
      exp:'• Frase exacta: '+ans+'\\n• Tip de '+tn+': '+pHit[3]+'\\n👉 Toca ▶ para escucharla normal o 🐢 para oírla despacio (0.75x).'};
  } else if(dHit){
    msg={phrase:dHit.f,
      tr:'«'+dHit.b+'» en '+L.short+' se dice: '+dHit.f+' ('+dHit.t+')',
      exp:'• Palabra / frase: '+dHit.f+' = '+dHit.b+'\\n• Ejemplo en contexto: '+L.bar[0][0]+' ('+L.bar[0][1]+')\\n👉 Toca ▶ para oírlo o 🐢 lento.'};
  } else if(qn.includes('leccion')||qn.includes('clase')||qn.includes('empez')||qn.includes('aprender')){
    teachNextLesson(); return;
  } else if(qn.includes('explic')||qn.includes('ecplic')||qn.includes('como funciona')||qn.includes('por que')){
    const prev=[...S.chat[L.id]].reverse().find(x=>!x.u&&x.phrase);
    const ref=prev?prev.phrase:L.greet;
    msg={phrase:ref,tr:'Te lo explico claro paso a paso:',
      exp:'1) En '+L.name+', esta frase se usa tal cual en conversación diaria.\\n2) Pronombres clave: '+L.pro.slice(0,4).map(p=>p[0]+'='+p[1]).join(', ')+'.\\n3) Tiempos verbales:\\n• Pasado: '+L.gram[0][1]+'\\n• Presente: '+L.gram[1][1]+'\\n• Futuro: '+L.gram[2][1]+'\\n4) Toca 🐢 para oírla lento o 🧠 Gemma para más ejemplos.'};
  } else if(qn.includes('numer')||qn.includes('contar')||qn.includes('mate')){
    msg={phrase:L.num.slice(0,5).map(n=>n[1]).join(', '),tr:'Números y cuentas en '+L.short+':',
      exp:L.num.map(n=>'• '+n[0]+' = '+n[1]).join('  |  ')+'\\n\\nMatemáticas:\\n'+L.math.map(x=>'• '+x[0]+' → '+x[1]).join('\\n')};
  } else if(qn.includes('verb')||qn.includes('gram')||qn.includes('pasado')||qn.includes('futuro')||qn.includes('presente')){
    msg={phrase:L.gram[1][1],tr:'Clase de verbos y tiempos en '+L.short+':',
      exp:'• Pasado: '+L.gram[0][1]+'\\n• Presente: '+L.gram[1][1]+'\\n• Futuro: '+L.gram[2][1]+'\\n• Pronombres: '+L.pro.map(p=>p[0]+' ('+p[1]+')').join(', ')};
  } else if(qn.includes('amor')||qn.includes('ligar')){
    msg={phrase:L.love[0][0],tr:L.love[0][1],exp:'Otras frases románticas:\\n'+L.love.map(x=>'• '+x[0]+' → '+x[1]).join('\\n')};
  } else if(qn.includes('bar')||qn.includes('bebida')||qn.includes('trago')){
    msg={phrase:L.bar[0][0],tr:L.bar[0][1],exp:'Más frases de barra:\\n• '+L.bar[1][0]+' → '+L.bar[1][1]+'\\n• '+L.bar[2][0]+' → '+L.bar[2][1]};
  } else if(qn.includes('slang')||qn.includes('calle')||qn.includes('modismo')){
    msg={phrase:L.slang[0][0]+' · '+L.slang[1][0],tr:L.slang[0][1]+' / '+L.slang[1][1],exp:L.slang.map(x=>'• '+x[0]+' = '+x[1]).join('\\n')};
  } else if(qn==='hola'||qn==='saludo'||qn==='saludos'){
    msg={phrase:L.greet+' '+L.wel,tr:'¡Hola! Soy '+tn+' ('+L.name+').',exp:'• Saludo diario: '+L.greet+'\\n• Bienvenida: '+L.wel+'\\n• Pregúntame cómo se dice cualquier frase (ej. "buenos días", "gracias", "la cuenta") o toca "🎓 Siguiente Lección".'};
  } else {
    msg={phrase:L.greet,tr:'No tengo "'+q+'" en el diccionario rápido offline:',
      exp:'Toca el botón azul de abajo "🧠 Preguntar a '+tn+' con Gemma Local" para que la IA te traduzca y explique "'+q+'" al instante en '+L.name+'.'};
  }
  S.chat[L.id].push({u:false,...msg});
  xp(10); render();
}

function openSch(id){
  const L=LANGS[S.l]; let t='',cs=[];
  if(id==='alpha'){t='Abecedario';cs=[{tag:'Letras',front:L.alpha,back:'Sonidos clave'}];}
  else if(id==='syl'){t='Sílabas';cs=[{tag:'Sílabas',front:L.syl,back:'Bloques de lectura'}];}
  else if(id==='vow'){t='Vocales';cs=[{tag:'Vocales',front:L.vow,back:'Pronunciación pura'}];}
  else if(id==='col'){t='Colores';cs=L.col.map(x=>({tag:'Color',front:x[0],back:x[1]}));}
  else if(id==='ani'){t='Animales';cs=L.ani.map(x=>({tag:'Animal',front:x[0],back:x[1]}));}
  else if(id==='num'){t='Contar 1-100';cs=L.num.map(x=>({tag:'N° '+x[0],front:x[1],back:'Número '+x[0]}));}
  else if(id==='rw'){t='Leer y escribir';cs=[{tag:'Lectura 1',front:L.greet,back:'Saludo'},{tag:'Lectura 2',front:L.wel,back:'Bienvenida'}];}
  else if(id==='pro'){t='Pronombres';cs=L.pro.map(x=>({tag:'Pronombre',front:x[0],back:x[1]}));}
  else if(id==='sen'){t='Oraciones';cs=L.bar.map(x=>({tag:'Oración',front:x[0],back:x[1]}));}
  else if(id==='math'){t='Matemáticas en '+L.short;cs=L.math.map(x=>({tag:x[0],front:x[1],back:x[0]}));}
  else if(id==='gram'){t='Pasado-Presente-Futuro';cs=L.gram.map(x=>({tag:x[0],front:x[1],back:'Tiempo '+x[0]}));}
  else if(id==='story'){t='Cuento Corto';cs=[{tag:L.story[0],front:L.story[1],back:L.story[2]}];}
  else if(id==='sci'){t='Ciencias';cs=L.sci.map(x=>({tag:'Ciencias',front:x[0],back:x[1]}));}
  else if(id==='cult'){t='Cultura '+L.ct;cs=[{tag:L.cult[0],front:L.wel,back:L.cult[0],note:L.cult[1]}];}
  else if(id==='adv'){t='Conversación Avanzada';cs=[...L.bar,...L.slang.slice(0,2)].map(x=>({tag:'Avanzado',front:x[0],back:x[1]}));}
  else if(id==='exam'){openQuiz();return;}
  xp(15);
  openM('ESCOLAR · '+L.flag+' '+L.short,t,cs.map((c,i)=>mkCard(c,i)).join(''),
    '<button onclick="nextCardStyle();openSch(\\''+id+'\\')" class="g3d abtn">✦ Tarjeta</button><button onclick="closeM()" class="b3d abtn">Listo</button>');
}

function openVoc(id){
  const L=LANGS[S.l],cat=VCAT.find(x=>x[0]===id); if(!cat)return;
  const col=S.l+1,cs=cat[3].map(r=>({tag:cat[2],front:r[col]||r[1],back:r[0]}));
  xp(10);
  openM('VOCABULARIO · '+L.flag+' '+L.short,cat[1]+' '+cat[2],cs.map((c,i)=>mkCard(c,i)).join(''),
    '<button onclick="nextCardStyle();openVoc(\\''+id+'\\')" class="g3d abtn">✦ Tarjeta</button><button onclick="closeM()" class="b3d abtn">Cerrar</button>');
}

function openReal(id){
  const L=LANGS[S.l]; let t='',h='';
  if(id==='greet'){t='Saludos';h=[{tag:'Saludo',front:L.greet,back:'¡Hola!'},{tag:'Bienvenida',front:L.wel,back:'¡Bienvenido!'}].map((c,i)=>mkCard(c,i)).join('');}
  else if(id==='intro'){t='Presentarse';h=mkCard({tag:'Presentación',front:L.greet+' — German (Bar)',back:'Presentación a bordo',note:L.cult[1]},0);}
  else if(id==='ask'||id==='faq'||id==='bar'){t=id==='bar'?'En el Bar':'Preguntas Reales';h=L.bar.map((b,i)=>mkCard({tag:'Bar',front:b[0],back:b[1]},i)).join('');}
  else if(id==='crew'){t='Compañeros (8 Países)';h=LANGS.map((lg,i)=>mkCard({tag:lg.flag+' '+lg.name,front:lg.greet+' · '+lg.slang[0][0],back:'Expresión: '+lg.slang[0][1],note:lg.cult[1]},i,lg.id)).join('');}
  else if(id==='love'){t='Amor / Ligar';h=L.love.map((x,i)=>mkCard({tag:'❤️ Romance',front:x[0],back:x[1]},i)).join('');}
  else if(id==='slang'){t='Slang Mundial';h=LANGS.map((lg,i)=>mkCard({tag:lg.flag+' '+lg.short,front:lg.slang.map(s=>s[0]).join(' · '),back:lg.slang.map(s=>s[0]+'='+s[1]).join(' | ')},i,lg.id)).join('');}
  xp(15);
  openM('VIDA REAL · '+L.flag+' '+L.short,t,h,
    '<button onclick="nextCardStyle();openReal(\\''+id+'\\')" class="g3d abtn">✦ Tarjeta</button><button onclick="closeM()" class="b3d abtn">Cerrar</button>');
}

function delF(i){S.folders.splice(i,1);saveF();tst('Carpeta borrada');render();}
function openCC(fi,ci){
  const f=S.folders[fi],c=f&&f.courses[ci]; if(!c)return;
  openM('📁 '+f.name,c.title,'<div class="bsub" style="margin:0;font-size:12px">'+esc(c.summary)+'</div>'+c.cards.map((k,i)=>mkCard(k,i)).join(''),
    '<button onclick="nextCardStyle();openCC('+fi+','+ci+')" class="g3d abtn">✦ Tarjeta</button><button onclick="closeM()" class="b3d abtn">Cerrar</button>');
}
function openCreator(){
  S.photos=[]; const L=LANGS[S.l];
  const h='<div><label class="flbl">1. Nombre de tu carpeta</label><input id="iFn" class="finp" placeholder="Ej: Mi Curso Ilustrado"></div>'
    +'<div><label class="flbl">2. Fotos ilustradas</label><label class="uzone"><span style="font-size:22px">🖼️</span><span style="font-size:12px;font-weight:800;margin-top:3px">Subir fotos ilustradas</span><input type="file" accept="image/*" multiple style="display:none" onchange="onPh(this)"></label><div id="pStr" class="pstrip"></div></div>'
    +'<div><label class="flbl">3. Textos del curso (1 frase por línea)</label><textarea id="iTx" rows="4" class="farea" placeholder="Kumusta ka - ¿Cómo estás?&#10;Salamat po - Muchas gracias"></textarea></div>';
  openM('CREADOR · '+L.flag+' '+L.short,'Nuevo Curso Personalizado',h,
    '<button onclick="closeM()" class="g3d abtn">Cancelar</button><button onclick="buildC()" class="b3d abtn">✨ Organizar Curso</button>');
}
function onPh(inp){
  Array.from(inp.files||[]).forEach(f=>{const r=new FileReader();r.onload=e=>{S.photos.push(e.target.result);const s=document.getElementById('pStr');if(s)s.innerHTML=S.photos.map(u=>'<img src="'+u+'" class="pthumb">').join('');};r.readAsDataURL(f);});
}
function buildC(){
  const nm=(document.getElementById('iFn').value||'').trim()||'Mi Curso Personalizado';
  const tx=(document.getElementById('iTx').value||'').trim(),ph=S.photos.slice();
  if(!tx&&!ph.length){tst('Agrega texto o fotos');return;}
  const L=LANGS[S.l],ls=tx.split(/\\r?\\n/).map(s=>s.trim()).filter(Boolean),cs=[];
  ls.forEach((ln,i)=>{const p=ln.split(/[-–—:=|]/);cs.push({tag:'Módulo '+(Math.floor(i/2)+1),front:(p[0]||ln).trim(),back:p.length>1?p.slice(1).join(' ').trim():'Lección '+(i+1),note:'Organizado en tu carpeta.',img:ph[i]||''});});
  for(let i=cs.length;i<ph.length;i++) cs.push({tag:'Ilustración '+(i+1),front:'Lámina #'+(i+1),back:nm,note:'Foto ilustrada.',img:ph[i]});
  S.folders.unshift({name:nm,lang:L.flag+' '+L.short,courses:[{title:nm+' · Pro',summary:cs.length+' tarjetas y '+ph.length+' fotos.',cards:cs}]});
  saveF(); xp(40); closeM(); tst('✨ Curso creado (+40 XP)'); render(); openCC(0,0);
}

function allD(){
  const L=LANGS[S.l],col=S.l+1,o=[];
  VCAT.forEach(c=>c[3].forEach(r=>o.push({f:r[col]||r[1],b:r[0],t:c[2]})));
  L.col.forEach(x=>o.push({f:x[0],b:x[1],t:'Colores'}));
  L.ani.forEach(x=>o.push({f:x[0],b:x[1],t:'Animales'}));
  L.love.forEach(x=>o.push({f:x[0],b:x[1],t:'Amor'}));
  L.slang.forEach(x=>o.push({f:x[0],b:x[1],t:'Slang'}));
  return o;
}
function rDict(){
  const bx=document.getElementById('dBox'); if(!bx)return;
  const q=S.dq.trim().toLowerCase(),ls=allD().filter(x=>!q||x.f.toLowerCase().includes(q)||x.b.toLowerCase().includes(q)).slice(0,5);
  bx.innerHTML=ls.length?ls.map(e=>{const si=spkReg(e.f);return '<button onclick="spkAt('+si+')" class="rcard" style="padding:9px;background:rgba(255,255,255,.05);border:1px solid rgba(255,255,255,.1)"><div class="rbod"><div class="mtit" style="margin:0">'+esc(e.f)+'</div><div class="msub">'+esc(e.b)+' · '+esc(e.t)+'</div></div><span>🔊</span></button>';}).join(''):'<div class="msub">Sin resultados</div>';
}
let qz={ls:[],i:0,sc:0};
function openQuiz(){qz={ls:allD().sort(()=>Math.random()-.5).slice(0,5),i:0,sc:0};rQuiz();}
function rQuiz(){
  const L=LANGS[S.l];
  if(qz.i>=qz.ls.length){xp(35);openM('🏆 QUIZ COMPLETADO','Puntaje: '+qz.sc+'/5','<div style="text-align:center;padding:22px 0"><div style="font-size:42px">🎉</div><div style="font-size:20px;font-weight:900;color:var(--acc)">+35 XP</div></div>','<button onclick="openQuiz()" class="g3d abtn">Otra vez</button><button onclick="closeM()" class="b3d abtn">Cerrar</button>');return;}
  const cur=qz.ls[qz.i],si=spkReg(cur.f);
  const opts=[cur,...allD().filter(x=>x.b!==cur.b).sort(()=>Math.random()-.5).slice(0,2)].sort(()=>Math.random()-.5);
  openM('🎮 QUIZ 3D · '+L.short,'Pregunta '+(qz.i+1)+'/5',
    '<div class="ccyber" style="text-align:center;cursor:pointer" onclick="spkAt('+si+')"><div class="eye">Toca para oír</div><div class="cfr" style="font-size:20px">«'+esc(cur.f)+'»</div></div>'
    +'<div class="stk">'+opts.map(o=>'<button onclick="ansQ('+(o.b===cur.b)+')" class="g3d abtn" style="text-align:left;padding:12px">'+esc(o.b)+'</button>').join('')+'</div>',
    '<button onclick="closeM()" class="g3d abtn">Salir</button>');
}
function ansQ(ok){if(ok){qz.sc++;tst('✓ ¡Correcto!');}else tst('✕ Era: '+qz.ls[qz.i].b);qz.i++;rQuiz();}
function openChal(){
  const L=LANGS[S.l];
  openM('🔥 RETO DIARIO','Misión · '+L.short,'<div class="stk"><div class="hp">Escucha y pronuncia estas 3 frases:</div>'
    +[L.greet,L.bar[0][0],L.slang[0][0]].map(f=>{const si=spkReg(f);return '<button onclick="spkAt('+si+')" class="g3d rcard"><div class="rbod"><div class="mtit" style="margin:0">'+esc(f)+'</div></div><span>🔊</span></button>';}).join('')+'</div>',
    '<button onclick="xp(50);closeM();tst(\\'🏆 +50 XP!\\')" class="b3d abtn">Completar (+50 XP)</button>');
}
function openLangs(){
  openM('SELECCIONA TU IDIOMA','8 Idiomas + Tema 3D','<div class="g2">'+LANGS.map((lg,i)=>'<button onclick="S.l='+i+';closeM();render();tst(\\''+lg.flag+' '+lg.short+'\\')" class="g3d mcard" style="min-height:78px;'+(i===S.l?'border-color:var(--acc)':'')+'"><span style="font-size:21px">'+lg.flag+'</span><div><div class="mtit" style="margin-top:3px">'+lg.short+'</div><div class="msub">'+lg.greet+'</div></div></button>').join('')+'</div>',
    '<button onclick="closeM()" class="g3d abtn">Cerrar</button>');
}
function openM(e,t,b,f){document.getElementById('mEye').textContent=e;document.getElementById('mTit').textContent=t;document.getElementById('mBod').innerHTML=b;document.getElementById('mFt').innerHTML=f||'';document.getElementById('mov').classList.add('open');}
function closeM(){document.getElementById('mov').classList.remove('open');}

loadF(); init3D(); render();
</script>
</body>
</html>
""";
  }
}

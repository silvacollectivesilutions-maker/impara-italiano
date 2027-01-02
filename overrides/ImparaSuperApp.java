package com.germansilva.italianomaestro;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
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
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

public final class ImparaSuperApp {
  private static final Handler UI = new Handler(Looper.getMainLooper());
  private static final String PREF_XP = "parlora_xp_v3";
  private static final String PREF_CARDS = "parlora_flashcards_v3";
  private static final String PREF_FOLDERS = "parlora_folders_v3";
  private static final int FAB_TAG = 0x7e003d01;
  private static final int OVERLAY_TAG = 0x7e003d02;

  private static TextToSpeech tts;
  private static boolean ttsReady = false;
  private static WeakReference<MainActivity> lastAct = new WeakReference<>(null);
  private static boolean autoOpened = false;

  // =========================================================================
  // 1. UTILIDADES REQUERIDAS POR ChatBubbles.java (COMPATIBILIDAD 100%)
  // =========================================================================

  public static void attachStudioFab(MainActivity a) {
    if (a == null) return;
    lastAct = new WeakReference<>(a);
    UI.post(() -> {
      try {
        View rootView = a.getWindow().getDecorView().findViewById(android.R.id.content);
        if (!(rootView instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) rootView;
        if (root.findViewWithTag(FAB_TAG) == null) {
          TextView fab = new TextView(a);
          fab.setTag(FAB_TAG);
          fab.setText("3D");
          fab.setTextColor(0xFF040711);
          fab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
          fab.setTypeface(Typeface.DEFAULT_BOLD);
          fab.setGravity(Gravity.CENTER);
          GradientDrawable bg = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] { 0xFF38BDF8, 0xFF818CF8 });
          bg.setCornerRadius(a.dp(999));
          bg.setStroke(Math.max(1, a.dp(1)), 0xAAFFFFFF);
          fab.setBackground(bg);
          fab.setElevation(a.dp(8));
          fab.setOnClickListener(v -> openParlora3D(a));

          FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(a.dp(46), a.dp(46));
          lp.gravity = Gravity.TOP | Gravity.END;
          lp.topMargin = a.dp(42);
          lp.rightMargin = a.dp(12);
          root.addView(fab, lp);
        }
        if (!autoOpened) {
          autoOpened = true;
          openParlora3D(a);
        }
      } catch (Throwable ignored) {}
    });
  }

  private static void setFabVisible(MainActivity a, boolean visible) {
    try {
      View rootView = a.getWindow().getDecorView().findViewById(android.R.id.content);
      if (rootView instanceof ViewGroup) {
        View fab = rootView.findViewWithTag(FAB_TAG);
        if (fab != null) fab.setVisibility(visible ? View.VISIBLE : View.GONE);
      }
    } catch (Throwable ignored) {}
  }

  public static void recordActivity(MainActivity a, int xp) {
    if (a == null || a.prefs == null) return;
    int cur = a.prefs.getInt(PREF_XP, 240);
    a.prefs.edit().putInt(PREF_XP, cur + Math.max(1, xp)).apply();
  }

  public static void speakItalianOnly(MainActivity a, String text, float speed) {
    speakLang(a, text, "it-IT", speed);
  }

  public static void speakLang(Context ctx, String rawText, String langTag, float speed) {
    if (ctx == null || TextUtils.isEmpty(rawText)) return;
    final String clean = rawText.replaceAll("[\\*#_`]", " ").trim();
    if (clean.isEmpty()) return;
    final float rate = Math.max(0.5f, Math.min(1.5f, speed));
    final Locale loc = parseLocale(langTag);

    Runnable runSpeak = () -> {
      try {
        if (tts != null) {
          tts.setLanguage(loc);
          tts.setSpeechRate(rate);
          tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "p3d_" + System.currentTimeMillis());
        }
      } catch (Throwable ignored) {}
    };

    if (tts == null) {
      tts = new TextToSpeech(ctx.getApplicationContext(), status -> {
        ttsReady = (status == TextToSpeech.SUCCESS);
        if (ttsReady) runSpeak.run();
      });
    } else if (ttsReady) {
      runSpeak.run();
    }
  }

  private static Locale parseLocale(String tag) {
    if (tag == null) return Locale.ITALIAN;
    switch (tag) {
      case "fil-PH":
      case "tl-PH": return new Locale("fil", "PH");
      case "id-ID": return new Locale("id", "ID");
      case "it-IT": return Locale.ITALY;
      case "en-US": return Locale.US;
      case "de-DE": return Locale.GERMANY;
      case "fr-FR": return Locale.FRANCE;
      case "pt-BR": return new Locale("pt", "BR");
      case "es-ES": return new Locale("es", "ES");
      default: return Locale.ITALY;
    }
  }

  public static void startShadowingCycle(MainActivity a, String msg) {
    startShadowingCycleLang(a, msg, "it-IT");
  }

  public static void startShadowingCycleLang(MainActivity a, String msg, String langTag) {
    if (a == null || TextUtils.isEmpty(msg)) return;
    speakLang(a, msg, langTag, 1.0f);
    a.toast("Shadowing: 1) Normal · 2) Lento 0.75x");
    UI.postDelayed(() -> speakLang(a, msg, langTag, 0.75f), 2600L);
  }

  public static void saveFlashcardDirect(MainActivity a, String text) {
    if (a == null || a.prefs == null || TextUtils.isEmpty(text)) return;
    try {
      JSONArray arr = new JSONArray(a.prefs.getString(PREF_CARDS, "[]"));
      JSONObject obj = new JSONObject();
      obj.put("t", text.trim());
      obj.put("ts", System.currentTimeMillis());
      arr.put(obj);
      a.prefs.edit().putString(PREF_CARDS, arr.toString()).apply();
      recordActivity(a, 5);
      a.toast("Guardado en Flashcards (+5 XP)");
    } catch (Throwable ignored) {}
  }

  public static LinearLayout dialogHeader(MainActivity a, String eyebrow, String title) {
    LinearLayout box = new LinearLayout(a);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setPadding(a.dp(18), a.dp(16), a.dp(18), a.dp(14));

    TextView ey = new TextView(a);
    ey.setText(eyebrow != null ? eyebrow : "PARLORA 3D");
    ey.setTextColor(0xFF38BDF8);
    ey.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
    ey.setTypeface(Typeface.DEFAULT_BOLD);
    box.addView(ey);

    TextView tt = new TextView(a);
    tt.setText(title != null ? title : "");
    tt.setTextColor(Color.WHITE);
    tt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
    tt.setTypeface(Typeface.DEFAULT_BOLD);
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.topMargin = a.dp(2);
    lp.bottomMargin = a.dp(12);
    box.addView(tt, lp);
    return box;
  }

  public static View buildGridTile(
      MainActivity a, String icon, String title, String sub, Runnable onClick) {
    LinearLayout tile = new LinearLayout(a);
    tile.setOrientation(LinearLayout.VERTICAL);
    tile.setPadding(a.dp(12), a.dp(11), a.dp(12), a.dp(11));
    GradientDrawable bg = new GradientDrawable();
    bg.setColor(0xFF141C30);
    bg.setCornerRadius(a.dp(14));
    bg.setStroke(Math.max(1, a.dp(1)), 0x2AFFFFFF);
    tile.setBackground(bg);

    TextView t1 = new TextView(a);
    t1.setText((icon != null ? icon + " " : "") + (title != null ? title : ""));
    t1.setTextColor(Color.WHITE);
    t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
    t1.setTypeface(Typeface.DEFAULT_BOLD);
    tile.addView(t1);

    if (!TextUtils.isEmpty(sub)) {
      TextView t2 = new TextView(a);
      t2.setText(sub);
      t2.setTextColor(0xFF94A3B8);
      t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
      lp.topMargin = a.dp(3);
      tile.addView(t2, lp);
    }
    tile.setOnClickListener(v -> {
      if (onClick != null) onClick.run();
    });
    return tile;
  }

  public static View buildTwoColRow(MainActivity a, View left, View right) {
    LinearLayout row = new LinearLayout(a);
    row.setOrientation(LinearLayout.HORIZONTAL);
    LinearLayout.LayoutParams lpL = new LinearLayout.LayoutParams(0, -2, 1f);
    lpL.rightMargin = a.dp(4);
    LinearLayout.LayoutParams lpR = new LinearLayout.LayoutParams(0, -2, 1f);
    lpR.leftMargin = a.dp(4);
    if (left != null) row.addView(left, lpL);
    if (right != null) row.addView(right, lpR);
    return row;
  }

  public static EditText styledInput(MainActivity a, String hint, String initialText) {
    EditText et = new EditText(a);
    et.setHint(hint);
    et.setHintTextColor(0xFF64748B);
    et.setTextColor(Color.WHITE);
    et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
    et.setPadding(a.dp(12), a.dp(10), a.dp(12), a.dp(10));
    if (initialText != null) et.setText(initialText);
    GradientDrawable bg = new GradientDrawable();
    bg.setColor(0xFF0A1020);
    bg.setCornerRadius(a.dp(12));
    bg.setStroke(Math.max(1, a.dp(1)), 0x4438BDF8);
    et.setBackground(bg);
    return et;
  }

  public static void styleDialogWindow(MainActivity a, AlertDialog dialog, View content) {
    if (dialog == null) return;
    if (content != null) dialog.setView(content);
    dialog.show();
    try {
      Window w = dialog.getWindow();
      if (w != null) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF0B1120);
        bg.setCornerRadius(a.dp(22));
        bg.setStroke(Math.max(1, a.dp(1)), 0x3338BDF8);
        w.setBackgroundDrawable(bg);
      }
    } catch (Throwable ignored) {}
  }

  private static TextView findFirstMessageText(View v) {
    if (v == null) return null;
    if (v instanceof TextView && !(v instanceof Button)) {
      return (TextView) v;
    }
    if (v instanceof ViewGroup) {
      ViewGroup g = (ViewGroup) v;
      for (int i = 0; i < g.getChildCount(); i++) {
        TextView t = findFirstMessageText(g.getChildAt(i));
        if (t != null) return t;
      }
    }
    return null;
  }

  // =========================================================================
  // 2. VENTANA FULLSCREEN PARLORA 3D (WEBVIEW + GEMMA INLINE SIN SALIR DEL CHAT)
  // =========================================================================

  public static void openParlora3D(MainActivity a) {
    if (a == null) return;
    UI.post(() -> {
      try {
        View rootView = a.getWindow().getDecorView().findViewById(android.R.id.content);
        if (!(rootView instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) rootView;
        setFabVisible(a, false);

        View existing = root.findViewWithTag(OVERLAY_TAG);
        if (existing != null) {
          existing.setVisibility(View.VISIBLE);
          existing.bringToFront();
          return;
        }

        FrameLayout wrap = new FrameLayout(a);
        wrap.setTag(OVERLAY_TAG);
        wrap.setBackgroundColor(0xFF040711);
        wrap.setFitsSystemWindows(true);

        WebView wv = new WebView(a);
        wv.setBackgroundColor(0xFF040711);
        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setAllowFileAccess(true);
        ws.setAllowContentAccess(true);
        ws.setDatabaseEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        wv.setWebChromeClient(new WebChromeClient());
        wv.addJavascriptInterface(new StudioBridge(a, wrap, wv), "AndroidStudio");
        wv.loadDataWithBaseURL("https://parlora.local/", buildStudioHtml(), "text/html", "UTF-8", null);

        wrap.addView(wv, new FrameLayout.LayoutParams(-1, -1));
        root.addView(wrap, new FrameLayout.LayoutParams(-1, -1));
      } catch (Throwable t) {
        a.toast("Error abriendo PARLORA 3D");
      }
    });
  }

  private static final class StudioBridge {
    private final MainActivity a;
    private final View overlay;
    private final WebView wv;
    private int gemmaReqSeq = 0;

    StudioBridge(MainActivity a, View overlay, WebView wv) {
      this.a = a;
      this.overlay = overlay;
      this.wv = wv;
    }

    @JavascriptInterface
    public void speak(String text, String langTag, float speed) {
      UI.post(() -> speakLang(a, text, langTag, speed));
    }

    @JavascriptInterface
    public void shadow(String text, String langTag) {
      UI.post(() -> startShadowingCycleLang(a, text, langTag));
    }

    @JavascriptInterface
    public void saveCard(String text) {
      UI.post(() -> saveFlashcardDirect(a, text));
    }

    @JavascriptInterface
    public void copyText(String text) {
      UI.post(() -> {
        try {
          ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
          if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Parlora3D", text));
            a.toast("Copiado al portapapeles");
          }
        } catch (Throwable ignored) {}
      });
    }

    @JavascriptInterface
    public int getXp() {
      return a.prefs != null ? a.prefs.getInt(PREF_XP, 240) : 240;
    }

    @JavascriptInterface
    public int addXp(int n) {
      recordActivity(a, n);
      return getXp();
    }

    @JavascriptInterface
    public void saveFolders(String json) {
      if (a.prefs != null && json != null) {
        a.prefs.edit().putString(PREF_FOLDERS, json).apply();
      }
    }

    @JavascriptInterface
    public String loadFolders() {
      return a.prefs != null ? a.prefs.getString(PREF_FOLDERS, "") : "";
    }

    @JavascriptInterface
    public String askEngine(String langCode, String query) {
      return LanguageEngines.askEngineJson(langCode, query);
    }

    /**
     * Consulta a Gemma Local EN SEGUNDO PLANO y transmite la respuesta
     * directamente a la burbuja de la tutora en PARLORA 3D SIN cerrar la pantalla.
     * Si Gemma no responde en 3.6s, entrega automaticamente la respuesta del motor del idioma.
     */
    @JavascriptInterface
    public void askGemmaInline(String langCode, String query, int msgIdx) {
      final int reqId = ++gemmaReqSeq;
      final String prompt = LanguageEngines.buildGemmaPrompt(langCode, query);

      UI.post(() -> {
        try {
          final int beforeCount = (a.chat != null) ? a.chat.getChildCount() : -1;
          a.ask(prompt);

          final String[] lastText = { "" };
          final int[] stableTicks = { 0 };
          final int[] totalTicks = { 0 };

          Runnable poller = new Runnable() {
            @Override
            public void run() {
              if (reqId != gemmaReqSeq) return;
              totalTicks[0]++;
              String candidate = "";

              try {
                if (a.chat != null && beforeCount >= 0 && a.chat.getChildCount() > beforeCount) {
                  // Recorremos desde el mas reciente hacia atras buscando el texto de Gemma (distinto al prompt)
                  for (int i = a.chat.getChildCount() - 1; i >= beforeCount; i--) {
                    TextView tv = findFirstMessageText(a.chat.getChildAt(i));
                    if (tv != null) {
                      String t = tv.getText() != null ? tv.getText().toString().trim() : "";
                      if (!t.isEmpty() && !t.equals(prompt) && !t.startsWith("[ROL EXCLUSIVO:")) {
                        candidate = t;
                        break;
                      }
                    }
                  }
                }
              } catch (Throwable ignored) {}

              if (!candidate.isEmpty()) {
                if (!candidate.equals(lastText[0])) {
                  lastText[0] = candidate;
                  stableTicks[0] = 0;
                  pushGemmaUpdate(langCode, msgIdx, candidate, false);
                } else {
                  stableTicks[0]++;
                }
                // Si llevo 1.5s sin nuevos tokens o 15s maximo, cerramos stream
                if (stableTicks[0] >= 5 || totalTicks[0] >= 50) {
                  pushGemmaUpdate(langCode, msgIdx, lastText[0], true);
                  return;
                }
                UI.postDelayed(this, 300L);
                return;
              }

              // Si en 3.6s Gemma no devolvio nada (ej. app estaba en pestana Inicio), usamos motor dedicado
              if (totalTicks[0] >= 12) {
                String fallbackJson = LanguageEngines.askEngineJson(langCode, query);
                pushFallbackToWeb(langCode, msgIdx, fallbackJson);
                return;
              }
              UI.postDelayed(this, 300L);
            }
          };
          UI.postDelayed(poller, 350L);
        } catch (Throwable t) {
          String fallbackJson = LanguageEngines.askEngineJson(langCode, query);
          pushFallbackToWeb(langCode, msgIdx, fallbackJson);
        }
      });
    }

    private void pushGemmaUpdate(String langCode, int msgIdx, String text, boolean done) {
      try {
        String js = "window.onGemmaReply&&window.onGemmaReply("
          + JSONObject.quote(langCode) + "," + msgIdx + ","
          + JSONObject.quote(text) + "," + done + ");";
        wv.evaluateJavascript(js, null);
      } catch (Throwable ignored) {}
    }

    private void pushFallbackToWeb(String langCode, int msgIdx, String fallbackJson) {
      try {
        String js = "window.onGemmaFallback&&window.onGemmaFallback("
          + JSONObject.quote(langCode) + "," + msgIdx + ","
          + JSONObject.quote(fallbackJson) + ");";
        wv.evaluateJavascript(js, null);
      } catch (Throwable ignored) {}
    }

    @JavascriptInterface
    public void closeToSofia() {
      UI.post(() -> {
        overlay.setVisibility(View.GONE);
        setFabVisible(a, true);
      });
    }

    @JavascriptInterface
    public void showToast(String msg) {
      UI.post(() -> a.toast(msg));
    }
  }

  // =========================================================================
  // 3. OCHO MOTORES INDEPENDIENTES POR IDIOMA
  // =========================================================================

  private static final class LanguageEngines {
    private static final class EngineSpec {
      final String code, engineTag, langName, teacherName, city;
      final int academyIdx, bankCol;
      final String grammar, culture, numbers, pronouns, slang;

      EngineSpec(String code, String engineTag, String langName, String teacherName, String city,
          int academyIdx, int bankCol, String grammar, String culture,
          String numbers, String pronouns, String slang) {
        this.code = code; this.engineTag = engineTag; this.langName = langName;
        this.teacherName = teacherName; this.city = city;
        this.academyIdx = academyIdx; this.bankCol = bankCol;
        this.grammar = grammar; this.culture = culture;
        this.numbers = numbers; this.pronouns = pronouns; this.slang = slang;
      }
    }

    private static final Map<String, EngineSpec> ENGINES = new HashMap<>();

    static {
      ENGINES.put("TL", new EngineSpec("TL", "MOTOR-TL", "Filipino / Tagalo", "Prof. Maya", "Manila", 7, 0,
        "Pasado: Kumain ako (Comi) | Presente: Kumakain ako (Como) | Futuro: Kakain ako (Comere)",
        "Agrega 'po' para respeto (Magandang umaga po). Usa 'Kuya' y 'Ate' con companeros.",
        "1 Isa, 2 Dalawa, 3 Tatlo, 4 Apat, 5 Lima, 10 Sampu, 20 Dalawampu, 100 Isang daan",
        "Ako (Yo), Ikaw/Ka (Tu), Siya (El/Ella), Tayo (Nosotros), Sila (Ellos)",
        "Tara! (Vamos), Sige! (Dale), Lodi! (Crack), Ingat! (Cuidate)"));
      ENGINES.put("ID", new EngineSpec("ID", "MOTOR-ID", "Indonesio", "Prof. Sari", "Bali", 6, 1,
        "Sin conjugaciones: Pasado 'sudah' (ya), Presente 'sedang' (ahora), Futuro 'akan' (ire a)",
        "Usa 'Mas' (hombre) y 'Mbak' (mujer) con companeros. 'Terima kasih banyak' abre puertas.",
        "1 Satu, 2 Dua, 3 Tiga, 4 Empat, 5 Lima, 10 Sepuluh, 20 Dua puluh, 100 Seratus",
        "Saya/Aku (Yo), Kamu/Anda (Tu/Usted), Dia (El/Ella), Kita (Nosotros), Mereka (Ellos)",
        "Siap! (Listo), Mantap! (Brutal), Santai aja (Relajate), Semangat! (Animo)"));
      ENGINES.put("IT", new EngineSpec("IT", "MOTOR-IT", "Italiano", "Prof. Sofia", "Roma", 1, 2,
        "Pasado: Ho bevuto / Sono andato | Presente: Bevo / Preparo | Futuro: Berro / Preparero",
        "Con huespedes usa 'Lei' (usted) y 'Vorrei...' (quisiera). El aperitivo es tradicion.",
        "1 Uno, 2 Due, 3 Tre, 4 Quattro, 5 Cinque, 10 Dieci, 20 Venti, 100 Cento",
        "Io (Yo), Tu (Tu), Lui/Lei (El/Ella/Usted), Noi (Nosotros), Voi (Vosotros), Loro (Ellos)",
        "Figurati! (Faltaria mas), Dai! (Vamos), Magari! (Ojala), Boh! (Ni idea)"));
      ENGINES.put("EN", new EngineSpec("EN", "MOTOR-EN", "Ingles", "Prof. Emma", "Londres", 2, 3,
        "Pasado: I poured / I went | Presente: I pour / I am pouring | Futuro: I will pour",
        "Hospitalidad 5 estrellas: usa 'My pleasure', 'Would you care for...' y 'May I suggest...'.",
        "1 One, 2 Two, 3 Three, 4 Four, 5 Five, 10 Ten, 20 Twenty, 100 One hundred",
        "I (Yo), You (Tu/Usted), He/She (El/Ella), We (Nosotros), They (Ellos)",
        "My pleasure! (Un placer), Coming right up! (Sale ya), No worries! (Sin problema)"));
      ENGINES.put("DE", new EngineSpec("DE", "MOTOR-DE", "Aleman", "Prof. Lena", "Munich", 5, 4,
        "Pasado: Ich habe getrunken | Presente: Ich trinke (verbo en 2a posicion) | Futuro: Ich werde trinken",
        "Todos los sustantivos van con mayuscula. Usa 'Sie' formal con huespedes y 'Zum Wohl!' al brindar.",
        "1 Eins, 2 Zwei, 3 Drei, 4 Vier, 5 Funf, 10 Zehn, 20 Zwanzig, 100 Hundert",
        "Ich (Yo), Du (Tu), Er/Sie (El/Ella), Wir (Nosotros), Sie (Usted formal)",
        "Alles klar! (Todo claro), Feierabend! (Fin de turno), Genau! (Exacto), Prost! (Salud)"));
      ENGINES.put("FR", new EngineSpec("FR", "MOTOR-FR", "Frances", "Prof. Camille", "Paris", 3, 5,
        "Pasado: J'ai bu / Je suis alle | Presente: Je bois / Je prepare | Futuro: Je boirai",
        "Di siempre 'Bonjour' o 'Bonsoir' antes de hablar y usa 'Vous' con los clientes.",
        "1 Un, 2 Deux, 3 Trois, 4 Quatre, 5 Cinq, 10 Dix, 20 Vingt, 100 Cent",
        "Je (Yo), Tu (Tu), Il/Elle (El/Ella), Nous (Nosotros), Vous (Usted), Ils/Elles (Ellos)",
        "Pas de souci! (Sin problema), C'est nickel! (Impecable), Ca marche! (Dale), Sante! (Salud)"));
      ENGINES.put("PT", new EngineSpec("PT", "MOTOR-PT", "Portugues", "Prof. Clara", "Rio", 4, 6,
        "Pasado: Eu bebi / Preparei | Presente: Eu bebo / Preparo | Futuro: Eu vou beber",
        "'Pois nao' significa 'Con mucho gusto'. Obrigado (hombre) / Obrigada (mujer).",
        "1 Um, 2 Dois, 3 Tres, 4 Quatro, 5 Cinco, 10 Dez, 20 Vinte, 100 Cem",
        "Eu (Yo), Voce (Tu/Usted), Ele/Ela (El/Ella), Nos/A gente (Nosotros), Eles (Ellos)",
        "Beleza! (Genial), Valeu! (Gracias), Bora! (Vamos), Show de bola! (Excelente)"));
      ENGINES.put("ES", new EngineSpec("ES", "MOTOR-ES", "Espanol", "Prof. Nova", "Madrid", 0, 7,
        "Pasado: Prepare / Servi | Presente: Preparo / Sirvo | Futuro: Preparare / Voy a servir",
        "Hospitalidad latina: cercania, sonrisa y precision profesional en barra VIP.",
        "1 Uno, 2 Dos, 3 Tres, 4 Cuatro, 5 Cinco, 10 Diez, 20 Veinte, 100 Cien",
        "Yo, Tu / Usted, El / Ella, Nosotros, Ellos / Ellas",
        "Pura vida!, Que chido!, De una!, Barbaro!, Sale enseguida!"));
    }

    private static final String[][] CORE = {
      {"hola|saludo|saludar|hey|buenas|ola",
        "Kumusta ka! Maligayang pagdating!", "Halo! Apa kabar?", "Ciao! Come stai?", "Hello! How are you?",
        "Hallo! Wie geht es dir?", "Bonjour ! Comment ca va ?", "Ola! Tudo bem?", "Hola! Como estas?",
        "Hola / Saludo", "Saludo natural para abrir cualquier conversacion."},
      {"buenos dias|buen dia",
        "Magandang umaga po!", "Selamat pagi!", "Buongiorno!", "Good morning!",
        "Guten Morgen!", "Bonjour !", "Bom dia!", "Buenos dias!",
        "Buenos dias", "Usalo desde la manana hasta el mediodia."},
      {"buenas tardes",
        "Magandang hapon po!", "Selamat sore!", "Buon pomeriggio!", "Good afternoon!",
        "Guten Tag!", "Bon apres-midi !", "Boa tarde!", "Buenas tardes!",
        "Buenas tardes", "Saludo cordial del mediodia al atardecer."},
      {"buenas noches",
        "Magandang gabi po!", "Selamat malam!", "Buonasera! / Buonanotte!", "Good evening! / Good night!",
        "Guten Abend! / Gute Nacht!", "Bonsoir ! / Bonne nuit !", "Boa noite!", "Buenas noches!",
        "Buenas noches", "Al llegar: Buonasera/Good evening/Bonsoir; al dormir: Buonanotte/Good night."},
      {"como estas|que tal|como te va",
        "Kumusta ka?", "Apa kabar?", "Come stai?", "How are you?",
        "Wie geht es dir?", "Comment ca va ?", "Tudo bem?", "Como estas?",
        "Como estas?", "Pregunta clave para iniciar charla."},
      {"gracias|muchas gracias",
        "Maraming salamat po!", "Terima kasih banyak!", "Grazie mille!", "Thank you so much!",
        "Vielen Dank!", "Merci beaucoup !", "Muito obrigado!", "Muchas gracias!",
        "Muchas gracias", "Agradecimiento completo para huespedes y equipo."},
      {"de nada|con gusto|por nada",
        "Walang anuman!", "Sama-sama!", "Prego! / Figurati!", "My pleasure!",
        "Gern geschehen!", "De rien ! / Je vous en prie !", "De nada! / Pois nao!", "De nada! Con gusto!",
        "De nada", "Ideal justo despues de servir una bebida."},
      {"por favor",
        "Pakiusap / ... po", "Tolong / Silakan", "Per favore", "Please",
        "Bitte", "S'il vous plait", "Por favor", "Por favor",
        "Por favor", "Suaviza cualquier peticion."},
      {"perdon|disculpe|disculpa|lo siento|permiso",
        "Pasensya na po / Makikiraan po", "Maaf / Permisi", "Mi scusi / Permesso", "Excuse me / Sorry",
        "Entschuldigung", "Excusez-moi / Pardon", "Com licenca / Desculpe", "Disculpe / Con permiso",
        "Disculpe / Permiso", "Muy util al pasar detras en barra."},
      {"adios|hasta luego|hasta manana|nos vemos|chao|bye",
        "Paalam! Kita tayo bukas!", "Sampai jumpa besok!", "Arrivederci! A domani!", "Goodbye! See you tomorrow!",
        "Tschuss! Bis morgen!", "Au revoir ! A demain !", "Tchau! Ate amanha!", "Adios! Hasta manana!",
        "Adios / Hasta manana", "Despedida cordial al terminar el turno."},
      {"me llamo|mi nombre|como te llamas",
        "Ako si German. Ano ang pangalan mo?", "Nama saya German. Siapa nama kamu?", "Mi chiamo German. Come ti chiami?",
        "My name is German. What is your name?", "Ich heisse German. Wie heisst du?", "Je m'appelle German.",
        "Meu nome e German.", "Me llamo German.",
        "Presentarse", "Presentacion directa y amable."},
      {"cuanto cuesta|precio|la cuenta",
        "Magkano ito? / Ang bill po.", "Berapa harganya? / Minta tagihan.", "Quanto costa? / Il conto, per favore.",
        "How much is it? / The check, please.", "Wie viel kostet das? / Die Rechnung, bitte.",
        "Combien ca coute ? / L'addition, SVP.", "Quanto custa? / A conta, por favor.", "Cuanto cuesta? / La cuenta.",
        "Precio / La cuenta", "Indispensable en barra y tiendas."},
      {"bano|sanitario",
        "Nasaan ang banyo?", "Di mana toiletnya?", "Dov'e il bagno?", "Where is the restroom?",
        "Wo ist die Toilette?", "Ou sont les toilettes ?", "Onde fica o banheiro?", "Donde esta el bano?",
        "Donde esta el bano?", "Pregunta frecuente de los huespedes."},
      {"agua|sed",
        "Tubig / Gusto ko ng tubig.", "Air / Saya mau air minum.", "Acqua / Vorrei dell'acqua.",
        "Water / I would like some water.", "Wasser / Ich hatte gern Wasser.", "Eau / Je voudrais de l'eau.",
        "Agua / Quero agua, por favor.", "Agua / Quisiera agua.",
        "Agua", "Puedes pedirla fria o sin gas."},
      {"hielo|con hielo|sin hielo",
        "Yelo / Gusto mo ba ng yelo?", "Es batu / Mau pakai es batu?", "Ghiaccio / Con ghiaccio o liscio?",
        "Ice / Neat or on the rocks?", "Eis / Mit Eis oder ohne Eis?", "Glacons / Avec ou sans glacons ?",
        "Gelo / Com gelo ou sem gelo?", "Hielo / Con hielo o solo?",
        "Hielo (Bar)", "Pregunta clasica de barra VIP."},
      {"salud|brindis",
        "Mabuhay! / Tagay!", "Bersulang!", "Cin cin! / Alla salute!", "Cheers!",
        "Prost! / Zum Wohl!", "Sante !", "Saude!", "Salud!",
        "Salud (Brindis)", "Perfecta para celebrar."},
      {"te amo|te quiero",
        "Mahal kita!", "Aku cinta kamu!", "Ti amo!", "I love you!",
        "Ich liebe dich!", "Je t'aime !", "Eu te amo!", "Te amo!",
        "Te amo", "Escuchalo lento con el boton tortuga."},
      {"me gustas",
        "Gusto kita!", "Aku suka kamu!", "Mi piaci tanto!", "I really like you!",
        "Ich mag dich sehr!", "Tu me plais beaucoup !", "Gosto muito de voce!", "Me gustas mucho!",
        "Me gustas", "Expresion natural y directa."},
      {"hermosa|guapa|linda|bonita",
        "Ang ganda mo!", "Kamu cantik sekali!", "Sei bellissima!", "You look stunning!",
        "Du bist wunderschon!", "Tu es magnifique !", "Voce e linda!", "Eres hermosa!",
        "Eres hermosa", "Cumplido calido."},
      {"ayuda|ayudame|me ayudas",
        "Tulong! / Puwede bang patulong?", "Tolong! / Bisa bantu saya?", "Aiuto! / Puo aiutarmi?",
        "Help! / Can you help me?", "Hilfe! / Konnen Sie mir helfen?", "Au secours ! / Pouvez-vous m'aider ?",
        "Socorro! / Pode me ajudar?", "Ayuda! / Me ayudas?",
        "Ayuda", "Sirve en barra y emergencias."}
    };

    private static EngineSpec spec(String code) {
      EngineSpec e = ENGINES.get(code != null ? code.toUpperCase(Locale.ROOT) : "IT");
      return e != null ? e : ENGINES.get("IT");
    }

    private static String norm(String raw) {
      if (raw == null) return "";
      return Normalizer.normalize(raw.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
        .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
        .replace("dis3", "dice").replace("dic3", "dice")
        .replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    private static boolean hasPhrase(String text, String kw) {
      if (kw.length() <= 3) return (" " + text + " ").contains(" " + kw + " ");
      return text.contains(kw);
    }

    static String askEngineJson(String langCode, String query) {
      EngineSpec E = spec(langCode);
      String qn = norm(query);
      String core = qn
        .replaceFirst("^(como se dice|como se escribe|como digo|traduce|dime|ensename|que significa)\\s+", "")
        .replaceFirst("\\s+(en\\s+)?(tagalo|filipino|indonesio|italiano|ingles|aleman|frances|portugues|espanol)$", "")
        .trim();
      JSONObject out = new JSONObject();
      try {
        out.put("engine", E.engineTag + " · " + E.teacherName);

        for (String[] row : CORE) {
          for (String k : row[0].split("\\|")) {
            if (hasPhrase(qn, k) || core.equals(k)) {
              String tg = row[1 + E.bankCol];
              out.put("phrase", tg);
              out.put("tr", "«" + row[9] + "» en " + E.langName + ":");
              out.put("exp", row[10] + " · Tip " + E.teacherName + ": " + E.culture);
              out.put("found", true);
              return out.toString();
            }
          }
        }

        if (qn.contains("gramat") || qn.contains("verbo") || qn.contains("pasado") || qn.contains("futuro")) {
          out.put("phrase", E.langName + " · Gramatica");
          out.put("tr", "Clase de " + E.teacherName);
          out.put("exp", E.grammar + " || Pronombres: " + E.pronouns);
          out.put("found", true);
          return out.toString();
        }
        if (qn.contains("numer") || qn.contains("contar") || qn.contains("matem")) {
          out.put("phrase", E.numbers);
          out.put("tr", "Numeros en " + E.langName);
          out.put("exp", E.culture);
          out.put("found", true);
          return out.toString();
        }
        if (qn.contains("slang") || qn.contains("calle") || qn.contains("modismo")) {
          out.put("phrase", E.slang);
          out.put("tr", "Slang real de " + E.langName);
          out.put("exp", E.culture);
          out.put("found", true);
          return out.toString();
        }

        ArrayList<String[]> bank = ImparaOfflineAcademy.getPhrases(E.academyIdx, null);
        List<String> tokens = extractTokens(core.isEmpty() ? qn : core);
        if (!tokens.isEmpty() && bank != null) {
          String[] best = null;
          int bestScore = 0;
          for (String[] item : bank) {
            String hay = norm(item[0] + " " + item[1] + " " + item[2]);
            int sc = 0;
            for (String tk : tokens) {
              if (hay.contains(tk)) sc += (tk.length() >= 4 ? 3 : 1);
            }
            if (sc > bestScore) { bestScore = sc; best = item; }
          }
          if (bestScore >= 3 && best != null) {
            out.put("phrase", best[1]);
            out.put("tr", best[2]);
            out.put("exp", "Categoria: " + best[0] + " (" + E.engineTag + ") · " + E.culture);
            out.put("found", true);
            return out.toString();
          }
        }

        out.put("phrase", E.teacherName + " (" + E.langName + ")");
        out.put("tr", "Para preguntas muy abiertas, abre una vez la pestana Sofia (🇮🇹) para inicializar Gemma Local y vuelve a 3D.");
        out.put("exp", "Mientras tanto puedes preguntarme saludos, buenos dias, gracias, hielo, cuenta, gramatica, numeros, amor o slang en " + E.langName + ".");
        out.put("found", false);
        return out.toString();
      } catch (Throwable t) {
        return "{\"engine\":\"MOTOR\",\"phrase\":\"\",\"tr\":\"Error\",\"exp\":\"\",\"found\":false}";
      }
    }

    private static List<String> extractTokens(String s) {
      Set<String> stop = new HashSet<>(Arrays.asList(
        "como","se","dice","en","el","la","los","las","un","una","de","del","al","que","es","por","para","con","mi","tu","su"));
      List<String> out = new ArrayList<>();
      for (String w : s.split("\\s+")) {
        if (w.length() >= 3 && !stop.contains(w)) out.add(w);
      }
      return out;
    }

    static String buildGemmaPrompt(String langCode, String userQuery) {
      EngineSpec E = spec(langCode);
      return "[ROL EXCLUSIVO: " + E.teacherName + " de " + E.city + ", profesora nativa de " + E.langName + "] "
        + "Responde EXCLUSIVAMENTE como profesora de " + E.langName + " (NO uses italiano salvo que el idioma sea italiano). "
        + "Estructura tu respuesta con: 1) Frase exacta en " + E.langName + ", 2) Traduccion al espanol, "
        + "3) Pronunciacion fonetica simple, 4) Mini tip practico. "
        + "Pregunta del alumno: " + userQuery;
    }
  }

  // =========================================================================
  // 4. INTERFAZ HTML/CSS/JS COMPLETA (FONDO 3D + 8 TUTORAS INLINE + BOTONES 3D)
  // =========================================================================

  private static String buildStudioHtml() {
    StringBuilder h = new StringBuilder(32000);
    h.append("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>");
    h.append("<meta name='viewport' content='width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no'>");
    h.append("<style>");
    h.append(":root{--acc:#38bdf8;--acc2:#facc15;--glow:rgba(56,189,248,.42);--bg:#040711;--ink:#f8fafc;--mut:#94a3b8;--bd:rgba(255,255,255,.15)}");
    h.append("*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}");
    h.append("html,body{margin:0;padding:0;width:100%;height:100%;overflow:hidden;background:var(--bg);color:var(--ink);font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif}");
    h.append("#bg3d{position:fixed;inset:0;width:100%;height:100%;z-index:0;display:block;touch-action:none}");
    h.append(".shell{position:relative;z-index:10;width:100%;height:100dvh;display:flex;flex-direction:column;pointer-events:none}");
    h.append(".shell>*{pointer-events:auto}");
    h.append(".hud{padding:10px 10px 8px;display:flex;align-items:center;gap:6px;border-bottom:1px solid var(--bd);background:rgba(5,9,22,.82)}");
    h.append(".orb{width:34px;height:34px;border-radius:12px;display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:900;flex-shrink:0}");
    h.append(".bttl{font-size:11.5px;font-weight:900;letter-spacing:1.2px;text-transform:uppercase;line-height:1.1}");
    h.append(".xpb{font-size:9.5px;font-weight:700;color:var(--acc);margin-top:2px}");
    h.append(".sp{flex:1}");
    h.append(".g3d{background:linear-gradient(155deg,rgba(32,46,80,.9),rgba(12,18,36,.96) 65%,rgba(6,10,22,.98));border:1px solid rgba(255,255,255,.18);box-shadow:0 4px 0 rgba(2,5,14,.92),0 12px 26px rgba(0,0,0,.55),inset 0 1.5px 1px rgba(255,255,255,.22),inset 0 -2px 4px rgba(0,0,0,.5);color:var(--ink);transition:transform .12s ease,box-shadow .12s ease}");
    h.append(".g3d:active{transform:translateY(2px) scale(.985);box-shadow:0 1px 0 rgba(2,5,14,.95),0 5px 12px rgba(0,0,0,.5)}");
    h.append(".b3d{position:relative;overflow:hidden;background:linear-gradient(180deg,var(--acc) 0%,var(--acc2) 100%);color:#040711;font-weight:900;border:1px solid rgba(255,255,255,.55);box-shadow:0 4px 0 rgba(4,12,28,.88),0 10px 22px var(--glow),inset 0 2px 2px rgba(255,255,255,.68),inset 0 -3px 5px rgba(0,0,0,.32);cursor:pointer;transition:transform .12s ease,box-shadow .12s ease}");
    h.append(".b3d::after{content:'';position:absolute;top:0;left:6%;right:6%;height:42%;border-radius:999px;background:linear-gradient(180deg,rgba(255,255,255,.45),rgba(255,255,255,0));pointer-events:none}");
    h.append(".b3d:active{transform:translateY(3px) scale(.98);box-shadow:0 1px 0 rgba(4,12,28,.9),0 4px 10px var(--glow)}");
    h.append(".pill{padding:6px 10px;border-radius:999px;font-size:10.5px;font-weight:800;cursor:pointer;display:inline-flex;align-items:center;gap:4px}");
    h.append(".main{flex:1;overflow-y:auto;padding:12px;display:flex;flex-direction:column;gap:10px}");
    h.append(".main::-webkit-scrollbar{display:none}");
    h.append(".hero{border-radius:22px;padding:14px}");
    h.append(".ey{font-size:9.5px;font-weight:900;letter-spacing:1.1px;text-transform:uppercase;color:var(--acc)}");
    h.append(".h1{margin:5px 0 4px;font-size:19px;font-weight:900;line-height:1.18}");
    h.append(".hp{margin:0;font-size:11.5px;color:#cbd5e1;line-height:1.4}");
    h.append(".g2{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:9px}");
    h.append(".stk{display:flex;flex-direction:column;gap:9px}");
    h.append(".mcard{border-radius:18px;padding:12px;text-align:left;cursor:pointer;display:flex;flex-direction:column;justify-content:space-between;min-height:92px}");
    h.append(".mtop{display:flex;align-items:center;justify-content:space-between;width:100%}");
    h.append(".mttl{font-size:13px;font-weight:800;color:#fff;margin-top:6px;line-height:1.2}");
    h.append(".msub{font-size:10.5px;color:var(--mut);margin-top:2px;line-height:1.28}");
    h.append(".rcard{width:100%;border-radius:18px;padding:12px;text-align:left;cursor:pointer;display:flex;align-items:center;gap:10px}");
    h.append(".ric{width:40px;height:40px;border-radius:13px;background:rgba(255,255,255,.09);display:flex;align-items:center;justify-content:center;font-size:20px;flex-shrink:0}");
    h.append(".abtn{padding:10px 12px;border-radius:14px;font-size:11.5px;font-weight:900;text-align:center;cursor:pointer;border:none}");
    h.append(".wf{width:100%}");
    h.append(".dock{padding:9px 7px 12px;background:linear-gradient(180deg,rgba(14,22,42,.95),rgba(4,7,17,.99));border-top:1px solid rgba(255,255,255,.22);box-shadow:0 -12px 30px rgba(0,0,0,.78),inset 0 1px 0 rgba(255,255,255,.16);display:grid;grid-template-columns:repeat(6,1fr);gap:6px}");
    h.append(".ntab{position:relative;overflow:hidden;padding:8px 2px 7px;border-radius:16px;border:1px solid rgba(255,255,255,.16);background:linear-gradient(180deg,rgba(40,56,92,.92) 0%,rgba(16,24,46,.96) 62%,rgba(8,13,28,1) 100%);box-shadow:0 4px 0 rgba(2,5,14,.98),0 7px 14px rgba(0,0,0,.68),inset 0 1.5px 1px rgba(255,255,255,.28),inset 0 -2px 4px rgba(0,0,0,.6);color:#cbd5e1;font-size:9px;font-weight:800;letter-spacing:.2px;display:flex;flex-direction:column;align-items:center;gap:3px;cursor:pointer;transition:transform .14s cubic-bezier(.22,1,.36,1),box-shadow .14s ease}");
    h.append(".ntab::before{content:'';position:absolute;top:1px;left:10%;right:10%;height:38%;border-radius:12px;background:linear-gradient(180deg,rgba(255,255,255,.22),rgba(255,255,255,0));pointer-events:none}");
    h.append(".ntab:active{transform:translateY(3px);box-shadow:0 1px 0 rgba(2,5,14,.98),0 2px 6px rgba(0,0,0,.6)}");
    h.append(".ntab .ic{font-size:17px;line-height:1;filter:drop-shadow(0 2px 3px rgba(0,0,0,.75))}");
    h.append(".ntab.on{transform:translateY(-4px);border-color:rgba(255,255,255,.68);background:linear-gradient(180deg,var(--acc) 0%,var(--acc2) 100%);color:#040711;font-weight:900;box-shadow:0 5px 0 rgba(4,12,28,.9),0 10px 22px var(--glow),inset 0 2px 2px rgba(255,255,255,.78),inset 0 -3px 5px rgba(0,0,0,.3)}");
    h.append(".ntab.on::before{background:linear-gradient(180deg,rgba(255,255,255,.55),rgba(255,255,255,0))}");
    h.append(".ntab.on .ic{transform:scale(1.1);filter:drop-shadow(0 2px 2px rgba(0,0,0,.35))}");
    h.append(".fsc{perspective:950px;width:100%;min-height:152px;cursor:pointer}");
    h.append(".fcd{position:relative;width:100%;min-height:152px;transform-style:preserve-3d;transition:transform .5s ease}");
    h.append(".fcd.flp{transform:rotateY(180deg)}");
    h.append(".ff{position:absolute;inset:0;backface-visibility:hidden;-webkit-backface-visibility:hidden;border-radius:20px;padding:14px;display:flex;flex-direction:column;justify-content:space-between}");
    h.append(".ff1{background:linear-gradient(145deg,rgba(26,38,70,.94),rgba(11,16,33,.97));border:1px solid rgba(255,255,255,.16)}");
    h.append(".ff2{transform:rotateY(180deg);background:linear-gradient(145deg,rgba(14,28,48,.98),rgba(9,13,27,.99));border:1px solid var(--acc)}");
    h.append(".cbento{border-radius:20px;padding:13px;background:linear-gradient(160deg,rgba(20,29,54,.92),rgba(9,13,26,.97));border:1px solid var(--bd)}");
    h.append(".ccyber{border-radius:18px;padding:14px;background:linear-gradient(135deg,rgba(12,18,36,.95),rgba(24,16,48,.93));border:1px solid var(--acc);box-shadow:0 0 18px var(--glow)}");
    h.append(".cedit{border-radius:16px;padding:13px;background:rgba(15,23,42,.95);border:1px solid var(--bd);border-left:5px solid var(--acc)}");
    h.append(".cimg{width:100%;height:124px;object-fit:cover;border-radius:13px;margin-bottom:7px;border:1px solid var(--bd)}");
    h.append(".ctag{font-size:9.5px;font-weight:900;text-transform:uppercase;color:var(--acc);background:rgba(255,255,255,.09);padding:3px 8px;border-radius:999px}");
    h.append(".cfr{font-size:16px;font-weight:800;color:#fff;line-height:1.28;margin:5px 0}");
    h.append(".cbk{font-size:13px;font-weight:700;color:#bae6fd}");
    h.append(".cnt{font-size:11px;color:#cbd5e1;margin-top:4px;line-height:1.36}");
    h.append(".maud{padding:5px 10px;border-radius:999px;border:1px solid var(--bd);background:rgba(255,255,255,.12);color:#fff;font-size:10.5px;font-weight:800;cursor:pointer}");
    h.append(".tstrip{display:flex;gap:6px;overflow-x:auto;padding-bottom:2px}");
    h.append(".tstrip::-webkit-scrollbar{display:none}");
    h.append(".tchip{padding:6px 11px;border-radius:999px;font-size:11px;font-weight:800;white-space:nowrap;cursor:pointer;border:1px solid rgba(255,255,255,.16);background:linear-gradient(180deg,rgba(36,50,84,.9),rgba(12,18,34,.96));box-shadow:0 3px 0 rgba(2,5,14,.92);color:#e2e8f0;flex-shrink:0}");
    h.append(".tchip.on{background:linear-gradient(180deg,var(--acc),var(--acc2));color:#040711;border-color:rgba(255,255,255,.65);box-shadow:0 3px 0 rgba(4,12,28,.9),0 6px 14px var(--glow)}");
    h.append(".thead{display:flex;align-items:center;gap:11px;padding:11px 12px;border-radius:22px}");
    h.append(".avbox{position:relative;width:64px;height:64px;border-radius:20px;background:radial-gradient(circle at 50% 25%,rgba(56,189,248,.28),rgba(8,13,28,.96));border:2px solid var(--acc);box-shadow:0 0 20px var(--glow);display:flex;align-items:center;justify-content:center;overflow:hidden;flex-shrink:0}");
    h.append(".avsvg{width:58px;height:58px;animation:breathe 3.4s ease-in-out infinite}");
    h.append("@keyframes breathe{0%,100%{transform:translateY(0) scale(1)}50%{transform:translateY(-2px) scale(1.02)}}");
    h.append(".eye-lid{transform-origin:center;animation:blink 4.5s infinite}");
    h.append("@keyframes blink{0%,94%,100%{transform:scaleY(1)}97%{transform:scaleY(.08)}}");
    h.append(".avbox.talking{box-shadow:0 0 28px var(--acc),inset 0 0 12px var(--glow)}");
    h.append(".avbox.talking .mouth-talk{animation:talkm .24s infinite alternate}");
    h.append("@keyframes talkm{from{transform:scaleY(.5)}to{transform:scaleY(1.45)}}");
    h.append(".avbox.thinking .avsvg{animation:thinktilt 1.2s ease-in-out infinite}");
    h.append("@keyframes thinktilt{0%,100%{transform:rotate(-3deg)}50%{transform:rotate(3deg)}}");
    h.append(".tmode-row{display:flex;gap:6px;margin-top:6px}");
    h.append(".tmode-pill{padding:5px 10px;border-radius:999px;font-size:10px;font-weight:800;border:1px solid rgba(255,255,255,.18);background:linear-gradient(180deg,rgba(38,52,86,.9),rgba(14,20,38,.96));box-shadow:0 3px 0 rgba(2,5,14,.9);color:#cbd5e1;cursor:pointer}");
    h.append(".tmode-pill.on{background:linear-gradient(180deg,var(--acc),var(--acc2));color:#040711;border-color:rgba(255,255,255,.6);box-shadow:0 3px 0 rgba(4,12,28,.85),0 6px 14px var(--glow)}");
    h.append(".tchat{display:flex;flex-direction:column;gap:9px}");
    h.append(".tbub-u{align-self:flex-end;max-width:82%;padding:10px 13px;border-radius:18px 18px 4px 18px;background:linear-gradient(135deg,var(--acc),var(--acc2));color:#040711;font-size:13px;font-weight:800;box-shadow:0 6px 16px var(--glow)}");
    h.append(".tbub-a{align-self:flex-start;width:96%;padding:12px 13px;border-radius:18px 18px 18px 4px;background:linear-gradient(155deg,rgba(22,32,58,.93),rgba(9,14,28,.97));border:1px solid rgba(255,255,255,.15);box-shadow:0 8px 22px rgba(0,0,0,.5)}");
    h.append(".tact-row{display:flex;justify-content:flex-end;gap:6px;margin-top:9px;flex-wrap:wrap}");
    h.append(".tact-btn{height:30px;min-width:32px;padding:0 9px;border-radius:11px;border:1px solid rgba(255,255,255,.2);background:linear-gradient(180deg,rgba(44,60,96,.92),rgba(16,23,44,.98));box-shadow:0 3px 0 rgba(2,5,14,.95),0 5px 10px rgba(0,0,0,.48),inset 0 1px 1px rgba(255,255,255,.28);color:#f1f5f9;font-size:12px;font-weight:800;cursor:pointer;display:inline-flex;align-items:center;justify-content:center}");
    h.append(".tact-btn:active{transform:translateY(2px)}");
    h.append(".tact-btn.del{color:#fecdd3;border-color:rgba(244,63,94,.45);background:linear-gradient(180deg,rgba(159,18,57,.72),rgba(76,5,25,.92))}");
    h.append(".inp,.area{width:100%;padding:10px 12px;border-radius:14px;background:rgba(5,9,20,.92);border:1px solid rgba(255,255,255,.16);color:#fff;font-size:13px;font-family:inherit;outline:none}");
    h.append(".inp:focus,.area:focus{border-color:var(--acc)}");
    h.append(".upz{display:flex;flex-direction:column;align-items:center;padding:14px;border-radius:16px;border:2px dashed rgba(56,189,248,.45);background:rgba(56,189,248,.07);cursor:pointer;text-align:center}");
    h.append(".pstrip{display:flex;gap:7px;overflow-x:auto;margin-top:7px}");
    h.append(".pthm{width:56px;height:56px;border-radius:10px;object-fit:cover;border:1px solid var(--acc);flex-shrink:0}");
    h.append(".mov{position:fixed;inset:0;z-index:50;display:none;align-items:flex-end;justify-content:center;background:rgba(0,0,0,.78);padding:8px}");
    h.append(".mov.on{display:flex}");
    h.append(".mbox{width:100%;max-height:86dvh;border-radius:24px;display:flex;flex-direction:column;overflow:hidden}");
    h.append(".mhd{padding:13px 15px;border-bottom:1px solid var(--bd);display:flex;align-items:center;justify-content:space-between;gap:8px}");
    h.append(".mbd{flex:1;overflow-y:auto;padding:13px;display:flex;flex-direction:column;gap:10px}");
    h.append(".mft{padding:11px 13px;border-top:1px solid var(--bd);background:rgba(5,9,20,.75);display:flex;justify-content:flex-end;gap:8px}");
    h.append(".cx{width:32px;height:32px;border-radius:999px;border:none;background:rgba(255,255,255,.14);color:#fff;font-weight:900;cursor:pointer}");
    h.append("</style></head><body>");
    h.append("<canvas id='bg3d'></canvas>");
    h.append("<div class='shell'>");
    h.append("<header class='hud'>");
    h.append("<div class='orb b3d'>3D</div>");
    h.append("<div><div class='bttl'>PARLORA 3D</div><div id='xpB' class='xpb'>⚡ 240 XP · Offline + Gemma</div></div>");
    h.append("<div class='sp'></div>");
    h.append("<button onclick='openLangs()' class='g3d pill'><span id='lFl'>🇵🇭</span><span id='lNm'>Tagalo</span>▾</button>");
    h.append("<button onclick='nextStyle()' class='g3d pill' style='color:var(--acc)'>✦<span id='stLb'>Flip</span></button>");
    h.append("<button onclick='goSofia()' class='g3d pill' title='Chat nativo'>🇮🇹</button>");
    h.append("</header>");
    h.append("<main id='main' class='main'></main>");
    h.append("<nav class='dock'>");
    h.append("<button id='t0' onclick='setTab(0)' class='ntab'><span class='ic'>🎓</span><span>Escolar</span></button>");
    h.append("<button id='t1' onclick='setTab(1)' class='ntab'><span class='ic'>📚</span><span>Vocab</span></button>");
    h.append("<button id='t2' onclick='setTab(2)' class='ntab'><span class='ic'>🌎</span><span>Vida</span></button>");
    h.append("<button id='t5' onclick='setTab(5)' class='ntab'><span class='ic'>🤖</span><span>Tutora</span></button>");
    h.append("<button id='t3' onclick='setTab(3)' class='ntab'><span class='ic'>🗂️</span><span>Cursos</span></button>");
    h.append("<button id='t4' onclick='setTab(4)' class='ntab'><span class='ic'>🎮</span><span>Otros</span></button>");
    h.append("</nav></div>");
    h.append("<div id='mov' class='mov' onclick='if(event.target===this)closeM()'><div class='mbox g3d'>");
    h.append("<div class='mhd'><div style='min-width:0'><div id='mEy' class='ey'></div><div id='mTt' style='font-size:16px;font-weight:900;margin-top:2px'></div></div><button onclick='closeM()' class='cx'>✕</button></div>");
    h.append("<div id='mBd' class='mbd'></div><div id='mFt' class='mft'></div></div></div>");

    h.append("<script>");
    h.append("var rX=0.35,rY=0,tX=0.35,tY=0,drg=false,px=0,py=0,accHex='#38bdf8';");
    h.append("var stars=[];for(var i=0;i<110;i++)stars.push({x:(Math.random()-.5)*9,y:(Math.random()-.5)*9,z:(Math.random()-.5)*7});");
    h.append("function init3D(){var c=document.getElementById('bg3d'),g=c.getContext('2d');");
    h.append("function rs(){var d=Math.min(window.devicePixelRatio||1,2);c.width=innerWidth*d;c.height=innerHeight*d;g.setTransform(d,0,0,d,0,0)}rs();addEventListener('resize',rs);");
    h.append("function dn(x,y){drg=true;px=x;py=y}function mv(x,y){if(!drg)return;tY+=(x-px)*.008;tX+=(y-py)*.006;px=x;py=y}function up(){drg=false}");
    h.append("addEventListener('touchstart',function(e){if(e.touches[0])dn(e.touches[0].clientX,e.touches[0].clientY)},{passive:true});");
    h.append("addEventListener('touchmove',function(e){if(e.touches[0])mv(e.touches[0].clientX,e.touches[0].clientY)},{passive:true});");
    h.append("addEventListener('touchend',up);addEventListener('mousedown',function(e){dn(e.clientX,e.clientY)});addEventListener('mousemove',function(e){mv(e.clientX,e.clientY)});addEventListener('mouseup',up);");
    h.append("function prj(x,y,z,w,h,rx,ry){var cy=Math.cos(ry),sy=Math.sin(ry),x1=x*cy-z*sy,z1=x*sy+z*cy,cx=Math.cos(rx),sx=Math.sin(rx),y2=y*cx-z1*sx,z2=y*sx+z1*cx,sc=410/(410+(z2+5.4)*58);return{x:w*.5+x1*110*sc,y:h*.34+y2*110*sc,s:sc}}");
    h.append("function fr(ts){var w=innerWidth,h=innerHeight,t=ts*.001;tY+=.0035;rX+=(tX-rX)*.08;rY+=(tY-rY)*.08;");
    h.append("g.fillStyle='#040711';g.fillRect(0,0,w,h);var gr=g.createRadialGradient(w*.5,h*.34,8,w*.5,h*.34,Math.min(w,h)*.55);gr.addColorStop(0,accHex+'38');gr.addColorStop(1,'rgba(4,7,17,0)');g.fillStyle=gr;g.fillRect(0,0,w,h);");
    h.append("g.fillStyle='rgba(224,242,254,.65)';for(var i=0;i<stars.length;i++){var p=prj(stars[i].x,stars[i].y,stars[i].z,w,h,rX*.3,rY*.4+t*.05);if(p.s>0){g.beginPath();g.arc(p.x,p.y,Math.max(.8,2*p.s),0,6.28);g.fill()}}");
    h.append("g.strokeStyle=accHex+'55';g.lineWidth=1;var R=1.6;");
    h.append("for(var lat=-60;lat<=60;lat+=30){var ph=lat*Math.PI/180,rl=R*Math.cos(ph),yl=R*Math.sin(ph);g.beginPath();for(var lo=0;lo<=360;lo+=20){var th=lo*Math.PI/180,p=prj(rl*Math.cos(th),yl,rl*Math.sin(th),w,h,rX,rY);lo===0?g.moveTo(p.x,p.y):g.lineTo(p.x,p.y)}g.stroke()}");
    h.append("for(var lo=0;lo<180;lo+=36){var th=lo*Math.PI/180;g.beginPath();for(var la=0;la<=360;la+=20){var ph=la*Math.PI/180,p=prj(R*Math.cos(ph)*Math.cos(th),R*Math.sin(ph),R*Math.cos(ph)*Math.sin(th),w,h,rX,rY);la===0?g.moveTo(p.x,p.y):g.lineTo(p.x,p.y)}g.stroke()}");
    h.append("g.strokeStyle=accHex+'85';g.lineWidth=1.5;[2.25,2.68].forEach(function(rd,ix){g.beginPath();for(var a=0;a<=360;a+=12){var th=a*Math.PI/180,p=prj(rd*Math.cos(th),Math.sin(th*2+t)*(ix?-.4:.35),rd*Math.sin(th),w,h,rX+(ix?-.7:.7),rY*(ix?-.6:1.1));a===0?g.moveTo(p.x,p.y):g.lineTo(p.x,p.y)}g.stroke()});");
    h.append("requestAnimationFrame(fr)}requestAnimationFrame(fr)}");

    h.append("var LANGS=[");
    h.append("{id:'TL',nm:'Filipino / Tagalo',sh:'Tagalo',fl:'🇵🇭',tts:'fil-PH',a1:'#38bdf8',a2:'#facc15',co:'Filipinas',tn:'Maya',skin:'#e8b594',hair:'#1e1b2e',shirt:'#0284c7',lip:'#e11d48',gr:'Kumusta ka!',wl:'Maligayang pagdating!',al:'A B K D E G H I L M N NG O P R S T U W Y',vw:'A E I O U — Igual al espanol',sy:'BA-BE-BI-BO-BU · KA-KE-KI · NGA-NGE-NGI',coL:[['Pula','Rojo'],['Asul','Azul'],['Dilaw','Amarillo'],['Berde','Verde'],['Puti','Blanco'],['Itim','Negro']],anL:[['Aso','Perro'],['Pusa','Gato'],['Ibon','Pajaro'],['Isda','Pez']],nuL:[['1','Isa'],['2','Dalawa'],['3','Tatlo'],['4','Apat'],['5','Lima'],['10','Sampu'],['20','Dalawampu'],['100','Isang daan']],maL:[['1+1=2','Isa dagdag isa ay dalawa'],['5-2=3','Lima bawas dalawa ay tatlo'],['3x4=12','Tatlo beses apat ay labindalawa']],prL:[['Ako','Yo'],['Ikaw/Ka','Tu'],['Siya','El/Ella'],['Tayo','Nosotros'],['Sila','Ellos']],gmL:[['Pasado','Kumain ako (Comi)'],['Presente','Kumakain ako (Como)'],['Futuro','Kakain ako (Comere)']],st:['Ang Bartender','Masayang nagtatrabaho si German sa barko at nakangiti sa mga bisita.','German trabaja feliz en el barco y sonrie a los huespedes.'],scL:[['Araw','Sol'],['Dagat','Mar'],['Hangin','Viento'],['Ulan','Lluvia']],cu:['Respeto con Po','Agrega po para respeto. Kuya (hermano) y Ate (hermana) generan amistad inmediata.'],lvL:[['Mahal kita','Te amo'],['Gusto kita','Me gustas'],['Ang ganda mo','Que hermosa eres'],['Namimiss kita','Te extrano']],slL:[['Tara!','Vamos!'],['Lodi!','Crack!'],['Sige!','Dale!'],['Ingat!','Cuidate!']],brL:[['Gusto mo ba ng yelo?','Quieres hielo?'],['Puwede bang patulong sa baso?','Me ayudas con los vasos?'],['Heto na po ang inumin ninyo.','Aqui tiene su bebida.']]},");
    h.append("{id:'ID',nm:'Indonesio',sh:'Indonesio',fl:'🇮🇩',tts:'id-ID',a1:'#fb7185',a2:'#f97316',co:'Indonesia',tn:'Sari',skin:'#dfa986',hair:'#191624',shirt:'#e11d48',lip:'#be123c',gr:'Apa kabar?',wl:'Selamat datang!',al:'A-Z (C suena CH, G siempre suave)',vw:'A E I O U — Limpias y directas',sy:'BA-BI-BU · CA(cha)-CI · NGA-NGI',coL:[['Merah','Rojo'],['Biru','Azul'],['Kuning','Amarillo'],['Hijau','Verde']],anL:[['Anjing','Perro'],['Kucing','Gato'],['Burung','Pajaro'],['Ikan','Pez']],nuL:[['1','Satu'],['2','Dua'],['3','Tiga'],['5','Lima'],['10','Sepuluh'],['100','Seratus']],maL:[['1+1=2','Satu tambah satu sama dengan dua'],['5-2=3','Lima kurang dua sama dengan tiga']],prL:[['Saya','Yo'],['Kamu','Tu'],['Dia','El/Ella'],['Kita','Nosotros'],['Mereka','Ellos']],gmL:[['Pasado','Saya sudah minum'],['Presente','Saya sedang minum'],['Futuro','Saya akan minum']],st:['Teman di Kapal','German bekerja di bar kapal pesiar bersama teman dari Indonesia.','German trabaja en el bar del crucero con amigos de Indonesia.'],scL:[['Matahari','Sol'],['Laut','Mar'],['Angin','Viento'],['Hujan','Lluvia']],cu:['Mas y Mbak','Llama Mas o Mbak a tus companeros y di Terima kasih banyak.'],lvL:[['Aku cinta kamu','Te amo'],['Kamu cantik sekali','Eres muy hermosa'],['Aku kangen kamu','Te extrano']],slL:[['Siap!','Listo!'],['Mantap!','Brutal!'],['Santai aja','Relajate!'],['Semangat!','Animo!']],brL:[['Mau pakai es batu?','Quiere con hielo?'],['Bisa bantu ambil gelas?','Me ayudas con vasos?'],['Ini minumannya, silakan!','Aqui esta su bebida!']]},");
    h.append("{id:'IT',nm:'Italiano',sh:'Italiano',fl:'🇮🇹',tts:'it-IT',a1:'#34d399',a2:'#f43f5e',co:'Italia',tn:'Sofia',skin:'#f4ccb0',hair:'#3b221a',shirt:'#059669',lip:'#e11d48',gr:'Ciao, come stai?',wl:'Benvenuto!',al:'21 letras. C+e/i=CH, GN=N, GLI=LLI',vw:'A E I O U — Abiertas y musicales',sy:'CIA-CIO · GHI-GHE · GNA-GNE · SCI',coL:[['Rosso','Rojo'],['Blu','Azul'],['Giallo','Amarillo'],['Verde','Verde']],anL:[['Cane','Perro'],['Gatto','Gato'],['Uccello','Pajaro'],['Pesce','Pez']],nuL:[['1','Uno'],['2','Due'],['3','Tre'],['5','Cinque'],['10','Dieci'],['100','Cento']],maL:[['1+1=2','Uno piu uno fa due'],['5-2=3','Cinque meno due fa tre']],prL:[['Io','Yo'],['Tu','Tu'],['Lui/Lei','El/Ella/Usted'],['Noi','Nosotros'],['Loro','Ellos']],gmL:[['Pasado','Ho bevuto / Sono andato'],['Presente','Bevo / Preparo'],['Futuro','Berro / Preparero']],st:['Una Sera al Bar','German prepara un Negroni perfetto con ghiaccio grande e scorza d arancia.','German prepara un Negroni perfecto con hielo grande y naranja.'],scL:[['Sole','Sol'],['Mare','Mar'],['Vento','Viento'],['Pioggia','Lluvia']],cu:['Arte del Aperitivo','Usa Lei y Vorrei con huespedes en barra VIP.'],lvL:[['Ti amo','Te amo'],['Mi piaci tanto','Me gustas mucho'],['Sei bellissima','Eres bellisima'],['Mi manchi','Te extrano']],slL:[['Figurati!','Faltaria mas!'],['Dai!','Vamos!'],['Magari!','Ojala!'],['Boh!','Ni idea!']],brL:[['Desidera con ghiaccio o liscio?','Con hielo o solo?'],['Arriva subito!','Sale enseguida!'],['Le consiglio il nostro Negroni.','Le recomiendo nuestro Negroni.']]},");
    h.append("{id:'EN',nm:'Ingles',sh:'Ingles',fl:'🇺🇸',tts:'en-US',a1:'#60a5fa',a2:'#f43f5e',co:'EE.UU. / UK',tn:'Emma',skin:'#f7d4bc',hair:'#9a6533',shirt:'#2563eb',lip:'#db2777',gr:'Hey! How is it going?',wl:'Welcome aboard!',al:'A-Z (26 letras). Atencion a TH y R suave',vw:'A(ei) E(i) I(ai) O(ou) U(iu)',sy:'SH(shake) · CH(cheers) · TH(thank)',coL:[['Red','Rojo'],['Blue','Azul'],['Yellow','Amarillo'],['Green','Verde']],anL:[['Dog','Perro'],['Cat','Gato'],['Bird','Pajaro'],['Fish','Pez']],nuL:[['1','One'],['2','Two'],['3','Three'],['5','Five'],['10','Ten'],['100','One hundred']],maL:[['1+1=2','One plus one equals two'],['5-2=3','Five minus two equals three']],prL:[['I','Yo'],['You','Tu/Usted'],['He/She','El/Ella'],['We','Nosotros'],['They','Ellos']],gmL:[['Pasado','I poured / I went'],['Presente','I pour / I am pouring'],['Futuro','I will pour']],st:['Sunset on Deck','German crafts two crisp Espresso Martinis with a warm smile.','German prepara dos Espresso Martinis con una calida sonrisa.'],scL:[['Sun','Sol'],['Ocean','Oceano'],['Wind','Viento'],['Rain','Lluvia']],cu:['Hospitalidad 5 Estrellas','Usa My pleasure, May I suggest y Would you care for.'],lvL:[['I love you','Te amo'],['I really like you','Me gustas mucho'],['You look stunning','Te ves increible']],slL:[['My pleasure!','Un placer!'],['Coming right up!','Sale ya!'],['No worries!','Sin problema!']],brL:[['Neat or on the rocks?','Solo o con hielo?'],['Behind you!','Paso detras!'],['May I suggest our reserve tequila?','Sugiero nuestro tequila reserva?']]},");
    h.append("{id:'DE',nm:'Aleman',sh:'Aleman',fl:'🇩🇪',tts:'de-DE',a1:'#fbbf24',a2:'#ef4444',co:'Alemania',tn:'Lena',skin:'#f6d5be',hair:'#d4a34a',shirt:'#d97706',lip:'#e11d48',gr:'Hallo! Wie geht es dir?',wl:'Herzlich willkommen!',al:'A-Z + A O U ss. EI=ai, IE=i, W=v, SCH=sh',vw:'A E I O U + A O U',sy:'SCHA-SCHE · EI(Eis) · IE(Bier)',coL:[['Rot','Rojo'],['Blau','Azul'],['Gelb','Amarillo'],['Grun','Verde']],anL:[['Hund','Perro'],['Katze','Gato'],['Vogel','Pajaro'],['Fisch','Pez']],nuL:[['1','Eins'],['2','Zwei'],['3','Drei'],['5','Funf'],['10','Zehn'],['100','Hundert']],maL:[['1+1=2','Eins plus eins ist zwei'],['5-2=3','Funf minus zwei ist drei']],prL:[['Ich','Yo'],['Du','Tu'],['Er/Sie','El/Ella'],['Wir','Nosotros'],['Sie','Usted']],gmL:[['Pasado','Ich habe getrunken'],['Presente','Ich trinke'],['Futuro','Ich werde trinken']],st:['An der Bar','Die Gaste bestellen ein kaltes Bier und einen Gin Tonic.','Los huespedes piden cerveza fria y Gin Tonic.'],scL:[['Sonne','Sol'],['Meer','Mar'],['Wind','Viento'],['Regen','Lluvia']],cu:['Precision y Cortesia','Sustantivos con mayuscula y Sie formal con clientes.'],lvL:[['Ich liebe dich','Te amo'],['Ich mag dich sehr','Me gustas mucho'],['Du bist wunderschon','Eres hermosa']],slL:[['Alles klar!','Todo claro!'],['Feierabend!','Fin de turno!'],['Genau!','Exacto!'],['Prost!','Salud!']],brL:[['Mit Eis oder ohne Eis?','Con hielo o sin hielo?'],['Kommt sofort!','Sale enseguida!'],['Was mochten Sie trinken?','Que le gustaria beber?']]},");
    h.append("{id:'FR',nm:'Frances',sh:'Frances',fl:'🇫🇷',tts:'fr-FR',a1:'#818cf8',a2:'#f43f5e',co:'Francia',tn:'Camille',skin:'#f5d0b5',hair:'#4a2511',shirt:'#4f46e5',lip:'#be123c',gr:'Bonjour ! Comment ca va ?',wl:'Bienvenue a bord !',al:'A-Z con acentos. OU=u, OI=ua, EAU=o',vw:'A E I O U + nasales',sy:'CH(sh) · OI(ua) · OU(u) · GN(n)',coL:[['Rouge','Rojo'],['Bleu','Azul'],['Jaune','Amarillo'],['Vert','Verde']],anL:[['Chien','Perro'],['Chat','Gato'],['Oiseau','Pajaro'],['Poisson','Pez']],nuL:[['1','Un'],['2','Deux'],['3','Trois'],['5','Cinq'],['10','Dix'],['100','Cent']],maL:[['1+1=2','Un plus un egale deux'],['5-2=3','Cinq moins deux egale trois']],prL:[['Je','Yo'],['Tu','Tu'],['Il/Elle','El/Ella'],['Nous','Nosotros'],['Vous','Usted']],gmL:[['Pasado','J ai bu'],['Presente','Je bois'],['Futuro','Je boirai']],st:['Service Elegant','Une cliente demande un Espresso Martini et German sourit.','Una clienta pide Espresso Martini y German sonrie.'],scL:[['Soleil','Sol'],['Mer','Mar'],['Vent','Viento'],['Pluie','Lluvia']],cu:['Regla de Bonjour','Di siempre Bonjour o Bonsoir antes de hablar.'],lvL:[['Je t aime','Te amo'],['Tu me plais beaucoup','Me gustas mucho'],['Tu es magnifique','Eres magnifica']],slL:[['Pas de souci !','Sin problema!'],['C est nickel !','Impecable!'],['Sante !','Salud!']],brL:[['Avec glacons ou sans glacons ?','Con hielo o sin hielo?'],['Voici votre cocktail !','Aqui tiene su coctel!']]},");
    h.append("{id:'PT',nm:'Portugues',sh:'Portugues',fl:'🇧🇷',tts:'pt-BR',a1:'#22c55e',a2:'#facc15',co:'Brasil',tn:'Clara',skin:'#e2ae88',hair:'#2b1810',shirt:'#16a34a',lip:'#e11d48',gr:'Ola! Tudo bem?',wl:'Seja bem-vindo!',al:'A-Z + c a o. En Brasil D+i=YI, T+i=CHI',vw:'A E I O U + nasales AO',sy:'DI(yi) · TI(chi) · LH(ll) · NH(n)',coL:[['Vermelho','Rojo'],['Azul','Azul'],['Amarelo','Amarillo'],['Verde','Verde']],anL:[['Cachorro','Perro'],['Gato','Gato'],['Passaro','Pajaro'],['Peixe','Pez']],nuL:[['1','Um'],['2','Dois'],['3','Tres'],['5','Cinco'],['10','Dez'],['100','Cem']],maL:[['1+1=2','Um mais um e igual a dois'],['5-2=3','Cinco menos dois e igual a tres']],prL:[['Eu','Yo'],['Voce','Tu/Usted'],['Ele/Ela','El/Ella'],['Nos','Nosotros'],['Eles','Ellos']],gmL:[['Pasado','Eu bebi'],['Presente','Eu bebo'],['Futuro','Eu vou beber']],st:['Noite de Caipirinha','German prepara uma Caipirinha bem gelada com alegria.','German prepara una Caipirinha bien fria con alegria.'],scL:[['Sol','Sol'],['Mar','Mar'],['Vento','Viento'],['Chuva','Lluvia']],cu:['Calidez Brasilena','Pois nao = Con mucho gusto. Obrigado (hombre) / Obrigada (mujer).'],lvL:[['Eu te amo','Te amo'],['Gosto muito de voce','Me gustas mucho'],['Voce e linda','Eres linda']],slL:[['Beleza!','Genial!'],['Valeu!','Gracias!'],['Bora!','Vamos!'],['Show de bola!','Excelente!']],brL:[['Com gelo ou sem gelo?','Con hielo o sin hielo?'],['Aqui esta sua bebida!','Aqui esta su bebida!']]},");
    h.append("{id:'ES',nm:'Espanol',sh:'Espanol',fl:'🇪🇸',tts:'es-ES',a1:'#f59e0b',a2:'#ef4444',co:'Mundo Hispano',tn:'Nova',skin:'#eec09e',hair:'#291711',shirt:'#ea580c',lip:'#e11d48',gr:'Hola! Como estas?',wl:'Bienvenido a bordo!',al:'27 letras incluyendo la N',vw:'A E I O U — 5 sonidos puros',sy:'BA-BE-BI · CHA-CHE · LLA-LLE',coL:[['Rojo','Red'],['Azul','Blue'],['Amarillo','Yellow'],['Verde','Green']],anL:[['Perro','Dog'],['Gato','Cat'],['Pajaro','Bird'],['Pez','Fish']],nuL:[['1','Uno'],['2','Dos'],['3','Tres'],['5','Cinco'],['10','Diez'],['100','Cien']],maL:[['1+1=2','Uno mas uno igual a dos'],['5-2=3','Cinco menos dos igual a tres']],prL:[['Yo','I'],['Tu/Usted','You'],['El/Ella','He/She'],['Nosotros','We'],['Ellos','They']],gmL:[['Pasado','Prepare / Servi'],['Presente','Preparo / Sirvo'],['Futuro','Preparare']],st:['Excelencia en Barra','Cada servicio es una oportunidad con hospitalidad y sonrisa.','Every shift is a chance with hospitality.'],scL:[['Sol','Sun'],['Mar','Sea'],['Viento','Wind'],['Lluvia','Rain']],cu:['Hospitalidad Latina','Cercania, energia positiva y profesionalismo.'],lvL:[['Te amo','I love you'],['Me encantas','I adore you'],['Eres increible','You are amazing']],slL:[['Pura vida!','Genial (CR)'],['Que chido!','Genial (MX)'],['De una!','Claro (CO)']],brL:[['Con hielo grande o solo?','Large ice or neat?'],['Sale enseguida!','Coming right up!']]}];");

    h.append("var SMODS=[['alpha','🔤','Abecedario','Letras y sonidos'],['syl','🧩','Silabas','Combinaciones'],['vow','🗣️','Vocales','Pronunciacion'],['col','🎨','Colores','Paleta basica'],['ani','🐾','Animales','Fauna clave'],['num','🔢','Contar 1-100','Numeros'],['rw','✍️','Leer y escribir','Lectura base'],['pro','👤','Pronombres','Yo, tu, el'],['sen','💬','Oraciones','Estructura'],['math','➗','Matematicas','Cuentas y sumas'],['gram','⏳','Pas-Pres-Fut','3 tiempos'],['story','📖','Cuentos','Lectura corta'],['sci','🌊','Ciencias','Naturaleza'],['cult','🏛️','Cultura','Respeto local'],['adv','🚀','Avanzado','Fluidez VIP'],['exam','🏆','Examen final','Quiz completo']];");
    h.append("var VCATS=[['verbs','⚡','Verbos',[['Beber','Uminom','Minum','Bere','Drink','Trinken','Boire','Beber','Beber'],['Comer','Kumain','Makan','Mangiare','Eat','Essen','Manger','Comer','Comer'],['Trabajar','Magtrabaho','Kerja','Lavorare','Work','Arbeiten','Travailler','Trabalhar','Trabajar'],['Ayudar','Tumulong','Bantu','Aiutare','Help','Helfen','Aider','Ajudar','Ayudar']]],['food','🍽️','Comida',[['Arroz','Kanin','Nasi','Riso','Rice','Reis','Riz','Arroz','Arroz'],['Pollo','Manok','Ayam','Pollo','Chicken','Hahnchen','Poulet','Frango','Pollo'],['Pescado','Isda','Ikan','Pesce','Fish','Fisch','Poisson','Peixe','Pescado']]],['fruits','🥭','Frutas',[['Mango','Mangga','Mangga','Mango','Mango','Mango','Mangue','Manga','Mango'],['Lima','Kalamansi','Jeruk nipis','Lime','Lime','Limette','Citron vert','Limao','Lima'],['Pina','Pinya','Nanas','Ananas','Pineapple','Ananas','Ananas','Abacaxi','Pina']]],['family','👨‍👩‍👧','Familia',[['Madre','Nanay','Ibu','Madre','Mother','Mutter','Mere','Mae','Madre'],['Padre','Tatay','Ayah','Padre','Father','Vater','Pere','Pai','Padre'],['Amigo','Kaibigan','Teman','Amico','Friend','Freund','Ami','Amigo','Amigo']]],['body','🧍','Cuerpo',[['Cabeza','Ulo','Kepala','Testa','Head','Kopf','Tete','Cabeca','Cabeza'],['Mano','Kamay','Tangan','Mano','Hand','Hand','Main','Mao','Mano'],['Corazon','Puso','Hati','Cuore','Heart','Herz','Coeur','Coracao','Corazon']]],['time','🕒','Tiempo',[['Ahora','Ngayon','Sekarang','Adesso','Now','Jetzt','Maintenant','Agora','Ahora'],['Hoy','Ngayong araw','Hari ini','Oggi','Today','Heute','Aujourd hui','Hoje','Hoy'],['Manana','Bukas','Besok','Domani','Tomorrow','Morgen','Demain','Amanha','Manana']]],['weather','⛅','Clima',[['Soleado','Maaraw','Cerah','Soleggiato','Sunny','Sonnig','Ensoleille','Ensolarado','Soleado'],['Lluvia','Ulan','Hujan','Pioggia','Rain','Regen','Pluie','Chuva','Lluvia']]],['money','💵','Dinero',[['Cuenta','Bill','Tagihan','Conto','Check','Rechnung','Addition','Conta','Cuenta'],['Propina','Tip','Tip','Mancia','Tip','Trinkgeld','Pourboire','Gorjeta','Propina']]],['trans','🚢','Transporte',[['Crucero','Barko','Kapal pesiar','Nave','Cruise ship','Schiff','Paquebot','Navio','Crucero'],['Puerto','Pantalan','Pelabuhan','Porto','Port','Hafen','Port','Porto','Puerto']]],['emerg','🚨','Emergencia',[['Ayuda!','Tulong!','Tolong!','Aiuto!','Help!','Hilfe!','Au secours !','Socorro!','Ayuda!'],['Alergia','Allergy','Alergi','Allergia','Allergy','Allergie','Allergie','Alergia','Alergia']]],['emo','💫','Emociones',[['Feliz','Masaya','Senang','Felice','Happy','Glucklich','Heureux','Feliz','Feliz'],['Cansado','Pagod','Capek','Stanco','Tired','Mude','Fatigue','Cansado','Cansado']]],['cort','🤝','Cortesia',[['Por favor','Pakiusap / Po','Tolong','Per favore','Please','Bitte','S il vous plait','Por favor','Por favor'],['Gracias','Maraming salamat po','Terima kasih banyak','Grazie mille','Thank you','Vielen Dank','Merci beaucoup','Muito obrigado','Muchas gracias']]]];");
    h.append("var RBLKS=[['greet','👋','Saludos','Manana, tarde y noche'],['intro','🪪','Presentarse','Nombre y puesto a bordo'],['ask','❓','Hacer preguntas','Que, donde, cuanto'],['faq','💡','Preguntas frecuentes','Dudas de huespedes'],['bar','🍸','En el Bar','Cocteles y hielo VIP'],['crew','🚢','Con companeros (8 paises)','Todos los idiomas a bordo'],['love','❤️','Amor / Ligar','Cumplidos y romance'],['slang','🔥','Slang en 8 idiomas','Modismos reales']];");
    h.append("var STYLES=[['flip','Flip'],['bento','Bento'],['cyber','Cyber'],['edit','Edit']];");

    h.append("var S={li:0,tb:5,si:0,xp:240,dq:'',ph:[],fd:[],ch:{},ls:{},gemmaDirect:true,lastQ:'',avState:'idle'};");
    h.append("function toast(m){if(window.AndroidStudio)AndroidStudio.showToast(m)}");
    h.append("function esc(s){return String(s||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/\"/g,'&quot;')}");
    h.append("function spk(t,code,spd){setAvState('talking');if(window.AndroidStudio)AndroidStudio.speak(t,code||LANGS[S.li].tts,spd||1.0);setTimeout(function(){setAvState('idle')},2200)}");
    h.append("function shd(t,code){setAvState('talking');if(window.AndroidStudio)AndroidStudio.shadow(t,code||LANGS[S.li].tts);setTimeout(function(){setAvState('idle')},4800)}");
    h.append("function svCard(t){if(window.AndroidStudio)AndroidStudio.saveCard(t)}");
    h.append("function cpTxt(t){if(window.AndroidStudio)AndroidStudio.copyText(t)}");
    h.append("function addXp(n){if(window.AndroidStudio)S.xp=AndroidStudio.addXp(n);else S.xp+=n;document.getElementById('xpB').textContent='⚡ '+S.xp+' XP · Offline + Gemma'}");
    h.append("function goSofia(){if(window.AndroidStudio)AndroidStudio.closeToSofia()}");
    h.append("function setAvState(st){S.avState=st;var b=document.getElementById('avBox');if(b){b.className='avbox '+(st||'idle')}}");

    h.append("function renderTutorSvg(L){return \"<svg class='avsvg' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'>\"+");
    h.append("\"<path d='M18 46 C18 16,82 16,82 46 L86 84 C74 92,26 92,14 84 Z' fill='\"+L.hair+\"'/>\"+");
    h.append("\"<path d='M22 96 C24 76,76 76,78 96 Z' fill='\"+L.shirt+\"'/>\"+");
    h.append("\"<rect x='43' y='65' width='14' height='14' rx='6' fill='\"+L.skin+\"'/>\"+");
    h.append("\"<ellipse cx='50' cy='46' rx='22' ry='25' fill='\"+L.skin+\"'/>\"+");
    h.append("\"<path d='M27 38 C32 22,68 22,73 38 C64 28,36 28,27 38 Z' fill='\"+L.hair+\"'/>\"+");
    h.append("\"<g class='eye-lid'><ellipse cx='41' cy='45' rx='3.2' ry='3.6' fill='#0f172a'/><circle cx='42' cy='43.8' r='1.1' fill='#fff'/></g>\"+");
    h.append("\"<g class='eye-lid'><ellipse cx='59' cy='45' rx='3.2' ry='3.6' fill='#0f172a'/><circle cx='60' cy='43.8' r='1.1' fill='#fff'/></g>\"+");
    h.append("\"<path d='M36 39 Q41 36 46 39' stroke='\"+L.hair+\"' stroke-width='2' fill='none' stroke-linecap='round'/>\"+");
    h.append("\"<path d='M54 39 Q59 36 64 39' stroke='\"+L.hair+\"' stroke-width='2' fill='none' stroke-linecap='round'/>\"+");
    h.append("\"<ellipse cx='35' cy='53' rx='4' ry='2' fill='#fb7185' opacity='.35'/><ellipse cx='65' cy='53' rx='4' ry='2' fill='#fb7185' opacity='.35'/>\"+");
    h.append("\"<g class='mouth-talk' style='transform-origin:50px 59px'><path d='M43 58 Q50 64 57 58' stroke='\"+L.lip+\"' stroke-width='2.6' fill='none' stroke-linecap='round'/></g>\"+");
    h.append("\"</svg>\"}");

    h.append("function loadF(){try{var r=window.AndroidStudio?AndroidStudio.loadFolders():'';if(r){S.fd=JSON.parse(r);return}}catch(e){}S.fd=[{nm:'Mi Carpeta VIP · Tagalo',lg:'🇵🇭 Tagalo',cs:[{tt:'Turno de Barra',sm:'Curso en tarjetas 3D.',cd:[{tg:'Bar VIP',fr:'Puwede bang patulong sa yelo?',bk:'Me ayudas con el hielo?',nt:'Uso diario a bordo.',im:''}]}]}]}");
    h.append("function saveF(){try{if(window.AndroidStudio)AndroidStudio.saveFolders(JSON.stringify(S.fd))}catch(e){}}");
    h.append("function theme(){var L=LANGS[S.li],rs=document.documentElement.style;rs.setProperty('--acc',L.a1);rs.setProperty('--acc2',L.a2);rs.setProperty('--glow',L.a1+'66');accHex=L.a1;document.getElementById('lFl').textContent=L.fl;document.getElementById('lNm').textContent=L.sh;document.getElementById('stLb').textContent=STYLES[S.si][1];document.getElementById('xpB').textContent='⚡ '+S.xp+' XP · Offline + Gemma'}");
    h.append("function nextStyle(){S.si=(S.si+1)%STYLES.length;theme();toast('Tarjetas: '+STYLES[S.si][1]);render()}");
    h.append("function setTab(t){S.tb=t;render()}");

    h.append("function card(it,ix,tts){var st=STYLES[S.si][0],fr=esc(it.fr),bk=esc(it.bk),nt=esc(it.nt||''),tg=esc(it.tg||LANGS[S.li].sh),sf=String(it.fr||'').replace(/'/g,\"\\\\'\").replace(/\"/g,'&quot;'),ta=tts?\"'\"+tts+\"'\":'\"\"',im=it.im?\"<img src='\"+it.im+\"' class='cimg'>\":'';");
    h.append("if(st==='flip')return \"<div class='fsc' onclick=\\\"this.querySelector('.fcd').classList.toggle('flp')\\\"><div class='fcd'><div class='ff ff1'><div class='mtop'><span class='ctag'>\"+tg+\"</span><span style='font-size:9.5px;color:#94a3b8'>↻ Girar 3D</span></div><div class='cfr'>\"+fr+\"</div><div class='mtop'><button class='maud' onclick=\\\"event.stopPropagation();spk('\"+sf+\"',\"+ta+\",1)\\\">🔊 Oir</button><span style='font-size:10px;color:var(--acc);font-weight:900'>#\"+(ix+1)+\"</span></div></div><div class='ff ff2'><div class='mtop'><span class='ey'>SIGNIFICADO</span><span style='font-size:9.5px;color:#cbd5e1'>↻ Volver</span></div><div class='cbk' style='color:#fff;font-size:14.5px'>\"+bk+\"</div><div class='cnt'>\"+nt+\"</div><div style='text-align:right'><button class='b3d pill' onclick=\\\"event.stopPropagation();spk('\"+sf+\"',\"+ta+\",0.75)\\\">🐢 Lento</button></div></div></div></div>\";");
    h.append("if(st==='bento')return \"<div class='cbento'>\"+im+\"<div class='mtop'><span class='ctag'>\"+tg+\"</span><button class='maud' onclick=\\\"spk('\"+sf+\"',\"+ta+\",1)\\\">🔊 Oir</button></div><div class='cfr'>\"+fr+\"</div><div style='padding:8px;border-radius:12px;background:rgba(0,0,0,.35)'><div class='cbk'>\"+bk+\"</div>\"+(nt?\"<div class='cnt'>\"+nt+\"</div>\":'')+\"</div></div>\";");
    h.append("if(st==='cyber')return \"<div class='ccyber'>\"+im+\"<div class='mtop'><span class='ey'>◈ \"+tg+\"</span><button class='b3d pill' onclick=\\\"spk('\"+sf+\"',\"+ta+\",1)\\\">▶ AUDIO</button></div><div class='cfr'>\"+fr+\"</div><div class='cbk' style='color:#fde047'>→ \"+bk+\"</div>\"+(nt?\"<div class='cnt'>\"+nt+\"</div>\":'')+\"</div>\";");
    h.append("return \"<div class='cedit'>\"+im+\"<div class='mtop'><div><div class='ey' style='color:#94a3b8'>\"+tg+\"</div><div class='cfr' style='font-size:15px'>\"+fr+\"</div><div class='cbk'>\"+bk+\"</div>\"+(nt?\"<div class='cnt'>\"+nt+\"</div>\":'')+\"</div><button class='maud' onclick=\\\"spk('\"+sf+\"',\"+ta+\",1)\\\">🔊</button></div></div>\"}");

    h.append("function render(){theme();for(var i=0;i<6;i++){var el=document.getElementById('t'+i);if(el)el.className='ntab'+(i===S.tb?' on':'')}var m=document.getElementById('main');m.scrollTop=0;");
    h.append("if(S.tb===0)rSchool(m);else if(S.tb===1)rVocab(m);else if(S.tb===2)rReal(m);else if(S.tb===3)rFolders(m);else if(S.tb===4)rOthers(m);else rTutor(m)}");

    // TAB 5: TUTORAS ANIMADAS CON RESPUESTA INLINE (SIN SALIR NUNCA DE PARLORA 3D)
    h.append("function ensureChat(L){if(!S.ch[L.id]){S.ls[L.id]=0;S.ch[L.id]=[{u:false,ph:L.gr+' '+L.wl,tr:'Hola! Soy Prof. '+L.tn+' ('+L.nm+').',ex:'Escribeme cualquier pregunta y te respondo aqui mismo sin salir de esta pantalla.'}]}}");
    h.append("function rTutor(m){var L=LANGS[S.li];ensureChat(L);var hist=S.ch[L.id],lsn=(S.ls[L.id]||0)+1;");
    h.append("var strip=LANGS.map(function(lg,ix){return \"<button onclick='S.li=\"+ix+\";render()' class='tchip\"+(ix===S.li?' on':'')+\"'>\"+lg.fl+' '+lg.tn+\"</button>\"}).join('');");
    h.append("var msgs=hist.map(function(it,ix){if(it.u)return \"<div class='tbub-u'>\"+esc(it.txt)+\"</div>\";");
    h.append("var sf=String(it.ph||it.tr||'').replace(/'/g,\"\\\\'\").replace(/\"/g,'&quot;');");
    h.append("return \"<div class='tbub-a'><div class='mtop' style='margin-bottom:5px'><span style='font-size:10.5px;font-weight:900;color:var(--acc)'>\"+L.fl+' Prof. '+L.tn+' · '+L.sh+\"</span><span style='font-size:9.5px;color:#94a3b8'>\"+(it.src||'Profesora IA')+\"</span></div>\"+(it.ph?\"<div style='font-size:15.5px;font-weight:900;color:#fff;line-height:1.35;white-space:pre-line'>\"+esc(it.ph)+\"</div>\":'')+(it.tr?\"<div style='font-size:13px;font-weight:700;color:#bae6fd;margin-top:4px;white-space:pre-line'>\"+esc(it.tr)+\"</div>\":'')+(it.ex?\"<div style='font-size:11.5px;color:#cbd5e1;margin-top:5px;line-height:1.45;white-space:pre-line'>\"+esc(it.ex)+\"</div>\":'')+\"<div class='tact-row'><button class='tact-btn' onclick=\\\"spk('\"+sf+\"','\"+L.tts+\"',1)\\\" title='Oir'>▶</button><button class='tact-btn' onclick=\\\"spk('\"+sf+\"','\"+L.tts+\"',0.75)\\\" title='Lento'>🐢</button><button class='tact-btn' onclick=\\\"shd('\"+sf+\"','\"+L.tts+\"')\\\" title='Shadowing'>◎</button><button class='tact-btn' onclick='explainMore(\"+ix+\")' title='Explicar'>✦</button><button class='tact-btn' onclick=\\\"svCard('\"+sf+\"')\\\" title='Flashcard'>♡</button><button class='tact-btn' onclick=\\\"cpTxt('\"+sf+\"')\\\" title='Copiar'>⧉</button><button class='tact-btn del' onclick='delMsg(\"+ix+\")' title='Borrar'>✕</button></div></div>\"}).join('');");
    h.append("m.innerHTML=\"<div class='tstrip'>\"+strip+\"</div>\"+");
    h.append("\"<div class='g3d thead'><div id='avBox' class='avbox \"+S.avState+\"'>\"+renderTutorSvg(L)+\"</div><div style='flex:1;min-width:0'><div style='font-size:15px;font-weight:900;color:#fff'>Prof. \"+L.tn+\" · \"+L.sh+\"</div><div style='font-size:10.5px;color:var(--acc);font-weight:700'>● Profesora activa · Leccion \"+lsn+\"/8</div><div class='tmode-row'><button onclick='S.gemmaDirect=true;render()' class='tmode-pill\"+(S.gemmaDirect?' on':'')+\"'>🧠 Gemma Aqui</button><button onclick='S.gemmaDirect=false;render()' class='tmode-pill\"+(!S.gemmaDirect?' on':'')+\"'>⚡ Instantaneo</button></div></div></div>\"+");
    h.append("\"<div class='tchat'>\"+msgs+\"</div>\"+");
    h.append("\"<div class='tstrip'><button onclick='nextLesson()' class='b3d pill'>🎓 Siguiente Leccion</button><button onclick=\\\"quickAsk('buenos dias')\\\" class='g3d pill'>👋 Buenos dias</button><button onclick=\\\"quickAsk('gramatica')\\\" class='g3d pill'>⏳ Gramatica</button><button onclick=\\\"quickAsk('hielo')\\\" class='g3d pill'>🍸 Bar VIP</button><button onclick=\\\"quickAsk('te amo')\\\" class='g3d pill'>❤️ Amor</button><button onclick=\\\"quickAsk('slang')\\\" class='g3d pill'>🔥 Slang</button></div>\"+");
    h.append("\"<div class='g3d hero' style='padding:10px'><div style='display:flex;gap:7px'><input id='tInp' class='inp' placeholder='Pregunta a Prof. \"+L.tn+\" en \"+L.sh+\" o espanol...' onkeydown=\\\"if(event.key==='Enter')sendTutor()\\\"><button onclick='sendTutor()' class='b3d abtn' style='width:46px;flex-shrink:0'>➤</button></div></div>\";");
    h.append("m.scrollTop=m.scrollHeight}");

    h.append("window.onGemmaReply=function(langId,idx,txt,done){var arr=S.ch[langId];if(!arr||!arr[idx])return;arr[idx].ph=txt;arr[idx].tr='';arr[idx].ex='';arr[idx].src=done?'🧠 Gemma Local':'🧠 Escribiendo...';setAvState(done?'talking':'thinking');if(done){setTimeout(function(){setAvState('idle')},1800)}if(S.tb===5&&LANGS[S.li].id===langId)render()};");
    h.append("window.onGemmaFallback=function(langId,idx,rawJson){var arr=S.ch[langId];if(!arr||!arr[idx])return;var r=null;try{r=JSON.parse(rawJson)}catch(e){}if(r){arr[idx].ph=r.phrase||'';arr[idx].tr=r.tr||'';arr[idx].ex=r.exp||'';arr[idx].src='⚡ Motor '+langId;var L=LANGS[S.li];if(L.id===langId&&r.phrase)spk(r.phrase,L.tts,1)}setAvState('idle');if(S.tb===5&&LANGS[S.li].id===langId)render()};");

    h.append("function delMsg(ix){var L=LANGS[S.li];if(S.ch[L.id]){S.ch[L.id].splice(ix,1);render()}}");
    h.append("function explainMore(ix){var L=LANGS[S.li],it=S.ch[L.id]&&S.ch[L.id][ix];if(!it)return;var q='Explica paso a paso esta frase en '+L.nm+': '+(it.ph||it.tr);S.ch[L.id].push({u:true,txt:'✦ Explicar mejor'});var newIdx=S.ch[L.id].length;S.ch[L.id].push({u:false,ph:'🧠 Prof. '+L.tn+' esta analizando...',tr:'',ex:'',src:'🧠 Pensando...'});setAvState('thinking');render();if(window.AndroidStudio)AndroidStudio.askGemmaInline(L.id,q,newIdx)}");

    h.append("function nextLesson(){var L=LANGS[S.li];ensureChat(L);var n=(S.ls[L.id]||0)%8;S.ls[L.id]=n+1;var ph='',tr='',ex='';");
    h.append("if(n===0){ph=L.gr+' '+L.wl;tr='Leccion 1: Saludos en '+L.sh;ex='Repite con ▶ y 🐢 (lento). Tip: '+L.cu[1]}");
    h.append("else if(n===1){ph=L.al;tr='Leccion 2: Abecedario y vocales';ex='Vocales: '+L.vw+'\\nSilabas: '+L.sy}");
    h.append("else if(n===2){ph=L.prL.map(function(x){return x[0]}).join(' · ');tr='Leccion 3: Pronombres';ex=L.prL.map(function(x){return x[0]+' = '+x[1]}).join(' | ')}");
    h.append("else if(n===3){ph=L.gmL[1][1];tr='Leccion 4: Pasado - Presente - Futuro';ex=L.gmL.map(function(x){return x[0]+': '+x[1]}).join('\\n')}");
    h.append("else if(n===4){ph=L.maL[0][1];tr='Leccion 5: Numeros y Matematicas';ex=L.nuL.map(function(x){return x[0]+'='+x[1]}).join(' · ')}");
    h.append("else if(n===5){ph=L.brL[0][0];tr='Leccion 6: Bar VIP';ex=L.brL.map(function(x){return x[0]+' -> '+x[1]}).join('\\n')}");
    h.append("else if(n===6){ph=L.st[1];tr='Leccion 7: Lectura ('+L.st[0]+')';ex=L.st[2]}");
    h.append("else{ph=L.slL.map(function(x){return x[0]}).join(' · ');tr='Leccion 8: Slang real';ex=L.slL.map(function(x){return x[0]+' = '+x[1]}).join(' | ')}");
    h.append("S.ch[L.id].push({u:false,ph:ph,tr:tr,ex:ex,src:'🎓 Clase Guiada'});addXp(10);render();spk(ph,L.tts,1)}");

    h.append("function quickAsk(txt){var inp=document.getElementById('tInp');if(inp)inp.value=txt;sendTutor(true)}");
    h.append("function sendTutor(forceFast){var L=LANGS[S.li],inp=document.getElementById('tInp'),q=(inp?inp.value:'').trim();if(!q){toast('Escribe tu pregunta');return}S.lastQ=q;ensureChat(L);S.ch[L.id].push({u:true,txt:q});if(inp)inp.value='';");
    h.append("if(S.gemmaDirect&&!forceFast&&window.AndroidStudio){var idx=S.ch[L.id].length;S.ch[L.id].push({u:false,ph:'🧠 Prof. '+L.tn+' esta escribiendo...',tr:'',ex:'',src:'🧠 Gemma Local'});setAvState('thinking');addXp(10);render();AndroidStudio.askGemmaInline(L.id,q,idx);return}");
    h.append("var raw=window.AndroidStudio?AndroidStudio.askEngine(L.id,q):'';var res=null;try{res=JSON.parse(raw)}catch(e){}");
    h.append("if(res){S.ch[L.id].push({u:false,ph:res.phrase||'',tr:res.tr||'',ex:res.exp||'',src:'⚡ Motor '+L.id});if(res.phrase)spk(res.phrase,L.tts,1)}");
    h.append("addXp(10);render()}");

    // TAB 0: ESCOLAR
    h.append("function rSchool(m){var L=LANGS[S.li];m.innerHTML=\"<div class='g3d hero'><div class='ey'>\"+L.fl+\" CURSO ESCOLAR · 16 MODULOS</div><h1 class='h1'>\"+L.nm+\" de Cero a Avanzado</h1><p class='hp'>Arrastra el fondo 3D. Incluye matematicas, ciencias, cultura de \"+L.co+\" y examen final.</p><div class='g2' style='margin-top:10px'><button onclick=\\\"openMod('math')\\\" class='b3d abtn'>➗ Matematicas \"+L.sh+\"</button><button onclick='setTab(5)' class='g3d abtn'>🤖 Ir con Prof. \"+L.tn+\"</button></div></div><div class='g2'>\"+SMODS.map(function(x,i){var t=x[0]==='math'?'Matematicas '+L.sh:(x[0]==='cult'?'Cultura '+L.co:x[2]);return \"<button onclick=\\\"openMod('\"+x[0]+\"')\\\" class='g3d mcard'><div class='mtop'><span style='font-size:20px'>\"+x[1]+\"</span><span class='ctag'>\"+(i+1)+\"/16</span></div><div><div class='mttl'>\"+t+\"</div><div class='msub'>\"+x[3]+\"</div></div></button>\"}).join('')+\"</div>\"}");

    h.append("function openMod(id){var L=LANGS[S.li],tt='',cd=[];");
    h.append("if(id==='alpha'){tt='Abecedario';cd=[{tg:'Letras',fr:L.al,bk:'Alfabeto clave'}]}");
    h.append("else if(id==='syl'){tt='Silabas';cd=[{tg:'Silabas',fr:L.sy,bk:'Combinaciones base'}]}");
    h.append("else if(id==='vow'){tt='Vocales';cd=[{tg:'Vocales',fr:L.vw,bk:'Pronunciacion'}]}");
    h.append("else if(id==='col'){tt='Colores';cd=L.coL.map(function(x){return{tg:'Color',fr:x[0],bk:x[1]}})}");
    h.append("else if(id==='ani'){tt='Animales';cd=L.anL.map(function(x){return{tg:'Animal',fr:x[0],bk:x[1]}})}");
    h.append("else if(id==='num'){tt='Contar 1-100';cd=L.nuL.map(function(x){return{tg:'Numero '+x[0],fr:x[1],bk:x[0]}})}");
    h.append("else if(id==='rw'){tt='Leer y escribir';cd=[{tg:'Lectura 1',fr:L.gr,bk:'Saludo'},{tg:'Lectura 2',fr:L.wl,bk:'Bienvenida'}]}");
    h.append("else if(id==='pro'){tt='Pronombres';cd=L.prL.map(function(x){return{tg:'Pronombre',fr:x[0],bk:x[1]}})}");
    h.append("else if(id==='sen'){tt='Oraciones';cd=L.brL.map(function(x){return{tg:'Oracion',fr:x[0],bk:x[1]}})}");
    h.append("else if(id==='math'){tt='Matematicas '+L.sh;cd=L.maL.map(function(x){return{tg:x[0],fr:x[1],bk:x[0]}})}");
    h.append("else if(id==='gram'){tt='Pasado-Presente-Futuro';cd=L.gmL.map(function(x){return{tg:x[0],fr:x[1],bk:'Tiempo '+x[0]}})}");
    h.append("else if(id==='story'){tt='Cuento Corto';cd=[{tg:L.st[0],fr:L.st[1],bk:L.st[2]}]}");
    h.append("else if(id==='sci'){tt='Ciencias';cd=L.scL.map(function(x){return{tg:'Ciencias',fr:x[0],bk:x[1]}})}");
    h.append("else if(id==='cult'){tt='Cultura '+L.co;cd=[{tg:L.cu[0],fr:L.wl,bk:L.cu[0],nt:L.cu[1]}]}");
    h.append("else if(id==='adv'){tt='Avanzado';cd=L.brL.concat(L.slL.slice(0,2)).map(function(x){return{tg:'Fluidez',fr:x[0],bk:x[1]}})}");
    h.append("else{openQuiz();return}");
    h.append("addXp(15);openM('ESCOLAR · '+L.fl+' '+L.sh,tt,cd.map(function(c,i){return card(c,i)}).join(''),\"<button onclick=\\\"nextStyle();openMod('\"+id+\"')\\\" class='g3d abtn'>✦ Tarjeta</button><button onclick='closeM()' class='b3d abtn'>Listo (+15 XP)</button>\")}");

    // TAB 1: VOCABULARIO
    h.append("function rVocab(m){var L=LANGS[S.li];m.innerHTML=\"<div class='g3d hero'><div class='ey'>\"+L.fl+\" VOCABULARIO · 12 CARPETAS</div><h1 class='h1'>Vocabulario en \"+L.sh+\"</h1></div><div class='g2'>\"+VCATS.map(function(c){return \"<button onclick=\\\"openVC('\"+c[0]+\"')\\\" class='g3d rcard' style='padding:10px'><div class='ric' style='width:34px;height:34px;font-size:17px'>\"+c[1]+\"</div><div style='min-width:0'><div class='mttl' style='margin:0;font-size:12px'>\"+c[2]+\"</div><div class='msub' style='color:var(--acc)'>\"+c[3].length+\" tarjetas ›</div></div></button>\"}).join('')+\"</div>\"}");
    h.append("function openVC(id){var L=LANGS[S.li],c=VCATS.filter(function(x){return x[0]===id})[0];if(!c)return;var col=S.li+1;var cd=c[3].map(function(r){return{tg:c[2],fr:r[col]||r[1],bk:r[0]}});addXp(10);openM('VOCAB · '+L.sh,c[1]+' '+c[2],cd.map(function(x,i){return card(x,i)}).join(''),\"<button onclick='closeM()' class='b3d abtn'>Cerrar</button>\")}");

    // TAB 2: VIDA REAL
    h.append("function rReal(m){var L=LANGS[S.li];m.innerHTML=\"<div class='g3d hero'><div class='ey'>🌎 VIDA REAL · 8 BLOQUES</div><h1 class='h1'>Bar, Companeros y Calle</h1></div><div class='stk'>\"+RBLKS.map(function(b){return \"<button onclick=\\\"openRB('\"+b[0]+\"')\\\" class='g3d rcard'><div class='ric'>\"+b[1]+\"</div><div style='flex:1;min-width:0'><div class='mttl' style='margin:0'>\"+b[2]+\"</div><div class='msub'>\"+b[3]+\"</div></div><span style='color:var(--acc);font-weight:900'>›</span></button>\"}).join('')+\"</div>\"}");
    h.append("function openRB(id){var L=LANGS[S.li],tt='',ht='';");
    h.append("if(id==='greet'){tt='Saludos';ht=[{tg:'Saludo',fr:L.gr,bk:'Hola! Como estas?'},{tg:'Bienvenida',fr:L.wl,bk:'Bienvenido!'}].map(function(c,i){return card(c,i)}).join('')}");
    h.append("else if(id==='intro'){tt='Presentarse';ht=card({tg:'Presentacion',fr:L.gr+' — German (Bar)',bk:'Saludo a bordo',nt:L.cu[1]},0)}");
    h.append("else if(id==='ask'||id==='faq'||id==='bar'){tt='En el Bar';ht=L.brL.map(function(b,i){return card({tg:'Bar VIP',fr:b[0],bk:b[1]},i)}).join('')}");
    h.append("else if(id==='crew'){tt='Companeros (8 Paises)';ht=LANGS.map(function(lg,i){return card({tg:lg.fl+' '+lg.nm,fr:lg.gr+' · '+lg.slL[0][0],bk:lg.slL[0][1],nt:lg.cu[1]},i,lg.tts)}).join('')}");
    h.append("else if(id==='love'){tt='Amor / Ligar';ht=L.lvL.map(function(lv,i){return card({tg:'❤️ Romance',fr:lv[0],bk:lv[1]},i)}).join('')}");
    h.append("else{tt='Slang 8 Idiomas';ht=LANGS.map(function(lg,i){return card({tg:lg.fl+' Slang',fr:lg.slL.map(function(s){return s[0]}).join(' · '),bk:lg.slL.map(function(s){return s[0]+'='+s[1]}).join(' | ')},i,lg.tts)}).join('')}");
    h.append("addXp(15);openM('VIDA REAL · '+L.sh,tt,ht,\"<button onclick='closeM()' class='b3d abtn'>Cerrar</button>\")}");

    // TAB 3: MIS CURSOS
    h.append("function rFolders(m){m.innerHTML=\"<div class='g3d hero'><div class='ey'>🗂️ CREADOR DE CURSOS CON FOTOS</div><h1 class='h1'>Tus Carpetas Personalizadas</h1><p class='hp'>Sube fotos ilustradas y pega textos para organizarlos en tarjetas 3D.</p><button onclick='openCr()' class='b3d abtn wf' style='margin-top:10px'>＋ Crear Carpeta · Fotos y Textos</button></div><div class='stk'>\"+S.fd.map(function(f,fi){return \"<div class='g3d hero' style='padding:12px'><div class='mtop' style='margin-bottom:7px'><div><div class='ey'>📁 \"+esc(f.lg)+\"</div><div class='mttl' style='margin-top:2px'>\"+esc(f.nm)+\"</div></div><button onclick='delF(\"+fi+\")' class='maud' style='color:#fda4af'>Borrar</button></div><div class='stk'>\"+f.cs.map(function(c,ci){return \"<button onclick='openCC(\"+fi+\",\"+ci+\")' class='rcard' style='background:rgba(255,255,255,.06);border:1px solid var(--bd);padding:9px 11px'><div style='flex:1'><div class='mttl' style='margin:0'>✦ \"+esc(c.tt)+\"</div><div class='msub'>\"+c.cd.length+\" tarjetas visuales</div></div><span class='b3d pill'>Abrir</span></button>\"}).join('')+\"</div></div>\"}).join('')+\"</div>\"}");
    h.append("function delF(i){S.fd.splice(i,1);saveF();render()}");
    h.append("function openCC(fi,ci){var f=S.fd[fi],c=f&&f.cs[ci];if(!c)return;openM('📁 '+f.nm,c.tt,c.cd.map(function(x,i){return card(x,i)}).join(''),\"<button onclick='closeM()' class='b3d abtn'>Cerrar</button>\")}");
    h.append("function openCr(){S.ph=[];var L=LANGS[S.li];openM('CREADOR · '+L.sh,'Nuevo Curso con Fotos',\"<input id='iFn' class='inp' placeholder='Nombre de tu carpeta'><label class='upz' style='margin-top:8px'><span style='font-size:22px'>🖼️</span><span style='font-size:12px;font-weight:800'>Toca para subir fotos ilustradas</span><input type='file' accept='image/*' multiple style='display:none' onchange='hPh(this)'></label><div id='pSt' class='pstrip'></div><textarea id='iTx' rows='4' class='area' style='margin-top:8px' placeholder='Frase - Traduccion (una por linea)'></textarea>\",\"<button onclick='closeM()' class='g3d abtn'>Cancelar</button><button onclick='mkCourse()' class='b3d abtn'>✨ Crear</button>\")}");
    h.append("function hPh(inp){Array.from(inp.files||[]).forEach(function(f){var r=new FileReader();r.onload=function(e){S.ph.push(e.target.result);var el=document.getElementById('pSt');if(el)el.innerHTML=S.ph.map(function(u){return \"<img src='\"+u+\"' class='pthm'>\"}).join('')};r.readAsDataURL(f)})}");
    h.append("function mkCourse(){var nm=(document.getElementById('iFn').value||'').trim()||'Mi Curso',rw=(document.getElementById('iTx').value||'').trim(),ps=S.ph.slice();if(!rw&&!ps.length){toast('Agrega texto o foto');return}var L=LANGS[S.li],ls=rw?rw.split(/\\r?\\n/).filter(Boolean):[],cd=[];ls.forEach(function(ln,ix){var p=ln.split(/[-:=|]/);cd.push({tg:'Modulo '+(Math.floor(ix/2)+1),fr:(p[0]||ln).trim(),bk:p.length>1?p.slice(1).join(' ').trim():L.sh,nt:'Curso personalizado',im:ps[ix]||''})});for(var i=cd.length;i<ps.length;i++)cd.push({tg:'Lamina '+(i+1),fr:'Ilustracion #'+(i+1),bk:nm,nt:'Foto ilustrada',im:ps[i]});S.fd.unshift({nm:nm,lg:L.fl+' '+L.sh,cs:[{tt:nm,sm:cd.length+' tarjetas',cd:cd}]});saveF();addXp(40);closeM();render();openCC(0,0)}");

    // TAB 4: OTROS
    h.append("function rOthers(m){var L=LANGS[S.li],dy=L.brL[0];m.innerHTML=\"<div class='g3d hero'><div class='ey' style='color:#fde047'>✨ FRASE DEL DIA · \"+L.sh+\"</div><div class='cfr'>«\"+esc(dy[0])+\"»</div><div class='cbk'>\"+esc(dy[1])+\"</div><button onclick=\\\"spk('\"+dy[0].replace(/'/g,\"\\\\'\")+\"','\"+L.tts+\"',1)\\\" class='b3d abtn' style='margin-top:8px'>🔊 Escuchar</button></div><div class='g3d hero'><div class='ey'>📖 DICCIONARIO (\"+L.sh+\")</div><input class='inp' style='margin-top:7px' placeholder='Buscar palabra...' value='\"+esc(S.dq)+\"' oninput='S.dq=this.value;rDict()'><div id='dBox' class='stk' style='margin-top:8px'></div></div><div class='g2'><button onclick='openQuiz()' class='g3d mcard'><span style='font-size:22px'>🎮</span><div><div class='mttl'>Quiz 3D</div><div class='msub'>Gana +35 XP</div></div></button><button onclick='openCh()' class='g3d mcard'><span style='font-size:22px'>🔥</span><div><div class='mttl'>Reto Diario</div><div class='msub'>Mision +50 XP</div></div></button></div>\";rDict()}");
    h.append("function allD(){var L=LANGS[S.li],c=S.li+1,o=[];VCATS.forEach(function(k){k[3].forEach(function(r){o.push({fr:r[c]||r[1],bk:r[0],tg:k[2]})})});L.coL.forEach(function(x){o.push({fr:x[0],bk:x[1],tg:'Colores'})});L.lvL.forEach(function(x){o.push({fr:x[0],bk:x[1],tg:'Amor'})});L.slL.forEach(function(x){o.push({fr:x[0],bk:x[1],tg:'Slang'})});return o}");
    h.append("function rDict(){var b=document.getElementById('dBox');if(!b)return;var q=S.dq.trim().toLowerCase(),ls=allD().filter(function(x){return !q||x.fr.toLowerCase().indexOf(q)>=0||x.bk.toLowerCase().indexOf(q)>=0}).slice(0,5);b.innerHTML=ls.map(function(e){return \"<button onclick=\\\"spk('\"+e.fr.replace(/'/g,\"\\\\'\")+\"','',1)\\\" class='rcard' style='padding:9px;background:rgba(255,255,255,.05);border:1px solid var(--bd)'><div style='flex:1'><div class='mttl' style='margin:0'>\"+esc(e.fr)+\"</div><div class='msub'>\"+esc(e.bk)+\" · \"+esc(e.tg)+\"</div></div><span>🔊</span></button>\"}).join('')}");

    h.append("var qz={l:[],i:0,s:0};function openQuiz(){qz={l:allD().sort(function(){return Math.random()-.5}).slice(0,5),i:0,s:0};rQz()}");
    h.append("function rQz(){var L=LANGS[S.li];if(qz.i>=qz.l.length){addXp(35);openM('🏆 QUIZ COMPLETADO','Puntaje: '+qz.s+'/'+qz.l.length,\"<div style='text-align:center;padding:18px 0'><div style='font-size:44px'>🎉</div><div style='font-size:20px;font-weight:900;color:var(--acc)'>+35 XP</div></div>\",\"<button onclick='openQuiz()' class='g3d abtn'>Otra vez</button><button onclick='closeM()' class='b3d abtn'>Cerrar</button>\");return}");
    h.append("var cur=qz.l[qz.i],op=[cur].concat(allD().filter(function(x){return x.bk!==cur.bk}).sort(function(){return Math.random()-.5}).slice(0,2)).sort(function(){return Math.random()-.5});");
    h.append("openM('🎮 QUIZ · '+L.sh,'Pregunta '+(qz.i+1)+'/5',\"<div class='ccyber' style='text-align:center' onclick=\\\"spk('\"+cur.fr.replace(/'/g,\"\\\\'\")+\"','',1)\\\"><div class='ey'>Toca para oir</div><div class='cfr' style='font-size:20px'>«\"+esc(cur.fr)+\"»</div></div><div class='stk'>\"+op.map(function(o){return \"<button onclick=\\\"ansQ(\"+(o.bk===cur.bk)+\",'\"+cur.bk.replace(/'/g,\"\\\\'\")+\"')\\\" class='g3d abtn' style='text-align:left;padding:12px'>\"+esc(o.bk)+\"</button>\"}).join('')+\"</div>\",\"<button onclick='closeM()' class='g3d abtn'>Salir</button>\")}");
    h.append("function ansQ(ok,r){if(ok){qz.s++;toast('✓ Correcto!')}else toast('✕ Era: '+r);qz.i++;rQz()}");
    h.append("function openCh(){var L=LANGS[S.li];openM('🔥 RETO DIARIO','Mision '+L.sh,\"<div class='stk'><div class='hp'>Pronuncia estas 3 frases en voz alta:</div>\"+[L.gr,L.brL[0][0],L.slL[0][0]].map(function(f){return \"<button onclick=\\\"spk('\"+f.replace(/'/g,\"\\\\'\")+\"','',1)\\\" class='g3d rcard'><div style='flex:1'><div class='mttl' style='margin:0'>\"+esc(f)+\"</div></div><span>🔊</span></button>\"}).join('')+\"</div>\",\"<button onclick='addXp(50);closeM();toast(\\\"🏆 +50 XP!\\\")' class='b3d abtn'>Completar (+50 XP)</button>\")}");
    h.append("function openLangs(){openM('8 IDIOMAS','Tema 3D + Tutora Dedicada',\"<div class='g2'>\"+LANGS.map(function(lg,i){return \"<button onclick='S.li=\"+i+\";closeM();render()' class='g3d mcard' style='min-height:76px;\"+(i===S.li?'border-color:var(--acc)':'')+\"'><span style='font-size:20px'>\"+lg.fl+\"</span><div><div class='mttl' style='margin-top:3px'>\"+lg.sh+\" · \"+lg.tn+\"</div><div class='msub'>\"+lg.gr+\"</div></div></button>\"}).join('')+\"</div>\",\"<button onclick='closeM()' class='g3d abtn'>Cerrar</button>\")}");
    h.append("function openM(ey,tt,bd,ft){document.getElementById('mEy').textContent=ey;document.getElementById('mTt').textContent=tt;document.getElementById('mBd').innerHTML=bd;document.getElementById('mFt').innerHTML=ft||'';document.getElementById('mov').className='mov on'}");
    h.append("function closeM(){document.getElementById('mov').className='mov'}");
    h.append("window.onload=function(){if(window.AndroidStudio)S.xp=AndroidStudio.getXp();loadF();init3D();render()};");
    h.append("</script></body></html>");
    return h.toString();
  }
}

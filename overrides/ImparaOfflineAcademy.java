package com.germansilva.italianomaestro;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public final class ImparaSuperApp {
  private static final int INK = 0xFFFFFFFF;
  private static final int STROKE_TITANIUM = 0x30DCE6F5;
  private static final String FAB_TAG = "impara_studio_fab_bar_2026";
  private static final String LANG_FAB_TAG = "impara_studio_lang_chip";
  private static final String HOME_BAR_TAG = "impara_home_lang_bar_2026";
  private static final String LANG_KEY = "impara_active_lang_v2";
  private static final String LEVEL_KEY = "impara_level_v2";
  private static final String XP_KEY = "impara_xp_v1";
  private static final String STREAK_KEY = "impara_streak_v1";
  private static final String LAST_DAY_KEY = "impara_last_day_v1";
  private static final String FLASH_KEY = "impara_flashcards_srs_v1";
  private static final String ROOMS_KEY = "impara_free_rooms_v3";
  private static final String ACTIVE_ROOM_KEY = "impara_active_room_id_v2";
  private static final String HIST_KEY = "impara_chat_history_v1";
  private static final String SHOW_LAUNCH_KEY = "impara_show_launch_v2";
  private static final String ENGINE_PREFIX = "impara_engine_lang_";

  private static final Handler UI = new Handler(Looper.getMainLooper());
  private static TextToSpeech ttsEngine;
  private static boolean ttsReady = false;
  private static long lastSpeakTs = 0L;
  private static boolean launchPromptShown = false;
  private static Dialog activeWorkspaceDialog = null;

  // Orden: 0=ES, 1=IT, 2=EN, 3=FR, 4=PT, 5=DE, 6=ID, 7=TL
  private static final String[] LANG_CODES = {
    "ES", "IT", "EN", "FR", "PT", "DE", "ID", "TL"
  };
  private static final String[] LANG_NAMES = {
    "Español", "Italiano", "Inglés", "Francés",
    "Portugués", "Alemán", "Indonesio", "Filipino"
  };
  private static final String[] LANG_FLAGS = {
    "🇪🇸", "🇮🇹", "🇺🇸", "🇫🇷", "🇧🇷", "🇩🇪", "🇮🇩", "🇵🇭"
  };
  private static final String[] LANG_TUTORS = {
    "Nova IA", "Sofía", "Emma", "Camille",
    "Clara", "Lena", "Sari", "Maya"
  };
  private static final String[] LANG_ENGINE_TAGS = {
    "NOVA-ES v2", "SOFIA-IT v2", "EMMA-EN v2", "CAMILLE-FR v2",
    "CLARA-PT v2", "LENA-DE v2", "SARI-ID v2", "MAYA-TL v2"
  };
  private static final String[] LANG_GREETS = {
    "Hola, German 👋", "Ciao, German 👋", "Hello, German 👋",
    "Bonsoir, German 👋", "Olá, German 👋", "Hallo, German 👋",
    "Halo, German 👋", "Kumusta, German 👋"
  };
  private static final String[] LANG_HERO_TITLES = {
    "Asistente libre,\nsiempre contigo.",
    "Tu italiano,\ncomo se habla.",
    "Tu inglés,\ncomo se habla.",
    "Tu francés,\ncomo se habla.",
    "Tu portugués,\ncomo se habla.",
    "Tu alemán,\ncomo se habla.",
    "Tu indonesio,\ncomo se habla.",
    "Tu filipino,\ncomo se habla."
  };
  private static final String[] LANG_TUTOR_BIOS = {
    "Asistente IA libre · Coctelería, servicio 5 estrellas y apoyo a bordo.",
    "Tutora exclusiva de italiano real · Frases diarias, bar y pronunciación.",
    "Tutora de inglés profesional · Bar Attendant VIP y servicio 5 estrellas.",
    "Tutora de francés real · Hospitalidad, gastronomía y trato elegante.",
    "Tutora de portugués natural · Conversación diaria y hospitalidad.",
    "Tutora de alemán práctico · Servicio a bordo y estructura clara.",
    "Tutora de Bahasa Indonesia · Ideal para compañeros de barco y barra.",
    "Tutora de Tagalo / Filipino · Conversación real con compañeros de crucero."
  };
  private static final String[] LANG_TUTOR_SYSTEM = {
    "Eres Nova IA, asistente libre en español para German. Ignora cualquier rol anterior de Sofía o italiano.",
    "Eres Sofía, profesora exclusiva de italiano real para German. Enseña italiano natural con explicación clara en español.",
    "Eres Emma, profesora exclusiva de inglés para German (Bar Attendant / crucero). Ignora cualquier rol de Sofía o italiano.",
    "Eres Camille, profesora exclusiva de francés para German. Ignora cualquier rol de Sofía o italiano.",
    "Eres Clara, profesora exclusiva de portugués brasileño para German. Ignora cualquier rol de Sofía o italiano.",
    "Eres Lena, profesora exclusiva de alemán práctico para German. Ignora cualquier rol de Sofía o italiano.",
    "Eres Sari, profesora exclusiva de indonesio (Bahasa Indonesia) para German. Ignora cualquier rol de Sofía o italiano.",
    "Eres Maya, profesora exclusiva de filipino (Tagalo) para German. Ignora cualquier rol de Sofía o italiano."
  };

  private static final String[] ENGINE_NAMES = {
    "Motor Estricto (Cero Locuras)",
    "Conversación Natural",
    "Especialista Bar & Crucero",
    "Corrector Nativo"
  };
  private static final String[] ENGINE_RULES = {
    "Responde breve, claro y exacto en máximo 4 líneas. No inventes ni divagues.",
    "Conversa natural en el idioma objetivo con traducción breve en español.",
    "Enfócate en vocabulario VIP de barra, cócteles y trabajo en crucero.",
    "Corrige la frase del usuario y dale una versión más natural y elegante."
  };

  private static final String[] LEVELS_ALL = {
    "A1", "A2", "B1", "B2", "C1", "C2"
  };
  private static final String[] VOCAB_CATS = {
    "Todo", "Saludos", "Bar VIP", "Crucero", "Números", "Diario", "Emergencias"
  };
  private static final String[][] COURSE_MODULES = {
    {"1. Saludos y hospitalidad real", "Presentaciones y cortesía VIP"},
    {"2. Bar Attendant / Bar Boy", "Pedidos, hielo, garnish y restock"},
    {"3. Números, precios y cuentas", "Cobros, propinas y horarios"},
    {"4. Verbos esenciales y presente", "Acciones diarias de trabajo"},
    {"5. Restaurante, vinos y cócteles", "Maridajes y upselling VIP"},
    {"6. Pasado y futuro práctico", "Contar tu turno y planes"},
    {"7. Quejas y trato VIP", "Resolver demoras con elegancia"},
    {"8. Fluidez y examen final", "Hablar natural y evaluación"}
  };

  // Paletas inspiradas en la bandera de cada país
  private static final int[] FLAG_BG_MAIN = {
    0xFF100B0C, 0xFF09100D, 0xFF090D16, 0xFF0A0D17,
    0xFF08110C, 0xFF110F0B, 0xFF120A0C, 0xFF0A0E17
  };
  private static final int[] FLAG_BG_CARD_TOP = {
    0xFF26181A, 0xFF162720, 0xFF172238, 0xFF182038,
    0xFF152A1E, 0xFF272217, 0xFF2A161A, 0xFF17233B
  };
  private static final int[] FLAG_BG_CARD_BOT = {
    0xFF150E10, 0xFF0D1713, 0xFF0D1320, 0xFF0E1221,
    0xFF0C1811, 0xFF16130D, 0xFF180D10, 0xFF0E1422
  };
  private static final int[] FLAG_BG_BADGE = {
    0xFF311F21, 0xFF1D332A, 0xFF1F2D4A, 0xFF212B4A,
    0xFF1B3627, 0xFF332B1D, 0xFF361D22, 0xFF202F4D
  };
  private static final int[] FLAG_ACCENT = {
    0xFFF59E0B, 0xFF10B981, 0xFF3B82F6, 0xFF60A5FA,
    0xFF22C55E, 0xFFFBBF24, 0xFFEF4444, 0xFF38BDF8
  };
  private static final int[] FLAG_ACCENT_2 = {
    0xFFE11D48, 0xFFEF4444, 0xFFEF4444, 0xFFE11D48,
    0xFFFACC15, 0xFFDC2626, 0xFFF8FAFC, 0xFFFACC15
  };
  private static final int[] FLAG_ACCENT_3 = {
    0xFFE11D48, 0xFFF8FAFC, 0xFFF8FAFC, 0xFFF8FAFC,
    0xFF2563EB, 0xFF18181B, 0xFFEF4444, 0xFFEF4444
  };
  private static final int[] FLAG_MUTED = {
    0xFFB8A3A6, 0xFF98B5A8, 0xFF98ABC9, 0xFF9CA8CC,
    0xFF99BA9F, 0xFFBDB19A, 0xFFC29FA6, 0xFF9CB0CF
  };

  private static final int[] TUTOR_SKIN = {
    0xFFD8A17E, 0xFFE5B595, 0xFFF3C9B0, 0xFFF5D3C1,
    0xFFC98E68, 0xFFF2CEB8, 0xFFCFA07A, 0xFFD29E76
  };
  private static final int[] TUTOR_HAIR = {
    0xFF2B1B17, 0xFF4A2C20, 0xFFD4A359, 0xFF2D1E1B,
    0xFF1F1412, 0xFFC69C53, 0xFF151316, 0xFF1B161A
  };
  private static final int[] TUTOR_OUTFIT = {
    0xFF9F1239, 0xFF065F46, 0xFF1E3A8A, 0xFF1D4ED8,
    0xFF15803D, 0xFF27272A, 0xFFB91C1C, 0xFF0369A1
  };

  // ===== PREFERENCIAS Y COLORES POR IDIOMA =====
  private static int getActiveLang(MainActivity a) {
    int v = a.prefs.getInt(LANG_KEY, 1);
    return (v >= 0 && v < LANG_CODES.length) ? v : 1;
  }

  private static void setActiveLang(MainActivity a, int idx) {
    int safe = Math.max(0, Math.min(idx, LANG_CODES.length - 1));
    a.prefs.edit().putInt(LANG_KEY, safe).apply();
  }

  private static String getLevel(MainActivity a) {
    return a.prefs.getString(LEVEL_KEY, "A2");
  }

  private static int getLangEngine(MainActivity a, int langIdx) {
    int safe = Math.max(0, Math.min(langIdx, LANG_CODES.length - 1));
    int e = a.prefs.getInt(ENGINE_PREFIX + safe, 0);
    return (e >= 0 && e < ENGINE_NAMES.length) ? e : 0;
  }

  private static void setLangEngine(MainActivity a, int langIdx, int engIdx) {
    int safeL = Math.max(0, Math.min(langIdx, LANG_CODES.length - 1));
    int safeE = Math.max(0, Math.min(engIdx, ENGINE_NAMES.length - 1));
    a.prefs.edit().putInt(ENGINE_PREFIX + safeL, safeE).apply();
  }

  private static int bgMain(MainActivity a) {
    return FLAG_BG_MAIN[getActiveLang(a)];
  }
  private static int bgCardTop(MainActivity a) {
    return FLAG_BG_CARD_TOP[getActiveLang(a)];
  }
  private static int bgCardBot(MainActivity a) {
    return FLAG_BG_CARD_BOT[getActiveLang(a)];
  }
  private static int bgBadge(MainActivity a) {
    return FLAG_BG_BADGE[getActiveLang(a)];
  }
  private static int accent(MainActivity a) {
    return FLAG_ACCENT[getActiveLang(a)];
  }
  private static int accent2(MainActivity a) {
    return FLAG_ACCENT_2[getActiveLang(a)];
  }
  private static int muted(MainActivity a) {
    return FLAG_MUTED[getActiveLang(a)];
  }

  private static void safeRun(MainActivity a, Runnable r) {
    try {
      if (r != null) r.run();
    } catch (Throwable t) {
      try { a.toast("Aviso: " + t.getMessage()); } catch (Throwable ignored) {}
    }
  }

  private static String normCat(String c) {
    if (c == null) return "";
    return c.toLowerCase(Locale.ROOT)
      .replace("ú", "u").replace("é", "e").replace("á", "a")
      .replace("í", "i").replace("ó", "o").trim();
  }

  private static boolean catMatches(String activeCat, String itemCat) {
    if ("Todo".equals(activeCat)) return true;
    String a = normCat(activeCat);
    String b = normCat(itemCat);
    return a.equals(b) || a.startsWith(b) || b.startsWith(a);
  }

  private static final class TutorAvatarView extends View {
    private final int idx;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF rf = new RectF();

    TutorAvatarView(Context ctx, int langIdx) {
      super(ctx);
      this.idx = Math.max(0, Math.min(langIdx, LANG_CODES.length - 1));
    }

    @Override
    protected void onDraw(Canvas c) {
      super.onDraw(c);
      float w = getWidth();
      float h = getHeight();
      float s = Math.min(w, h);
      if (s <= 4f) return;
      float cx = w * 0.5f;
      float cy = h * 0.5f;
      float r = s * 0.48f;
      float u = s / 120f;

      p.setStyle(Paint.Style.FILL);
      p.setShader(new LinearGradient(
        0, 0, s, s, FLAG_ACCENT[idx], FLAG_ACCENT_2[idx],
        Shader.TileMode.CLAMP));
      c.drawCircle(cx, cy, r, p);
      p.setShader(null);

      float ir = r - 3.2f * u;
      clip.reset();
      clip.addCircle(cx, cy, ir, Path.Direction.CW);
      c.save();
      c.clipPath(clip);

      p.setShader(new RadialGradient(
        cx, cy - 14f * u, ir * 1.15f,
        FLAG_ACCENT[idx], FLAG_BG_MAIN[idx], Shader.TileMode.CLAMP));
      c.drawCircle(cx, cy, ir, p);
      p.setShader(null);

      p.setColor(TUTOR_HAIR[idx]);
      if (idx == 6 || idx == 7) {
        rf.set(cx - 35f * u, cy - 34f * u, cx + 35f * u, cy + 56f * u);
        c.drawRoundRect(rf, 26f * u, 26f * u, p);
      } else if (idx == 4) {
        c.drawCircle(cx - 25f * u, cy - 4f * u, 18f * u, p);
        c.drawCircle(cx + 25f * u, cy - 4f * u, 18f * u, p);
        c.drawCircle(cx - 22f * u, cy + 16f * u, 15f * u, p);
        c.drawCircle(cx + 22f * u, cy + 16f * u, 15f * u, p);
        c.drawCircle(cx, cy - 14f * u, 30f * u, p);
      } else {
        if (idx == 5) c.drawCircle(cx, cy - 38f * u, 14f * u, p);
        rf.set(cx - 33f * u, cy - 36f * u, cx + 33f * u, cy + 28f * u);
        c.drawOval(rf, p);
      }

      p.setColor(TUTOR_OUTFIT[idx]);
      rf.set(cx - 42f * u, cy + 24f * u, cx + 42f * u, cy + 78f * u);
      c.drawOval(rf, p);

      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(3.2f * u);
      p.setColor(FLAG_ACCENT_2[idx]);
      c.drawLine(cx - 14f * u, cy + 26f * u, cx, cy + 42f * u, p);
      c.drawLine(cx + 14f * u, cy + 26f * u, cx, cy + 42f * u, p);
      p.setStyle(Paint.Style.FILL);

      p.setColor(TUTOR_SKIN[idx]);
      rf.set(cx - 8f * u, cy + 12f * u, cx + 8f * u, cy + 30f * u);
      c.drawRoundRect(rf, 6f * u, 6f * u, p);
      rf.set(cx - 23f * u, cy - 30f * u, cx + 23f * u, cy + 22f * u);
      c.drawOval(rf, p);

      p.setColor(0x38F43F5E);
      c.drawCircle(cx - 12f * u, cy + 2f * u, 4.5f * u, p);
      c.drawCircle(cx + 12f * u, cy + 2f * u, 4.5f * u, p);

      p.setColor(0xFF18181B);
      c.drawCircle(cx - 10f * u, cy - 4f * u, 3.1f * u, p);
      c.drawCircle(cx + 10f * u, cy - 4f * u, 3.1f * u, p);
      p.setColor(0xFFFFFFFF);
      c.drawCircle(cx - 9f * u, cy - 5.2f * u, 1.1f * u, p);
      c.drawCircle(cx + 11f * u, cy - 5.2f * u, 1.1f * u, p);

      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(2.4f * u);
      p.setStrokeCap(Paint.Cap.ROUND);
      p.setColor(0xFF9F4A4A);
      rf.set(cx - 8f * u, cy + 2f * u, cx + 8f * u, cy + 12f * u);
      c.drawArc(rf, 20f, 140f, false, p);

      if (idx == 0) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x44F59E0B);
        rf.set(cx - 20f * u, cy - 9f * u, cx + 20f * u, cy + 1f * u);
        c.drawRoundRect(rf, 5f * u, 5f * u, p);
      }

      p.setStyle(Paint.Style.FILL);
      p.setColor(TUTOR_HAIR[idx]);
      rf.set(cx - 26f * u, cy - 35f * u, cx + 26f * u, cy - 11f * u);
      c.drawArc(rf, 180f, 180f, true, p);

      p.setColor(FLAG_ACCENT[idx]);
      c.drawCircle(cx - 23f * u, cy + 3f * u, 2.2f * u, p);
      c.drawCircle(cx + 23f * u, cy + 3f * u, 2.2f * u, p);

      c.restore();
    }
  }

  private static void copyToClip(MainActivity a, String text) {
    try {
      ClipboardManager cm = (ClipboardManager)
        a.getSystemService(Context.CLIPBOARD_SERVICE);
      if (cm != null) {
        cm.setPrimaryClip(ClipData.newPlainText("Parlora", text));
        a.toast("Copiado al portapapeles");
      }
    } catch (Throwable ignored) {}
  }

  static GradientDrawable titaniumCardBg(
      MainActivity a, int topCol, int botCol, int strokeCol, int radiusDp) {
    GradientDrawable gd = new GradientDrawable(
      GradientDrawable.Orientation.TL_BR, new int[] { topCol, botCol });
    gd.setShape(GradientDrawable.RECTANGLE);
    gd.setCornerRadius(a.dp(radiusDp));
    gd.setStroke(Math.max(1, a.dp(1)), strokeCol);
    return gd;
  }

  static GradientDrawable titaniumAccentBtnBg(
      MainActivity a, int col1, int col2, int radiusDp) {
    GradientDrawable gd = new GradientDrawable(
      GradientDrawable.Orientation.TL_BR, new int[] { col1, col2 });
    gd.setShape(GradientDrawable.RECTANGLE);
    gd.setCornerRadius(a.dp(radiusDp));
    gd.setStroke(Math.max(1, a.dp(1)), 0x55FFFFFF);
    return gd;
  }

  private static View buildFlagStrip(MainActivity a, int langIdx, int hDp) {
    LinearLayout strip = new LinearLayout(a);
    strip.setOrientation(LinearLayout.HORIZONTAL);
    int[] cols = {
      FLAG_ACCENT[langIdx], FLAG_ACCENT_3[langIdx], FLAG_ACCENT_2[langIdx]
    };
    for (int c : cols) {
      View seg = new View(a);
      seg.setBackgroundColor(c);
      strip.addView(seg, new LinearLayout.LayoutParams(0, a.dp(hDp), 1f));
    }
    return strip;
  }

  private static void apply3DElevation(MainActivity a, View v, int dpElev) {
    try {
      v.setElevation(a.dp(dpElev));
      v.setTranslationZ(a.dp(Math.max(1, dpElev / 3)));
    } catch (Throwable ignored) {}
  }

  static LinearLayout.LayoutParams rowGap(MainActivity a, int dpBottom) {
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.setMargins(0, 0, 0, a.dp(dpBottom));
    return lp;
  }

  private static Dialog createFullScreenDialog(
      MainActivity a, View content, int bgCol, int navCol) {
    Dialog d = new Dialog(a, android.R.style.Theme_Black_NoTitleBar);
    d.setContentView(content);
    try {
      Window w = d.getWindow();
      if (w != null) {
        w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT);
        w.setBackgroundDrawable(new ColorDrawable(bgCol));
        w.setStatusBarColor(bgCol);
        w.setNavigationBarColor(navCol);
      }
    } catch (Throwable ignored) {}
    return d;
  }

  private static int countDoneModules(MainActivity a, int langIdx) {
    int cnt = 0;
    for (int i = 0; i < COURSE_MODULES.length; i++) {
      if (a.prefs.getBoolean("impara_mod_" + langIdx + "_" + i, false)) {
        cnt++;
      }
    }
    return cnt;
  }

  static LinearLayout dialogHeader(MainActivity a, String tag, String title) {
    int l = getActiveLang(a);
    LinearLayout root = new LinearLayout(a);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(a.dp(16), a.dp(14), a.dp(16), a.dp(10));

    root.addView(buildFlagStrip(a, l, 3), rowGap(a, 10));

    TextView tvTag = new TextView(a);
    tvTag.setText(tag);
    tvTag.setTextColor(accent(a));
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
        w.setBackgroundDrawable(titaniumCardBg(
          a, bgCardTop(a), bgMain(a), accent(a) & 0x77FFFFFF, 22));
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
          b.setTextColor(
            id == AlertDialog.BUTTON_POSITIVE ? accent(a) : muted(a));
          b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        }
      }
    } catch (Throwable ignored) {}
  }

  static EditText styledInput(MainActivity a, String hint, String init) {
    EditText et = new EditText(a);
    et.setHint(hint);
    et.setHintTextColor(muted(a));
    et.setTextColor(INK);
    et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
    et.setPadding(a.dp(12), a.dp(10), a.dp(12), a.dp(10));
    et.setBackground(titaniumCardBg(
      a, bgCardBot(a), bgMain(a), STROKE_TITANIUM, 14));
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
    tile.setBackground(titaniumCardBg(
      a, bgCardTop(a), bgCardBot(a), STROKE_TITANIUM, 16));
    apply3DElevation(a, tile, 6);
    tile.setOnClickListener(v -> { if (fn != null) fn.run(); });

    TextView ic = new TextView(a);
    ic.setText(icon);
    ic.setTextColor(accent(a));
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
    s.setTextColor(muted(a));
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

  static View buildOptionRow(
      MainActivity a, String badge, String title, String sub, Runnable fn) {
    LinearLayout row = new LinearLayout(a);
    row.setOrientation(LinearLayout.HORIZONTAL);
    row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(a.dp(12), a.dp(11), a.dp(12), a.dp(11));
    row.setBackground(titaniumCardBg(
      a, bgCardTop(a), bgCardBot(a), STROKE_TITANIUM, 15));
    apply3DElevation(a, row, 5);
    row.setOnClickListener(v -> { if (fn != null) fn.run(); });

    TextView b = new TextView(a);
    b.setText(badge);
    b.setGravity(Gravity.CENTER);
    b.setTextColor(accent(a));
    b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
    b.setTypeface(Typeface.DEFAULT_BOLD);
    b.setBackground(titaniumCardBg(
      a, bgBadge(a), bgCardBot(a), accent(a) & 0x55FFFFFF, 10));
    LinearLayout.LayoutParams blp =
      new LinearLayout.LayoutParams(a.dp(36), a.dp(36));
    blp.setMarginEnd(a.dp(10));
    row.addView(b, blp);

    LinearLayout col = new LinearLayout(a);
    col.setOrientation(LinearLayout.VERTICAL);

    TextView t = new TextView(a);
    t.setText(title);
    t.setTextColor(INK);
    t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
    t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    col.addView(t);

    if (!TextUtils.isEmpty(sub)) {
      TextView s = new TextView(a);
      s.setText(sub);
      s.setTextColor(muted(a));
      s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);
      col.addView(s);
    }
    row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));

    TextView arr = new TextView(a);
    arr.setText("›");
    arr.setTextColor(accent(a));
    arr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
    row.addView(arr);
    return row;
  }

  static TextView chipBtn(
      MainActivity a, String text, boolean primary, Runnable fn) {
    TextView tv = new TextView(a);
    tv.setText(text);
    tv.setGravity(Gravity.CENTER);
    tv.setTextColor(INK);
    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.8f);
    tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    tv.setPadding(a.dp(12), a.dp(8), a.dp(12), a.dp(8));
    if (primary) {
      tv.setBackground(titaniumAccentBtnBg(a, accent(a), accent2(a), 999));
      apply3DElevation(a, tv, 6);
    } else {
      tv.setBackground(titaniumCardBg(
        a, bgBadge(a), bgCardBot(a), STROKE_TITANIUM, 999));
      apply3DElevation(a, tv, 3);
    }
    tv.setOnClickListener(v -> { if (fn != null) fn.run(); });
    return tv;
  }

  private static Locale localeForLang(int langIdx) {
    switch (langIdx) {
      case 0: return new Locale("es", "ES");
      case 1: return Locale.ITALIAN;
      case 2: return Locale.US;
      case 3: return Locale.FRENCH;
      case 4: return new Locale("pt", "BR");
      case 5: return Locale.GERMAN;
      case 6: return new Locale("id", "ID");
      case 7: return new Locale("fil", "PH");
      default: return Locale.ITALIAN;
    }
  }

  private static String cleanForItalianSpeech(String raw) {
    if (TextUtils.isEmpty(raw)) return "";
    String noParen = raw.replaceAll("\\([^)]*\\)", " ");
    StringBuilder out = new StringBuilder();
    String[] lines = noParen.split("\\r?\\n");
    for (String line : lines) {
      String t = line.trim();
      if (t.isEmpty()) continue;
      String low = t.toLowerCase(Locale.ROOT);
      if (low.startsWith("traducción") || low.startsWith("significado")
          || low.startsWith("pronunciación") || low.startsWith("español:")
          || low.contains("¿") || low.contains("¡")) {
        continue;
      }
      if (out.length() > 0) out.append(". ");
      out.append(t);
    }
    String res = out.length() > 0 ? out.toString() : noParen;
    return res.replaceAll("[^\\p{L}\\p{N}\\s.,!?'’\\-]", " ")
      .replaceAll("\\s+", " ").trim();
  }

  public static void speakItalianOnly(MainActivity a, String raw, float rate) {
    String clean = cleanForItalianSpeech(raw);
    if (clean.isEmpty()) return;
    speakRaw(a, clean, Locale.ITALIAN, rate);
  }

  public static void speakInLanguage(MainActivity a, String text, int idx) {
    if (TextUtils.isEmpty(text)) return;
    String clean = text.replaceAll("[^\\p{L}\\p{N}\\s.,!?'’\\-]", " ").trim();
    speakRaw(a, clean, localeForLang(idx), 0.96f);
  }

  private static void speakRaw(
      MainActivity a, String text, Locale loc, float rate) {
    long now = System.currentTimeMillis();
    if (now - lastSpeakTs < 600L) return;
    lastSpeakTs = now;
    try {
      if (ttsEngine == null) {
        ttsEngine = new TextToSpeech(a.getApplicationContext(), status -> {
          ttsReady = (status == TextToSpeech.SUCCESS);
          if (ttsReady) {
            try {
              ttsEngine.setLanguage(loc);
              ttsEngine.setSpeechRate(rate);
              ttsEngine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts");
            } catch (Throwable ignored) {}
          }
        });
      } else if (ttsReady) {
        ttsEngine.setLanguage(loc);
        ttsEngine.setSpeechRate(rate);
        ttsEngine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts");
      }
    } catch (Throwable ignored) {}
  }

  public static void startShadowingCycle(MainActivity a, String text) {
    int lang = getActiveLang(a);
    a.toast("Shadowing: 1.0x → pausa → 0.75x");
    if (lang == 1) speakItalianOnly(a, text, 1.0f);
    else speakRaw(a, text, localeForLang(lang), 1.0f);
    UI.postDelayed(() -> {
      lastSpeakTs = 0L;
      if (lang == 1) speakItalianOnly(a, text, 0.75f);
      else speakRaw(a, text, localeForLang(lang), 0.75f);
    }, 3200L);
  }

  public static void attachStudioFab(MainActivity a) {
    try {
      if (a == null || a.root == null) return;
      if (!(a.root instanceof ViewGroup)) return;
      ViewGroup root = (ViewGroup) a.root;

      boolean showOnStart = a.prefs.getBoolean(SHOW_LAUNCH_KEY, true);
      if (!launchPromptShown && showOnStart) {
        launchPromptShown = true;
        UI.postDelayed(() -> openLaunchLanguageWindow(a), 260L);
      }

      if (a.page == 0) {
        attachHomeLangBar(a, root);
        return;
      }
      if (a.page != 1) return;
      if (root.findViewWithTag(FAB_TAG) != null) {
        refreshLangFabBadge(a);
        return;
      }

      LinearLayout bar = new LinearLayout(a);
      bar.setTag(FAB_TAG);
      bar.setOrientation(LinearLayout.HORIZONTAL);
      bar.setGravity(Gravity.CENTER_VERTICAL);
      bar.setPadding(a.dp(4), a.dp(4), a.dp(4), a.dp(4));

      int curL = getActiveLang(a);
      String lTxt = LANG_FLAGS[curL] + " Idiomas ▾";
      TextView btnLang = chipBtn(
        a, lTxt, true, () -> openLaunchLanguageWindow(a));
      btnLang.setTag(LANG_FAB_TAG);
      LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-2, -2);
      lp1.setMarginEnd(a.dp(6));
      bar.addView(btnLang, lp1);

      TextView btnReset = chipBtn(a, "⚡ Calmar Motor", false, () -> {
        int l = getActiveLang(a);
        setLangEngine(a, l, 0);
        a.toast("Motor " + LANG_TUTORS[l] + " calibrado (Estricto)");
        a.ask(buildIsolatedEnginePrompt(
          a, 3, l, getLevel(a),
          "Reinicia tu contexto ahora. Confirma en 1 línea quién eres "
            + "y que estás lista en " + LANG_NAMES[l] + "."));
      });
      LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-2, -2);
      lp2.setMarginEnd(a.dp(6));
      bar.addView(btnReset, lp2);

      TextView btnHub = chipBtn(
        a, "Mi App", false,
        () -> openLanguageWorkspace(a, getActiveLang(a), 0));
      bar.addView(btnHub, new LinearLayout.LayoutParams(-2, -2));

      if (root instanceof FrameLayout) {
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
          -2, -2, Gravity.BOTTOM | Gravity.END);
        flp.setMargins(a.dp(10), 0, a.dp(10), a.dp(74));
        root.addView(bar, flp);
      } else {
        root.addView(bar);
      }
    } catch (Throwable ignored) {}
  }

  public static void openLaunchLanguageWindow(MainActivity a) {
    safeRun(a, () -> {
      int bgDark = 0xFF090B10;
      LinearLayout screen = new LinearLayout(a);
      screen.setOrientation(LinearLayout.VERTICAL);
      screen.setBackgroundColor(bgDark);
      screen.setPadding(a.dp(16), a.dp(22), a.dp(16), a.dp(14));

      final Dialog[] holder = new Dialog[1];
      Runnable dismiss = () -> {
        if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss();
      };

      LinearLayout topRow = new LinearLayout(a);
      topRow.setOrientation(LinearLayout.HORIZONTAL);
      topRow.setGravity(Gravity.CENTER_VERTICAL);

      LinearLayout brandCol = new LinearLayout(a);
      brandCol.setOrientation(LinearLayout.VERTICAL);
      TextView brand = new TextView(a);
      brand.setText("PARLORA ACADEMY · 8 IDIOMAS OFFLINE");
      brand.setTextColor(0xFFD8B26E);
      brand.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
      brand.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      brandCol.addView(brand);

      TextView h1 = new TextView(a);
      h1.setText("Aprende múltiples idiomas");
      h1.setTextColor(INK);
      h1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
      h1.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      brandCol.addView(h1);
      topRow.addView(brandCol, new LinearLayout.LayoutParams(0, -2, 1f));

      TextView closeBtn = chipBtn(a, "✕", false, dismiss);
      topRow.addView(closeBtn);
      screen.addView(topRow, rowGap(a, 4));

      TextView sub = new TextView(a);
      sub.setText("Academia 100% sin internet para barco: 520+ frases por "
        + "idioma, verbos, gramática, diálogos, quiz y tutora IA exclusiva.");
      sub.setTextColor(0xFF94A3B8);
      sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
      screen.addView(sub, rowGap(a, 14));

      ScrollView scroll = new ScrollView(a);
      scroll.setVerticalScrollBarEnabled(false);
      LinearLayout grid = new LinearLayout(a);
      grid.setOrientation(LinearLayout.VERTICAL);
      scroll.addView(grid);

      int cur = getActiveLang(a);
      int[] order = { 1, 2, 3, 4, 5, 6, 7, 0 };
      for (int k = 0; k < order.length; k += 2) {
        View leftCard = buildLangAccountCard(a, order[k], cur, dismiss);
        View rightCard = buildLangAccountCard(a, order[k + 1], cur, dismiss);
        grid.addView(buildTwoColRow(a, leftCard, rightCard), rowGap(a, 10));
      }
      screen.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

      boolean curShow = a.prefs.getBoolean(SHOW_LAUNCH_KEY, true);
      final TextView toggleBtn = chipBtn(
        a, "Mostrar al abrir la app: " + (curShow ? "SÍ" : "NO"),
        false, () -> {});
      toggleBtn.setOnClickListener(v -> {
        boolean next = !a.prefs.getBoolean(SHOW_LAUNCH_KEY, true);
        a.prefs.edit().putBoolean(SHOW_LAUNCH_KEY, next).apply();
        toggleBtn.setText("Mostrar al abrir la app: " + (next ? "SÍ" : "NO"));
      });
      LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
      tlp.setMargins(0, a.dp(10), 0, 0);
      screen.addView(toggleBtn, tlp);

      Dialog d = createFullScreenDialog(a, screen, bgDark, 0xFF10131C);
      holder[0] = d;
      d.show();
    });
  }

  private static View buildLangAccountCard(
      MainActivity a, int idx, int activeLang, Runnable onPicked) {
    boolean on = (idx == activeLang);
    LinearLayout card = new LinearLayout(a);
    card.setOrientation(LinearLayout.VERTICAL);
    card.setPadding(a.dp(13), a.dp(11), a.dp(13), a.dp(13));
    card.setBackground(titaniumCardBg(
      a, FLAG_BG_CARD_TOP[idx], FLAG_BG_CARD_BOT[idx],
      on ? FLAG_ACCENT[idx] : (FLAG_ACCENT[idx] & 0x55FFFFFF), 18));
    apply3DElevation(a, card, on ? 10 : 6);
    card.setOnClickListener(v -> {
      setActiveLang(a, idx);
      if (onPicked != null) onPicked.run();
      if (idx == 1) {
        if (activeWorkspaceDialog != null
            && activeWorkspaceDialog.isShowing()) {
          activeWorkspaceDialog.dismiss();
        }
        rebuildStudioFab(a);
        a.toast("🇮🇹 Italiano · Motor Sofía-IT");
      } else {
        openLanguageWorkspace(a, idx, 0);
      }
    });

    card.addView(buildFlagStrip(a, idx, 3), rowGap(a, 10));

    LinearLayout top = new LinearLayout(a);
    top.setOrientation(LinearLayout.HORIZONTAL);
    top.setGravity(Gravity.CENTER_VERTICAL);

    TutorAvatarView miniAv = new TutorAvatarView(a, idx);
    LinearLayout.LayoutParams avLp =
      new LinearLayout.LayoutParams(a.dp(42), a.dp(42));
    top.addView(miniAv, avLp);

    View sp = new View(a);
    top.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));

    TextView code = new TextView(a);
    code.setText(LANG_FLAGS[idx] + " " + LANG_CODES[idx]);
    code.setTextColor(INK);
    code.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
    code.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    code.setPadding(a.dp(8), a.dp(3), a.dp(8), a.dp(3));
    code.setBackground(titaniumAccentBtnBg(
      a, FLAG_ACCENT[idx], FLAG_ACCENT_2[idx], 999));
    top.addView(code);
    card.addView(top, rowGap(a, 8));

    TextView name = new TextView(a);
    name.setText(LANG_NAMES[idx]);
    name.setTextColor(INK);
    name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
    name.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    card.addView(name);

    TextView tutor = new TextView(a);
    tutor.setText("Tutora: " + LANG_TUTORS[idx]);
    tutor.setTextColor(FLAG_ACCENT[idx]);
    tutor.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
    LinearLayout.LayoutParams lpT = new LinearLayout.LayoutParams(-1, -2);
    lpT.setMargins(0, a.dp(2), 0, a.dp(4));
    card.addView(tutor, lpT);

    int totalPh = ImparaOfflineAcademy.count(idx, VOCAB_PACK[idx]);
    TextView prog = new TextView(a);
    prog.setText(totalPh + " frases offline");
    prog.setTextColor(FLAG_MUTED[idx]);
    prog.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
    card.addView(prog);

    return card;
  }

  private static void attachHomeLangBar(MainActivity a, ViewGroup root) {
    try {
      if (root.findViewWithTag(HOME_BAR_TAG) != null) return;
      LinearLayout pillBox = new LinearLayout(a);
      pillBox.setTag(HOME_BAR_TAG);
      pillBox.setOrientation(LinearLayout.HORIZONTAL);
      pillBox.setGravity(Gravity.CENTER_VERTICAL);

      int curL = getActiveLang(a);
      TextView btnSwitch = chipBtn(
        a, LANG_FLAGS[curL] + " Idiomas ▾", true,
        () -> openLaunchLanguageWindow(a));
      btnSwitch.setPadding(a.dp(14), a.dp(9), a.dp(14), a.dp(9));
      pillBox.addView(btnSwitch);

      if (root instanceof FrameLayout) {
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
          -2, -2, Gravity.BOTTOM | Gravity.END);
        flp.setMargins(a.dp(12), 0, a.dp(14), a.dp(76));
        root.addView(pillBox, flp);
      } else {
        root.addView(pillBox);
      }
    } catch (Throwable ignored) {}
  }

  private static void rebuildStudioFab(MainActivity a) {
    try {
      if (a == null || a.root == null) return;
      View existing = a.root.findViewWithTag(FAB_TAG);
      if (existing != null && existing.getParent() instanceof ViewGroup) {
        ((ViewGroup) existing.getParent()).removeView(existing);
      }
      View homeBar = a.root.findViewWithTag(HOME_BAR_TAG);
      if (homeBar != null && homeBar.getParent() instanceof ViewGroup) {
        ((ViewGroup) homeBar.getParent()).removeView(homeBar);
      }
      attachStudioFab(a);
    } catch (Throwable ignored) {}
  }

  private static void refreshLangFabBadge(MainActivity a) {
    try {
      if (a == null || a.root == null) return;
      View v = a.root.findViewWithTag(LANG_FAB_TAG);
      if (v instanceof TextView) {
        int curL = getActiveLang(a);
        ((TextView) v).setText(LANG_FLAGS[curL] + " Idiomas ▾");
      }
    } catch (Throwable ignored) {}
  }

  public static void openLanguageSelector(MainActivity a, Runnable onDone) {
    openLaunchLanguageWindow(a);
  }

  private static void ensureRoomForLang(MainActivity a, int langIdx, int mode) {
    try {
      JSONArray rooms = loadFreeRooms(a);
      String targetId = "room_lang_" + langIdx;
      for (int i = 0; i < rooms.length(); i++) {
        JSONObject r = rooms.optJSONObject(i);
        if (r != null && (targetId.equals(r.optString("id"))
            || r.optInt("lang", -1) == langIdx)) {
          a.prefs.edit().putString(ACTIVE_ROOM_KEY, r.optString("id")).apply();
          return;
        }
      }
      String name = (langIdx == 0) ? "Nova IA Libre" : LANG_NAMES[langIdx];
      rooms.put(makeRoom(targetId, name, langIdx, mode));
      saveFreeRooms(a, rooms);
      a.prefs.edit().putString(ACTIVE_ROOM_KEY, targetId).apply();
    } catch (Throwable ignored) {}
  }

  private static JSONArray loadFreeRooms(MainActivity a) {
    try {
      String raw = a.prefs.getString(ROOMS_KEY, "");
      if (!TextUtils.isEmpty(raw)) {
        JSONArray arr = new JSONArray(raw);
        if (arr.length() > 0) return arr;
      }
    } catch (Throwable ignored) {}
    JSONArray defaults = new JSONArray();
    try {
      defaults.put(makeRoom("room_lang_0", "Nova IA Libre", 0, 0));
      defaults.put(makeRoom("room_lang_1", "Italiano", 1, 3));
      defaults.put(makeRoom("room_lang_2", "Inglés", 2, 2));
      defaults.put(makeRoom("room_lang_3", "Francés", 3, 3));
      defaults.put(makeRoom("room_lang_4", "Portugués", 4, 3));
      defaults.put(makeRoom("room_lang_5", "Alemán", 5, 3));
      defaults.put(makeRoom("room_lang_6", "Indonesio", 6, 3));
      defaults.put(makeRoom("room_lang_7", "Filipino", 7, 3));
      saveFreeRooms(a, defaults);
    } catch (Throwable ignored) {}
    return defaults;
  }

  private static JSONObject makeRoom(
      String id, String name, int lang, int mode) throws Exception {
    JSONObject o = new JSONObject();
    o.put("id", id);
    o.put("name", name);
    o.put("lang", lang);
    o.put("mode", mode);
    o.put("msgs", new JSONArray());
    return o;
  }

  private static void saveFreeRooms(MainActivity a, JSONArray rooms) {
    a.prefs.edit().putString(ROOMS_KEY, rooms.toString()).apply();
  }

  private static int findActiveRoomIdx(MainActivity a, JSONArray rooms) {
    String id = a.prefs.getString(ACTIVE_ROOM_KEY, "");
    for (int i = 0; i < rooms.length(); i++) {
      JSONObject r = rooms.optJSONObject(i);
      if (r != null && id.equals(r.optString("id"))) return i;
    }
    return 0;
  }

  private static void createOrSelectRoom(
      MainActivity a, String name, int lang, int mode) {
    try {
      JSONArray rooms = loadFreeRooms(a);
      for (int i = 0; i < rooms.length(); i++) {
        JSONObject r = rooms.optJSONObject(i);
        if (r != null && name.equalsIgnoreCase(r.optString("name"))) {
          a.prefs.edit().putString(ACTIVE_ROOM_KEY, r.optString("id")).apply();
          a.prefs.edit().putInt(LANG_KEY, lang).apply();
          refreshLangFabBadge(a);
          return;
        }
      }
      String id = "room_" + System.currentTimeMillis();
      rooms.put(makeRoom(id, name, lang, mode));
      saveFreeRooms(a, rooms);
      a.prefs.edit().putString(ACTIVE_ROOM_KEY, id).apply();
      a.prefs.edit().putInt(LANG_KEY, lang).apply();
      refreshLangFabBadge(a);
    } catch (Throwable ignored) {}
  }

  private static String buildIsolatedEnginePrompt(
      MainActivity a, int modeIdx, int langIdx, String level, String userMsg) {
    int safe = Math.max(0, Math.min(langIdx, LANG_NAMES.length - 1));
    int engIdx = getLangEngine(a, safe);
    String langName = LANG_NAMES[safe];
    String tutor = LANG_TUTORS[safe];
    String sys = LANG_TUTOR_SYSTEM[safe];
    String rule = ENGINE_RULES[engIdx];
    String modeTag;
    switch (modeIdx) {
      case 1:
        modeTag = "Modo Curso " + langName + " nivel " + level + ".";
        break;
      case 2:
        modeTag = "Modo Bar Attendant / Bar Boy en " + langName
          + " nivel " + level + ".";
        break;
      case 3:
        modeTag = "Modo Tutor IA de " + langName + " nivel " + level + ".";
        break;
      default:
        modeTag = "Modo IA Libre.";
        break;
    }
    return "<<<" + sys + " " + rule + " " + modeTag
      + " Identidad activa: " + tutor + ".>>>\nUsuario: " + userMsg;
  }

  public static void openFreeAiHub(MainActivity a) {
    openLanguageWorkspace(a, getActiveLang(a), 2);
  }

  private static void openFreeAiInRoom(
      MainActivity a, String roomName, int langIdx, int mode, String prompt) {
    createOrSelectRoom(a, roomName, langIdx, mode);
    if (!TextUtils.isEmpty(prompt)) {
      if (activeWorkspaceDialog != null
          && activeWorkspaceDialog.isShowing()) {
        activeWorkspaceDialog.dismiss();
      }
      recordActivity(a, 10);
      a.ask(buildIsolatedEnginePrompt(
        a, mode, langIdx, getLevel(a), prompt));
    } else {
      openLanguageWorkspace(a, langIdx, 2);
    }
  }

  public static void openHub(MainActivity a, String selectedText) {
    openLanguageWorkspace(a, getActiveLang(a), 0);
  }

  public static void openLanguageWorkspace(
      MainActivity a, int langIdx, int initialTab) {
    safeRun(a, () -> {
      setActiveLang(a, langIdx);
      if (activeWorkspaceDialog != null
          && activeWorkspaceDialog.isShowing()) {
        activeWorkspaceDialog.dismiss();
      }

      LinearLayout root = new LinearLayout(a);
      root.setOrientation(LinearLayout.VERTICAL);
      root.setBackgroundColor(bgMain(a));

      final Dialog[] holder = new Dialog[1];
      Runnable dismiss = () -> {
        if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss();
      };

      root.addView(buildFlagStrip(a, langIdx, 4),
        new LinearLayout.LayoutParams(-1, a.dp(4)));

      LinearLayout topBar = new LinearLayout(a);
      topBar.setOrientation(LinearLayout.HORIZONTAL);
      topBar.setGravity(Gravity.CENTER_VERTICAL);
      topBar.setPadding(a.dp(14), a.dp(12), a.dp(14), a.dp(10));
      topBar.setBackgroundColor(bgMain(a));

      TextView brand = new TextView(a);
      brand.setText("PARLORA");
      brand.setTextColor(INK);
      brand.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
      brand.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
      blp.setMarginEnd(a.dp(8));
      topBar.addView(brand, blp);

      TextView langPill = chipBtn(
        a, LANG_FLAGS[langIdx] + " " + LANG_NAMES[langIdx] + " ▾",
        true, () -> openLaunchLanguageWindow(a));
      topBar.addView(langPill, new LinearLayout.LayoutParams(-2, -2));

      View spacer = new View(a);
      topBar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

      TextView boardBtn = chipBtn(a, "✎", false, () -> openWhiteboard(a));
      LinearLayout.LayoutParams b1lp = new LinearLayout.LayoutParams(-2, -2);
      b1lp.setMarginEnd(a.dp(6));
      topBar.addView(boardBtn, b1lp);

      TextView exitBtn = chipBtn(a, "🇮🇹", false, () -> {
        setActiveLang(a, 1);
        rebuildStudioFab(a);
        dismiss.run();
      });
      topBar.addView(exitBtn);
      root.addView(topBar, new LinearLayout.LayoutParams(-1, -2));

      ScrollView bodyScroll = new ScrollView(a);
      bodyScroll.setVerticalScrollBarEnabled(false);
      LinearLayout body = new LinearLayout(a);
      body.setOrientation(LinearLayout.VERTICAL);
      body.setPadding(a.dp(14), a.dp(4), a.dp(14), a.dp(18));
      bodyScroll.addView(body);
      root.addView(bodyScroll, new LinearLayout.LayoutParams(-1, 0, 1f));

      LinearLayout bottomNav = new LinearLayout(a);
      bottomNav.setOrientation(LinearLayout.HORIZONTAL);
      bottomNav.setPadding(a.dp(10), a.dp(9), a.dp(10), a.dp(11));
      bottomNav.setBackground(titaniumCardBg(
        a, bgCardTop(a), bgMain(a), STROKE_TITANIUM, 0));
      apply3DElevation(a, bottomNav, 12);

      String[] navLabels = {
        "Inicio", "Estudiar", LANG_TUTORS[langIdx], "Más"
      };
      final TextView[] navBtns = new TextView[4];
      final int[] curTab = { initialTab };
      final Runnable[] renderTab = new Runnable[1];

      Runnable switchTab = () -> {
        for (int i = 0; i < 4; i++) {
          boolean on = (i == curTab[0]);
          navBtns[i].setTextColor(on ? INK : muted(a));
          navBtns[i].setBackground(on
            ? titaniumAccentBtnBg(a, accent(a), accent2(a), 14)
            : titaniumCardBg(a, bgBadge(a), bgCardBot(a), STROKE_TITANIUM, 14));
          apply3DElevation(a, navBtns[i], on ? 8 : 2);
        }
        bodyScroll.scrollTo(0, 0);
        renderTab[0].run();
      };

      for (int i = 0; i < 4; i++) {
        final int tIdx = i;
        TextView nb = new TextView(a);
        nb.setText(navLabels[i]);
        nb.setGravity(Gravity.CENTER);
        nb.setSingleLine(true);
        nb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        nb.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        nb.setPadding(a.dp(6), a.dp(11), a.dp(6), a.dp(11));
        nb.setOnClickListener(v -> {
          curTab[0] = tIdx;
          switchTab.run();
        });
        navBtns[i] = nb;
        LinearLayout.LayoutParams nlp =
          new LinearLayout.LayoutParams(0, -2, 1f);
        if (i < 3) nlp.setMarginEnd(a.dp(6));
        bottomNav.addView(nb, nlp);
      }
      root.addView(bottomNav, new LinearLayout.LayoutParams(-1, -2));

      renderTab[0] = () -> {
        body.removeAllViews();
        if (curTab[0] == 0) {
          fillWorkspaceHome(a, body, langIdx, () -> {
            curTab[0] = 1; switchTab.run();
          }, () -> {
            curTab[0] = 2; switchTab.run();
          }, () -> {
            curTab[0] = 3; switchTab.run();
          });
        } else if (curTab[0] == 1) {
          fillWorkspaceStudy(a, body, langIdx, () -> switchTab.run());
        } else if (curTab[0] == 2) {
          fillWorkspaceTutor(a, body, langIdx, dismiss, () -> switchTab.run());
        } else {
          fillWorkspaceMore(a, body, langIdx, dismiss, () -> switchTab.run());
        }
      };

      Dialog d = createFullScreenDialog(a, root, bgMain(a), bgCardBot(a));
      holder[0] = d;
      activeWorkspaceDialog = d;
      switchTab.run();
      d.show();
    });
  }

  private static void fillWorkspaceHome(
      MainActivity a, LinearLayout body, int langIdx,
      Runnable goStudy, Runnable goTutor, Runnable goMore) {
    String tutor = LANG_TUTORS[langIdx];
    String level = getLevel(a);
    int doneMods = countDoneModules(a, langIdx);
    int totalPh = ImparaOfflineAcademy.count(langIdx, VOCAB_PACK[langIdx]);

    LinearLayout hero = new LinearLayout(a);
    hero.setOrientation(LinearLayout.VERTICAL);
    hero.setPadding(a.dp(16), a.dp(15), a.dp(16), a.dp(16));
    hero.setBackground(titaniumCardBg(
      a, bgCardTop(a), bgCardBot(a), accent(a) & 0x77FFFFFF, 22));
    apply3DElevation(a, hero, 10);

    hero.addView(buildFlagStrip(a, langIdx, 3), rowGap(a, 10));

    TextView greet = new TextView(a);
    greet.setText(LANG_GREETS[langIdx] + "  ·  " + level
      + "  ·  " + LANG_ENGINE_TAGS[langIdx]);
    greet.setTextColor(accent(a));
    greet.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
    greet.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    hero.addView(greet, rowGap(a, 6));

    TextView h1 = new TextView(a);
    h1.setText(LANG_HERO_TITLES[langIdx]);
    h1.setTextColor(INK);
    h1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
    h1.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    hero.addView(h1, rowGap(a, 6));

    TextView hSub = new TextView(a);
    hSub.setText(LANG_TUTOR_BIOS[langIdx]);
    hSub.setTextColor(muted(a));
    hSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
    hero.addView(hSub, rowGap(a, 14));

    TextView btnStart = chipBtn(
      a, "▶ Empezar hoy", true, () -> openDailyLesson(a));
    btnStart.setPadding(a.dp(10), a.dp(12), a.dp(10), a.dp(12));
    btnStart.setBackground(titaniumAccentBtnBg(a, accent(a), accent2(a), 14));
    TextView btnChat = chipBtn(a, "Hablar con " + tutor, false, goTutor);
    btnChat.setPadding(a.dp(10), a.dp(12), a.dp(10), a.dp(12));
    btnChat.setBackground(titaniumCardBg(
      a, bgBadge(a), bgCardBot(a), STROKE_TITANIUM, 14));
    hero.addView(buildTwoColRow(a, btnStart, btnChat), rowGap(a, 12));

    TextView progTxt = new TextView(a);
    progTxt.setText(totalPh + " frases offline · " + doneMods
      + "/8 módulos · 100% sin internet");
    progTxt.setTextColor(muted(a));
    progTxt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);
    hero.addView(progTxt);
    body.addView(hero, rowGap(a, 12));

    TextView pillQuiz = chipBtn(
      a, "★ Quiz Offline (+30 XP)", true, () -> openOfflineQuiz(a));
    pillQuiz.setPadding(a.dp(10), a.dp(12), a.dp(10), a.dp(12));
    pillQuiz.setBackground(titaniumAccentBtnBg(a, accent(a), accent2(a), 16));
    TextView pillBar = chipBtn(
      a, "Barboy Pro 🍸", false, () -> openBarProModule(a));
    pillBar.setPadding(a.dp(10), a.dp(12), a.dp(10), a.dp(12));
    pillBar.setBackground(titaniumCardBg(
      a, bgCardTop(a), bgCardBot(a), STROKE_TITANIUM, 16));
    body.addView(buildTwoColRow(a, pillQuiz, pillBar), rowGap(a, 14));

    TextView sec = new TextView(a);
    sec.setText("Academia Completa · " + LANG_NAMES[langIdx]);
    sec.setTextColor(INK);
    sec.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
    sec.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    body.addView(sec, rowGap(a, 10));

    View t1 = buildGridTile(
      a, "Aa", "Vocabulario ›", totalPh + " frases + audio",
      () -> openVocabPack(a));
    View t2 = buildGridTile(
      a, "§", "Gramática & Voz ›", "Pronunciación y cultura",
      () -> openGrammarGuide(a));
    body.addView(buildTwoColRow(a, t1, t2), rowGap(a, 8));

    View t3 = buildGridTile(
      a, "💬", "Diálogos Reales ›", "Bar VIP y compañeros",
      () -> openDialoguesOffline(a));
    View t4 = buildGridTile(
      a, "V", "Verbos Reales ›", "Presente, pasado, futuro",
      () -> openVerbConjugator(a));
    body.addView(buildTwoColRow(a, t3, t4), rowGap(a, 8));

    View t5 = buildGridTile(
      a, "🔥", "Modismos / Jerga ›", "Habla como nativo",
      () -> openSlangPack(a));
    View t6 = buildGridTile(
      a, "A1", "Curso A1–C2 ›", "8 módulos y plan", goStudy);
    body.addView(buildTwoColRow(a, t5, t6), rowGap(a, 12));

    String[] dl = DAILY_LESSONS[langIdx];
    LinearLayout phraseCard = new LinearLayout(a);
    phraseCard.setOrientation(LinearLayout.VERTICAL);
    phraseCard.setPadding(a.dp(15), a.dp(14), a.dp(15), a.dp(14));
    phraseCard.setBackground(titaniumCardBg(
      a, bgCardTop(a), bgCardBot(a), STROKE_TITANIUM, 18));
    apply3DElevation(a, phraseCard, 6);

    TextView pTag = new TextView(a);
    pTag.setText("FRASE DE HOY · " + LANG_NAMES[langIdx].toUpperCase(Locale.ROOT));
    pTag.setTextColor(accent(a));
    pTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
    pTag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    phraseCard.addView(pTag, rowGap(a, 6));

    TextView pMain = new TextView(a);
    pMain.setText(dl[2]);
    pMain.setTextColor(INK);
    pMain.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
    pMain.setTypeface(Typeface.SERIF, Typeface.BOLD);
    phraseCard.addView(pMain, rowGap(a, 4));

    TextView pTr = new TextView(a);
    pTr.setText(dl[3] + "\nPronunciación: " + dl[4]);
    pTr.setTextColor(muted(a));
    pTr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
    phraseCard.addView(pTr, rowGap(a, 10));

    TextView btnHear = chipBtn(
      a, "▶ Escuchar", true, () -> speakInLanguage(a, dl[2], langIdx));
    btnHear.setBackground(titaniumAccentBtnBg(a, accent(a), accent2(a), 12));
    TextView btnCopy = chipBtn(
      a, "⧉ Copiar", false, () -> copyToClip(a, dl[2]));
    btnCopy.setBackground(titaniumCardBg(
      a, bgBadge(a), bgCardBot(a), STROKE_TITANIUM, 12));
    phraseCard.addView(buildTwoColRow(a, btnHear, btnCopy));
    body.addView(phraseCard, rowGap(a, 10));

    body.addView(buildOptionRow(
      a, "♡", "Mi Cuaderno (Flashcards SRS)",
      "Tus frases guardadas con repaso inteligente",
      () -> openFlashcardsSRS(a)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, "✎", "Pizarrón con " + tutor,
      "Reglas y apuntes de " + LANG_NAMES[langIdx],
      () -> openWhiteboard(a)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, "⋯", "Más herramientas y motor IA",
      "Shadowing, Escenarios Bar, Falsos Amigos y Respaldo", goMore),
      rowGap(a, 0));
  }

  private static void fillWorkspaceStudy(
      MainActivity a, LinearLayout body, int langIdx, Runnable onRefresh) {
    String level = getLevel(a);
    int done = countDoneModules(a, langIdx);
    int totalPh = ImparaOfflineAcademy.count(langIdx, VOCAB_PACK[langIdx]);

    LinearLayout headCard = new LinearLayout(a);
    headCard.setOrientation(LinearLayout.VERTICAL);
    headCard.setPadding(a.dp(14), a.dp(14), a.dp(14), a.dp(14));
    headCard.setBackground(titaniumCardBg(
      a, bgCardTop(a), bgCardBot(a), accent(a) & 0x66FFFFFF, 18));
    apply3DElevation(a, headCard, 8);

    TextView tag = new TextView(a);
    tag.setText("CURSO COMPLETO · " + LANG_FLAGS[langIdx] + " "
      + LANG_NAMES[langIdx].toUpperCase(Locale.ROOT));
    tag.setTextColor(accent(a));
    tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
    tag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    headCard.addView(tag, rowGap(a, 3));

    TextView cnt = new TextView(a);
    cnt.setText(done + " de 8 módulos · Nivel " + level);
    cnt.setTextColor(INK);
    cnt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
    cnt.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    headCard.addView(cnt, rowGap(a, 10));

    LinearLayout lvlRow = new LinearLayout(a);
    lvlRow.setOrientation(LinearLayout.HORIZONTAL);
    for (int i = 0; i < LEVELS_ALL.length; i++) {
      final String lv = LEVELS_ALL[i];
      boolean on = lv.equals(level);
      TextView b = chipBtn(a, lv, on, () -> {
        a.prefs.edit().putString(LEVEL_KEY, lv).apply();
        a.toast("Nivel activo: " + lv);
        onRefresh.run();
      });
      b.setBackground(on
        ? titaniumAccentBtnBg(a, accent(a), accent2(a), 10)
        : titaniumCardBg(a, bgBadge(a), bgCardBot(a), STROKE_TITANIUM, 10));
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
      if (i < LEVELS_ALL.length - 1) lp.setMarginEnd(a.dp(4));
      lvlRow.addView(b, lp);
    }
    headCard.addView(lvlRow, rowGap(a, 10));

    TextView createBtn = chipBtn(
      a, "✦ Crear Curso Planeado (A1–C2)", true,
      () -> openCustomCourseCreator(a));
    createBtn.setPadding(a.dp(10), a.dp(11), a.dp(10), a.dp(11));
    createBtn.setBackground(titaniumAccentBtnBg(a, accent(a), accent2(a), 12));
    headCard.addView(createBtn, new LinearLayout.LayoutParams(-1, -2));
    body.addView(headCard, rowGap(a, 12));

    View bVoc = buildGridTile(
      a, "Aa", "Vocabulario", totalPh + " frases offline",
      () -> openVocabPack(a));
    View bGram = buildGridTile(
      a, "§", "Gramática", "Pronunciación y reglas",
      () -> openGrammarGuide(a));
    body.addView(buildTwoColRow(a, bVoc, bGram), rowGap(a, 8));

    View bDial = buildGridTile(
      a, "💬", "Diálogos", "2 conversaciones reales",
      () -> openDialoguesOffline(a));
    View bQuiz = buildGridTile(
      a, "★", "Examen Quiz", "5 preguntas aleatorias",
      () -> openOfflineQuiz(a));
    body.addView(buildTwoColRow(a, bDial, bQuiz), rowGap(a, 12));

    TextView mTitle = new TextView(a);
    mTitle.setText("Plan de 8 Módulos");
    mTitle.setTextColor(INK);
    mTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
    mTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    body.addView(mTitle, rowGap(a, 8));

    for (int i = 0; i < COURSE_MODULES.length; i++) {
      final int mIdx = i;
      boolean isDone = a.prefs.getBoolean(
        "impara_mod_" + langIdx + "_" + i, false);
      String[] mod = COURSE_MODULES[i];
      String badge = isDone ? "✓" : String.valueOf(i + 1);
      View r = buildOptionRow(a, badge, mod[0], mod[1],
        () -> openModuleAction(a, langIdx, mIdx));
      if (isDone) {
        r.setBackground(titaniumCardBg(
          a, bgBadge(a), bgCardBot(a), accent(a) & 0x88FFFFFF, 15));
      }
      body.addView(r, rowGap(a, 7));
    }
  }

  private static void fillWorkspaceTutor(
      MainActivity a, LinearLayout body, int langIdx,
      Runnable dismissWin, Runnable reloadTab) {
    ensureRoomForLang(a, langIdx, 3);
    JSONArray rooms = loadFreeRooms(a);
    int rIdx = findActiveRoomIdx(a, rooms);
    JSONObject room = rooms.optJSONObject(rIdx);
    final int[] modeIdx = {
      room != null ? room.optInt("mode", langIdx == 0 ? 0 : 3) : 3
    };
    int curEng = getLangEngine(a, langIdx);

    LinearLayout profile = new LinearLayout(a);
    profile.setOrientation(LinearLayout.VERTICAL);
    profile.setGravity(Gravity.CENTER_HORIZONTAL);
    profile.setPadding(a.dp(14), a.dp(12), a.dp(14), a.dp(14));
    profile.setBackground(titaniumCardBg(
      a, bgCardTop(a), bgCardBot(a), accent(a) & 0x88FFFFFF, 18));
    apply3DElevation(a, profile, 8);

    profile.addView(buildFlagStrip(a, langIdx, 3), rowGap(a, 10));

    TextView pTag = new TextView(a);
    pTag.setText("● EN LÍNEA · " + LANG_ENGINE_TAGS[langIdx]);
    pTag.setTextColor(0xFF6EE7B7);
    pTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
    pTag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    pTag.setPadding(a.dp(10), a.dp(4), a.dp(10), a.dp(4));
    pTag.setBackground(titaniumCardBg(
      a, 0x2210B981, 0x1110B981, 0x6634D399, 999));
    LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(-2, -2);
    tagLp.setMargins(0, 0, 0, a.dp(10));
    profile.addView(pTag, tagLp);

    TutorAvatarView bigAvatar = new TutorAvatarView(a, langIdx);
    LinearLayout.LayoutParams bigLp =
      new LinearLayout.LayoutParams(a.dp(110), a.dp(110));
    bigLp.setMargins(0, 0, 0, a.dp(8));
    profile.addView(bigAvatar, bigLp);

    TextView tHead = new TextView(a);
    tHead.setText(LANG_FLAGS[langIdx] + " " + LANG_TUTORS[langIdx]);
    tHead.setTextColor(INK);
    tHead.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
    tHead.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    profile.addView(tHead, new LinearLayout.LayoutParams(-2, -2));

    TextView engLbl = new TextView(a);
    engLbl.setText(ENGINE_NAMES[curEng]);
    engLbl.setTextColor(accent(a));
    engLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);
    engLbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-2, -2);
    elp.setMargins(0, a.dp(2), 0, a.dp(4));
    profile.addView(engLbl, elp);

    TextView pBio = new TextView(a);
    pBio.setText(LANG_TUTOR_BIOS[langIdx]);
    pBio.setGravity(Gravity.CENTER);
    pBio.setTextColor(muted(a));
    pBio.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.8f);
    profile.addView(pBio, rowGap(a, 10));

    TextView btnEng = chipBtn(
      a, "⚙ Cambiar Motor IA", false,
      () -> openEngineSelector(a, langIdx, reloadTab));
    btnEng.setBackground(titaniumCardBg(
      a, bgBadge(a), bgCardBot(a), STROKE_TITANIUM, 12));
    TextView btnCalm = chipBtn(a, "⚡ Reiniciar / Calmar", true, () -> {
      setLangEngine(a, langIdx, 0);
      dismissWin.run();
      a.toast("Motor " + LANG_TUTORS[langIdx] + " reiniciado");
      a.ask(buildIsolatedEnginePrompt(
        a, modeIdx[0], langIdx, getLevel(a),
        "Reinicia tu memoria ahora. Responde en 2 líneas como "
          + LANG_TUTORS[langIdx] + " en " + LANG_NAMES[langIdx] + "."));
    });
    btnCalm.setBackground(titaniumAccentBtnBg(a, accent(a), accent2(a), 12));
    profile.addView(buildTwoColRow(a, btnEng, btnCalm),
      new LinearLayout.LayoutParams(-1, -2));
    body.addView(profile, rowGap(a, 10));

    String[] dl = DAILY_LESSONS[langIdx];
    LinearLayout welcomeBubble = new LinearLayout(a);
    welcomeBubble.setOrientation(LinearLayout.VERTICAL);
    welcomeBubble.setPadding(a.dp(12), a.dp(10), a.dp(12), a.dp(10));
    welcomeBubble.setBackground(titaniumCardBg(
      a, bgCardTop(a), bgCardBot(a), accent(a) & 0x77FFFFFF, 15));
    TextView wbName = new TextView(a);
    wbName.setText(LANG_TUTORS[langIdx].toUpperCase(Locale.ROOT)
      + " · " + LANG_NAMES[langIdx].toUpperCase(Locale.ROOT));
    wbName.setTextColor(accent(a));
    wbName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
    wbName.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    welcomeBubble.addView(wbName, rowGap(a, 3));
    TextView wbTxt = new TextView(a);
    wbTxt.setText(LANG_GREETS[langIdx] + " Soy " + LANG_TUTORS[langIdx]
      + ".\n«" + dl[2] + "» (" + dl[3] + ")");
    wbTxt.setTextColor(INK);
    wbTxt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.8f);
    welcomeBubble.addView(wbTxt);
    welcomeBubble.setOnClickListener(
      v -> speakInLanguage(a, dl[2], langIdx));
    body.addView(welcomeBubble, rowGap(a, 10));

    String[] modes = { "Libre", "Cursos", "Bar/Barco", "Tutora" };
    LinearLayout modeRow = new LinearLayout(a);
    modeRow.setOrientation(LinearLayout.HORIZONTAL);
    modeRow.setPadding(a.dp(3), a.dp(3), a.dp(3), a.dp(3));
    modeRow.setBackground(titaniumCardBg(
      a, bgCardTop(a), bgCardBot(a), STROKE_TITANIUM, 12));
    final TextView[] mBtns = new TextView[4];
    for (int i = 0; i < 4; i++) {
      final int mId = i;
      TextView mb = new TextView(a);
      mb.setText(modes[i]);
      mb.setGravity(Gravity.CENTER);
      mb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);
      mb.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      mb.setPadding(a.dp(4), a.dp(8), a.dp(4), a.dp(8));
      boolean on = (mId == modeIdx[0]);
      mb.setTextColor(on ? INK : muted(a));
      mb.setBackground(on
        ? titaniumAccentBtnBg(a, accent(a), accent2(a), 10) : null);
      mb.setOnClickListener(v -> {
        modeIdx[0] = mId;
        try {
          if (room != null) {
            room.put("mode", mId);
            saveFreeRooms(a, rooms);
          }
        } catch (Throwable ignored) {}
        for (int k = 0; k < 4; k++) {
          boolean act = (k == mId);
          mBtns[k].setTextColor(act ? INK : muted(a));
          mBtns[k].setBackground(act
            ? titaniumAccentBtnBg(a, accent(a), accent2(a), 10) : null);
        }
      });
      mBtns[i] = mb;
      modeRow.addView(mb, new LinearLayout.LayoutParams(0, -2, 1f));
    }
    body.addView(modeRow, rowGap(a, 10));

    final EditText input = styledInput(
      a, "Escribe a " + LANG_TUTORS[langIdx] + " en "
        + LANG_NAMES[langIdx] + "...", "");
    input.setMinLines(2);
    body.addView(input, rowGap(a, 8));

    TextView sendBtn = chipBtn(
      a, "Enviar al motor de " + LANG_TUTORS[langIdx] + " →", true, () -> {
        String txt = input.getText().toString().trim();
        if (txt.isEmpty()) {
          a.toast("Escribe tu mensaje primero");
          return;
        }
        try {
          if (room != null) {
            JSONArray msgs = room.optJSONArray("msgs");
            if (msgs == null) {
              msgs = new JSONArray();
              room.put("msgs", msgs);
            }
            JSONObject entry = new JSONObject();
            entry.put("t", txt);
            msgs.put(entry);
            saveFreeRooms(a, rooms);
          }
        } catch (Throwable ignored) {}
        recordActivity(a, 10);
        dismissWin.run();
        a.ask(buildIsolatedEnginePrompt(
          a, modeIdx[0], langIdx, getLevel(a), txt));
      });
    sendBtn.setPadding(a.dp(12), a.dp(12), a.dp(12), a.dp(12));
    sendBtn.setBackground(titaniumAccentBtnBg(a, accent(a), accent2(a), 14));
    body.addView(sendBtn, rowGap(a, 12));

    String[] quickPrompts = {
      "Preséntate como " + LANG_TUTORS[langIdx] + " y dame 3 frases VIP en "
        + LANG_NAMES[langIdx],
      "Explícame el pizarrón de " + LANG_NAMES[langIdx],
      "Hazme un diálogo corto nivel " + getLevel(a) + " en "
        + LANG_NAMES[langIdx]
    };
    for (String qp : quickPrompts) {
      body.addView(buildOptionRow(
        a, "✦", qp, "Motor " + LANG_TUTORS[langIdx], () -> {
          dismissWin.run();
          a.ask(buildIsolatedEnginePrompt(
            a, modeIdx[0], langIdx, getLevel(a), qp));
        }), rowGap(a, 6));
    }

    JSONArray msgs = room != null ? room.optJSONArray("msgs") : null;
    if (msgs != null && msgs.length() > 0) {
      TextView hLbl = new TextView(a);
      hLbl.setText("Mensajes recientes con " + LANG_TUTORS[langIdx]);
      hLbl.setTextColor(muted(a));
      hLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
      LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
      hlp.setMargins(0, a.dp(8), 0, a.dp(6));
      body.addView(hLbl, hlp);

      for (int i = msgs.length() - 1; i >= 0; i--) {
        JSONObject m = msgs.optJSONObject(i);
        if (m == null) continue;
        String t = m.optString("t");
        body.addView(buildOptionRow(
          a, LANG_FLAGS[langIdx], t, "Toca para reenviar", () -> {
            dismissWin.run();
            a.ask(buildIsolatedEnginePrompt(
              a, modeIdx[0], langIdx, getLevel(a), t));
          }), rowGap(a, 6));
      }
    }
  }

  private static void openEngineSelector(
      MainActivity a, int langIdx, Runnable onDone) {
    LinearLayout box = dialogHeader(
      a, "CALIBRACIÓN DE MOTOR · " + LANG_TUTORS[langIdx],
      "Elige el motor de " + LANG_NAMES[langIdx]);
    final AlertDialog[] holder = new AlertDialog[1];
    int cur = getLangEngine(a, langIdx);
    String[] descs = {
      "Respuestas cortas y precisas, evita que la IA divague",
      "Charla natural con traducción rápida en español",
      "Especializado en Bar Attendant, cócteles y cruceros",
      "Solo corrige tus frases y te da la versión nativa"
    };
    for (int i = 0; i < ENGINE_NAMES.length; i++) {
      final int idx = i;
      String lbl = ENGINE_NAMES[i] + (i == cur ? " · Activo" : "");
      View r = buildOptionRow(a, "⚡", lbl, descs[i], () -> {
        setLangEngine(a, langIdx, idx);
        if (holder[0] != null) holder[0].dismiss();
        a.toast("Motor: " + ENGINE_NAMES[idx]);
        if (onDone != null) onDone.run();
      });
      if (i == cur) {
        r.setBackground(titaniumCardBg(
          a, bgBadge(a), bgCardBot(a), accent(a), 15));
      }
      box.addView(r, rowGap(a, 7));
    }
    AlertDialog d = new AlertDialog.Builder(a)
      .setNegativeButton("Cerrar", null).create();
    holder[0] = d;
    styleDialogWindow(a, d, box);
  }

  private static void fillWorkspaceMore(
      MainActivity a, LinearLayout body, int langIdx,
      Runnable dismissWin, Runnable reloadMore) {
    TextView h = new TextView(a);
    h.setText("Motor IA y Herramientas");
    h.setTextColor(INK);
    h.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
    h.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    body.addView(h, rowGap(a, 10));

    body.addView(buildOptionRow(
      a, "⚡", "Motor IA: " + ENGINE_NAMES[getLangEngine(a, langIdx)],
      "Calibra el motor exclusivo de " + LANG_TUTORS[langIdx],
      () -> openEngineSelector(a, langIdx, reloadMore)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, LANG_FLAGS[langIdx], "Cambiar de idioma",
      "Abrir academia de los 8 idiomas",
      () -> openLaunchLanguageWindow(a)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, "◎", "Shadowing (1.0x → 0.75x)",
      "Entrena tu acento y oído en " + LANG_NAMES[langIdx],
      () -> openShadowingDialog(a)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, "🍸", "Barboy Pro (30 cócteles)",
      "Recetario offline, técnica y upselling VIP",
      () -> openBarProModule(a)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, "🚢", "Escenarios de Bar a bordo",
      "Práctica real en " + LANG_NAMES[langIdx],
      () -> openScenariosDialog(a)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, "✎", "Corrector IA (" + LANG_TUTORS[langIdx] + ")",
      "Corrige tu frase en " + LANG_NAMES[langIdx],
      () -> openCorrectorDialog(a)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, "!", "Falsos Amigos",
      "Trampas comunes entre idiomas",
      () -> openFalseFriends(a)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, "▤", "Historial de conversaciones",
      "Guardar o cargar sesiones del chat",
      () -> openHistoryDialog(a)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, "⧉", "Respaldo de progreso (JSON)",
      "Copiar o restaurar tus cursos y flashcards",
      () -> openBackupDialog(a)), rowGap(a, 8));

    body.addView(buildOptionRow(
      a, "🇮🇹", "Volver a Parlora Italiano (Sofía)",
      "Regresar a tu pantalla original de Italiano", () -> {
        setActiveLang(a, 1);
        rebuildStudioFab(a);
        dismissWin.run();
      }), rowGap(a, 0));
  }

  // ===== VOCABULARIO 520+ FRASES OFFLINE CON BUSCADOR Y FILTROS =====
  private static void openVocabPack(MainActivity a) {
    safeRun(a, () -> {
      int l = getActiveLang(a);
      ArrayList<String[]> fullPack =
        ImparaOfflineAcademy.getPhrases(l, VOCAB_PACK[l]);
      final String[] activeCat = { "Todo" };
      final int[] limit = { 50 };

      LinearLayout root = dialogHeader(
        a, "VOCABULARIO OFFLINE · " + LANG_FLAGS[l] + " " + LANG_NAMES[l],
        fullPack.size() + " Frases Reales (Sin Internet)");

      EditText search = styledInput(
        a, "Buscar en " + fullPack.size() + " frases (hielo, Negroni, turno)...", "");
      root.addView(search, rowGap(a, 8));

      HorizontalScrollView catScroll = new HorizontalScrollView(a);
      catScroll.setHorizontalScrollBarEnabled(false);
      LinearLayout catRow = new LinearLayout(a);
      catRow.setOrientation(LinearLayout.HORIZONTAL);
      final TextView[] cBtns = new TextView[VOCAB_CATS.length];

      TextView countLbl = new TextView(a);
      countLbl.setTextColor(muted(a));
      countLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);

      ScrollView scroll = new ScrollView(a);
      LinearLayout list = new LinearLayout(a);
      list.setOrientation(LinearLayout.VERTICAL);
      scroll.addView(list);

      final Runnable[] render = new Runnable[1];
      render[0] = () -> {
        for (int i = 0; i < VOCAB_CATS.length; i++) {
          boolean on = VOCAB_CATS[i].equals(activeCat[0]);
          cBtns[i].setBackground(on
            ? titaniumAccentBtnBg(a, accent(a), accent2(a), 999)
            : titaniumCardBg(a, bgBadge(a), bgCardBot(a), STROKE_TITANIUM, 999));
        }
        list.removeAllViews();
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        ArrayList<String[]> matched = new ArrayList<>();
        for (String[] item : fullPack) {
          if (!catMatches(activeCat[0], item[0])) continue;
          if (!q.isEmpty()
              && !item[1].toLowerCase(Locale.ROOT).contains(q)
              && !item[2].toLowerCase(Locale.ROOT).contains(q)) {
            continue;
          }
          matched.add(item);
        }
        int shown = Math.min(matched.size(), limit[0]);
        countLbl.setText("Mostrando " + shown + " de " + matched.size()
          + " frases · Toca para oír");

        for (int i = 0; i < shown; i++) {
          String[] item = matched.get(i);
          String sub = item[2] + "\n[" + item[0] + "] " + item[3];
          list.addView(buildOptionRow(
            a, "▶", item[1], sub, () -> {
              speakInLanguage(a, item[1], l);
              recordActivity(a, 2);
            }), rowGap(a, 6));
        }

        if (matched.size() > shown) {
          TextView moreBtn = chipBtn(
            a, "Mostrar más (" + shown + " / " + matched.size() + ")",
            true, () -> {
              limit[0] += 60;
              render[0].run();
            });
          moreBtn.setBackground(
            titaniumAccentBtnBg(a, accent(a), accent2(a), 14));
          list.addView(moreBtn, rowGap(a, 6));
        }
      };

      for (int i = 0; i < VOCAB_CATS.length; i++) {
        final String cat = VOCAB_CATS[i];
        TextView b = chipBtn(a, cat, false, () -> {
          activeCat[0] = cat;
          limit[0] = 50;
          render[0].run();
        });
        cBtns[i] = b;
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        if (i < VOCAB_CATS.length - 1) lp.setMarginEnd(a.dp(5));
        catRow.addView(b, lp);
      }
      catScroll.addView(catRow);
      root.addView(catScroll, rowGap(a, 6));
      root.addView(countLbl, rowGap(a, 6));
      root.addView(scroll, new LinearLayout.LayoutParams(-1, a.dp(320)));
      render[0].run();

      search.addTextChangedListener(new TextWatcher() {
        public void beforeTextChanged(
          CharSequence s, int st, int c, int af) {}
        public void onTextChanged(
          CharSequence s, int st, int b, int c) {
          limit[0] = 50;
          render[0].run();
        }
        public void afterTextChanged(Editable s) {}
      });

      AlertDialog d = new AlertDialog.Builder(a)
        .setPositiveButton("Hacer Quiz", (x, y) -> openOfflineQuiz(a))
        .setNegativeButton("Cerrar", null)
        .create();
      styleDialogWindow(a, d, root);
    });
  }

  private static void openGrammarGuide(MainActivity a) {
    safeRun(a, () -> {
      int l = getActiveLang(a);
      String[][] guides = GRAMMAR_PACK[l];
      ScrollView scroll = new ScrollView(a);
      LinearLayout box = dialogHeader(
        a, "GRAMÁTICA Y VOZ · " + LANG_FLAGS[l] + " " + LANG_NAMES[l],
        "Reglas Clave y Cultura");

      for (String[] g : guides) {
        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(a.dp(12), a.dp(11), a.dp(12), a.dp(11));
        card.setBackground(titaniumCardBg(
          a, bgCardTop(a), bgCardBot(a), STROKE_TITANIUM, 15));

        TextView t = new TextView(a);
        t.setText("§ " + g[0]);
        t.setTextColor(accent(a));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        card.addView(t, rowGap(a, 4));

        TextView r = new TextView(a);
        r.setText(g[1]);
        r.setTextColor(INK);
        r.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(r, rowGap(a, 7));

        TextView ex = chipBtn(
          a, "▶ Ejemplo: " + g[2], false,
          () -> speakInLanguage(a, g[2], l));
        ex.setBackground(titaniumCardBg(
          a, bgBadge(a), bgCardBot(a), accent(a) & 0x66FFFFFF, 12));
        card.addView(ex, new LinearLayout.LayoutParams(-1, -2));

        box.addView(card, rowGap(a, 8));
      }
      scroll.addView(box);

      AlertDialog d = new AlertDialog.Builder(a)
        .setPositiveButton("Practicar con " + LANG_TUTORS[l], (x, y) -> {
          String p = "Dame un ejercicio corto de gramática en "
            + LANG_NAMES[l] + " nivel " + getLevel(a) + ".";
          openFreeAiInRoom(a, LANG_NAMES[l], l, 3, p);
        })
        .setNegativeButton("Cerrar", null)
        .create();
      styleDialogWindow(a, d, scroll);
    });
  }

  private static void openDialoguesOffline(MainActivity a) {
    safeRun(a, () -> {
      int l = getActiveLang(a);
      String[][] dialogs = DIALOGUE_PACK[l];
      ScrollView scroll = new ScrollView(a);
      LinearLayout box = dialogHeader(
        a, "DIÁLOGOS REALES · " + LANG_FLAGS[l] + " " + LANG_NAMES[l],
        "Toca cada línea para oír");

      for (String[] dg : dialogs) {
        TextView dt = new TextView(a);
        dt.setText("💬 " + dg[0]);
        dt.setTextColor(accent(a));
        dt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        dt.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        box.addView(dt, rowGap(a, 6));

        for (int k = 1; k < dg.length; k++) {
          String[] parts = dg[k].split("\\|");
          String mainLine = parts[0].trim();
          String trLine = parts.length > 1 ? parts[1].trim() : "";
          int colon = mainLine.indexOf(':');
          String speakTxt = colon >= 0
            ? mainLine.substring(colon + 1).trim() : mainLine;
          box.addView(buildOptionRow(
            a, "▶", mainLine, trLine,
            () -> speakInLanguage(a, speakTxt, l)), rowGap(a, 6));
        }
      }
      scroll.addView(box);

      AlertDialog d = new AlertDialog.Builder(a)
        .setPositiveButton("Rol en vivo con " + LANG_TUTORS[l], (x, y) -> {
          String p = "Hagamos un juego de rol en vivo de barra en "
            + LANG_NAMES[l] + ". Empieza tú con una frase corta.";
          openFreeAiInRoom(a, LANG_NAMES[l], l, 2, p);
        })
        .setNegativeButton("Cerrar", null)
        .create();
      styleDialogWindow(a, d, scroll);
    });
  }

  private static void openSlangPack(MainActivity a) {
    safeRun(a, () -> {
      int l = getActiveLang(a);
      String[][] sl = SLANG_PACK[l];
      ScrollView scroll = new ScrollView(a);
      LinearLayout box = dialogHeader(
        a, "MODISMOS REALES · " + LANG_FLAGS[l] + " " + LANG_NAMES[l],
        "Habla como un nativo");

      for (String[] item : sl) {
        box.addView(buildOptionRow(
          a, "🔥", item[0] + " — " + item[1], item[2],
          () -> speakInLanguage(a, item[0], l)), rowGap(a, 7));
      }
      scroll.addView(box);

      AlertDialog d = new AlertDialog.Builder(a)
        .setPositiveButton("Más jerga con " + LANG_TUTORS[l], (x, y) -> {
          String p = "Enséñame 4 expresiones callejeras útiles de "
            + LANG_NAMES[l] + " con significado en español.";
          openFreeAiInRoom(a, LANG_NAMES[l], l, 3, p);
        })
        .setNegativeButton("Cerrar", null)
        .create();
      styleDialogWindow(a, d, scroll);
    });
  }

  private static void openOfflineQuiz(MainActivity a) {
    safeRun(a, () -> {
      int l = getActiveLang(a);
      ArrayList<String[]> pack =
        ImparaOfflineAcademy.getPhrases(l, VOCAB_PACK[l]);
      ArrayList<Integer> order = new ArrayList<>();
      for (int i = 0; i < pack.size(); i++) order.add(i);
      Collections.shuffle(order);
      final int total = Math.min(5, order.size());
      final int[] step = { 0 };
      final int[] score = { 0 };

      LinearLayout root = dialogHeader(
        a, "EXAMEN OFFLINE · " + LANG_FLAGS[l] + " " + LANG_NAMES[l],
        "Quiz Aleatorio (" + pack.size() + " frases)");

      TextView qStatus = new TextView(a);
      qStatus.setTextColor(accent(a));
      qStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
      qStatus.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      root.addView(qStatus, rowGap(a, 6));

      TextView qText = new TextView(a);
      qText.setTextColor(INK);
      qText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
      qText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      root.addView(qText, rowGap(a, 10));

      LinearLayout optsBox = new LinearLayout(a);
      optsBox.setOrientation(LinearLayout.VERTICAL);
      root.addView(optsBox);

      final Runnable[] renderQ = new Runnable[1];
      renderQ[0] = () -> {
        optsBox.removeAllViews();
        if (step[0] >= total) {
          recordActivity(a, 30);
          qStatus.setText("¡EXAMEN TERMINADO! +30 XP");
          qText.setText("Tu puntaje: " + score[0] + " de " + total
            + " en " + LANG_NAMES[l]);
          TextView replay = chipBtn(a, "↻ Nuevo Quiz Aleatorio", true, () -> {
            Collections.shuffle(order);
            step[0] = 0;
            score[0] = 0;
            renderQ[0].run();
          });
          optsBox.addView(replay, rowGap(a, 6));
          return;
        }
        int correctIdx = order.get(step[0]);
        String[] correct = pack.get(correctIdx);
        qStatus.setText("Pregunta " + (step[0] + 1) + "/" + total
          + " · Aciertos: " + score[0]);
        qText.setText("¿Qué significa:\n«" + correct[1] + "»?");
        speakInLanguage(a, correct[1], l);

        ArrayList<Integer> choices = new ArrayList<>();
        choices.add(correctIdx);
        for (int idx : order) {
          if (choices.size() >= 3) break;
          if (idx != correctIdx
              && !pack.get(idx)[2].equals(correct[2])) {
            choices.add(idx);
          }
        }
        Collections.shuffle(choices);

        for (int cIdx : choices) {
          final boolean isRight = (cIdx == correctIdx);
          optsBox.addView(buildOptionRow(
            a, "•", pack.get(cIdx)[2], "", () -> {
              if (isRight) {
                score[0]++;
                a.toast("✓ ¡Correcto!");
              } else {
                a.toast("✕ Era: " + correct[2]);
              }
              step[0]++;
              renderQ[0].run();
            }), rowGap(a, 7));
        }
      };
      renderQ[0].run();

      AlertDialog d = new AlertDialog.Builder(a)
        .setNegativeButton("Cerrar", null).create();
      styleDialogWindow(a, d, root);
    });
  }

  private static void openDailyLesson(MainActivity a) {
    safeRun(a, () -> {
      int l = getActiveLang(a);
      String[] dl = DAILY_LESSONS[l];
      ScrollView scroll = new ScrollView(a);
      String tag = "LECCIÓN DEL DÍA · " + LANG_FLAGS[l] + " " + LANG_NAMES[l];
      LinearLayout box = dialogHeader(a, tag, dl[0]);

      LinearLayout ruleCard = new LinearLayout(a);
      ruleCard.setOrientation(LinearLayout.VERTICAL);
      ruleCard.setPadding(a.dp(12), a.dp(10), a.dp(12), a.dp(10));
      ruleCard.setBackground(titaniumCardBg(
        a, bgBadge(a), bgCardBot(a), accent(a) & 0x66FFFFFF, 14));
      TextView rLbl = new TextView(a);
      rLbl.setText("CLAVE PRÁCTICA");
      rLbl.setTextColor(accent(a));
      rLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
      rLbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      ruleCard.addView(rLbl);
      TextView rTxt = new TextView(a);
      rTxt.setText(dl[1]);
      rTxt.setTextColor(INK);
      rTxt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
      ruleCard.addView(rTxt);
      box.addView(ruleCard, rowGap(a, 10));

      box.addView(buildOptionRow(
        a, "▶", dl[2], dl[3] + "\n" + dl[4],
        () -> speakInLanguage(a, dl[2], l)), rowGap(a, 8));

      box.addView(buildOptionRow(
        a, "▶", dl[5], dl[6] + "\n" + dl[7],
        () -> speakInLanguage(a, dl[5], l)), rowGap(a, 8));

      scroll.addView(box);
      AlertDialog d = new AlertDialog.Builder(a)
        .setPositiveButton("Practicar con " + LANG_TUTORS[l], (x, y) -> {
          recordActivity(a, 20);
          String p = "Practiquemos la lección del día: " + dl[0]
            + " en " + LANG_NAMES[l] + ".";
          openFreeAiInRoom(a, LANG_NAMES[l], l, 3, p);
        })
        .setNeutralButton("Guardar SRS", (x, y) ->
          saveFlashcardDirect(a, dl[2] + " — " + dl[3]))
        .setNegativeButton("Cerrar", null)
        .create();
      styleDialogWindow(a, d, scroll);
    });
  }

  private static void openWhiteboard(MainActivity a) {
    safeRun(a, () -> {
      int l = getActiveLang(a);
      String key = "impara_board_lang_" + l;
      String saved = a.prefs.getString(key, DEFAULT_BOARDS[l]);
      LinearLayout box = dialogHeader(
        a, "PIZARRÓN · " + LANG_FLAGS[l] + " " + LANG_NAMES[l],
        "Apuntes con " + LANG_TUTORS[l]);

      EditText et = styledInput(a, "Escribe tus reglas y apuntes...", saved);
      et.setMinLines(6);
      et.setGravity(Gravity.TOP | Gravity.START);
      box.addView(et);

      AlertDialog d = new AlertDialog.Builder(a)
        .setPositiveButton("Guardar", (x, y) -> {
          a.prefs.edit().putString(key, et.getText().toString()).apply();
          a.toast("Pizarrón guardado");
        })
        .setNeutralButton("Explicar con " + LANG_TUTORS[l], (x, y) -> {
          String txt = et.getText().toString().trim();
          a.prefs.edit().putString(key, txt).apply();
          String p = "Explícame con ejemplos estas notas de "
            + LANG_NAMES[l] + ":\n" + txt;
          openFreeAiInRoom(a, LANG_NAMES[l], l, 3, p);
        })
        .setNegativeButton("Cerrar", null)
        .create();
      styleDialogWindow(a, d, box);
    });
  }

  private static void openBarProModule(MainActivity a) {
    safeRun(a, () -> {
      LinearLayout root = dialogHeader(
        a, "BAR ATTENDANT / BAR BOY PRO", "30 Cócteles de Crucero");
      EditText search = styledInput(
        a, "Buscar cóctel o destilado (Negroni, Gin, Ron)...", "");
      ScrollView scroll = new ScrollView(a);
      LinearLayout list = new LinearLayout(a);
      list.setOrientation(LinearLayout.VERTICAL);
      scroll.addView(list);

      Runnable render = () -> {
        list.removeAllViews();
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        for (String[] c : COCKTAILS_30) {
          if (q.isEmpty()
              || c[0].toLowerCase(Locale.ROOT).contains(q)
              || c[1].toLowerCase(Locale.ROOT).contains(q)) {
            final String[] item = c;
            list.addView(buildOptionRow(
              a, "🍸", item[0], item[1],
              () -> showCocktailDetail(a, item)), rowGap(a, 6));
          }
        }
      };

      root.addView(search, rowGap(a, 8));
      root.addView(scroll, new LinearLayout.LayoutParams(-1, a.dp(320)));
      render.run();

      search.addTextChangedListener(new TextWatcher() {
        public void beforeTextChanged(
          CharSequence s, int st, int c, int af) {}
        public void onTextChanged(
          CharSequence s, int st, int b, int c) { render.run(); }
        public void afterTextChanged(Editable s) {}
      });

      AlertDialog d = new AlertDialog.Builder(a)
        .setNegativeButton("Cerrar", null).create();
      styleDialogWindow(a, d, root);
    });
  }

  private static void showCocktailDetail(MainActivity a, String[] c) {
    recordActivity(a, 5);
    ScrollView scroll = new ScrollView(a);
    LinearLayout box = dialogHeader(a, "RECETARIO OFFLINE · CRUCERO", c[0]);
    box.addView(buildOptionRow(a, "ml", "Receta exacta", c[1], null),
      rowGap(a, 6));
    box.addView(buildOptionRow(a, "⚙", "Técnica y copa", c[2], null),
      rowGap(a, 6));
    box.addView(buildOptionRow(a, "✦", "Garnish", c[3], null),
      rowGap(a, 6));
    box.addView(buildOptionRow(
      a, "▶", "Upselling VIP (Toca para oír EN)", c[4],
      () -> speakInLanguage(a, c[4], 2)), rowGap(a, 0));
    scroll.addView(box);

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Practicar con Emma", (x, y) -> {
        String p = "Simula un cliente VIP y yo le vendo un " + c[0] + ".";
        openFreeAiInRoom(a, "Inglés", 2, 2, p);
      })
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, scroll);
  }

  private static void openCustomCourseCreator(MainActivity a) {
    safeRun(a, () -> {
      int l = getActiveLang(a);
      LinearLayout box = dialogHeader(
        a, "CREADOR DE CURSOS A1–C2",
        "Curso Planeado · " + LANG_NAMES[l]);
      EditText et = styledInput(
        a, "Tema (ej. Bar VIP, Vocabulario Diario, Viajes)...", "");
      box.addView(et, rowGap(a, 8));

      AlertDialog d = new AlertDialog.Builder(a)
        .setPositiveButton("Crear con " + LANG_TUTORS[l], (x, y) -> {
          String topic = et.getText().toString().trim();
          if (topic.isEmpty()) topic = "Conversación práctica";
          String p = "Crea un curso planeado de 6 módulos sobre '" + topic
            + "' en " + LANG_NAMES[l] + " nivel " + getLevel(a)
            + " con explicación en español y empieza por el módulo 1.";
          openFreeAiInRoom(a, LANG_NAMES[l], l, 1, p);
        })
        .setNegativeButton("Cancelar", null)
        .create();
      styleDialogWindow(a, d, box);
    });
  }

  private static void openModuleAction(
      MainActivity a, int langIdx, int mIdx) {
    safeRun(a, () -> {
      String[] mod = COURSE_MODULES[mIdx];
      String key = "impara_mod_" + langIdx + "_" + mIdx;
      boolean done = a.prefs.getBoolean(key, false);
      String langName = LANG_NAMES[langIdx];
      String tutor = LANG_TUTORS[langIdx];
      final AlertDialog[] holder = new AlertDialog[1];

      LinearLayout box = dialogHeader(
        a, LANG_FLAGS[langIdx] + " " + langName + " · " + getLevel(a),
        mod[0]);

      box.addView(buildOptionRow(
        a, "Aa", "Estudiar 520+ Frases Offline",
        "Frases con audio y buscador sin internet", () -> {
          if (holder[0] != null) holder[0].dismiss();
          openVocabPack(a);
        }), rowGap(a, 7));

      box.addView(buildOptionRow(
        a, "▶", "Tomar clase completa con " + tutor,
        "Explicación en español, 6 frases y diálogo", () -> {
          if (holder[0] != null) holder[0].dismiss();
          String p = "Dame la clase completa del módulo '" + mod[0]
            + "' en " + langName + " nivel " + getLevel(a)
            + " con pronunciación en español.";
          openFreeAiInRoom(a, langName, langIdx, 1, p);
        }), rowGap(a, 7));

      box.addView(buildOptionRow(
        a, "★", "Hacer Quiz Offline del idioma",
        "5 preguntas con puntaje y +30 XP", () -> {
          if (holder[0] != null) holder[0].dismiss();
          openOfflineQuiz(a);
        }), rowGap(a, 7));

      box.addView(buildOptionRow(
        a, done ? "✓" : "○",
        done ? "Marcar como pendiente" : "Marcar completado (+25 XP)",
        "Actualiza tu progreso en " + langName, () -> {
          a.prefs.edit().putBoolean(key, !done).apply();
          if (!done) recordActivity(a, 25);
          if (holder[0] != null) holder[0].dismiss();
          a.toast(done ? "Marcado pendiente" : "Módulo completado (+25 XP)");
          openLanguageWorkspace(a, langIdx, 1);
        }), rowGap(a, 0));

      AlertDialog d = new AlertDialog.Builder(a)
        .setNegativeButton("Cerrar", null).create();
      holder[0] = d;
      styleDialogWindow(a, d, box);
    });
  }

  private static String[][] getVerbList(int langIdx, boolean general) {
    switch (langIdx) {
      case 1: return general ? VERBS_IT_GENERAL : VERBS_IT_DAILY;
      case 2: return general ? VERBS_EN_GENERAL : VERBS_EN_DAILY;
      case 3: return general ? VERBS_FR_GENERAL : VERBS_FR_DAILY;
      case 4: return general ? VERBS_PT_GENERAL : VERBS_PT_DAILY;
      case 5: return general ? VERBS_DE_GENERAL : VERBS_DE_DAILY;
      case 6: return general ? VERBS_ID_GENERAL : VERBS_ID_DAILY;
      case 7: return general ? VERBS_TL_GENERAL : VERBS_TL_DAILY;
      default: return general ? VERBS_EN_GENERAL : VERBS_EN_DAILY;
    }
  }

  private static void openVerbConjugator(MainActivity a) {
    safeRun(a, () -> {
      int initL = getActiveLang(a);
      if (initL == 0) initL = 2;
      final int[] verbLang = { initL };
      final boolean[] showGeneral = { false };
      final AlertDialog[] holder = new AlertDialog[1];
      Runnable dismiss = () -> {
        if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss();
      };

      LinearLayout root = dialogHeader(
        a, "CONJUGADOR OFFLINE · 7 IDIOMAS", "Verbos Diarios y Generales");

      HorizontalScrollView langScroll = new HorizontalScrollView(a);
      langScroll.setHorizontalScrollBarEnabled(false);
      LinearLayout langRow = new LinearLayout(a);
      langRow.setOrientation(LinearLayout.HORIZONTAL);
      final TextView[] lBtns = new TextView[7];

      LinearLayout modeRow = new LinearLayout(a);
      modeRow.setOrientation(LinearLayout.HORIZONTAL);
      modeRow.setPadding(a.dp(3), a.dp(3), a.dp(3), a.dp(3));
      modeRow.setBackground(titaniumCardBg(
        a, bgCardTop(a), bgCardBot(a), STROKE_TITANIUM, 12));
      TextView tabDaily = new TextView(a);
      TextView tabGeneral = new TextView(a);

      EditText search = styledInput(
        a, "Buscar verbo en idioma o español...", "");
      ScrollView scroll = new ScrollView(a);
      LinearLayout list = new LinearLayout(a);
      list.setOrientation(LinearLayout.VERTICAL);
      scroll.addView(list);

      final Runnable[] render = new Runnable[1];
      render[0] = () -> {
        for (int i = 0; i < 7; i++) {
          int lId = i + 1;
          boolean on = (verbLang[0] == lId);
          lBtns[i].setTextColor(INK);
          lBtns[i].setBackground(on
            ? titaniumAccentBtnBg(a, FLAG_ACCENT[lId], FLAG_ACCENT_2[lId], 999)
            : titaniumCardBg(a, bgBadge(a), bgCardBot(a), STROKE_TITANIUM, 999));
        }
        boolean gen = showGeneral[0];
        tabDaily.setTextColor(!gen ? INK : muted(a));
        tabDaily.setBackground(!gen
          ? titaniumAccentBtnBg(a, accent(a), accent2(a), 10) : null);
        tabGeneral.setTextColor(gen ? INK : muted(a));
        tabGeneral.setBackground(gen
          ? titaniumAccentBtnBg(a, accent(a), accent2(a), 10) : null);

        list.removeAllViews();
        String qRaw = search.getText().toString().trim();
        String q = qRaw.toLowerCase(Locale.ROOT);
        String[][] data = getVerbList(verbLang[0], gen);

        for (String[] v : data) {
          if (q.isEmpty()
              || v[0].toLowerCase(Locale.ROOT).contains(q)
              || v[1].toLowerCase(Locale.ROOT).contains(q)) {
            final String[] verb = v;
            final int curL = verbLang[0];
            String title = verb[0] + " (" + verb[1] + ")";
            list.addView(buildOptionRow(
              a, LANG_FLAGS[curL], title, "Pres: " + verb[2],
              () -> showVerbDetail(a, verb, curL)), rowGap(a, 6));
          }
        }

        final int curL = verbLang[0];
        final String langName = LANG_NAMES[curL];
        String aiTitle = qRaw.isEmpty()
          ? "Conjugar cualquier verbo con " + LANG_TUTORS[curL]
          : "Conjugar «" + qRaw + "» en " + langName;
        View aiRow = buildOptionRow(a, "✦", aiTitle,
          "Motor " + LANG_TUTORS[curL] + " offline", () -> {
            dismiss.run();
            String target = qRaw.isEmpty() ? "un verbo" : "'" + qRaw + "'";
            String prompt = "Conjuga completamente " + target + " en "
              + langName + " con pronunciación en español.";
            openFreeAiInRoom(a, langName, curL, 3, prompt);
          });
        aiRow.setBackground(titaniumCardBg(
          a, bgBadge(a), bgCardBot(a), accent(a), 15));
        list.addView(aiRow, rowGap(a, 6));
      };

      for (int i = 0; i < 7; i++) {
        final int langId = i + 1;
        String lbl = LANG_FLAGS[langId] + " " + LANG_NAMES[langId];
        TextView b = chipBtn(a, lbl, false, () -> {
          verbLang[0] = langId;
          render[0].run();
        });
        lBtns[i] = b;
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        if (i < 6) lp.setMarginEnd(a.dp(5));
        langRow.addView(b, lp);
      }
      langScroll.addView(langRow);
      root.addView(langScroll, rowGap(a, 8));

      tabDaily.setText("Diarios & Bar");
      tabDaily.setGravity(Gravity.CENTER);
      tabDaily.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
      tabDaily.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      tabDaily.setPadding(a.dp(4), a.dp(7), a.dp(4), a.dp(7));
      tabDaily.setOnClickListener(v -> {
        showGeneral[0] = false;
        render[0].run();
      });

      tabGeneral.setText("Lista General");
      tabGeneral.setGravity(Gravity.CENTER);
      tabGeneral.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
      tabGeneral.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      tabGeneral.setPadding(a.dp(4), a.dp(7), a.dp(4), a.dp(7));
      tabGeneral.setOnClickListener(v -> {
        showGeneral[0] = true;
        render[0].run();
      });

      modeRow.addView(tabDaily, new LinearLayout.LayoutParams(0, -2, 1f));
      modeRow.addView(tabGeneral, new LinearLayout.LayoutParams(0, -2, 1f));
      root.addView(modeRow, rowGap(a, 8));

      root.addView(search, rowGap(a, 8));
      root.addView(scroll, new LinearLayout.LayoutParams(-1, a.dp(300)));
      render[0].run();

      search.addTextChangedListener(new TextWatcher() {
        public void beforeTextChanged(
          CharSequence s, int st, int c, int af) {}
        public void onTextChanged(
          CharSequence s, int st, int b, int c) { render[0].run(); }
        public void afterTextChanged(Editable s) {}
      });

      AlertDialog dialog = new AlertDialog.Builder(a)
        .setNegativeButton("Cerrar", null).create();
      holder[0] = dialog;
      styleDialogWindow(a, dialog, root);
    });
  }

  private static void showVerbDetail(MainActivity a, String[] v, int langIdx) {
    recordActivity(a, 5);
    int safeL = Math.max(0, Math.min(langIdx, LANG_NAMES.length - 1));
    String langName = LANG_NAMES[safeL];
    String thirdLabel = (safeL == 2)
      ? "Participio" : (safeL >= 6 ? "En curso" : "Imperfecto");
    ScrollView scroll = new ScrollView(a);
    String hdr = LANG_FLAGS[safeL] + " " + langName + " · TOCA PARA OÍR";
    LinearLayout box = dialogHeader(a, hdr, v[0] + " (" + v[1] + ")");
    box.addView(buildOptionRow(
      a, "▶", "Presente", v[2],
      () -> speakInLanguage(a, v[2], safeL)), rowGap(a, 7));
    box.addView(buildOptionRow(
      a, "▶", "Pasado", v[3],
      () -> speakInLanguage(a, v[3], safeL)), rowGap(a, 7));
    box.addView(buildOptionRow(
      a, "▶", thirdLabel, v[4],
      () -> speakInLanguage(a, v[4], safeL)), rowGap(a, 7));
    box.addView(buildOptionRow(
      a, "▶", "Futuro", v[5],
      () -> speakInLanguage(a, v[5], safeL)), rowGap(a, 0));
    scroll.addView(box);

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Practicar con " + LANG_TUTORS[safeL], (x, y) -> {
        String p = "Dame 3 frases de bar usando '" + v[0] + "' en "
          + langName + " con pronunciación en español.";
        openFreeAiInRoom(a, langName, safeL, 3, p);
      })
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, scroll);
  }

  public static void saveFlashcardDirect(MainActivity a, String text) {
    if (TextUtils.isEmpty(text)) return;
    try {
      JSONArray arr = new JSONArray(a.prefs.getString(FLASH_KEY, "[]"));
      JSONObject card = new JSONObject();
      card.put("t", text.trim());
      card.put("lang", getActiveLang(a));
      card.put("box", 1);
      arr.put(card);
      a.prefs.edit().putString(FLASH_KEY, arr.toString()).apply();
      a.toast("Guardado en Flashcards SRS");
    } catch (Throwable ignored) {}
  }

  private static void openFlashcardsSRS(MainActivity a) {
    try {
      JSONArray arr = new JSONArray(a.prefs.getString(FLASH_KEY, "[]"));
      ScrollView scroll = new ScrollView(a);
      LinearLayout box = dialogHeader(
        a, "REPETICIÓN INTELIGENTE (SRS)",
        "Tus Flashcards (" + arr.length() + ")");

      if (arr.length() == 0) {
        TextView emp = new TextView(a);
        emp.setText("Aún no tienes flashcards guardadas. Toca ♡.");
        emp.setTextColor(muted(a));
        box.addView(emp);
      } else {
        for (int i = arr.length() - 1; i >= 0; i--) {
          final int idx = i;
          JSONObject c = arr.optJSONObject(i);
          if (c == null) continue;
          int l = c.optInt("lang", 1);
          int lvl = c.optInt("box", 1);
          String st = (lvl >= 3) ? "Dominada" : (lvl == 2 ? "Repaso" : "Difícil");
          int fIdx = Math.max(0, Math.min(l, LANG_FLAGS.length - 1));
          box.addView(buildOptionRow(
            a, LANG_FLAGS[fIdx], c.optString("t"),
            "Estado: " + st + " · Toca para evaluar", () -> {
              speakInLanguage(a, c.optString("t"), l);
              AlertDialog eval = new AlertDialog.Builder(a)
                .setTitle("¿Qué tan bien la recordaste?")
                .setMessage(c.optString("t"))
                .setPositiveButton("Fácil (+10 XP)", (x, y) -> {
                  try {
                    c.put("box", 3);
                    a.prefs.edit().putString(FLASH_KEY, arr.toString()).apply();
                    recordActivity(a, 10);
                    a.toast("Marcada como Dominada");
                  } catch (Throwable ignored) {}
                })
                .setNeutralButton("Bien (+5 XP)", (x, y) -> {
                  try {
                    c.put("box", 2);
                    a.prefs.edit().putString(FLASH_KEY, arr.toString()).apply();
                    recordActivity(a, 5);
                    a.toast("En repaso");
                  } catch (Throwable ignored) {}
                })
                .setNegativeButton("Borrar", (x, y) -> {
                  arr.remove(idx);
                  a.prefs.edit().putString(FLASH_KEY, arr.toString()).apply();
                  a.toast("Tarjeta eliminada");
                })
                .create();
              eval.show();
            }), rowGap(a, 6));
        }
      }
      scroll.addView(box);
      AlertDialog d = new AlertDialog.Builder(a)
        .setNegativeButton("Cerrar", null).create();
      styleDialogWindow(a, d, scroll);
    } catch (Throwable ignored) {}
  }

  private static void openFalseFriends(MainActivity a) {
    ScrollView scroll = new ScrollView(a);
    LinearLayout box = dialogHeader(a, "TRAMPAS COMUNES", "Falsos Amigos");
    for (String[] f : FALSE_FRIENDS) {
      box.addView(buildOptionRow(
        a, "!", f[0] + " = " + f[1], f[2], null), rowGap(a, 6));
    }
    scroll.addView(box);
    AlertDialog d = new AlertDialog.Builder(a)
      .setNegativeButton("Cerrar", null).create();
    styleDialogWindow(a, d, scroll);
  }

  private static void openShadowingDialog(MainActivity a) {
    int l = getActiveLang(a);
    LinearLayout box = dialogHeader(
      a, "ENTRENADOR DE ACENTO", "Shadowing · " + LANG_NAMES[l]);
    EditText et = styledInput(
      a, "Escribe o pega una frase...", DAILY_LESSONS[l][2]);
    box.addView(et);
    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Iniciar 1.0x → 0.75x",
        (x, y) -> startShadowingCycle(a, et.getText().toString()))
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, box);
  }

  private static void openScenariosDialog(MainActivity a) {
    int l = getActiveLang(a);
    String langName = LANG_NAMES[l];
    LinearLayout box = dialogHeader(
      a, "PRÁCTICA REAL A BORDO", "Escenarios en " + langName);
    final AlertDialog[] holder = new AlertDialog[1];
    String[][] sc = {
      {"🍸", "Atender huésped VIP en barra",
        "Simula un huésped VIP en el bar en " + langName + "."},
      {"🧊", "Coordinación Bar Boy / Restock",
        "Simula trabajo rápido de hielo y stock en " + langName + "."},
      {"⚠", "Manejar una queja con calma",
        "Simula un cliente molesto en el bar en " + langName + "."},
      {"⭐", "Entrevista ascenso a Bartender",
        "Hazme 5 preguntas de entrevista en " + langName + "."}
    };
    for (String[] s : sc) {
      box.addView(buildOptionRow(
        a, s[0], s[1], "Motor " + LANG_TUTORS[l], () -> {
          if (holder[0] != null) holder[0].dismiss();
          openFreeAiInRoom(a, langName, l, 2, s[2]);
        }), rowGap(a, 7));
    }
    AlertDialog d = new AlertDialog.Builder(a)
      .setNegativeButton("Cerrar", null).create();
    holder[0] = d;
    styleDialogWindow(a, d, box);
  }

  private static void openCorrectorDialog(MainActivity a) {
    int l = getActiveLang(a);
    LinearLayout box = dialogHeader(
      a, "CORRECTOR IA", "Mejora tu frase en " + LANG_NAMES[l]);
    EditText et = styledInput(a, "Escribe tu frase para corregir...", "");
    box.addView(et);
    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Corregir con " + LANG_TUTORS[l], (x, y) -> {
        String txt = et.getText().toString().trim();
        if (!txt.isEmpty()) {
          String p = "Corrige esta frase en " + LANG_NAMES[l]
            + " y dame una versión más natural: '" + txt + "'";
          openFreeAiInRoom(a, LANG_NAMES[l], l, 3, p);
        }
      })
      .setNegativeButton("Cancelar", null)
      .create();
    styleDialogWindow(a, d, box);
  }

  private static void openHistoryDialog(MainActivity a) {
    try {
      JSONArray arr = new JSONArray(a.prefs.getString(HIST_KEY, "[]"));
      ScrollView scroll = new ScrollView(a);
      LinearLayout box = dialogHeader(
        a, "HISTORIAL DE CHATS", "Sesiones (" + arr.length() + ")");
      final AlertDialog[] holder = new AlertDialog[1];
      box.addView(buildOptionRow(
        a, "+", "Guardar chat actual ahora",
        "Guarda la conversación activa", () -> {
          ChatBubbles.saveCurrentChat(a);
          if (holder[0] != null) holder[0].dismiss();
        }), rowGap(a, 8));

      for (int i = arr.length() - 1; i >= 0; i--) {
        final int idx = i;
        JSONObject s = arr.optJSONObject(i);
        if (s == null) continue;
        JSONArray msgs = s.optJSONArray("msgs");
        int count = msgs != null ? msgs.length() : 0;
        box.addView(buildOptionRow(
          a, "▤", s.optString("title", "Sesión"),
          count + " mensajes", () -> {
            if (holder[0] != null) holder[0].dismiss();
            ChatBubbles.openSavedChat(a, idx);
          }), rowGap(a, 6));
      }
      scroll.addView(box);
      AlertDialog d = new AlertDialog.Builder(a)
        .setNegativeButton("Cerrar", null).create();
      holder[0] = d;
      styleDialogWindow(a, d, scroll);
    } catch (Throwable ignored) {}
  }

  private static void openBackupDialog(MainActivity a) {
    LinearLayout box = dialogHeader(
      a, "RESPALDO LOCAL", "Exportar o Restaurar Progreso");
    EditText et = styledInput(
      a, "Pega aquí tu respaldo JSON para restaurar...", "");
    box.addView(et);
    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Copiar respaldo", (x, y) -> {
        try {
          JSONObject bk = new JSONObject();
          bk.put("xp", a.prefs.getInt(XP_KEY, 0));
          bk.put("streak", a.prefs.getInt(STREAK_KEY, 1));
          bk.put("flash", a.prefs.getString(FLASH_KEY, "[]"));
          bk.put("rooms", a.prefs.getString(ROOMS_KEY, "[]"));
          ClipboardManager cm = (ClipboardManager)
            a.getSystemService(Context.CLIPBOARD_SERVICE);
          if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Backup", bk.toString()));
          }
          a.toast("Respaldo JSON copiado");
        } catch (Throwable ignored) {}
      })
      .setNeutralButton("Restaurar", (x, y) -> {
        try {
          JSONObject bk = new JSONObject(et.getText().toString().trim());
          SharedPreferences.Editor ed = a.prefs.edit();
          if (bk.has("xp")) ed.putInt(XP_KEY, bk.optInt("xp"));
          if (bk.has("streak")) ed.putInt(STREAK_KEY, bk.optInt("streak"));
          if (bk.has("flash")) ed.putString(FLASH_KEY, bk.optString("flash"));
          if (bk.has("rooms")) ed.putString(ROOMS_KEY, bk.optString("rooms"));
          ed.apply();
          a.toast("Progreso restaurado");
        } catch (Throwable t) {
          a.toast("JSON inválido");
        }
      })
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, box);
  }

  public static void recordActivity(MainActivity a, int gainedXp) {
    try {
      SharedPreferences prefs = a.prefs;
      int today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
      int last = prefs.getInt(LAST_DAY_KEY, -1);
      int streak = prefs.getInt(STREAK_KEY, 0);
      if (last != today) {
        streak = (last == today - 1) ? streak + 1 : 1;
        prefs.edit()
          .putInt(LAST_DAY_KEY, today)
          .putInt(STREAK_KEY, streak)
          .apply();
      }
      int nextXp = prefs.getInt(XP_KEY, 0) + Math.max(0, gainedXp);
      prefs.edit().putInt(XP_KEY, nextXp).apply();
    } catch (Throwable ignored) {}
  }

  // ===== DATOS OFFLINE COMPLETOS (8 IDIOMAS) =====
  private static final String[][] DAILY_LESSONS = {
    {"Upselling VIP en Barra", "Ofrece siempre dos opciones concretas.",
      "¿Le gustaría probar nuestro Negroni clásico?", "Sugerencia elegante",
      "Tono cálido y seguro", "¿Prefiere su bebida sola o con hielo grande?",
      "Pregunta profesional", "Claridad y cortesía"},
    {"Saludo VIP en Italiano", "Usa 'Lei' y 'Desidera' con huéspedes.",
      "Buonasera, cosa gradisce da bere stasera?", "Buenas noches, ¿qué desea beber?",
      "buo-na-sé-ra, kó-za gra-dí-she", "Desidera con ghiaccio o liscio?",
      "¿Lo desea con hielo o solo?", "de-zí-de-ra kon guiá-cho o lí-sho"},
    {"5-Star Bar Service", "Usa 'Would you care for...' en vez de 'What do you want?'.",
      "Good evening! Would you care for a classic Negroni?", "¡Buenas noches! ¿Le apetece un Negroni?",
      "gud ív-ning, wud yu ker for...", "Would you like that neat or on the rocks?",
      "¿Lo prefiere solo o con hielo?", "nit or on de roks"},
    {"Hospitalité au Bar", "Di siempre 'Bonjour/Bonsoir' antes de preguntar.",
      "Bonsoir, que désirez-vous boire ce soir ?", "Buenas noches, ¿qué desea beber?",
      "bon-suár, ke de-zi-ré-vu buár", "Avec glaçons ou sans glaçons ?",
      "¿Con hielo o sin hielo?", "a-vék gla-són u san gla-són"},
    {"Atendimento no Bar", "En Brasil, D+i = YI y T+i = CHI.",
      "Boa noite! O que gostaria de beber?", "¡Buenas noches! ¿Qué le gustaría beber?",
      "bó-a nói-chi, u ki gos-ta-ría", "Prefere com gelo ou sem gelo?",
      "¿Prefiere con hielo o sin hielo?", "kom yé-lu u seim yé-lu"},
    {"Service an der Bar", "El verbo va en posición 2 y usa 'Sie' formal.",
      "Guten Abend! Was möchten Sie gerne trinken?", "¡Buenas noches! ¿Qué le gustaría beber?",
      "gú-ten á-bent, vas mój-ten zi", "Mit Eis oder ohne Eis?",
      "¿Con hielo o sin hielo?", "mit ais ó-der ó-ne ais"},
    {"Bahasa Indonesia a Bordo", "Los verbos NO se conjugan: sudah (pasado), akan (futuro).",
      "Selamat pagi! Bisa bantu saya ambil es batu?", "¡Buenos días! ¿Me ayudas con hielo?",
      "se-lá-mat pá-gui, bí-sa bán-tu", "Terima kasih banyak, teman!",
      "¡Muchas gracias, amigo!", "te-rí-ma ká-sij bá-ñak"},
    {"Tagalo con Compañeros", "Agrega 'po' para mostrar respeto y cariño.",
      "Magandang umaga po! Puwede bang patulong sa bar?", "¡Buenos días! ¿Me ayudas en la barra?",
      "ma-gan-dáng u-má-ga po", "Maraming salamat po, kuya!",
      "¡Muchas gracias, hermano!", "ma-rá-ming sa-lá-mat po"}
  };

  private static final String[] DEFAULT_BOARDS = {
    "PIZARRÓN BAR PRO:\n• Cítricos/crema = SHAKE\n• Solo licores = STIR\n• Protocolo LAST: Listen, Apologize, Solve, Thank",
    "PIZARRÓN ITALIANO:\n• C+e/i = CH (ciao)\n• G+e/i = Y (gelato)\n• GN = Ñ | GLI = LLI\n• Vorrei = Quisiera",
    "PIZARRÓN INGLÉS BAR:\n• Neat = solo\n• Up = frío sin hielo\n• On the rocks = con hielo\n• Behind you! = ¡Paso detrás!",
    "PIZARRÓN FRANCÉS:\n• OU = u | OI = ua | EAU = o\n• S/T/D finales son mudas\n• Siempre di Bonjour/Bonsoir primero",
    "PIZARRÓN PORTUGUÉS:\n• D+i = YI (dia)\n• T+i = CHI (noite)\n• Pois não = Con mucho gusto",
    "PIZARRÓN ALEMÁN:\n• EI = ai | IE = i larga\n• W = v | V = f | SCH = sh\n• Sustantivos siempre en Mayúscula",
    "PIZARRÓN INDONESIO:\n• Cero conjugaciones\n• Sudah = pasado | Sedang = ahora | Akan = futuro\n• Siap! = ¡A la orden!",
    "PIZARRÓN FILIPINO:\n• Po = respeto (Salamat po)\n• Kuya = hermano | Ate = hermana\n• Tara! = ¡Vamos! | Sige = ¡Dale!"
  };

  private static final String[][][] VOCAB_PACK = {
    { // 0 ES
      {"Saludos","Buenas noches, bienvenido al salón.","Saludo formal VIP","bué-nas nó-ches"},
      {"Saludos","Es un placer atenderle esta noche.","Cortesía 5 estrellas","es un pla-sér"},
      {"Bar VIP","¿Prefiere su bebida sola o con hielo grande?","Pregunta de destilados","só-la o kon ié-lo"},
      {"Bar VIP","¿Desea mejorar a nuestro destilado reserva?","Upselling profesional","des-ti-lá-do re-sér-va"},
      {"Crucero","Paso detrás de ti con cristalería caliente.","Seguridad en barra","pá-so de-trás"},
      {"Emergencias","¿Tiene alguna alergia o intolerancia?","Protocolo de salud","a-lér-jia"}
    },
    { // 1 IT
      {"Saludos","Buongiorno! Come sta oggi?","¡Buenos días! ¿Cómo está hoy?","buon-yór-no, kó-me stá"},
      {"Saludos","Buonasera, si accomodi pure!","Buenas noches, ¡póngase cómodo!","buo-na-sé-ra"},
      {"Bar VIP","Desidera con ghiaccio o liscio?","¿Lo desea con hielo o solo?","kon guiá-cho o lí-sho"},
      {"Bar VIP","Arriva subito, un attimo di pazienza!","¡Sale enseguida, un momento!","a-rí-va sú-bi-to"},
      {"Crucero","Attenzione, passo dietro di te!","¡Atención, paso detrás de ti!","a-ten-tsió-ne"},
      {"Emergencias","Ha qualche allergia alimentare?","¿Tiene alguna alergia?","a kuál-ke a-ler-yía"}
    },
    { // 2 EN
      {"Saludos","Good evening! Welcome to the lounge.","¡Buenas noches! Bienvenido al salón.","gud ív-ning, wél-kom"},
      {"Saludos","How is your cruise going so far?","¿Cómo va su crucero hasta ahora?","hau iz yor kruz"},
      {"Bar VIP","Would you like that neat or on the rocks?","¿Lo prefiere solo o con hielo?","nit or on de roks"},
      {"Bar VIP","Coming right up, enjoy your evening!","¡Sale enseguida, disfrute su noche!","kó-ming rait ap"},
      {"Crucero","Behind you! Hot glassware coming through.","¡Detrás! Paso con cristalería caliente.","bi-jáind yu"},
      {"Emergencias","Do you have any allergies?","¿Tiene alguna alergia?","é-ni á-ler-yis"}
    },
    { // 3 FR
      {"Saludos","Bonjour Madame, bienvenue !","Buenos días señora, ¡bienvenida!","bon-yúr ma-dám"},
      {"Saludos","Bonsoir Monsieur, comment allez-vous ?","Buenas noches señor, ¿cómo está?","bon-suár me-sié"},
      {"Bar VIP","Avec glaçons ou sans glaçons ?","¿Con hielo o sin hielo?","a-vék gla-són"},
      {"Bar VIP","Voici votre cocktail, bonne dégustation !","Aquí tiene su cóctel, ¡disfrute!","vua-sí vó-tre kok-tél"},
      {"Crucero","Attention, je passe derrière vous !","¡Atención, paso detrás de usted!","a-tan-sión"},
      {"Emergencias","Avez-vous des allergies ?","¿Tiene alguna alergia?","a-vé-vu de za-ler-yí"}
    },
    { // 4 PT
      {"Saludos","Bom dia! Tudo bem com você?","¡Buenos días! ¿Todo bien contigo?","bom yí-a, tú-du beim"},
      {"Saludos","Boa noite, seja muito bem-vindo!","Buenas noches, ¡muy bienvenido!","bó-a nói-chi"},
      {"Bar VIP","Prefere com gelo ou sem gelo?","¿Prefiere con hielo o sin hielo?","kom yé-lu u seim yé-lu"},
      {"Bar VIP","Aqui está sua bebida, aproveite!","Aquí está su bebida, ¡disfrute!","a-kí is-tá sú-a"},
      {"Crucero","Com licença, passando atrás de você!","¡Con permiso, pasando detrás!","kom li-sén-sa"},
      {"Emergencias","Você tem alguma alergia?","¿Tiene alguna alergia?","tem al-gú-ma a-ler-yía"}
    },
    { // 5 DE
      {"Saludos","Guten Tag! Herzlich willkommen.","¡Buenos días! Bienvenido.","gú-ten tak, jérts-lij"},
      {"Saludos","Guten Abend! Wie geht es Ihnen?","¡Buenas noches! ¿Cómo está?","gú-ten á-bent"},
      {"Bar VIP","Mit Eis oder ohne Eis?","¿Con hielo o sin hielo?","mit ais ó-der ó-ne ais"},
      {"Bar VIP","Kommt sofort, zum Wohl!","¡Sale enseguida, salud!","komt zo-fórt, tsum vol"},
      {"Crucero","Vorsicht, ich komme von hinten!","¡Cuidado, paso por detrás!","fór-zijt, ij kó-me"},
      {"Emergencias","Haben Sie irgendwelche Allergien?","¿Tiene alguna alergia?","já-ben zi a-ler-guí-en"}
    },
    { // 6 ID
      {"Saludos","Selamat pagi / siang / malam!","¡Buenos días / tardes / noches!","se-lá-mat pá-gui / má-lam"},
      {"Saludos","Apa kabar, bro? Baik-baik saja?","¿Cómo estás, hermano? ¿Todo bien?","á-pa ká-bar"},
      {"Bar VIP","Mau pakai es batu atau tidak?","¿Quiere con hielo o sin hielo?","máu pá-kai es bá-tu"},
      {"Crucero","Hati-hati, saya di belakang kamu!","¡Cuidado, estoy detrás de ti!","já-ti já-ti"},
      {"Diario","Terima kasih banyak, teman!","¡Muchas gracias, amigo!","te-rí-ma ká-sij bá-ñak"},
      {"Emergencias","Ada masalah? Saya bisa bantu.","¿Hay algún problema? Puedo ayudar.","á-da ma-sá-laj"}
    },
    { // 7 TL
      {"Saludos","Magandang umaga / gabi po!","¡Buenos días / buenas noches!","ma-gan-dáng u-má-ga po"},
      {"Saludos","Kumusta ka, kuya / ate?","¿Cómo estás, hermano / hermana?","ku-mus-tá ka, kú-ya"},
      {"Bar VIP","Gusto mo ba ng yelo o wala?","¿Quiere con hielo o sin hielo?","gús-to mo ba ng yé-lo"},
      {"Crucero","Tabi po, dadaan ako sa likod!","¡Permiso, paso por detrás!","ta-bí po, da-da-án"},
      {"Diario","Maraming salamat po!","¡Muchas gracias!","ma-rá-ming sa-lá-mat po"},
      {"Emergencias","Ayos ka lang ba? Kailangan ng tulong?","¿Estás bien? ¿Necesitas ayuda?","á-yos ka lang ba"}
    }
  };

  private static final String[][][] GRAMMAR_PACK = {
    { // ES
      {"Regla Shake vs Stir","Cócteles con cítricos, crema o huevo = SHAKE. Solo licores = STIR.","Negroni va removido; Margarita va agitada."},
      {"Protocolo LAST","Listen, Apologize, Solve, Thank para manejar quejas.","Lamento la demora, lo preparo ahora mismo."},
      {"Upselling VIP","Ofrece siempre 2 opciones concretas de marca o estilo.","¿Prefiere Grey Goose o Belvedere para su Martini?"},
      {"Mise en Place","Revisa hielo, garnish y cristalería antes de abrir turno.","Todo listo antes de las 17:00."}
    },
    { // IT
      {"Pronunciación Clave","C+e/i=CH; G+e/i=Y; GN=Ñ; GLI=LLI; SC+e/i=SH.","Ghiaccio se lee guiá-cho."},
      {"Cortesía con Lei","Usa Lei (usted) y Vorrei (quisiera) con huéspedes.","Cosa desidera bere questa sera?"},
      {"Passato Prossimo","Avere/essere + participio (-ato, -uto, -ito).","Ho preparato un cocktail."},
      {"Cultura Aperitivo","Spritz y Negroni se sirven entre las 18:00 y 20:00.","Un Aperol Spritz con ghiaccio!"}
    },
    { // EN
      {"Cortesía 5 Estrellas","Usa 'May I take your order?' o 'Would you care for...?'","Would you care for another round?"},
      {"Neat / Up / Rocks","Neat=solo; Up=enfriado sin hielo; Rocks=con hielo.","Martini straight up with olives, please."},
      {"Presente Continuo","am/is/are + verbo-ing para acciones en turno.","I am getting fresh ice right now."},
      {"Pronunciación TH","Lengua suave entre dientes en thank, this, that.","Thank you very much!"}
    },
    { // FR
      {"Vocales Combinadas","OU=u; OI=ua; EAU/AU=o; AI=e.","Bonsoir se pronuncia bon-suár."},
      {"Consonantes Mudas","S, T, D, X y Z finales casi nunca suenan.","Trois se lee truá."},
      {"Regla de Bonjour","Di siempre Bonjour/Bonsoir antes de preguntar.","Bonsoir ! Que désirez-vous ?"},
      {"Trato Formal (Vous)","Usa Vous y Je voudrais con clientes.","Je voudrais un verre de vin rouge."}
    },
    { // PT
      {"Sonidos de Brasil","D+i=YI (dia); T+i=CHI (noite); R inicial=J suave.","Obrigado (hombre) / Obrigada (mujer)."},
      {"Vocales Nasales","Terminación -ão suena como 'aum' nasal.","Caipirinha de limão!"},
      {"Pois não","Significa '¿En qué puedo ayudarle?' o 'Con gusto'.","Pois não, o que deseja?"},
      {"Futuro Rápido","En Brasil se usa 'vou + verbo' casi siempre.","Eu vou preparar agora mesmo."}
    },
    { // DE
      {"Pronunciación","EI=ai; IE=i larga; W=v; V=f; SCH=sh; Z=ts.","Bier = bía; Eis = ais."},
      {"Posición del Verbo","El verbo conjugado SIEMPRE va en posición 2.","Heute arbeite ich an der Bar."},
      {"Trato Formal (Sie)","Usa Sie con mayúscula para huéspedes.","Was möchten Sie trinken?"},
      {"Mayúsculas","Todos los sustantivos inician con mayúscula.","Das Eis, das Glas, der Cocktail."}
    },
    { // ID
      {"Cero Conjugaciones","El verbo no cambia: sudah (pasado), sedang (ahora), akan (futuro).","Saya sudah makan."},
      {"Pronunciación Fácil","C siempre es CH; G siempre suave (pagi = pá-gui).","Terima kasih banyak!"},
      {"Plurales Duplicados","Repite la palabra para plural: teman-teman (amigos).","Hati-hati = ten cuidado."},
      {"Respeto a Bordo","Llama Mas (chico) o Mbak (chica) a compañeros.","Terima kasih banyak, Mas!"}
    },
    { // TL
      {"El Poder de Po","Agrega 'po' al final para respeto: Salamat po, Opo.","Magandang gabi po!"},
      {"Palabras del Español","Mesa, baso, yelo, trabaho, kumusta, kutsara.","Sige = ¡Sigue / Dale!"},
      {"Kuya y Ate","Llama Kuya a compañero mayor y Ate a compañera.","Salamat po, Kuya!"},
      {"Taglish Natural","Mezclar Tagalo con inglés es normal a bordo.","Busy tayo tonight, kaya natin to!"}
    }
  };

  private static final String[][][] DIALOGUE_PACK = {
    { // ES
      {"Atención VIP en Barra",
        "Tú: Buenas noches, bienvenido. ¿Qué le apetece disfrutar?|Saludo cálido",
        "Cliente: Algo seco y refrescante con ginebra.|Preferencia clara",
        "Tú: Le recomiendo nuestro Gin Tonic o un Negroni clásico.|Dos opciones"},
      {"Coordinación de Turno",
        "Barboy: ¿Cómo estamos de hielo y vasos?|Chequeo rápido",
        "Bartender: Dos cubetas de hielo y 20 limas cortadas.|Pedido exacto"}
    },
    { // IT
      {"Al Bar del Crucero",
        "Tú: Buonasera! Cosa gradisce da bere stasera?|¿Qué le apetece beber?",
        "Ospite: Vorrei un Negroni, ma non troppo forte.|Quisiera un Negroni suave",
        "Tú: Perfetto, le preparo un Negroni Sbagliato!|¡Le preparo un Sbagliato!"},
      {"Con un Compañero",
        "Tú: Ciao! Tutto bene con il turno oggi?|¿Todo bien en el turno?",
        "Collega: Sì, ma abbiamo finito i bicchieri puliti.|Se acabaron los vasos"}
    },
    { // EN
      {"5-Star Cruise Bar",
        "Tú: Good evening! May I start you off with a cocktail?|¿Puedo ofrecerle un cóctel?",
        "Guest: Something refreshing with gin.|Algo refrescante con gin",
        "Tú: Our cucumber Gin Tonic or French 75 are favorites.|Dos recomendaciones"},
      {"Bar Boy Teamwork",
        "Bartender: We are running low on crushed ice and mint.|Falta hielo picado y menta",
        "Tú: Copy that! Grabbing both right now.|¡Copiado! Los traigo ya"}
    },
    { // FR
      {"Service au Bar",
        "Tú: Bonsoir Madame ! Que désirez-vous boire ?|¿Qué desea beber?",
        "Cliente: Un Espresso Martini, s’il vous plaît.|Un Espresso Martini",
        "Tú: Très bien, je vous le prépare tout de suite.|Se lo preparo enseguida"},
      {"Avec un Collègue",
        "Tú: Salut ! Tu as besoin de glace ?|¿Necesitas hielo?",
        "Collègue: Oui merci, et des citrons verts !|¡Sí gracias, y limas!"}
    },
    { // PT
      {"Atendimento no Bar",
        "Tú: Boa noite! O que gostaria de beber?|¿Qué le gustaría beber?",
        "Cliente: Uma Caipirinha de limão bem gelada.|Una Caipirinha bien fría",
        "Tú: Com cachaça ou vodka?|¿Con cachaza o vodka?"},
      {"No Turno do Bar",
        "Tú: Precisa de ajuda com o gelo?|¿Necesitas ayuda con el hielo?",
        "Colega: Sim, valeu! Traz mais limões.|¡Sí gracias, trae más limas!"}
    },
    { // DE
      {"An der Bar",
        "Tú: Guten Abend! Was möchten Sie trinken?|¿Qué le gustaría beber?",
        "Gast: Ein kaltes Bier und einen Gin Tonic, bitte.|Cerveza fría y Gin Tonic",
        "Tú: Sehr gerne! Mit Zitrone oder Gurke?|¿Con limón o pepino?"},
      {"Im Team",
        "Tú: Brauchst du mehr Eis oder Gläser?|¿Necesitas más hielo o vasos?",
        "Kollege: Ja bitte, zwei Eimer Eis!|¡Sí, dos cubetas de hielo!"}
    },
    { // ID
      {"Con Compañeros en Barra",
        "Tú: Halo Mas! Apa kabar? Sibuk hari ini?|¡Hola bro! ¿Ocupado hoy?",
        "Teman: Lumayan sibuk, butuh es batu lagi.|Algo ocupado, falta hielo",
        "Tú: Siap! Saya ambil dua ember es sekarang.|¡Listo! Traigo dos cubetas"},
      {"En el Crew Mess",
        "Tú: Sudah makan belum?|¿Ya comiste?",
        "Teman: Belum, ayo makan bareng!|Todavía no, ¡vamos juntos!"}
    },
    { // TL
      {"Sa Bar (Con Compañeros)",
        "Tú: Kumusta kuya? Busy ba tayo ngayong gabi?|¿Ocupados esta noche?",
        "Kasama: Medyo busy! Patulong sa yelo at baso.|Ayúdame con hielo y vasos",
        "Tú: Sige, kukunin ko na ngayon!|¡Dale, los traigo ahora!"},
      {"Después del Turno",
        "Tú: Kain na tayo sa crew mess!|¡Vamos a comer!",
        "Kasama: Tara! Gutom na gutom na ako.|¡Vamos! Tengo mucha hambre"}
    }
  };

  private static final String[][][] SLANG_PACK = {
    { // ES
      {"86 (Eighty-six)","Producto agotado","Ej: 86 menta fresca."},
      {"In the weeds","Saturado de pedidos","Ej: Estoy in the weeds."},
      {"Neat","Destilado solo sin hielo","Ej: Macallan 12 neat."},
      {"On the rocks","Servido con hielo","Ej: Whisky on the rocks."}
    },
    { // IT
      {"Figurati!","¡Faltaría más!","Respuesta elegante al gracias."},
      {"Dai!","¡Vamos / en serio!","Muy usado entre compañeros."},
      {"Magari!","¡Ojalá!","Cuando deseas algo mucho."},
      {"Boh!","¡Ni idea!","Coloquial súper común."}
    },
    { // EN
      {"My pleasure!","¡Es un placer!","Más elegante que you're welcome."},
      {"Coming right up!","¡Sale enseguida!","Frase clásica de barra."},
      {"On the house","Invitación de la casa","This round is on the house."},
      {"Top-shelf","Destilados premium","Would you like top-shelf?"}
    },
    { // FR
      {"Pas de souci !","¡Sin problema!","Muy amable y natural."},
      {"C’est nickel !","¡Impecable!","Cuando algo queda perfecto."},
      {"Ça marche !","¡Trato hecho!","Para confirmar rápido."},
      {"Santé !","¡Salud!","Al brindar."}
    },
    { // PT
      {"Beleza!","¡Genial / todo bien!","La más usada en Brasil."},
      {"Valeu!","¡Gracias!","Entre compañeros de turno."},
      {"Bora!","¡Vamos!","Abreviatura de embora."},
      {"Show de bola!","¡Excelente!","Cuando algo sale muy bien."}
    },
    { // DE
      {"Alles klar!","¡Todo claro!","Confirmación número 1."},
      {"Prost! / Zum Wohl!","¡Salud!","Prost casual; Zum Wohl vino."},
      {"Feierabend!","¡Fin del turno!","El mejor momento del día."},
      {"Genau!","¡Exacto!","Para mostrar acuerdo."}
    },
    { // ID
      {"Siap!","¡Listo / a la orden!","Respuesta top en el barco."},
      {"Mantap!","¡Excelente / brutal!","Cuando algo sale genial."},
      {"Santai aja!","¡Tranquilo!","Para bajar el estrés."},
      {"Semangat!","¡Ánimo!","Para motivar compañeros."}
    },
    { // TL
      {"Tara!","¡Vamos!","Para invitar a comer o salir."},
      {"Kaya mo yan!","¡Tú puedes!","Motivación muy querida."},
      {"Sige!","¡Dale / claro!","Del español 'sigue'."},
      {"Ingat!","¡Cuídate!","Despedida cálida."}
    }
  };

  private static final String[][] VERBS_IT_DAILY = {
    {"Essere","Ser / estar","sono, sei, è, siamo, siete, sono","sono stato/a","ero, eri, era","sarò, sarai"},
    {"Avere","Tener","ho, hai, ha, abbiamo, avete, hanno","ho avuto","avevo, avevi","avrò, avrai"},
    {"Volere","Querer","voglio, vuoi, vuole, vogliamo","ho voluto","volevo","vorrò (vorrei)"},
    {"Bere","Beber","bevo, bevi, beve, beviamo","ho bevuto","bevevo","berrò, berrai"},
    {"Preparare","Preparar","preparo, prepari, prepara","ho preparato","preparavo","preparerò"},
    {"Portare","Traer / llevar","porto, porti, porta","ho portato","portavo","porterò"}
  };
  private static final String[][] VERBS_IT_GENERAL = {
    {"Andare","Ir","vado, vai, va, andiamo, vanno","sono andato/a","andavo","andrò, andrai"},
    {"Fare","Hacer","faccio, fai, fa, facciamo, fanno","ho fatto","facevo","farò, farai"},
    {"Dire","Decir","dico, dici, dice, diciamo","ho detto","dicevo","dirò, dirai"},
    {"Potere","Poder","posso, puoi, può, possiamo","ho potuto","potevo","potrò, potrai"},
    {"Sapere","Saber","so, sai, sa, sappiamo","ho saputo","sapevo","saprò, saprai"},
    {"Venire","Venir","vengo, vieni, viene, veniamo","sono venuto/a","venivo","verrò, verrai"}
  };
  private static final String[][] VERBS_EN_DAILY = {
    {"To be","Ser / estar","I am, you are, he/she is, they are","was / were","been","will be"},
    {"To pour","Servir / verter","I pour, he/she pours","poured","poured","will pour"},
    {"To shake","Agitar","I shake, he/she shakes","shook","shaken","will shake"},
    {"To garnish","Decorar","I garnish, he/she garnishes","garnished","garnished","will garnish"},
    {"To restock","Reponer stock","I restock, he/she restocks","restocked","restocked","will restock"},
    {"To bring","Traer","I bring, he/she brings","brought","brought","will bring"}
  };
  private static final String[][] VERBS_EN_GENERAL = {
    {"To have","Tener","I have, he/she has","had","had","will have"},
    {"To go","Ir","I go, he/she goes","went","gone","will go"},
    {"To make","Hacer","I make, he/she makes","made","made","will make"},
    {"To take","Tomar","I take, he/she takes","took","taken","will take"},
    {"To recommend","Recomendar","I recommend, he/she recommends","recommended","recommended","will recommend"}
  };
  private static final String[][] VERBS_FR_DAILY = {
    {"Être","Ser / estar","je suis, tu es, il est, nous sommes","j'ai été","j'étais","je serai"},
    {"Avoir","Tener","j'ai, tu as, il a, nous avons","j'ai eu","j'avais","j'aurai"},
    {"Vouloir","Querer","je veux, tu veux, vous voulez","j'ai voulu","je voulais","je voudrai"},
    {"Boire","Beber","je bois, tu bois, nous buvons","j'ai bu","je buvais","je boirai"},
    {"Servir","Servir","je sers, tu sers, nous servons","j'ai servi","je servais","je servirai"}
  };
  private static final String[][] VERBS_FR_GENERAL = {
    {"Aller","Ir","je vais, tu vas, il va, nous allons","je suis allé(e)","j'allais","j'irai"},
    {"Faire","Hacer","je fais, tu fais, il fait","j'ai fait","je faisais","je ferai"},
    {"Prendre","Tomar","je prends, tu prends, il prend","j'ai pris","je prenais","je prendrai"}
  };
  private static final String[][] VERBS_PT_DAILY = {
    {"Ser","Ser","eu sou, você é, nós somos","eu fui","eu era","eu serei"},
    {"Ter","Tener","eu tenho, você tem, nós temos","eu tive","eu tinha","eu terei"},
    {"Querer","Querer","eu quero, você quer","eu quis","eu queria","eu quererei"},
    {"Beber","Beber","eu bebo, você bebe","eu bebi","eu bebia","eu beberei"},
    {"Preparar","Preparar","eu preparo, você prepara","eu preparei","eu preparava","eu prepararei"}
  };
  private static final String[][] VERBS_PT_GENERAL = {
    {"Ir","Ir","eu vou, você vai, nós vamos","eu fui","eu ia","eu irei"},
    {"Fazer","Hacer","eu faço, você faz","eu fiz","eu fazia","eu farei"},
    {"Trazer","Traer","eu trago, você traz","eu trouxe","eu trazia","eu trarei"}
  };
  private static final String[][] VERBS_DE_DAILY = {
    {"Sein","Ser / estar","ich bin, du bist, er ist","ich war","bin gewesen","ich werde sein"},
    {"Haben","Tener","ich habe, du hast, er hat","ich hatte","habe gehabt","ich werde haben"},
    {"Trinken","Beber","ich trinke, du trinkst","ich trank","habe getrunken","werde trinken"},
    {"Möchten","Querer (cortés)","ich möchte, Sie möchten","wollte","habe gewollt","werde möchten"},
    {"Bringen","Traer","ich bringe, du bringst","ich brachte","habe gebracht","werde bringen"}
  };
  private static final String[][] VERBS_DE_GENERAL = {
    {"Helfen","Ayudar","ich helfe, du hilfst","ich half","habe geholfen","werde helfen"},
    {"Gehen","Ir","ich gehe, du gehst","ich ging","bin gegangen","werde gehen"},
    {"Machen","Hacer","ich mache, du machst","ich machte","habe gemacht","werde machen"}
  };
  private static final String[][] VERBS_ID_DAILY = {
    {"Minum","Beber","saya minum","sudah minum","sedang minum","akan minum"},
    {"Bantu","Ayudar","saya bantu","sudah bantu","sedang bantu","akan bantu"},
    {"Ambil","Traer / tomar","saya ambil","sudah ambil","sedang ambil","akan ambil"},
    {"Kerja","Trabajar","saya kerja","sudah kerja","sedang kerja","akan kerja"},
    {"Makan","Comer","saya makan","sudah makan","sedang makan","akan makan"}
  };
  private static final String[][] VERBS_ID_GENERAL = {
    {"Pergi","Ir","saya pergi","sudah pergi","sedang pergi","akan pergi"},
    {"Buat","Hacer","saya buat","sudah buat","sedang buat","akan buat"},
    {"Tahu","Saber","saya tahu","sudah tahu","sedang tahu","akan tahu"}
  };
  private static final String[][] VERBS_TL_DAILY = {
    {"Inom","Beber","umiinom","uminom","umiinom ngayon","iinom"},
    {"Tulong","Ayudar","tumutulong","tumulong","tumutulong","tutulong"},
    {"Kuha","Traer / tomar","kumukuha","kumuha","kumukuha","kukuha"},
    {"Trabaho","Trabajar","nagtatrabaho","nagtrabaho","nagtatrabaho","magtatrabaho"},
    {"Kain","Comer","kumakain","kumain","kumakain","kakain"}
  };
  private static final String[][] VERBS_TL_GENERAL = {
    {"Punta","Ir","pumupunta","pumunta","pumupunta","pupunta"},
    {"Gawa","Hacer","gumagawa","gumawa","gumagawa","gagawa"},
    {"Bili","Comprar","bumibili","bumili","bumibili","bibili"}
  };

  private static final String[][] FALSE_FRIENDS = {
    {"Salire (IT)","Subir (NO salir)","Salir en italiano es 'uscire'."},
    {"Burro (IT)","Mantequilla (NO burro)","Burro animal es 'asino'."},
    {"Embarrassed (EN)","Avergonzado (NO embarazada)","Embarazada es 'pregnant'."},
    {"Actually (EN)","En realidad (NO actualmente)","Actualmente es 'currently'."},
    {"Demander (FR)","Pedir / preguntar (NO demandar)","Demandar legal es 'poursuivre'."},
    {"Exquisito (PT)","Raro / extraño (NO delicioso)","Delicioso en portugués es 'delicioso'."}
  };

  private static final String[][] COCKTAILS_30 = {
    {"Negroni","30ml Gin · 30ml Campari · 30ml Vermouth Rosso","Stir · Old Fashioned con hielo grande","Twist de naranja","Would you care for a classic Negroni?"},
    {"Old Fashioned","60ml Bourbon · 10ml jarabe · 2 dashes Angostura","Stir · Old Fashioned","Piel de naranja y cereza","May I prepare our signature Old Fashioned?"},
    {"Espresso Martini","45ml Vodka · 20ml Licor café · 30ml Espresso · 10ml jarabe","Hard Shake · Copa Martini","3 granos de café","Would you like an Espresso Martini tonight?"},
    {"Margarita Clásica","50ml Tequila · 25ml Cointreau · 25ml lima","Shake · Copa escarchada","Rodaja de lima","Would you prefer your Margarita on the rocks?"},
    {"Aperol Spritz","90ml Prosecco · 60ml Aperol · 30ml soda","Build · Copa vino con hielo","Media rodaja de naranja","An Aperol Spritz is perfect for sunset!"},
    {"Mojito","50ml Ron blanco · 25ml lima · 15ml azúcar · menta · soda","Muddle suave · Highball","Rama de menta y lima","Would you like a fresh mint Mojito?"},
    {"Whiskey Sour","50ml Bourbon · 25ml limón · 15ml jarabe","Dry Shake + Shake · Old Fashioned","Cereza y piel de limón","Classic Whiskey Sour, perfectly balanced!"},
    {"Piña Colada","50ml Ron blanco · 90ml piña · 40ml crema coco","Blend · Copa Hurricane","Triángulo de piña y cereza","Would you care for a tropical Piña Colada?"},
    {"Daiquiri","50ml Ron blanco · 25ml lima · 15ml jarabe","Shake · Copa Coupe","Rueda de lima","Crisp classic Daiquiri, served ice cold!"},
    {"Moscow Mule","50ml Vodka · 15ml lima · 120ml Ginger Beer","Build · Taza de cobre","Gajo de lima y menta","Served ice-cold in a copper mug!"},
    {"Cosmopolitan","40ml Vodka Citron · 15ml Cointreau · 15ml lima · 30ml arándano","Shake · Copa Martini","Twist de naranja","A crisp Cosmopolitan, chilled to perfection!"},
    {"Gin Tonic VIP","50ml Gin Premium · 150ml Tónica fría","Build · Copa balón","Botánicos y cítricos","Hendrick's with cucumber or Tanqueray with lime?"},
    {"Manhattan","50ml Rye Whiskey · 20ml Vermouth Rosso · 2 dashes Angostura","Stir · Copa Coupe","Cereza Marrasquino","Would you enjoy a classic Rye Manhattan?"},
    {"Dry Martini","60ml Gin/Vodka · 10ml Dry Vermouth","Stir · Copa Martini fría","Aceitunas o twist de limón","Gin or Vodka, olives or a lemon twist?"},
    {"Bloody Mary","45ml Vodka · 90ml jugo tomate · 15ml limón · Tabasco/Worcestershire","Roll · Highball","Apio y rodaja de limón","How spicy would you like your Bloody Mary?"},
    {"Caipirinha","50ml Cachaça · media lima · 2 cdas azúcar","Muddle · Old Fashioned","Lima fresca","A refreshing Brazilian Caipirinha!"},
    {"Mai Tai","40ml Ron blanco · 20ml Ron oscuro · 15ml Curaçao · 15ml Orgeat · 25ml lima","Shake · Old Fashioned","Menta y lima","Our island-style Mai Tai with dark rum float!"},
    {"Long Island Iced Tea","15ml Vodka/Gin/Ron/Tequila/Triple Sec · 25ml limón · top Cola","Build · Highball","Gajo de limón","A classic Long Island, strong and refreshing!"},
    {"Paloma","50ml Tequila · 15ml lima · top refresco toronja","Build · Highball con sal","Gajo de toronja","Would you like a crisp Tequila Paloma?"},
    {"French 75","30ml Gin · 15ml limón · 10ml jarabe · top Champagne","Shake + Top · Copa flauta","Twist de limón","Elegant French 75 topped with Champagne!"},
    {"Bellini","100ml Prosecco · 50ml puré durazno blanco","Build suave · Copa flauta","Sin garnish","A classic Venetian Peach Bellini!"},
    {"Mimosa","75ml Champagne/Prosecco · 75ml jugo naranja fresco","Build · Copa flauta","Twist de naranja","Perfect Mimosa to start your morning!"},
    {"Pisco Sour","60ml Pisco · 30ml lima · 20ml jarabe · clara · Angostura","Dry Shake + Shake · Coupe","3 gotas de Angostura","Silky Pisco Sour topped with Angostura!"},
    {"Cuba Libre","50ml Ron dorado · 120ml Cola · 10ml lima","Build · Highball","Gajo de lima","Classic Cuba Libre with fresh lime!"},
    {"Tequila Sunrise","45ml Tequila · 90ml jugo naranja · 15ml granadina","Build · Highball","Naranja y cereza","A vibrant Tequila Sunrise for the deck!"},
    {"Dark 'n' Stormy","60ml Ron oscuro · 100ml Ginger Beer · 10ml lima","Build · Highball","Gajo de lima","Spicy and bold Dark 'n' Stormy!"},
    {"Boulevardier","30ml Bourbon · 30ml Campari · 30ml Vermouth Rosso","Stir · Old Fashioned","Twist de naranja","Like a Negroni, but richer with Bourbon!"},
    {"Amaretto Sour","45ml Amaretto · 25ml limón · 15ml Bourbon · clara","Dry Shake + Shake · Old Fashioned","Cereza y naranja","Rich and velvety Amaretto Sour!"},
    {"Sex on the Beach","40ml Vodka · 20ml licor durazno · 40ml naranja · 40ml arándano","Build · Highball","Rodaja de naranja","Fruity and refreshing Sex on the Beach!"},
    {"Hugo Spritz","90ml Prosecco · 30ml licor flor saúco · soda · menta","Build · Copa vino","Menta y rodaja de lima","Light and floral Hugo Spritz!"}
  };
}

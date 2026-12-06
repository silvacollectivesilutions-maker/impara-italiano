package com.germansilva.italianomaestro;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.*;

/** Dashboard profesional organizado: Selector de Idiomas aparte, Plan de Estudios (8 modulos + personalizado) e IA Libre Multiuso. */
public final class ImparaSuperApp {
  static final int INK = 0xFFFFFFFF;
  static final int STROKE_SUBTLE = 0x26FFFFFF;

  private static final int[][] THEMES = {
    {0xFF0C1524, 0xFF132036, 0xFF1B2E4B, 0xFF4DA8FF, 0xFF94A8C0},
    {0xFF18120F, 0xFF241B16, 0xFF34261E, 0xFFE6A85C, 0xFFC4B0A1},
    {0xFF0C1914, 0xFF13271F, 0xFF1B382D, 0xFF4ADE80, 0xFF9FC4B2},
    {0xFF000000, 0xFF10131A, 0xFF191E29, 0xFF38BDF8, 0xFF94A3B8}
  };
  private static final String[] THEME_NAMES = {"Noche", "Espresso", "Italia", "AMOLED"};

  private static final String CARDS_KEY = "impara_cards_v1";
  private static final String HIST_KEY = "impara_chat_history_v1";
  private static final String XP_KEY = "impara_xp_v1";
  private static final String STREAK_KEY = "impara_streak_v1";
  private static final String LAST_DAY_KEY = "impara_last_day_v1";
  private static final String STYLE_KEY = "impara_sofia_style_v1";
  private static final String LEVEL_KEY = "impara_level_v1";
  private static final String THEME_KEY = "impara_theme_v1";
  private static final String DAILY_DONE_KEY = "impara_daily_done_v1";
  private static final String FREE_CHAT_KEY = "impara_free_ai_chat_v1";
  private static final String FREE_MODE_KEY = "impara_free_ai_mode_v1";
  private static final String ACTIVE_LANG_KEY = "impara_free_ai_lang_v1";
  private static final String PLAN_DONE_PREFIX = "impara_plan_done_v1_";
  private static final String CUSTOM_PLAN_KEY = "impara_custom_plan_v1";

  private static final String[] FREE_MODES = {"Libre", "Cursos", "Barco", "Idiomas"};
  private static final String[] LANG_CODES = {"ES", "IT", "EN", "FR", "PT", "DE"};
  private static final String[] LANG_NAMES = {
    "Español", "Italiano", "Inglés", "Francés", "Portugués", "Alemán"
  };
  private static final String[] LANG_DESCS = {
    "Asistente general libre, cursos y trabajo a bordo",
    "Voz offline de Sofía, verbos, shadowing y conversación",
    "Ideal para cruceros, trabajo internacional y viajes",
    "Hospitalidad, turismo y conversación cotidiana",
    "Comunicación diaria, Brasil/Portugal y viajes",
    "Vocabulario práctico, trabajo y estructura básica"
  };

  private static final String[][] STUDY_MODULES = {
    {"1. Saludos y presentaciones", "Presentarte, saludar con naturalidad y fórmulas de cortesía"},
    {"2. Trabajo a bordo y rutina", "Vocabulario práctico de turnos, tareas, equipo y comunicación diaria"},
    {"3. Números, horas y fechas", "Decir la hora, precios, horarios de guardia y calendarios"},
    {"4. Verbos esenciales y presente", "Armar frases reales con los 20 verbos más usados"},
    {"5. Restaurante, hotel y viajes", "Pedir comida, dar indicaciones y resolver situaciones de viaje"},
    {"6. Pasado y futuro práctico", "Contar qué hiciste hoy y explicar planes o próximos pasos"},
    {"7. Situaciones profesionales", "Resolver problemas, atender personas y hablar con seguridad"},
    {"8. Fluidez, modismos y examen", "Expresiones reales del día a día y evaluación práctica"}
  };

  private static final Handler MAIN_UI = new Handler(Looper.getMainLooper());
  private static final ExecutorService TTS_PREP = Executors.newSingleThreadExecutor();
  private static volatile long lastSpeakMs = 0L;
  private static TextToSpeech multiTts;
  private static boolean multiTtsReady = false;

  private static final Pattern PAREN_PATTERN = Pattern.compile("\\([^()]*\\)");
  private static final Pattern PUNCT_PATTERN = Pattern.compile("[.,;:!?\"'()\\[\\]«»]");
  private static final Pattern SPACE_PATTERN = Pattern.compile("\\s+");
  private static final Pattern EMOJI_PATTERN = Pattern.compile("[\\p{So}\\p{Cn}]");
  private static final String[] SPANISH_WORDS = {
    " que ", " qué ", " cómo ", " como ", " cuál ", " cual ", " quién ", " quien ",
    " por qué ", " porque ", " para ", " pero ", " puedes ", " quieres ", " tienes ",
    " estoy ", " estás ", " estas ", " está ", " esta ", " eres ", " muy ", " más ",
    " también ", " tambien ", " español ", " espanol ", " italiano ", " pregunta ",
    " respuesta ", " significa ", " explicar ", " explique ", " ejemplo ",
    " traducción ", " traduccion ", " escucha ", " repite ", " dime ", " cuéntame ",
    " cuentame ", " buenos días ", " buenos dias ", " buenas tardes ", " buenas noches ",
    " gracias ", " hola ", " hoy ", " aquí ", " aqui ", " allá ", " alla ", " dónde ",
    " donde ", " cuándo ", " cuando ", " cuánto ", " cuanto ", " necesito ", " hablar ",
    " decir ", " hacer ", " saber ", " pronunciar ", " mejor ", " los ", " las ",
    " el ", " del ", " dirías ", " dirias ", " día ", " dia ", " tal ", " tu ", " tus "
  };

  private static final String[][] DAILY_WORDS = {
    {"Magari", "¡Ojalá! / Ya me gustaría", "Magari potessi andare in Italia quest'anno!"},
    {"Allora", "Entonces / Bueno / Pues", "Allora, da dove cominciamo oggi?"},
    {"Comunque", "De todas formas / Sin embargo", "È tardi, ma comunque voglio studiare un po'."},
    {"Appena", "Apenas / En cuanto", "Chiamami appena arrivi a casa."},
    {"Abbastanza", "Bastante / Suficiente", "Parlo abbastanza bene l'italiano."},
    {"Purtroppo", "Lamentablemente / Por desgracia", "Purtroppo oggi piove tutto il giorno."},
    {"Soprattutto", "Sobre todo / Especialmente", "Amo la cucina italiana, soprattutto la pasta."},
    {"Invece", "En cambio / Sin embargo", "Lui preferisce il tè, io invece bevo caffè."},
    {"Davvero", "De verdad / Realmente", "Davvero hai imparato così in fretta?"},
    {"Subito", "Enseguida / Inmediatamente", "Arrivo subito, dammi solo un minuto!"},
    {"Mica", "Para nada / Ni siquiera", "Non è mica difficile come sembra."},
    {"Ormai", "Ya / A estas alturas", "Ormai capisco quasi tutto quello che dici."}
  };

  private static final String[][] VERBS_50 = {
    {"essere", "ser / estar", "io sono, tu sei, lui è, noi siamo", "sono stato/a", "ero, eri, era", "sarò, sarai, sarà"},
    {"avere", "tener / haber", "io ho, tu hai, lui ha, noi abbiamo", "ho avuto", "avevo, avevi, aveva", "avrò, avrai, avrà"},
    {"fare", "hacer", "io faccio, tu fai, lui fa, noi facciamo", "ho fatto", "facevo, facevi, faceva", "farò, farai, farà"},
    {"andare", "ir", "io vado, tu vai, lui va, noi andiamo", "sono andato/a", "andavo, andavi, andava", "andrò, andrai, andrà"},
    {"potere", "poder", "io posso, tu puoi, lui può, noi possiamo", "ho potuto", "potevo, potevi, poteva", "potrò, potrai, potrà"},
    {"volere", "querer", "io voglio, tu vuoi, lui vuole, noi vogliamo", "ho voluto", "volevo, volevi, voleva", "vorrò, vorrai, vorrà"},
    {"dovere", "deber / tener que", "io devo, tu devi, lui deve, noi dobbiamo", "ho dovuto", "dovevo, dovevi, doveva", "dovrò, dovrai, dovrà"},
    {"dire", "decir", "io dico, tu dici, lui dice, noi diciamo", "ho detto", "dicevo, dicevi, diceva", "dirò, dirai, dirà"},
    {"sapere", "saber", "io so, tu sai, lui sa, noi sappiamo", "ho saputo", "sapevo, sapevi, sapeva", "saprò, saprai, saprà"},
    {"vedere", "ver", "io vedo, tu vedi, lui vede, noi vediamo", "ho visto", "vedevo, vedevi, vedeva", "vedrò, vedrai, vedrà"},
    {"venire", "venir", "io vengo, tu vieni, lui viene, noi veniamo", "sono venuto/a", "venivo, venivi, veniva", "verrò, verrai, verrà"},
    {"stare", "estar / quedarse", "io sto, tu stai, lui sta, noi stiamo", "sono stato/a", "stavo, stavi, stava", "starò, starai, starà"},
    {"dare", "dar", "io do, tu dai, lui dà, noi diamo", "ho dato", "davo, davi, dava", "darò, darai, darà"},
    {"prendere", "tomar / coger", "io prendo, tu prendi, lui prende", "ho preso", "prendevo, prendevi", "prenderò, prenderai"},
    {"parlare", "hablar", "io parlo, tu parli, lui parla", "ho parlato", "parlavo, parlavi", "parlerò, parlerai"},
    {"mangiare", "comer", "io mangio, tu mangi, lui mangia", "ho mangiato", "mangiavo, mangiavi", "mangerò, mangerai"},
    {"bere", "beber", "io bevo, tu bevi, lui beve, noi beviamo", "ho bevuto", "bevevo, bevevi", "berrò, berrai, berrà"},
    {"dormire", "dormir", "io dormo, tu dormi, lui dorme", "ho dormito", "dormivo, dormivi", "dormirò, dormirai"},
    {"lavorare", "trabajar", "io lavoro, tu lavori, lui lavora", "ho lavorato", "lavoravo, lavoravi", "lavorerò, lavorerai"},
    {"studiare", "estudiar", "io studio, tu studi, lui studia", "ho studiato", "studiavo, studiavi", "studierò, studierai"},
    {"scrivere", "escribir", "io scrivo, tu scrivi, lui scrive", "ho scritto", "scrivevo, scrivevi", "scriverò, scriverai"},
    {"leggere", "leer", "io leggo, tu leggi, lui legge", "ho letto", "leggevo, leggevi", "leggerò, leggerai"},
    {"capire", "entender", "io capisco, tu capisci, lui capisce", "ho capito", "capivo, capivi", "capirò, capirai"},
    {"sentire", "oír / sentir", "io sento, tu senti, lui sente", "ho sentito", "sentivo, sentivi", "sentirò, sentirai"},
    {"aprire", "abrir", "io apro, tu apri, lui apre", "ho aperto", "aprivo, aprivi", "aprirò, aprirai"},
    {"chiudere", "cerrar", "io chiudo, tu chiudi, lui chiude", "ho chiuso", "chiudevo, chiudevi", "chiuderò, chiuderai"},
    {"partire", "partir / salir", "io parto, tu parti, lui parte", "sono partito/a", "partivo, partivi", "partirò, partirai"},
    {"arrivare", "llegar", "io arrivo, tu arrivi, lui arriva", "sono arrivato/a", "arrivavo, arrivavi", "arriverò, arriverai"},
    {"tornare", "volver", "io torno, tu torni, lui torna", "sono tornato/a", "tornavo, tornavi", "tornerò, tornerai"},
    {"uscire", "salir", "io esco, tu esci, lui esce, noi usciamo", "sono uscito/a", "uscivo, uscivi", "uscirò, uscirai"},
    {"entrare", "entrar", "io entro, tu entri, lui entra", "sono entrato/a", "entravo, entravi", "entrerò, entrerai"},
    {"aspettare", "esperar", "io aspetto, tu aspetti, lui aspetta", "ho aspettato", "aspettavo, aspettavi", "aspetterò, aspetterai"},
    {"cercare", "buscar", "io cerco, tu cerchi, lui cerca", "ho cercato", "cercavo, cercavi", "cercherò, cercherai"},
    {"trovare", "encontrar", "io trovo, tu trovi, lui trova", "ho trovato", "trovavo, trovavi", "troverò, troverai"},
    {"comprare", "comprar", "io compro, tu compri, lui compra", "ho comprato", "compravo, compravi", "comprerò, comprerai"},
    {"pagare", "pagar", "io pago, tu paghi, lui paga", "ho pagato", "pagavo, pagavi", "pagherò, pagherai"},
    {"cucinare", "cocinar", "io cucino, tu cucini, lui cucina", "ho cucinato", "cucinavo, cucinavi", "cucinerò, cucinerai"},
    {"giocare", "jugar", "io gioco, tu giochi, lui gioca", "ho giocato", "giocavo, giocavi", "giocherò, giocherai"},
    {"guardare", "mirar / ver", "io guardo, tu guardi, lui guarda", "ho guardato", "guardavo, guardavi", "guarderò, guarderai"},
    {"ascoltare", "escuchar", "io ascolto, tu ascolti, lui ascolta", "ho ascoltato", "ascoltavo, ascoltavi", "ascolterò, ascolterai"},
    {"chiedere", "preguntar / pedir", "io chiedo, tu chiedi, lui chiede", "ho chiesto", "chiedevo, chiedevi", "chiederò, chiederai"},
    {"rispondere", "responder", "io rispondo, tu rispondi, lui risponde", "ho risposto", "rispondevo, rispondevi", "risponderò, risponderai"},
    {"conoscere", "conocer", "io conosco, tu conosci, lui conosce", "ho conosciuto", "conoscevo, conoscevi", "conoscerò, conoscerai"},
    {"ricordare", "recordar", "io ricordo, tu ricordi, lui ricorda", "ho ricordato", "ricordavo, ricordavi", "ricorderò, ricorderai"},
    {"dimenticare", "olvidar", "io dimentico, tu dimentichi, lui dimentica", "ho dimenticato", "dimenticavo, dimenticavi", "dimenticherò, dimenticherai"},
    {"iniziare", "empezar", "io inizio, tu inizi, lui inizia", "ho iniziato", "iniziavo, iniziavi", "inizierò, inizierai"},
    {"finire", "terminar", "io finisco, tu finisci, lui finisce", "ho finito", "finivo, finivi", "finirò, finirai"},
    {"aiutare", "ayudar", "io aiuto, tu aiuti, lui aiuta", "ho aiutato", "aiutavo, aiutavi", "aiuterò, aiuterai"},
    {"amare", "amar", "io amo, tu ami, lui ama", "ho amato", "amavo, amavi", "amerò, amerai"},
    {"vivere", "vivir", "io vivo, tu vivi, lui vive", "ho vissuto", "vivevo, vivevi", "vivrò, vivrai"}
  };

  private static final String[][] FALSE_FRIENDS = {
    {"Burro", "Mantequilla", "NO es el animal (asino)", "Metto il burro sul pane caldo."},
    {"Salire", "Subir", "NO es salir (uscire)", "Saliamo al terzo piano a piedi."},
    {"Caldo", "Caliente / Calor", "NO es sopa (brodo)", "Oggi fa molto caldo a Roma!"},
    {"Subito", "Enseguida / Ya", "NO es repentino (improvviso)", "Torno subito, aspettami qui."},
    {"Camera", "Habitación", "NO es cámara (macchina fotografica)", "Ho prenotato una camera doppia."},
    {"Largo", "Ancho", "NO es largo (lungo)", "Questa strada è molto larga."},
    {"Guardare", "Mirar", "NO es guardar (conservare)", "Guarda che bel tramonto!"},
    {"Aceto", "Vinagre", "NO es aceite (olio)", "Condisco l'insalata con olio e aceto."},
    {"Officina", "Taller mecánico", "NO es oficina (ufficio)", "La mia auto è in officina."},
    {"Parenti", "Familiares", "NO solo padres (genitori)", "A Natale vedo tutti i miei parenti."},
    {"Topo", "Ratón", "NO es topo animal (talpa)", "C'è un piccolo topo in giardino."},
    {"Imbarazzata", "Avergonzada", "NO es embarazada (incinta)", "Ero un po' imbarazzata davanti a tutti."}
  };

  private static int[] palette(MainActivity a) {
    int idx = (a != null && a.prefs != null) ? a.prefs.getInt(THEME_KEY, 0) : 0;
    if (idx < 0 || idx >= THEMES.length) idx = 0;
    return THEMES[idx];
  }

  static int bgSurface(MainActivity a) { return palette(a)[0]; }
  static int bgCard(MainActivity a) { return palette(a)[1]; }
  static int bgBadge(MainActivity a) { return palette(a)[2]; }
  static int accent(MainActivity a) { return palette(a)[3]; }
  static int muted(MainActivity a) { return palette(a)[4]; }

  private static int getActiveLang(MainActivity a) {
    int idx = (a != null && a.prefs != null) ? a.prefs.getInt(ACTIVE_LANG_KEY, 1) : 1;
    if (idx < 0 || idx >= LANG_CODES.length) idx = 1;
    return idx;
  }

  private static void setActiveLang(MainActivity a, int idx) {
    if (a == null || a.prefs == null) return;
    int safe = Math.max(0, Math.min(idx, LANG_CODES.length - 1));
    a.prefs.edit().putInt(ACTIVE_LANG_KEY, safe).apply();
    refreshLangFabBadge(a);
  }

  private static void refreshLangFabBadge(MainActivity a) {
    try {
      if (a == null) return;
      View contentView = a.findViewById(android.R.id.content);
      if (contentView == null) return;
      View tv = contentView.findViewWithTag("impara_lang_pill_tv");
      if (tv instanceof TextView) {
        ((TextView) tv).setText(LANG_CODES[getActiveLang(a)]);
      }
    } catch (Throwable ignored) {}
  }

  /** Barra flotante organizada: [✦ IA Libre] [🌐 IT] [Plan / Estudio] sin tapar microfono ni enviar. */
  public static void attachStudioFab(MainActivity a) {
    try {
      if (a == null) return;
      View contentView = a.findViewById(android.R.id.content);
      if (!(contentView instanceof FrameLayout)) return;
      FrameLayout content = (FrameLayout) contentView;
      View existing = content.findViewWithTag("impara_studio_fab");
      if (existing != null) {
        existing.setVisibility(a.page == 1 ? View.VISIBLE : View.GONE);
        refreshLangFabBadge(a);
        return;
      }

      LinearLayout bar = new LinearLayout(a);
      bar.setTag("impara_studio_fab");
      bar.setOrientation(LinearLayout.HORIZONTAL);
      bar.setGravity(Gravity.CENTER_VERTICAL);

      // 1. Boton IA Libre
      LinearLayout freeBtn = new LinearLayout(a);
      freeBtn.setOrientation(LinearLayout.HORIZONTAL);
      freeBtn.setGravity(Gravity.CENTER_VERTICAL);
      freeBtn.setPadding(a.dp(11), a.dp(7), a.dp(12), a.dp(7));
      freeBtn.setBackground(roundBg(a, accent(a), 0, 999));
      freeBtn.setElevation(a.dp(6));
      freeBtn.setClickable(true);
      freeBtn.setFocusable(true);
      freeBtn.setOnClickListener(v -> openFreeAiHub(a));

      TextView fLbl = new TextView(a);
      fLbl.setText("✦ IA Libre");
      fLbl.setTextColor(0xFF0A1422);
      fLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
      fLbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      freeBtn.addView(fLbl);

      LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(-2, -2);
      fLp.setMarginEnd(a.dp(6));
      bar.addView(freeBtn, fLp);

      // 2. Boton Selector de Idiomas aparte
      LinearLayout langBtn = new LinearLayout(a);
      langBtn.setOrientation(LinearLayout.HORIZONTAL);
      langBtn.setGravity(Gravity.CENTER_VERTICAL);
      langBtn.setPadding(a.dp(10), a.dp(7), a.dp(10), a.dp(7));
      langBtn.setBackground(roundBg(a, 0xE8132640, STROKE_SUBTLE, 999));
      langBtn.setElevation(a.dp(6));
      langBtn.setClickable(true);
      langBtn.setFocusable(true);
      langBtn.setOnClickListener(v -> openLanguageSelector(a, null));

      TextView gIcon = new TextView(a);
      gIcon.setText("🌐 ");
      gIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
      langBtn.addView(gIcon);

      TextView lLbl = new TextView(a);
      lLbl.setTag("impara_lang_pill_tv");
      lLbl.setText(LANG_CODES[getActiveLang(a)]);
      lLbl.setTextColor(INK);
      lLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
      lLbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      langBtn.addView(lLbl);

      LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(-2, -2);
      lLp.setMarginEnd(a.dp(6));
      bar.addView(langBtn, lLp);

      // 3. Boton Plan y Estudio
      LinearLayout fab = new LinearLayout(a);
      fab.setOrientation(LinearLayout.HORIZONTAL);
      fab.setGravity(Gravity.CENTER_VERTICAL);
      fab.setPadding(a.dp(11), a.dp(7), a.dp(12), a.dp(7));
      fab.setBackground(roundBg(a, 0xE8132640, accent(a), 999));
      fab.setElevation(a.dp(6));
      fab.setClickable(true);
      fab.setFocusable(true);
      fab.setOnClickListener(v -> openHub(a, ""));

      TextView label = new TextView(a);
      label.setText("Plan · Estudio");
      label.setTextColor(INK);
      label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
      label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      fab.addView(label);

      bar.addView(fab, new LinearLayout.LayoutParams(-2, -2));

      FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
      lp.setMargins(0, 0, a.dp(10), a.dp(158));
      content.addView(bar, lp);
    } catch (Throwable ignored) {}
  }

  /** Apartado dedicado e independiente para seleccionar idioma de trabajo y estudio. */
  public static void openLanguageSelector(MainActivity a, Runnable onSelected) {
    safeRun(a, () -> {
      int cur = getActiveLang(a);
      ScrollView scroll = new ScrollView(a);
      scroll.setVerticalScrollBarEnabled(false);
      LinearLayout root = dialogHeader(a, "SELECTOR DE IDIOMAS", "Elige tu idioma activo");

      TextView note = new TextView(a);
      note.setText("Este idioma se aplicará en tu Plan de Estudios, en Sofía IA Libre y en la reproducción de voz.");
      note.setTextColor(muted(a));
      note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
      note.setPadding(0, 0, 0, a.dp(10));
      root.addView(note);

      final AlertDialog[] holder = new AlertDialog[1];
      for (int i = 0; i < LANG_CODES.length; i++) {
        final int idx = i;
        boolean selected = (i == cur);
        String title = LANG_NAMES[i] + (selected ? "  ✓ Activo" : "");
        View row = buildOptionRow(a, LANG_CODES[i], title, LANG_DESCS[i], () -> {
          setActiveLang(a, idx);
          if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss();
          a.toast("Idioma activo: " + LANG_NAMES[idx]);
          if (onSelected != null) onSelected.run();
        });
        if (selected) {
          row.setBackground(roundBg(a, bgBadge(a), accent(a), 14));
        }
        root.addView(row, rowGap(a, 7));
      }

      scroll.addView(root);
      AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
      holder[0] = d;
      styleDialogWindow(a, d, scroll);
    });
  }

  private static Locale localeForLang(int langIdx) {
    switch (langIdx) {
      case 1: return Locale.ITALIAN;
      case 2: return Locale.US;
      case 3: return Locale.FRENCH;
      case 4: return new Locale("pt", "BR");
      case 5: return Locale.GERMAN;
      default: return new Locale("es", "ES");
    }
  }

  public static void speakInLanguage(MainActivity a, String text, int langIdx) {
    try {
      if (a == null || TextUtils.isEmpty(text)) return;
      String clean = EMOJI_PATTERN.matcher(text).replaceAll("").trim();
      if (clean.isEmpty()) return;
      if (langIdx == 1) {
        a.speak(clean, 0, 0.95f);
        return;
      }
      final Locale loc = localeForLang(langIdx);
      if (multiTts == null) {
        multiTts = new TextToSpeech(a.getApplicationContext(), status -> {
          multiTtsReady = (status == TextToSpeech.SUCCESS);
          if (multiTtsReady) {
            try {
              multiTts.setLanguage(loc);
              multiTts.setSpeechRate(0.95f);
              multiTts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "impara-free-" + System.currentTimeMillis());
            } catch (Throwable ignored) {}
          } else {
            MAIN_UI.post(() -> a.toast("Voz del sistema no disponible para " + LANG_NAMES[langIdx]));
          }
        });
      } else if (multiTtsReady) {
        multiTts.stop();
        multiTts.setLanguage(loc);
        multiTts.setSpeechRate(0.95f);
        multiTts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "impara-free-" + System.currentTimeMillis());
      }
    } catch (Throwable ignored) {}
  }

  private static String buildFreeSystemPrompt(int modeIdx, int langIdx, String level) {
    String langName = LANG_NAMES[Math.max(0, Math.min(langIdx, LANG_NAMES.length - 1))];
    String base = "Eres Sofía, una asistente de inteligencia artificial general, avanzada, versátil y completamente libre. "
      + "NO te limites a ser profesora de italiano: obedece directamente cualquier instrucción o tarea que te pida el usuario "
      + "(cursos completos, planes de estudio, trabajo a bordo de barcos, redacción, traducciones, resúmenes, cálculos, programación o cualquier idioma). "
      + "Sé clara, práctica, ordenada y completa. Nivel del usuario: " + level + ". ";
    String modeSpec;
    switch (modeIdx) {
      case 1:
        modeSpec = "MODO CURSOS Y PLAN DE ESTUDIOS: Entrega lecciones estructuradas paso a paso con objetivo, "
          + "explicación clara en español, vocabulario/ejemplos reales y ejercicios prácticos. ";
        break;
      case 2:
        modeSpec = "MODO BARCO Y TRABAJO: El usuario está trabajando a bordo de un barco. Ayúdale de forma directa y práctica "
          + "con tareas operativas, mensajes profesionales, traducciones marítimas/técnicas, listas de verificación y soluciones rápidas. ";
        break;
      case 3:
        modeSpec = "MODO IDIOMAS: Enseña, traduce o practica " + langName + " con explicaciones claras en español, "
          + "pronunciación aproximada y ejemplos útiles de la vida real. ";
        break;
      default:
        modeSpec = "MODO LIBRE TOTAL: Actúa como una IA asistente normal y responde exactamente lo que el usuario pida. ";
        break;
    }
    String langRule = (langIdx == 0)
      ? "Responde en español claro (salvo que el usuario pida otro idioma)."
      : "Idioma activo seleccionado: " + langName + ". Usa " + langName + " en los ejemplos/práctica con explicaciones claras en español.";
    return base + modeSpec + langRule;
  }

  public static void openFreeAiHub(MainActivity a) {
    openFreeAiHub(a, null, -1);
  }

  public static void openFreeAiHub(MainActivity a, String autoPrompt, int forcedMode) {
    Runnable launch = () -> safeRun(a, () -> openFreeAiInternal(a, autoPrompt, forcedMode));
    if (a != null && a.root != null) a.root.post(launch);
    else launch.run();
  }

  private static void openFreeAiInternal(MainActivity a, String autoPrompt, int forcedMode) {
    final int[] modeIdx = {
      forcedMode >= 0 ? forcedMode : (a.prefs != null ? a.prefs.getInt(FREE_MODE_KEY, 0) : 0)
    };
    if (modeIdx[0] < 0 || modeIdx[0] >= FREE_MODES.length) modeIdx[0] = 0;

    LinearLayout outer = new LinearLayout(a);
    outer.setOrientation(LinearLayout.VERTICAL);

    // Cabecera con boton rapido de idioma aparte
    LinearLayout topRow = new LinearLayout(a);
    topRow.setOrientation(LinearLayout.HORIZONTAL);
    topRow.setGravity(Gravity.CENTER_VERTICAL);

    LinearLayout titleCol = dialogHeader(a, "SOFÍA IA · GEMMA LOCAL OFFLINE", "Asistente Libre Multiuso");
    topRow.addView(titleCol, new LinearLayout.LayoutParams(0, -2, 1f));

    final TextView langChip = chipBtn(a, "🌐 " + LANG_CODES[getActiveLang(a)], false, () -> {});
    topRow.addView(langChip, new LinearLayout.LayoutParams(-2, -2));
    outer.addView(topRow);

    langChip.setOnClickListener(v -> openLanguageSelector(a, () -> {
      langChip.setText("🌐 " + LANG_CODES[getActiveLang(a)]);
    }));

    // Barra de modos (Libre / Cursos / Barco / Idiomas)
    LinearLayout modeBar = new LinearLayout(a);
    modeBar.setOrientation(LinearLayout.HORIZONTAL);
    final TextView[] modeBtns = new TextView[FREE_MODES.length];
    Runnable refreshModes = () -> {
      for (int i = 0; i < FREE_MODES.length; i++) {
        boolean on = (i == modeIdx[0]);
        modeBtns[i].setTextColor(on ? 0xFF0A1422 : muted(a));
        modeBtns[i].setBackground(roundBg(a, on ? accent(a) : bgCard(a), on ? 0 : STROKE_SUBTLE, 10));
      }
    };
    for (int i = 0; i < FREE_MODES.length; i++) {
      final int idx = i;
      TextView b = new TextView(a);
      b.setText(FREE_MODES[i]);
      b.setGravity(Gravity.CENTER);
      b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
      b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      b.setPadding(a.dp(4), a.dp(6), a.dp(4), a.dp(6));
      b.setOnClickListener(v -> {
        modeIdx[0] = idx;
        if (a.prefs != null) a.prefs.edit().putInt(FREE_MODE_KEY, idx).apply();
        refreshModes.run();
      });
      modeBtns[i] = b;
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
      if (i < FREE_MODES.length - 1) lp.setMarginEnd(a.dp(4));
      modeBar.addView(b, lp);
    }
    refreshModes.run();
    outer.addView(modeBar, rowGap(a, 8));

    // Zona de conversación persistente
    final ScrollView chatScroll = new ScrollView(a);
    chatScroll.setVerticalScrollBarEnabled(true);
    final LinearLayout chatList = new LinearLayout(a);
    chatList.setOrientation(LinearLayout.VERTICAL);
    chatList.setPadding(a.dp(2), a.dp(2), a.dp(2), a.dp(6));
    chatScroll.addView(chatList);
    outer.addView(chatScroll, new LinearLayout.LayoutParams(-1, a.dp(310)));

    final JSONArray[] historyRef = { loadFreeHistory(a) };

    final Runnable[] renderChat = new Runnable[1];
    renderChat[0] = () -> {
      chatList.removeAllViews();
      if (historyRef[0].length() == 0) {
        TextView empty = new TextView(a);
        empty.setText("Sofía está lista en Modo Libre (100% offline).\n\nPuedes pedirle:\n• \"Hazme un curso paso a paso de...\"\n• \"Ayúdame con una tarea o mensaje del barco\"\n• \"Traduce y explícame en " + LANG_NAMES[getActiveLang(a)] + "\"\n• O inicia cualquier módulo desde Plan · Estudio.");
        empty.setTextColor(muted(a));
        empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        empty.setLineSpacing(a.dp(3), 1f);
        empty.setPadding(a.dp(10), a.dp(10), a.dp(10), a.dp(10));
        empty.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 14));
        chatList.addView(empty, rowGap(a, 6));
      } else {
        for (int i = 0; i < historyRef[0].length(); i++) {
          JSONObject m = historyRef[0].optJSONObject(i);
          if (m == null) continue;
          boolean isUser = "user".equals(m.optString("r"));
          String msgText = m.optString("t", "");
          int msgLang = m.optInt("l", getActiveLang(a));

          LinearLayout card = new LinearLayout(a);
          card.setOrientation(LinearLayout.VERTICAL);
          card.setPadding(a.dp(10), a.dp(8), a.dp(10), a.dp(8));
          card.setBackground(roundBg(a, isUser ? bgBadge(a) : bgCard(a), isUser ? accent(a) : STROKE_SUBTLE, 14));

          TextView who = new TextView(a);
          who.setText(isUser ? "TÚ" : "SOFÍA · " + LANG_CODES[Math.max(0, Math.min(msgLang, LANG_CODES.length - 1))]);
          who.setTextColor(accent(a));
          who.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
          who.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
          card.addView(who);

          TextView body = new TextView(a);
          body.setText(msgText);
          body.setTextColor(INK);
          body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
          body.setLineSpacing(a.dp(2), 1f);
          body.setTextIsSelectable(true);
          body.setPadding(0, a.dp(3), 0, isUser ? 0 : a.dp(6));
          card.addView(body);

          if (!isUser) {
            LinearLayout act = new LinearLayout(a);
            act.setOrientation(LinearLayout.HORIZONTAL);
            act.setGravity(Gravity.END);

            TextView bHear = chipBtn(a, "▶ Oír", false, () -> speakInLanguage(a, msgText, msgLang));
            LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(-2, -2);
            l1.setMarginEnd(a.dp(6));
            act.addView(bHear, l1);

            TextView bCopy = chipBtn(a, "⧉ Copiar", false, () -> {
              ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
              if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Sofía IA", msgText));
                a.toast("Copiado");
              }
            });
            act.addView(bCopy, new LinearLayout.LayoutParams(-2, -2));
            card.addView(act);
          }

          LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-1, -2);
          cLp.setMargins(isUser ? a.dp(22) : 0, 0, isUser ? 0 : a.dp(10), a.dp(7));
          chatList.addView(card, cLp);
        }
      }
      chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
    };
    renderChat[0].run();

    final TextView statusTv = new TextView(a);
    statusTv.setTextColor(accent(a));
    statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
    statusTv.setPadding(0, a.dp(4), 0, a.dp(4));
    statusTv.setVisibility(View.GONE);
    outer.addView(statusTv);

    LinearLayout inputRow = new LinearLayout(a);
    inputRow.setOrientation(LinearLayout.HORIZONTAL);
    inputRow.setGravity(Gravity.CENTER_VERTICAL);
    inputRow.setPadding(0, a.dp(4), 0, 0);

    final EditText input = styledInput(a, "Pídele lo que quieras a Sofía...", "");
    input.setMaxLines(4);
    LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(0, -2, 1f);
    iLp.setMarginEnd(a.dp(6));
    inputRow.addView(input, iLp);

    final TextView sendBtn = chipBtn(a, "Enviar", true, () -> {});
    sendBtn.setPadding(a.dp(13), a.dp(11), a.dp(13), a.dp(11));
    inputRow.addView(sendBtn, new LinearLayout.LayoutParams(-2, -2));
    outer.addView(inputRow);

    final Runnable[] sendAction = new Runnable[1];
    sendAction[0] = () -> {
      final String prompt = input.getText().toString().trim();
      if (prompt.isEmpty()) {
        a.toast("Escribe tu petición");
        return;
      }
      if (a.busy || a.attachmentBusy) {
        a.toast("Sofía está terminando una tarea");
        return;
      }
      if (!a.engineReady()) {
        a.requireModel(() -> sendAction[0].run());
        return;
      }

      input.setText("");
      final int curMode = modeIdx[0];
      final int curLang = getActiveLang(a);
      final String curLevel = a.prefs != null ? a.prefs.getString(LEVEL_KEY, "A2") : "A2";
      appendFreeMessage(a, historyRef[0], "user", prompt, curLang);
      renderChat[0].run();

      statusTv.setText("Sofía está respondiendo (Gemma local)...");
      statusTv.setVisibility(View.VISIBLE);
      sendBtn.setEnabled(false);
      sendBtn.setAlpha(0.5f);

      SofiaHub.init(a);
      a.busy = true;
      a.thinking = true;
      a.syncAvatar();

      final String sys = buildFreeSystemPrompt(curMode, curLang, curLevel);
      final String contextTranscript = buildFreeTranscript(historyRef[0]);

      new Thread(() -> {
        String reply = null;
        String err = null;
        try {
          reply = SofiaHub.generate(a, new ChatRequest(sys, Collections.emptyList(), contextTranscript), (t, done) -> {}, 2048).get();
        } catch (Throwable e) {
          err = String.valueOf(e.getMessage());
        } finally {
          final String finalReply = reply;
          final String finalErr = err;
          a.runOnUiThread(() -> {
            a.busy = false;
            a.thinking = false;
            if (!a.isDestroyed()) a.syncAvatar();
            statusTv.setVisibility(View.GONE);
            sendBtn.setEnabled(true);
            sendBtn.setAlpha(1f);
            if (!TextUtils.isEmpty(finalReply)) {
              appendFreeMessage(a, historyRef[0], "ai", finalReply.trim(), curLang);
              recordActivity(a, 10);
              renderChat[0].run();
            } else {
              a.toast("No se pudo responder: " + (finalErr != null ? finalErr : "error"));
            }
          });
        }
      }, "SofiaFreeAI").start();
    };
    sendBtn.setOnClickListener(v -> sendAction[0].run());

    AlertDialog dialog = new AlertDialog.Builder(a)
      .setNeutralButton("Limpiar chat", (d, w) -> {
        historyRef[0] = new JSONArray();
        if (a.prefs != null) a.prefs.edit().putString(FREE_CHAT_KEY, "[]").apply();
        a.toast("Chat libre limpiado");
        openFreeAiHub(a);
      })
      .setNegativeButton("Cerrar", null)
      .create();

    styleDialogWindow(a, dialog, outer);
    if (dialog.getWindow() != null) {
      dialog.getWindow().clearFlags(
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
          | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
      dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    }

    if (!TextUtils.isEmpty(autoPrompt)) {
      input.setText(autoPrompt);
      MAIN_UI.postDelayed(() -> sendAction[0].run(), 150L);
    }
  }

  private static JSONArray loadFreeHistory(MainActivity a) {
    try {
      if (a != null && a.prefs != null) {
        return new JSONArray(a.prefs.getString(FREE_CHAT_KEY, "[]"));
      }
    } catch (Throwable ignored) {}
    return new JSONArray();
  }

  private static void appendFreeMessage(MainActivity a, JSONArray arr, String role, String text, int lang) {
    try {
      JSONObject o = new JSONObject();
      o.put("r", role);
      o.put("t", text);
      o.put("l", lang);
      arr.put(o);
      while (arr.length() > 30) arr.remove(0);
      if (a != null && a.prefs != null) {
        a.prefs.edit().putString(FREE_CHAT_KEY, arr.toString()).apply();
      }
    } catch (Throwable ignored) {}
  }

  private static String buildFreeTranscript(JSONArray arr) {
    StringBuilder sb = new StringBuilder();
    int start = Math.max(0, arr.length() - 8);
    for (int i = start; i < arr.length(); i++) {
      JSONObject m = arr.optJSONObject(i);
      if (m == null) continue;
      sb.append("user".equals(m.optString("r")) ? "Usuario: " : "Sofía: ")
        .append(m.optString("t", ""))
        .append("\n\n");
    }
    sb.append("Sofía:");
    return sb.toString();
  }

  private static Set<String> getCompletedModules(MainActivity a, int langIdx) {
    Set<String> set = new HashSet<>();
    if (a == null || a.prefs == null) return set;
    String raw = a.prefs.getString(PLAN_DONE_PREFIX + LANG_CODES[langIdx], "");
    if (!raw.isEmpty()) {
      for (String p : raw.split(",")) {
        if (!p.trim().isEmpty()) set.add(p.trim());
      }
    }
    return set;
  }

  private static void toggleModuleDone(MainActivity a, int langIdx, int modIdx) {
    if (a == null || a.prefs == null) return;
    Set<String> set = getCompletedModules(a, langIdx);
    String key = String.valueOf(modIdx);
    if (set.contains(key)) {
      set.remove(key);
      a.toast("Módulo desmarcado");
    } else {
      set.add(key);
      recordActivity(a, 25);
      a.toast("¡Módulo completado! +25 XP");
    }
    StringBuilder sb = new StringBuilder();
    for (String s : set) {
      if (sb.length() > 0) sb.append(",");
      sb.append(s);
    }
    a.prefs.edit().putString(PLAN_DONE_PREFIX + LANG_CODES[langIdx], sb.toString()).apply();
  }

  private static void openModuleDetail(MainActivity a, int langIdx, int modIdx, String level, Runnable onRefresh) {
    final String[] mod = STUDY_MODULES[modIdx];
    final String langName = LANG_NAMES[langIdx];
    final boolean done = getCompletedModules(a, langIdx).contains(String.valueOf(modIdx));

    LinearLayout root = dialogHeader(a, "PLAN DE ESTUDIOS · " + langName.toUpperCase(Locale.ROOT) + " (" + level + ")", mod[0]);
    TextView desc = new TextView(a);
    desc.setText(mod[1]);
    desc.setTextColor(muted(a));
    desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
    desc.setPadding(0, 0, 0, a.dp(10));
    root.addView(desc);

    final AlertDialog[] holder = new AlertDialog[1];
    Runnable dismiss = () -> { if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss(); };

    root.addView(buildOptionRow(a, "▶", "Tomar clase con Sofía IA",
      "Lección completa paso a paso con ejemplos en " + langName, () -> {
        dismiss.run();
        String p = "Dame una clase completa y clara del módulo '" + mod[0] + "' (" + mod[1] + ") en "
          + langName + " para nivel " + level + ". Incluye explicación en español, 6 frases prácticas con pronunciación y un resumen.";
        openFreeAiHub(a, p, 1);
      }), rowGap(a, 7));

    root.addView(buildOptionRow(a, "✎", "Hacer 5 ejercicios prácticos",
      "Practica lo aprendido con corrección de Sofía", () -> {
        dismiss.run();
        String p = "Prepara 5 ejercicios prácticos sobre '" + mod[0] + "' en " + langName
          + " (nivel " + level + "). Dame primero los ejercicios para que yo responda y luego corrígeme.";
        openFreeAiHub(a, p, 1);
      }), rowGap(a, 7));

    root.addView(buildOptionRow(a, done ? "✓" : "○",
      done ? "Marcar como pendiente" : "Marcar módulo completado (+25 XP)",
      "Actualiza tu barra de progreso del plan", () -> {
        toggleModuleDone(a, langIdx, modIdx);
        dismiss.run();
        if (onRefresh != null) onRefresh.run();
      }), rowGap(a, 0));

    AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = d;
    styleDialogWindow(a, d, root);
  }

  private static void openCustomPlanCreator(MainActivity a, Runnable dismissHub) {
    LinearLayout box = dialogHeader(a, "PLAN PERSONALIZADO OFFLINE", "Crear tu propio curso");
    TextView info = new TextView(a);
    info.setText("Escribe cualquier tema (ej: Inglés para trabajar en crucero, Italiano desde cero, Cocina, Mecánica naval, Excel...) y Sofía creará tu plan paso a paso.");
    info.setTextColor(muted(a));
    info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
    info.setPadding(0, 0, 0, a.dp(8));
    box.addView(info);

    String savedTopic = a.prefs != null ? a.prefs.getString(CUSTOM_PLAN_KEY, "") : "";
    EditText input = styledInput(a, "Tema de tu plan de estudios...", savedTopic);
    box.addView(input);

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Generar plan con Sofía", (x, y) -> {
        String topic = input.getText().toString().trim();
        if (topic.isEmpty()) {
          a.toast("Escribe un tema primero");
          return;
        }
        if (a.prefs != null) a.prefs.edit().putString(CUSTOM_PLAN_KEY, topic).apply();
        if (dismissHub != null) dismissHub.run();
        String langName = LANG_NAMES[getActiveLang(a)];
        String lvl = a.prefs != null ? a.prefs.getString(LEVEL_KEY, "A2") : "A2";
        String p = "Créame un plan de estudios estructurado de 6 módulos sobre: '" + topic
          + "' (idioma activo: " + langName + ", nivel: " + lvl
          + "). Empieza explicándome el temario completo y dame de una vez la Lección 1 con ejemplos prácticos.";
        openFreeAiHub(a, p, 1);
      })
      .setNegativeButton("Cancelar", null)
      .create();
    styleDialogWindow(a, d, box);
  }

  static boolean isSpanishLine(String line) {
    if (TextUtils.isEmpty(line)) return false;
    String t = line.trim();
    String noPunct = PUNCT_PATTERN.matcher(t.toLowerCase(Locale.ROOT)).replaceAll(" ");
    String low = " " + SPACE_PATTERN.matcher(noPunct).replaceAll(" ") + " ";

    if (t.contains("¿") || t.contains("¡") || t.contains("ñ") || t.contains("Ñ")
      || t.contains("á") || t.contains("Á") || t.contains("í") || t.contains("Í")
      || t.contains("ú") || t.contains("Ú")) {
      return true;
    }
    if (low.startsWith(" tu turno ") || low.startsWith(" traduccion ")
      || low.startsWith(" traducción ") || low.startsWith(" en espanol ")
      || low.startsWith(" en español ") || low.startsWith(" significado ")
      || low.startsWith(" explicacion ") || low.startsWith(" explicación ")) {
      return true;
    }
    int hits = 0;
    for (String w : SPANISH_WORDS) {
      if (low.contains(w)) {
        hits++;
        if (hits >= 2) return true;
      }
    }
    return false;
  }

  static String extractItalianOnly(String raw) {
    if (TextUtils.isEmpty(raw)) return "";
    String[] lines = raw.split("\\r?\\n");
    StringBuilder out = new StringBuilder();
    for (String line : lines) {
      String clean = line.trim();
      if (clean.isEmpty()) continue;

      Matcher m = PAREN_PATTERN.matcher(clean);
      StringBuffer sb = new StringBuffer();
      while (m.find()) {
        String grp = m.group();
        if (isSpanishLine(grp)) {
          m.appendReplacement(sb, "");
        } else {
          m.appendReplacement(sb, Matcher.quoteReplacement(grp));
        }
      }
      m.appendTail(sb);
      clean = EMOJI_PATTERN.matcher(sb.toString()).replaceAll("").trim();
      if (clean.isEmpty()) continue;

      if (!isSpanishLine(clean)) {
        if (out.length() > 0) out.append(". ");
        out.append(clean);
      }
    }
    return out.toString().trim();
  }

  public static void speakItalianOnly(MainActivity a, String raw, float rate) {
    try {
      if (a == null || TextUtils.isEmpty(raw)) return;
      long now = System.currentTimeMillis();
      if (now - lastSpeakMs < 650L) return;
      lastSpeakMs = now;

      TTS_PREP.execute(() -> {
        try {
          final String it = extractItalianOnly(raw);
          MAIN_UI.postDelayed(() -> {
            try {
              if (TextUtils.isEmpty(it)) {
                a.toast("Solo texto en español (Sofía solo pronuncia italiano)");
                return;
              }
              a.speak(it, 0, rate);
            } catch (Throwable ignored) {}
          }, 25L);
        } catch (Throwable ignored) {}
      });
    } catch (Throwable ignored) {}
  }

  public static void startShadowingCycle(MainActivity a, String phrase) {
    try {
      long now = System.currentTimeMillis();
      if (now - lastSpeakMs < 650L) return;
      lastSpeakMs = now;

      TTS_PREP.execute(() -> {
        try {
          final String it = extractItalianOnly(phrase);
          MAIN_UI.post(() -> {
            try {
              if (TextUtils.isEmpty(it)) {
                a.toast("No hay frase en italiano para practicar");
                return;
              }
              recordActivity(a, 10);
              a.toast("1/2 Normal — Escucha y repite...");
              a.speak(it, 0, 1.0f);
              long pauseMs = Math.max(3600L, Math.min(8500L, it.length() * 110L));
              MAIN_UI.postDelayed(() -> {
                try {
                  a.toast("2/2 Lento (0.75x) — Repite con Sofía");
                  a.speak(it, 0, 0.75f);
                } catch (Throwable ignored) {}
              }, pauseMs);
            } catch (Throwable ignored) {}
          });
        } catch (Throwable ignored) {}
      });
    } catch (Throwable ignored) {}
  }

  private static LinearLayout.LayoutParams rowGap(MainActivity a, int bottomDp) {
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.setMargins(0, 0, 0, a.dp(bottomDp));
    return lp;
  }

  private static void safeRun(MainActivity a, Runnable action) {
    try {
      action.run();
    } catch (Throwable t) {
      try {
        a.toast("Aviso: " + t.getClass().getSimpleName());
      } catch (Throwable ignored) {}
    }
  }

  static GradientDrawable roundBg(MainActivity a, int fill, int stroke, int radiusDp) {
    GradientDrawable g = new GradientDrawable();
    g.setShape(GradientDrawable.RECTANGLE);
    g.setColor(fill);
    g.setCornerRadius(a.dp(radiusDp));
    if (stroke != 0) g.setStroke(Math.max(1, a.dp(1)), stroke);
    return g;
  }

  static LinearLayout dialogHeader(MainActivity a, String chipText, String titleText) {
    LinearLayout root = new LinearLayout(a);
    root.setOrientation(LinearLayout.VERTICAL);

    TextView chip = new TextView(a);
    chip.setText(chipText);
    chip.setTextColor(accent(a));
    chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
    chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    chip.setLetterSpacing(0.08f);
    root.addView(chip);

    TextView heading = new TextView(a);
    heading.setText(titleText);
    heading.setTextColor(INK);
    heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
    heading.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    heading.setPadding(0, a.dp(2), 0, a.dp(10));
    root.addView(heading);
    return root;
  }

  static EditText styledInput(MainActivity a, String hint, String initial) {
    EditText et = new EditText(a);
    et.setHint(hint);
    et.setHintTextColor(muted(a));
    et.setTextColor(INK);
    et.setPadding(a.dp(12), a.dp(10), a.dp(12), a.dp(10));
    et.setBackground(roundBg(a, bgCard(a), accent(a), 12));
    if (!TextUtils.isEmpty(initial)) {
      et.setText(initial);
      et.setSelection(et.getText().length());
    }
    return et;
  }

  static View buildGridTile(MainActivity a, String icon, String title, String sub, Runnable action) {
    LinearLayout tile = new LinearLayout(a);
    tile.setOrientation(LinearLayout.VERTICAL);
    tile.setPadding(a.dp(11), a.dp(11), a.dp(11), a.dp(11));
    tile.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 16));
    tile.setClickable(true);
    tile.setFocusable(true);
    tile.setOnClickListener(v -> safeRun(a, action));

    TextView badge = new TextView(a);
    badge.setText(icon);
    badge.setTextColor(accent(a));
    badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
    badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    badge.setGravity(Gravity.CENTER);
    badge.setBackground(roundBg(a, bgBadge(a), 0, 10));
    LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(a.dp(32), a.dp(32));
    bLp.setMargins(0, 0, 0, a.dp(8));
    tile.addView(badge, bLp);

    TextView tvTitle = new TextView(a);
    tvTitle.setText(title);
    tvTitle.setTextColor(INK);
    tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
    tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    tvTitle.setMaxLines(1);
    tvTitle.setEllipsize(TextUtils.TruncateAt.END);
    tile.addView(tvTitle);

    if (!TextUtils.isEmpty(sub)) {
      TextView tvSub = new TextView(a);
      tvSub.setText(sub);
      tvSub.setTextColor(muted(a));
      tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
      tvSub.setMaxLines(2);
      tvSub.setEllipsize(TextUtils.TruncateAt.END);
      tvSub.setPadding(0, a.dp(2), 0, 0);
      tile.addView(tvSub);
    }
    return tile;
  }

  static LinearLayout buildTwoColRow(MainActivity a, View left, View right) {
    LinearLayout row = new LinearLayout(a);
    row.setOrientation(LinearLayout.HORIZONTAL);
    LinearLayout.LayoutParams lpL = new LinearLayout.LayoutParams(0, -1, 1f);
    lpL.setMarginEnd(a.dp(4));
    LinearLayout.LayoutParams lpR = new LinearLayout.LayoutParams(0, -1, 1f);
    lpR.setMarginStart(a.dp(4));
    row.addView(left, lpL);
    row.addView(right, lpR);
    return row;
  }

  static View buildOptionRow(MainActivity a, String badgeText, String title, String subtitle, Runnable action) {
    LinearLayout row = new LinearLayout(a);
    row.setOrientation(LinearLayout.HORIZONTAL);
    row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(a.dp(10), a.dp(9), a.dp(10), a.dp(9));
    row.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 14));
    row.setClickable(true);
    row.setFocusable(true);
    row.setOnClickListener(v -> safeRun(a, action));

    TextView badge = new TextView(a);
    badge.setText(badgeText);
    badge.setTextColor(accent(a));
    badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
    badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    badge.setGravity(Gravity.CENTER);
    badge.setBackground(roundBg(a, bgBadge(a), 0, 10));
    LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(a.dp(34), a.dp(34));
    bLp.setMarginEnd(a.dp(10));
    row.addView(badge, bLp);

    LinearLayout col = new LinearLayout(a);
    col.setOrientation(LinearLayout.VERTICAL);

    TextView tvTitle = new TextView(a);
    tvTitle.setText(title);
    tvTitle.setTextColor(INK);
    tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
    tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
    col.addView(tvTitle);

    if (!TextUtils.isEmpty(subtitle)) {
      TextView tvSub = new TextView(a);
      tvSub.setText(subtitle);
      tvSub.setTextColor(muted(a));
      tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
      tvSub.setPadding(0, a.dp(1), 0, 0);
      col.addView(tvSub);
    }

    row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));

    TextView arrow = new TextView(a);
    arrow.setText("›");
    arrow.setTextColor(accent(a));
    arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
    arrow.setPadding(a.dp(6), 0, a.dp(2), 0);
    row.addView(arrow);
    return row;
  }

  static void styleDialogWindow(MainActivity a, AlertDialog dialog, View container) {
    dialog.setView(container, a.dp(14), a.dp(12), a.dp(14), a.dp(8));
    dialog.show();
    if (dialog.getWindow() != null) {
      dialog.getWindow().setBackgroundDrawable(roundBg(a, bgSurface(a), STROKE_SUBTLE, 22));
    }
    Button neg = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
    if (neg != null) { neg.setTextColor(accent(a)); neg.setAllCaps(false); }
    Button pos = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
    if (pos != null) { pos.setTextColor(INK); pos.setAllCaps(false); }
    Button neu = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
    if (neu != null) { neu.setTextColor(muted(a)); neu.setAllCaps(false); }
  }

  public static void saveFlashcardDirect(MainActivity a, String phrase) {
    if (TextUtils.isEmpty(phrase)) { a.toast("Mensaje vacío"); return; }
    try {
      JSONArray cards = new JSONArray(a.prefs.getString(CARDS_KEY, "[]"));
      JSONObject o = new JSONObject();
      o.put("it", phrase.trim());
      cards.put(o);
      a.prefs.edit().putString(CARDS_KEY, cards.toString()).apply();
      recordActivity(a, 10);
      a.toast("Guardado en Flashcards (+10 XP)");
    } catch (Exception e) {
      a.toast("No se pudo guardar");
    }
  }

  private static TextView chipBtn(MainActivity a, String label, boolean primary, Runnable onClick) {
    TextView tv = new TextView(a);
    tv.setText(label);
    tv.setTextColor(primary ? 0xFF0A1422 : INK);
    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
    tv.setGravity(Gravity.CENTER);
    tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    tv.setPadding(a.dp(9), a.dp(7), a.dp(9), a.dp(7));
    tv.setBackground(roundBg(a, primary ? accent(a) : bgCard(a), primary ? 0 : STROKE_SUBTLE, 10));
    tv.setOnClickListener(v -> safeRun(a, onClick));
    return tv;
  }

  private static View buildStatPill(MainActivity a, String val, String label) {
    LinearLayout box = new LinearLayout(a);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setGravity(Gravity.CENTER);
    box.setPadding(a.dp(6), a.dp(7), a.dp(6), a.dp(7));
    box.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 12));

    TextView v = new TextView(a);
    v.setText(val);
    v.setTextColor(INK);
    v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
    v.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    box.addView(v);

    TextView l = new TextView(a);
    l.setText(label);
    l.setTextColor(muted(a));
    l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
    box.addView(l);
    return box;
  }

  private static View buildDailyWordCard(MainActivity a, Runnable dismissHub) {
    int dayIdx = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % DAILY_WORDS.length;
    final String[] w = DAILY_WORDS[dayIdx];
    final String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    final boolean done = a.prefs != null && today.equals(a.prefs.getString(DAILY_DONE_KEY, ""));

    LinearLayout card = new LinearLayout(a);
    card.setOrientation(LinearLayout.VERTICAL);
    card.setPadding(a.dp(12), a.dp(11), a.dp(12), a.dp(11));
    card.setBackground(roundBg(a, bgBadge(a), accent(a), 16));

    TextView tag = new TextView(a);
    tag.setText(done ? "PALABRA DEL DÍA · COMPLETADA" : "PALABRA DEL DÍA · RETO +20 XP");
    tag.setTextColor(accent(a));
    tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
    tag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    tag.setLetterSpacing(0.06f);
    card.addView(tag);

    TextView word = new TextView(a);
    word.setText(w[0] + " — " + w[1]);
    word.setTextColor(INK);
    word.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
    word.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    word.setPadding(0, a.dp(3), 0, a.dp(2));
    card.addView(word);

    TextView ex = new TextView(a);
    ex.setText("«" + w[2] + "»");
    ex.setTextColor(muted(a));
    ex.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
    ex.setPadding(0, 0, 0, a.dp(9));
    card.addView(ex);

    LinearLayout btnRow = new LinearLayout(a);
    btnRow.setOrientation(LinearLayout.HORIZONTAL);

    TextView bHear = chipBtn(a, "▶ Oír italiano", false, () -> a.speak(w[0] + ". " + w[2], 0, 0.92f));
    LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1f);
    lp1.setMarginEnd(a.dp(6));
    btnRow.addView(bHear, lp1);

    TextView bDone = chipBtn(a, done ? "Practicar" : "Completar +20 XP", true, () -> {
      if (!done && a.prefs != null) {
        a.prefs.edit().putString(DAILY_DONE_KEY, today).apply();
        recordActivity(a, 20);
        a.toast("¡Reto completado! +20 XP");
      }
      dismissHub.run();
      a.ask("Ciao Sofia! Parliamo solo in italiano: fammi praticare la parola '" + w[0] + "' con un esempio semplice.");
    });
    btnRow.addView(bDone, new LinearLayout.LayoutParams(0, -2, 1f));

    card.addView(btnRow);
    return card;
  }

  public static void openHub(MainActivity a, String selectedText) {
    Runnable launch = () -> safeRun(a, () -> openHubInternal(a, selectedText, 0));
    if (a != null && a.root != null) a.root.post(launch);
    else launch.run();
  }

  private static void openHubInternal(MainActivity a, String selectedText, int initialTab) {
    recordActivity(a, 5);
    int xp = a.prefs != null ? a.prefs.getInt(XP_KEY, 0) : 0;
    int streak = a.prefs != null ? a.prefs.getInt(STREAK_KEY, 1) : 1;
    String level = a.prefs != null ? a.prefs.getString(LEVEL_KEY, "A2") : "A2";
    int langIdx = getActiveLang(a);

    LinearLayout outer = new LinearLayout(a);
    outer.setOrientation(LinearLayout.VERTICAL);

    // Cabecera limpia + boton Idioma
    LinearLayout headRow = new LinearLayout(a);
    headRow.setOrientation(LinearLayout.HORIZONTAL);
    headRow.setGravity(Gravity.CENTER_VERTICAL);
    headRow.addView(dialogHeader(a, "IMPARA · CENTRO ORGANIZADO", "Plan y Estudio"),
      new LinearLayout.LayoutParams(0, -2, 1f));

    final AlertDialog[] holder = new AlertDialog[1];
    Runnable dismiss = () -> { if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss(); };

    TextView langQuickBtn = chipBtn(a, "🌐 " + LANG_CODES[langIdx], false, () -> {
      dismiss.run();
      openLanguageSelector(a, () -> openHubInternal(a, selectedText, initialTab));
    });
    headRow.addView(langQuickBtn, new LinearLayout.LayoutParams(-2, -2));
    outer.addView(headRow);

    LinearLayout stats = new LinearLayout(a);
    stats.setOrientation(LinearLayout.HORIZONTAL);
    LinearLayout.LayoutParams sLp1 = new LinearLayout.LayoutParams(0, -2, 1f); sLp1.setMarginEnd(a.dp(5));
    LinearLayout.LayoutParams sLp2 = new LinearLayout.LayoutParams(0, -2, 1f); sLp2.setMarginEnd(a.dp(5));
    LinearLayout.LayoutParams sLp3 = new LinearLayout.LayoutParams(0, -2, 1f);
    stats.addView(buildStatPill(a, LANG_NAMES[langIdx], "Idioma"), sLp1);
    stats.addView(buildStatPill(a, streak + "d · " + xp + " XP", "Progreso"), sLp2);
    stats.addView(buildStatPill(a, level, "Nivel"), sLp3);
    outer.addView(stats, rowGap(a, 10));

    // 4 Pestañas claras: Plan | Aprender | Practicar | Ajustes
    LinearLayout tabsBar = new LinearLayout(a);
    tabsBar.setOrientation(LinearLayout.HORIZONTAL);
    tabsBar.setPadding(a.dp(3), a.dp(3), a.dp(3), a.dp(3));
    tabsBar.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 14));

    final String[] tabTitles = {"Plan", "Aprender", "Practicar", "Ajustes"};
    final TextView[] tabBtns = new TextView[4];
    final ScrollView bodyScroll = new ScrollView(a);
    bodyScroll.setVerticalScrollBarEnabled(false);
    final LinearLayout bodyContainer = new LinearLayout(a);
    bodyContainer.setOrientation(LinearLayout.VERTICAL);
    bodyScroll.addView(bodyContainer);

    final Runnable[] renderTab = new Runnable[4];

    // PESTAÑA 0: PLAN DE ESTUDIOS
    renderTab[0] = () -> {
      bodyContainer.removeAllViews();
      int curLang = getActiveLang(a);
      String curLvl = a.prefs != null ? a.prefs.getString(LEVEL_KEY, "A2") : "A2";
      Set<String> doneSet = getCompletedModules(a, curLang);
      int completed = doneSet.size();
      int total = STUDY_MODULES.length;

      // Tarjeta de progreso del Plan
      LinearLayout progCard = new LinearLayout(a);
      progCard.setOrientation(LinearLayout.VERTICAL);
      progCard.setPadding(a.dp(12), a.dp(11), a.dp(12), a.dp(11));
      progCard.setBackground(roundBg(a, bgBadge(a), accent(a), 16));

      TextView pTag = new TextView(a);
      pTag.setText("RUTA ACTIVA · " + LANG_NAMES[curLang].toUpperCase(Locale.ROOT) + " (" + curLvl + ")");
      pTag.setTextColor(accent(a));
      pTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
      pTag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      progCard.addView(pTag);

      TextView pTitle = new TextView(a);
      pTitle.setText("Plan de Estudios: " + completed + " de " + total + " módulos");
      pTitle.setTextColor(INK);
      pTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
      pTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      pTitle.setPadding(0, a.dp(2), 0, a.dp(8));
      progCard.addView(pTitle);

      // Barra visual de progreso
      LinearLayout barBg = new LinearLayout(a);
      barBg.setOrientation(LinearLayout.HORIZONTAL);
      barBg.setBackground(roundBg(a, bgCard(a), 0, 999));
      float fillW = Math.max(0.04f, (float) completed / (float) total);
      View fill = new View(a);
      fill.setBackground(roundBg(a, accent(a), 0, 999));
      barBg.addView(fill, new LinearLayout.LayoutParams(0, a.dp(7), fillW));
      if (fillW < 1f) {
        barBg.addView(new View(a), new LinearLayout.LayoutParams(0, a.dp(7), 1f - fillW));
      }
      progCard.addView(barBg, rowGap(a, 10));

      LinearLayout pBtns = new LinearLayout(a);
      pBtns.setOrientation(LinearLayout.HORIZONTAL);
      TextView bCustom = chipBtn(a, "✦ Crear Plan Propio", true, () -> openCustomPlanCreator(a, dismiss));
      LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, -2, 1f);
      cLp.setMarginEnd(a.dp(6));
      pBtns.addView(bCustom, cLp);

      TextView bLang = chipBtn(a, "🌐 Cambiar Idioma", false, () -> {
        dismiss.run();
        openLanguageSelector(a, () -> openHubInternal(a, selectedText, 0));
      });
      pBtns.addView(bLang, new LinearLayout.LayoutParams(0, -2, 1f));
      progCard.addView(pBtns);

      bodyContainer.addView(progCard, rowGap(a, 10));

      // Lista de 8 módulos del Plan de Estudios
      for (int i = 0; i < STUDY_MODULES.length; i++) {
        final int mIdx = i;
        boolean isDone = doneSet.contains(String.valueOf(i));
        String badge = isDone ? "✓" : String.valueOf(i + 1);
        View row = buildOptionRow(a, badge, STUDY_MODULES[i][0], STUDY_MODULES[i][1], () -> {
          openModuleDetail(a, curLang, mIdx, curLvl, () -> renderTab[0].run());
        });
        if (isDone) {
          row.setBackground(roundBg(a, bgBadge(a), STROKE_SUBTLE, 14));
        }
        bodyContainer.addView(row, rowGap(a, 6));
      }
    };

    // PESTAÑA 1: APRENDER
    renderTab[1] = () -> {
      bodyContainer.removeAllViews();
      bodyContainer.addView(buildDailyWordCard(a, dismiss), rowGap(a, 10));

      View tVerbs = buildGridTile(a, "V", "50 Verbos (IT)", "Conjugador offline y audio", () -> {
        dismiss.run(); openVerbConjugator(a);
      });
      View tCards = buildGridTile(a, "♡", "Flashcards", "Tu mazo de repaso diario", () -> {
        dismiss.run(); openFlashcards(a, selectedText);
      });
      bodyContainer.addView(buildTwoColRow(a, tVerbs, tCards), rowGap(a, 8));

      View tFalse = buildGridTile(a, "!", "Falsos Amigos", "Trampas ES/IT y quiz", () -> {
        dismiss.run(); openFalseFriends(a);
      });
      View tQuick = buildGridTile(a, "▶", "Frases Rápidas", "Audio natural en 1 toque", () -> {
        dismiss.run(); openQuickPhrases(a);
      });
      bodyContainer.addView(buildTwoColRow(a, tFalse, tQuick), rowGap(a, 4));
    };

    // PESTAÑA 2: PRACTICAR
    renderTab[2] = () -> {
      bodyContainer.removeAllViews();
      View tFree = buildGridTile(a, "✦", "IA Libre Multiuso", "Cursos, barco y cualquier tema", () -> {
        dismiss.run(); openFreeAiHub(a);
      });
      View tShad = buildGridTile(a, "◎", "Shadowing", "Normal 1.0x y lento 0.75x", () -> {
        dismiss.run(); openShadowing(a, selectedText);
      });
      bodyContainer.addView(buildTwoColRow(a, tFree, tShad), rowGap(a, 8));

      View tRole = buildGridTile(a, "❖", "Escenarios", "Bar, hotel, charla y nota", () -> {
        dismiss.run(); openRoleplay(a);
      });
      View tCorr = buildGridTile(a, "✎", "Corrector IA", "Mejora tu frase con Sofía", () -> {
        dismiss.run(); correctPhrase(a, selectedText);
      });
      bodyContainer.addView(buildTwoColRow(a, tRole, tCorr), rowGap(a, 8));

      View tGame = buildGridTile(a, "?", "Mini-Juego", "Reto rápido de agilidad", () -> {
        dismiss.run(); openMiniGame(a, 0, 0);
      });
      View tStory = buildGridTile(a, "≡", "Historias y Jerga", "Cuentos y modismos reales", () -> {
        dismiss.run(); openStoryMode(a);
      });
      bodyContainer.addView(buildTwoColRow(a, tGame, tStory), rowGap(a, 4));
    };

    // PESTAÑA 3: AJUSTES
    renderTab[3] = () -> {
      bodyContainer.removeAllViews();

      bodyContainer.addView(buildOptionRow(a, "🌐", "Idioma activo: " + LANG_NAMES[getActiveLang(a)],
        "Cambiar entre ES, IT, EN, FR, PT y DE", () -> {
          dismiss.run();
          openLanguageSelector(a, () -> openHubInternal(a, selectedText, 3));
        }), rowGap(a, 10));

      TextView lblLvl = new TextView(a);
      lblLvl.setText("NIVEL DE ESTUDIO");
      lblLvl.setTextColor(muted(a));
      lblLvl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
      lblLvl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      lblLvl.setPadding(0, 0, 0, a.dp(6));
      bodyContainer.addView(lblLvl);

      LinearLayout lvlRow = new LinearLayout(a);
      lvlRow.setOrientation(LinearLayout.HORIZONTAL);
      final String[] lvls = {"A1", "A2", "B1", "B2"};
      String curLvl = a.prefs != null ? a.prefs.getString(LEVEL_KEY, "A2") : "A2";
      for (int i = 0; i < lvls.length; i++) {
        final int idx = i;
        boolean active = lvls[i].equals(curLvl);
        TextView btn = chipBtn(a, lvls[i], active, () -> {
          a.prefs.edit().putString(LEVEL_KEY, lvls[idx]).apply();
          a.toast("Nivel: " + lvls[idx]);
          dismiss.run();
          openHubInternal(a, selectedText, 3);
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        if (i < lvls.length - 1) lp.setMarginEnd(a.dp(6));
        lvlRow.addView(btn, lp);
      }
      bodyContainer.addView(lvlRow, rowGap(a, 12));

      TextView lblTheme = new TextView(a);
      lblTheme.setText("TEMA VISUAL");
      lblTheme.setTextColor(muted(a));
      lblTheme.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
      lblTheme.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      lblTheme.setPadding(0, 0, 0, a.dp(6));
      bodyContainer.addView(lblTheme);

      LinearLayout thRow = new LinearLayout(a);
      thRow.setOrientation(LinearLayout.HORIZONTAL);
      int curTh = a.prefs != null ? a.prefs.getInt(THEME_KEY, 0) : 0;
      for (int i = 0; i < THEME_NAMES.length; i++) {
        final int idx = i;
        TextView btn = chipBtn(a, THEME_NAMES[i], i == curTh, () -> {
          a.prefs.edit().putInt(THEME_KEY, idx).apply();
          if (a.chat != null) a.chat.setBackgroundColor(THEMES[idx][0]);
          a.toast("Tema: " + THEME_NAMES[idx]);
          dismiss.run();
          openHubInternal(a, selectedText, 3);
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        if (i < THEME_NAMES.length - 1) lp.setMarginEnd(a.dp(5));
        thRow.addView(btn, lp);
      }
      bodyContainer.addView(thRow, rowGap(a, 12));

      String style = a.prefs != null ? a.prefs.getString(STYLE_KEY, "Profesora cercana") : "Profesora cercana";
      bodyContainer.addView(buildOptionRow(a, "★", "Estilo de Sofía", "Actual: " + style, () -> {
        dismiss.run(); chooseSofiaStyle(a);
      }), rowGap(a, 7));

      bodyContainer.addView(buildOptionRow(a, "⇄", "Intérprete rápido", "Traduce y escucha al instante", () -> {
        dismiss.run(); openInterpreter(a, selectedText);
      }), rowGap(a, 7));

      bodyContainer.addView(buildOptionRow(a, "≡", "Historial de chats", "Guardar, abrir o borrar sesiones", () -> {
        dismiss.run(); showHistoryDialog(a);
      }), rowGap(a, 7));

      bodyContainer.addView(buildOptionRow(a, "⇪", "Respaldo JSON", "Exportar o importar tu progreso", () -> {
        dismiss.run(); openBackupDialog(a);
      }), rowGap(a, 0));
    };

    final Runnable[] selectTab = new Runnable[4];
    for (int i = 0; i < 4; i++) {
      final int idx = i;
      TextView tb = new TextView(a);
      tb.setText(tabTitles[i]);
      tb.setGravity(Gravity.CENTER);
      tb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
      tb.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      tb.setPadding(a.dp(4), a.dp(8), a.dp(4), a.dp(8));
      tabBtns[i] = tb;
      selectTab[i] = () -> {
        for (int j = 0; j < 4; j++) {
          boolean on = (j == idx);
          tabBtns[j].setTextColor(on ? 0xFF0A1422 : muted(a));
          tabBtns[j].setBackground(on ? roundBg(a, accent(a), 0, 11) : null);
        }
        renderTab[idx].run();
      };
      tb.setOnClickListener(v -> selectTab[idx].run());
      tabsBar.addView(tb, new LinearLayout.LayoutParams(0, -2, 1f));
    }

    outer.addView(tabsBar, rowGap(a, 10));
    outer.addView(bodyScroll, new LinearLayout.LayoutParams(-1, a.dp(345)));

    selectTab[Math.max(0, Math.min(initialTab, 3))].run();

    AlertDialog dialog = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = dialog;
    styleDialogWindow(a, dialog, outer);
  }

  public static void showHistoryDialog(MainActivity a) {
    try {
      JSONArray arr = new JSONArray(a.prefs.getString(HIST_KEY, "[]"));
      ScrollView scroll = new ScrollView(a);
      LinearLayout root = dialogHeader(a, "HISTORIAL OFFLINE", "Conversaciones guardadas");

      final AlertDialog[] holder = new AlertDialog[1];
      Runnable dismiss = () -> { if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss(); };

      root.addView(buildOptionRow(a, "+", "Guardar conversación actual",
        "Guarda todos los mensajes visibles", () -> {
          dismiss.run();
          ChatBubbles.saveCurrentChat(a);
        }), rowGap(a, 7));

      for (int i = arr.length() - 1; i >= 0; i--) {
        final int idx = i;
        JSONObject o = arr.getJSONObject(i);
        int count = o.optJSONArray("msgs") != null ? o.optJSONArray("msgs").length() : 0;
        root.addView(buildOptionRow(a, "≡", o.optString("title", "Sesión"),
          count + " mensajes", () -> {
            dismiss.run();
            ChatBubbles.openSavedChat(a, idx);
          }), rowGap(a, 7));
      }

      scroll.addView(root);
      AlertDialog dialog = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
      holder[0] = dialog;
      styleDialogWindow(a, dialog, scroll);
    } catch (Exception e) {
      a.toast("Error abriendo historial");
    }
  }

  private static void openVerbConjugator(MainActivity a) {
    LinearLayout root = dialogHeader(a, "50 VERBOS ESENCIALES · OFFLINE", "Conjugador rápido");
    EditText search = styledInput(a, "Buscar verbo (ej. essere, ir, comer)...", "");
    root.addView(search, rowGap(a, 8));

    ScrollView scroll = new ScrollView(a);
    scroll.setVerticalScrollBarEnabled(false);
    LinearLayout list = new LinearLayout(a);
    list.setOrientation(LinearLayout.VERTICAL);
    scroll.addView(list);
    root.addView(scroll, new LinearLayout.LayoutParams(-1, a.dp(340)));

    Runnable render = () -> {
      list.removeAllViews();
      String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
      for (String[] v : VERBS_50) {
        if (q.isEmpty() || v[0].contains(q) || v[1].toLowerCase(Locale.ROOT).contains(q)) {
          final String[] verb = v;
          list.addView(buildOptionRow(a, "V", verb[0] + " (" + verb[1] + ")",
            "Pres: " + verb[2], () -> showVerbDetail(a, verb)), rowGap(a, 6));
        }
      }
    };
    render.run();

    search.addTextChangedListener(new TextWatcher() {
      public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
      public void onTextChanged(CharSequence s, int start, int before, int count) { render.run(); }
      public void afterTextChanged(Editable s) {}
    });

    styleDialogWindow(a, new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create(), root);
  }

  private static void showVerbDetail(MainActivity a, String[] v) {
    recordActivity(a, 5);
    ScrollView scroll = new ScrollView(a);
    LinearLayout box = dialogHeader(a, "CONJUGACIÓN · TOCA PARA OÍR", v[0] + " (" + v[1] + ")");
    box.addView(buildOptionRow(a, "▶", "Presente", v[2], () -> a.speak(v[2], 0, 0.9f)), rowGap(a, 7));
    box.addView(buildOptionRow(a, "▶", "Passato Prossimo", "io " + v[3], () -> a.speak("io " + v[3], 0, 0.9f)), rowGap(a, 7));
    box.addView(buildOptionRow(a, "▶", "Imperfetto", v[4], () -> a.speak(v[4], 0, 0.9f)), rowGap(a, 7));
    box.addView(buildOptionRow(a, "▶", "Futuro Semplice", v[5], () -> a.speak(v[5], 0, 0.9f)), rowGap(a, 0));
    scroll.addView(box);

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Practicar con Sofía", (x, y) -> a.ask("Ciao Sofia! Parliamo solo in italiano: fammi 3 frasi con il verbo '" + v[0] + "'."))
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, scroll);
  }

  private static void openFalseFriends(MainActivity a) {
    ScrollView scroll = new ScrollView(a);
    LinearLayout root = dialogHeader(a, "TRAMPAS ES vs IT · OFFLINE", "Falsos Amigos");
    final AlertDialog[] holder = new AlertDialog[1];

    root.addView(buildOptionRow(a, "?", "Iniciar Mini-Quiz de Falsos Amigos",
      "Pon a prueba tu reflejo (+10 XP por acierto)", () -> {
        if (holder[0] != null) holder[0].dismiss();
        runFalseFriendQuiz(a, 0, 0);
      }), rowGap(a, 7));

    for (String[] f : FALSE_FRIENDS) {
      final String[] ff = f;
      root.addView(buildOptionRow(a, "!", ff[0] + " = " + ff[1],
        ff[2] + "\nEj: " + ff[3], () -> {
          recordActivity(a, 3);
          a.speak(ff[0] + ". " + ff[3], 0, 0.9f);
        }), rowGap(a, 7));
    }
    scroll.addView(root);
    AlertDialog dialog = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = dialog;
    styleDialogWindow(a, dialog, scroll);
  }

  private static void runFalseFriendQuiz(MainActivity a, int idx, int score) {
    int total = 5;
    if (idx >= total) {
      recordActivity(a, score * 10);
      LinearLayout box = dialogHeader(a, "QUIZ TERMINADO", "Aciertos: " + score + " / " + total);
      TextView tv = new TextView(a);
      tv.setText("Ganaste +" + (score * 10) + " XP.");
      tv.setTextColor(muted(a));
      box.addView(tv);
      styleDialogWindow(a, new AlertDialog.Builder(a).setPositiveButton("¡Genial!", null).create(), box);
      return;
    }
    Random r = new Random();
    int target = (idx * 2 + r.nextInt(2)) % FALSE_FRIENDS.length;
    final String[] item = FALSE_FRIENDS[target];
    ArrayList<String> opts = new ArrayList<>();
    opts.add(item[1]);
    while (opts.size() < 3) {
      String cand = FALSE_FRIENDS[r.nextInt(FALSE_FRIENDS.length)][1];
      if (!opts.contains(cand)) opts.add(cand);
    }
    Collections.shuffle(opts);

    LinearLayout root = dialogHeader(a, "FALSOS AMIGOS · " + (idx + 1) + "/" + total,
      "¿Qué significa «" + item[0] + "» en italiano?");
    final AlertDialog[] holder = new AlertDialog[1];

    for (String opt : opts) {
      final String choice = opt;
      root.addView(buildOptionRow(a, "»", choice, "Toca para responder", () -> {
        if (holder[0] != null) holder[0].dismiss();
        boolean ok = choice.equals(item[1]);
        a.toast(ok ? "¡Correcto! " + item[0] + " = " + item[1] : "Era: " + item[1]);
        runFalseFriendQuiz(a, idx + 1, score + (ok ? 1 : 0));
      }), rowGap(a, 7));
    }
    AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Salir", null).create();
    holder[0] = d;
    styleDialogWindow(a, d, root);
  }

  private static void openShadowing(MainActivity a, String initialPhrase) {
    String cleanInitial = extractItalianOnly(initialPhrase);
    final String[] presets = {
      !TextUtils.isEmpty(cleanInitial) ? cleanInitial : "Vorrei un caffè macchiato e un cornetto, per favore.",
      "Scusa, puoi parlare un po' più lentamente?",
      "Mi piace molto imparare l'italiano ogni giorno.",
      "Che bella giornata per fare una passeggiata in centro!",
      "Non vedo l'ora di visitare Roma e Firenze."
    };

    ScrollView scroll = new ScrollView(a);
    LinearLayout root = dialogHeader(a, "ENTRENADOR DE ACENTO", "Modo Shadowing");
    TextView info = new TextView(a);
    info.setText("Sofía dice la frase en italiano normal (1.0x), hace una pausa para que repitas y luego la repite lenta (0.75x).");
    info.setTextColor(muted(a));
    info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
    info.setPadding(0, 0, 0, a.dp(8));
    root.addView(info);

    for (int i = 0; i < presets.length; i++) {
      final String phrase = presets[i];
      String label = (i == 0 && !TextUtils.isEmpty(cleanInitial)) ? "Frase del mensaje actual" : "Práctica #" + (i + 1);
      root.addView(buildOptionRow(a, "◎", label, phrase, () -> startShadowingCycle(a, phrase)), rowGap(a, 7));
    }

    scroll.addView(root);
    styleDialogWindow(a, new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create(), scroll);
  }

  private static void openBackupDialog(MainActivity a) {
    ScrollView scroll = new ScrollView(a);
    LinearLayout root = dialogHeader(a, "SEGURIDAD OFFLINE", "Respaldo de progreso (JSON)");
    final AlertDialog[] holder = new AlertDialog[1];

    root.addView(buildOptionRow(a, "⇪", "Exportar todo al portapapeles",
      "Copia flashcards, XP, racha, idioma, nivel, tema e historial", () -> {
        try {
          JSONObject out = new JSONObject();
          out.put("v", 2);
          out.put("cards", a.prefs.getString(CARDS_KEY, "[]"));
          out.put("history", a.prefs.getString(HIST_KEY, "[]"));
          out.put("free_chat", a.prefs.getString(FREE_CHAT_KEY, "[]"));
          out.put("xp", a.prefs.getInt(XP_KEY, 0));
          out.put("streak", a.prefs.getInt(STREAK_KEY, 1));
          out.put("last_day", a.prefs.getString(LAST_DAY_KEY, ""));
          out.put("level", a.prefs.getString(LEVEL_KEY, "A2"));
          out.put("lang", getActiveLang(a));
          out.put("theme", a.prefs.getInt(THEME_KEY, 0));
          out.put("style", a.prefs.getString(STYLE_KEY, "Profesora cercana"));
          ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
          if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("ImparaBackup", out.toString()));
            a.toast("Respaldo copiado al portapapeles");
          }
        } catch (Exception e) {
          a.toast("Error exportando respaldo");
        }
      }), rowGap(a, 7));

    root.addView(buildOptionRow(a, "⇩", "Importar respaldo JSON",
      "Pega aquí tu código guardado para restaurar todo", () -> {
        if (holder[0] != null) holder[0].dismiss();
        LinearLayout box = dialogHeader(a, "RESTAURAR DATOS", "Pega tu respaldo JSON");
        EditText et = styledInput(a, "{\"v\":2,...}", "");
        box.addView(et);
        AlertDialog d2 = new AlertDialog.Builder(a)
          .setPositiveButton("Restaurar", (x, y) -> {
            try {
              JSONObject in = new JSONObject(et.getText().toString().trim());
              a.prefs.edit()
                .putString(CARDS_KEY, in.optString("cards", "[]"))
                .putString(HIST_KEY, in.optString("history", "[]"))
                .putString(FREE_CHAT_KEY, in.optString("free_chat", "[]"))
                .putInt(XP_KEY, in.optInt("xp", 0))
                .putInt(STREAK_KEY, in.optInt("streak", 1))
                .putString(LAST_DAY_KEY, in.optString("last_day", ""))
                .putString(LEVEL_KEY, in.optString("level", "A2"))
                .putInt(ACTIVE_LANG_KEY, in.optInt("lang", 1))
                .putInt(THEME_KEY, in.optInt("theme", 0))
                .putString(STYLE_KEY, in.optString("style", "Profesora cercana"))
                .apply();
              refreshLangFabBadge(a);
              a.toast("Progreso restaurado con éxito");
            } catch (Exception e) {
              a.toast("JSON inválido");
            }
          })
          .setNegativeButton("Cancelar", null)
          .create();
        styleDialogWindow(a, d2, box);
      }), rowGap(a, 0));

    scroll.addView(root);
    AlertDialog dialog = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = dialog;
    styleDialogWindow(a, dialog, scroll);
  }

  private static void openInterpreter(MainActivity a, String initial) {
    int langIdx = getActiveLang(a);
    String langName = LANG_NAMES[langIdx];
    LinearLayout box = dialogHeader(a, "INTÉRPRETE · " + langName.toUpperCase(Locale.ROOT), "Traduce y habla");
    EditText input = styledInput(a, "Escribe la frase a traducir...", initial);
    box.addView(input);

    AlertDialog dialog = new AlertDialog.Builder(a)
      .setPositiveButton("Traducir a " + langName, (d, w) -> {
        String txt = input.getText().toString().trim();
        if (!txt.isEmpty()) {
          recordActivity(a, 10);
          openFreeAiHub(a, "Traduce de forma natural a " + langName + " con pronunciación aproximada: " + txt, 3);
        }
      })
      .setNeutralButton("▶ Leer", (d, w) -> {
        String txt = input.getText().toString().trim();
        if (!txt.isEmpty()) speakInLanguage(a, txt, langIdx);
      })
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, dialog, box);
  }

  private static void openMiniGame(MainActivity a, int qIdx, int score) {
    final String[][] qs = {
      {"Vado ___ Italia questa estate.", "in", "a", "da"},
      {"Abito ___ Roma da due anni.", "a", "in", "su"},
      {"Vengo ___ casa di Marco.", "da", "in", "per"},
      {"Io ___ un caffè ogni mattina.", "bevo", "bevi", "bere"}
    };
    if (qIdx >= qs.length) {
      recordActivity(a, score * 10);
      LinearLayout box = dialogHeader(a, "MINI-JUEGO TERMINADO", "Puntaje: " + score + " / " + qs.length);
      TextView tv = new TextView(a);
      tv.setText("Ganaste +" + (score * 10) + " XP.");
      tv.setTextColor(muted(a));
      box.addView(tv);
      styleDialogWindow(a, new AlertDialog.Builder(a).setPositiveButton("¡Genial!", null).create(), box);
      return;
    }

    final String[] q = qs[qIdx];
    ArrayList<String> opts = new ArrayList<>(Arrays.asList(q[1], q[2], q[3]));
    Collections.shuffle(opts);

    LinearLayout root = dialogHeader(a, "RETO " + (qIdx + 1) + "/" + qs.length, q[0]);
    final AlertDialog[] holder = new AlertDialog[1];

    for (String opt : opts) {
      final String choice = opt;
      root.addView(buildOptionRow(a, "»", choice, "Toca para responder", () -> {
        if (holder[0] != null) holder[0].dismiss();
        boolean ok = choice.equals(q[1]);
        a.toast(ok ? "¡Correcto!" : "Era: " + q[1]);
        openMiniGame(a, qIdx + 1, score + (ok ? 1 : 0));
      }), rowGap(a, 7));
    }
    AlertDialog dialog = new AlertDialog.Builder(a).setNegativeButton("Salir", null).create();
    holder[0] = dialog;
    styleDialogWindow(a, dialog, root);
  }

  private static void openStoryMode(MainActivity a) {
    final String[] genres = {"Misterio en Venecia", "Comedia en Roma", "Aventura en crucero", "Viaje en tren"};
    int langIdx = getActiveLang(a);
    String langName = LANG_NAMES[langIdx];
    ScrollView scroll = new ScrollView(a);
    LinearLayout root = dialogHeader(a, "HISTORIA EN " + langName.toUpperCase(Locale.ROOT), "Elige un tema");
    final AlertDialog[] holder = new AlertDialog[1];

    for (String g : genres) {
      final String genre = g;
      root.addView(buildOptionRow(a, "≡", genre, "Cuento corto + 3 preguntas en " + langName, () -> {
        if (holder[0] != null) holder[0].dismiss();
        recordActivity(a, 15);
        openFreeAiHub(a, "Cuéntame una historia breve en " + langName + " sobre '" + genre + "' con traducción breve y 3 preguntas al final.", 3);
      }), rowGap(a, 7));
    }
    scroll.addView(root);
    AlertDialog dialog = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = dialog;
    styleDialogWindow(a, dialog, scroll);
  }

  private static void correctPhrase(MainActivity a, String initial) {
    int langIdx = getActiveLang(a);
    String langName = LANG_NAMES[langIdx];
    LinearLayout box = dialogHeader(a, "CORRECTOR · " + langName.toUpperCase(Locale.ROOT), "Mejorar frase");
    EditText input = styledInput(a, "Escribe tu frase en " + langName + "...", initial);
    box.addView(input);

    AlertDialog dialog = new AlertDialog.Builder(a)
      .setPositiveButton("Corregir", (d, w) -> {
        String p = input.getText().toString().trim();
        if (!p.isEmpty()) {
          recordActivity(a, 15);
          openFreeAiHub(a, "Corrige esta frase en " + langName + ", explica los errores brevemente en español y dime una versión más natural:\n\"" + p + "\"", 3);
        }
      })
      .setNegativeButton("Cancelar", null)
      .create();
    styleDialogWindow(a, dialog, box);
  }

  private static void openRoleplay(MainActivity a) {
    int langIdx = getActiveLang(a);
    String langName = LANG_NAMES[langIdx];
    final String[] titles = {"Trabajo a bordo / crucero", "Bar y restaurante", "Hotel y viaje", "Práctica con nota (1-100)"};
    final String[] subs = {"Atención a pasajeros y equipo", "Pedir café y comida", "Llegada y direcciones", "3 preguntas y evaluación"};
    final String[] prompts = {
      "Hagamos un roleplay en " + langName + " trabajando a bordo de un barco: tú eres un pasajero o compañero y yo respondo.",
      "Hagamos un roleplay en " + langName + " en un bar o restaurante: tú atiendes y yo pido.",
      "Simulemos en " + langName + " una llegada a hotel o estación. Guíame paso a paso.",
      "Hazme 3 preguntas brevi en " + langName + " y al final dame una calificación del 1 al 100 con consejos."
    };

    ScrollView scroll = new ScrollView(a);
    LinearLayout root = dialogHeader(a, "ROLEPLAY · " + langName.toUpperCase(Locale.ROOT), "Elige un escenario");
    final AlertDialog[] holder = new AlertDialog[1];

    for (int i = 0; i < titles.length; i++) {
      final int idx = i;
      root.addView(buildOptionRow(a, "❖", titles[i], subs[i], () -> {
        if (holder[0] != null) holder[0].dismiss();
        recordActivity(a, 10);
        openFreeAiHub(a, prompts[idx], 3);
      }), rowGap(a, 7));
    }
    scroll.addView(root);
    AlertDialog dialog = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = dialog;
    styleDialogWindow(a, dialog, scroll);
  }

  private static void openFlashcards(MainActivity a, String currentPhrase) {
    try {
      JSONArray cards = new JSONArray(a.prefs.getString(CARDS_KEY, "[]"));
      ScrollView scroll = new ScrollView(a);
      LinearLayout root = dialogHeader(a, "CUADERNO OFFLINE", "Flashcards (" + cards.length() + ")");
      final AlertDialog[] holder = new AlertDialog[1];
      Runnable dismiss = () -> { if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss(); };

      root.addView(buildOptionRow(a, "+", "Guardar frase actual", "Añadir a tus tarjetas de repaso", () -> {
        dismiss.run();
        saveFlashcardDirect(a, !TextUtils.isEmpty(currentPhrase) ? currentPhrase : "Ciao! Come stai oggi?");
      }), rowGap(a, 7));

      for (int i = cards.length() - 1; i >= 0; i--) {
        final int idx = i;
        final String phrase = cards.getJSONObject(i).optString("it", "");
        root.addView(buildOptionRow(a, "♡", phrase, "Toca para escuchar, shadowing o eliminar", () -> {
          dismiss.run();
          LinearLayout box = dialogHeader(a, "REPASO", "Tarjeta guardada");
          TextView tv = new TextView(a);
          tv.setText(phrase);
          tv.setTextColor(INK);
          tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
          box.addView(tv);
          AlertDialog d2 = new AlertDialog.Builder(a)
            .setPositiveButton("▶ Normal", (x, y) -> speakItalianOnly(a, phrase, 1.0f))
            .setNeutralButton("◎ Shadowing", (x, y) -> startShadowingCycle(a, phrase))
            .setNegativeButton("Eliminar", (x, y) -> {
              cards.remove(idx);
              a.prefs.edit().putString(CARDS_KEY, cards.toString()).apply();
              a.toast("Eliminada");
            })
            .create();
          styleDialogWindow(a, d2, box);
        }), rowGap(a, 7));
      }
      scroll.addView(root);
      AlertDialog dialog = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
      holder[0] = dialog;
      styleDialogWindow(a, dialog, scroll);
    } catch (Exception e) {
      a.toast("Error en flashcards");
    }
  }

  private static void openQuickPhrases(MainActivity a) {
    final String[] it = {
      "Buongiorno! Come stai?",
      "Un caffè macchiato, per favore.",
      "Quanto costa questo?",
      "Puoi ripetere più lentamente, per favore?",
      "Dov'è la stazione?",
      "Grazie mille!"
    };
    final String[] es = {
      "Buenos días / ¿Cómo estás?",
      "Un café cortado, por favor.",
      "¿Cuánto cuesta esto?",
      "¿Puedes repetir más despacio, por favor?",
      "¿Dónde está la estación?",
      "¡Muchas gracias!"
    };

    ScrollView scroll = new ScrollView(a);
    LinearLayout root = dialogHeader(a, "AUDIO EN ITALIANO", "Frases rápidas");

    for (int i = 0; i < it.length; i++) {
      final int idx = i;
      root.addView(buildOptionRow(a, "▶", it[i], es[i], () -> {
        recordActivity(a, 5);
        a.speak(it[idx], 0, 0.95f);
      }), rowGap(a, 7));
    }
    scroll.addView(root);
    styleDialogWindow(a, new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create(), scroll);
  }

  private static void chooseSofiaStyle(MainActivity a) {
    final String[] styles = {"Profesora cercana", "Tutora paciente", "Profesora exigente", "Charla natural"};
    final String[] prompts = {
      "Ciao Sofia! Da ora in poi parlami solo in italiano come un'insegnante vicina e coinvolgente.",
      "Ciao Sofia! Da ora in poi parlami solo in italiano come un'insegnante paziente e chiara.",
      "Ciao Sofia! Da ora in poi parlami solo in italiano e correggi con precisione ogni mio errore.",
      "Ciao Sofia! Da ora in poi parliamo solo in italiano in modo naturale e colloquiale."
    };

    ScrollView scroll = new ScrollView(a);
    LinearLayout root = dialogHeader(a, "PERSONALIDAD DE SOFÍA", "Elige su estilo");
    final AlertDialog[] holder = new AlertDialog[1];

    for (int i = 0; i < styles.length; i++) {
      final int idx = i;
      root.addView(buildOptionRow(a, "★", styles[i], "Aplicar tono en el chat", () -> {
        if (holder[0] != null) holder[0].dismiss();
        a.prefs.edit().putString(STYLE_KEY, styles[idx]).apply();
        a.toast("Estilo: " + styles[idx]);
        a.ask(prompts[idx]);
      }), rowGap(a, 7));
    }
    scroll.addView(root);
    AlertDialog dialog = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = dialog;
    styleDialogWindow(a, dialog, scroll);
  }

  public static void recordActivity(MainActivity a, int gainedXp) {
    if (a == null || a.prefs == null) return;
    SharedPreferences prefs = a.prefs;
    String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    String lastDay = prefs.getString(LAST_DAY_KEY, "");
    int streak = prefs.getInt(STREAK_KEY, 1);
    if (!today.equals(lastDay)) {
      streak = lastDay.isEmpty() ? 1 : streak + 1;
      prefs.edit().putString(LAST_DAY_KEY, today).putInt(STREAK_KEY, streak).apply();
    }
    prefs.edit().putInt(XP_KEY, prefs.getInt(XP_KEY, 0) + Math.max(0, gainedXp)).apply();
  }
}

package com.germansilva.italianomaestro;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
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
import java.util.Calendar;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public final class ImparaSuperApp {
  private static final int INK = 0xFFFFFFFF;
  private static final int STROKE_SUBTLE = 0x22FFFFFF;
  private static final String FAB_TAG = "impara_studio_fab_bar_2026";
  private static final String LANG_FAB_TAG = "impara_studio_lang_chip";
  private static final String HOME_BAR_TAG = "impara_home_lang_bar_2026";
  private static final String THEME_KEY = "impara_theme_2026";
  private static final String LANG_KEY = "impara_active_lang_v2";
  private static final String LEVEL_KEY = "impara_level_v2";
  private static final String XP_KEY = "impara_xp_v1";
  private static final String STREAK_KEY = "impara_streak_v1";
  private static final String LAST_DAY_KEY = "impara_last_day_v1";
  private static final String FLASH_KEY = "impara_flashcards_srs_v1";
  private static final String ROOMS_KEY = "impara_free_rooms_v3";
  private static final String ACTIVE_ROOM_KEY = "impara_active_room_id_v2";
  private static final String HIST_KEY = "impara_chat_history_v1";
  private static final String LAUNCH_PICKED_KEY = "impara_launch_picked_v1";

  // [CAMBIO] Claves de progreso POR IDIOMA
  private static String xpKeyFor(int langIdx) { return XP_KEY + "_lang_" + langIdx; }
  private static String streakKeyFor(int langIdx) { return STREAK_KEY + "_lang_" + langIdx; }
  private static String lastDayKeyFor(int langIdx) { return LAST_DAY_KEY + "_lang_" + langIdx; }
  private static String levelKeyFor(int langIdx) { return LEVEL_KEY + "_lang_" + langIdx; }

  private static final Handler UI = new Handler(Looper.getMainLooper());
  private static TextToSpeech ttsEngine;
  private static boolean ttsReady = false;
  private static long lastSpeakTs = 0L;
  private static boolean launchPromptShown = false;

  private static final String[] THEME_NAMES = {
    "Obsidiana & Oro Champagne",
    "Transformative Teal 2026",
    "Cyber Índigo IA",
    "Mocha Mousse & Cobre",
    "Titanio & Esmeralda"
  };
  private static final String[] THEME_DESCS = {
    "Quiet Luxury 2026 · Elegancia sobria",
    "Color del Año 2026 · Petróleo y turquesa",
    "Spatial AI 2026 · Noche espacial y violeta",
    "Editorial 2026 · Café oscuro y cobre cálido",
    "Ejecutivo 2026 · Grafito y esmeralda"
  };
  private static final int[] BG_MAIN  = {
    0xFF0B0D12, 0xFF071316, 0xFF090B16, 0xFF14100E, 0xFF0A0C0E
  };
  private static final int[] BG_CARD  = {
    0xFF141822, 0xFF0E2025, 0xFF12162A, 0xFF201916, 0xFF14181B
  };
  private static final int[] BG_BADGE = {
    0xFF1E2433, 0xFF153038, 0xFF1B2140, 0xFF2D231F, 0xFF1E252A
  };
  private static final int[] ACCENT   = {
    0xFFD8B26E, 0xFF2DD4BF, 0xFF818CF8, 0xFFD99B66, 0xFF34D399
  };
  private static final int[] MUTED    = {
    0xFF94A0B4, 0xFF82AEB6, 0xFF8E9AC2, 0xFFB09B8E, 0xFF8B9BAE
  };

  private static final String[] FREE_MODES = {
    "Libre", "Cursos", "Bar/Barco", "Profesora"
  };
  private static final String[] LEVELS_ALL = {
    "A1", "A2", "B1", "B2", "C1", "C2"
  };

  private static final String[] LANG_CODES = {
    "ES", "IT", "EN", "FR", "PT", "DE", "ID", "TL"
  };
  private static final String[] LANG_FLAGS = {
    "🇪🇸", "🇮🇹", "🇺🇸", "🇫🇷", "🇧🇷", "🇩🇪", "🇮🇩", "🇵🇭"
  };
  private static final String[] LANG_NAMES = {
    "Español", "Italiano", "Inglés", "Francés",
    "Portugués", "Alemán", "Indonesio", "Filipino"
  };
  private static final String[] LANG_TUTORS = {
    "Sofía IA", "Sofía", "Emma", "Camille",
    "Clara", "Lena", "Sari", "Maya"
  };
  private static final String[] LANG_DESCS = {
    "Ventana IA Libre · Asistente tipo Gemini y apoyo a bordo",
    "Ventana Italiano · Sofía, cursos A1-C2, verbos y audio",
    "Ventana Inglés · Emma, Bar Attendant VIP y cursos",
    "Ventana Francés · Camille, hospitalidad y cursos",
    "Ventana Portugués · Clara, comunicación y cursos",
    "Ventana Alemán · Lena, servicio a bordo y cursos",
    "Ventana Indonesio · Sari, compañeros de barco y barra",
    "Ventana Filipino · Maya, tripulación y charla"
  };

  private static final String[][] DAILY_LESSONS = {
    {
      "Servicio VIP y Liderazgo en Barra",
      "Cítricos o crema = SHAKE; solo alcohol = STIR.",
      "¿Le gustaría probar nuestro Negroni clásico?",
      "Upselling elegante en español",
      "Tono cálido, seguro y con sonrisa",
      "Enseguida le preparo una bebida a su gusto.",
      "Respuesta profesional ante una queja",
      "Nunca culpar al cliente; solución inmediata"
    },
    {
      "Cortesía y Bar Italiano Real",
      "Usa 'Desidera?' o 'Gradisce?', nunca 'Vuoi?'.",
      "Buonasera, cosa gradisce da bere stasera?",
      "Buenas noches, ¿qué le apetece beber esta noche?",
      "buo-na-sé-ra, kò-za gra-dì-she da bé-re",
      "Mi scusi per l'attesa, glielo preparo subito!",
      "Disculpe la espera, ¡se lo preparo enseguida!",
      "mi skù-zi per lat-té-za, lye-lo pre-pà-ro"
    },
    {
      "5-Star Cruise Bar English",
      "Usa 'Certainly', 'My pleasure' y 'Would you care for'.",
      "Good evening! Would you care for a classic Negroni?",
      "¡Buenas noches! ¿Le apetece un Negroni clásico?",
      "gud ív-ning, wud yu ker for a klá-sik ne-gró-ni",
      "I will restock the ice and garnishes right away.",
      "Voy a reponer el hielo y los garnishes enseguida.",
      "ai wil ri-stók di áis and gár-ni-shez rait a-wéi"
    },
    {
      "Hospitalité & Service de Bar",
      "En francés usa siempre 'Vous' y 'Bonsoir'.",
      "Bonsoir, que désirez-vous boire ce soir ?",
      "Buenas noches, ¿qué desea beber esta noche?",
      "bon-suár, ke de-zi-ré-vu buár se suár",
      "Avec glaçons ou sans glaçons, s'il vous plaît ?",
      "¿Con hielo o sin hielo, por favor?",
      "a-vék gla-són u san gla-són, sil vu ple"
    },
    {
      "Atendimento e Bar (Português)",
      "'Pois não' y 'Por favor' abren todas las puertas.",
      "Boa noite! O que o senhor gostaria de beber?",
      "¡Buenas noches! ¿Qué le gustaría beber al señor?",
      "bó-a nói-chi, u ki u se-ñór gos-ta-rí-a yi be-bér",
      "Já preparo o seu drinque agora mesmo!",
      "¡Ya preparo su bebida agora mismo!",
      "ya pre-pá-ru u séu drín-ki a-gó-ra méz-mu"
    },
    {
      "Barservice an Bord (Deutsch)",
      "Usa 'Sie' (usted) y 'Möchten Sie...' con clientes.",
      "Guten Abend! Was möchten Sie gerne trinken?",
      "¡Buenas noches! ¿Qué le gustaría beber?",
      "gú-ten á-bent, vas mój-ten zi guér-ne trín-ken",
      "Einen Moment bitte, ich bringe es sofort.",
      "Un momento por favor, lo traigo enseguida.",
      "ái-nen mo-mént bí-te, ij brín-gue es zo-fórt"
    },
    {
      "Compañeros y Barra en Bahasa Indonesia",
      "No conjuga verbos: 'saya' (yo) + verbo. 'Sudah' = pasado.",
      "Selamat pagi! Bisa bantu saya ambil es batu?",
      "¡Buenos días! ¿Puedes ayudarme a traer hielo?",
      "se-lá-mat pá-gui, bí-sa bán-tu sá-ya ám-bil es bá-tu",
      "Terima kasih banyak, bar sudah siap!",
      "¡Muchas gracias, la barra ya está lista!",
      "te-rí-ma ká-si bá-ñak, bar sú-da sí-ap"
    },
    {
      "Compañeros y Barra en Filipino (Tagalo)",
      "Agrega 'po' al final para respeto. Usa palabras del español.",
      "Magandang umaga po! Puwede bang patulong sa bar?",
      "¡Buenos días! ¿Me puedes ayudar en la barra?",
      "ma-gan-dáng u-má-ga po, pu-wé-de bang pa-tú-long",
      "Maraming salamat po, ingat sa shift!",
      "¡Muchas gracias, cuídate en el turno!",
      "ma-rá-ming sa-lá-mat po, í-ngat sa shift"
    }
  };

  private static final String[] DEFAULT_BOARDS = {
    "• Cítricos/crema = SHAKE | Solo alcohol = STIR\n"
      + "• 1 oz = 30 ml | 1.5 oz = 45 ml | 2 oz = 60 ml\n"
      + "• Prioridad Bar Boy: Hielo, cristalería y garnish",
    "• 'Vorrei...' = Quisiera (más elegante que 'Voglio')\n"
      + "• 'Con ghiaccio o liscio?' = ¿Con hielo o solo?\n"
      + "• 'Subito!' = ¡Enseguida! | 'Bicchiere' = Vaso",
    "• 'Neat' = Solo | 'On the rocks' = Con hielo\n"
      + "• '86' = Agotado | 'Behind!' = ¡Detrás!\n"
      + "• 'My pleasure!' = ¡Con mucho gusto!",
    "• 'Je voudrais...' = Quisiera | 'L'addition' = Cuenta\n"
      + "• 'Avec glaçons' = Con hielo | 'Sec' = Seco\n"
      + "• 'Je vous en prie' = De nada",
    "• 'Com gelo / Sem gelo' = Con hielo / Sin hielo\n"
      + "• 'Mais uma rodada?' = ¿Otra ronda?\n"
      + "• 'Obrigado/a' = Gracias | 'Imagina' = De nada",
    "• 'Mit Eis / Ohne Eis' = Con hielo / Sin hielo\n"
      + "• 'Die Rechnung, bitte' = La cuenta por favor\n"
      + "• 'Sehr gerne!' = ¡Con mucho gusto!",
    "• 'Selamat pagi/malam' = Buenos días/noches\n"
      + "• 'Es batu' = Hielo | 'Sudah siap!' = ¡Ya listo!\n"
      + "• 'Terima kasih' = Gracias | 'Sama-sama' = De nada",
    "• 'Kumusta ka?' = ¿Cómo estás? | 'Ayos' = Bien\n"
      + "• 'Kailangan ko ng yelo' = Necesito hielo\n"
      + "• 'Salamat po' = Gracias | 'Ingat!' = ¡Cuídate!"
  };

  private static final String[][] COURSE_MODULES = {
    {"1. Saludos y hospitalidad real", "Presentaciones y cortesía VIP"},
    {"2. Bar Attendant / Bar Boy", "Pedidos, hielo, garnish y restock"},
    {"3. Números, precios y cuentas", "Cobros, propinas y turnos"},
    {"4. Verbos esenciales y presente", "Acciones diarias de trabajo"},
    {"5. Restaurante, vinos y cócteles", "Maridajes y upselling"},
    {"6. Pasado y futuro práctico", "Contar tu turno y planes"},
    {"7. Quejas y trato VIP", "Resolver demoras con elegancia"},
    {"8. Fluidez y examen", "Hablar natural y evaluación"}
  };

  private static final String[][] COCKTAILS_30 = {
    {"Negroni", "30ml Gin, 30ml Campari, 30ml Vermouth Rosso",
      "Stir · Rocks hielo grande", "Piel de naranja",
      "Would you like it with premium botanical gin?"},
    {"Aperol Spritz", "90ml Prosecco, 60ml Aperol, 30ml Soda",
      "Build · Copa de vino", "Media rodaja naranja",
      "Light and refreshing for sail-away!"},
    {"Espresso Martini", "50ml Vodka, 30ml Licor café, 30ml Espresso",
      "Hard Shake · Martini fría", "3 granos de café",
      "Freshly pulled espresso with rich crema!"},
    {"Old Fashioned", "60ml Bourbon, 10ml Jarabe, 2 dashes Angostura",
      "Stir · Rocks hielo grande", "Piel naranja y cereza",
      "Try it with small-batch bourbon!"},
    {"Margarita", "50ml Tequila, 25ml Cointreau, 25ml Lima fresca",
      "Shake · Coupé o Rocks", "Borde sal + lima",
      "Upgrade to Reposado for a smoother finish!"},
    {"Mojito", "50ml Ron blanco, 25ml Lima, 20ml Jarabe, Menta",
      "Muddle + Build · Highball", "Rama menta + lima",
      "Freshly muddled mint, crisp and cool!"},
    {"Piña Colada", "50ml Ron blanco, 90ml Piña, 45ml Crema coco",
      "Blend/Shake · Hurricane", "Piña + cereza",
      "Classic tropical cruise favorite!"},
    {"Daiquiri Clásico", "60ml Ron blanco, 25ml Lima, 15ml Jarabe",
      "Hard Shake · Coupé fría", "Rueda fina lima",
      "Balanced, crisp and timeless!"},
    {"Cosmopolitan", "45ml Vodka Citron, 15ml Cointreau, 30ml Arándano",
      "Shake · Martini fría", "Twist naranja",
      "Elegant and zesty!"},
    {"Manhattan", "60ml Rye/Bourbon, 30ml Vermouth Rosso, Angostura",
      "Stir · Coupé fría", "Cereza Maraschino",
      "A bold classic served straight up!"},
    {"Whiskey Sour", "60ml Bourbon, 25ml Limón, 20ml Jarabe",
      "Dry Shake + Shake · Rocks", "Cereza + naranja",
      "Silky foam and balanced citrus!"},
    {"Dry Martini", "60ml Gin o Vodka, 10ml Vermouth Dry",
      "Stir · Martini fría", "Aceituna o twist limón",
      "Shaken or stirred, olive or twist?"},
    {"Moscow Mule", "50ml Vodka, 15ml Lima, Top Ginger Beer",
      "Build · Taza de cobre", "Lima + menta",
      "Spicy ginger in an ice-cold copper mug!"},
    {"Dark 'n' Stormy", "60ml Ron oscuro, 15ml Lima, Top Ginger Beer",
      "Float ron · Highball", "Gajo de lima",
      "Rich dark rum floating over ginger beer!"},
    {"Mai Tai", "60ml Rones, 15ml Curaçao, 15ml Orgeat, 25ml Lima",
      "Shake · Rocks hielo picado", "Menta + lima",
      "Authentic Tiki with almond orgeat!"},
    {"Long Island Iced Tea", "15ml c/u: Vodka, Gin, Ron, Tequila, Triple Sec",
      "Build · Highball + Cola", "Gajo de limón",
      "Strong, smooth and refreshing!"},
    {"Bloody Mary", "50ml Vodka, 100ml Tomate, 15ml Limón, Especias",
      "Roll · Highball", "Apio + aceituna",
      "How spicy would you like it today?"},
    {"Mimosa", "75ml Prosecco/Champagne, 75ml Naranja fresco",
      "Build · Flauta", "Twist naranja",
      "Perfect morning sparkle!"},
    {"Bellini", "100ml Prosecco, 50ml Puré durazno blanco",
      "Build suave · Flauta", "Lámina durazno",
      "Venetian classic with white peach!"},
    {"Caipirinha", "60ml Cachaça, 1/2 Lima, 2 cdtas Azúcar",
      "Muddle + Build · Rocks", "Hielo picado",
      "Authentic Brazilian classic!"},
    {"Paloma", "50ml Tequila, 15ml Lima, Top Soda pomelo",
      "Build · Highball", "Sal + pomelo",
      "Crisp grapefruit and agave!"},
    {"Gin Tonic Premium", "50ml Gin, 150ml Tónica premium fría",
      "Build suave · Copa Balón", "Botánicos / Lima",
      "Shall we pair it with Mediterranean tonic?"},
    {"French 75", "30ml Gin, 15ml Limón, 15ml Jarabe, Top Champagne",
      "Shake + Top · Flauta", "Twist limón",
      "Sparkling, bright and celebratory!"},
    {"Amaretto Sour", "45ml Amaretto, 15ml Bourbon, 25ml Limón",
      "Shake · Rocks", "Cereza + naranja",
      "Sweet almond with crisp citrus!"},
    {"Cuba Libre", "50ml Ron añejo, 15ml Lima, Top Cola",
      "Build · Highball", "Gajo de lima",
      "Classic rum and cola with fresh lime!"},
    {"Tequila Sunrise", "50ml Tequila, 100ml Naranja, 15ml Granadina",
      "Build + Sink · Highball", "Naranja + cereza",
      "Beautiful sunrise layers!"},
    {"Sex on the Beach", "45ml Vodka, 20ml Durazno, Naranja, Arándano",
      "Build/Shake · Highball", "Naranja + cereza",
      "Fruity, sweet and easy to drink!"},
    {"Bramble", "50ml Gin, 25ml Limón, 15ml Jarabe, Crème de Mûre",
      "Shake + Drizzle · Rocks", "Mora + limón",
      "Fresh blackberry drizzle over citrus gin!"},
    {"Boulevardier", "45ml Bourbon, 30ml Campari, 30ml Vermouth Rosso",
      "Stir · Rocks hielo grande", "Twist naranja",
      "Like a Negroni, warmer with bourbon!"},
    {"Virgin Mojito", "25ml Lima, 20ml Jarabe, Menta, Top Soda",
      "Muddle + Build · Highball", "Menta + lima",
      "Zero-proof, crisp and refreshing!"}
  };

  private static final String[][] VERBS_IT_DAILY = {
    {"essere", "ser / estar", "io sono, tu sei, lui è",
      "sono stato/a", "ero, eri", "sarò, sarai"},
    {"avere", "tener", "io ho, tu hai, lui ha",
      "ho avuto", "avevo, avevi", "avrò, avrai"},
    {"servire", "servir / atender", "io servo, tu servi, lui serve",
      "ho servito", "servivo", "servirò"},
    {"preparare", "preparar cóctel", "io preparo, tu prepari",
      "ho preparato", "preparavo", "preparerò"},
    {"versare", "verter bebida", "io verso, tu versi",
      "ho versato", "versavo", "verserò"},
    {"pulire", "limpiar la barra", "io pulisco, tu pulisci",
      "ho pulito", "pulivo", "pulirò"},
    {"portare", "traer / llevar", "io porto, tu porti",
      "ho portato", "portavo", "porterò"},
    {"bere", "beber", "io bevo, tu bevi, lui beve",
      "ho bevuto", "bevevo", "berrò"}
  };

  private static final String[][] VERBS_IT_GENERAL = {
    {"andare", "ir", "io vado, tu vai, lui va",
      "sono andato/a", "andavo", "andrò"},
    {"venire", "venir", "io vengo, tu vieni, lui viene",
      "sono venuto/a", "venivo", "verrò"},
    {"capire", "entender", "io capisco, tu capisci",
      "ho capito", "capivo", "capirò"},
    {"partire", "partir / zarpar", "io parto, tu parti",
      "sono partito/a", "partivo", "partirò"}
  };

  private static final String[][] VERBS_EN_DAILY = {
    {"to serve", "servir / atender", "I serve, he/she serves",
      "served", "served", "will serve"},
    {"to pour", "verter bebida", "I pour, he/she pours",
      "poured", "poured", "will pour"},
    {"to shake", "agitar en coctelera", "I shake, he/she shakes",
      "shook", "shaken", "will shake"},
    {"to stir", "remover con cuchara", "I stir, he/she stirs",
      "stirred", "stirred", "will stir"},
    {"to garnish", "decorar bebida", "I garnish, he/she garnishes",
      "garnished", "garnished", "will garnish"},
    {"to restock", "reponer barra", "I restock, he/she restocks",
      "restocked", "restocked", "will restock"},
    {"to clean", "limpiar", "I clean, he/she cleans",
      "cleaned", "cleaned", "will clean"}
  };

  private static final String[][] VERBS_EN_GENERAL = {
    {"to understand", "entender", "I understand",
      "understood", "understood", "will understand"},
    {"to recommend", "recomendar", "I recommend",
      "recommended", "recommended", "will recommend"},
    {"to bring", "traer", "I bring, he/she brings",
      "brought", "brought", "will bring"}
  };

  private static final String[][] VERBS_FR_DAILY = {
    {"être", "ser / estar", "je suis, tu es, il est",
      "j'ai été", "j'étais", "je serai"},
    {"servir", "servir / atender", "je sers, tu sers, il sert",
      "j'ai servi", "je servais", "je servirai"},
    {"préparer", "preparar", "je prépare, tu prépares",
      "j'ai préparé", "je préparais", "je préparerai"},
    {"nettoyer", "limpiar", "je nettoie, tu nettoies",
      "j'ai nettoyé", "je nettoyais", "je nettoierai"}
  };

  private static final String[][] VERBS_FR_GENERAL = {
    {"aller", "ir", "je vais, tu vas, il va",
      "je suis allé", "j'allais", "j'irai"},
    {"comprendre", "entender", "je comprends",
      "j'ai compris", "je comprenais", "je comprendrai"}
  };

  private static final String[][] VERBS_PT_DAILY = {
    {"ser", "ser", "eu sou, você é, nós somos",
      "eu fui", "eu era", "eu serei"},
    {"servir", "servir / atender", "eu sirvo, você serve",
      "eu servi", "eu servia", "eu servirei"},
    {"preparar", "preparar", "eu preparo, você prepara",
      "eu preparei", "eu preparava", "eu prepararei"}
  };

  private static final String[][] VERBS_PT_GENERAL = {
    {"entender", "entender", "eu entendo, você entende",
      "eu entendi", "eu entendia", "eu entenderei"}
  };

  private static final String[][] VERBS_DE_DAILY = {
    {"sein", "ser / estar", "ich bin, du bist, er ist",
      "ich bin gewesen", "ich war", "ich werde sein"},
    {"servieren", "servir / atender", "ich serviere, du servierst",
      "ich habe serviert", "ich servierte", "ich werde servieren"},
    {"putzen", "limpiar", "ich putze, du putzt",
      "ich habe geputzt", "ich putzte", "ich werde putzen"}
  };

  private static final String[][] VERBS_DE_GENERAL = {
    {"verstehen", "entender", "ich verstehe, du verstehst",
      "ich habe verstanden", "ich verstand", "ich werde verstehen"}
  };

  private static final String[][] VERBS_ID_DAILY = {
    {"bekerja", "trabajar", "saya bekerja",
      "sudah bekerja", "sedang bekerja", "akan bekerja"},
    {"melayani", "servir / atender", "saya melayani",
      "sudah melayani", "sedang melayani", "akan melayani"},
    {"menuang", "verter bebida", "saya menuang",
      "sudah menuang", "sedang menuang", "akan menuang"},
    {"membersihkan", "limpiar la barra", "saya membersihkan",
      "sudah membersihkan", "sedang membersihkan", "akan membersihkan"},
    {"membantu", "ayudar", "saya membantu",
      "sudah membantu", "sedang membantu", "akan membantu"}
  };

  private static final String[][] VERBS_ID_GENERAL = {
    {"belajar", "estudiar", "saya belajar",
      "sudah belajar", "sedang belajar", "akan belajar"},
    {"mengerti", "entender", "saya mengerti",
      "sudah mengerti", "sedang mengerti", "akan mengerti"}
  };

  private static final String[][] VERBS_TL_DAILY = {
    {"magtrabaho", "trabajar", "nagtatrabaho ako",
      "nagtrabaho ako", "nagtatrabaho", "magtatrabaho ako"},
    {"magsilbi", "servir / atender", "nagsisilbi ako",
      "nagsilbi ako", "nagsisilbi", "magsisilbi ako"},
    {"maglinis", "limpiar la barra", "naglilinis ako",
      "naglinis ako", "naglilinis", "maglilinis ako"},
    {"magdala", "traer / llevar", "nagdadala ako",
      "nagdala ako", "nagdadala", "magdadala ako"},
    {"tumulong", "ayudar", "tumutulong ako",
      "tumulong ako", "tumutulong", "tutulong ako"}
  };

  private static final String[][] VERBS_TL_GENERAL = {
    {"mag-aral", "estudiar", "nag-aaral ako",
      "nag-aaral ako", "nag-aaral", "mag-aaral ako"},
    {"umintindi", "entender", "umiintindi ako",
      "umintindi ako", "umiintindi", "iintindi ako"}
  };

  private static final String[][] FALSE_FRIENDS = {
    {"subito (IT)", "enseguida", "NO significa repentino"},
    {"burro (IT)", "mantequilla", "NO significa animal burro"},
    {"vaso (IT)", "florero", "Vaso de beber es 'bicchiere'"},
    {"embarrassed (EN)", "avergonzado", "NO significa embarazada"},
    {"actually (EN)", "en realidad", "NO significa actualmente"},
    {"demander (FR)", "preguntar / pedir", "NO significa demandar"}
  };

  private static int themeIdx(MainActivity a) {
    int t = a.prefs.getInt(THEME_KEY, 0);
    return (t >= 0 && t < THEME_NAMES.length) ? t : 0;
  }

  private static int bgMain(MainActivity a)  { return BG_MAIN[themeIdx(a)]; }
  private static int bgCard(MainActivity a)  { return BG_CARD[themeIdx(a)]; }
  private static int bgBadge(MainActivity a) { return BG_BADGE[themeIdx(a)]; }
  private static int accent(MainActivity a)  { return ACCENT[themeIdx(a)]; }
  private static int muted(MainActivity a)   { return MUTED[themeIdx(a)]; }

  public static int getActiveLang(MainActivity a) {
    int l = a.prefs.getInt(LANG_KEY, 1);
    return (l >= 0 && l < LANG_CODES.length) ? l : 1;
  }

  public static void setActiveLang(MainActivity a, int idx) {
    int safe = (idx >= 0 && idx < LANG_CODES.length) ? idx : 1;
    a.prefs.edit().putInt(LANG_KEY, safe).apply();
    ensureRoomForLang(a, safe, 3);
    refreshLangFabBadge(a);
  }

  // [CAMBIO] Nivel por idioma
  private static String getLevel(MainActivity a) {
    int l = getActiveLang(a);
    String v = a.prefs.getString(levelKeyFor(l), null);
    if (v == null) v = a.prefs.getString(LEVEL_KEY, "A2");
    return v;
  }

  private static String getLevelFor(MainActivity a, int langIdx) {
    String v = a.prefs.getString(levelKeyFor(langIdx), null);
    if (v == null) v = a.prefs.getString(LEVEL_KEY, "A2");
    return v;
  }

  private static void safeRun(MainActivity a, Runnable r) {
    try {
      r.run();
    } catch (Throwable t) {
      try { a.toast("Error: " + t.getMessage()); } catch (Throwable ig) {}
    }
  }

  static GradientDrawable roundBg(MainActivity a, int fill, int stroke, int r) {
    GradientDrawable gd = new GradientDrawable();
    gd.setShape(GradientDrawable.RECTANGLE);
    gd.setColor(fill);
    gd.setCornerRadius(a.dp(r));
    if (stroke != 0) gd.setStroke(Math.max(1, a.dp(1)), stroke);
    return gd;
  }

  static LinearLayout.LayoutParams rowGap(MainActivity a, int dpBottom) {
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.setMargins(0, 0, 0, a.dp(dpBottom));
    return lp;
  }

  static LinearLayout dialogHeader(MainActivity a, String tag, String title) {
    LinearLayout root = new LinearLayout(a);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(a.dp(16), a.dp(14), a.dp(16), a.dp(10));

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
        w.setBackgroundDrawable(
          roundBg(a, bgMain(a), accent(a) & 0x55FFFFFF, 22));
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
    et.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 12));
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
    tile.setPadding(a.dp(12), a.dp(11), a.dp(12), a.dp(11));
    tile.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 14));
    tile.setOnClickListener(v -> { if (fn != null) fn.run(); });

    TextView ic = new TextView(a);
    ic.setText(icon);
    ic.setTextColor(accent(a));
    ic.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
    ic.setTypeface(Typeface.DEFAULT_BOLD);
    tile.addView(ic);

    TextView t = new TextView(a);
    t.setText(title);
    t.setTextColor(INK);
    t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
    t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
    tlp.setMargins(0, a.dp(4), 0, a.dp(2));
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
    lpL.setMarginEnd(a.dp(4));
    LinearLayout.LayoutParams lpR = new LinearLayout.LayoutParams(0, -1, 1f);
    lpR.setMarginStart(a.dp(4));
    row.addView(left, lpL);
    row.addView(right, lpR);
    return row;
  }

  static View buildOptionRow(
      MainActivity a, String badge, String title, String sub, Runnable fn) {
    LinearLayout row = new LinearLayout(a);
    row.setOrientation(LinearLayout.HORIZONTAL);
    row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(a.dp(11), a.dp(10), a.dp(11), a.dp(10));
    row.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 14));
    row.setOnClickListener(v -> { if (fn != null) fn.run(); });

    TextView b = new TextView(a);
    b.setText(badge);
    b.setGravity(Gravity.CENTER);
    b.setTextColor(accent(a));
    b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
    b.setTypeface(Typeface.DEFAULT_BOLD);
    b.setBackground(roundBg(a, bgBadge(a), 0, 10));
    LinearLayout.LayoutParams blp =
      new LinearLayout.LayoutParams(a.dp(34), a.dp(34));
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
    arr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
    row.addView(arr);
    return row;
  }

  static TextView chipBtn(
      MainActivity a, String text, boolean primary, Runnable fn) {
    TextView tv = new TextView(a);
    tv.setText(text);
    tv.setGravity(Gravity.CENTER);
    tv.setTextColor(primary ? 0xFF0A0D12 : INK);
    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.8f);
    tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    tv.setPadding(a.dp(11), a.dp(7), a.dp(11), a.dp(7));
    int fill = primary ? accent(a) : bgCard(a);
    int stroke = primary ? 0 : (accent(a) & 0x66FFFFFF);
    tv.setBackground(roundBg(a, fill, stroke, 999));
    tv.setOnClickListener(v -> { if (fn != null) fn.run(); });
    return tv;
  }

  private static View buildStatPill(MainActivity a, String val, String lbl) {
    LinearLayout box = new LinearLayout(a);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setGravity(Gravity.CENTER);
    box.setPadding(a.dp(6), a.dp(7), a.dp(6), a.dp(7));
    box.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 12));

    TextView v = new TextView(a);
    v.setText(val);
    v.setTextColor(accent(a));
    v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
    v.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    v.setSingleLine(true);
    box.addView(v);

    TextView l = new TextView(a);
    l.setText(lbl);
    l.setTextColor(muted(a));
    l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
    box.addView(l);
    return box;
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

      // [CAMBIO] Siempre mostrar selector de idioma al abrir la app (una vez por sesión)
      if (!launchPromptShown) {
        launchPromptShown = true;
        UI.postDelayed(() -> openLaunchLanguageWindow(a), 250L);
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
      String tutorLbl = LANG_FLAGS[curL] + " " + LANG_TUTORS[curL];
      TextView btnFree = chipBtn(
        a, tutorLbl, true, () -> openFreeAiHub(a));
      btnFree.setPadding(a.dp(11), a.dp(8), a.dp(11), a.dp(8));
      LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-2, -2);
      lp1.setMarginEnd(a.dp(6));
      bar.addView(btnFree, lp1);

      String lTxt = LANG_FLAGS[curL] + " " + LANG_CODES[curL];
      TextView btnLang = chipBtn(
        a, lTxt, false, () -> openLanguageSelector(a, () -> openHub(a, "")));
      btnLang.setTag(LANG_FAB_TAG);
      btnLang.setPadding(a.dp(11), a.dp(8), a.dp(11), a.dp(8));
      btnLang.setBackground(roundBg(a, bgBadge(a), accent(a), 999));
      LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-2, -2);
      lp2.setMarginEnd(a.dp(6));
      bar.addView(btnLang, lp2);

      TextView btnHub = chipBtn(
        a, "Plan · Estudio", false, () -> openHub(a, ""));
      btnHub.setPadding(a.dp(11), a.dp(8), a.dp(11), a.dp(8));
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

  // [CAMBIO] Selector obligatorio al abrir: sin "Cerrar", solo eliges idioma y entras a SU ventana
  public static void openLaunchLanguageWindow(MainActivity a) {
    safeRun(a, () -> {
      ScrollView scroll = new ScrollView(a);
      LinearLayout root = dialogHeader(
        a, "SELECCIONA TU IDIOMA · VENTANA PROPIA",
        "¿Qué idioma quieres estudiar hoy?");

      TextView hint = new TextView(a);
      hint.setText("Cada idioma tiene su propia profesora, cursos A1-C2, verbos, pizarrón, progreso y flashcards independientes. Puedes cambiarlo después desde cualquier pantalla.");
      hint.setTextColor(muted(a));
      hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
      root.addView(hint, rowGap(a, 10));

      final AlertDialog[] holder = new AlertDialog[1];
      int cur = getActiveLang(a);

      for (int i = 0; i < LANG_CODES.length; i++) {
        final int idx = i;
        boolean active = (i == cur);
        String title = LANG_FLAGS[i] + " " + LANG_NAMES[i] + " · " + LANG_TUTORS[i];
        View row = buildOptionRow(a, LANG_CODES[i], title, LANG_DESCS[i], () -> {
          a.prefs.edit().putBoolean(LAUNCH_PICKED_KEY, true).apply();
          setActiveLang(a, idx);
          if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss();
          a.toast("Ventana: " + LANG_FLAGS[idx] + " " + LANG_NAMES[idx]
            + " · " + LANG_TUTORS[idx]);
          // [CAMBIO] Abrimos SIEMPRE la ventana completa del idioma elegido
          openHubInternal(a, "", 0);
        });
        row.setBackground(roundBg(
          a, active ? bgBadge(a) : bgCard(a),
          active ? accent(a) : STROKE_SUBTLE, 16));
        root.addView(row, rowGap(a, 7));
      }

      scroll.addView(root);
      AlertDialog d = new AlertDialog.Builder(a)
        .setCancelable(false) // [CAMBIO] No se puede cerrar sin elegir
        .create();
      holder[0] = d;
      styleDialogWindow(a, d, scroll);
    });
  }

  private static void attachHomeLangBar(MainActivity a, ViewGroup root) {
    try {
      if (root.findViewWithTag(HOME_BAR_TAG) != null) return;

      HorizontalScrollView scroll = new HorizontalScrollView(a);
      scroll.setTag(HOME_BAR_TAG);
      scroll.setHorizontalScrollBarEnabled(false);
      scroll.setPadding(a.dp(12), a.dp(6), a.dp(12), a.dp(6));

      LinearLayout strip = new LinearLayout(a);
      strip.setOrientation(LinearLayout.HORIZONTAL);
      strip.setGravity(Gravity.CENTER_VERTICAL);

      int curL = getActiveLang(a);
      for (int i = 0; i < LANG_CODES.length; i++) {
        final int idx = i;
        boolean active = (i == curL);
        String label = LANG_FLAGS[i] + " " + LANG_NAMES[i];
        TextView chip = chipBtn(a, label, active, () -> {
          setActiveLang(a, idx);
          View old = root.findViewWithTag(HOME_BAR_TAG);
          if (old != null && old.getParent() instanceof ViewGroup) {
            ((ViewGroup) old.getParent()).removeView(old);
          }
          attachHomeLangBar(a, root);
          a.toast(LANG_FLAGS[idx] + " " + LANG_NAMES[idx] + " · " + LANG_TUTORS[idx]);
          openHubInternal(a, "", 0);
        });
        chip.setPadding(a.dp(12), a.dp(7), a.dp(12), a.dp(7));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
        clp.setMarginEnd(a.dp(6));
        strip.addView(chip, clp);
      }

      scroll.addView(strip);

      if (root instanceof FrameLayout) {
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
          -1, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        flp.setMargins(0, 0, 0, a.dp(74));
        root.addView(scroll, flp);
      } else {
        root.addView(scroll);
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
      attachStudioFab(a);
    } catch (Throwable ignored) {}
  }

  private static void refreshLangFabBadge(MainActivity a) {
    try {
      if (a == null || a.root == null) return;
      View v = a.root.findViewWithTag(LANG_FAB_TAG);
      if (v instanceof TextView) {
        int curL = getActiveLang(a);
        ((TextView) v).setText(LANG_FLAGS[curL] + " " + LANG_CODES[curL]);
      }
    } catch (Throwable ignored) {}
  }

  public static void openLanguageSelector(MainActivity a, Runnable onDone) {
    safeRun(a, () -> {
      ScrollView scroll = new ScrollView(a);
      LinearLayout root = dialogHeader(
        a, "VENTANA ACTIVA · " + getLevel(a), "Cambiar idioma y ventana");
      final AlertDialog[] holder = new AlertDialog[1];
      int cur = getActiveLang(a);

      for (int i = 0; i < LANG_CODES.length; i++) {
        final int idx = i;
        boolean active = (i == cur);
        String label = LANG_NAMES[i] + " · " + LANG_TUTORS[i]
          + (active ? " · Activo" : "");
        View row = buildOptionRow(
          a, LANG_CODES[i], label, LANG_DESCS[i], () -> {
            setActiveLang(a, idx);
            if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss();
            a.toast("Ventana: " + LANG_FLAGS[idx] + " " + LANG_NAMES[idx]);
            if (onDone != null) onDone.run();
          });
        row.setPadding(a.dp(13), a.dp(12), a.dp(13), a.dp(12));
        if (active) {
          row.setBackground(roundBg(a, bgBadge(a), accent(a), 16));
        } else {
          row.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 16));
        }
        root.addView(row, rowGap(a, 8));
      }

      scroll.addView(root);
      AlertDialog d = new AlertDialog.Builder(a)
        .setNeutralButton("Preguntar al abrir", (x, y) -> {
          a.prefs.edit().putBoolean(LAUNCH_PICKED_KEY, false).apply();
          a.toast("Se mostrará el selector al abrir");
        })
        .setNegativeButton("Cerrar", null).create();
      holder[0] = d;
      styleDialogWindow(a, d, scroll);
    });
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
      String name = (langIdx == 0) ? "IA Libre" : LANG_NAMES[langIdx];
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
      defaults.put(makeRoom("room_lang_0", "IA Libre", 0, 0));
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

  private static String buildPromptWithContext(
      int modeIdx, int langIdx, String level, String userMsg) {
    int safe = Math.max(0, Math.min(langIdx, LANG_NAMES.length - 1));
    String langName = LANG_NAMES[safe];
    String tutor = LANG_TUTORS[safe];
    String role;
    switch (modeIdx) {
      case 1:
        role = "[MODO CURSO " + langName.toUpperCase(Locale.ROOT) + " "
          + level + " · Profesora " + tutor + "] ";
        break;
      case 2:
        role = "[MODO BAR ATTENDANT / BAR BOY · " + langName + " "
          + level + " · " + tutor + "] ";
        break;
      case 3:
        role = "[PROFESORA " + tutor.toUpperCase(Locale.ROOT) + " DE "
          + langName.toUpperCase(Locale.ROOT) + " (" + level + ")] ";
        break;
      default:
        role = "[MODO IA LIBRE TIPO GEMINI · " + tutor + "] ";
        break;
    }
    return role + userMsg;
  }

  public static void openFreeAiHub(MainActivity a) {
    openFreeAiWithPreset(a, "");
  }

  private static void openFreeAiInRoom(
      MainActivity a, String roomName, int langIdx, int mode, String prompt) {
    createOrSelectRoom(a, roomName, langIdx, mode);
    openFreeAiWithPreset(a, prompt);
  }

  private static void openFreeAiWithPreset(MainActivity a, String preset) {
    safeRun(a, () -> {
      ensureRoomForLang(a, getActiveLang(a), 3);
      final JSONArray[] roomsRef = { loadFreeRooms(a) };
      final int[] roomIdx = { findActiveRoomIdx(a, roomsRef[0]) };
      JSONObject initRoom = roomsRef[0].optJSONObject(roomIdx[0]);
      final int[] modeIdx = {
        initRoom != null ? initRoom.optInt("mode", 0) : 0
      };

      LinearLayout outer = new LinearLayout(a);
      outer.setOrientation(LinearLayout.VERTICAL);
      outer.setPadding(a.dp(14), a.dp(12), a.dp(14), a.dp(10));

      LinearLayout topRow = new LinearLayout(a);
      topRow.setOrientation(LinearLayout.HORIZONTAL);
      topRow.setGravity(Gravity.CENTER_VERTICAL);
      LinearLayout head = new LinearLayout(a);
      head.setOrientation(LinearLayout.VERTICAL);

      int curL = getActiveLang(a);
      TextView tag = new TextView(a);
      tag.setText("VENTANA · " + LANG_NAMES[curL].toUpperCase(Locale.ROOT));
      tag.setTextColor(accent(a));
      tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
      tag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      head.addView(tag);

      TextView title = new TextView(a);
      title.setText(LANG_TUTORS[curL] + " · Chat Independiente");
      title.setTextColor(INK);
      title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
      title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      head.addView(title);
      topRow.addView(head, new LinearLayout.LayoutParams(0, -2, 1f));

      TextView langChip = chipBtn(
        a, LANG_FLAGS[curL] + " " + LANG_CODES[curL], false, () -> {});
      topRow.addView(langChip, new LinearLayout.LayoutParams(-2, -2));
      outer.addView(topRow, rowGap(a, 8));

      HorizontalScrollView roomScroll = new HorizontalScrollView(a);
      roomScroll.setHorizontalScrollBarEnabled(false);
      LinearLayout roomsBar = new LinearLayout(a);
      roomsBar.setOrientation(LinearLayout.HORIZONTAL);
      roomScroll.addView(roomsBar);
      outer.addView(roomScroll, rowGap(a, 8));

      LinearLayout modeRow = new LinearLayout(a);
      modeRow.setOrientation(LinearLayout.HORIZONTAL);
      modeRow.setPadding(a.dp(3), a.dp(3), a.dp(3), a.dp(3));
      modeRow.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 12));
      final TextView[] mBtns = new TextView[FREE_MODES.length];

      ScrollView chatScroll = new ScrollView(a);
      LinearLayout chatList = new LinearLayout(a);
      chatList.setOrientation(LinearLayout.VERTICAL);
      chatScroll.addView(chatList);

      LinearLayout comp = new LinearLayout(a);
      comp.setOrientation(LinearLayout.HORIZONTAL);
      comp.setGravity(Gravity.CENTER_VERTICAL);
      EditText input = styledInput(
        a, "Escribe a " + LANG_TUTORS[curL] + "...", preset);
      LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, -2, 1f);
      ilp.setMarginEnd(a.dp(6));
      comp.addView(input, ilp);

      final AlertDialog[] holder = new AlertDialog[1];
      final Runnable[] renderRooms = new Runnable[1];
      final Runnable[] renderMsgs = new Runnable[1];
      final Runnable[] refreshModes = new Runnable[1];

      refreshModes[0] = () -> {
        for (int i = 0; i < FREE_MODES.length; i++) {
          boolean on = (i == modeIdx[0]);
          mBtns[i].setTextColor(on ? 0xFF0A0D12 : muted(a));
          mBtns[i].setBackground(
            on ? roundBg(a, accent(a), 0, 9) : null);
        }
      };

      for (int i = 0; i < FREE_MODES.length; i++) {
        final int idx = i;
        TextView b = new TextView(a);
        b.setText(FREE_MODES[i]);
        b.setGravity(Gravity.CENTER);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        b.setPadding(a.dp(4), a.dp(7), a.dp(4), a.dp(7));
        b.setOnClickListener(v -> {
          modeIdx[0] = idx;
          try {
            JSONObject r = roomsRef[0].optJSONObject(roomIdx[0]);
            if (r != null) {
              r.put("mode", idx);
              saveFreeRooms(a, roomsRef[0]);
            }
          } catch (Throwable ignored) {}
          refreshModes[0].run();
        });
        mBtns[i] = b;
        modeRow.addView(b, new LinearLayout.LayoutParams(0, -2, 1f));
      }
      refreshModes[0].run();
      outer.addView(modeRow, rowGap(a, 8));

      renderMsgs[0] = () -> {
        chatList.removeAllViews();
        JSONObject r = roomsRef[0].optJSONObject(roomIdx[0]);
        if (r == null) return;
        int rL = Math.max(
          0, Math.min(r.optInt("lang", 0), LANG_CODES.length - 1));
        JSONArray msgs = r.optJSONArray("msgs");
        if (msgs == null || msgs.length() == 0) {
          TextView empty = new TextView(a);
          empty.setText("Ventana: " + LANG_FLAGS[rL] + " "
            + LANG_NAMES[rL] + " · " + LANG_TUTORS[rL]
            + "\n\n• Escribe abajo y toca Enviar.\n"
            + "• Historial separado por idioma.");
          empty.setTextColor(muted(a));
          empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
          empty.setPadding(a.dp(10), a.dp(12), a.dp(10), a.dp(12));
          empty.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 12));
          chatList.addView(empty);
          return;
        }
        for (int i = 0; i < msgs.length(); i++) {
          JSONObject m = msgs.optJSONObject(i);
          if (m == null) continue;
          String txt = m.optString("t");
          View row = buildOptionRow(
            a, LANG_FLAGS[rL], txt, "Toca para reenviar", () -> {
              if (holder[0] != null) holder[0].dismiss();
              a.ask(buildPromptWithContext(
                modeIdx[0], rL, getLevelFor(a, rL), txt));
            });
          chatList.addView(row, rowGap(a, 6));
        }
      };

      renderRooms[0] = () -> {
        roomsBar.removeAllViews();
        for (int i = 0; i < roomsRef[0].length(); i++) {
          final int idx = i;
          JSONObject r = roomsRef[0].optJSONObject(i);
          if (r == null) continue;
          boolean on = (i == roomIdx[0]);
          int rL = Math.max(
            0, Math.min(r.optInt("lang", 0), LANG_CODES.length - 1));
          String tabLabel = LANG_FLAGS[rL] + " " + r.optString("name");
          TextView tab = chipBtn(a, tabLabel, on, () -> {
            roomIdx[0] = idx;
            a.prefs.edit().putString(
              ACTIVE_ROOM_KEY, r.optString("id")).apply();
            modeIdx[0] = Math.max(
              0, Math.min(r.optInt("mode", 0), FREE_MODES.length - 1));
            a.prefs.edit().putInt(LANG_KEY, rL).apply();
            refreshLangFabBadge(a);
            tag.setText("VENTANA · " + LANG_NAMES[rL].toUpperCase(Locale.ROOT));
            title.setText(LANG_TUTORS[rL] + " · Chat Independiente");
            langChip.setText(LANG_FLAGS[rL] + " " + LANG_CODES[rL]);
            refreshModes[0].run();
            renderRooms[0].run();
            renderMsgs[0].run();
          });
          LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-2, -2);
          lp.setMarginEnd(a.dp(6));
          roomsBar.addView(tab, lp);
        }
        TextView addBtn = chipBtn(
          a, "+ Nueva", false, () -> openNewRoomDialog(a, () -> {
            roomsRef[0] = loadFreeRooms(a);
            roomIdx[0] = findActiveRoomIdx(a, roomsRef[0]);
            JSONObject sel = roomsRef[0].optJSONObject(roomIdx[0]);
            if (sel != null) {
              modeIdx[0] = sel.optInt("mode", 1);
              int selL = sel.optInt("lang", getActiveLang(a));
              a.prefs.edit().putInt(LANG_KEY, selL).apply();
              refreshLangFabBadge(a);
              tag.setText("VENTANA · " + LANG_NAMES[selL].toUpperCase(Locale.ROOT));
              title.setText(LANG_TUTORS[selL] + " · Chat Independiente");
              langChip.setText(LANG_FLAGS[selL] + " " + LANG_CODES[selL]);
            }
            refreshModes[0].run();
            renderRooms[0].run();
            renderMsgs[0].run();
          }));
        roomsBar.addView(addBtn);
      };

      langChip.setOnClickListener(v -> openLanguageSelector(a, () -> {
        int newL = getActiveLang(a);
        tag.setText("VENTANA · " + LANG_NAMES[newL].toUpperCase(Locale.ROOT));
        title.setText(LANG_TUTORS[newL] + " · Chat Independiente");
        langChip.setText(LANG_FLAGS[newL] + " " + LANG_CODES[newL]);
        roomsRef[0] = loadFreeRooms(a);
        roomIdx[0] = findActiveRoomIdx(a, roomsRef[0]);
        renderRooms[0].run();
        renderMsgs[0].run();
      }));

      TextView sendBtn = chipBtn(a, "Enviar", true, () -> {
        String txt = input.getText().toString().trim();
        if (txt.isEmpty()) {
          a.toast("Escribe tu pregunta primero");
          return;
        }
        int rL = getActiveLang(a);
        try {
          JSONObject r = roomsRef[0].optJSONObject(roomIdx[0]);
          if (r != null) {
            rL = r.optInt("lang", rL);
            JSONArray msgs = r.optJSONArray("msgs");
            if (msgs == null) {
              msgs = new JSONArray();
              r.put("msgs", msgs);
            }
            JSONObject entry = new JSONObject();
            entry.put("t", txt);
            msgs.put(entry);
            saveFreeRooms(a, roomsRef[0]);
          }
        } catch (Throwable ignored) {}
        recordActivity(a, 10);
        if (holder[0] != null) holder[0].dismiss();
        a.ask(buildPromptWithContext(modeIdx[0], rL, getLevelFor(a, rL), txt));
      });
      comp.addView(sendBtn);

      outer.addView(chatScroll, new LinearLayout.LayoutParams(-1, a.dp(240)));
      LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
      clp.setMargins(0, a.dp(8), 0, 0);
      outer.addView(comp, clp);

      renderRooms[0].run();
      renderMsgs[0].run();

      AlertDialog d = new AlertDialog.Builder(a)
        .setPositiveButton("Estudio " + LANG_CODES[curL], (x, y) -> openHub(a, ""))
        .setNeutralButton("Pizarrón", (x, y) -> openWhiteboard(a))
        .setNegativeButton("Cerrar", null)
        .create();
      holder[0] = d;
      styleDialogWindow(a, d, outer);
    });
  }

  private static void openNewRoomDialog(MainActivity a, Runnable onCreated) {
    LinearLayout box = dialogHeader(
      a, "NUEVA VENTANA", "Crear espacio independiente");
    EditText nameEt = styledInput(
      a, "Ej: Indonesio Bar, Filipino A1, Coctelería...", "");
    box.addView(nameEt, rowGap(a, 10));

    final int[] chosenLang = { getActiveLang(a) };
    HorizontalScrollView langScroll = new HorizontalScrollView(a);
    langScroll.setHorizontalScrollBarEnabled(false);
    LinearLayout langRow = new LinearLayout(a);
    langRow.setOrientation(LinearLayout.HORIZONTAL);
    final TextView[] lBtns = new TextView[LANG_CODES.length];
    Runnable refreshL = () -> {
      for (int i = 0; i < LANG_CODES.length; i++) {
        boolean on = (i == chosenLang[0]);
        lBtns[i].setTextColor(on ? 0xFF0A0D12 : INK);
        int fill = on ? accent(a) : bgCard(a);
        int st = on ? 0 : STROKE_SUBTLE;
        lBtns[i].setBackground(roundBg(a, fill, st, 999));
      }
    };
    for (int i = 0; i < LANG_CODES.length; i++) {
      final int idx = i;
      String lbl = LANG_FLAGS[i] + " " + LANG_NAMES[i];
      TextView b = chipBtn(a, lbl, false, () -> {
        chosenLang[0] = idx;
        refreshL.run();
      });
      lBtns[i] = b;
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
      lp.setMarginEnd(a.dp(5));
      langRow.addView(b, lp);
    }
    refreshL.run();
    langScroll.addView(langRow);
    box.addView(langScroll, rowGap(a, 8));

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Crear ventana", (x, y) -> {
        String name = nameEt.getText().toString().trim();
        if (name.isEmpty()) name = LANG_NAMES[chosenLang[0]];
        createOrSelectRoom(a, name, chosenLang[0], 1);
        a.toast("Ventana creada: " + name);
        if (onCreated != null) onCreated.run();
      })
      .setNegativeButton("Cancelar", null)
      .create();
    styleDialogWindow(a, d, box);
  }

  public static void openHub(MainActivity a, String selectedText) {
    openHubInternal(a, selectedText, 0);
  }

  private static void openHubInternal(
      MainActivity a, String selectedText, int initialTab) {
    safeRun(a, () -> {
      int langIdx = getActiveLang(a);
      String level = getLevelFor(a, langIdx);

      LinearLayout outer = new LinearLayout(a);
      outer.setOrientation(LinearLayout.VERTICAL);
      outer.setPadding(a.dp(14), a.dp(12), a.dp(14), a.dp(8));

      final AlertDialog[] holder = new AlertDialog[1];
      Runnable dismiss = () -> {
        if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss();
      };

      LinearLayout headRow = new LinearLayout(a);
      headRow.setOrientation(LinearLayout.HORIZONTAL);
      headRow.setGravity(Gravity.CENTER_VERTICAL);
      LinearLayout hCol = new LinearLayout(a);
      hCol.setOrientation(LinearLayout.VERTICAL);

      TextView hTag = new TextView(a);
      hTag.setText("VENTANA · " + LANG_NAMES[langIdx].toUpperCase(Locale.ROOT)
        + " · " + LANG_TUTORS[langIdx].toUpperCase(Locale.ROOT));
      hTag.setTextColor(accent(a));
      hTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
      hTag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      hCol.addView(hTag);

      TextView hTitle = new TextView(a);
      hTitle.setText(LANG_FLAGS[langIdx] + " " + LANG_NAMES[langIdx]);
      hTitle.setTextColor(INK);
      hTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
      hTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      hCol.addView(hTitle);
      headRow.addView(hCol, new LinearLayout.LayoutParams(0, -2, 1f));

      TextView langQuickBtn = chipBtn(a, "Cambiar ▾", false, () -> {
        dismiss.run();
        openLanguageSelector(
          a, () -> openHubInternal(a, selectedText, initialTab));
      });
      headRow.addView(langQuickBtn);
      outer.addView(headRow, rowGap(a, 6));

      HorizontalScrollView winStrip = new HorizontalScrollView(a);
      winStrip.setHorizontalScrollBarEnabled(false);
      LinearLayout winRow = new LinearLayout(a);
      winRow.setOrientation(LinearLayout.HORIZONTAL);
      for (int i = 0; i < LANG_CODES.length; i++) {
        final int idx = i;
        boolean on = (i == langIdx);
        TextView chip = chipBtn(
          a, LANG_FLAGS[i] + " " + LANG_CODES[i], on, () -> {
            setActiveLang(a, idx);
            dismiss.run();
            openHubInternal(a, selectedText, initialTab);
          });
        chip.setPadding(a.dp(10), a.dp(6), a.dp(10), a.dp(6));
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(-2, -2);
        wlp.setMarginEnd(a.dp(5));
        winRow.addView(chip, wlp);
      }
      winStrip.addView(winRow);
      outer.addView(winStrip, rowGap(a, 8));

      LinearLayout stats = new LinearLayout(a);
      stats.setOrientation(LinearLayout.HORIZONTAL);
      LinearLayout.LayoutParams s1 = new LinearLayout.LayoutParams(0, -2, 1f);
      s1.setMarginEnd(a.dp(5));
      LinearLayout.LayoutParams s2 = new LinearLayout.LayoutParams(0, -2, 1f);
      s2.setMarginEnd(a.dp(5));
      LinearLayout.LayoutParams s3 = new LinearLayout.LayoutParams(0, -2, 1f);

      // [CAMBIO] Estadísticas independientes por idioma
      String pLang = LANG_TUTORS[langIdx];
      String pXp = a.prefs.getInt(streakKeyFor(langIdx), 1) + "d · "
        + a.prefs.getInt(xpKeyFor(langIdx), 0) + " XP";
      stats.addView(buildStatPill(a, pLang, "Profesora"), s1);
      stats.addView(buildStatPill(a, pXp, "Progreso"), s2);
      stats.addView(buildStatPill(a, level, "Nivel"), s3);
      outer.addView(stats, rowGap(a, 8));

      String[] tabs = {"Plan", "Aprender", "Practicar", "Ajustes"};
      LinearLayout tabBar = new LinearLayout(a);
      tabBar.setOrientation(LinearLayout.HORIZONTAL);
      tabBar.setPadding(a.dp(3), a.dp(3), a.dp(3), a.dp(3));
      tabBar.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 12));
      final TextView[] tBtns = new TextView[4];

      ScrollView bodyScroll = new ScrollView(a);
      bodyScroll.setVerticalScrollBarEnabled(false);
      LinearLayout bodyContainer = new LinearLayout(a);
      bodyContainer.setOrientation(LinearLayout.VERTICAL);
      bodyScroll.addView(bodyContainer);

      final Runnable[] renderTab = new Runnable[4];
      final int[] curTab = { initialTab };

      Runnable updateTabUI = () -> {
        for (int i = 0; i < 4; i++) {
          boolean on = (i == curTab[0]);
          tBtns[i].setTextColor(on ? 0xFF0A0D12 : muted(a));
          tBtns[i].setBackground(
            on ? roundBg(a, accent(a), 0, 9) : null);
        }
        renderTab[curTab[0]].run();
      };

      for (int i = 0; i < 4; i++) {
        final int idx = i;
        TextView tb = new TextView(a);
        tb.setText(tabs[i]);
        tb.setGravity(Gravity.CENTER);
        tb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tb.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tb.setPadding(a.dp(4), a.dp(7), a.dp(4), a.dp(7));
        tb.setOnClickListener(v -> { curTab[0] = idx; updateTabUI.run(); });
        tBtns[i] = tb;
        tabBar.addView(tb, new LinearLayout.LayoutParams(0, -2, 1f));
      }
      outer.addView(tabBar, rowGap(a, 10));

      renderTab[0] = () -> {
        bodyContainer.removeAllViews();
        int curL = getActiveLang(a);

        View tDaily = buildGridTile(
          a, "★", "Lección del Día", DAILY_LESSONS[curL][0], () -> {
            dismiss.run();
            openDailyLesson(a);
          });
        View tBoard = buildGridTile(
          a, "✎", "Pizarrón " + LANG_CODES[curL], "Reglas y notas", () -> {
            dismiss.run();
            openWhiteboard(a);
          });
        bodyContainer.addView(buildTwoColRow(a, tDaily, tBoard), rowGap(a, 8));

        View chatRow = buildOptionRow(a, LANG_FLAGS[curL],
          "Hablar con " + LANG_TUTORS[curL],
          "Ventana independiente de " + LANG_NAMES[curL], () -> {
            dismiss.run();
            openFreeAiHub(a);
          });
        chatRow.setBackground(roundBg(a, bgBadge(a), accent(a), 14));
        bodyContainer.addView(chatRow, rowGap(a, 8));

        View createRow = buildOptionRow(a, "✦", "Crear Curso Planeado (A1–C2)",
          LANG_TUTORS[curL] + " arma un temario de 6 módulos", () -> {
            dismiss.run();
            openCustomCourseCreator(a);
          });
        bodyContainer.addView(createRow, rowGap(a, 8));

        for (int i = 0; i < COURSE_MODULES.length; i++) {
          final int mIdx = i;
          boolean done = a.prefs.getBoolean(
            "impara_mod_" + curL + "_" + i, false);
          String[] mod = COURSE_MODULES[i];
          String badge = done ? "✓" : String.valueOf(i + 1);
          View r = buildOptionRow(a, badge, mod[0], mod[1], () -> {
            dismiss.run();
            openModuleAction(a, curL, mIdx);
          });
          if (done) {
            r.setBackground(
              roundBg(a, bgBadge(a), accent(a) & 0x66FFFFFF, 14));
          }
          bodyContainer.addView(r, rowGap(a, 6));
        }
      };

      renderTab[1] = () -> {
        bodyContainer.removeAllViews();

        View tVerbs = buildGridTile(
          a, "V", "Verbos (7 Idiomas)", "Diarios, Bar y General", () -> {
            dismiss.run();
            openVerbConjugator(a);
          });
        View tBar = buildGridTile(
          a, "🍸", "Barboy Pro (30)", "Cócteles, oz/ml y VIP", () -> {
            dismiss.run();
            openBarProModule(a);
          });
        bodyContainer.addView(buildTwoColRow(a, tVerbs, tBar), rowGap(a, 8));

        View tFlash = buildGridTile(
          a, "♡", "Flashcards SRS", "Difícil · Bien · Fácil", () -> {
            dismiss.run();
            openFlashcardsSRS(a);
          });
        View tFalse = buildGridTile(
          a, "!", "Falsos Amigos", "Trampas comunes", () -> {
            dismiss.run();
            openFalseFriends(a);
          });
        bodyContainer.addView(buildTwoColRow(a, tFlash, tFalse), rowGap(a, 8));

        String dTitle = "Lección del Día · " + LANG_FLAGS[langIdx];
        bodyContainer.addView(buildOptionRow(
          a, "★", dTitle, DAILY_LESSONS[langIdx][0], () -> {
            dismiss.run();
            openDailyLesson(a);
          }), rowGap(a, 6));
      };

      renderTab[2] = () -> {
        bodyContainer.removeAllViews();

        View tFree = buildGridTile(
          a, "✦", "Ventanas IA Libre", LANG_TUTORS[langIdx] + " + Gemini", () -> {
            dismiss.run();
            openFreeAiHub(a);
          });
        View tShad = buildGridTile(
          a, "◎", "Shadowing", "Normal 1.0x y 0.75x", () -> {
            dismiss.run();
            openShadowingDialog(a);
          });
        bodyContainer.addView(buildTwoColRow(a, tFree, tShad), rowGap(a, 8));

        View tScen = buildGridTile(
          a, "🚢", "Escenarios Bar", "Rol VIP, quejas y stock", () -> {
            dismiss.run();
            openScenariosDialog(a);
          });
        View tCorr = buildGridTile(
          a, "✎", "Corrector IA", "Corrige tu frase ahora", () -> {
            dismiss.run();
            openCorrectorDialog(a);
          });
        bodyContainer.addView(buildTwoColRow(a, tScen, tCorr), rowGap(a, 8));
      };

      renderTab[3] = () -> {
        bodyContainer.removeAllViews();
        int curL = getActiveLang(a);
        bodyContainer.addView(buildOptionRow(
          a, LANG_FLAGS[curL], "Ventana activa: " + LANG_NAMES[curL],
          "Profesora: " + LANG_TUTORS[curL] + " · Cambiar idioma", () -> {
            dismiss.run();
            openLanguageSelector(
              a, () -> openHubInternal(a, selectedText, 3));
          }), rowGap(a, 7));

        bodyContainer.addView(buildOptionRow(
          a, level, "Nivel de curso: " + level,
          "Cambiar entre A1, A2, B1, B2, C1 y C2", () -> {
            dismiss.run();
            openLevelSelector(a, () -> openHubInternal(a, selectedText, 3));
          }), rowGap(a, 7));

        bodyContainer.addView(buildOptionRow(
          a, "◐", "Paleta 2026: " + THEME_NAMES[themeIdx(a)],
          "5 estilos profesionales 2026", () -> {
            dismiss.run();
            openThemeSelector(a, () -> openHubInternal(a, selectedText, 3));
          }), rowGap(a, 7));

        bodyContainer.addView(buildOptionRow(
          a, "▤", "Historial de conversaciones",
          "Guardar o cargar sesiones del chat", () -> {
            dismiss.run();
            openHistoryDialog(a);
          }), rowGap(a, 7));

        bodyContainer.addView(buildOptionRow(
          a, "⧉", "Respaldo de progreso (JSON)",
          "Copiar o restaurar tus flashcards y cursos", () -> {
            dismiss.run();
            openBackupDialog(a);
          }), rowGap(a, 0));
      };

      outer.addView(bodyScroll, new LinearLayout.LayoutParams(-1, a.dp(340)));
      updateTabUI.run();

      AlertDialog d = new AlertDialog.Builder(a)
        .setNegativeButton("Cerrar", null).create();
      holder[0] = d;
      styleDialogWindow(a, d, outer);
    });
  }

  private static void openDailyLesson(MainActivity a) {
    int l = getActiveLang(a);
    String[] d = DAILY_LESSONS[l];
    ScrollView scroll = new ScrollView(a);
    String hdr = "LECCIÓN DEL DÍA · " + LANG_FLAGS[l] + " " + LANG_NAMES[l];
    LinearLayout box = dialogHeader(a, hdr, d[0]);

    TextView rule = new TextView(a);
    rule.setText("CLAVE PRÁCTICA:\n" + d[1]);
    rule.setTextColor(INK);
    rule.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
    rule.setPadding(a.dp(11), a.dp(10), a.dp(11), a.dp(10));
    rule.setBackground(roundBg(a, bgBadge(a), accent(a) & 0x66FFFFFF, 12));
    box.addView(rule, rowGap(a, 8));

    box.addView(buildOptionRow(
      a, "▶", d[2], d[3] + "\nPronunciación: " + d[4],
      () -> speakInLanguage(a, d[2], l)), rowGap(a, 7));
    box.addView(buildOptionRow(
      a, "▶", d[5], d[6] + "\nPronunciación: " + d[7],
      () -> speakInLanguage(a, d[5], l)), rowGap(a, 8));

    scroll.addView(box);
    AlertDialog dialog = new AlertDialog.Builder(a)
      .setPositiveButton("Practicar con " + LANG_TUTORS[l], (x, y) -> {
        recordActivity(a, 20);
        String p = "Dame una práctica guiada de '" + d[0]
          + "' en " + LANG_NAMES[l] + " nivel " + getLevel(a);
        openFreeAiInRoom(a, LANG_NAMES[l], l, 3, p);
      })
      .setNeutralButton("Guardar frases", (x, y) -> {
        saveFlashcardDirect(a, d[2] + " — " + d[3]);
        saveFlashcardDirect(a, d[5] + " — " + d[6]);
      })
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, dialog, scroll);
  }

  private static void openWhiteboard(MainActivity a) {
    int l = getActiveLang(a);
    String key = "impara_board_lang_" + l;
    String saved = a.prefs.getString(key, DEFAULT_BOARDS[l]);

    ScrollView scroll = new ScrollView(a);
    String hdr = "PIZARRÓN · " + LANG_FLAGS[l] + " " + LANG_NAMES[l];
    LinearLayout box = dialogHeader(a, hdr, "Notas y Reglas Clave");
    EditText et = styledInput(a, "Escribe tus apuntes...", saved);
    et.setMinLines(6);
    et.setGravity(Gravity.TOP | Gravity.START);
    box.addView(et, rowGap(a, 8));
    scroll.addView(box);

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Guardar pizarrón", (x, y) -> {
        a.prefs.edit().putString(key, et.getText().toString()).apply();
        a.toast("Pizarrón guardado");
      })
      .setNeutralButton("Explicar con " + LANG_TUTORS[l], (x, y) -> {
        String p = "Explícame con ejemplos estas notas de "
          + LANG_NAMES[l] + ":\n" + et.getText().toString();
        openFreeAiInRoom(a, LANG_NAMES[l], l, 3, p);
      })
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, scroll);
  }

  private static void openModuleAction(
      MainActivity a, int langIdx, int modIdx) {
    String[] mod = COURSE_MODULES[modIdx];
    String langName = LANG_NAMES[langIdx];
    String tutor = LANG_TUTORS[langIdx];
    String level = getLevelFor(a, langIdx);
    String key = "impara_mod_" + langIdx + "_" + modIdx;
    boolean done = a.prefs.getBoolean(key, false);

    String hdr = LANG_FLAGS[langIdx] + " " + langName + " · " + level;
    LinearLayout root = dialogHeader(a, hdr, mod[0]);
    final AlertDialog[] holder = new AlertDialog[1];
    Runnable dismiss = () -> {
      if (holder[0] != null) holder[0].dismiss();
    };

    root.addView(buildOptionRow(
      a, "▶", "Tomar clase completa con " + tutor,
      "Explicación en español, 6 frases y diálogo", () -> {
        dismiss.run();
        String p = "Dame una clase completa del módulo '" + mod[0]
          + "' en " + langName + " nivel " + level
          + " con explicación en español y pronunciación.";
        openFreeAiInRoom(a, langName, langIdx, 1, p);
      }), rowGap(a, 7));

    root.addView(buildOptionRow(
      a, "✎", "Hacer 5 ejercicios prácticos",
      "Practica con corrección de " + tutor, () -> {
        dismiss.run();
        String p = "Prepara 5 ejercicios prácticos sobre '" + mod[0]
          + "' en " + langName + " nivel " + level + ".";
        openFreeAiInRoom(a, langName, langIdx, 1, p);
      }), rowGap(a, 7));

    String mTitle = done ? "Marcar pendiente" : "Completado (+25 XP)";
    root.addView(buildOptionRow(
      a, done ? "✓" : "○", mTitle,
      "Actualiza tu progreso en " + langName, () -> {
        a.prefs.edit().putBoolean(key, !done).apply();
        if (!done) recordActivityFor(a, langIdx, 25);
        dismiss.run();
        a.toast(!done ? "Módulo completado (+25 XP)" : "Marcado pendiente");
      }), rowGap(a, 0));

    AlertDialog d = new AlertDialog.Builder(a)
      .setNegativeButton("Cerrar", null).create();
    holder[0] = d;
    styleDialogWindow(a, d, root);
  }

  private static void openCustomCourseCreator(MainActivity a) {
    int curL = getActiveLang(a);
    LinearLayout box = dialogHeader(
      a, "CREADOR DE CURSOS A1–C2", "Diseña un curso con " + LANG_TUTORS[curL]);
    EditText topicEt = styledInput(
      a, "Ej: Inglés Bar Attendant, Indonesio Crucero...", "");
    box.addView(topicEt, rowGap(a, 10));

    final String[] chosenLvl = { getLevelFor(a, curL) };
    LinearLayout lvlRow = new LinearLayout(a);
    lvlRow.setOrientation(LinearLayout.HORIZONTAL);
    final TextView[] lBtns = new TextView[LEVELS_ALL.length];
    Runnable refresh = () -> {
      for (int i = 0; i < LEVELS_ALL.length; i++) {
        boolean on = LEVELS_ALL[i].equals(chosenLvl[0]);
        lBtns[i].setTextColor(on ? 0xFF0A0D12 : INK);
        int fill = on ? accent(a) : bgCard(a);
        int st = on ? 0 : STROKE_SUBTLE;
        lBtns[i].setBackground(roundBg(a, fill, st, 10));
      }
    };
    for (int i = 0; i < LEVELS_ALL.length; i++) {
      final String lv = LEVELS_ALL[i];
      TextView b = chipBtn(a, lv, false, () -> {
        chosenLvl[0] = lv;
        refresh.run();
      });
      lBtns[i] = b;
      LinearLayout.LayoutParams lp =
        new LinearLayout.LayoutParams(0, -2, 1f);
      if (i < LEVELS_ALL.length - 1) lp.setMarginEnd(a.dp(4));
      lvlRow.addView(b, lp);
    }
    refresh.run();
    box.addView(lvlRow, rowGap(a, 6));

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Crear curso", (x, y) -> {
        String topic = topicEt.getText().toString().trim();
        if (topic.isEmpty()) {
          a.toast("Escribe el tema del curso");
          return;
        }
        String p = "Créame un curso planeado de 6 módulos nivel "
          + chosenLvl[0] + " sobre '" + topic + "' ("
          + LANG_NAMES[curL] + ") y desarrolla la Lección 1.";
        openFreeAiInRoom(a, topic, curL, 1, p);
      })
      .setNegativeButton("Cancelar", null)
      .create();
    styleDialogWindow(a, d, box);
  }

  private static void openBarProModule(MainActivity a) {
    LinearLayout root = dialogHeader(
      a, "BAR ATTENDANT / BAR BOY PRO", "30 Cócteles de Crucero");
    EditText search = styledInput(
      a, "Buscar cóctel o destilado (Negroni, Gin)...", "");
    root.addView(search, rowGap(a, 8));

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
    render.run();
    search.addTextChangedListener(new TextWatcher() {
      public void beforeTextChanged(
        CharSequence s, int st, int c, int af) {}
      public void onTextChanged(
        CharSequence s, int st, int b, int c) { render.run(); }
      public void afterTextChanged(Editable s) {}
    });

    root.addView(scroll, new LinearLayout.LayoutParams(-1, a.dp(330)));
    AlertDialog d = new AlertDialog.Builder(a)
      .setNegativeButton("Cerrar", null).create();
    styleDialogWindow(a, d, root);
  }

  private static void showCocktailDetail(MainActivity a, String[] c) {
    ScrollView scroll = new ScrollView(a);
    LinearLayout box = dialogHeader(
      a, "RECETARIO OFFLINE · CRUCERO", c[0]);
    box.addView(buildOptionRow(
      a, "ml", "Receta exacta", c[1], null), rowGap(a, 6));
    box.addView(buildOptionRow(
      a, "⚙", "Técnica y copa", c[2], null), rowGap(a, 6));
    box.addView(buildOptionRow(
      a, "✦", "Garnish", c[3], null), rowGap(a, 6));
    box.addView(buildOptionRow(
      a, "▶", "Upselling VIP (Oír EN)", c[4],
      () -> speakInLanguage(a, c[4], 2)), rowGap(a, 0));
    scroll.addView(box);

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Practicar venta", (x, y) -> {
        int l = getActiveLang(a);
        String p = "Simula un cliente VIP y yo le ofrezco un "
          + c[0] + " en " + LANG_NAMES[l] + ".";
        openFreeAiInRoom(a, LANG_NAMES[l], l, 2, p);
      })
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, scroll);
  }

  private static String[][] getVerbList(int langIdx, boolean general) {
    switch (langIdx) {
      case 2: return general ? VERBS_EN_GENERAL : VERBS_EN_DAILY;
      case 3: return general ? VERBS_FR_GENERAL : VERBS_FR_DAILY;
      case 4: return general ? VERBS_PT_GENERAL : VERBS_PT_DAILY;
      case 5: return general ? VERBS_DE_GENERAL : VERBS_DE_DAILY;
      case 6: return general ? VERBS_ID_GENERAL : VERBS_ID_DAILY;
      case 7: return general ? VERBS_TL_GENERAL : VERBS_TL_DAILY;
      default: return general ? VERBS_IT_GENERAL : VERBS_IT_DAILY;
    }
  }

  private static void openVerbConjugator(MainActivity a) {
    int curLang = getActiveLang(a);
    final int[] verbLang = {
      (curLang >= 1 && curLang <= 7) ? curLang : 1
    };
    final boolean[] showGeneral = { false };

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
    modeRow.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 12));
    final TextView tabDaily = new TextView(a);
    final TextView tabGeneral = new TextView(a);

    EditText search = styledInput(
      a, "Buscar verbo (idioma o español)...", "");

    ScrollView scroll = new ScrollView(a);
    LinearLayout list = new LinearLayout(a);
    list.setOrientation(LinearLayout.VERTICAL);
    scroll.addView(list);

    final AlertDialog[] holder = new AlertDialog[1];
    Runnable dismiss = () -> {
      if (holder[0] != null) holder[0].dismiss();
    };

    final Runnable[] render = new Runnable[1];
    render[0] = () -> {
      for (int i = 0; i < 7; i++) {
        boolean on = (verbLang[0] == i + 1);
        lBtns[i].setTextColor(on ? 0xFF0A0D12 : INK);
        int fill = on ? accent(a) : bgCard(a);
        int st = on ? 0 : STROKE_SUBTLE;
        lBtns[i].setBackground(roundBg(a, fill, st, 999));
      }
      boolean gen = showGeneral[0];
      tabDaily.setTextColor(!gen ? 0xFF0A0D12 : muted(a));
      tabDaily.setBackground(!gen ? roundBg(a, accent(a), 0, 10) : null);
      tabGeneral.setTextColor(gen ? 0xFF0A0D12 : muted(a));
      tabGeneral.setBackground(gen ? roundBg(a, accent(a), 0, 10) : null);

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
        "Conjuga cualquier verbo offline", () -> {
          dismiss.run();
          String target = qRaw.isEmpty() ? "un verbo" : "'" + qRaw + "'";
          String prompt = "Conjuga completamente " + target + " en "
            + langName + " con pronunciación en español.";
          openFreeAiInRoom(a, langName, curL, 3, prompt);
        });
      aiRow.setBackground(roundBg(a, bgBadge(a), accent(a), 14));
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
  }

  private static void showVerbDetail(MainActivity a, String[] v, int langIdx) {
    recordActivityFor(a, langIdx, 5);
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
                    recordActivityFor(a, l, 10);
                    a.toast("Marcada como Dominada");
                  } catch (Throwable ignored) {}
                })
                .setNeutralButton("Bien (+5 XP)", (x, y) -> {
                  try {
                    c.put("box", 2);
                    a.prefs.edit().putString(FLASH_KEY, arr.toString()).apply();
                    recordActivityFor(a, l, 5);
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
        a, s[0], s[1], "Rol guiado con " + LANG_TUTORS[l], () -> {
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

  private static void openLevelSelector(MainActivity a, Runnable onDone) {
    LinearLayout box = dialogHeader(
      a, "NIVEL DE ESTUDIO · " + LANG_FLAGS[getActiveLang(a)],
      "Elige tu nivel para " + LANG_NAMES[getActiveLang(a)]);
    final AlertDialog[] holder = new AlertDialog[1];
    int curL = getActiveLang(a);
    String cur = getLevelFor(a, curL);
    for (String lv : LEVELS_ALL) {
      String lbl = "Nivel " + lv + (lv.equals(cur) ? " · Activo" : "");
      View r = buildOptionRow(
        a, lv, lbl, "Ajusta explicaciones y ejercicios", () -> {
          a.prefs.edit().putString(levelKeyFor(curL), lv).apply();
          if (holder[0] != null) holder[0].dismiss();
          a.toast("Nivel de " + LANG_NAMES[curL] + ": " + lv);
          if (onDone != null) onDone.run();
        });
      if (lv.equals(cur)) {
        r.setBackground(roundBg(a, bgBadge(a), accent(a), 14));
      }
      box.addView(r, rowGap(a, 6));
    }
    AlertDialog d = new AlertDialog.Builder(a)
      .setNegativeButton("Cerrar", null).create();
    holder[0] = d;
    styleDialogWindow(a, d, box);
  }

  private static void openThemeSelector(MainActivity a, Runnable onDone) {
    LinearLayout box = dialogHeader(
      a, "DISEÑO PREMIUM", "5 Paletas Profesionales 2026");
    final AlertDialog[] holder = new AlertDialog[1];
    int cur = themeIdx(a);
    for (int i = 0; i < THEME_NAMES.length; i++) {
      final int idx = i;
      String lbl = THEME_NAMES[i] + (i == cur ? " · Activa" : "");
      View r = buildOptionRow(a, "◐", lbl, THEME_DESCS[i], () -> {
        a.prefs.edit().putInt(THEME_KEY, idx).apply();
        rebuildStudioFab(a);
        if (holder[0] != null) holder[0].dismiss();
        a.toast("Paleta: " + THEME_NAMES[idx]);
        if (onDone != null) onDone.run();
      });
      if (i == cur) {
        r.setBackground(roundBg(a, bgBadge(a), accent(a), 14));
      }
      box.addView(r, rowGap(a, 6));
    }
    AlertDialog d = new AlertDialog.Builder(a)
      .setNegativeButton("Cerrar", null).create();
    holder[0] = d;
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
          bk.put("xp", a.prefs.getInt(xpKeyFor(getActiveLang(a)), 0));
          bk.put("streak", a.prefs.getInt(streakKeyFor(getActiveLang(a)), 1));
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
          int curL = getActiveLang(a);
          if (bk.has("xp")) ed.putInt(xpKeyFor(curL), bk.optInt("xp"));
          if (bk.has("streak")) ed.putInt(streakKeyFor(curL), bk.optInt("streak"));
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

  // [CAMBIO] Progreso guardado por idioma
  public static void recordActivity(MainActivity a, int gainedXp) {
    recordActivityFor(a, getActiveLang(a), gainedXp);
  }

  public static void recordActivityFor(MainActivity a, int langIdx, int gainedXp) {
    try {
      SharedPreferences prefs = a.prefs;
      int today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
      String lastKey = lastDayKeyFor(langIdx);
      String streakKey = streakKeyFor(langIdx);
      String xpKey = xpKeyFor(langIdx);
      int last = prefs.getInt(lastKey, -1);
      int streak = prefs.getInt(streakKey, 0);
      if (last != today) {
        streak = (last == today - 1) ? streak + 1 : 1;
        prefs.edit()
          .putInt(lastKey, today)
          .putInt(streakKey, streak)
          .apply();
      }
      int nextXp = prefs.getInt(xpKey, 0) + Math.max(0, gainedXp);
      prefs.edit().putInt(xpKey, nextXp).apply();
    } catch (Throwable ignored) {}
  }
}

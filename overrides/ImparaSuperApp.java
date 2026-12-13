package com.germansilva.italianomaestro;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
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
import java.util.Calendar;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * ImparaSuperApp Enterprise 2026
 * - Ventanas independientes por idioma/curso (sin tocar ni mezclar Italiano ni Gemma).
 * - Para TODOS los idiomas: Pizarrón, Lección del Día, Ruta A1-C2, Verbos Diarios & Bar, Lista General + IA.
 * - Módulo Pro de Bar Attendant / Bar Boy: 30 cócteles de crucero + Upselling VIP + Stock/Quejas.
 * - Flashcards Inteligentes (SRS: Difícil / Bien / Fácil) + Shadowing 1.0x/0.75x + 5 Paletas 2026.
 */
public final class ImparaSuperApp {
  private static final int INK = 0xFFFFFFFF;
  private static final int STROKE_SUBTLE = 0x22FFFFFF;
  private static final String FAB_TAG = "impara_studio_fab_bar_2026";
  private static final String LANG_FAB_TAG = "impara_studio_lang_chip";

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

  private static final Handler UI = new Handler(Looper.getMainLooper());
  private static TextToSpeech ttsEngine;
  private static boolean ttsReady = false;
  private static long lastSpeakTs = 0L;

  // ==================== 5 PALETAS ENTERPRISE 2026 ====================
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
  private static final int[] BG_MAIN  = { 0xFF0B0D12, 0xFF071316, 0xFF090B16, 0xFF14100E, 0xFF0A0C0E };
  private static final int[] BG_CARD  = { 0xFF141822, 0xFF0E2025, 0xFF12162A, 0xFF201916, 0xFF14181B };
  private static final int[] BG_BADGE = { 0xFF1E2433, 0xFF153038, 0xFF1B2140, 0xFF2D231F, 0xFF1E252A };
  private static final int[] ACCENT   = { 0xFFD8B26E, 0xFF2DD4BF, 0xFF818CF8, 0xFFD99B66, 0xFF34D399 };
  private static final int[] MUTED    = { 0xFF94A0B4, 0xFF82AEB6, 0xFF8E9AC2, 0xFFB09B8E, 0xFF8B9BAE };

  private static final String[] FREE_MODES = {"Libre", "Cursos", "Bar/Barco", "Profesora"};
  private static final String[] LEVELS_ALL = {"A1", "A2", "B1", "B2", "C1", "C2"};

  private static final String[] LANG_CODES = {"ES", "IT", "EN", "FR", "PT", "DE", "ID", "TL"};
  private static final String[] LANG_FLAGS = {"🇪🇸", "🇮🇹", "🇺🇸", "🇫🇷", "🇧🇷", "🇩🇪", "🇮🇩", "🇵🇭"};
  private static final String[] LANG_NAMES = {
    "Español", "Italiano", "Inglés", "Francés", "Portugués", "Alemán", "Indonesio", "Filipino"
  };
  private static final String[] LANG_DESCS = {
    "Asistente IA libre tipo Gemini, coctelería y apoyo a bordo",
    "Voz offline de Sofía, verbos, shadowing y conversación",
    "Bar Attendant / Bar Boy VIP, cruceros y trato internacional",
    "Hospitalidad, turismo y servicio de barra elegante",
    "Comunicación diaria, Brasil/Portugal y viajes",
    "Vocabulario práctico, servicio a bordo y estructura",
    "Bahasa Indonesia · Compañeros de barco, barra y día a día",
    "Tagalo / Filipino · Compañeros de crucero, bar y charla real"
  };

  // ==================== LECCIÓN DEL DÍA POR IDIOMA ====================
  // [Título, Regla clave en español, Frase 1, Traducción 1, Pronunciación 1, Frase 2, Traducción 2, Pronunciación 2]
  private static final String[][] DAILY_LESSONS = {
    {
      "Servicio VIP y Liderazgo en Barra",
      "Regla de oro: todo cóctel con cítricos o crema se agita (shake); todo cóctel de solo destilados y vermouth se revuelve (stir).",
      "¿Le gustaría probar nuestro Negroni clásico con piel de naranja fresca?",
      "Frase de upselling elegante en español",
      "Tono cálido, seguro y con sonrisa",
      "Enseguida le preparo una bebida más equilibrada a su gusto.",
      "Respuesta profesional ante una queja",
      "Nunca culpar al cliente; ofrecer solución inmediata"
    },
    {
      "Cortesía y Bar Italiano Real",
      "En italiano usa 'Desidera?' o 'Gradisce?' con clientes (nunca 'Vuoi?'). Para responder rápido usa 'Subito!'.",
      "Buonasera, cosa gradisce da bere stasera?",
      "Buenas noches, ¿qué le apetece beber esta noche?",
      "buo-na-sé-ra, kò-za gra-dì-she da bé-re sta-sé-ra",
      "Mi scusi per l'attesa, glielo preparo subito!",
      "Disculpe la espera, ¡se lo preparo enseguida!",
      "mi skù-zi per lat-té-za, lye-lo pre-pà-ro sù-bi-to"
    },
    {
      "5-Star Cruise Bar English (Bar Attendant)",
      "Usa siempre 'Certainly', 'My pleasure' y 'Would you care for...' en lugar de 'What do you want?'.",
      "Good evening! Would you care for a classic Negroni or a refreshing Spritz?",
      "¡Buenas noches! ¿Le apetece un Negroni clásico o un Spritz refrescante?",
      "gud ív-ning, wud yu ker for a klá-sik ne-gró-ni",
      "I will restock the ice and garnishes right away.",
      "Voy a reponer el hielo y los garnishes enseguida.",
      "ai wil ri-stók di áis and gár-ni-shez rait a-wéi"
    },
    {
      "Hospitalité & Service de Bar (Français)",
      "En francés SIEMPRE usa 'Vous' (usted) y 'Bonjour / Bonsoir' antes de cualquier pregunta.",
      "Bonsoir, que désirez-vous boire ce soir ?",
      "Buenas noches, ¿qué desea beber esta noche?",
      "bon-suár, ke de-zi-ré-vu buár se suár",
      "Avec glaçons ou sans glaçons, s'il vous plaît ?",
      "¿Con hielo o sin hielo, por favor?",
      "a-vék gla-són u san gla-són, sil vu ple"
    },
    {
      "Atendimento e Bar (Português)",
      "En portugués brasileño 'Por favor' y 'Pois não' (con gusto) abren todas las puertas.",
      "Boa noite! O que o senhor gostaria de beber?",
      "¡Buenas noches! ¿Qué le gustaría beber al señor?",
      "bó-a nói-chi, u ki u se-ñór gos-ta-rí-a yi be-bér",
      "Já preparo o seu drinque agora mesmo!",
      "¡Ya preparo su bebida ahora mismo!",
      "ya pre-pá-ru u séu drín-ki a-gó-ra méz-mu"
    },
    {
      "Barservice an Bord (Deutsch)",
      "Usa 'Sie' (usted) y 'Möchten Sie...' (¿Le gustaría...) para sonar educado y profesional.",
      "Guten Abend! Was möchten Sie gerne trinken?",
      "¡Buenas noches! ¿Qué le gustaría beber?",
      "gú-ten á-bent, vas mój-ten zi guér-ne trín-ken",
      "Einen Moment bitte, ich bringe es sofort.",
      "Un momento por favor, lo traigo enseguida.",
      "ái-nen mo-mént bí-te, ij brín-gue es zo-fórt"
    },
    {
      "Compañeros y Barra en Bahasa Indonesia",
      "El indonesio NO conjuga verbos por persona: pon 'saya' (yo) + verbo. 'Sudah' indica pasado y 'akan' futuro.",
      "Selamat pagi! Bisa bantu saya ambil es batu?",
      "¡Buenos días! ¿Puedes ayudarme a traer hielo?",
      "se-lá-mat pá-gui, bí-sa bán-tu sá-ya ám-bil es bá-tu",
      "Terima kasih banyak, bar sudah siap!",
      "¡Muchas gracias, la barra ya está lista!",
      "te-rí-ma ká-si bá-ñak, bar sú-da sí-ap"
    },
    {
      "Compañeros y Barra en Filipino (Tagalo)",
      "Agrega 'po' al final para mostrar respeto. ¡Muchas palabras vienen del español (yelo, baso, trabaho)!",
      "Magandang umaga po! Puwede bang patulong sa bar?",
      "¡Buenos días! ¿Me puedes ayudar en la barra?",
      "ma-gan-dáng u-má-ga po, pu-wé-de bang pa-tú-long sa bar",
      "Maraming salamat po, ingat sa shift!",
      "¡Muchas gracias, cuídate en el turno!",
      "ma-rá-ming sa-lá-mat po, í-ngat sa shift"
    }
  ];

  // ==================== PIZARRÓN POR DEFECTO POR IDIOMA ====================
  private static final String[] DEFAULT_BOARDS = {
    "• Regla de barra: Cítricos/crema = SHAKE | Solo alcohol = STIR\n• 1 oz = 30 ml | 1.5 oz = 45 ml | 2 oz = 60 ml\n• Prioridad Bar Boy: Hielo limpio, cristalería fría, garnish fresco, barra seca",
    "• 'Vorrei...' = Quisiera (más elegante que 'Voglio')\n• 'Con ghiaccio o liscio?' = ¿Con hielo o solo?\n• 'Subito!' = ¡Enseguida! | 'Bicchiere' = Vaso (NO 'vaso' = florero)",
    "• 'Neat' = Solo sin hielo | 'On the rocks' = Con hielo | 'Up' = Frío sin hielo en copa\n• '86' = Producto agotado | 'Behind!' = ¡Detrás! (seguridad en barra)\n• 'My pleasure!' = ¡Con mucho gusto!",
    "• 'Je voudrais...' = Quisiera | 'L'addition, s'il vous plaît' = La cuenta\n• 'Avec glaçons' = Con hielo | 'Sec' = Seco | 'Doux' = Dulce\n• 'De rien / Je vous en prie' = De nada",
    "• 'Com gelo / Sem gelo' = Con hielo / Sin hielo\n• 'Mais uma rodada?' = ¿Otra ronda?\n• 'Obrigado/a' = Gracias | 'De nada / Imagina' = De nada",
    "• 'Mit Eis / Ohne Eis' = Con hielo / Sin hielo\n• 'Die Rechnung, bitte' = La cuenta por favor\n• 'Sehr gerne!' = ¡Con mucho gusto!",
    "• 'Selamat pagi/siang/malam' = Buenos días/tardes/noches\n• 'Tolong bantu saya' = Por favor ayúdame | 'Es batu' = Hielo\n• 'Sudah siap!' = ¡Ya está listo! | 'Sama-sama' = De nada",
    "• 'Kumusta ka?' = ¿Cómo estás? | 'Ayos naman' = Todo bien\n• 'Kailangan ko ng yelo' = Necesito hielo | 'Trabaho' = Trabajo\n• 'Salamat po' = Gracias | 'Ingat!' = ¡Cuídate!"
  };

  // ==================== MÓDULOS DE PLAN DE ESTUDIOS (8 POR IDIOMA) ====================
  private static final String[][] COURSE_MODULES = {
    {"1. Saludos y hospitalidad real", "Presentaciones, cortesía VIP y primera impresión"},
    {"2. Bar Attendant / Bar Boy a bordo", "Pedidos, hielo, garnish, restock y trabajo en equipo"},
    {"3. Números, precios y cuentas", "Cobros, propinas, horarios de turno y cabina"},
    {"4. Verbos esenciales y presente", "Acciones diarias de trabajo y conversación"},
    {"5. Restaurante, vinos y coctelería", "Recomendar bebidas, maridajes y upselling"},
    {"6. Pasado y futuro práctico", "Contar tu turno, planes y metas a bordo"},
    {"7. Quejas, alergias y trato VIP", "Resolver demoras y cambios con elegancia"},
    {"8. Fluidez, modismos y examen", "Hablar natural y examen completo de tu nivel"}
  };

  // ==================== 30 CÓCTELES PRO DE CRUCERO (BAR ATTENDANT / BAR BOY) ====================
  // [Nombre, Receta (ml/oz), Técnica & Copa, Garnish, Upselling VIP (EN/IT)]
  private static final String[][] COCKTAILS_30 = {
    {"Negroni", "30ml Gin, 30ml Campari, 30ml Vermouth Rosso", "Stir · Rocks con hielo grande", "Piel de naranja (orange twist)", "Would you like it with premium botanical gin? / Lo preferisce con un gin premium?"},
    {"Aperol Spritz", "90ml Prosecco, 60ml Aperol, 30ml Soda", "Build · Copa de vino con hielo", "Media rodaja de naranja", "Light and refreshing for sail-away! / Fresco e leggero per l'aperitivo!"},
    {"Espresso Martini", "50ml Vodka, 30ml Licor café, 30ml Espresso frío, 10ml Jarabe", "Hard Shake · Copa Martini fría", "3 granos de café", "Freshly pulled espresso with rich crema! / Espresso fresco con crema vellutata!"},
    {"Old Fashioned", "60ml Bourbon/Rye, 10ml Jarabe o terrón, 2-3 dashes Angostura", "Stir · Rocks con hielo grande", "Piel de naranja y cereza", "Try it with small-batch bourbon! / Ottimo con un bourbon invecchiato!"},
    {"Margarita", "50ml Tequila 100% Agave, 25ml Cointreau, 25ml Lima fresca", "Shake · Coupé o Rocks", "Borde de sal + rueda de lima", "Upgrade to Reposado for a smoother finish! / Con Tequila Reposado è più morbido!"},
    {"Mojito", "50ml Ron blanco, 25ml Lima, 20ml Jarabe, 8-10 hojas menta, Soda", "Muddle suave + Build · Highball", "Rama de menta + gajo lima", "Freshly muddled mint, crisp and cool! / Menta fresca e lime, super rinfrescante!"},
    {"Piña Colada", "50ml Ron blanco, 90ml Jugo piña, 45ml Crema de coco", "Blend o Shake · Hurricane", "Triángulo piña + cereza", "Classic tropical cruise favorite! / Il classico tropicale della crociera!"},
    {"Daiquiri Clásico", "60ml Ron blanco, 25ml Lima fresca, 15ml Jarabe simple", "Hard Shake · Coupé fría", "Rueda fina de lima", "Balanced, crisp and timeless! / Equilibrato, secco e fresco!"},
    {"Cosmopolitan", "45ml Vodka Citron, 15ml Cointreau, 30ml Arándano, 15ml Lima", "Shake · Copa Martini fría", "Twist de naranja flameado", "Elegant and zesty! / Elegante e leggermente agrumato!"},
    {"Manhattan", "60ml Rye/Bourbon, 30ml Vermouth Rosso, 2 dashes Angostura", "Stir · Coupé fría", "Cereza Maraschino", "A bold classic served straight up! / Un grande classico servito in coppa!"},
    {"Whiskey Sour", "60ml Bourbon, 25ml Limón fresco, 20ml Jarabe (opc. clara)", "Dry Shake + Shake · Rocks", "Cereza + media naranja", "Silky foam and balanced citrus! / Schiuma setosa e gusto agrumato!"},
    {"Dry Martini", "60ml Gin o Vodka, 10ml Vermouth Dry", "Stir (o Shake si piden) · Martini", "Aceituna o twist de limón", "Shaken or stirred, olive or twist? / Con oliva o scorza di limone?"},
    {"Moscow Mule", "50ml Vodka, 15ml Lima fresca, Top Ginger Beer", "Build · Taza de cobre", "Rueda de lima + menta", "Spicy ginger and ice-cold copper mug! / Zenzero fresco e lime!"},
    {"Dark 'n' Stormy", "60ml Ron oscuro (Goslings), 15ml Lima, Top Ginger Beer", "Float ron arriba · Highball", "Gajo de lima", "Rich dark rum floating over ginger beer! / Rum scuro speziato con ginger beer!"},
    {"Mai Tai", "30ml Ron blanco, 30ml Ron añejo, 15ml Curaçao, 15ml Orgeat, 25ml Lima", "Shake · Rocks con hielo picado", "Menta + cáscara de lima", "Authentic Tiki with almond orgeat! / Vero stile Tiki con orzata di mandorle!"},
    {"Long Island Iced Tea", "15ml c/u: Vodka, Gin, Ron, Tequila, Triple Sec + 25ml Limón + Cola", "Build · Highball", "Gajo de limón", "Strong, smooth and refreshing! / Deciso ma molto scorrevole!"},
    {"Bloody Mary", "50ml Vodka, 100ml Jugo tomate, 15ml Limón, Worcestershire, Tabasco, Sal/Pimienta", "Roll (pasar entre vasos) · Highball", "Apio + aceituna + limón", "How spicy would you like it today? / Quanto lo preferisce piccante?"},
    {"Mimosa", "75ml Champagne/Prosecco, 75ml Jugo naranja fresco", "Build · Flauta", "Twist de naranja", "Perfect morning sparkle! / Perfetto per iniziare la giornata!"},
    {"Bellini", "100ml Prosecco, 50ml Puré de durazno blanco", "Build suave · Flauta", "Lámina de durazno", "Venetian classic with white peach! / Classico veneziano alla pesca bianca!"},
    {"Caipirinha", "60ml Cachaça, 1/2 Lima en cubos, 2 cdtas Azúcar", "Muddle + Build · Rocks", "Hielo picado", "Authentic Brazilian classic! / Autentico classico brasiliano!"},
    {"Paloma", "50ml Tequila, 15ml Lima, Top Soda de toronja/pomelo", "Build · Highball", "Borde sal + gajo toronja", "Crisp grapefruit and agave! / Pompelmo fresco e tequila!"},
    {"Gin Tonic Premium", "50ml Gin, 150ml Tónica premium fría", "Build suave · Copa Balón", "Botánicos / Lima / Pepino", "Shall we pair it with Mediterranean tonic? / Lo abbiniamo a una tonica premium?"},
    {"French 75", "30ml Gin, 15ml Limón, 15ml Jarabe, Top Champagne", "Shake base + Top · Flauta", "Twist de limón", "Sparkling, bright and celebratory! / Frizzante ed elegante!"},
    {"Amaretto Sour", "45ml Amaretto, 15ml Bourbon, 25ml Limón, 10ml Jarabe", "Shake · Rocks", "Cereza + naranja", "Sweet almond with a crisp citrus kick! / Mandorla dolce e limone fresco!"},
    {"Cuba Libre", "50ml Ron añejo, 15ml Lima fresca, Top Cola", "Build · Highball", "Gajo de lima", "Classic rum and cola with fresh lime! / Rum invecchiato, cola e lime fresco!"},
    {"Tequila Sunrise", "50ml Tequila, 100ml Jugo naranja, 15ml Granadina (al fondo)", "Build + Sink granadina · Highball", "Naranja + cereza", "Beautiful sunrise layers! / Colorato e fruttato!"},
    {"Sex on the Beach", "45ml Vodka, 20ml Licor durazno, 45ml Naranja, 45ml Arándano", "Build/Shake · Highball", "Naranja + cereza", "Fruity, sweet and easy to drink! / Fruttato, dolce e rinfrescante!"},
    {"Bramble", "50ml Gin, 25ml Limón, 15ml Jarabe, 15ml Crème de Mûre (arriba)", "Shake + Drizzle · Rocks hielo picado", "Mora fresca + limón", "Fresh blackberry drizzle over citrus gin! / Gin agli agrumi con crema di more!"},
    {"Boulevardier", "45ml Bourbon, 30ml Campari, 30ml Vermouth Rosso", "Stir · Rocks hielo grande", "Twist de naranja", "Like a Negroni, but warmer with bourbon! / Come un Negroni, ma con bourbon!"},
    {"Virgin Mojito (Mocktail)", "25ml Lima, 20ml Jarabe, 10 hojas menta, Top Soda/Ginger Ale", "Muddle suave + Build · Highball", "Menta fresca + lima", "Zero-proof, crisp and refreshing! / Analcolico freschissimo alla menta!"}
  };

  // ==================== VERBOS OFFLINE (7 IDIOMAS: DIARIOS & BAR + GENERAL) ====================
  private static final String[][] VERBS_IT_DAILY = {
    {"essere", "ser / estar", "io sono, tu sei, lui è, noi siamo", "sono stato/a", "ero, eri, era", "sarò, sarai, sarà"},
    {"avere", "tener / haber", "io ho, tu hai, lui ha, noi abbiamo", "ho avuto", "avevo, avevi, aveva", "avrò, avrai, avrà"},
    {"fare", "hacer", "io faccio, tu fai, lui fa, noi facciamo", "ho fatto", "facevo, facevi", "farò, farai"},
    {"servire", "servir / atender", "io servo, tu servi, lui serve", "ho servito", "servivo, servivi", "servirò, servirai"},
    {"preparare", "preparar cóctel", "io preparo, tu prepari, lui prepara", "ho preparato", "preparavo, preparavi", "preparerò"},
    {"versare", "verter bebida", "io verso, tu versi, lui versa", "ho versato", "versavo, versavi", "verserò"},
    {"mescolare", "mezclar / remover", "io mescolo, tu mescoli, lui mescola", "ho mescolato", "mescolavo", "mescolerò"},
    {"pulire", "limpiar la barra", "io pulisco, tu pulisci, lui pulisce", "ho pulito", "pulivo, pulivi", "pulirò"},
    {"portare", "traer / llevar", "io porto, tu porti, lui porta", "ho portato", "portavo, portavi", "porterò"},
    {"prendere", "tomar / pedir", "io prendo, tu prendi, lui prende", "ho preso", "prendevo, prendevi", "prenderò"},
    {"bere", "beber", "io bevo, tu bevi, lui beve", "ho bevuto", "bevevo, bevevi", "berrò, berrai"},
    {"mangiare", "comer", "io mangio, tu mangi, lui mangia", "ho mangiato", "mangiavo", "mangerò"},
    {"ordinare", "ordenar / pedir", "io ordino, tu ordini, lui ordina", "ho ordinato", "ordinavo", "ordinerò"},
    {"pagare", "pagar", "io pago, tu paghi, lui paga", "ho pagato", "pagavo, pagavi", "pagherò"},
    {"aiutare", "ayudar", "io aiuto, tu aiuti, lui aiuta", "ho aiutato", "aiutavo", "aiuterò"},
    {"parlare", "hablar", "io parlo, tu parli, lui parla", "ho parlato", "parlavo", "parlerò"},
    {"capire", "entender", "io capisco, tu capisci, lui capisce", "ho capito", "capivo", "capirò"},
    {"volere", "querer", "io voglio, tu vuoi, lui vuole", "ho voluto", "volevo", "vorrò"}
  };

  private static final String[][] VERBS_IT_GENERAL = {
    {"andare", "ir", "io vado, tu vai, lui va, noi andiamo", "sono andato/a", "andavo", "andrò"},
    {"venire", "venir", "io vengo, tu vieni, lui viene", "sono venuto/a", "venivo", "verrò"},
    {"vedere", "ver", "io vedo, tu vedi, lui vede", "ho visto", "vedevo", "vedrò"},
    {"sapere", "saber", "io so, tu sai, lui sa", "ho saputo", "sapevo", "saprò"},
    {"potere", "poder", "io posso, tu puoi, lui può", "ho potuto", "potevo", "potrò"},
    {"dovere", "deber", "io devo, tu devi, lui deve", "ho dovuto", "dovevo", "dovrò"},
    {"conoscere", "conocer", "io conosco, tu conosci, lui conosce", "ho conosciuto", "conoscevo", "conoscerò"},
    {"lavorare", "trabajar", "io lavoro, tu lavori, lui lavora", "ho lavorato", "lavoravo", "lavorerò"},
    {"aprire", "abrir", "io apro, tu apri, lui apre", "ho aperto", "aprivo", "aprirò"},
    {"chiudere", "cerrar", "io chiudo, tu chiudi, lui chiude", "ho chiuso", "chiudevo", "chiuderò"},
    {"aspettare", "esperar", "io aspetto, tu aspetti, lui aspetta", "ho aspettato", "aspettavo", "aspetterò"},
    {"cercare", "buscar", "io cerco, tu cerchi, lui cerca", "ho cercato", "cercavo", "cercherò"},
    {"trovare", "encontrar", "io trovo, tu trovi, lui trova", "ho trovato", "trovavo", "troverò"},
    {"scegliere", "elegir", "io scelgo, tu scegli, lui sceglie", "ho scelto", "sceglievo", "sceglierò"},
    {"finire", "terminar", "io finisco, tu finisci, lui finisce", "ho finito", "finivo", "finirò"},
    {"partire", "partir / zarpar", "io parto, tu parti, lui parte", "sono partito/a", "partivo", "partirò"}
  };

  private static final String[][] VERBS_EN_DAILY = {
    {"to be", "ser / estar", "I am, you are, he/she is", "was / were", "been", "will be"},
    {"to have", "tener", "I have, he/she has", "had", "had", "will have"},
    {"to serve", "servir / atender", "I serve, he/she serves", "served", "served", "will serve"},
    {"to pour", "verter bebida", "I pour, he/she pours", "poured", "poured", "will pour"},
    {"to mix", "mezclar cóctel", "I mix, he/she mixes", "mixed", "mixed", "will mix"},
    {"to shake", "agitar en coctelera", "I shake, he/she shakes", "shook", "shaken", "will shake"},
    {"to stir", "remover con cuchara", "I stir, he/she stirs", "stirred", "stirred", "will stir"},
    {"to garnish", "decorar bebida", "I garnish, he/she garnishes", "garnished", "garnished", "will garnish"},
    {"to restock", "reponer barra/stock", "I restock, he/she restocks", "restocked", "restocked", "will restock"},
    {"to clean", "limpiar", "I clean, he/she cleans", "cleaned", "cleaned", "will clean"},
    {"to wipe", "secar / pasar paño", "I wipe, he/she wipes", "wiped", "wiped", "will wipe"},
    {"to bring", "traer", "I bring, he/she brings", "brought", "brought", "will bring"},
    {"to assist", "asistir / atender", "I assist, he/she assists", "assisted", "assisted", "will assist"},
    {"to order", "pedir / ordenar", "I order, he/she orders", "ordered", "ordered", "will order"},
    {"to check", "revisar / cobrar", "I check, he/she checks", "checked", "checked", "will check"},
    {"to recommend", "recomendar", "I recommend, he/she recommends", "recommended", "recommended", "will recommend"}
  };

  private static final String[][] VERBS_EN_GENERAL = {
    {"to go", "ir", "I go, he/she goes", "went", "gone", "will go"},
    {"to come", "venir", "I come, he/she comes", "came", "come", "will come"},
    {"to see", "ver", "I see, he/she sees", "saw", "seen", "will see"},
    {"to know", "saber / conocer", "I know, he/she knows", "knew", "known", "will know"},
    {"to understand", "entender", "I understand, he/she understands", "understood", "understood", "will understand"},
    {"to speak", "hablar", "I speak, he/she speaks", "spoke", "spoken", "will speak"},
    {"to work", "trabajar", "I work, he/she works", "worked", "worked", "will work"},
    {"to open", "abrir", "I open, he/she opens", "opened", "opened", "will open"},
    {"to close", "cerrar", "I close, he/she closes", "closed", "closed", "will close"},
    {"to wait", "esperar", "I wait, he/she waits", "waited", "waited", "will wait"},
    {"to find", "encontrar", "I find, he/she finds", "found", "found", "will find"},
    {"to choose", "elegir", "I choose, he/she chooses", "chose", "chosen", "will choose"},
    {"to finish", "terminar", "I finish, he/she finishes", "finished", "finished", "will finish"},
    {"to learn", "aprender", "I learn, he/she learns", "learned", "learned", "will learn"}
  };

  private static final String[][] VERBS_FR_DAILY = {
    {"être", "ser / estar", "je suis, tu es, il est", "j'ai été", "j'étais", "je serai"},
    {"avoir", "tener", "j'ai, tu as, il a", "j'ai eu", "j'avais", "j'aurai"},
    {"servir", "servir / atender", "je sers, tu sers, il sert", "j'ai servi", "je servais", "je servirai"},
    {"préparer", "preparar", "je prépare, tu prépares", "j'ai préparé", "je préparais", "je préparerai"},
    {"verser", "verter bebida", "je verse, tu verses", "j'ai versé", "je versais", "je verserai"},
    {"nettoyer", "limpiar", "je nettoie, tu nettoies", "j'ai nettoyé", "je nettoyais", "je nettoierai"},
    {"apporter", "traer", "j'apporte, tu apportes", "j'ai apporté", "j'apportais", "j'apporterai"},
    {"aider", "ayudar", "j'aide, tu aides", "j'ai aidé", "j'aidais", "j'aiderai"},
    {"commander", "pedir / ordenar", "je commande, tu commandes", "j'ai commandé", "je commandais", "je commanderai"},
    {"payer", "pagar", "je paie, tu paies", "j'ai payé", "je payais", "je paierai"}
  };

  private static final String[][] VERBS_FR_GENERAL = {
    {"aller", "ir", "je vais, tu vas, il va", "je suis allé", "j'allais", "j'irai"},
    {"venir", "venir", "je viens, tu viens, il vient", "je suis venu", "je venais", "je viendrai"},
    {"savoir", "saber", "je sais, tu sais, il sait", "j'ai su", "je savais", "je saurai"},
    {"pouvoir", "poder", "je peux, tu peux, il peut", "j'ai pu", "je pouvais", "je pourrai"},
    {"vouloir", "querer", "je veux, tu veux, il veut", "j'ai voulu", "je voulais", "je voudrai"},
    {"comprendre", "entender", "je comprends, tu comprends", "j'ai compris", "je comprenais", "je comprendrai"},
    {"travailler", "trabajar", "je travaille, tu travailles", "j'ai travaillé", "je travaillais", "je travaillerai"},
    {"choisir", "elegir", "je choisis, tu choisis", "j'ai choisi", "je choisissais", "je choisirai"}
  };

  private static final String[][] VERBS_PT_DAILY = {
    {"ser", "ser", "eu sou, você é, nós somos", "eu fui", "eu era", "eu serei"},
    {"estar", "estar", "eu estou, você está", "eu estive", "eu estava", "eu estarei"},
    {"servir", "servir / atender", "eu sirvo, você serve", "eu servi", "eu servia", "eu servirei"},
    {"preparar", "preparar", "eu preparo, você prepara", "eu preparei", "eu preparava", "eu prepararei"},
    {"limpar", "limpiar", "eu limpo, você limpa", "eu limpei", "eu limpava", "eu limparei"},
    {"trazer", "traer", "eu trago, você traz", "eu trouxe", "eu trazia", "eu trarei"},
    {"ajudar", "ayudar", "eu ajudo, você ajuda", "eu ajudei", "eu ajudava", "eu ajudarei"},
    {"pedir", "pedir", "eu peço, você pede", "eu pedi", "eu pedia", "eu pedirei"}
  };

  private static final String[][] VERBS_PT_GENERAL = {
    {"ir", "ir", "eu vou, você vai, nós vamos", "eu fui", "eu ia", "eu irei"},
    {"fazer", "hacer", "eu faço, você faz", "eu fiz", "eu fazia", "eu farei"},
    {"saber", "saber", "eu sei, você sabe", "eu soube", "eu sabia", "eu saberei"},
    {"entender", "entender", "eu entendo, você entende", "eu entendi", "eu entendia", "eu entenderei"},
    {"trabalhar", "trabajar", "eu trabalho, você trabalha", "eu trabalhei", "eu trabalhava", "eu trabalharei"},
    {"escolher", "elegir", "eu escolho, você escolhe", "eu escolhi", "eu escolhia", "eu escolherei"}
  };

  private static final String[][] VERBS_DE_DAILY = {
    {"sein", "ser / estar", "ich bin, du bist, er ist", "ich bin gewesen", "ich war", "ich werde sein"},
    {"haben", "tener", "ich habe, du hast, er hat", "ich habe gehabt", "ich hatte", "ich werde haben"},
    {"servieren", "servir / atender", "ich serviere, du servierst", "ich habe serviert", "ich servierte", "ich werde servieren"},
    {"mischen", "mezclar", "ich mische, du mischst", "ich habe gemischt", "ich mischte", "ich werde mischen"},
    {"putzen", "limpiar", "ich putze, du putzt", "ich habe geputzt", "ich putzte", "ich werde putzen"},
    {"bringen", "traer", "ich bringe, du bringst", "ich habe gebracht", "ich brachte", "ich werde bringen"},
    {"helfen", "ayudar", "ich helfe, du hilfst", "ich habe geholfen", "ich half", "ich werde helfen"},
    {"bestellen", "pedir / ordenar", "ich bestelle, du bestellst", "ich habe bestellt", "ich bestellte", "ich werde bestellen"}
  };

  private static final String[][] VERBS_DE_GENERAL = {
    {"gehen", "ir", "ich gehe, du gehst", "ich bin gegangen", "ich ging", "ich werde gehen"},
    {"kommen", "venir", "ich komme, du kommst", "ich bin gekommen", "ich kam", "ich werde kommen"},
    {"wissen", "saber", "ich weiß, du weißt", "ich habe gewusst", "ich wusste", "ich werde wissen"},
    {"verstehen", "entender", "ich verstehe, du verstehst", "ich habe verstanden", "ich verstand", "ich werde verstehen"},
    {"arbeiten", "trabajar", "ich arbeite, du arbeitest", "ich habe gearbeitet", "ich arbeitete", "ich werde arbeiten"},
    {"wählen", "elegir", "ich wähle, du wählst", "ich habe gewählt", "ich wählte", "ich werde wählen"}
  };

  private static final String[][] VERBS_ID_DAILY = {
    {"bekerja", "trabajar", "saya bekerja (yo trabajo)", "sudah bekerja", "sedang bekerja", "akan bekerja"},
    {"melayani", "servir / atender", "saya melayani", "sudah melayani", "sedang melayani", "akan melayani"},
    {"membuat", "hacer / preparar", "saya membuat", "sudah membuat", "sedang membuat", "akan membuat"},
    {"menuang", "verter bebida", "saya menuang", "sudah menuang", "sedang menuang", "akan menuang"},
    {"mencampur", "mezclar cóctel", "saya mencampur", "sudah mencampur", "sedang mencampur", "akan mencampur"},
    {"membersihkan", "limpiar la barra", "saya membersihkan", "sudah membersihkan", "sedang membersihkan", "akan membersihkan"},
    {"membawa", "traer / llevar", "saya membawa", "sudah membawa", "sedang membawa", "akan membawa"},
    {"mengambil", "tomar / recoger", "saya mengambil", "sudah mengambil", "sedang mengambil", "akan mengambil"},
    {"membantu", "ayudar", "saya membantu", "sudah membantu", "sedang membantu", "akan membantu"},
    {"minum", "beber", "saya minum", "sudah minum", "sedang minum", "akan minum"},
    {"memesan", "pedir / ordenar", "saya memesan", "sudah memesan", "sedang memesan", "akan memesan"},
    {"membayar", "pagar", "saya membayar", "sudah membayar", "sedang membayar", "akan membayar"}
  };

  private static final String[][] VERBS_ID_GENERAL = {
    {"pergi", "ir", "saya pergi", "sudah pergi", "sedang pergi", "akan pergi"},
    {"datang", "venir / llegar", "saya datang", "sudah datang", "sedang datang", "akan datang"},
    {"melihat", "ver / mirar", "saya melihat", "sudah melihat", "sedang melihat", "akan melihat"},
    {"tahu", "saber", "saya tahu", "sudah tahu", "sedang tahu", "akan tahu"},
    {"belajar", "estudiar / aprender", "saya belajar", "sudah belajar", "sedang belajar", "akan belajar"},
    {"mengerti", "entender", "saya mengerti", "sudah mengerti", "sedang mengerti", "akan mengerti"},
    {"menunggu", "esperar", "saya menunggu", "sudah menunggu", "sedang menunggu", "akan menunggu"},
    {"selesai", "terminar / acabar", "saya selesai", "sudah selesai", "sedang selesai", "akan selesai"}
  };

  private static final String[][] VERBS_TL_DAILY = {
    {"magtrabaho", "trabajar", "nagtatrabaho ako", "nagtrabaho ako", "nagtatrabaho", "magtatrabaho ako"},
    {"magsilbi", "servir / atender", "nagsisilbi ako", "nagsilbi ako", "nagsisilbi", "magsisilbi ako"},
    {"maghanda", "preparar", "naghahanda ako", "naghanda ako", "naghahanda", "maghahanda ako"},
    {"magbuhos", "verter bebida", "nagbubuhos ako", "nagbuhos ako", "nagbubuhos", "magbubuhos ako"},
    {"maghalo", "mezclar cóctel", "naghahalo ako", "naghalo ako", "naghahalo", "maghahalo ako"},
    {"maglinis", "limpiar la barra", "naglilinis ako", "naglinis ako", "naglilinis", "maglilinis ako"},
    {"magdala", "traer / llevar", "nagdadala ako", "nagdala ako", "nagdadala", "magdadala ako"},
    {"kumuha", "tomar / recoger", "kumukuha ako", "kumuha ako", "kumukuha", "kukuha ako"},
    {"tumulong", "ayudar", "tumutulong ako", "tumulong ako", "tumutulong", "tutulong ako"},
    {"uminom", "beber", "umiinom ako", "uminom ako", "umiinom", "iinom ako"},
    {"umorder", "pedir / ordenar", "umoorder ako", "umorder ako", "umoorder", "oorder ako"},
    {"magbayad", "pagar", "nagbabayad ako", "nagbayad ako", "nagbabayad", "magbabayad ako"}
  };

  private static final String[][] VERBS_TL_GENERAL = {
    {"pumunta", "ir", "pumupunta ako", "pumunta ako", "pumupunta", "pupunta ako"},
    {"dumating", "llegar / venir", "dumarating ako", "dumating ako", "dumarating", "darating ako"},
    {"tumingin", "ver / mirar", "tumitingin ako", "tumingin ako", "tumitingin", "titingin ako"},
    {"malaman", "saber", "nalalaman ko", "nalaman ko", "alam ko", "malalaman ko"},
    {"mag-aral", "estudiar / aprender", "nag-aaral ako", "nag-aaral ako", "nag-aaral", "mag-aaral ako"},
    {"umintindi", "entender", "umiintindi ako", "umintindi ako", "umiintindi", "iintindi ako"},
    {"maghintay", "esperar", "naghihintay ako", "naghintay ako", "naghihintay", "maghihintay ako"},
    {"matapos", "terminar / acabar", "natatapos ako", "natapos ako", "natatapos", "matatapos ako"}
  };

  private static final String[][] FALSE_FRIENDS = {
    {"subito (IT)", "enseguida / ahora mismo", "NO significa repentino"},
    {"burro (IT)", "mantequilla", "NO significa animal burro (asino)"},
    {"vaso (IT)", "florero / maceta", "Vaso de beber es 'bicchiere'"},
    {"salire (IT)", "subir", "Salir es 'uscire'"},
    {"embarrassed (EN)", "avergonzado", "NO significa embarazada (pregnant)"},
    {"actually (EN)", "en realidad / de hecho", "NO significa actualmente (currently)"},
    {"sensible (EN)", "sensato / prudente", "Sensible emocional es 'sensitive'"},
    {"demander (FR)", "preguntar / pedir", "NO significa demandar judicialmente"}
  };

  // ==================== HELPERS DE TEMA Y PREFERENCIAS ====================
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
    refreshLangFabBadge(a);
  }

  private static String getLevel(MainActivity a) {
    return a.prefs.getString(LEVEL_KEY, "A2");
  }

  private static void safeRun(MainActivity a, Runnable r) {
    try { r.run(); } catch (Throwable t) {
      try { a.toast("Error controlado: " + t.getMessage()); } catch (Throwable ignored) {}
    }
  }

  // ==================== UI BUILDERS (USADOS TAMBIÉN POR ChatBubbles) ====================
  static GradientDrawable roundBg(MainActivity a, int fill, int stroke, int dpRadius) {
    GradientDrawable gd = new GradientDrawable();
    gd.setShape(GradientDrawable.RECTANGLE);
    gd.setColor(fill);
    gd.setCornerRadius(a.dp(dpRadius));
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
        w.setBackgroundDrawable(roundBg(a, bgMain(a), accent(a) & 0x55FFFFFF, 22));
      }
      int[] btns = { AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL };
      for (int id : btns) {
        android.widget.Button b = d.getButton(id);
        if (b != null) {
          b.setAllCaps(false);
          b.setTextColor(id == AlertDialog.BUTTON_POSITIVE ? accent(a) : muted(a));
          b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        }
      }
    } catch (Throwable ignored) {}
  }

  static EditText styledInput(MainActivity a, String hint, String initial) {
    EditText et = new EditText(a);
    et.setHint(hint);
    et.setHintTextColor(muted(a));
    et.setTextColor(INK);
    et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
    et.setPadding(a.dp(12), a.dp(10), a.dp(12), a.dp(10));
    et.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 12));
    if (!TextUtils.isEmpty(initial)) {
      et.setText(initial);
      et.setSelection(initial.length());
    }
    return et;
  }

  static View buildGridTile(MainActivity a, String icon, String title, String sub, Runnable onClick) {
    LinearLayout tile = new LinearLayout(a);
    tile.setOrientation(LinearLayout.VERTICAL);
    tile.setPadding(a.dp(12), a.dp(11), a.dp(12), a.dp(11));
    tile.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 14));
    tile.setOnClickListener(v -> { if (onClick != null) onClick.run(); });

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

  static View buildOptionRow(MainActivity a, String badge, String title, String sub, Runnable onClick) {
    LinearLayout row = new LinearLayout(a);
    row.setOrientation(LinearLayout.HORIZONTAL);
    row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(a.dp(11), a.dp(10), a.dp(11), a.dp(10));
    row.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 14));
    row.setOnClickListener(v -> { if (onClick != null) onClick.run(); });

    TextView b = new TextView(a);
    b.setText(badge);
    b.setGravity(Gravity.CENTER);
    b.setTextColor(accent(a));
    b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
    b.setTypeface(Typeface.DEFAULT_BOLD);
    b.setBackground(roundBg(a, bgBadge(a), 0, 10));
    LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(a.dp(34), a.dp(34));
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

  static TextView chipBtn(MainActivity a, String text, boolean primary, Runnable onClick) {
    TextView tv = new TextView(a);
    tv.setText(text);
    tv.setGravity(Gravity.CENTER);
    tv.setTextColor(primary ? 0xFF0A0D12 : INK);
    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.8f);
    tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    tv.setPadding(a.dp(11), a.dp(7), a.dp(11), a.dp(7));
    tv.setBackground(roundBg(a, primary ? accent(a) : bgCard(a), primary ? 0 : accent(a) & 0x66FFFFFF, 999));
    tv.setOnClickListener(v -> { if (onClick != null) onClick.run(); });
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
    v.setTextColor(accent(a));
    v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
    v.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    v.setSingleLine(true);
    box.addView(v);

    TextView l = new TextView(a);
    l.setText(label);
    l.setTextColor(muted(a));
    l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
    box.addView(l);
    return box;
  }

  // ==================== AUDIO OFFLINE MULTI-IDIOMA Y SOLO ITALIANO ====================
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
      if (low.startsWith("traducción") || low.startsWith("significado") || low.startsWith("pronunciación")
          || low.startsWith("español:") || low.contains("¿") || low.contains("¡")) {
        continue;
      }
      if (out.length() > 0) out.append(". ");
      out.append(t);
    }
    String res = out.length() > 0 ? out.toString() : noParen;
    return res.replaceAll("[^\\p{L}\\p{N}\\s.,!?'’\\-]", " ").replaceAll("\\s+", " ").trim();
  }

  public static void speakItalianOnly(MainActivity a, String raw, float rate) {
    String clean = cleanForItalianSpeech(raw);
    if (clean.isEmpty()) return;
    speakRaw(a, clean, Locale.ITALIAN, rate);
  }

  public static void speakInLanguage(MainActivity a, String text, int langIdx) {
    if (TextUtils.isEmpty(text)) return;
    speakRaw(a, text.replaceAll("[^\\p{L}\\p{N}\\s.,!?'’\\-]", " ").trim(), localeForLang(langIdx), 0.96f);
  }

  private static void speakRaw(MainActivity a, String text, Locale loc, float rate) {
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
              ttsEngine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "impara_tts");
            } catch (Throwable ignored) {}
          }
        });
      } else if (ttsReady) {
        ttsEngine.setLanguage(loc);
        ttsEngine.setSpeechRate(rate);
        ttsEngine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "impara_tts");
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

  // ==================== BARRA FLOTANTE EN EL CHAT ====================
  public static void attachStudioFab(MainActivity a) {
    try {
      if (a == null || a.root == null || a.page != 1) return;
      if (!(a.root instanceof ViewGroup)) return;
      ViewGroup root = (ViewGroup) a.root;
      if (root.findViewWithTag(FAB_TAG) != null) {
        refreshLangFabBadge(a);
        return;
      }

      LinearLayout bar = new LinearLayout(a);
      bar.setTag(FAB_TAG);
      bar.setOrientation(LinearLayout.HORIZONTAL);
      bar.setGravity(Gravity.CENTER_VERTICAL);
      bar.setPadding(a.dp(4), a.dp(4), a.dp(4), a.dp(4));

      TextView btnFree = chipBtn(a, "✦ IA Libre", true, () -> openFreeAiHub(a));
      btnFree.setPadding(a.dp(11), a.dp(8), a.dp(11), a.dp(8));
      LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-2, -2);
      lp1.setMarginEnd(a.dp(6));
      bar.addView(btnFree, lp1);

      int curL = getActiveLang(a);
      TextView btnLang = chipBtn(a, LANG_FLAGS[curL] + " " + LANG_CODES[curL], false,
        () -> openLanguageSelector(a, null));
      btnLang.setTag(LANG_FAB_TAG);
      btnLang.setPadding(a.dp(10), a.dp(8), a.dp(10), a.dp(8));
      LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-2, -2);
      lp2.setMarginEnd(a.dp(6));
      bar.addView(btnLang, lp2);

      TextView btnHub = chipBtn(a, "Plan · Estudio", false, () -> openHub(a, ""));
      btnHub.setPadding(a.dp(11), a.dp(8), a.dp(11), a.dp(8));
      bar.addView(btnHub, new LinearLayout.LayoutParams(-2, -2));

      if (root instanceof FrameLayout) {
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
        flp.setMargins(a.dp(10), 0, a.dp(10), a.dp(74));
        root.addView(bar, flp);
      } else {
        root.addView(bar);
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

  // ==================== SELECTOR DE IDIOMAS (8 CON BANDERAS) ====================
  public static void openLanguageSelector(MainActivity a, Runnable onSelected) {
    safeRun(a, () -> {
      ScrollView scroll = new ScrollView(a);
      LinearLayout root = dialogHeader(a, "IDIOMA ACTIVO", "Elige tu idioma de estudio");
      final AlertDialog[] holder = new AlertDialog[1];
      int cur = getActiveLang(a);

      for (int i = 0; i < LANG_CODES.length; i++) {
        final int idx = i;
        View row = buildOptionRow(a, LANG_FLAGS[i], LANG_NAMES[i] + (i == cur ? " · Activo" : ""),
          LANG_DESCS[i], () -> {
            setActiveLang(a, idx);
            if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss();
            a.toast("Idioma activo: " + LANG_FLAGS[idx] + " " + LANG_NAMES[idx]);
            if (onSelected != null) onSelected.run();
          });
        if (i == cur) row.setBackground(roundBg(a, bgBadge(a), accent(a), 14));
        root.addView(row, rowGap(a, 7));
      }

      scroll.addView(root);
      AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
      holder[0] = d;
      styleDialogWindow(a, d, scroll);
    });
  }

  // ==================== VENTANAS INDEPENDIENTES (IA LIBRE + CURSOS) ====================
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
      defaults.put(makeRoom("room_free", "IA Libre", 0, 0));
      defaults.put(makeRoom("room_it", "Italiano", 1, 3));
      defaults.put(makeRoom("room_en", "Inglés Bar", 2, 2));
      defaults.put(makeRoom("room_de", "Alemán", 5, 3));
      defaults.put(makeRoom("room_fr", "Francés", 3, 3));
      defaults.put(makeRoom("room_pt", "Portugués", 4, 3));
      defaults.put(makeRoom("room_id", "Indonesio", 6, 3));
      defaults.put(makeRoom("room_tl", "Filipino", 7, 3));
      saveFreeRooms(a, defaults);
    } catch (Throwable ignored) {}
    return defaults;
  }

  private static JSONObject makeRoom(String id, String name, int lang, int mode) throws Exception {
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

  private static void createOrSelectRoom(MainActivity a, String name, int lang, int mode) {
    try {
      JSONArray rooms = loadFreeRooms(a);
      for (int i = 0; i < rooms.length(); i++) {
        JSONObject r = rooms.optJSONObject(i);
        if (r != null && name.equalsIgnoreCase(r.optString("name"))) {
          a.prefs.edit().putString(ACTIVE_ROOM_KEY, r.optString("id")).apply();
          setActiveLang(a, lang);
          return;
        }
      }
      String id = "room_" + System.currentTimeMillis();
      rooms.put(makeRoom(id, name, lang, mode));
      saveFreeRooms(a, rooms);
      a.prefs.edit().putString(ACTIVE_ROOM_KEY, id).apply();
      setActiveLang(a, lang);
    } catch (Throwable ignored) {}
  }

  private static String buildPromptWithContext(int modeIdx, int langIdx, String level, String userMsg) {
    String langName = LANG_NAMES[Math.max(0, Math.min(langIdx, LANG_NAMES.length - 1))];
    String role;
    switch (modeIdx) {
      case 1:
        role = "[MODO CURSO PLANEADO " + langName.toUpperCase(Locale.ROOT) + " " + level
          + " · Explica en español con pronunciación fácil, ejemplos reales y mini-ejercicio] ";
        break;
      case 2:
        role = "[MODO BAR ATTENDANT / BAR BOY · " + langName + " " + level
          + " · Respuesta directa para barra de crucero, cócteles, servicio VIP o tripulación] ";
        break;
      case 3:
        role = "[MODO PROFESORA DE " + langName.toUpperCase(Locale.ROOT) + " (" + level
          + ") · Enseña y corrige explicando en español con pronunciación aproximada] ";
        break;
      default:
        role = "[MODO IA LIBRE TIPO GEMINI · Responde en español claro sobre cualquier tema] ";
        break;
    }
    return role + userMsg;
  }

  public static void openFreeAiHub(MainActivity a) {
    openFreeAiWithPreset(a, "");
  }

  private static void openFreeAiInRoom(MainActivity a, String roomName, int langIdx, int modeIdx, String autoPrompt) {
    createOrSelectRoom(a, roomName, langIdx, modeIdx);
    openFreeAiWithPreset(a, autoPrompt);
  }

  private static void openFreeAiWithPreset(MainActivity a, String presetPrompt) {
    safeRun(a, () -> {
      final JSONArray[] roomsRef = { loadFreeRooms(a) };
      final int[] roomIdx = { findActiveRoomIdx(a, roomsRef[0]) };
      JSONObject initRoom = roomsRef[0].optJSONObject(roomIdx[0]);
      final int[] modeIdx = { initRoom != null ? initRoom.optInt("mode", 0) : 0 };

      LinearLayout outer = new LinearLayout(a);
      outer.setOrientation(LinearLayout.VERTICAL);
      outer.setPadding(a.dp(14), a.dp(12), a.dp(14), a.dp(10));

      LinearLayout topRow = new LinearLayout(a);
      topRow.setOrientation(LinearLayout.HORIZONTAL);
      topRow.setGravity(Gravity.CENTER_VERTICAL);
      LinearLayout head = new LinearLayout(a);
      head.setOrientation(LinearLayout.VERTICAL);
      TextView tag = new TextView(a);
      tag.setText("SOFÍA IA · VENTANAS INDEPENDIENTES");
      tag.setTextColor(accent(a));
      tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
      tag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      head.addView(tag);
      TextView title = new TextView(a);
      title.setText("Profesora + IA Libre");
      title.setTextColor(INK);
      title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
      title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      head.addView(title);
      topRow.addView(head, new LinearLayout.LayoutParams(0, -2, 1f));

      int curL = getActiveLang(a);
      TextView langChip = chipBtn(a, LANG_FLAGS[curL] + " " + LANG_NAMES[curL], false, () -> {});
      topRow.addView(langChip, new LinearLayout.LayoutParams(-2, -2));
      outer.addView(topRow, rowGap(a, 8));

      // Barra de ventanas
      HorizontalScrollView roomScroll = new HorizontalScrollView(a);
      roomScroll.setHorizontalScrollBarEnabled(false);
      LinearLayout roomsBar = new LinearLayout(a);
      roomsBar.setOrientation(LinearLayout.HORIZONTAL);
      roomScroll.addView(roomsBar);
      outer.addView(roomScroll, rowGap(a, 8));

      // Modos (Libre | Cursos | Bar/Barco | Profesora)
      LinearLayout modeRow = new LinearLayout(a);
      modeRow.setOrientation(LinearLayout.HORIZONTAL);
      modeRow.setPadding(a.dp(3), a.dp(3), a.dp(3), a.dp(3));
      modeRow.setBackground(roundBg(a, bgCard(a), STROKE_SUBTLE, 12));
      final TextView[] mBtns = new TextView[FREE_MODES.length];

      // Historial guardado en esta ventana
      ScrollView chatScroll = new ScrollView(a);
      LinearLayout chatList = new LinearLayout(a);
      chatList.setOrientation(LinearLayout.VERTICAL);
      chatScroll.addView(chatList);

      // Input + Enviar a Gemma (Sofía)
      LinearLayout comp = new LinearLayout(a);
      comp.setOrientation(LinearLayout.HORIZONTAL);
      comp.setGravity(Gravity.CENTER_VERTICAL);
      EditText input = styledInput(a, "Pregúntale a Sofía o pide un curso A1-C2...", presetPrompt);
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
          mBtns[i].setBackground(on ? roundBg(a, accent(a), 0, 9) : null);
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
            if (r != null) { r.put("mode", idx); saveFreeRooms(a, roomsRef[0]); }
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
        int rLang = Math.max(0, Math.min(r.optInt("lang", 0), LANG_CODES.length - 1));
        JSONArray msgs = r.optJSONArray("msgs");
        if (msgs == null || msgs.length() == 0) {
          TextView empty = new TextView(a);
          empty.setText("Ventana exclusiva: " + LANG_FLAGS[rLang] + " " + r.optString("name")
            + "\n\n• Escribe abajo cualquier pregunta o petición.\n• Al tocar Enviar, se guarda en esta ventana y Sofía (Gemma local) te responde al instante.\n• Tu progreso de Italiano queda 100% protegido.");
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
          View row = buildOptionRow(a, LANG_FLAGS[rLang], txt, "Toca para reenviar a Sofía (Gemma)", () -> {
            if (holder[0] != null) holder[0].dismiss();
            a.ask(buildPromptWithContext(modeIdx[0], rLang, getLevel(a), txt));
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
          int rLang = Math.max(0, Math.min(r.optInt("lang", 0), LANG_CODES.length - 1));
          TextView tab = chipBtn(a, LANG_FLAGS[rLang] + " " + r.optString("name"), on, () -> {
            roomIdx[0] = idx;
            a.prefs.edit().putString(ACTIVE_ROOM_KEY, r.optString("id")).apply();
            modeIdx[0] = Math.max(0, Math.min(r.optInt("mode", 0), FREE_MODES.length - 1));
            setActiveLang(a, rLang);
            langChip.setText(LANG_FLAGS[rLang] + " " + LANG_NAMES[rLang]);
            refreshModes[0].run();
            renderRooms[0].run();
            renderMsgs[0].run();
          });
          LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
          lp.setMarginEnd(a.dp(6));
          roomsBar.addView(tab, lp);
        }
        TextView addBtn = chipBtn(a, "+ Nuevo", false, () -> openNewRoomDialog(a, () -> {
          roomsRef[0] = loadFreeRooms(a);
          roomIdx[0] = findActiveRoomIdx(a, roomsRef[0]);
          JSONObject sel = roomsRef[0].optJSONObject(roomIdx[0]);
          if (sel != null) {
            modeIdx[0] = sel.optInt("mode", 1);
            int selL = sel.optInt("lang", getActiveLang(a));
            setActiveLang(a, selL);
            langChip.setText(LANG_FLAGS[selL] + " " + LANG_NAMES[selL]);
          }
          refreshModes[0].run();
          renderRooms[0].run();
          renderMsgs[0].run();
        }));
        roomsBar.addView(addBtn);
      };

      langChip.setOnClickListener(v -> openLanguageSelector(a, () -> {
        int newL = getActiveLang(a);
        langChip.setText(LANG_FLAGS[newL] + " " + LANG_NAMES[newL]);
        try {
          JSONObject r = roomsRef[0].optJSONObject(roomIdx[0]);
          if (r != null) { r.put("lang", newL); saveFreeRooms(a, roomsRef[0]); }
        } catch (Throwable ignored) {}
        renderRooms[0].run();
        renderMsgs[0].run();
      }));

      TextView sendBtn = chipBtn(a, "Enviar", true, () -> {
        String txt = input.getText().toString().trim();
        if (txt.isEmpty()) { a.toast("Escribe tu pregunta primero"); return; }
        int rLang = getActiveLang(a);
        try {
          JSONObject r = roomsRef[0].optJSONObject(roomIdx[0]);
          if (r != null) {
            rLang = r.optInt("lang", rLang);
            JSONArray msgs = r.optJSONArray("msgs");
            if (msgs == null) { msgs = new JSONArray(); r.put("msgs", msgs); }
            JSONObject entry = new JSONObject();
            entry.put("t", txt);
            msgs.put(entry);
            saveFreeRooms(a, roomsRef[0]);
          }
        } catch (Throwable ignored) {}
        recordActivity(a, 10);
        if (holder[0] != null) holder[0].dismiss();
        a.ask(buildPromptWithContext(modeIdx[0], rLang, getLevel(a), txt));
      });
      comp.addView(sendBtn);

      outer.addView(chatScroll, new LinearLayout.LayoutParams(-1, a.dp(240)));
      LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
      clp.setMargins(0, a.dp(8), 0, 0);
      outer.addView(comp, clp);

      renderRooms[0].run();
      renderMsgs[0].run();

      AlertDialog d = new AlertDialog.Builder(a)
        .setNeutralButton("Pizarrón", (x, y) -> openWhiteboard(a))
        .setNegativeButton("Cerrar", null)
        .create();
      holder[0] = d;
      styleDialogWindow(a, d, outer);
    });
  }

  private static void openNewRoomDialog(MainActivity a, Runnable onCreated) {
    LinearLayout box = dialogHeader(a, "NUEVA VENTANA DE CURSO", "Crear espacio independiente");
    EditText nameEt = styledInput(a, "Ej: Indonesio Bar, Filipino A1, Coctelería...", "");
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
        lBtns[i].setBackground(roundBg(a, on ? accent(a) : bgCard(a), on ? 0 : STROKE_SUBTLE, 999));
      }
    };
    for (int i = 0; i < LANG_CODES.length; i++) {
      final int idx = i;
      TextView b = chipBtn(a, LANG_FLAGS[i] + " " + LANG_NAMES[i], false, () -> {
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

  // ==================== HUB PRINCIPAL: PLAN · ESTUDIO (4 PESTAÑAS) ====================
  public static void openHub(MainActivity a, String selectedText) {
    openHubInternal(a, selectedText, 0);
  }

  private static void openHubInternal(MainActivity a, String selectedText, int initialTab) {
    safeRun(a, () -> {
      int langIdx = getActiveLang(a);
      String level = getLevel(a);

      LinearLayout outer = new LinearLayout(a);
      outer.setOrientation(LinearLayout.VERTICAL);
      outer.setPadding(a.dp(14), a.dp(12), a.dp(14), a.dp(8));

      final AlertDialog[] holder = new AlertDialog[1];
      Runnable dismiss = () -> { if (holder[0] != null && holder[0].isShowing()) holder[0].dismiss(); };

      // Encabezado
      LinearLayout headRow = new LinearLayout(a);
      headRow.setOrientation(LinearLayout.HORIZONTAL);
      headRow.setGravity(Gravity.CENTER_VERTICAL);
      LinearLayout hCol = new LinearLayout(a);
      hCol.setOrientation(LinearLayout.VERTICAL);
      TextView hTag = new TextView(a);
      hTag.setText("IMPARA ENTERPRISE 2026");
      hTag.setTextColor(accent(a));
      hTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
      hTag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      hCol.addView(hTag);
      TextView hTitle = new TextView(a);
      hTitle.setText("Plan y Estudio");
      hTitle.setTextColor(INK);
      hTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
      hTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
      hCol.addView(hTitle);
      headRow.addView(hCol, new LinearLayout.LayoutParams(0, -2, 1f));

      TextView langQuickBtn = chipBtn(a, LANG_FLAGS[langIdx] + " " + LANG_NAMES[langIdx], false, () -> {
        dismiss.run();
        openLanguageSelector(a, () -> openHubInternal(a, selectedText, initialTab));
      });
      headRow.addView(langQuickBtn);
      outer.addView(headRow, rowGap(a, 8));

      // Stats
      LinearLayout stats = new LinearLayout(a);
      stats.setOrientation(LinearLayout.HORIZONTAL);
      LinearLayout.LayoutParams s1 = new LinearLayout.LayoutParams(0, -2, 1f); s1.setMarginEnd(a.dp(5));
      LinearLayout.LayoutParams s2 = new LinearLayout.LayoutParams(0, -2, 1f); s2.setMarginEnd(a.dp(5));
      LinearLayout.LayoutParams s3 = new LinearLayout.LayoutParams(0, -2, 1f);
      stats.addView(buildStatPill(a, LANG_FLAGS[langIdx] + " " + LANG_CODES[langIdx], "Idioma"), s1);
      stats.addView(buildStatPill(a, a.prefs.getInt(STREAK_KEY, 1) + "d · " + a.prefs.getInt(XP_KEY, 0) + " XP", "Progreso"), s2);
      stats.addView(buildStatPill(a, level, "Nivel"), s3);
      outer.addView(stats, rowGap(a, 8));

      // 4 Pestañas: Plan | Aprender | Practicar | Ajustes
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
          tBtns[i].setBackground(on ? roundBg(a, accent(a), 0, 9) : null);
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

      // TAB 0: PLAN COMPLETO (Lección del Día + Pizarrón + 8 Módulos + Creador A1-C2)
      renderTab[0] = () -> {
        bodyContainer.removeAllViews();
        int curL = getActiveLang(a);

        // Acceso rápido: Lección del día + Pizarrón del idioma activo
        View tDaily = buildGridTile(a, "★", "Lección del Día", DAILY_LESSONS[curL][0], () -> {
          dismiss.run(); openDailyLesson(a);
        });
        View tBoard = buildGridTile(a, "✎", "Pizarrón " + LANG_CODES[curL], "Reglas y tus notas", () -> {
          dismiss.run(); openWhiteboard(a);
        });
        bodyContainer.addView(buildTwoColRow(a, tDaily, tBoard), rowGap(a, 8));

        View createRow = buildOptionRow(a, "✦", "Crear Curso Planeado (A1–C2)",
          "Sofía arma un temario de 6 módulos en su propia ventana", () -> {
            dismiss.run(); openCustomCourseCreator(a);
          });
        createRow.setBackground(roundBg(a, bgBadge(a), accent(a), 14));
        bodyContainer.addView(createRow, rowGap(a, 8));

        for (int i = 0; i < COURSE_MODULES.length; i++) {
          final int mIdx = i;
          boolean done = a.prefs.getBoolean("impara_mod_" + curL + "_" + i, false);
          String[] mod = COURSE_MODULES[i];
          View r = buildOptionRow(a, done ? "✓" : String.valueOf(i + 1), mod[0], mod[1], () -> {
            dismiss.run(); openModuleAction(a, curL, mIdx);
          });
          if (done) r.setBackground(roundBg(a, bgBadge(a), accent(a) & 0x66FFFFFF, 14));
          bodyContainer.addView(r, rowGap(a, 6));
        }
      };

      // TAB 1: APRENDER (Verbos 7 Idiomas + Barboy 30 Cócteles + Flashcards SRS + Falsos Amigos)
      renderTab[1] = () -> {
        bodyContainer.removeAllViews();

        View tVerbs = buildGridTile(a, "V", "Verbos (7 Idiomas)", "Diarios, Bar, General + IA", () -> {
          dismiss.run(); openVerbConjugator(a);
        });
        View tBar = buildGridTile(a, "🍸", "Barboy Pro (30)", "Cócteles, oz/ml y VIP", () -> {
          dismiss.run(); openBarProModule(a);
        });
        bodyContainer.addView(buildTwoColRow(a, tVerbs, tBar), rowGap(a, 8));

        View tFlash = buildGridTile(a, "♡", "Flashcards SRS", "Difícil · Bien · Fácil", () -> {
          dismiss.run(); openFlashcardsSRS(a);
        });
        View tFalse = buildGridTile(a, "!", "Falsos Amigos", "Trampas comunes + Quiz", () -> {
          dismiss.run(); openFalseFriends(a);
        });
        bodyContainer.addView(buildTwoColRow(a, tFlash, tFalse), rowGap(a, 8));

        bodyContainer.addView(buildOptionRow(a, "★", "Lección del Día · " + LANG_FLAGS[langIdx] + " " + LANG_NAMES[langIdx],
          DAILY_LESSONS[langIdx][0], () -> {
            dismiss.run(); openDailyLesson(a);
          }), rowGap(a, 6));
      };

      // TAB 2: PRACTICAR (IA Libre, Shadowing, Escenarios Bar/Barco, Corrector)
      renderTab[2] = () -> {
        bodyContainer.removeAllViews();

        View tFree = buildGridTile(a, "✦", "Ventanas IA Libre", "Profesora + Gemini", () -> {
          dismiss.run(); openFreeAiHub(a);
        });
        View tShad = buildGridTile(a, "◎", "Shadowing", "Normal 1.0x y 0.75x", () -> {
          dismiss.run(); openShadowingDialog(a);
        });
        bodyContainer.addView(buildTwoColRow(a, tFree, tShad), rowGap(a, 8));

        View tScen = buildGridTile(a, "🚢", "Escenarios Bar", "Rol VIP, quejas y stock", () -> {
          dismiss.run(); openScenariosDialog(a);
        });
        View tCorr = buildGridTile(a, "✎", "Corrector IA", "Corrige tu frase ahora", () -> {
          dismiss.run(); openCorrectorDialog(a);
        });
        bodyContainer.addView(buildTwoColRow(a, tScen, tCorr), rowGap(a, 8));
      };

      // TAB 3: AJUSTES (Idioma, Nivel A1-C2, 5 Paletas 2026, Historial, Respaldo JSON)
      renderTab[3] = () -> {
        bodyContainer.removeAllViews();
        int curL = getActiveLang(a);
        bodyContainer.addView(buildOptionRow(a, LANG_FLAGS[curL], "Idioma activo: " + LANG_NAMES[curL],
          "Italiano, Inglés, Francés, Portugués, Alemán, Indonesio y Filipino", () -> {
            dismiss.run();
            openLanguageSelector(a, () -> openHubInternal(a, selectedText, 3));
          }), rowGap(a, 7));

        bodyContainer.addView(buildOptionRow(a, level, "Nivel de curso: " + level,
          "Cambiar entre A1, A2, B1, B2, C1 y C2", () -> {
            dismiss.run(); openLevelSelector(a, () -> openHubInternal(a, selectedText, 3));
          }), rowGap(a, 7));

        bodyContainer.addView(buildOptionRow(a, "◐", "Paleta 2026: " + THEME_NAMES[themeIdx(a)],
          "5 estilos profesionales de lujo 2026", () -> {
            dismiss.run(); openThemeSelector(a, () -> openHubInternal(a, selectedText, 3));
          }), rowGap(a, 7));

        bodyContainer.addView(buildOptionRow(a, "▤", "Historial de conversaciones",
          "Guardar o cargar sesiones del chat principal", () -> {
            dismiss.run(); openHistoryDialog(a);
          }), rowGap(a, 7));

        bodyContainer.addView(buildOptionRow(a, "⧉", "Respaldo de progreso (JSON)",
          "Copiar o restaurar tus flashcards y cursos", () -> {
            dismiss.run(); openBackupDialog(a);
          }), rowGap(a, 0));
      };

      outer.addView(bodyScroll, new LinearLayout.LayoutParams(-1, a.dp(340)));
      updateTabUI.run();

      AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
      holder[0] = d;
      styleDialogWindow(a, d, outer);
    });
  }

  // ==================== LECCIÓN DEL DÍA (PARA TODOS LOS IDIOMAS) ====================
  private static void openDailyLesson(MainActivity a) {
    int l = getActiveLang(a);
    String[] d = DAILY_LESSONS[l];
    ScrollView scroll = new ScrollView(a);
    LinearLayout box = dialogHeader(a, "LECCIÓN DEL DÍA · " + LANG_FLAGS[l] + " " + LANG_NAMES[l].toUpperCase(Locale.ROOT), d[0]);

    TextView rule = new TextView(a);
    rule.setText("CLAVE PRÁCTICA:\n" + d[1]);
    rule.setTextColor(INK);
    rule.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
    rule.setPadding(a.dp(11), a.dp(10), a.dp(11), a.dp(10));
    rule.setBackground(roundBg(a, bgBadge(a), accent(a) & 0x66FFFFFF, 12));
    box.addView(rule, rowGap(a, 8));

    box.addView(buildOptionRow(a, "▶", d[2], d[3] + "\nPronunciación: " + d[4],
      () -> speakInLanguage(a, d[2], l)), rowGap(a, 7));
    box.addView(buildOptionRow(a, "▶", d[5], d[6] + "\nPronunciación: " + d[7],
      () -> speakInLanguage(a, d[5], l)), rowGap(a, 8));

    scroll.addView(box);
    AlertDialog dialog = new AlertDialog.Builder(a)
      .setPositiveButton("Practicar con Sofía", (x, y) -> {
        recordActivity(a, 20);
        openFreeAiInRoom(a, LANG_NAMES[l], l, 3,
          "Dame una práctica guiada de la lección '" + d[0] + "' en " + LANG_NAMES[l] + " nivel " + getLevel(a) + ".");
      })
      .setNeutralButton("Guardar frases", (x, y) -> {
        saveFlashcardDirect(a, d[2] + " — " + d[3]);
        saveFlashcardDirect(a, d[5] + " — " + d[6]);
      })
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, dialog, scroll);
  }

  // ==================== PIZARRÓN POR IDIOMA (EDITABLE Y GUARDADO) ====================
  private static void openWhiteboard(MainActivity a) {
    int l = getActiveLang(a);
    String key = "impara_board_lang_" + l;
    String saved = a.prefs.getString(key, DEFAULT_BOARDS[l]);

    ScrollView scroll = new ScrollView(a);
    LinearLayout box = dialogHeader(a, "PIZARRÓN · " + LANG_FLAGS[l] + " " + LANG_NAMES[l].toUpperCase(Locale.ROOT), "Notas y Reglas Clave");
    EditText et = styledInput(a, "Escribe tus apuntes de " + LANG_NAMES[l] + "...", saved);
    et.setMinLines(6);
    et.setGravity(Gravity.TOP | Gravity.START);
    box.addView(et, rowGap(a, 8));
    scroll.addView(box);

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Guardar pizarrón", (x, y) -> {
        a.prefs.edit().putString(key, et.getText().toString()).apply();
        a.toast("Pizarrón de " + LANG_NAMES[l] + " guardado");
      })
      .setNeutralButton("Explicar con Sofía", (x, y) ->
        openFreeAiInRoom(a, LANG_NAMES[l], l, 3,
          "Explícame con ejemplos prácticos estas notas de mi pizarrón de " + LANG_NAMES[l] + ":\n" + et.getText().toString()))
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, scroll);
  }

  // ==================== ACCIONES DE MÓDULO Y CREADOR DE CURSOS A1-C2 ====================
  private static void openModuleAction(MainActivity a, int langIdx, int modIdx) {
    String[] mod = COURSE_MODULES[modIdx];
    String langName = LANG_NAMES[langIdx];
    String level = getLevel(a);
    String key = "impara_mod_" + langIdx + "_" + modIdx;
    boolean done = a.prefs.getBoolean(key, false);

    LinearLayout root = dialogHeader(a, LANG_FLAGS[langIdx] + " " + langName.toUpperCase(Locale.ROOT) + " · " + level, mod[0]);
    final AlertDialog[] holder = new AlertDialog[1];
    Runnable dismiss = () -> { if (holder[0] != null) holder[0].dismiss(); };

    root.addView(buildOptionRow(a, "▶", "Tomar clase completa con Sofía IA",
      "Explicación en español, 6 frases con pronunciación y resumen", () -> {
        dismiss.run();
        String p = "Soy hispanohablante. Dame una clase completa del módulo '" + mod[0] + "' (" + mod[1] + ") en "
          + langName + " nivel " + level + ". Incluye explicación en español, 6 frases reales con pronunciación fácil y diálogo.";
        openFreeAiInRoom(a, "Plan " + langName, langIdx, 1, p);
      }), rowGap(a, 7));

    root.addView(buildOptionRow(a, "✎", "Hacer 5 ejercicios prácticos",
      "Practica lo aprendido con corrección de Sofía", () -> {
        dismiss.run();
        String p = "Soy hispanohablante. Prepara 5 ejercicios prácticos sobre '" + mod[0] + "' en " + langName
          + " (nivel " + level + "). Dame primero los ejercicios para que yo responda y luego corrígeme.";
        openFreeAiInRoom(a, "Plan " + langName, langIdx, 1, p);
      }), rowGap(a, 7));

    root.addView(buildOptionRow(a, done ? "✓" : "○", done ? "Marcar como pendiente" : "Marcar módulo completado (+25 XP)",
      "Actualiza tu barra de progreso en " + langName, () -> {
        a.prefs.edit().putBoolean(key, !done).apply();
        if (!done) recordActivity(a, 25);
        dismiss.run();
        a.toast(!done ? "Módulo completado (+25 XP)" : "Módulo marcado pendiente");
      }), rowGap(a, 0));

    AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = d;
    styleDialogWindow(a, d, root);
  }

  private static void openCustomCourseCreator(MainActivity a) {
    LinearLayout box = dialogHeader(a, "CREADOR DE CURSOS A1–C2", "Diseña un curso completo con Sofía");
    EditText topicEt = styledInput(a, "Ej: Inglés Bar Attendant, Indonesio Crucero, Vinos...", "");
    box.addView(topicEt, rowGap(a, 10));

    final String[] chosenLvl = { getLevel(a) };
    LinearLayout lvlRow = new LinearLayout(a);
    lvlRow.setOrientation(LinearLayout.HORIZONTAL);
    final TextView[] lBtns = new TextView[LEVELS_ALL.length];
    Runnable refresh = () -> {
      for (int i = 0; i < LEVELS_ALL.length; i++) {
        boolean on = LEVELS_ALL[i].equals(chosenLvl[0]);
        lBtns[i].setTextColor(on ? 0xFF0A0D12 : INK);
        lBtns[i].setBackground(roundBg(a, on ? accent(a) : bgCard(a), on ? 0 : STROKE_SUBTLE, 10));
      }
    };
    for (int i = 0; i < LEVELS_ALL.length; i++) {
      final String lv = LEVELS_ALL[i];
      TextView b = chipBtn(a, lv, false, () -> { chosenLvl[0] = lv; refresh.run(); });
      lBtns[i] = b;
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
      if (i < LEVELS_ALL.length - 1) lp.setMarginEnd(a.dp(4));
      lvlRow.addView(b, lp);
    }
    refresh.run();
    box.addView(lvlRow, rowGap(a, 6));

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Crear curso con Sofía", (x, y) -> {
        String topic = topicEt.getText().toString().trim();
        if (topic.isEmpty()) { a.toast("Escribe el tema del curso"); return; }
        int curL = getActiveLang(a);
        String p = "Soy hispanohablante nativo. Créame un curso planeado completo de 6 módulos nivel " + chosenLvl[0]
          + " sobre '" + topic + "' (idioma: " + LANG_NAMES[curL] + "). Dame primero el temario de 6 módulos y desarrolla completa la Lección 1 con explicación en español, frases con pronunciación fácil, diálogo real y 3 ejercicios.";
        openFreeAiInRoom(a, topic, curL, 1, p);
      })
      .setNegativeButton("Cancelar", null)
      .create();
    styleDialogWindow(a, d, box);
  }

  // ==================== MÓDULO BAR ATTENDANT / BAR BOY PRO (30 CÓCTELES) ====================
  private static void openBarProModule(MainActivity a) {
    LinearLayout root = dialogHeader(a, "BAR ATTENDANT / BAR BOY PRO", "30 Cócteles de Crucero & VIP");
    EditText search = styledInput(a, "Buscar cóctel o destilado (Negroni, Gin, Ron)...", "");
    root.addView(search, rowGap(a, 8));

    ScrollView scroll = new ScrollView(a);
    LinearLayout list = new LinearLayout(a);
    list.setOrientation(LinearLayout.VERTICAL);
    scroll.addView(list);

    Runnable render = () -> {
      list.removeAllViews();
      String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
      for (String[] c : COCKTAILS_30) {
        if (q.isEmpty() || c[0].toLowerCase(Locale.ROOT).contains(q) || c[1].toLowerCase(Locale.ROOT).contains(q)) {
          final String[] item = c;
          list.addView(buildOptionRow(a, "🍸", item[0], item[1], () -> showCocktailDetail(a, item)), rowGap(a, 6));
        }
      }
    };
    render.run();
    search.addTextChangedListener(new TextWatcher() {
      public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
      public void onTextChanged(CharSequence s, int start, int before, int count) { render.run(); }
      public void afterTextChanged(Editable s) {}
    });

    root.addView(scroll, new LinearLayout.LayoutParams(-1, a.dp(330)));
    AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    styleDialogWindow(a, d, root);
  }

  private static void showCocktailDetail(MainActivity a, String[] c) {
    ScrollView scroll = new ScrollView(a);
    LinearLayout box = dialogHeader(a, "RECETARIO OFFLINE · ESTÁNDAR CRUCERO", c[0]);
    box.addView(buildOptionRow(a, "ml", "Receta exacta", c[1], null), rowGap(a, 6));
    box.addView(buildOptionRow(a, "⚙", "Técnica y copa", c[2], null), rowGap(a, 6));
    box.addView(buildOptionRow(a, "✦", "Garnish", c[3], null), rowGap(a, 6));
    box.addView(buildOptionRow(a, "▶", "Upselling VIP (Toca para oír EN)", c[4],
      () -> speakInLanguage(a, c[4].split("/")[0].trim(), 2)), rowGap(a, 0));
    scroll.addView(box);

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Practicar venta con Sofía", (x, y) -> {
        int l = getActiveLang(a);
        openFreeAiInRoom(a, "Bar VIP", l, 2,
          "Simula un cliente VIP que pide recomendación y yo le ofrezco un " + c[0] + " en " + LANG_NAMES[l] + ".");
      })
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, scroll);
  }

  // ==================== CONJUGADOR OFFLINE 7 IDIOMAS + SOFÍA IA ====================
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
    final int[] verbLang = { curLang >= 1 && curLang <= 7 ? curLang : 1 };
    final boolean[] showGeneral = { false };

    LinearLayout root = dialogHeader(a, "CONJUGADOR OFFLINE · 7 IDIOMAS", "Verbos Diarios y Generales");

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

    EditText search = styledInput(a, "Buscar cualquier verbo (idioma o español)...", "");

    ScrollView scroll = new ScrollView(a);
    LinearLayout list = new LinearLayout(a);
    list.setOrientation(LinearLayout.VERTICAL);
    scroll.addView(list);

    final AlertDialog[] holder = new AlertDialog[1];
    Runnable dismiss = () -> { if (holder[0] != null) holder[0].dismiss(); };

    final Runnable[] render = new Runnable[1];
    render[0] = () -> {
      for (int i = 0; i < 7; i++) {
        boolean on = (verbLang[0] == i + 1);
        lBtns[i].setTextColor(on ? 0xFF0A0D12 : INK);
        lBtns[i].setBackground(roundBg(a, on ? accent(a) : bgCard(a), on ? 0 : STROKE_SUBTLE, 999));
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
        if (q.isEmpty() || v[0].toLowerCase(Locale.ROOT).contains(q) || v[1].toLowerCase(Locale.ROOT).contains(q)) {
          final String[] verb = v;
          final int curL = verbLang[0];
          list.addView(buildOptionRow(a, LANG_FLAGS[curL], verb[0] + " (" + verb[1] + ")",
            "Pres: " + verb[2], () -> showVerbDetail(a, verb, curL)), rowGap(a, 6));
        }
      }

      final int curL = verbLang[0];
      final String langName = LANG_NAMES[curL];
      String aiTitle = qRaw.isEmpty()
        ? "Conjugar cualquier otro verbo con Sofía"
        : "Conjugar «" + qRaw + "» en " + langName + " con Sofía";
      View aiRow = buildOptionRow(a, "✦", aiTitle,
        "Sofía (Gemma) conjuga cualquier verbo que exista offline", () -> {
          dismiss.run();
          String target = qRaw.isEmpty() ? "el verbo que te voy a indicar" : "el verbo '" + qRaw + "'";
          String prompt = "Soy hispanohablante. Conjuga completamente " + target + " en " + langName
            + " (Presente, Pasado, Imperfecto/Continuo y Futuro) con significado y pronunciación fácil en español y 3 ejemplos de bar.";
          openFreeAiInRoom(a, "Verbos " + langName, curL, 3, prompt);
        });
      aiRow.setBackground(roundBg(a, bgBadge(a), accent(a), 14));
      list.addView(aiRow, rowGap(a, 6));
    };

    for (int i = 0; i < 7; i++) {
      final int langId = i + 1;
      TextView b = chipBtn(a, LANG_FLAGS[langId] + " " + LANG_NAMES[langId], false, () -> {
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
    tabDaily.setOnClickListener(v -> { showGeneral[0] = false; render[0].run(); });

    tabGeneral.setText("Lista General");
    tabGeneral.setGravity(Gravity.CENTER);
    tabGeneral.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
    tabGeneral.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    tabGeneral.setPadding(a.dp(4), a.dp(7), a.dp(4), a.dp(7));
    tabGeneral.setOnClickListener(v -> { showGeneral[0] = true; render[0].run(); });

    modeRow.addView(tabDaily, new LinearLayout.LayoutParams(0, -2, 1f));
    modeRow.addView(tabGeneral, new LinearLayout.LayoutParams(0, -2, 1f));
    root.addView(modeRow, rowGap(a, 8));

    root.addView(search, rowGap(a, 8));
    root.addView(scroll, new LinearLayout.LayoutParams(-1, a.dp(300)));
    render[0].run();

    search.addTextChangedListener(new TextWatcher() {
      public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
      public void onTextChanged(CharSequence s, int start, int before, int count) { render[0].run(); }
      public void afterTextChanged(Editable s) {}
    });

    AlertDialog dialog = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = dialog;
    styleDialogWindow(a, dialog, root);
  }

  private static void showVerbDetail(MainActivity a, String[] v, int langIdx) {
    recordActivity(a, 5);
    int safeL = Math.max(0, Math.min(langIdx, LANG_NAMES.length - 1));
    String langName = LANG_NAMES[safeL];
    String thirdLabel = (safeL == 2) ? "Participio" : (safeL >= 6 ? "En curso" : "Imperfecto");
    ScrollView scroll = new ScrollView(a);
    LinearLayout box = dialogHeader(a, LANG_FLAGS[safeL] + " " + langName.toUpperCase(Locale.ROOT) + " · TOCA PARA OÍR", v[0] + " (" + v[1] + ")");
    box.addView(buildOptionRow(a, "▶", "Presente", v[2], () -> speakInLanguage(a, v[2], safeL)), rowGap(a, 7));
    box.addView(buildOptionRow(a, "▶", "Pasado", v[3], () -> speakInLanguage(a, v[3], safeL)), rowGap(a, 7));
    box.addView(buildOptionRow(a, "▶", thirdLabel, v[4], () -> speakInLanguage(a, v[4], safeL)), rowGap(a, 7));
    box.addView(buildOptionRow(a, "▶", "Futuro", v[5], () -> speakInLanguage(a, v[5], safeL)), rowGap(a, 0));
    scroll.addView(box);

    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Practicar con Sofía", (x, y) ->
        openFreeAiInRoom(a, "Verbos " + langName, safeL, 3,
          "Soy hispanohablante. Dame 3 frases reales de barra usando '" + v[0] + "' en " + langName + " (presente, pasado y futuro) con traducción y pronunciación fácil."))
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, scroll);
  }

  // ==================== FLASHCARDS INTELIGENTES (SRS) ====================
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
      LinearLayout box = dialogHeader(a, "REPETICIÓN INTELIGENTE (SRS)", "Tus Flashcards (" + arr.length() + ")");

      if (arr.length() == 0) {
        TextView emp = new TextView(a);
        emp.setText("Aún no tienes flashcards guardadas. Toca ♡ en cualquier mensaje de Sofía o en la Lección del Día.");
        emp.setTextColor(muted(a));
        box.addView(emp);
      } else {
        for (int i = arr.length() - 1; i >= 0; i--) {
          final int idx = i;
          JSONObject c = arr.optJSONObject(i);
          if (c == null) continue;
          int l = c.optInt("lang", 1);
          int lvl = c.optInt("box", 1);
          String lvlLabel = (lvl >= 3) ? "Dominada" : (lvl == 2 ? "En repaso" : "Difícil");
          box.addView(buildOptionRow(a, LANG_FLAGS[Math.max(0, Math.min(l, LANG_FLAGS.length - 1))],
            c.optString("t"), "Estado: " + lvlLabel + " · Toca para oír y evaluar", () -> {
              speakInLanguage(a, c.optString("t"), l);
              AlertDialog eval = new AlertDialog.Builder(a)
                .setTitle("¿Qué tan bien la recordaste?")
                .setMessage(c.optString("t"))
                .setPositiveButton("Fácil (+10 XP)", (x, y) -> {
                  try { c.put("box", 3); a.prefs.edit().putString(FLASH_KEY, arr.toString()).apply(); recordActivity(a, 10); a.toast("Marcada como Dominada"); } catch (Throwable ignored) {}
                })
                .setNeutralButton("Bien (+5 XP)", (x, y) -> {
                  try { c.put("box", 2); a.prefs.edit().putString(FLASH_KEY, arr.toString()).apply(); recordActivity(a, 5); a.toast("En repaso"); } catch (Throwable ignored) {}
                })
                .setNegativeButton("Difícil / Borrar", (x, y) -> {
                  arr.remove(idx); a.prefs.edit().putString(FLASH_KEY, arr.toString()).apply(); a.toast("Tarjeta eliminada");
                })
                .create();
              eval.show();
            }), rowGap(a, 6));
        }
      }
      scroll.addView(box);
      AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
      styleDialogWindow(a, d, scroll);
    } catch (Throwable ignored) {}
  }

  // ==================== FALSOS AMIGOS, SHADOWING, ESCENARIOS, CORRECTOR ====================
  private static void openFalseFriends(MainActivity a) {
    ScrollView scroll = new ScrollView(a);
    LinearLayout box = dialogHeader(a, "TRAMPAS COMUNES", "Falsos Amigos");
    for (String[] f : FALSE_FRIENDS) {
      box.addView(buildOptionRow(a, "!", f[0] + " = " + f[1], f[2], null), rowGap(a, 6));
    }
    scroll.addView(box);
    AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    styleDialogWindow(a, d, scroll);
  }

  private static void openShadowingDialog(MainActivity a) {
    int l = getActiveLang(a);
    LinearLayout box = dialogHeader(a, "ENTRENADOR DE ACENTO", "Shadowing · " + LANG_NAMES[l]);
    EditText et = styledInput(a, "Escribe o pega una frase para repetir...", DAILY_LESSONS[l][2]);
    box.addView(et);
    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Iniciar 1.0x → 0.75x", (x, y) -> startShadowingCycle(a, et.getText().toString()))
      .setNegativeButton("Cerrar", null)
      .create();
    styleDialogWindow(a, d, box);
  }

  private static void openScenariosDialog(MainActivity a) {
    int l = getActiveLang(a);
    String langName = LANG_NAMES[l];
    LinearLayout box = dialogHeader(a, "PRÁCTICA REAL A BORDO", "Escenarios en " + langName);
    final AlertDialog[] holder = new AlertDialog[1];
    String[][] sc = {
      {"🍸", "Atender huésped VIP en barra", "Simula que eres un huésped VIP en el bar del crucero. Háblame en " + langName + " y corrígeme en español."},
      {"🧊", "Coordinación Bar Boy / Restock", "Simula una conversación rápida de trabajo en barra (hielo, stock, cristalería) en " + langName + "."},
      {"⚠", "Manejar una queja con calma", "Simula un cliente molesto porque su cóctel tardó o está muy dulce en " + langName + "."},
      {"⭐", "Entrevista para ascenso a Bartender", "Hazme 5 preguntas de entrevista para Bar Attendant / Bartender en " + langName + " y dame nota del 1 al 100."}
    };
    for (String[] s : sc) {
      box.addView(buildOptionRow(a, s[0], s[1], "Rol guiado con Sofía", () -> {
        if (holder[0] != null) holder[0].dismiss();
        openFreeAiInRoom(a, "Bar " + langName, l, 2, s[2]);
      }), rowGap(a, 7));
    }
    AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = d;
    styleDialogWindow(a, d, box);
  }

  private static void openCorrectorDialog(MainActivity a) {
    int l = getActiveLang(a);
    LinearLayout box = dialogHeader(a, "CORRECTOR IA", "Mejora tu frase en " + LANG_NAMES[l]);
    EditText et = styledInput(a, "Escribe tu frase para corregir...", "");
    box.addView(et);
    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Corregir con Sofía", (x, y) -> {
        String txt = et.getText().toString().trim();
        if (!txt.isEmpty()) {
          openFreeAiInRoom(a, LANG_NAMES[l], l, 3,
            "Corrige esta frase en " + LANG_NAMES[l] + ", explícame el error en español y dame una versión más natural y profesional: '" + txt + "'");
        }
      })
      .setNegativeButton("Cancelar", null)
      .create();
    styleDialogWindow(a, d, box);
  }

  // ==================== AJUSTES: NIVEL, PALETAS 2026, HISTORIAL, RESPALDO ====================
  private static void openLevelSelector(MainActivity a, Runnable onDone) {
    LinearLayout box = dialogHeader(a, "NIVEL DE ESTUDIO", "Elige tu nivel (A1 a C2)");
    final AlertDialog[] holder = new AlertDialog[1];
    String cur = getLevel(a);
    for (String lv : LEVELS_ALL) {
      View r = buildOptionRow(a, lv, "Nivel " + lv + (lv.equals(cur) ? " · Activo" : ""), "Ajusta explicaciones y ejercicios", () -> {
        a.prefs.edit().putString(LEVEL_KEY, lv).apply();
        if (holder[0] != null) holder[0].dismiss();
        a.toast("Nivel activo: " + lv);
        if (onDone != null) onDone.run();
      });
      if (lv.equals(cur)) r.setBackground(roundBg(a, bgBadge(a), accent(a), 14));
      box.addView(r, rowGap(a, 6));
    }
    AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = d;
    styleDialogWindow(a, d, box);
  }

  private static void openThemeSelector(MainActivity a, Runnable onDone) {
    LinearLayout box = dialogHeader(a, "DISEÑO PREMIUM", "5 Paletas Profesionales 2026");
    final AlertDialog[] holder = new AlertDialog[1];
    int cur = themeIdx(a);
    for (int i = 0; i < THEME_NAMES.length; i++) {
      final int idx = i;
      View r = buildOptionRow(a, "◐", THEME_NAMES[i] + (i == cur ? " · Activa" : ""), THEME_DESCS[i], () -> {
        a.prefs.edit().putInt(THEME_KEY, idx).apply();
        rebuildStudioFab(a);
        if (holder[0] != null) holder[0].dismiss();
        a.toast("Paleta: " + THEME_NAMES[idx]);
        if (onDone != null) onDone.run();
      });
      if (i == cur) r.setBackground(roundBg(a, bgBadge(a), accent(a), 14));
      box.addView(r, rowGap(a, 6));
    }
    AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
    holder[0] = d;
    styleDialogWindow(a, d, box);
  }

  private static void openHistoryDialog(MainActivity a) {
    try {
      JSONArray arr = new JSONArray(a.prefs.getString(HIST_KEY, "[]"));
      ScrollView scroll = new ScrollView(a);
      LinearLayout box = dialogHeader(a, "HISTORIAL DE CHATS", "Sesiones guardadas (" + arr.length() + ")");
      final AlertDialog[] holder = new AlertDialog[1];
      box.addView(buildOptionRow(a, "+", "Guardar chat actual ahora", "Guarda la conversación de Sofía", () -> {
        ChatBubbles.saveCurrentChat(a);
        if (holder[0] != null) holder[0].dismiss();
      }), rowGap(a, 8));

      for (int i = arr.length() - 1; i >= 0; i--) {
        final int idx = i;
        JSONObject s = arr.optJSONObject(i);
        if (s == null) continue;
        JSONArray msgs = s.optJSONArray("msgs");
        box.addView(buildOptionRow(a, "▤", s.optString("title", "Sesión"),
          (msgs != null ? msgs.length() : 0) + " mensajes", () -> {
            if (holder[0] != null) holder[0].dismiss();
            ChatBubbles.openSavedChat(a, idx);
          }), rowGap(a, 6));
      }
      scroll.addView(box);
      AlertDialog d = new AlertDialog.Builder(a).setNegativeButton("Cerrar", null).create();
      holder[0] = d;
      styleDialogWindow(a, d, scroll);
    } catch (Throwable ignored) {}
  }

  private static void openBackupDialog(MainActivity a) {
    LinearLayout box = dialogHeader(a, "RESPALDO LOCAL", "Exportar o Restaurar Progreso");
    EditText et = styledInput(a, "Pega aquí tu respaldo JSON para restaurar...", "");
    box.addView(et);
    AlertDialog d = new AlertDialog.Builder(a)
      .setPositiveButton("Copiar respaldo", (x, y) -> {
        try {
          JSONObject bk = new JSONObject();
          bk.put("xp", a.prefs.getInt(XP_KEY, 0));
          bk.put("streak", a.prefs.getInt(STREAK_KEY, 1));
          bk.put("flash", a.prefs.getString(FLASH_KEY, "[]"));
          bk.put("rooms", a.prefs.getString(ROOMS_KEY, "[]"));
          ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
          if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Impara Backup", bk.toString()));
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

  // ==================== PROGRESO Y RACHA ====================
  public static void recordActivity(MainActivity a, int gainedXp) {
    try {
      SharedPreferences prefs = a.prefs;
      int today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
      int last = prefs.getInt(LAST_DAY_KEY, -1);
      int streak = prefs.getInt(STREAK_KEY, 0);
      if (last != today) {
        streak = (last == today - 1) ? streak + 1 : 1;
        prefs.edit().putInt(LAST_DAY_KEY, today).putInt(STREAK_KEY, streak).apply();
      }
      prefs.edit().putInt(XP_KEY, prefs.getInt(XP_KEY, 0) + Math.max(0, gainedXp)).apply();
    } catch (Throwable ignored) {}
  }
            }

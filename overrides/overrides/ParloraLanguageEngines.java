package com.germansilva.italianomaestro;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.json.JSONObject;

/**
 * Motor de enseñanza independiente por idioma (8 motores dedicados).
 * Cada idioma tiene:
 *  - Su propia profesora, reglas gramaticales y enfoque cultural.
 *  - Su índice propio en ImparaOfflineAcademy (+350 frases reales offline).
 *  - Buscador inteligente tolerante a acentos y errores de dedo.
 *  - Prompt exclusivo de profesora nativa para Gemma Local.
 */
public final class ParloraLanguageEngines {

  private static final class EngineSpec {
    final String code;
    final String engineTag;
    final String langName;
    final String teacherName;
    final String city;
    final int academyIdx; // 0=ES, 1=IT, 2=EN, 3=FR, 4=PT, 5=DE, 6=ID, 7=TL
    final int bankCol;    // 0=TL, 1=ID, 2=IT, 3=EN, 4=DE, 5=FR, 6=PT, 7=ES
    final String grammarSummary;
    final String cultureRule;
    final String numbersSummary;
    final String pronounsSummary;
    final String slangSummary;

    EngineSpec(
        String code, String engineTag, String langName, String teacherName,
        String city, int academyIdx, int bankCol, String grammarSummary,
        String cultureRule, String numbersSummary, String pronounsSummary,
        String slangSummary) {
      this.code = code;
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
      "TL", "MOTOR-TL · Tagalo", "Filipino / Tagalo", "Prof. Maya", "Manila",
      7, 0,
      "• Pasado: Kumain ako (Comí) · Uminom ako (Bebí)\n• Presente: Kumakain ako (Como) · Umiinom ako (Bebo)\n• Futuro: Kakain ako (Comeré) · Iinom ako (Beberé)",
      "Agrega siempre 'po' para mostrar respeto (ej. Magandang umaga po). Usa 'Kuya' (hermano) y 'Ate' (hermana) con compañeros.",
      "1 Isa · 2 Dalawa · 3 Tatlo · 4 Apat · 5 Lima · 10 Sampu · 20 Dalawampu · 100 Isang daan",
      "Ako (Yo) · Ikaw/Ka (Tú) · Siya (Él/Ella) · Tayo (Nosotros incl.) · Kami (Nosotros excl.) · Sila (Ellos)",
      "Tara! (¡Vamos!) · Sige! (¡Dale!) · Lodi! (¡Crack!) · Petmalu! (¡Brutal!) · Ingat! (¡Cuídate!)"
    ));

    ENGINES.put("ID", new EngineSpec(
      "ID", "MOTOR-ID · Indonesio", "Indonesio (Bahasa Indonesia)", "Prof. Sari", "Bali",
      6, 1,
      "¡Sin conjugaciones! Solo agrega el marcador de tiempo:\n• Pasado: Saya sudah minum (Ya bebí)\n• Presente: Saya sedang minum (Estoy bebiendo)\n• Futuro: Saya akan minum (Beberé)",
      "Usa 'Mas' para compañeros hombres y 'Mbak' para compañeras mujeres. 'Terima kasih banyak' abre todas las puertas.",
      "1 Satu · 2 Dua · 3 Tiga · 4 Empat · 5 Lima · 10 Sepuluh · 20 Dua puluh · 100 Seratus",
      "Saya/Aku (Yo) · Kamu/Anda (Tú/Usted) · Dia (Él/Ella) · Kita (Nosotros) · Mereka (Ellos)",
      "Siap! (¡Listo!) · Mantap! (¡Excelente!) · Santai aja (¡Tranquilo!) · Semangat! (¡Ánimo!) · Makasih! (¡Gracias!)"
    ));

    ENGINES.put("IT", new EngineSpec(
      "IT", "MOTOR-IT · Italiano", "Italiano", "Prof. Sofía", "Roma",
      1, 2,
      "• Pasado (Passato prossimo): Ho bevuto / Sono andato\n• Presente: Bevo / Preparo / Lavoro\n• Futuro: Berrò / Preparerò / Lavorerò",
      "Con huéspedes usa 'Lei' (usted) y 'Vorrei...' (quisiera) en vez de 'Voglio'. El aperitivo es sagrado.",
      "1 Uno · 2 Due · 3 Tre · 4 Quattro · 5 Cinque · 10 Dieci · 20 Venti · 100 Cento",
      "Io (Yo) · Tu (Tú) · Lui/Lei (Él/Ella/Usted) · Noi (Nosotros) · Voi (Vosotros) · Loro (Ellos)",
      "Figurati! (¡Faltaría más!) · Dai! (¡Vamos!) · Magari! (¡Ojalá!) · Boh! (¡Ni idea!) · Cin cin! (¡Salud!)"
    ));

    ENGINES.put("EN", new EngineSpec(
      "EN", "MOTOR-EN · Inglés", "Inglés", "Prof. Emma", "Londres",
      2, 3,
      "• Pasado: I poured / I went / I served\n• Presente: I pour / I am pouring\n• Futuro: I will pour / I am going to pour",
      "Hospitalidad 5 estrellas: usa 'My pleasure', 'Would you care for...' y 'May I suggest...' en vez de frases secas.",
      "1 One · 2 Two · 3 Three · 4 Four · 5 Five · 10 Ten · 20 Twenty · 100 One hundred",
      "I (Yo) · You (Tú/Usted) · He/She (Él/Ella) · We (Nosotros) · They (Ellos)",
      "My pleasure! (¡Un placer!) · Coming right up! (¡Sale ya!) · No worries! (¡Sin problema!) · On the rocks (Con hielo)"
    ));

    ENGINES.put("DE", new EngineSpec(
      "DE", "MOTOR-DE · Alemán", "Alemán", "Prof. Lena", "Múnich",
      5, 4,
      "• Pasado (Perfekt): Ich habe getrunken / Ich habe gearbeitet\n• Presente: Ich trinke / Ich arbeite (verbo siempre en 2ª posición)\n• Futuro: Ich werde trinken",
      "Todos los sustantivos llevan mayúscula. Usa siempre 'Sie' (formal) con huéspedes y 'Zum Wohl!' al brindar con vino.",
      "1 Eins · 2 Zwei · 3 Drei · 4 Vier · 5 Fünf · 10 Zehn · 20 Zwanzig · 100 Hundert",
      "Ich (Yo) · Du (Tú) · Er/Sie (Él/Ella) · Wir (Nosotros) · Sie (Usted formal)",
      "Alles klar! (¡Todo claro!) · Feierabend! (¡Fin del turno!) · Genau! (¡Exacto!) · Prost! (¡Salud!)"
    ));

    ENGINES.put("FR", new EngineSpec(
      "FR", "MOTOR-FR · Francés", "Francés", "Prof. Camille", "París",
      3, 5,
      "• Pasado (Passé composé): J'ai bu / Je suis allé\n• Presente: Je bois / Je prépare\n• Futuro: Je boirai / Je vais préparer",
      "Regla de oro: di siempre 'Bonjour' o 'Bonsoir' antes de empezar a hablar, y usa 'Vous' con los clientes.",
      "1 Un · 2 Deux · 3 Trois · 4 Quatre · 5 Cinq · 10 Dix · 20 Vingt · 100 Cent",
      "Je (Yo) · Tu (Tú) · Il/Elle (Él/Ella) · Nous (Nosotros) · Vous (Usted/Ustedes) · Ils/Elles (Ellos)",
      "Pas de souci ! (¡Sin problema!) · C'est nickel ! (¡Impecable!) · Ça marche ! (¡Dale!) · Santé ! (¡Salud!)"
    ));

    ENGINES.put("PT", new EngineSpec(
      "PT", "MOTOR-PT · Portugués", "Portugués", "Prof. Clara", "Río de Janeiro",
      4, 6,
      "• Pasado: Eu bebi / Eu preparei\n• Presente: Eu bebo / Eu preparo\n• Futuro: Eu vou beber / Eu vou preparar",
      "'Pois não' significa 'Con mucho gusto'. Recuerda decir 'Obrigado' si eres hombre y 'Obrigada' si eres mujer.",
      "1 Um · 2 Dois · 3 Três · 4 Quatro · 5 Cinco · 10 Dez · 20 Vinte · 100 Cem",
      "Eu (Yo) · Você (Tú/Usted) · Ele/Ela (Él/Ella) · Nós/A gente (Nosotros) · Eles/Elas (Ellos)",
      "Beleza! (¡Genial!) · Valeu! (¡Gracias!) · Bora! (¡Vamos!) · Show de bola! (¡Excelente!) · Tranquilo!"
    ));

    ENGINES.put("ES", new EngineSpec(
      "ES", "MOTOR-ES · Español", "Español", "Prof. Nova", "Madrid",
      0, 7,
      "• Pasado: Preparé / Serví / Viajé\n• Presente: Preparo / Sirvo / Viajo\n• Futuro: Prepararé / Voy a servir",
      "Hospitalidad latina: combina trato cálido, sonrisa y vocabulario profesional en barra VIP.",
      "1 Uno · 2 Dos · 3 Tres · 4 Cuatro · 5 Cinco · 10 Diez · 20 Veinte · 100 Cien",
      "Yo · Tú / Usted · Él / Ella · Nosotros · Ellos / Ellas",
      "¡Pura vida! · ¡Qué chido! · ¡De una! · ¡Bárbaro! · ¡Sale enseguida!"
    ));
  }

  // Banco conversacional base: { keywords separados por |, TL, ID, IT, EN, DE, FR, PT, ES, etiqueta, tip }
  private static final String[][] CORE_INTENTS = {
    {"buenos dias|buen dia",
      "Magandang umaga!", "Selamat pagi!", "Buongiorno!", "Good morning!", "Guten Morgen!", "Bonjour !", "Bom dia!", "¡Buenos días!",
      "Buenos días", "Úsalo desde temprano hasta el mediodía. En Tagalo agrega 'po' para mayor respeto."},
    {"buenas tardes",
      "Magandang hapon!", "Selamat sore!", "Buon pomeriggio!", "Good afternoon!", "Guten Tag!", "Bon après-midi !", "Boa tarde!", "¡Buenas tardes!",
      "Buenas tardes", "Saludo cordial desde el mediodía hasta el atardecer."},
    {"buenas noches",
      "Magandang gabi!", "Selamat malam!", "Buonasera! / Buonanotte!", "Good evening! / Good night!", "Guten Abend! / Gute Nacht!", "Bonsoir ! / Bonne nuit !", "Boa noite!", "¡Buenas noches!",
      "Buenas noches", "Al llegar usa 'Buonasera/Good evening/Bonsoir'; al despedirte a dormir usa 'Buonanotte/Good night/Bonne nuit'."},
    {"como estas|que tal|como te va|como esta usted",
      "Kumusta ka?", "Apa kabar?", "Come stai?", "How are you?", "Wie geht es dir?", "Comment ça va ?", "Tudo bem?", "¿Cómo estás?",
      "¿Cómo estás?", "En trato formal con huéspedes usa la versión cortés de cada idioma."},
    {"bien gracias|estoy bien|muy bien|todo bien",
      "Mabuti naman, salamat!", "Baik, terima kasih!", "Bene, grazie!", "I am fine, thank you!", "Mir geht es gut, danke!", "Ça va bien, merci !", "Tudo bem, obrigado!", "¡Bien, gracias!",
      "Bien, gracias", "Respuesta natural y amable al saludo diario."},
    {"muchas gracias|gracias",
      "Maraming salamat po!", "Terima kasih banyak!", "Grazie mille!", "Thank you so much!", "Vielen Dank!", "Merci beaucoup !", "Muito obrigado!", "¡Muchas gracias!",
      "Muchas gracias", "Agradecimiento completo para compañeros y huéspedes."},
    {"de nada|por nada|con gusto",
      "Walang anuman!", "Sama-sama!", "Prego! / Figurati!", "My pleasure! / You're welcome!", "Gern geschehen!", "De rien ! / Je vous en prie !", "De nada! / Pois não!", "¡De nada! / ¡Con gusto!",
      "De nada / Con gusto", "Ideal justo después de entregar una bebida."},
    {"por favor",
      "Pakiusap / ... po", "Tolong / Silakan", "Per favore", "Please", "Bitte", "S'il vous plaît", "Por favor", "Por favor",
      "Por favor", "Suaviza cualquier petición en el trabajo o en la calle."},
    {"perdon|lo siento|disculpa|disculpe|permiso|con permiso",
      "Pasensya na po / Makikiraan po", "Maaf / Permisi", "Mi scusi / Permesso", "Excuse me / I am sorry", "Entschuldigung", "Excusez-moi / Pardon", "Com licença / Desculpe", "Disculpe / Con permiso",
      "Disculpe / Con permiso", "Úsalo al pasar detrás en la barra o pedir paso."},
    {"adios|hasta luego|hasta manana|nos vemos|chao|bye",
      "Paalam! / Kita tayo bukas!", "Sampai jumpa besok!", "Arrivederci! / A domani!", "Goodbye! / See you tomorrow!", "Tschüss! / Bis morgen!", "Au revoir ! / À demain !", "Tchau! / Até amanhã!", "¡Adiós! / ¡Hasta mañana!",
      "Adiós / Hasta mañana", "Despedida cordial al terminar el turno."},
    {"me llamo|mi nombre|como te llamas",
      "Ako si German. Ano ang pangalan mo?", "Nama saya German. Siapa nama kamu?", "Mi chiamo German. Come ti chiami?", "My name is German. What is your name?", "Ich heiße German. Wie heißt du?", "Je m'appelle German. Comment vous appelez-vous ?", "Meu nome é German. Qual é o seu nome?", "Me llamo German. ¿Cómo te llamas?",
      "Presentarse (Me llamo...)", "Cambia el nombre si practicas otra presentación."},
    {"de donde eres|soy de",
      "Taga saan ka?", "Kamu berasal dari mana?", "Di dove sei?", "Where are you from?", "Woher kommst du?", "D'où venez-vous ?", "De onde você é?", "¿De dónde eres?",
      "¿De dónde eres?", "Excelente pregunta para romper el hielo con compañeros y pasajeros."},
    {"no entiendo|mas despacio|despacio|repite",
      "Hindi ko maintindihan. Dahan-dahan po.", "Saya tidak mengerti. Pelan-pelan ya.", "Non capisco. Più lentamente, per favore.", "I don't understand. Please speak slowly.", "Ich verstehe nicht. Langsamer, bitte.", "Je ne comprends pas. Plus lentement, SVP.", "Não entendo. Mais devagar, por favor.", "No entiendo. Más despacio, por favor.",
      "No entiendo / Más despacio", "Frase clave cuando alguien habla demasiado rápido."},
    {"cuanto cuesta|precio|la cuenta|cobrar",
      "Magkano ito? / Ang bill po.", "Berapa harganya? / Minta tagihan.", "Quanto costa? / Il conto, per favore.", "How much is this? / The check, please.", "Wie viel kostet das? / Die Rechnung, bitte.", "Combien ça coûte ? / L'addition, SVP.", "Quanto custa? / A conta, por favor.", "¿Cuánto cuesta? / La cuenta, por favor.",
      "¿Cuánto cuesta? / La cuenta", "Indispensable en barra y tiendas de puerto."},
    {"donde esta el bano|bano|sanitario",
      "Nasaan ang banyo?", "Di mana toiletnya?", "Dov'è il bagno?", "Where is the restroom?", "Wo ist die Toilette?", "Où sont les toilettes ?", "Onde fica o banheiro?", "¿Dónde está el baño?",
      "¿Dónde está el baño?", "Una de las preguntas más frecuentes de los huéspedes."},
    {"que hora es|la hora",
      "Anong oras na?", "Jam berapa sekarang?", "Che ore sono?", "What time is it?", "Wie spät ist es?", "Quelle heure est-il ?", "Que horas são?", "¿Qué hora es?",
      "¿Qué hora es?", "Útil para coordinar horarios de turno y puerto."},
    {"agua|tengo sed",
      "Tubig / Gusto ko ng tubig.", "Air / Saya mau air minum.", "Acqua / Vorrei dell'acqua.", "Water / I would like some water.", "Wasser / Ich hätte gern Wasser.", "Eau / Je voudrais de l'eau.", "Água / Quero água, por favor.", "Agua / Quisiera agua.",
      "Agua", "Puedes añadir 'fría' o 'sin gas' según el caso."},
    {"hielo|con hielo|sin hielo",
      "Yelo / Gusto mo ba ng yelo?", "Es batu / Mau pakai es batu?", "Ghiaccio / Con ghiaccio o liscio?", "Ice / Neat or on the rocks?", "Eis / Mit Eis oder ohne Eis?", "Glaçons / Avec ou sans glaçons ?", "Gelo / Com gelo ou sem gelo?", "Hielo / ¿Con hielo o solo?",
      "Hielo (en el bar)", "Pregunta clásica de servicio de barra."},
    {"salud|brindis",
      "Mabuhay! / Tagay!", "Bersulang!", "Cin cin! / Alla salute!", "Cheers!", "Prost! / Zum Wohl!", "Santé !", "Saúde!", "¡Salud!",
      "¡Salud! (Brindis)", "Perfecta para celebrar con huéspedes y amigos."},
    {"tengo hambre|vamos a comer|comer|buen provecho",
      "Gutom na ako / Kain na tayo!", "Saya lapar / Ayo makan!", "Ho fame / Buon appetito!", "I am hungry / Enjoy your meal!", "Ich habe Hunger / Guten Appetit!", "J'ai faim / Bon appétit !", "Estou com fome / Bom apetite!", "Tengo hambre / ¡Buen provecho!",
      "Hambre / Buen provecho", "Ideal para el crew mess y comidas."},
    {"te amo|te quiero",
      "Mahal kita!", "Aku cinta kamu!", "Ti amo!", "I love you!", "Ich liebe dich!", "Je t'aime !", "Eu te amo!", "¡Te amo!",
      "Te amo", "Pronúncialo despacio con el botón 🐢."},
    {"me gustas",
      "Gusto kita!", "Aku suka kamu!", "Mi piaci tanto!", "I really like you!", "Ich mag dich sehr!", "Tu me plais beaucoup !", "Gosto muito de você!", "¡Me gustas mucho!",
      "Me gustas", "Expresión natural y directa."},
    {"te extrano|me haces falta",
      "Namimiss kita!", "Aku kangen kamu!", "Mi manchi!", "I miss you!", "Ich vermisse dich!", "Tu me manques !", "Sinto sua falta!", "¡Te extraño!",
      "Te extraño", "Muy usada en mensajes a distancia."},
    {"hermosa|guapa|linda|bonita",
      "Ang ganda mo!", "Kamu cantik sekali!", "Sei bellissima!", "You look stunning!", "Du bist wunderschön!", "Tu es magnifique !", "Você é linda!", "¡Eres hermosa!",
      "Eres hermosa", "Cumplido cálido y respetuoso."},
    {"ayuda|ayudame|me ayudas",
      "Tulong! / Puwede bang patulong?", "Tolong! / Bisa bantu saya?", "Aiuto! / Può aiutarmi?", "Help! / Can you help me?", "Hilfe! / Können Sie mir helfen?", "Au secours ! / Pouvez-vous m'aider ?", "Socorro! / Pode me ajudar?", "¡Ayuda! / ¿Me ayudas?",
      "Ayuda / ¿Me ayudas?", "Sirve tanto para equipo de barra como emergencias."},
    {"cansado|descansar|dormir",
      "Pagod na ako, magpapahinga muna ako.", "Saya capek, mau istirahat dulu.", "Sono stanco, vado a riposare.", "I am tired, I am going to rest.", "Ich bin müde, ich gehe mich ausruhen.", "Je suis fatigué, je vais me reposer.", "Estou cansado, vou descansar.", "Estoy cansado, voy a descansar.",
      "Estoy cansado / Voy a descansar", "Frase real al terminar un turno largo."},
    {"amigo|hermano|hermana|companero",
      "Kaibigan · Kuya · Ate", "Teman · Mas · Mbak", "Amico · Fratello · Sorella", "Friend · Brother · Sister", "Freund · Bruder · Schwester", "Ami · Frère · Sœur", "Amigo · Irmão · Irmã", "Amigo · Hermano · Hermana",
      "Amigo / Hermano / Hermana", "Usar estos términos genera cercanía inmediata a bordo."},
    {"feliz cumpleanos|cumpleanos",
      "Maligayang kaarawan!", "Selamat ulang tahun!", "Buon compleanno!", "Happy birthday!", "Alles Gute zum Geburtstag!", "Joyeux anniversaire !", "Feliz aniversário!", "¡Feliz cumpleaños!",
      "¡Feliz cumpleaños!", "Muy útil con huéspedes que celebran en el barco."},
    {"si y no|como se dice si|como se dice no",
      "Oo (Opo) / Hindi (Hindi po)", "Ya / Tidak", "Sì / No", "Yes / No", "Ja / Nein", "Oui / Non", "Sim / Não", "Sí / No",
      "Sí / No", "En Tagalo usa 'Opo / Hindi po' para sonar respetuoso."}
  };

  private static EngineSpec specFor(String code) {
    EngineSpec s = ENGINES.get(code != null ? code.toUpperCase(Locale.ROOT) : "IT");
    return s != null ? s : ENGINES.get("IT");
  }

  private static String normalize(String raw) {
    if (raw == null) return "";
    String s = Normalizer.normalize(raw.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
      .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
      .replace("dis3", "dice")
      .replace("dic3", "dice")
      .replaceAll("[^a-z0-9\\s]", " ")
      .replaceAll("\\s+", " ")
      .trim();
    return s;
  }

  private static String stripQuestionWrapper(String qn) {
    return qn
      .replaceFirst("^(como se dice|como se escribe|como digo|como se pronuncia|que significa|traduce|traducir|dime|ensename|quiero decir)\\s+", "")
      .replaceFirst("\\s+(en\\s+)?(tagalo|filipino|indonesio|italiano|ingles|aleman|frances|portugues|espanol)$", "")
      .trim();
  }

  /**
   * Procesa cualquier pregunta usando el MOTOR específico del idioma solicitado.
   * Devuelve JSON: { engine, phrase, tr, exp, found }
   */
  public static String askEngineJson(String langCode, String userQuery) {
    EngineSpec E = specFor(langCode);
    String qn = normalize(userQuery);
    String core = stripQuestionWrapper(qn);
    JSONObject out = new JSONObject();

    try {
      out.put("engine", E.engineTag + " (" + E.teacherName + ")");

      // 1. Coincidencia directa en el banco conversacional del motor
      for (String[] row : CORE_INTENTS) {
        String[] keys = row[0].split("\\|");
        for (String k : keys) {
          if (qn.contains(k) || core.equals(k)) {
            String target = row[1 + E.bankCol];
            out.put("phrase", target);
            out.put("tr", "«" + row[9] + "» en " + E.langName + ":");
            out.put("exp",
              "• Motor activo: " + E.engineTag + "\n"
              + "• Respuesta exacta: " + target + "\n"
              + "• Tip de " + E.teacherName + ": " + row[10] + "\n"
              + "👉 Toca ▶ para oír normal o 🐢 lento (0.75x).");
            out.put("found", true);
            return out.toString();
          }
        }
      }

      // 2. Temas de enseñanza propios de este motor (gramática, números, pronombres, cultura, slang)
      if (qn.contains("gramat") || qn.contains("verbo") || qn.contains("pasado")
          || qn.contains("presente") || qn.contains("futuro") || qn.contains("conjug")) {
        out.put("phrase", E.langName + " · Gramática clave");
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
      if (qn.contains("cultura") || qn.contains("respeto") || qn.contains("etiqueta")) {
        out.put("phrase", E.cultureRule);
        out.put("tr", "Cultura y cortesía (" + E.langName + "):");
        out.put("exp", E.cultureRule);
        out.put("found", true);
        return out.toString();
      }

      // 3. Búsqueda profunda en ImparaOfflineAcademy (+350 frases reales de ESTE idioma)
      ArrayList<String[]> academy = ImparaOfflineAcademy.getPhrases(E.academyIdx, null);
      List<String> tokens = extractSearchTokens(core.isEmpty() ? qn : core);
      if (!tokens.isEmpty() && academy != null) {
        List<String[]> bestHits = new ArrayList<>();
        int bestScore = 0;
        for (String[] item : academy) {
          // item = { cat, target, es, note }
          String hay = normalize(item[0] + " " + item[1] + " " + item[2]);
          int score = 0;
          for (String tk : tokens) {
            if (hay.contains(tk)) score += (tk.length() >= 4 ? 3 : 1);
          }
          if (score > bestScore) {
            bestScore = score;
            bestHits.clear();
            bestHits.add(item);
          } else if (score == bestScore && score > 0 && bestHits.size() < 3) {
            bestHits.add(item);
          }
        }
        if (bestScore >= 3 && !bestHits.isEmpty()) {
          String[] top = bestHits.get(0);
          StringBuilder sb = new StringBuilder();
          sb.append("• Categoría: ").append(top[0]).append(" (").append(E.engineTag).append(")\n");
          if (bestHits.size() > 1) {
            sb.append("• Otros ejemplos reales:\n");
            for (int i = 1; i < bestHits.size(); i++) {
              sb.append("  - ").append(bestHits.get(i)[1])
                .append(" → ").append(bestHits.get(i)[2]).append("\n");
            }
          }
          sb.append("• Tip cultural: ").append(E.cultureRule);
          out.put("phrase", top[1]);
          out.put("tr", top[2]);
          out.put("exp", sb.toString().trim());
          out.put("found", true);
          return out.toString();
        }
      }

      // 4. Si es una frase muy libre fuera del banco offline, indicar paso directo a Gemma con el prompt de ESTE idioma
      out.put("phrase", "");
      out.put("tr", E.engineTag + " no encontró \"" + userQuery + "\" en el banco offline.");
      out.put("exp",
        "Toca el botón de abajo «🧠 Preguntar a " + E.teacherName
        + " con Gemma Local» para que el motor IA abierto te traduzca y explique \""
        + userQuery + "\" específicamente en " + E.langName + ".");
      out.put("found", false);
      return out.toString();
    } catch (Throwable t) {
      return "{\"engine\":\"MOTOR\",\"phrase\":\"\",\"tr\":\"Error interno\",\"exp\":\"\",\"found\":false}";
    }
  }

  private static List<String> extractSearchTokens(String s) {
    Set<String> stop = new HashSet<>(Arrays.asList(
      "como", "se", "dice", "en", "el", "la", "los", "las", "un", "una",
      "de", "del", "al", "que", "es", "por", "para", "con", "mi", "tu", "su", "me", "te"
    ));
    List<String> out = new ArrayList<>();
    for (String w : s.split("\\s+")) {
      if (w.length() >= 3 && !stop.contains(w)) out.add(w);
    }
    return out;
  }

  /**
   * Construye el prompt exclusivo del motor de ESE idioma para Gemma Local,
   * evitando que Gemma responda en italiano cuando estás estudiando otro idioma.
   */
  public static String buildGemmaPrompt(String langCode, String userQuery) {
    EngineSpec E = specFor(langCode);
    return "[INSTRUCCION DE MOTOR " + E.engineTag + "] "
      + "Actua EXCLUSIVAMENTE como " + E.teacherName + " de " + E.city
      + ", profesora nativa de " + E.langName + ". "
      + "NO respondas en italiano salvo que el idioma activo sea italiano. "
      + "Responde al alumno en " + E.langName + " con:\n"
      + "1) Frase exacta en " + E.langName + "\n"
      + "2) Traduccion clara al espanol\n"
      + "3) Pronunciacion fonetica facil\n"
      + "4) Regla clave (" + E.cultureRule + ")\n"
      + "Pregunta del alumno: " + userQuery;
  }
}

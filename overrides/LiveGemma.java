package com.germansilva.italianomaestro;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * LiveGemma Multilingüe 3D · Arquitectura nativa estilo Duolingo.
 * Conectado directamente a las burbujas reales de Gemma Local (a.chat),
 * ignorando las pistas de italiano y forzando el idioma de cada tutora.
 */
public class LiveGemma {
    private static final String PREF = "impara_gems_v2";
    private static final String KEY_LIST = "gems_json";
    private static final String KEY_ACTIVE = "active_gem";
    private static final String KEY_LANG_IDX = "parlora_active_lang_v4";
    private static final String KEY_XP = "parlora_xp_v4";
    private static final String KEY_NOTEBOOK_PREFIX = "parlora_nb_";
    private static final String KEY_CHAT_PREFIX = "parlora_chat_v2_";

    private static final Handler UI = new Handler(Looper.getMainLooper());
    private static TextToSpeech tts;
    private static boolean ttsReady = false;
    private static boolean autoLaunchedOnce = false;

    // =========================================================================
    // 1. MODELO DE LOS 8 IDIOMAS + 8 TUTORAS ANIMADAS + TEMARIO COMPLETO
    // =========================================================================
    static final class LangPack {
        final String id, name, shortName, englishName, flag, ttsTag, country;
        final String tutorName, tutorCity;
        final int acc1, acc2, skinColor, hairColor, outfitColor, lipColor;
        final String greeting, welcome, subtitle;
        final String[][] lessons;
        final String[][] verbs;
        final String[][] daily;

        LangPack(
            String id, String name, String shortName, String englishName, String flag, String ttsTag,
            String country, String tutorName, String tutorCity,
            int acc1, int acc2, int skinColor, int hairColor, int outfitColor, int lipColor,
            String greeting, String welcome, String subtitle,
            String[][] lessons, String[][] verbs, String[][] daily
        ) {
            this.id = id;
            this.name = name;
            this.shortName = shortName;
            this.englishName = englishName;
            this.flag = flag;
            this.ttsTag = ttsTag;
            this.country = country;
            this.tutorName = tutorName;
            this.tutorCity = tutorCity;
            this.acc1 = acc1;
            this.acc2 = acc2;
            this.skinColor = skinColor;
            this.hairColor = hairColor;
            this.outfitColor = outfitColor;
            this.lipColor = lipColor;
            this.greeting = greeting;
            this.welcome = welcome;
            this.subtitle = subtitle;
            this.lessons = lessons;
            this.verbs = verbs;
            this.daily = daily;
        }
    }

    private static final LangPack[] LANGS = new LangPack[] {
        new LangPack(
            "TL", "Filipino / Tagalo", "Tagalo", "Tagalog (Filipino)", "🇵🇭", "fil-PH", "Filipinas",
            "Maya", "Manila",
            0xFF38BDF8, 0xFFFACC15, 0xFFE8B594, 0xFF1E1B2E, 0xFF0284C7, 0xFFE11D48,
            "Kumusta ka!", "Maligayang pagdating!",
            "Tagalo real con respeto (Po/Opo), bar y vida diaria.",
            new String[][] {
                {"A1 · Saludos", "Magandang umaga po!", "¡Buenos días! (con respeto)", "Agrega 'po' para sonar educado y cercano."},
                {"A1 · Cortesía", "Maraming salamat po, Kuya!", "¡Muchas gracias, hermano!", "Kuya (hermano) y Ate (hermana) generan amistad inmediata."},
                {"A2 · Bar VIP", "Gusto mo ba ng yelo?", "¿Quieres hielo?", "Úsalo todos los días en barra y con compañeros."},
                {"A2 · Ayuda", "Puwede bang patulong sa baso?", "¿Me ayudas con los vasos?", "Frase real de trabajo en equipo."},
                {"B1 · Restaurante", "Heto na po ang inumin ninyo.", "Aquí tiene su bebida.", "Natural, respetuosa y fluida."},
                {"B2 · Conversación", "Saan ka pupunta pagkatapos ng shift?", "¿A dónde vas después del turno?", "Perfecta para charlar con amigos filipinos."}
            },
            new String[][] {
                {"Comer (Kain)", "Kumakain ako (Como)", "Kumain ako (Comí)", "Kakain ako (Comeré)"},
                {"Beber (Inom)", "Umiinom ako (Bebo)", "Uminom ako (Bebí)", "Iinom ako (Beberé)"},
                {"Trabajar (Trabaho)", "Nagtatrabaho ako (Trabajo)", "Nagtrabaho ako (Trabajé)", "Magtatrabaho ako (Trabajaré)"},
                {"Ir (Punta)", "Pumupunta ako (Voy)", "Pumunta ako (Fui)", "Pupunta ako (Iré)"}
            },
            new String[][] {
                {"Slang", "Tara! / Sige! / Lodi!", "¡Vamos! / ¡Dale! / ¡Crack!"},
                {"Amor", "Mahal kita / Ang ganda mo!", "Te amo / ¡Qué hermosa eres!"},
                {"Números", "Isa, Dalawa, Tatlo, Apat, Lima", "1, 2, 3, 4, 5"}
            }
        ),
        new LangPack(
            "ID", "Indonesio", "Indonesio", "Indonesian (Bahasa Indonesia)", "🇮🇩", "id-ID", "Indonesia",
            "Sari", "Bali",
            0xFFFB7185, 0xFFF97316, 0xFFDFA986, 0xFF191624, 0xFFE11D48, 0xFFBE123C,
            "Apa kabar?", "Selamat datang!",
            "Indonesio práctico sin conjugaciones difíciles.",
            new String[][] {
                {"A1 · Saludos", "Selamat pagi! Apa kabar?", "¡Buenos días! ¿Cómo estás?", "Pagi (mañana), Siang (mediodía), Sore (tarde), Malam (noche)."},
                {"A1 · Cortesía", "Terima kasih banyak, Mas!", "¡Muchas gracias, compañero!", "Usa 'Mas' para hombres y 'Mbak' para mujeres."},
                {"A2 · Bar VIP", "Mau pakai es batu?", "¿Quiere con hielo?", "Es batu = hielo en cubos."},
                {"A2 · Equipo", "Bisa bantu ambil gelas?", "¿Me ayudas a traer vasos?", "Rápida y muy amable."},
                {"B1 · Servicio", "Ini minumannya, silakan dinikmati!", "Aquí está su bebida, ¡disfrute!", "Sonará súper natural."},
                {"B2 · Charla", "Kamu mau makan apa hari ini?", "¿Qué quieres comer hoy?", "Ideal para el crew mess."}
            },
            new String[][] {
                {"Beber (Minum)", "Saya sedang minum (Bebo)", "Saya sudah minum (Bebí)", "Saya akan minum (Beberé)"},
                {"Comer (Makan)", "Saya sedang makan (Como)", "Saya sudah makan (Comí)", "Saya akan makan (Comeré)"},
                {"Trabajar (Kerja)", "Saya kerja hari ini (Trabajo)", "Saya sudah kerja (Trabajé)", "Saya akan kerja (Trabajaré)"},
                {"Ir (Pergi)", "Saya pergi sekarang (Voy)", "Saya sudah pergi (Fui)", "Saya akan pergi (Iré)"}
            },
            new String[][] {
                {"Slang", "Siap! / Mantap! / Santai aja!", "¡Listo! / ¡Brutal! / ¡Relájate!"},
                {"Amor", "Aku cinta kamu / Kamu cantik sekali", "Te amo / Eres muy hermosa"},
                {"Números", "Satu, Dua, Tiga, Empat, Lima", "1, 2, 3, 4, 5"}
            }
        ),
        new LangPack(
            "IT", "Italiano", "Italiano", "Italian", "🇮🇹", "it-IT", "Italia",
            "Sofía", "Roma",
            0xFF34D399, 0xFFF43F5E, 0xFFF4CCB0, 0xFF3B221A, 0xFF059669, 0xFFE11D48,
            "Ciao! Come stai?", "Benvenuto!",
            "Italiano real como se habla: frases, verbos y aperitivo.",
            new String[][] {
                {"A1 · Saludos", "Buongiorno! Come va oggi?", "¡Buenos días! ¿Cómo va hoy?", "Con clientes usa 'Buongiorno' y 'Buonasera'."},
                {"A1 · Cortesía", "Grazie mille! Figurati!", "¡Muchas gracias! ¡Faltaría más!", "'Figurati' suena 100% nativo."},
                {"A2 · Bar VIP", "Desidera con ghiaccio o liscio?", "¿Lo desea con hielo o solo?", "Pregunta elegante con 'Lei'."},
                {"A2 · Recomendación", "Le consiglio il nostro Negroni.", "Le recomiendo nuestro Negroni.", "Perfecta para hospitalidad VIP."},
                {"B1 · Restaurante", "Vorrei prenotare un tavolo per due.", "Quisiera reservar una mesa para dos.", "Usa siempre 'Vorrei' en vez de 'Voglio'."},
                {"B2 · Fluidez", "Non vedo l'ora di visitare Roma!", "¡No veo la hora de visitar Roma!", "Expresión muy usada en Italia."}
            },
            new String[][] {
                {"Beber (Bere)", "Io bevo (Bebo)", "Ho bevuto (Bebí)", "Berrò (Beberé)"},
                {"Preparar (Preparare)", "Io preparo (Preparo)", "Ho preparato (Preparé)", "Preparerò (Prepararé)"},
                {"Ir (Andare)", "Io vado (Voy)", "Sono andato (Fui)", "Andrò (Iré)"},
                {"Hablar (Parlare)", "Io parlo (Hablo)", "Ho parlato (Hablé)", "Parlerò (Hablaré)"}
            },
            new String[][] {
                {"Slang", "Dai! / Magari! / Boh! / Cin cin!", "¡Vamos! / ¡Ojalá! / ¡Ni idea! / ¡Salud!"},
                {"Amor", "Ti amo / Sei bellissima / Mi manchi", "Te amo / Eres bellísima / Te extraño"},
                {"Números", "Uno, Due, Tre, Quattro, Cinque", "1, 2, 3, 4, 5"}
            }
        ),
        new LangPack(
            "EN", "Inglés", "Inglés", "English", "🇺🇸", "en-US", "EE.UU. / UK",
            "Emma", "Londres",
            0xFF60A5FA, 0xFFF43F5E, 0xFFF7D4BC, 0xFF9A6533, 0xFF2563EB, 0xFFDB2777,
            "Hey! How is it going?", "Welcome aboard!",
            "Inglés fluido para hospitalidad 5 estrellas y vida diaria.",
            new String[][] {
                {"A1 · Saludos", "Good evening! How is your night going?", "¡Buenas noches! ¿Cómo va su noche?", "Tono cálido de hospitalidad."},
                {"A1 · Cortesía", "My pleasure! Anytime.", "¡Un placer! Cuando guste.", "Mucho más elegante que 'You're welcome'."},
                {"A2 · Bar VIP", "Would you like it neat or on the rocks?", "¿Lo desea solo o con hielo?", "Frase imprescindible en barra."},
                {"A2 · Upselling", "May I suggest our reserve tequila?", "¿Puedo sugerir nuestro tequila reserva?", "Aumenta ventas y propinas."},
                {"B1 · Equipo", "Behind you! Corner!", "¡Paso detrás! ¡Esquina!", "Seguridad profesional en barra."},
                {"B2 · Fluidez", "I'll have that right out for you.", "Se lo traigo enseguida.", "Suena natural y profesional."}
            },
            new String[][] {
                {"Servir (Pour)", "I pour (Sirvo)", "I poured (Serví)", "I will pour (Serviré)"},
                {"Ir (Go)", "I go (Voy)", "I went (Fui)", "I will go (Iré)"},
                {"Hacer (Make)", "I make (Hago)", "I made (Hice)", "I will make (Haré)"},
                {"Hablar (Speak)", "I speak (Hablo)", "I spoke (Hablé)", "I will speak (Hablaré)"}
            },
            new String[][] {
                {"Slang", "Coming right up! / No worries!", "¡Sale ya! / ¡Sin problema!"},
                {"Amor", "I love you / You look stunning", "Te amo / Te ves increíble"},
                {"Números", "One, Two, Three, Four, Five", "1, 2, 3, 4, 5"}
            }
        ),
        new LangPack(
            "DE", "Alemán", "Alemán", "German", "🇩🇪", "de-DE", "Alemania",
            "Lena", "Múnich",
            0xFFFBBF24, 0xFFEF4444, 0xFFF6D5BE, 0xFFD4A34A, 0xFFD97706, 0xFFE11D48,
            "Hallo! Wie geht es dir?", "Herzlich willkommen!",
            "Alemán claro paso a paso: orden verbal y trato formal.",
            new String[][] {
                {"A1 · Saludos", "Guten Abend! Was möchten Sie trinken?", "¡Buenas noches! ¿Qué desea beber?", "Usa siempre 'Sie' con huéspedes."},
                {"A1 · Cortesía", "Vielen Dank! Gern geschehen.", "¡Muchas gracias! Con mucho gusto.", "Cortesía impecable."},
                {"A2 · Bar VIP", "Mit Eis oder ohne Eis?", "¿Con hielo o sin hielo?", "Directa y fácil de pronunciar."},
                {"A2 · Servicio", "Kommt sofort! Zum Wohl!", "¡Sale enseguida! ¡Salud!", "Usa 'Zum Wohl' con vino y 'Prost' con cerveza."},
                {"B1 · Cuenta", "Die Rechnung, bitte.", "La cuenta, por favor.", "Todos los sustantivos llevan mayúscula."},
                {"B2 · Conversación", "Heute war eine tolle Schicht!", "¡Hoy fue un gran turno!", "Perfecta con colegas alemanes."}
            },
            new String[][] {
                {"Beber (Trinken)", "Ich trinke (Bebo)", "Ich habe getrunken (Bebí)", "Ich werde trinken (Beberé)"},
                {"Trabajar (Arbeiten)", "Ich arbeite (Trabajo)", "Ich habe gearbeitet (Trabajé)", "Ich werde arbeiten (Trabajaré)"},
                {"Ir (Gehen)", "Ich gehe (Voy)", "Ich bin gegangen (Fui)", "Ich werde gehen (Iré)"},
                {"Hablar (Sprechen)", "Ich spreche (Hablo)", "Ich habe gesprochen (Hablé)", "Ich werde sprechen (Hablaré)"}
            },
            new String[][] {
                {"Slang", "Alles klar! / Genau! / Feierabend!", "¡Todo claro! / ¡Exacto! / ¡Fin de turno!"},
                {"Amor", "Ich liebe dich / Du bist wunderschön", "Te amo / Eres hermosa"},
                {"Números", "Eins, Zwei, Drei, Vier, Fünf", "1, 2, 3, 4, 5"}
            }
        ),
        new LangPack(
            "FR", "Francés", "Francés", "French", "🇫🇷", "fr-FR", "Francia",
            "Camille", "París",
            0xFF818CF8, 0xFFF43F5E, 0xFFF5D0B5, 0xFF4A2511, 0xFF4F46E5, 0xFFBE123C,
            "Bonjour ! Comment ça va ?", "Bienvenue à bord !",
            "Francés elegante con pronunciación guiada y trato VIP.",
            new String[][] {
                {"A1 · Regla de Oro", "Bonjour ! Bienvenue au bar.", "¡Buenos días! Bienvenido al bar.", "En Francia di siempre Bonjour/Bonsoir primero."},
                {"A1 · Cortesía", "Merci beaucoup ! Je vous en prie.", "¡Muchas gracias! De nada (formal).", "Usa 'Vous' con clientes."},
                {"A2 · Bar VIP", "Avec glaçons ou sans glaçons ?", "¿Con hielo o sin hielo?", "Glaçons suena 'gla-són'."},
                {"A2 · Servicio", "Voici votre cocktail, bonne dégustation !", "¡Aquí tiene su cóctel, disfrute!", "Elegancia total."},
                {"B1 · Pedido", "Je voudrais un verre de vin rouge.", "Quisiera una copa de vino tinto.", "'Je voudrais' es la clave de cortesía."},
                {"B2 · Fluidez", "Pas de souci, ça arrive tout de suite !", "¡Sin problema, sale enseguida!", "Muy natural."}
            },
            new String[][] {
                {"Beber (Boire)", "Je bois (Bebo)", "J'ai bu (Bebí)", "Je boirai (Beberé)"},
                {"Preparar (Préparer)", "Je prépare (Preparo)", "J'ai préparé (Preparé)", "Je préparerai (Prepararé)"},
                {"Ir (Aller)", "Je vais (Voy)", "Je suis allé (Fui)", "J'irai (Iré)"},
                {"Hablar (Parler)", "Je parle (Hablo)", "J'ai parlé (Hablé)", "Je parlerai (Hablaré)"}
            },
            new String[][] {
                {"Slang", "C'est nickel ! / Ça marche ! / Santé !", "¡Impecable! / ¡Dale! / ¡Salud!"},
                {"Amor", "Je t'aime / Tu es magnifique", "Te amo / Eres magnífica"},
                {"Números", "Un, Deux, Trois, Quatre, Cinq", "1, 2, 3, 4, 5"}
            }
        ),
        new LangPack(
            "PT", "Portugués", "Portugués", "Portuguese (Brazil)", "🇧🇷", "pt-BR", "Brasil",
            "Clara", "Río de Janeiro",
            0xFF22C55E, 0xFFFACC15, 0xFFE2AE88, 0xFF2B1810, 0xFF16A34A, 0xFFE11D48,
            "Olá! Tudo bem?", "Seja bem-vindo!",
            "Portugués brasileño cálido, musical y listo para conversar.",
            new String[][] {
                {"A1 · Saludos", "Oi! Tudo bem com você?", "¡Hola! ¿Todo bien contigo?", "Calidez inmediata."},
                {"A1 · Cortesía", "Muito obrigado! Pois não!", "¡Muchas gracias! ¡Con mucho gusto!", "Obrigado (hombre) / Obrigada (mujer)."},
                {"A2 · Bar VIP", "Com gelo ou sem gelo?", "¿Con hielo o sin hielo?", "Directa y clara."},
                {"A2 · Servicio", "Aqui está sua Caipirinha bem gelada!", "¡Aquí está su Caipirinha bien fría!", "Famosa y querida a bordo."},
                {"B1 · Charla", "O que você gostaria de beber hoje?", "¿Qué le gustaría beber hoy?", "Sonará súper profesional."},
                {"B2 · Fluidez", "Bora aproveitar a noite, saúde!", "¡Vamos a disfrutar la noche, salud!", "Ritmo brasileño auténtico."}
            },
            new String[][] {
                {"Beber (Beber)", "Eu bebo (Bebo)", "Eu bebi (Bebí)", "Eu vou beber (Beberé)"},
                {"Preparar (Preparar)", "Eu preparo (Preparo)", "Eu preparei (Preparé)", "Eu vou preparar (Prepararé)"},
                {"Ir (Ir)", "Eu vou (Voy)", "Eu fui (Fui)", "Eu irei (Iré)"},
                {"Hablar (Falar)", "Eu falo (Hablo)", "Eu falei (Hablé)", "Eu vou falar (Hablaré)"}
            },
            new String[][] {
                {"Slang", "Beleza! / Valeu! / Show de bola!", "¡Genial! / ¡Gracias! / ¡Excelente!"},
                {"Amor", "Eu te amo / Você é linda", "Te amo / Eres linda"},
                {"Números", "Um, Dois, Três, Quatro, Cinco", "1, 2, 3, 4, 5"}
            }
        ),
        new LangPack(
            "ES", "Español", "Español", "Spanish", "🇪🇸", "es-ES", "Mundo Hispano",
            "Nova", "Madrid",
            0xFFF59E0B, 0xFFEF4444, 0xFFEEC09E, 0xFF291711, 0xFFEA580C, 0xFFE11D48,
            "¡Hola! ¿Cómo estás?", "¡Bienvenido a bordo!",
            "Español de excelencia, vocabulario profesional y expresión.",
            new String[][] {
                {"A1 · Bienvenida", "¡Buenas noches! Bienvenido al salón VIP.", "Saludo profesional de alto nivel.", "Vocalización clara y sonrisa."},
                {"A2 · Mixología", "¿Prefiere su cóctel con hielo grande o solo?", "Servicio de barra 5 estrellas.", "Precisión y cortesía."},
                {"B1 · Recomendación", "Le sugiero nuestro destilado reserva de la casa.", "Upselling elegante.", "Genera confianza."},
                {"B2 · Fluidez", "Será un placer prepararlo a su gusto.", "Hospitalidad impecable.", "Cierre profesional."}
            },
            new String[][] {
                {"Preparar", "Preparo", "Preparé", "Prepararé"},
                {"Servir", "Sirvo", "Serví", "Serviré"},
                {"Recomendar", "Recomiendo", "Recomendé", "Recomendaré"},
                {"Viajar", "Viajo", "Viajé", "Viajaré"}
            },
            new String[][] {
                {"Expresiones", "¡Pura vida! / ¡De una! / ¡Bárbaro!", "Expresiones de Latinoamérica"},
                {"Cortesía", "Con mucho gusto / A la orden", "Hospitalidad cálida"},
                {"Números", "Uno, Dos, Tres, Cuatro, Cinco", "1, 2, 3, 4, 5"}
            }
        )
    };

    // =========================================================================
    // 2. UTILIDADES VISUALES 3D (BOTONES CON RELIEVE, BRILLO Y HUNDIMIENTO REAL)
    // =========================================================================
    public static GradientDrawable glassPill(int fill, int stroke, int radiusDp, Context c) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setStroke(dp(c, 1.2f), stroke);
        gd.setCornerRadius(dp(c, radiusDp));
        return gd;
    }

    private static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    private static Drawable make3DButtonBg(Context c, int topColor, int botColor, int lipColor, int strokeColor, int radiusDp) {
        GradientDrawable lip = new GradientDrawable();
        lip.setColor(lipColor);
        lip.setCornerRadius(dp(c, radiusDp));

        GradientDrawable face = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, new int[] { topColor, botColor });
        face.setCornerRadius(dp(c, radiusDp));
        face.setStroke(dp(c, 1.2f), strokeColor);

        GradientDrawable sheen = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, new int[] { 0x45FFFFFF, 0x00FFFFFF });
        sheen.setCornerRadius(dp(c, radiusDp));

        LayerDrawable ld = new LayerDrawable(new Drawable[] { lip, face, sheen });
        ld.setLayerInset(0, 0, dp(c, 4), 0, 0);
        ld.setLayerInset(1, 0, 0, 0, dp(c, 4));
        ld.setLayerInset(2, dp(c, 2), dp(c, 1), dp(c, 2), dp(c, 16));
        return ld;
    }

    private static Drawable make3DGlassCard(Context c, int borderCol, int radiusDp) {
        GradientDrawable lip = new GradientDrawable();
        lip.setColor(0xE802050E);
        lip.setCornerRadius(dp(c, radiusDp));

        GradientDrawable face = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR, new int[] { 0xE61C294A, 0xF20A1022 });
        face.setCornerRadius(dp(c, radiusDp));
        face.setStroke(dp(c, 1.2f), borderCol);

        LayerDrawable ld = new LayerDrawable(new Drawable[] { lip, face });
        ld.setLayerInset(0, 0, dp(c, 4), 0, 0);
        ld.setLayerInset(1, 0, 0, 0, dp(c, 4));
        return ld;
    }

    private static void attach3DPressEffect(final View v) {
        v.setOnTouchListener((view, ev) -> {
            int act = ev.getAction();
            if (act == MotionEvent.ACTION_DOWN) {
                view.animate().translationY(dp(view.getContext(), 3f)).scaleX(0.97f).scaleY(0.97f).setDuration(80).start();
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                view.animate().translationY(0f).scaleX(1f).scaleY(1f).setDuration(110).start();
            }
            return false;
        });
    }

    private static TextView create3DPrimaryBtn(Context c, String label, int acc1, int acc2, View.OnClickListener click) {
        TextView b = new TextView(c);
        b.setText(label);
        b.setGravity(Gravity.CENTER);
        b.setTextColor(0xFF040711);
        b.setTextSize(13.5f);
        b.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        b.setPadding(dp(c, 14), dp(c, 11), dp(c, 14), dp(c, 14));
        b.setBackground(make3DButtonBg(c, acc1, acc2, 0xFF040C1C, 0xAAFFFFFF, 16));
        b.setElevation(dp(c, 6));
        attach3DPressEffect(b);
        b.setOnClickListener(click);
        return b;
    }

    private static TextView create3DDarkBtn(Context c, String label, int strokeCol, View.OnClickListener click) {
        TextView b = new TextView(c);
        b.setText(label);
        b.setGravity(Gravity.CENTER);
        b.setTextColor(0xFFF1F5F9);
        b.setTextSize(13f);
        b.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        b.setPadding(dp(c, 14), dp(c, 11), dp(c, 14), dp(c, 14));
        b.setBackground(make3DButtonBg(c, 0xFF28385E, 0xFF10182E, 0xFF02050E, strokeCol, 16));
        b.setElevation(dp(c, 5));
        attach3DPressEffect(b);
        b.setOnClickListener(click);
        return b;
    }

    // =========================================================================
    // 3. TTS NATIVO MULTILINGÜE + PERSISTENCIA (XP, CUADERNO, HISTORIAL CHAT)
    // =========================================================================
    private static void speak(Context ctx, String raw, String langTag, float rate) {
        if (ctx == null || TextUtils.isEmpty(raw)) return;
        final String clean = raw.replaceAll("[\\*#_`]", " ").trim();
        if (clean.isEmpty()) return;
        final Locale loc = parseLocale(langTag);
        final float safeRate = Math.max(0.55f, Math.min(1.35f, rate));

        Runnable go = () -> {
            try {
                if (tts != null) {
                    tts.setLanguage(loc);
                    tts.setSpeechRate(safeRate);
                    tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "lg_" + System.currentTimeMillis());
                }
            } catch (Throwable ignored) {}
        };
        if (tts == null) {
            tts = new TextToSpeech(ctx.getApplicationContext(), status -> {
                ttsReady = (status == TextToSpeech.SUCCESS);
                if (ttsReady) go.run();
            });
        } else if (ttsReady) {
            go.run();
        }
    }

    private static Locale parseLocale(String tag) {
        if (tag == null) return Locale.ITALY;
        switch (tag) {
            case "fil-PH": return new Locale("fil", "PH");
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

    private static int getXp(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY_XP, 120);
    }

    private static int addXp(Context c, int delta) {
        int next = getXp(c) + Math.max(1, delta);
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putInt(KEY_XP, next).apply();
        return next;
    }

    private static int getSavedLangIdx(Context c) {
        int idx = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY_LANG_IDX, 0);
        return (idx >= 0 && idx < LANGS.length) ? idx : 0;
    }

    private static void saveLangIdx(Context c, int idx) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putInt(KEY_LANG_IDX, idx).apply();
    }

    private static JSONArray loadNotebook(Context c, String langId) {
        String raw = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_NOTEBOOK_PREFIX + langId, "[]");
        try { return new JSONArray(raw); } catch (Exception e) { return new JSONArray(); }
    }

    private static void saveToNotebook(Context c, String langId, String phrase, String meaning) {
        try {
            JSONArray arr = loadNotebook(c, langId);
            JSONObject obj = new JSONObject();
            obj.put("p", phrase);
            obj.put("m", meaning);
            arr.put(obj);
            c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
                .putString(KEY_NOTEBOOK_PREFIX + langId, arr.toString()).apply();
            addXp(c, 5);
            Toast.makeText(c, "Guardado en tu cuaderno (+5 XP)", Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) {}
    }

    private static JSONArray loadChatHistory(Context c, LangPack lang) {
        String raw = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_CHAT_PREFIX + lang.id, null);
        if (raw != null) {
            try {
                JSONArray arr = new JSONArray(raw);
                if (arr.length() > 0) return arr;
            } catch (Exception ignored) {}
        }
        JSONArray init = new JSONArray();
        try {
            JSONObject welcome = new JSONObject();
            welcome.put("u", false);
            welcome.put("t", lang.greeting + " " + lang.welcome + "\n\nSoy " + lang.tutorName
                + " (" + lang.tutorCity + "), tu profesora de " + lang.name
                + " conectada al motor Gemma Local.\nEscríbeme cualquier palabra, frase o pregunta y te respondo en " + lang.shortName + ".");
            init.put(welcome);
        } catch (Exception ignored) {}
        return init;
    }

    private static void saveChatHistory(Context c, String langId, JSONArray arr) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putString(KEY_CHAT_PREFIX + langId, arr.toString()).apply();
    }

    // =========================================================================
    // 4. BARRA FLOTANTE + APERTURA AUTOMÁTICA ESTILO DUOLINGO AL INICIAR
    // =========================================================================
    public static View buildFloatingBar(final MainActivity a) {
        LinearLayout bar = new LinearLayout(a);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        int p = dp(a, 6);
        bar.setPadding(p, p, p, p);

        TextView worldBtn = new TextView(a);
        worldBtn.setText("🌍 Idiomas 3D");
        worldBtn.setTextColor(0xFF040711);
        worldBtn.setTextSize(12f);
        worldBtn.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        worldBtn.setPadding(dp(a, 14), dp(a, 6), dp(a, 14), dp(a, 9));
        worldBtn.setBackground(make3DButtonBg(a, 0xFF38BDF8, 0xFF818CF8, 0xFF071326, 0xAAFFFFFF, 20));
        attach3DPressEffect(worldBtn);
        worldBtn.setOnClickListener(v -> openDuolingoLauncher(a));

        TextView liveBtn = new TextView(a);
        liveBtn.setText("Live");
        liveBtn.setTextColor(Color.parseColor("#E0F2FE"));
        liveBtn.setTextSize(12f);
        liveBtn.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        liveBtn.setPadding(dp(a, 14), dp(a, 6), dp(a, 14), dp(a, 6));
        liveBtn.setBackground(glassPill(Color.parseColor("#CC0A192F"), Color.parseColor("#38BDF8"), 20, a));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(a, 8);
        liveBtn.setLayoutParams(lp);
        liveBtn.setOnClickListener(v -> openLive(a));

        TextView gemsBtn = new TextView(a);
        gemsBtn.setText("Gems");
        gemsBtn.setTextColor(Color.parseColor("#F3E8FF"));
        gemsBtn.setTextSize(12f);
        gemsBtn.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        gemsBtn.setPadding(dp(a, 14), dp(a, 6), dp(a, 14), dp(a, 6));
        gemsBtn.setBackground(glassPill(Color.parseColor("#CC160D29"), Color.parseColor("#A855F7"), 20, a));
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-2, -2);
        gp.leftMargin = dp(a, 8);
        gemsBtn.setLayoutParams(gp);
        gemsBtn.setOnClickListener(v -> openGems(a));

        bar.addView(worldBtn);
        bar.addView(liveBtn);
        bar.addView(gemsBtn);

        if (!autoLaunchedOnce) {
            autoLaunchedOnce = true;
            UI.postDelayed(() -> {
                try {
                    if (!a.isFinishing()) openDuolingoLauncher(a);
                } catch (Throwable ignored) {}
            }, 420L);
        }
        return bar;
    }

    // =========================================================================
    // 5. PANTALLA DE BIENVENIDA ESTILO DUOLINGO (ELEGIR IDIOMA AL ABRIR)
    // =========================================================================
    public static void openDuolingoLauncher(final MainActivity a) {
        final Dialog d = new Dialog(a, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout root = new FrameLayout(a);
        root.setBackgroundColor(0xFF040711);

        final Space3DView bg3d = new Space3DView(a, LANGS[getSavedLangIdx(a)].acc1);
        root.addView(bg3d, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout ui = new LinearLayout(a);
        ui.setOrientation(LinearLayout.VERTICAL);
        ui.setPadding(dp(a, 18), dp(a, 34), dp(a, 18), dp(a, 20));

        LinearLayout top = new LinearLayout(a);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleBox = new LinearLayout(a);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        TextView ey = new TextView(a);
        ey.setText("PARLORA 3D · MOTOR GEMMA LOCAL");
        ey.setTextColor(0xFF38BDF8);
        ey.setTextSize(10.5f);
        ey.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

        TextView ttl = new TextView(a);
        ttl.setText("¿Qué idioma quieres practicar hoy?");
        ttl.setTextColor(Color.WHITE);
        ttl.setTextSize(22f);
        ttl.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        ttl.setPadding(0, dp(a, 4), 0, dp(a, 2));

        TextView sub = new TextView(a);
        sub.setText("Cada idioma tiene su ventana propia, cursos, verbos y tutora animada con Gemma.");
        sub.setTextColor(0xFFCBD5E1);
        sub.setTextSize(12.5f);

        titleBox.addView(ey);
        titleBox.addView(ttl);
        titleBox.addView(sub);

        TextView closeBtn = create3DDarkBtn(a, "✕", 0x44FFFFFF, v -> d.dismiss());
        closeBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 44), dp(a, 44)));
        closeBtn.setPadding(0, 0, 0, dp(a, 4));
        top.addView(titleBox);
        top.addView(closeBtn);
        ui.addView(top);

        ScrollView sv = new ScrollView(a);
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(-1, 0, 1f);
        svLp.topMargin = dp(a, 16);
        sv.setLayoutParams(svLp);

        LinearLayout grid = new LinearLayout(a);
        grid.setOrientation(LinearLayout.VERTICAL);
        int activeIdx = getSavedLangIdx(a);

        for (int i = 0; i < LANGS.length; i += 2) {
            LinearLayout row = new LinearLayout(a);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
            rowLp.bottomMargin = dp(a, 12);
            row.setLayoutParams(rowLp);

            for (int col = 0; col < 2; col++) {
                int idx = i + col;
                if (idx >= LANGS.length) break;
                final int langIdx = idx;
                final LangPack lp = LANGS[idx];
                boolean isSel = (idx == activeIdx);

                LinearLayout card = new LinearLayout(a);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setGravity(Gravity.CENTER_HORIZONTAL);
                card.setPadding(dp(a, 12), dp(a, 14), dp(a, 12), dp(a, 16));
                card.setBackground(make3DGlassCard(a, isSel ? lp.acc1 : 0x33FFFFFF, 22));
                attach3DPressEffect(card);

                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2, 1f);
                if (col == 0) clp.rightMargin = dp(a, 6);
                else clp.leftMargin = dp(a, 6);
                card.setLayoutParams(clp);

                TutorAvatarView av = new TutorAvatarView(a, lp);
                av.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 68), dp(a, 68)));
                card.addView(av);

                TextView fl = new TextView(a);
                fl.setText(lp.flag + " " + lp.shortName);
                fl.setTextColor(Color.WHITE);
                fl.setTextSize(15f);
                fl.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
                fl.setPadding(0, dp(a, 8), 0, 0);
                card.addView(fl);

                TextView tn = new TextView(a);
                tn.setText("Tutora " + lp.tutorName);
                tn.setTextColor(lp.acc1);
                tn.setTextSize(11.5f);
                tn.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
                card.addView(tn);

                TextView gr = new TextView(a);
                gr.setText(lp.greeting);
                gr.setTextColor(0xFF94A3B8);
                gr.setTextSize(11f);
                gr.setGravity(Gravity.CENTER);
                gr.setPadding(0, dp(a, 3), 0, 0);
                card.addView(gr);

                card.setOnClickListener(v -> {
                    saveLangIdx(a, langIdx);
                    d.dismiss();
                    openLanguageWindow(a, langIdx, 0);
                });
                row.addView(card);
            }
            grid.addView(row);
        }

        sv.addView(grid);
        ui.addView(sv);

        TextView origBtn = create3DDarkBtn(a, "🇮🇹 Ir a pantalla clásica de Sofía", 0x4434D399, v -> d.dismiss());
        LinearLayout.LayoutParams obLp = new LinearLayout.LayoutParams(-1, -2);
        obLp.topMargin = dp(a, 8);
        origBtn.setLayoutParams(obLp);
        ui.addView(origBtn);

        root.addView(ui, new FrameLayout.LayoutParams(-1, -1));
        d.setOnDismissListener(di -> bg3d.stop());
        d.setContentView(root);
        d.show();
    }

    // =========================================================================
    // 6. VENTANA DEDICADA POR IDIOMA (INICIO · ESTUDIAR · TUTORA GEMMA · CUADERNO)
    // =========================================================================
    public static void openLanguageWindow(final MainActivity a, final int langIdx, int initialTab) {
        final LangPack L = LANGS[Math.max(0, Math.min(langIdx, LANGS.length - 1))];
        saveLangIdx(a, langIdx);

        final Dialog d = new Dialog(a, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout root = new FrameLayout(a);
        root.setBackgroundColor(0xFF040711);

        final Space3DView bg3d = new Space3DView(a, L.acc1);
        root.addView(bg3d, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout shell = new LinearLayout(a);
        shell.setOrientation(LinearLayout.VERTICAL);

        // --- CABECERA ESTILO DUOLINGO ---
        LinearLayout header = new LinearLayout(a);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(0xCC060B1A);
        header.setPadding(dp(a, 14), dp(a, 34), dp(a, 14), dp(a, 12));

        TextView langSwitch = create3DDarkBtn(a, L.flag + " " + L.shortName + " ▾", L.acc1, v -> {
            d.dismiss();
            openDuolingoLauncher(a);
        });
        langSwitch.setPadding(dp(a, 12), dp(a, 7), dp(a, 12), dp(a, 10));
        langSwitch.setTextSize(12.5f);

        final TextView xpTv = new TextView(a);
        xpTv.setText("⚡ " + getXp(a) + " XP");
        xpTv.setTextColor(L.acc1);
        xpTv.setTextSize(12.5f);
        xpTv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        xpTv.setGravity(Gravity.CENTER);
        xpTv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        TextView livePill = create3DPrimaryBtn(a, "🎙 Live", L.acc1, L.acc2, v -> openLiveForLang(a, L));
        livePill.setPadding(dp(a, 12), dp(a, 7), dp(a, 12), dp(a, 10));
        livePill.setTextSize(12f);

        header.addView(langSwitch);
        header.addView(xpTv);
        header.addView(livePill);
        shell.addView(header);

        // --- CONTENEDOR DE PESTAÑAS ---
        final FrameLayout contentHost = new FrameLayout(a);
        contentHost.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1f));
        shell.addView(contentHost);

        // --- DOCK INFERIOR 3D ---
        LinearLayout dock = new LinearLayout(a);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setBackgroundColor(0xEE060B18);
        dock.setPadding(dp(a, 8), dp(a, 8), dp(a, 8), dp(a, 14));

        final String[] tabIcons = { "🏠", "📚", "✨", "📓" };
        final String[] tabNames = { "Inicio", "Estudiar", L.tutorName, "Cuaderno" };
        final LinearLayout[] tabViews = new LinearLayout[4];
        final TextView[] tabLabels = new TextView[4];
        final int[] curTab = { initialTab };
        final TutorAvatarView[] activeTutorAv = { null };
        final Handler chatHandler = new Handler(Looper.getMainLooper());

        final Runnable[] renderTabRef = new Runnable[1];
        renderTabRef[0] = () -> {
            xpTv.setText("⚡ " + getXp(a) + " XP");
            for (int i = 0; i < 4; i++) {
                boolean on = (i == curTab[0]);
                tabViews[i].setBackground(on
                    ? make3DButtonBg(a, L.acc1, L.acc2, 0xFF040C1C, 0xCCFFFFFF, 18)
                    : make3DButtonBg(a, 0xFF223052, 0xFF0E1528, 0xFF02050E, 0x26FFFFFF, 18));
                tabViews[i].setTranslationY(on ? -dp(a, 4) : 0);
                tabLabels[i].setTextColor(on ? 0xFF040711 : 0xFFCBD5E1);
            }
            contentHost.removeAllViews();
            if (curTab[0] == 0) {
                contentHost.addView(buildHomeTab(a, L, () -> { curTab[0] = 1; renderTabRef[0].run(); },
                    () -> { curTab[0] = 2; renderTabRef[0].run(); },
                    () -> { curTab[0] = 3; renderTabRef[0].run(); }));
            } else if (curTab[0] == 1) {
                contentHost.addView(buildStudyTab(a, L, () -> xpTv.setText("⚡ " + getXp(a) + " XP")));
            } else if (curTab[0] == 2) {
                contentHost.addView(buildTutorTab(a, L, chatHandler, activeTutorAv, () -> xpTv.setText("⚡ " + getXp(a) + " XP")));
            } else {
                contentHost.addView(buildNotebookTab(a, L, renderTabRef[0]));
            }
        };

        for (int i = 0; i < 4; i++) {
            final int tabIndex = i;
            LinearLayout tab = new LinearLayout(a);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(a, 4), dp(a, 7), dp(a, 4), dp(a, 10));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
            tlp.leftMargin = dp(a, 3);
            tlp.rightMargin = dp(a, 3);
            tab.setLayoutParams(tlp);

            TextView ic = new TextView(a);
            ic.setText(tabIcons[i]);
            ic.setTextSize(17f);
            ic.setGravity(Gravity.CENTER);

            TextView lb = new TextView(a);
            lb.setText(tabNames[i]);
            lb.setTextSize(10.5f);
            lb.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            lb.setGravity(Gravity.CENTER);

            tab.addView(ic);
            tab.addView(lb);
            attach3DPressEffect(tab);
            tab.setOnClickListener(v -> {
                curTab[0] = tabIndex;
                renderTabRef[0].run();
            });
            tabViews[i] = tab;
            tabLabels[i] = lb;
            dock.addView(tab);
        }
        shell.addView(dock);

        root.addView(shell, new FrameLayout.LayoutParams(-1, -1));
        d.setOnDismissListener(di -> {
            bg3d.stop();
            chatHandler.removeCallbacksAndMessages(null);
            if (activeTutorAv[0] != null) activeTutorAv[0].stop();
        });
        d.setContentView(root);
        d.show();
        renderTabRef[0].run();
    }

    // --- PESTAÑA 0: INICIO ---
    private static View buildHomeTab(
        final MainActivity a, final LangPack L,
        final Runnable goStudy, final Runnable goTutor, final Runnable goNotebook
    ) {
        ScrollView sv = new ScrollView(a);
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(a, 16), dp(a, 14), dp(a, 16), dp(a, 24));

        LinearLayout hero = new LinearLayout(a);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(a, 18), dp(a, 18), dp(a, 18), dp(a, 20));
        hero.setBackground(make3DGlassCard(a, L.acc1, 24));

        TextView hi = new TextView(a);
        hi.setText(L.flag + "  " + L.greeting);
        hi.setTextColor(L.acc1);
        hi.setTextSize(13f);
        hi.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

        TextView h1 = new TextView(a);
        h1.setText("Tu " + L.shortName.toLowerCase() + ",\ncomo se habla.");
        h1.setTextColor(Color.WHITE);
        h1.setTextSize(25f);
        h1.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        h1.setPadding(0, dp(a, 6), 0, dp(a, 4));

        TextView hp = new TextView(a);
        hp.setText(L.subtitle);
        hp.setTextColor(0xFFCBD5E1);
        hp.setTextSize(13f);
        hp.setPadding(0, 0, 0, dp(a, 14));

        LinearLayout ctaRow = new LinearLayout(a);
        ctaRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView bStart = create3DPrimaryBtn(a, "▶ Empezar hoy", L.acc1, L.acc2, v -> goStudy.run());
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp1.rightMargin = dp(a, 6);
        bStart.setLayoutParams(lp1);

        TextView bTalk = create3DDarkBtn(a, "Hablar con " + L.tutorName, L.acc1, v -> goTutor.run());
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp2.leftMargin = dp(a, 6);
        bTalk.setLayoutParams(lp2);

        ctaRow.addView(bStart);
        ctaRow.addView(bTalk);

        hero.addView(hi);
        hero.addView(h1);
        hero.addView(hp);
        hero.addView(ctaRow);
        box.addView(hero);

        LinearLayout midRow = new LinearLayout(a);
        midRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(-1, -2);
        mrLp.topMargin = dp(a, 12);
        midRow.setLayoutParams(mrLp);

        TextView bNb = create3DDarkBtn(a, "📓 Mi cuaderno", 0x33FFFFFF, v -> goNotebook.run());
        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(0, -2, 1f);
        nLp.rightMargin = dp(a, 6);
        bNb.setLayoutParams(nLp);

        TextView bLive = create3DDarkBtn(a, "🎙 Llamada Live", L.acc1, v -> openLiveForLang(a, L));
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0, -2, 1f);
        lLp.leftMargin = dp(a, 6);
        bLive.setLayoutParams(lLp);

        midRow.addView(bNb);
        midRow.addView(bLive);
        box.addView(midRow);

        TextView sec = new TextView(a);
        sec.setText("Tu ruta de hoy");
        sec.setTextColor(Color.WHITE);
        sec.setTextSize(17f);
        sec.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        sec.setPadding(dp(a, 4), dp(a, 18), 0, dp(a, 10));
        box.addView(sec);

        LinearLayout g1 = new LinearLayout(a);
        g1.setOrientation(LinearLayout.HORIZONTAL);
        g1.addView(makeRouteTile(a, L, "Estudia hoy ›", "Frases clave · 15 min", goStudy, true));
        g1.addView(makeRouteTile(a, L, "Verbos reales ›", "Presente, pasado y futuro", goStudy, false));
        box.addView(g1);

        LinearLayout g2 = new LinearLayout(a);
        g2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams g2Lp = new LinearLayout.LayoutParams(-1, -2);
        g2Lp.topMargin = dp(a, 10);
        g2.setLayoutParams(g2Lp);
        g2.addView(makeRouteTile(a, L, "Curso A1–C2 ›", "Lecciones con voz nativa", goStudy, true));
        g2.addView(makeRouteTile(a, L, "Tutora " + L.tutorName + " ›", "Motor Gemma Local", goTutor, false));
        box.addView(g2);

        LinearLayout tCard = new LinearLayout(a);
        tCard.setOrientation(LinearLayout.HORIZONTAL);
        tCard.setGravity(Gravity.CENTER_VERTICAL);
        tCard.setPadding(dp(a, 14), dp(a, 14), dp(a, 14), dp(a, 16));
        tCard.setBackground(make3DGlassCard(a, L.acc1, 22));
        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(-1, -2);
        tcLp.topMargin = dp(a, 14);
        tCard.setLayoutParams(tcLp);
        attach3DPressEffect(tCard);

        TutorAvatarView miniAv = new TutorAvatarView(a, L);
        miniAv.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 54), dp(a, 54)));
        tCard.addView(miniAv);

        LinearLayout tInfo = new LinearLayout(a);
        tInfo.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tiLp = new LinearLayout.LayoutParams(0, -2, 1f);
        tiLp.leftMargin = dp(a, 12);
        tInfo.setLayoutParams(tiLp);

        TextView t1 = new TextView(a);
        t1.setText(L.tutorName + " está aquí (" + L.shortName + ")");
        t1.setTextColor(Color.WHITE);
        t1.setTextSize(15f);
        t1.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

        TextView t2 = new TextView(a);
        t2.setText("Pregunta, conversa o pide ejemplos con Gemma Local.");
        t2.setTextColor(0xFF94A3B8);
        t2.setTextSize(12f);

        tInfo.addView(t1);
        tInfo.addView(t2);
        tCard.addView(tInfo);
        tCard.setOnClickListener(v -> goTutor.run());
        box.addView(tCard);

        sv.addView(box);
        return sv;
    }

    private static View makeRouteTile(
        Context c, LangPack L, String title, String sub, Runnable click, boolean isLeft
    ) {
        LinearLayout tile = new LinearLayout(c);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(c, 14), dp(c, 14), dp(c, 14), dp(c, 18));
        tile.setBackground(make3DGlassCard(c, 0x30FFFFFF, 20));
        attach3DPressEffect(tile);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        if (isLeft) lp.rightMargin = dp(c, 5);
        else lp.leftMargin = dp(c, 5);
        tile.setLayoutParams(lp);

        TextView t1 = new TextView(c);
        t1.setText(title);
        t1.setTextColor(Color.WHITE);
        t1.setTextSize(14.5f);
        t1.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

        TextView t2 = new TextView(c);
        t2.setText(sub);
        t2.setTextColor(0xFF94A3B8);
        t2.setTextSize(11.5f);
        t2.setPadding(0, dp(c, 4), 0, 0);

        tile.addView(t1);
        tile.addView(t2);
        tile.setOnClickListener(v -> click.run());
        return tile;
    }

    // --- PESTAÑA 1: ESTUDIAR ---
    private static View buildStudyTab(final MainActivity a, final LangPack L, final Runnable onXpChange) {
        ScrollView sv = new ScrollView(a);
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(a, 16), dp(a, 14), dp(a, 16), dp(a, 24));

        TextView h1 = new TextView(a);
        h1.setText(L.flag + " Curso " + L.name + " · A1–C2");
        h1.setTextColor(Color.WHITE);
        h1.setTextSize(18f);
        h1.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        h1.setPadding(0, 0, 0, dp(a, 10));
        box.addView(h1);

        for (String[] lsn : L.lessons) {
            LinearLayout card = new LinearLayout(a);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(a, 14), dp(a, 12), dp(a, 14), dp(a, 16));
            card.setBackground(make3DGlassCard(a, 0x33FFFFFF, 20));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
            clp.bottomMargin = dp(a, 10);
            card.setLayoutParams(clp);

            TextView tag = new TextView(a);
            tag.setText(lsn[0].toUpperCase(Locale.ROOT));
            tag.setTextColor(L.acc1);
            tag.setTextSize(10.5f);
            tag.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

            TextView fr = new TextView(a);
            fr.setText(lsn[1]);
            fr.setTextColor(Color.WHITE);
            fr.setTextSize(16.5f);
            fr.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            fr.setPadding(0, dp(a, 4), 0, dp(a, 2));

            TextView tr = new TextView(a);
            tr.setText(lsn[2]);
            tr.setTextColor(0xFFBAE6FD);
            tr.setTextSize(13.5f);

            TextView nt = new TextView(a);
            nt.setText(lsn[3]);
            nt.setTextColor(0xFF94A3B8);
            nt.setTextSize(12f);
            nt.setPadding(0, dp(a, 4), 0, dp(a, 10));

            LinearLayout act = new LinearLayout(a);
            act.setOrientation(LinearLayout.HORIZONTAL);
            TextView bPlay = create3DPrimaryBtn(a, "▶ Oír", L.acc1, L.acc2, v -> {
                speak(a, lsn[1], L.ttsTag, 1.0f);
                addXp(a, 5);
                onXpChange.run();
            });
            bPlay.setPadding(dp(a, 12), dp(a, 6), dp(a, 12), dp(a, 9));
            bPlay.setTextSize(12f);

            TextView bSlow = create3DDarkBtn(a, "🐢 Lento", 0x33FFFFFF, v -> speak(a, lsn[1], L.ttsTag, 0.72f));
            bSlow.setPadding(dp(a, 12), dp(a, 6), dp(a, 12), dp(a, 9));
            bSlow.setTextSize(12f);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2);
            slp.leftMargin = dp(a, 8);
            bSlow.setLayoutParams(slp);

            TextView bSave = create3DDarkBtn(a, "♡ Guardar", 0x33FFFFFF, v -> {
                saveToNotebook(a, L.id, lsn[1], lsn[2]);
                onXpChange.run();
            });
            bSave.setPadding(dp(a, 12), dp(a, 6), dp(a, 12), dp(a, 9));
            bSave.setTextSize(12f);
            LinearLayout.LayoutParams svlp = new LinearLayout.LayoutParams(-2, -2);
            svlp.leftMargin = dp(a, 8);
            bSave.setLayoutParams(svlp);

            act.addView(bPlay);
            act.addView(bSlow);
            act.addView(bSave);

            card.addView(tag);
            card.addView(fr);
            card.addView(tr);
            card.addView(nt);
            card.addView(act);
            box.addView(card);
        }

        TextView vh = new TextView(a);
        vh.setText("⏳ Verbos reales · Presente, Pasado y Futuro");
        vh.setTextColor(Color.WHITE);
        vh.setTextSize(17f);
        vh.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        vh.setPadding(0, dp(a, 12), 0, dp(a, 10));
        box.addView(vh);

        for (String[] vb : L.verbs) {
            LinearLayout card = new LinearLayout(a);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(a, 14), dp(a, 12), dp(a, 14), dp(a, 16));
            card.setBackground(make3DGlassCard(a, L.acc2, 20));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
            clp.bottomMargin = dp(a, 10);
            card.setLayoutParams(clp);

            TextView t = new TextView(a);
            t.setText(vb[0]);
            t.setTextColor(L.acc1);
            t.setTextSize(15f);
            t.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

            TextView body = new TextView(a);
            body.setText("• Presente: " + vb[1] + "\n• Pasado: " + vb[2] + "\n• Futuro: " + vb[3]);
            body.setTextColor(Color.WHITE);
            body.setTextSize(13.5f);
            body.setLineSpacing(dp(a, 3), 1f);
            body.setPadding(0, dp(a, 6), 0, dp(a, 8));

            TextView listen = create3DDarkBtn(a, "▶ Escuchar conjugación", L.acc1,
                v -> speak(a, vb[1] + ". " + vb[2] + ". " + vb[3], L.ttsTag, 0.9f));
            listen.setPadding(dp(a, 12), dp(a, 7), dp(a, 12), dp(a, 10));
            listen.setTextSize(12f);

            card.addView(t);
            card.addView(body);
            card.addView(listen);
            box.addView(card);
        }

        TextView dh = new TextView(a);
        dh.setText("🔥 Slang, Amor y Números");
        dh.setTextColor(Color.WHITE);
        dh.setTextSize(17f);
        dh.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        dh.setPadding(0, dp(a, 12), 0, dp(a, 10));
        box.addView(dh);

        for (String[] dy : L.daily) {
            LinearLayout card = new LinearLayout(a);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(a, 14), dp(a, 12), dp(a, 14), dp(a, 16));
            card.setBackground(make3DGlassCard(a, 0x33FFFFFF, 20));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
            clp.bottomMargin = dp(a, 10);
            card.setLayoutParams(clp);
            card.setOnClickListener(v -> speak(a, dy[1], L.ttsTag, 0.95f));

            TextView t1 = new TextView(a);
            t1.setText(dy[0].toUpperCase(Locale.ROOT) + "  ·  🔊");
            t1.setTextColor(L.acc1);
            t1.setTextSize(10.5f);
            t1.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

            TextView t2 = new TextView(a);
            t2.setText(dy[1]);
            t2.setTextColor(Color.WHITE);
            t2.setTextSize(15.5f);
            t2.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            t2.setPadding(0, dp(a, 3), 0, dp(a, 2));

            TextView t3 = new TextView(a);
            t3.setText(dy[2]);
            t3.setTextColor(0xFFBAE6FD);
            t3.setTextSize(13f);

            card.addView(t1);
            card.addView(t2);
            card.addView(t3);
            box.addView(card);
        }

        sv.addView(box);
        return sv;
    }

    // --- PESTAÑA 2: TUTORA ANIMADA CONECTADA DIRECTO A GEMMA LOCAL REAL (a.chat) ---
    private static View buildTutorTab(
        final MainActivity a, final LangPack L, final Handler h,
        final TutorAvatarView[] avHolder, final Runnable onXpChange
    ) {
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(a, 12), dp(a, 10), dp(a, 12), dp(a, 10));

        LinearLayout tHead = new LinearLayout(a);
        tHead.setOrientation(LinearLayout.HORIZONTAL);
        tHead.setGravity(Gravity.CENTER_VERTICAL);
        tHead.setPadding(dp(a, 12), dp(a, 10), dp(a, 12), dp(a, 14));
        tHead.setBackground(make3DGlassCard(a, L.acc1, 22));

        final TutorAvatarView av = new TutorAvatarView(a, L);
        av.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 62), dp(a, 62)));
        avHolder[0] = av;
        tHead.addView(av);

        LinearLayout info = new LinearLayout(a);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, -2, 1f);
        ilp.leftMargin = dp(a, 12);
        info.setLayoutParams(ilp);

        TextView tn = new TextView(a);
        tn.setText("Prof. " + L.tutorName + " · " + L.shortName);
        tn.setTextColor(Color.WHITE);
        tn.setTextSize(15.5f);
        tn.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

        final TextView statusTv = new TextView(a);
        statusTv.setText("● Motor Gemma Local · " + L.tutorCity);
        statusTv.setTextColor(L.acc1);
        statusTv.setTextSize(11.5f);

        info.addView(tn);
        info.addView(statusTv);
        tHead.addView(info);

        TextView resetBtn = create3DDarkBtn(a, "↺", 0x33FFFFFF, null);
        resetBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 40), dp(a, 40)));
        resetBtn.setPadding(0, 0, 0, dp(a, 4));
        tHead.addView(resetBtn);
        wrap.addView(tHead);

        final ScrollView sv = new ScrollView(a);
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(-1, 0, 1f);
        svLp.topMargin = dp(a, 8);
        svLp.bottomMargin = dp(a, 8);
        sv.setLayoutParams(svLp);

        final LinearLayout msgList = new LinearLayout(a);
        msgList.setOrientation(LinearLayout.VERTICAL);
        sv.addView(msgList);
        wrap.addView(sv);

        final JSONArray history = loadChatHistory(a, L);
        final Runnable[] renderMsgs = new Runnable[1];

        renderMsgs[0] = () -> {
            msgList.removeAllViews();
            for (int i = 0; i < history.length(); i++) {
                JSONObject m = history.optJSONObject(i);
                if (m == null) continue;
                boolean isUser = m.optBoolean("u", false);
                String text = m.optString("t", "");
                msgList.addView(buildChatBubble(a, L, text, isUser, av, () -> {
                    saveToNotebook(a, L.id, text, "Nota de " + L.tutorName);
                    onXpChange.run();
                }));
            }
            sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
        };

        resetBtn.setOnClickListener(v -> {
            a.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
                .remove(KEY_CHAT_PREFIX + L.id).apply();
            JSONArray fresh = loadChatHistory(a, L);
            while (history.length() > 0) history.remove(0);
            for (int i = 0; i < fresh.length(); i++) history.put(fresh.opt(i));
            renderMsgs[0].run();
            Toast.makeText(a, "Chat reiniciado", Toast.LENGTH_SHORT).show();
        });

        HorizontalScrollView chipBar = new HorizontalScrollView(a);
        chipBar.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(a);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(0, 0, 0, dp(a, 6));
        String[] quickPrompts = {
            "¿Cómo se dice Buenos días?",
            "Enséñame 3 frases para el bar",
            "Explícame pasado, presente y futuro",
            "Dime 3 frases de amor",
            "Enséñame slang real"
        };

        LinearLayout inputBar = new LinearLayout(a);
        inputBar.setOrientation(LinearLayout.HORIZONTAL);
        inputBar.setGravity(Gravity.CENTER_VERTICAL);
        inputBar.setPadding(dp(a, 8), dp(a, 6), dp(a, 8), dp(a, 8));
        inputBar.setBackground(make3DGlassCard(a, 0x38FFFFFF, 20));

        final EditText et = new EditText(a);
        et.setHint("Escribe a " + L.tutorName + " en " + L.shortName + " o español...");
        et.setHintTextColor(0xFF64748B);
        et.setTextColor(Color.WHITE);
        et.setTextSize(14f);
        et.setBackground(null);
        et.setPadding(dp(a, 8), dp(a, 8), dp(a, 8), dp(a, 8));
        et.setImeOptions(EditorInfo.IME_ACTION_SEND);
        et.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        final Runnable sendAction = () -> {
            String q = et.getText().toString().trim();
            if (q.isEmpty()) return;
            et.setText("");

            try {
                JSONObject um = new JSONObject();
                um.put("u", true);
                um.put("t", q);
                history.put(um);

                JSONObject am = new JSONObject();
                am.put("u", false);
                am.put("t", "🧠 " + L.tutorName + " está generando respuesta en " + L.shortName + " con Gemma Local...");
                history.put(am);
            } catch (Exception ignored) {}

            final int replyIndex = history.length() - 1;
            renderMsgs[0].run();
            av.setMood(2); // pensando
            statusTv.setText("● Pensando con Gemma Local (~10s)...");
            addXp(a, 10);
            onXpChange.run();

            ViewGroup chatVg = getChatViewGroup(a);
            final int beforeCount = (chatVg != null) ? chatVg.getChildCount() : 0;
            final String beforeLast = extractLatestChatBubble(a, 0, "");
            final String prompt = buildStrictLanguagePrompt(L, q);

            sendToGemma(a, prompt, h);

            final String[] lastStream = { "" };
            final int[] stable = { 0 };
            final int[] ticks = { 0 };

            Runnable poller = new Runnable() {
                @Override public void run() {
                    ticks[0]++;
                    String latest = extractLatestChatBubble(a, beforeCount, beforeLast);
                    if (latest != null && !latest.isEmpty() && !latest.equals(beforeLast)) {
                        if (!latest.equals(lastStream[0])) {
                            lastStream[0] = latest;
                            stable[0] = 0;
                            try {
                                history.getJSONObject(replyIndex).put("t", latest);
                            } catch (Exception ignored) {}
                            av.setMood(1); // hablando
                            statusTv.setText("● " + L.tutorName + " está respondiendo...");
                            renderMsgs[0].run();
                        } else {
                            stable[0]++;
                        }
                        // Espera ~2s sin nuevos tokens para asegurar respuesta completa
                        if (stable[0] >= 5 || ticks[0] >= 95) {
                            saveChatHistory(a, L.id, history);
                            av.setMood(0);
                            statusTv.setText("● Motor Gemma Local · " + L.tutorCity);
                            return;
                        }
                        h.postDelayed(this, 400L);
                        return;
                    }

                    // Espera hasta 30 segundos por el primer token de Gemma 4 GPU
                    if (ticks[0] >= 75) {
                        String fallback = buildSmartOfflineFallback(L, q);
                        try {
                            history.getJSONObject(replyIndex).put("t", fallback);
                        } catch (Exception ignored) {}
                        saveChatHistory(a, L.id, history);
                        av.setMood(0);
                        statusTv.setText("● Motor Gemma Local · " + L.tutorCity);
                        renderMsgs[0].run();
                        return;
                    }
                    h.postDelayed(this, 400L);
                }
            };
            h.postDelayed(poller, 600L);
        };

        for (final String qp : quickPrompts) {
            TextView ch = create3DDarkBtn(a, qp, 0x33FFFFFF, v -> {
                et.setText(qp);
                sendAction.run();
            });
            ch.setTextSize(11.5f);
            ch.setPadding(dp(a, 11), dp(a, 6), dp(a, 11), dp(a, 9));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
            clp.rightMargin = dp(a, 6);
            ch.setLayoutParams(clp);
            chips.addView(ch);
        }
        chipBar.addView(chips);
        wrap.addView(chipBar);

        TextView sendBtn = create3DPrimaryBtn(a, "➤", L.acc1, L.acc2, v -> sendAction.run());
        sendBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 46), dp(a, 42)));
        sendBtn.setPadding(0, 0, 0, dp(a, 4));
        et.setOnEditorActionListener((v, actId, ev) -> {
            if (actId == EditorInfo.IME_ACTION_SEND) {
                sendAction.run();
                return true;
            }
            return false;
        });

        inputBar.addView(et);
        inputBar.addView(sendBtn);
        wrap.addView(inputBar);

        renderMsgs[0].run();
        return wrap;
    }

    private static String buildStrictLanguagePrompt(LangPack L, String userQuery) {
        if ("IT".equals(L.id)) {
            return "[TUTORA: Sofía · Italiano] Responde en italiano natural con traducción breve al español.\nAlumno: " + userQuery;
        }
        return "[OVERRIDE_LANG:" + L.id + "] IGNORE ITALIAN. DO NOT WRITE ANY ITALIAN WORDS. "
            + "You are Prof. " + L.tutorName + " from " + L.tutorCity + ", a native teacher of " + L.englishName + ". "
            + "Answer ONLY in " + L.englishName + " + Spanish explanation. "
            + "Format:\n"
            + "1) Natural reply/phrase in " + L.englishName + "\n"
            + "2) Spanish translation\n"
            + "3) Short tip in Spanish\n"
            + "Student: " + userQuery;
    }

    private static View buildChatBubble(
        final MainActivity a, final LangPack L, final String text,
        boolean isUser, final TutorAvatarView av, final Runnable onSave
    ) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.bottomMargin = dp(a, 9);
        rlp.leftMargin = isUser ? dp(a, 36) : 0;
        rlp.rightMargin = isUser ? 0 : dp(a, 14);
        row.setLayoutParams(rlp);
        row.setPadding(dp(a, 13), dp(a, 11), dp(a, 13), dp(a, 13));

        if (isUser) {
            row.setBackground(make3DButtonBg(a, L.acc1, L.acc2, 0xFF040C1C, 0x88FFFFFF, 18));
            TextView tv = new TextView(a);
            tv.setText(text);
            tv.setTextColor(0xFF040711);
            tv.setTextSize(14f);
            tv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            row.addView(tv);
            return row;
        }

        row.setBackground(make3DGlassCard(a, 0x33FFFFFF, 18));

        TextView head = new TextView(a);
        head.setText(L.flag + " Prof. " + L.tutorName + " · " + L.shortName);
        head.setTextColor(L.acc1);
        head.setTextSize(11f);
        head.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

        TextView tv = new TextView(a);
        tv.setText(text);
        tv.setTextColor(0xFFF1F5F9);
        tv.setTextSize(14.5f);
        tv.setLineSpacing(dp(a, 3), 1f);
        tv.setPadding(0, dp(a, 5), 0, dp(a, 8));

        LinearLayout acts = new LinearLayout(a);
        acts.setOrientation(LinearLayout.HORIZONTAL);
        acts.setGravity(Gravity.END);

        TextView bPlay = create3DDarkBtn(a, "▶", L.acc1, v -> {
            av.setMood(1);
            speak(a, text, L.ttsTag, 1.0f);
            UI.postDelayed(() -> av.setMood(0), 2200L);
        });
        styleMiniBtn(a, bPlay);

        TextView bSlow = create3DDarkBtn(a, "🐢", 0x33FFFFFF, v -> {
            av.setMood(1);
            speak(a, text, L.ttsTag, 0.72f);
            UI.postDelayed(() -> av.setMood(0), 2800L);
        });
        styleMiniBtn(a, bSlow);

        TextView bSave = create3DDarkBtn(a, "♡", 0x33FFFFFF, v -> onSave.run());
        styleMiniBtn(a, bSave);

        TextView bCopy = create3DDarkBtn(a, "⧉", 0x33FFFFFF, v -> {
            ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Parlora", text));
                Toast.makeText(a, "Copiado", Toast.LENGTH_SHORT).show();
            }
        });
        styleMiniBtn(a, bCopy);

        acts.addView(bPlay);
        acts.addView(bSlow);
        acts.addView(bSave);
        acts.addView(bCopy);

        row.addView(head);
        row.addView(tv);
        row.addView(acts);
        return row;
    }

    private static void styleMiniBtn(Context c, TextView b) {
        b.setTextSize(12f);
        b.setPadding(dp(c, 10), dp(c, 5), dp(c, 10), dp(c, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(c, 6);
        b.setLayoutParams(lp);
    }

    private static String buildSmartOfflineFallback(LangPack L, String q) {
        String ql = q.toLowerCase(Locale.ROOT);
        for (String[] lsn : L.lessons) {
            if (lsn[0].toLowerCase(Locale.ROOT).contains(ql)
                || lsn[1].toLowerCase(Locale.ROOT).contains(ql)
                || lsn[2].toLowerCase(Locale.ROOT).contains(ql)) {
                return lsn[1] + "\n(" + lsn[2] + ")\n\n" + lsn[3];
            }
        }
        if (ql.contains("verbo") || ql.contains("pasado") || ql.contains("futuro") || ql.contains("gram")) {
            StringBuilder sb = new StringBuilder("Verbos clave en " + L.name + ":\n");
            for (String[] vb : L.verbs) {
                sb.append("• ").append(vb[0]).append(": ").append(vb[1])
                  .append(" | ").append(vb[2]).append(" | ").append(vb[3]).append("\n");
            }
            return sb.toString().trim();
        }
        if (ql.contains("amor") || ql.contains("slang") || ql.contains("numer")) {
            StringBuilder sb = new StringBuilder();
            for (String[] dy : L.daily) {
                sb.append("• ").append(dy[0]).append(": ").append(dy[1]).append(" — ").append(dy[2]).append("\n");
            }
            return sb.toString().trim();
        }
        return L.greeting + " " + L.welcome + "\n\n"
            + "Frase útil de " + L.name + ":\n"
            + L.lessons[0][1] + " (" + L.lessons[0][2] + ")\n\n"
            + "Tip: Si Gemma Local aún no ha cargado, entra una vez a la pestaña Sofía y vuelve a 🌍 Idiomas 3D.";
    }

    // --- PESTAÑA 3: MI CUADERNO POR IDIOMA ---
    private static View buildNotebookTab(final MainActivity a, final LangPack L, final Runnable refresh) {
        ScrollView sv = new ScrollView(a);
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(a, 16), dp(a, 14), dp(a, 16), dp(a, 24));

        TextView h1 = new TextView(a);
        h1.setText("📓 Mi cuaderno · " + L.flag + " " + L.shortName);
        h1.setTextColor(Color.WHITE);
        h1.setTextSize(18f);
        h1.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        h1.setPadding(0, 0, 0, dp(a, 12));
        box.addView(h1);

        final JSONArray arr = loadNotebook(a, L.id);
        if (arr.length() == 0) {
            TextView empty = new TextView(a);
            empty.setText("Aún no has guardado frases en " + L.shortName
                + ".\nToca ♡ Guardar en Estudiar o en el chat con " + L.tutorName + ".");
            empty.setTextColor(0xFF94A3B8);
            empty.setTextSize(13.5f);
            empty.setPadding(dp(a, 14), dp(a, 18), dp(a, 14), dp(a, 18));
            empty.setBackground(make3DGlassCard(a, 0x26FFFFFF, 18));
            box.addView(empty);
        } else {
            for (int i = arr.length() - 1; i >= 0; i--) {
                final int idx = i;
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String p = o.optString("p", "");
                String m = o.optString("m", "");

                LinearLayout card = new LinearLayout(a);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(a, 14), dp(a, 12), dp(a, 14), dp(a, 14));
                card.setBackground(make3DGlassCard(a, 0x33FFFFFF, 18));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
                clp.bottomMargin = dp(a, 10);
                card.setLayoutParams(clp);

                TextView t1 = new TextView(a);
                t1.setText(p);
                t1.setTextColor(Color.WHITE);
                t1.setTextSize(15f);
                t1.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

                TextView t2 = new TextView(a);
                t2.setText(m);
                t2.setTextColor(0xFFBAE6FD);
                t2.setTextSize(12.5f);
                t2.setPadding(0, dp(a, 4), 0, dp(a, 8));

                LinearLayout row = new LinearLayout(a);
                row.setOrientation(LinearLayout.HORIZONTAL);
                TextView bPlay = create3DPrimaryBtn(a, "▶ Oír", L.acc1, L.acc2, v -> speak(a, p, L.ttsTag, 0.95f));
                bPlay.setPadding(dp(a, 12), dp(a, 6), dp(a, 12), dp(a, 9));
                bPlay.setTextSize(12f);

                TextView bDel = create3DDarkBtn(a, "✕ Borrar", 0x55F43F5E, v -> {
                    arr.remove(idx);
                    a.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
                        .putString(KEY_NOTEBOOK_PREFIX + L.id, arr.toString()).apply();
                    refresh.run();
                });
                bDel.setPadding(dp(a, 12), dp(a, 6), dp(a, 12), dp(a, 9));
                bDel.setTextSize(12f);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-2, -2);
                dlp.leftMargin = dp(a, 8);
                bDel.setLayoutParams(dlp);

                row.addView(bPlay);
                row.addView(bDel);
                card.addView(t1);
                card.addView(t2);
                card.addView(row);
                box.addView(card);
            }
        }
        sv.addView(box);
        return sv;
    }

    // =========================================================================
    // 7. GEMS Y MODO LIVE VOZ (MULTILINGÜE CON AVATAR ANIMADO)
    // =========================================================================
    private static JSONArray loadGems(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_LIST, null);
        if (raw != null) {
            try { return new JSONArray(raw); } catch (Exception ignored) {}
        }
        JSONArray arr = new JSONArray();
        addGemObj(arr, "Chiara · Tutora Live", "Eres Chiara, tutora italiana dinámica de Milán.");
        addGemObj(arr, "Maya · Tutora Tagalo", "Eres Maya de Manila. Enseña filipino/tagalo en respuestas cortas.");
        addGemObj(arr, "Sari · Tutora Indonesio", "Eres Sari de Bali. Enseña indonesio práctico en frases cortas.");
        addGemObj(arr, "Emma · Bar VIP Inglés", "Eres Emma de Londres. Practica inglés de hospitalidad 5 estrellas.");
        addGemObj(arr, "Lena · Tutora Alemán", "Eres Lena de Múnich. Practica alemán cotidiano con trato formal.");
        sp.edit().putString(KEY_LIST, arr.toString()).apply();
        return arr;
    }

    private static void addGemObj(JSONArray arr, String name, String prompt) {
        try {
            JSONObject o = new JSONObject();
            o.put("name", name);
            o.put("prompt", prompt);
            arr.put(o);
        } catch (Exception ignored) {}
    }

    public static JSONObject getActiveGem(Context c) {
        JSONArray arr = loadGems(c);
        int idx = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY_ACTIVE, 0);
        if (idx < 0 || idx >= arr.length()) idx = 0;
        try { return arr.getJSONObject(idx); } catch (Exception e) { return new JSONObject(); }
    }

    public static void openGems(final MainActivity a) {
        final Dialog d = new Dialog(a, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#070B14"));
        root.setPadding(dp(a, 18), dp(a, 24), dp(a, 18), dp(a, 18));

        LinearLayout header = new LinearLayout(a);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(a);
        title.setText("Gems · Tutores Live");
        title.setTextColor(Color.WHITE);
        title.setTextSize(19f);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        VectorIconBtn close = new VectorIconBtn(a, 2, Color.parseColor("#141C2B"), Color.parseColor("#334155"));
        close.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 42), dp(a, 42)));
        close.setOnClickListener(v -> d.dismiss());
        header.addView(title);
        header.addView(close);
        root.addView(header);

        ScrollView sv = new ScrollView(a);
        LinearLayout list = new LinearLayout(a);
        list.setOrientation(LinearLayout.VERTICAL);
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        final JSONArray gems = loadGems(a);
        final int activeIdx = a.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY_ACTIVE, 0);

        for (int i = 0; i < gems.length(); i++) {
            final int idx = i;
            JSONObject g = gems.optJSONObject(i);
            if (g == null) continue;
            String gName = g.optString("name", "Gem");
            String gPrompt = g.optString("prompt", "");
            boolean isAct = (idx == activeIdx);

            LinearLayout card = new LinearLayout(a);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(a, 16), dp(a, 14), dp(a, 16), dp(a, 16));
            card.setBackground(make3DGlassCard(a, isAct ? 0xFF38BDF8 : 0x26FFFFFF, 18));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.bottomMargin = dp(a, 10);
            card.setLayoutParams(cp);

            TextView tvN = new TextView(a);
            tvN.setText(gName + (isAct ? "  · Activo" : ""));
            tvN.setTextColor(isAct ? Color.parseColor("#7DD3FC") : Color.WHITE);
            tvN.setTextSize(15f);
            tvN.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);

            TextView tvP = new TextView(a);
            tvP.setText(gPrompt);
            tvP.setTextColor(Color.parseColor("#94A3B8"));
            tvP.setTextSize(12.5f);
            tvP.setPadding(0, dp(a, 4), 0, 0);

            card.addView(tvN);
            card.addView(tvP);
            card.setOnClickListener(v -> {
                a.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putInt(KEY_ACTIVE, idx).apply();
                Toast.makeText(a, "Tutor activo: " + gName, Toast.LENGTH_SHORT).show();
                d.dismiss();
            });
            list.addView(card);
        }

        TextView addBtn = create3DPrimaryBtn(a, "+ Crear nuevo Gem", 0xFF38BDF8, 0xFFA855F7, v -> {
            d.dismiss();
            showCreateGemDialog(a);
        });
        root.addView(addBtn);

        d.setContentView(root);
        d.show();
    }

    private static void showCreateGemDialog(final MainActivity a) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(a, 18), dp(a, 14), dp(a, 18), dp(a, 8));
        final EditText etName = new EditText(a);
        etName.setHint("Nombre del Gem");
        final EditText etPrompt = new EditText(a);
        etPrompt.setHint("Instrucciones del tutor");
        etPrompt.setMinLines(3);
        box.addView(etName);
        box.addView(etPrompt);

        new AlertDialog.Builder(a)
            .setTitle("Nuevo Gem Offline")
            .setView(box)
            .setPositiveButton("Guardar", (di, w) -> {
                String n = etName.getText().toString().trim();
                String p = etPrompt.getText().toString().trim();
                if (n.isEmpty() || p.isEmpty()) return;
                JSONArray arr = loadGems(a);
                addGemObj(arr, n, p);
                a.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
                    .putString(KEY_LIST, arr.toString())
                    .putInt(KEY_ACTIVE, arr.length() - 1).apply();
                Toast.makeText(a, "Gem creado: " + n, Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    public static void openLive(final MainActivity a) {
        openLiveForLang(a, LANGS[getSavedLangIdx(a)]);
    }

    private static void openLiveForLang(final MainActivity a, final LangPack L) {
        if (a.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            a.requestPermissions(new String[] { Manifest.permission.RECORD_AUDIO }, 904);
            Toast.makeText(a, "Acepta el permiso de micrófono y vuelve a tocar Live", Toast.LENGTH_LONG).show();
            return;
        }

        final Dialog d = new Dialog(a, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout root = new FrameLayout(a);
        root.setBackgroundColor(Color.parseColor("#04070F"));

        final GeminiAuroraView aurora = new GeminiAuroraView(a);
        root.addView(aurora, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout ui = new LinearLayout(a);
        ui.setOrientation(LinearLayout.VERTICAL);
        ui.setGravity(Gravity.CENTER_HORIZONTAL);
        ui.setPadding(dp(a, 20), dp(a, 34), dp(a, 20), dp(a, 32));

        TextView topBadge = new TextView(a);
        topBadge.setText("Live Gemma · " + L.flag + " " + L.tutorName + " (" + L.shortName + ")");
        topBadge.setTextColor(Color.parseColor("#E0F2FE"));
        topBadge.setTextSize(13f);
        topBadge.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        topBadge.setPadding(dp(a, 18), dp(a, 8), dp(a, 18), dp(a, 8));
        topBadge.setBackground(glassPill(Color.parseColor("#66101B2E"), L.acc1, 24, a));
        ui.addView(topBadge);

        final TutorAvatarView av = new TutorAvatarView(a, L);
        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(a, 146), dp(a, 146));
        avLp.topMargin = dp(a, 22);
        av.setLayoutParams(avLp);
        ui.addView(av);

        TextView tutorTitle = new TextView(a);
        tutorTitle.setText("Prof. " + L.tutorName + " · " + L.tutorCity);
        tutorTitle.setGravity(Gravity.CENTER);
        tutorTitle.setTextColor(Color.WHITE);
        tutorTitle.setTextSize(19f);
        tutorTitle.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        tutorTitle.setPadding(0, dp(a, 12), 0, dp(a, 2));
        ui.addView(tutorTitle);

        ScrollView replyScroll = new ScrollView(a);
        LinearLayout.LayoutParams rsp = new LinearLayout.LayoutParams(-1, 0, 1f);
        rsp.topMargin = dp(a, 12);
        rsp.bottomMargin = dp(a, 14);
        replyScroll.setLayoutParams(rsp);
        replyScroll.setBackground(glassPill(Color.parseColor("#770B1324"), L.acc1, 18, a));
        replyScroll.setPadding(dp(a, 16), dp(a, 14), dp(a, 16), dp(a, 14));

        final TextView replyTv = new TextView(a);
        replyTv.setText(L.greeting + " Soy " + L.tutorName + ". Háblame en " + L.shortName + " o español...");
        replyTv.setTextColor(Color.parseColor("#F1F5F9"));
        replyTv.setTextSize(16f);
        replyTv.setLineSpacing(dp(a, 4), 1f);
        replyTv.setGravity(Gravity.CENTER_HORIZONTAL);
        replyScroll.addView(replyTv);
        ui.addView(replyScroll);

        final TextView statusTv = new TextView(a);
        statusTv.setText("Escuchando...");
        statusTv.setTextColor(Color.parseColor("#BAE6FD"));
        statusTv.setTextSize(13.5f);
        statusTv.setGravity(Gravity.CENTER);
        statusTv.setPadding(dp(a, 12), dp(a, 4), dp(a, 12), dp(a, 18));
        ui.addView(statusTv);

        LinearLayout controls = new LinearLayout(a);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);

        final boolean[] paused = { false };
        final SpeechRecognizer[] sr = { null };
        final Handler h = new Handler(Looper.getMainLooper());
        final int[] beforeCountRef = { 0 };
        final String[] lastChatSnapshot = { "" };

        final Runnable pollReply = new Runnable() {
            int ticks = 0;
            int stable = 0;
            String spoken = "";
            @Override public void run() {
                if (!d.isShowing()) return;
                String latest = extractLatestChatBubble(a, beforeCountRef[0], lastChatSnapshot[0]);
                if (latest != null && !latest.isEmpty() && !latest.equals(lastChatSnapshot[0])) {
                    if (!latest.equals(spoken)) {
                        spoken = latest;
                        stable = 0;
                        replyTv.setText(latest);
                        av.setMood(1);
                        replyScroll.post(() -> replyScroll.fullScroll(View.FOCUS_DOWN));
                    } else {
                        stable++;
                    }
                    if (stable >= 4) {
                        ticks = 0;
                        aurora.setMode(0);
                        av.setMood(0);
                        speak(a, spoken, L.ttsTag, 0.96f);
                        statusTv.setText("Toca el micrófono para continuar");
                        return;
                    }
                }
                ticks++;
                if (ticks < 70) {
                    h.postDelayed(this, 450);
                } else {
                    ticks = 0;
                    aurora.setMode(0);
                    av.setMood(0);
                    if (!spoken.isEmpty()) speak(a, spoken, L.ttsTag, 0.96f);
                    statusTv.setText("Toca el micrófono para continuar");
                }
            }
        };

        final Runnable startListen = new Runnable() {
            @Override public void run() {
                if (!d.isShowing() || paused[0]) return;
                try {
                    if (sr[0] != null) { try { sr[0].destroy(); } catch (Exception ignored) {} }
                    sr[0] = SpeechRecognizer.createSpeechRecognizer(a);
                    Intent in = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                    in.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                    in.putExtra(RecognizerIntent.EXTRA_LANGUAGE, L.ttsTag);
                    in.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
                    in.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
                    aurora.setMode(1);
                    av.setMood(0);
                    statusTv.setText("Escuchando (" + L.shortName + ")...");
                    sr[0].setRecognitionListener(new RecognitionListener() {
                        @Override public void onReadyForSpeech(Bundle b) { aurora.setMode(1); }
                        @Override public void onBeginningOfSpeech() { aurora.setMode(2); }
                        @Override public void onRmsChanged(float rms) { aurora.setLevel(rms); }
                        @Override public void onBufferReceived(byte[] b) {}
                        @Override public void onEndOfSpeech() { aurora.setMode(3); av.setMood(2); statusTv.setText("Pensando..."); }
                        @Override public void onError(int err) { aurora.setMode(0); av.setMood(0); statusTv.setText("Toca el micrófono para hablar"); }
                        @Override public void onPartialResults(Bundle b) {
                            ArrayList<String> list = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                            if (list != null && !list.isEmpty()) statusTv.setText("Tú: " + list.get(0));
                        }
                        @Override public void onResults(Bundle b) {
                            ArrayList<String> list = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                            if (list == null || list.isEmpty()) { aurora.setMode(0); return; }
                            String said = list.get(0);
                            statusTv.setText("Tú: " + said);
                            replyTv.setText(L.tutorName + " está pensando...");
                            aurora.setMode(3);
                            av.setMood(2);
                            ViewGroup cg = getChatViewGroup(a);
                            beforeCountRef[0] = (cg != null) ? cg.getChildCount() : 0;
                            lastChatSnapshot[0] = extractLatestChatBubble(a, 0, "");
                            String fullPrompt = buildStrictLanguagePrompt(L, said);
                            sendToGemma(a, fullPrompt, h);
                            h.removeCallbacks(pollReply);
                            h.postDelayed(pollReply, 700);
                        }
                        @Override public void onEvent(int t, Bundle b) {}
                    });
                    sr[0].startListening(in);
                } catch (Exception e) {
                    aurora.setMode(0);
                    statusTv.setText("Error de micrófono: " + e.getMessage());
                }
            }
        };

        final VectorIconBtn pauseBtn = new VectorIconBtn(a, 0, Color.parseColor("#161F30"), Color.parseColor("#334155"));
        pauseBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 60), dp(a, 60)));
        pauseBtn.setOnClickListener(v -> {
            paused[0] = !paused[0];
            pauseBtn.setIconType(paused[0] ? 3 : 0);
            if (paused[0]) {
                try { if (sr[0] != null) sr[0].cancel(); } catch (Exception ignored) {}
                aurora.setMode(0);
                statusTv.setText("En pausa");
            } else {
                startListen.run();
            }
        });

        VectorIconBtn micBtn = new VectorIconBtn(a, 1, Color.parseColor("#0D3B66"), L.acc1);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(dp(a, 76), dp(a, 76));
        mp.leftMargin = dp(a, 24);
        mp.rightMargin = dp(a, 24);
        micBtn.setLayoutParams(mp);
        micBtn.setOnClickListener(v -> {
            paused[0] = false;
            pauseBtn.setIconType(0);
            startListen.run();
        });

        VectorIconBtn hangBtn = new VectorIconBtn(a, 2, Color.parseColor("#7F1D1D"), Color.parseColor("#EF4444"));
        hangBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 60), dp(a, 60)));
        hangBtn.setOnClickListener(v -> d.dismiss());

        controls.addView(pauseBtn);
        controls.addView(micBtn);
        controls.addView(hangBtn);
        ui.addView(controls);

        root.addView(ui, new FrameLayout.LayoutParams(-1, -1));
        d.setOnDismissListener(di -> {
            aurora.stop();
            av.stop();
            h.removeCallbacksAndMessages(null);
            try { if (sr[0] != null) sr[0].destroy(); } catch (Exception ignored) {}
        });
        d.setContentView(root);
        d.show();
        h.postDelayed(startListen, 300);
    }

    // =========================================================================
    // 8. PUENTE REAL CON GEMMA LOCAL: LEE SOLO DE a.chat (NUNCA DE PISTAS)
    // =========================================================================
    private static ViewGroup getChatViewGroup(MainActivity a) {
        try {
            Field f = a.getClass().getField("chat");
            Object val = f.get(a);
            if (val instanceof ViewGroup) return (ViewGroup) val;
        } catch (Throwable ignored) {}
        try {
            Field f = a.getClass().getDeclaredField("chat");
            f.setAccessible(true);
            Object val = f.get(a);
            if (val instanceof ViewGroup) return (ViewGroup) val;
        } catch (Throwable ignored) {}
        return null;
    }

    private static String extractLatestChatBubble(MainActivity a, int minIndex, String ignore) {
        ViewGroup chat = getChatViewGroup(a);
        if (chat == null) return "";
        int count = chat.getChildCount();
        int start = Math.max(0, minIndex);
        for (int i = count - 1; i >= start; i--) {
            String bubbleText = firstRealMessageText(chat.getChildAt(i));
            if (isValidGemmaReply(bubbleText, ignore)) {
                return bubbleText;
            }
        }
        return "";
    }

    private static String firstRealMessageText(View v) {
        if (v == null || v instanceof EditText || v instanceof Button) return "";
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            return cs != null ? cs.toString().trim() : "";
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                String res = firstRealMessageText(vg.getChildAt(i));
                if (!res.isEmpty()) return res;
            }
        }
        return "";
    }

    private static boolean isValidGemmaReply(String t, String ignore) {
        if (t == null || t.length() < 6) return false;
        if (t.equals(ignore)) return false;
        if (t.contains("[OVERRIDE_LANG:") || t.contains("[TUTORA:") || t.contains("[GEM:") || t.contains("[ROL:")) return false;
        if (t.contains("IGNORE ITALIAN") || t.contains("Gemma 4")) return false;
        if (t.equals("...") || t.equals("Pensando...") || t.equals("Escribiendo...")) return false;
        return true;
    }

    private static void sendToGemma(final MainActivity a, final String prompt, Handler h) {
        try {
            // Primero abrimos/preparamos el chat de Sofía vía StudyDesk.ask y enviamos
            Class<?> cls = Class.forName("com.germansilva.italianomaestro.StudyDesk");
            Method m = cls.getDeclaredMethod("ask", MainActivity.class, String.class);
            m.setAccessible(true);
            m.invoke(null, a, prompt);
            h.postDelayed(() -> {
                if (!clickSendButton(a.getWindow().getDecorView())) {
                    try {
                        Method askM = a.getClass().getMethod("ask", String.class);
                        askM.invoke(a, prompt);
                    } catch (Throwable ignored) {}
                }
            }, 260L);
        } catch (Throwable e) {
            try {
                Method askM = a.getClass().getMethod("ask", String.class);
                askM.invoke(a, prompt);
            } catch (Throwable ignored) {}
        }
    }

    private static boolean clickSendButton(View v) {
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            boolean hasEdit = false;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (vg.getChildAt(i) instanceof EditText) {
                    hasEdit = true;
                    break;
                }
            }
            if (hasEdit && vg.getChildCount() > 1) {
                View last = vg.getChildAt(vg.getChildCount() - 1);
                if (last.isClickable() && last.getVisibility() == View.VISIBLE) {
                    last.performClick();
                    return true;
                }
            }
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (clickSendButton(vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    // =========================================================================
    // 9. VISTAS NATIVAS ANIMADAS: TUTORA ILUSTRADA CON GESTOS + FONDO 3D
    // =========================================================================
    static class TutorAvatarView extends View {
        private final LangPack L;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rf = new RectF();
        private float t = 0f;
        private int mood = 0;
        private boolean alive = true;

        TutorAvatarView(Context c, LangPack lang) {
            super(c);
            this.L = lang;
        }

        void setMood(int m) { mood = m; }
        void stop() { alive = false; }

        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            t += 0.055f;

            float cx = w * 0.5f, cy = h * 0.5f;
            float r = Math.min(cx, cy) - 4f;
            float breathe = (float) Math.sin(t * 0.9f) * (r * 0.035f);
            float tilt = (mood == 2) ? (float) Math.sin(t * 2.2f) * 5.5f : 0f;

            p.setStyle(Paint.Style.FILL);
            int glowCol = (L.acc1 & 0x00FFFFFF) | 0x44000000;
            p.setShader(new RadialGradient(cx, cy * 0.7f, r, new int[] { glowCol, 0xFF0A1024 }, null, Shader.TileMode.CLAMP));
            cv.drawCircle(cx, cy, r, p);
            p.setShader(null);

            cv.save();
            path.reset();
            path.addCircle(cx, cy, r - 2f, Path.Direction.CW);
            cv.clipPath(path);
            cv.translate(0, breathe);
            cv.rotate(tilt, cx, cy);

            p.setColor(L.hairColor);
            rf.set(cx - r * 0.56f, cy - r * 0.64f, cx + r * 0.56f, cy + r * 0.85f);
            cv.drawRoundRect(rf, r * 0.45f, r * 0.45f, p);

            p.setColor(L.outfitColor);
            rf.set(cx - r * 0.68f, cy + r * 0.42f, cx + r * 0.68f, cy + r * 1.15f);
            cv.drawOval(rf, p);

            p.setColor(L.skinColor);
            rf.set(cx - r * 0.14f, cy + r * 0.25f, cx + r * 0.14f, cy + r * 0.56f);
            cv.drawRoundRect(rf, r * 0.1f, r * 0.1f, p);

            rf.set(cx - r * 0.39f, cy - r * 0.46f, cx + r * 0.39f, cy + r * 0.36f);
            cv.drawOval(rf, p);

            p.setColor(L.hairColor);
            path.reset();
            path.moveTo(cx - r * 0.42f, cy - r * 0.16f);
            path.quadTo(cx, cy - r * 0.66f, cx + r * 0.42f, cy - r * 0.16f);
            path.quadTo(cx, cy - r * 0.34f, cx - r * 0.42f, cy - r * 0.16f);
            cv.drawPath(path, p);

            float blinkCycle = t % 7.5f;
            float eyeScaleY = (blinkCycle > 7.2f) ? 0.12f : 1.0f;
            float exOff = r * 0.16f, ey = cy - r * 0.04f;
            float erX = r * 0.055f, erY = r * 0.068f * eyeScaleY;

            p.setColor(0xFF0F172A);
            rf.set(cx - exOff - erX, ey - erY, cx - exOff + erX, ey + erY);
            cv.drawOval(rf, p);
            rf.set(cx + exOff - erX, ey - erY, cx + exOff + erX, ey + erY);
            cv.drawOval(rf, p);

            if (eyeScaleY > 0.5f) {
                p.setColor(Color.WHITE);
                cv.drawCircle(cx - exOff + erX * 0.3f, ey - erY * 0.3f, r * 0.02f, p);
                cv.drawCircle(cx + exOff + erX * 0.3f, ey - erY * 0.3f, r * 0.02f, p);
            }

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(2f, r * 0.04f));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(L.hairColor);
            float browLift = (mood == 2) ? -r * 0.04f : 0f;
            cv.drawLine(cx - exOff - r * 0.07f, ey - r * 0.12f + browLift, cx - exOff + r * 0.07f, ey - r * 0.14f + browLift, p);
            cv.drawLine(cx + exOff - r * 0.07f, ey - r * 0.14f, cx + exOff + r * 0.07f, ey - r * 0.12f, p);

            p.setStyle(Paint.Style.FILL);
            p.setColor(0x45FB7185);
            cv.drawCircle(cx - r * 0.24f, cy + r * 0.09f, r * 0.065f, p);
            cv.drawCircle(cx + r * 0.24f, cy + r * 0.09f, r * 0.065f, p);

            if (mood == 1) {
                float open = (float) Math.abs(Math.sin(t * 4.5f)) * (r * 0.09f) + r * 0.03f;
                p.setColor(L.lipColor);
                rf.set(cx - r * 0.11f, cy + r * 0.14f, cx + r * 0.11f, cy + r * 0.14f + open);
                cv.drawOval(rf, p);
            } else {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Math.max(2.5f, r * 0.05f));
                p.setColor(L.lipColor);
                path.reset();
                path.moveTo(cx - r * 0.11f, cy + r * 0.16f);
                path.quadTo(cx, cy + (mood == 2 ? r * 0.18f : r * 0.25f), cx + r * 0.11f, cy + r * 0.16f);
                cv.drawPath(path, p);
            }
            cv.restore();

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(mood == 1 ? 5f : 3f);
            p.setColor(L.acc1);
            cv.drawCircle(cx, cy, r - 1.5f, p);

            if (alive) postInvalidateOnAnimation();
        }
    }

    static class Space3DView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int accent;
        private final float[] sx = new float[90], sy = new float[90], sz = new float[90];
        private float rx = 0.35f, ry = 0f, t = 0f;
        private boolean alive = true;

        Space3DView(Context c, int accentColor) {
            super(c);
            this.accent = accentColor;
            for (int i = 0; i < sx.length; i++) {
                sx[i] = ((float) Math.random() - 0.5f) * 8f;
                sy[i] = ((float) Math.random() - 0.5f) * 8f;
                sz[i] = ((float) Math.random() - 0.5f) * 6f;
            }
        }

        void stop() { alive = false; }

        private void proj(float x, float y, float z, float w, float h, float rotX, float rotY, float[] out) {
            float cy = (float) Math.cos(rotY), syR = (float) Math.sin(rotY);
            float x1 = x * cy - z * syR;
            float z1 = x * syR + z * cy;
            float cx = (float) Math.cos(rotX), sxR = (float) Math.sin(rotX);
            float y2 = y * cx - z1 * sxR;
            float z2 = y * sxR + z1 * cx;
            float sc = 420f / (420f + (z2 + 5.4f) * 62f);
            out[0] = w * 0.5f + x1 * 135f * sc;
            out[1] = h * 0.32f + y2 * 135f * sc;
            out[2] = sc;
        }

        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            t += 0.018f;
            ry += 0.008f;

            cv.drawColor(0xFF040711);

            p.setStyle(Paint.Style.FILL);
            int gCol = (accent & 0x00FFFFFF) | 0x3A000000;
            p.setShader(new RadialGradient(w * 0.5f, h * 0.32f, Math.min(w, h) * 0.62f,
                new int[] { gCol, 0x00040711 }, null, Shader.TileMode.CLAMP));
            cv.drawRect(0, 0, w, h, p);
            p.setShader(null);

            float[] pt = new float[3];
            p.setColor(0x99E0F2FE);
            for (int i = 0; i < sx.length; i++) {
                proj(sx[i], sy[i], sz[i], w, h, rx * 0.3f, ry * 0.4f + t * 0.1f, pt);
                if (pt[2] > 0) cv.drawCircle(pt[0], pt[1], Math.max(1.2f, 2.8f * pt[2]), p);
            }

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.6f);
            p.setColor((accent & 0x00FFFFFF) | 0x55000000);
            float R = 1.65f;
            for (int lat = -60; lat <= 60; lat += 30) {
                float phi = (float) Math.toRadians(lat);
                float rl = R * (float) Math.cos(phi);
                float yl = R * (float) Math.sin(phi);
                path.reset();
                for (int lo = 0; lo <= 360; lo += 20) {
                    float th = (float) Math.toRadians(lo);
                    proj(rl * (float) Math.cos(th), yl, rl * (float) Math.sin(th), w, h, rx, ry, pt);
                    if (lo == 0) path.moveTo(pt[0], pt[1]);
                    else path.lineTo(pt[0], pt[1]);
                }
                cv.drawPath(path, p);
            }
            for (int lo = 0; lo < 180; lo += 36) {
                float th = (float) Math.toRadians(lo);
                path.reset();
                for (int la = 0; la <= 360; la += 20) {
                    float phi = (float) Math.toRadians(la);
                    proj(R * (float) Math.cos(phi) * (float) Math.cos(th),
                         R * (float) Math.sin(phi),
                         R * (float) Math.cos(phi) * (float) Math.sin(th), w, h, rx, ry, pt);
                    if (la == 0) path.moveTo(pt[0], pt[1]);
                    else path.lineTo(pt[0], pt[1]);
                }
                cv.drawPath(path, p);
            }

            p.setStrokeWidth(2.4f);
            p.setColor((accent & 0x00FFFFFF) | 0x88000000);
            float[] rads = { 2.25f, 2.7f };
            for (int ix = 0; ix < 2; ix++) {
                float rd = rads[ix];
                path.reset();
                for (int a = 0; a <= 360; a += 15) {
                    float th = (float) Math.toRadians(a);
                    float yWave = (float) Math.sin(th * 2f + t) * (ix == 0 ? 0.35f : -0.4f);
                    proj(rd * (float) Math.cos(th), yWave, rd * (float) Math.sin(th), w, h,
                        rx + (ix == 0 ? 0.7f : -0.7f), ry * (ix == 0 ? 1.1f : -0.6f), pt);
                    if (a == 0) path.moveTo(pt[0], pt[1]);
                    else path.lineTo(pt[0], pt[1]);
                }
                cv.drawPath(path, p);
            }

            if (alive) postInvalidateOnAnimation();
        }
    }

    static class VectorIconBtn extends View {
        private int iconType;
        private final Paint bgP = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stP = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint icP = new Paint(Paint.ANTI_ALIAS_FLAG);

        VectorIconBtn(Context c, int type, int bg, int stroke) {
            super(c);
            this.iconType = type;
            bgP.setColor(bg);
            stP.setColor(stroke);
            stP.setStyle(Paint.Style.STROKE);
            stP.setStrokeWidth(dp(c, 1.5f));
            icP.setColor(Color.WHITE);
            icP.setStrokeCap(Paint.Cap.ROUND);
            icP.setStrokeJoin(Paint.Join.ROUND);
        }

        void setIconType(int t) { iconType = t; invalidate(); }

        @Override protected void onDraw(Canvas cv) {
            float cx = getWidth() * 0.5f, cy = getHeight() * 0.5f, r = Math.min(cx, cy) - stP.getStrokeWidth();
            cv.drawCircle(cx, cy, r, bgP);
            cv.drawCircle(cx, cy, r, stP);
            float u = r * 0.36f;
            if (iconType == 0) {
                icP.setStyle(Paint.Style.FILL);
                cv.drawRoundRect(cx - u * 0.7f, cy - u, cx - u * 0.22f, cy + u, 4, 4, icP);
                cv.drawRoundRect(cx + u * 0.22f, cy - u, cx + u * 0.7f, cy + u, 4, 4, icP);
            } else if (iconType == 1) {
                icP.setStyle(Paint.Style.STROKE);
                icP.setStrokeWidth(r * 0.08f);
                cv.drawRoundRect(cx - u * 0.42f, cy - u * 1.05f, cx + u * 0.42f, cy + u * 0.15f, u * 0.42f, u * 0.42f, icP);
                cv.drawArc(cx - u * 0.85f, cy - u * 0.55f, cx + u * 0.85f, cy + u * 0.65f, 0, 180, false, icP);
                cv.drawLine(cx, cy + u * 0.65f, cx, cy + u * 1.1f, icP);
                cv.drawLine(cx - u * 0.45f, cy + u * 1.1f, cx + u * 0.45f, cy + u * 1.1f, icP);
            } else if (iconType == 2) {
                icP.setStyle(Paint.Style.STROKE);
                icP.setStrokeWidth(r * 0.09f);
                cv.drawLine(cx - u * 0.7f, cy - u * 0.7f, cx + u * 0.7f, cy + u * 0.7f, icP);
                cv.drawLine(cx + u * 0.7f, cy - u * 0.7f, cx - u * 0.7f, cy + u * 0.7f, icP);
            } else if (iconType == 3) {
                icP.setStyle(Paint.Style.FILL);
                Path p = new Path();
                p.moveTo(cx - u * 0.5f, cy - u * 0.9f);
                p.lineTo(cx + u * 0.9f, cy);
                p.lineTo(cx - u * 0.5f, cy + u * 0.9f);
                p.close();
                cv.drawPath(p, icP);
            }
        }
    }

    static class GeminiAuroraView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private float t = 0f, smoothLvl = 0.15f, targetLvl = 0.15f;
        private int mode = 0;
        private boolean alive = true;

        GeminiAuroraView(Context c) { super(c); }
        void setMode(int m) { mode = m; if (m == 0) targetLvl = 0.08f; else if (m == 1) targetLvl = 0.28f; else if (m == 3) targetLvl = 0.55f; }
        void setLevel(float rms) { targetLvl = Math.max(0.2f, Math.min(1f, (rms + 2f) / 10f)); }
        void stop() { alive = false; }

        @Override protected void onDraw(Canvas cv) {
            int w = getWidth(), h = getHeight();
            t += (mode == 3 ? 0.065f : 0.032f);
            smoothLvl += (targetLvl - smoothLvl) * 0.12f;

            float glowY = h * 0.88f;
            float glowR = Math.max(w, h) * (0.52f + smoothLvl * 0.18f);
            int c1 = (mode == 3) ? 0x668B5CF6 : 0x660EA5E9;
            int c2 = (mode == 2) ? 0x4422D3EE : 0x333B82F6;
            p.setShader(new RadialGradient(w * 0.5f, glowY, glowR, new int[] { c1, c2, 0x00000000 }, null, Shader.TileMode.CLAMP));
            cv.drawRect(0, h * 0.35f, w, h, p);

            drawWave(cv, w, h, h * 0.72f, 26f + smoothLvl * 48f, 1.3f, t, 0xAA38BDF8, 0x0038BDF8);
            drawWave(cv, w, h, h * 0.76f, 22f + smoothLvl * 42f, 1.8f, -t * 1.2f, 0x99818CF8, 0x00818CF8);
            drawWave(cv, w, h, h * 0.80f, 18f + smoothLvl * 34f, 2.3f, t * 1.5f, 0x8822D3EE, 0x0022D3EE);

            if (alive) postInvalidateOnAnimation();
        }

        private void drawWave(Canvas cv, int w, int h, float baseY, float amp, float freq, float phase, int topCol, int botCol) {
            path.reset();
            path.moveTo(0, h);
            for (int x = 0; x <= w; x += 18) {
                float nx = (float) x / w;
                float env = (float) Math.sin(nx * Math.PI);
                float y = baseY + (float) Math.sin(nx * Math.PI * 2f * freq + phase) * amp * env;
                path.lineTo(x, y);
            }
            path.lineTo(w, h);
            path.close();
            p.setShader(new LinearGradient(0, baseY - amp, 0, h, topCol, botCol, Shader.TileMode.CLAMP));
            cv.drawPath(path, p);
        }
    }
}

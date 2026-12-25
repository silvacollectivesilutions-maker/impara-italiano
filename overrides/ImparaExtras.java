package com.germansilva.italianomaestro;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;
import java.util.Locale;

public class ImparaExtras {
    private static TextToSpeech tts;
    private static boolean isTtsReady = false;
    private static String currentLang = "it";

    public static void initTTS(Context context) {
        if (tts == null) {
            tts = new TextToSpeech(context.getApplicationContext(), status -> {
                if (status == TextToSpeech.SUCCESS) {
                    isTtsReady = true;
                    applyLanguage(currentLang);
                }
            });
        }
    }

    public static void setLanguage(String lang) {
        currentLang = (lang == null || lang.isEmpty()) ? "it" : lang;
        if (isTtsReady && tts != null) applyLanguage(currentLang);
    }

    private static void applyLanguage(String lang) {
        Locale loc;
        switch (lang.toLowerCase()) {
            case "es": loc = new Locale("es", "ES"); break;
            case "en": loc = Locale.US; break;
            case "fr": loc = Locale.FRANCE; break;
            case "pt": loc = new Locale("pt", "BR"); break;
            case "de": loc = Locale.GERMANY; break;
            case "id": loc = new Locale("id", "ID"); break;
            case "tl": loc = new Locale("tl", "PH"); break;
            default:   loc = Locale.ITALIAN; break;
        }
        tts.setLanguage(loc);
    }

    public static void speakText(String text, float speed) {
        if (isTtsReady && tts != null && text != null && !text.trim().isEmpty()) {
            applyLanguage(currentLang);
            tts.setSpeechRate(speed);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "TTS_AUDIO");
        }
    }

    public static void speakItalian(String text, float speed) {
        setLanguage("it");
        speakText(text, speed);
    }

    public static void mostrarVerbos(Context context) {
        Toast.makeText(context, "Lista de verbos", Toast.LENGTH_SHORT).show();
    }
}

package com.germansilva.italianomaestro;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Banco 100% offline para barco sin internet:
 * Genera 524 frases reales, utiles y categorizadas por cada uno de los 8 idiomas
 * (4,192 frases en total: ES, IT, EN, FR, PT, DE, ID, TL).
 */
public final class ImparaOfflineAcademy {
  private static final HashMap<Integer, ArrayList<String[]>> CACHE =
    new HashMap<>();

  // Orden de columnas: 0=ES, 1=IT, 2=EN, 3=FR, 4=PT, 5=DE, 6=ID, 7=TL
  private static final String[][] DRINKS = {
    {"un Negroni","un Negroni","a Negroni","un Negroni","um Negroni","einen Negroni","Negroni","Negroni"},
    {"un Espresso Martini","un Espresso Martini","an Espresso Martini","un Espresso Martini","um Espresso Martini","einen Espresso Martini","Espresso Martini","Espresso Martini"},
    {"un Mojito fresco","un Mojito fresco","a fresh Mojito","un Mojito frais","um Mojito fresco","einen frischen Mojito","Mojito segar","sariwang Mojito"},
    {"una Margarita clasica","una Margarita classica","a classic Margarita","une Margarita classique","uma Margarita classica","eine klassische Margarita","Margarita klasik","klasikong Margarita"},
    {"un Aperol Spritz","un Aperol Spritz","an Aperol Spritz","un Aperol Spritz","um Aperol Spritz","einen Aperol Spritz","Aperol Spritz","Aperol Spritz"},
    {"un Gin Tonic","un Gin Tonic","a Gin and Tonic","un Gin Tonic","um Gin Tonica","einen Gin Tonic","Gin Tonic","Gin Tonic"},
    {"un Old Fashioned","un Old Fashioned","an Old Fashioned","un Old Fashioned","um Old Fashioned","einen Old Fashioned","Old Fashioned","Old Fashioned"},
    {"una Pina Colada","una Pina Colada","a Pina Colada","une Pina Colada","uma Pina Colada","eine Pina Colada","Pina Colada","Pina Colada"},
    {"un whisky reserva","un whisky riserva","a reserve whiskey","un whisky reserve","um uisque reserva","einen Reserve-Whisky","wiski spesial","espesyal na whisky"},
    {"una cerveza fria","una birra fredda","a cold beer","une biere fraiche","uma cerveja gelada","ein kaltes Bier","bir dingin","malamig na beer"},
    {"una copa de vino tinto","un calice di vino rosso","a glass of red wine","un verre de vin rouge","uma taca de vinho tinto","ein Glas Rotwein","segelas anggur merah","isang basong red wine"},
    {"una copa de vino blanco","un calice di vino bianco","a glass of white wine","un verre de vin blanc","uma taca de vinho branco","ein Glas Weisswein","segelas anggur putih","isang basong white wine"},
    {"una copa de champan","un calice di champagne","a glass of champagne","une coupe de champagne","uma taca de champanhe","ein Glas Champagner","segelas sampanye","isang basong champagne"},
    {"agua con gas","acqua frizzante","sparkling water","de l'eau petillante","agua com gas","Sprudelwasser","air soda","sparkling water"},
    {"agua sin gas","acqua naturale","still water","de l'eau plate","agua sem gas","stilles Wasser","air mineral","tubig na walang gas"},
    {"un cafe espresso","un caffe espresso","an espresso coffee","un cafe expresso","um cafe expresso","einen Espresso","kopi espresso","kapeng espresso"}
  };

  private static final String[][] SUPPLIES = {
    {"hielo","ghiaccio","ice","de la glace","gelo","Eis","es batu","yelo"},
    {"hielo picado","ghiaccio tritato","crushed ice","de la glace pilee","gelo picado","Crushed Ice","es serut","durog na yelo"},
    {"vasos limpios","bicchieri puliti","clean glasses","des verres propres","copos limpos","saubere Glaeser","gelas bersih","malinis na baso"},
    {"copas de vino","calici da vino","wine glasses","des verres a vin","tacas de vinho","Weinglaeser","gelas anggur","baso ng alak"},
    {"limas frescas","lime freschi","fresh limes","des citrons verts","limoes frescos","frische Limetten","jeruk nipis segar","sariwang dayap"},
    {"limones","limoni","lemons","des citrons","limoes sicilianos","Zitronen","lemon","lemon"},
    {"naranjas","arance","oranges","des oranges","laranjas","Orangen","jeruk","kahel"},
    {"menta fresca","menta fresca","fresh mint","de la menthe fraiche","hortela fresca","frische Minze","daun mint segar","sariwang mint"},
    {"servilletas","tovaglioli","napkins","des serviettes","guardanapos","Servietten","serbet","napkin"},
    {"popotes","cannucce","straws","des pailles","canudos","Strohhalme","sedotan","straw"},
    {"agua tonica","acqua tonica","tonic water","du tonic","agua tonica","Tonic Water","air tonik","tonic water"},
    {"soda","soda","club soda","de l'eau gazeuse","agua com gas","Sodawasser","air soda","soda"},
    {"aceitunas","olive","olives","des olives","azeitonas","Oliven","buah zaitun","oliba"},
    {"cerezas de coctel","ciliegie da cocktail","cocktail cherries","des cerises a cocktail","cerejas de coquetel","Cocktailkirschen","ceri koktail","seresa ng koktel"}
  };

  private static final String[][] PLACES = {
    {"la barra principal","il bar principale","the main bar","le bar principal","o bar principal","die Hauptbar","bar utama","ang pangunahing bar"},
    {"el salon VIP","la sala VIP","the VIP lounge","le salon VIP","o lounge VIP","die VIP-Lounge","ruang VIP","ang VIP lounge"},
    {"la cubierta de piscina","il ponte piscina","the pool deck","le pont piscine","o deck da piscina","das Pooldeck","dek kolam renang","ang pool deck"},
    {"el restaurante","il ristorante","the restaurant","le restaurant","o restaurante","das Restaurant","restoran","ang restawran"},
    {"el teatro","il teatro","the theater","le theatre","o teatro","das Theater","teater","ang teatro"},
    {"la recepcion","la reception","guest services","la reception","a recepcao","die Rezeption","resepsionis","ang reception"},
    {"el ascensor","l'ascensore","the elevator","l'ascenseur","o elevador","der Aufzug","lift","ang elevator"},
    {"los banos","i bagni","the restrooms","les toilettes","os banheiros","die Toiletten","toilet","ang banyo"},
    {"el almacen de barra","il magazzino bar","the bar pantry","la reserve du bar","o estoque do bar","das Barlager","gudang bar","ang bodega ng bar"},
    {"el comedor de tripulacion","la mensa equipaggio","the crew mess","le mess equipage","o refeitorio da tripulacao","die Crew-Messe","kantin kru","ang crew mess"},
    {"mi cabina","la mia cabina","my cabin","ma cabine","minha cabine","meine Kabine","kabin saya","ang aking kabin"},
    {"la cubierta superior","il ponte superiore","the upper deck","le pont superieur","o deck superior","das Oberdeck","dek atas","ang itaas na deck"}
  };

  private static final String[][] ALLERGIES = {
    {"nueces","noci","nuts","des noix","nozes","Nuesse","kacang","mani at nuwes"},
    {"mariscos","frutti di mare","shellfish","des fruits de mer","frutos do mar","Meeresfruechte","makanan laut","lamang-dagat"},
    {"lacteos","latticini","dairy","des produits laitiers","laticinios","Milchprodukte","produk susu","gatas"},
    {"gluten","glutine","gluten","du gluten","gluten","Gluten","gluten","gluten"},
    {"huevo","uovo","egg","de l'oeuf","ovo","Ei","telur","itlog"},
    {"azucar","zucchero","sugar","du sucre","acucar","Zucker","gula","asukal"},
    {"alcohol","alcol","alcohol","de l'alcool","alcool","Alkohol","alkohol","alkohol"},
    {"cafeina","caffeina","caffeine","de la cafeine","cafeina","Koffein","kafein","kapeina"},
    {"citricos","agrumi","citrus","des agrumes","citricos","Zitrusfruechte","jeruk","sitrus"},
    {"picante","piccante","spicy ingredients","des epices fortes","pimenta","Schaerfe","pedas","maanghang"}
  };

  private static final String[][] TIMES = {
    {"ahora mismo","proprio adesso","right now","tout de suite","agora mesmo","sofort","sekarang juga","ngayon na"},
    {"en dos minutos","tra due minuti","in two minutes","dans deux minutes","em dois minutos","in zwei Minuten","dalam dua menit","sa loob ng dalawang minuto"},
    {"en cinco minutos","tra cinque minuti","in five minutes","dans cinq minutes","em cinco minutos","in fuenf Minuten","dalam lima menit","sa loob ng limang minuto"},
    {"esta noche","stasera","tonight","ce soir","esta noite","heute Abend","malam ini","ngayong gabi"},
    {"manana por la manana","domani mattina","tomorrow morning","demain matin","amanha de manha","morgen frueh","besok pagi","bukas ng umaga"},
    {"a las seis","alle sei","at six o'clock","a six heures","as seis horas","um sechs Uhr","jam enam","alas sais"},
    {"a las ocho","alle otto","at eight o'clock","a huit heures","as oito horas","um acht Uhr","jam delapan","alas otso"},
    {"a las diez","alle dieci","at ten o'clock","a dix heures","as dez horas","um zehn Uhr","jam sepuluh","alas diyes"},
    {"despues del turno","dopo il turno","after the shift","apres le service","depois do turno","nach der Schicht","setelah shift","pagkatapos ng shift"},
    {"antes de abrir","prima di aprire","before opening","avant l'ouverture","antes de abrir","vor der Oeffnung","sebelum buka","bago magbukas"},
    {"en el proximo puerto","al prossimo porto","at the next port","au prochain port","no proximo porto","im naechsten Hafen","di pelabuhan berikutnya","sa susunod na pantalan"},
    {"el fin de semana","nel fine settimana","on the weekend","le week-end","no fim de semana","am Wochenende","akhir pekan","sa katapusan ng linggo"},
    {"todos los dias","tutti i giorni","every day","tous les jours","todos os dias","jeden Tag","setiap hari","araw-araw"},
    {"un momento, por favor","un attimo, per favore","one moment, please","un instant, s'il vous plait","um momento, por favor","einen Moment, bitte","sebentar ya","sandali lang po"}
  };

  private static final String[][] TOPICS = {
    {"mi turno","il mio turno","my shift","mon service","meu turno","meine Schicht","shift saya","ang shift ko"},
    {"mi descanso","la mia pausa","my break","ma pause","minha pausa","meine Pause","istirahat saya","ang pahinga ko"},
    {"mi familia","la mia famiglia","my family","ma famille","minha familia","meine Familie","keluarga saya","ang pamilya ko"},
    {"la musica en vivo","la musica dal vivo","live music","la musique live","a musica ao vivo","die Live-Musik","musik live","ang live music"},
    {"el clima en el mar","il meteo in mare","the weather at sea","la meteo en mer","o clima no mar","das Wetter auf See","cuaca di laut","ang panahon sa dagat"},
    {"el proximo puerto","il prossimo porto","the next port","le prochain port","o proximo porto","der naechste Hafen","pelabuhan berikutnya","ang susunod na puerto"},
    {"el desayuno","la colazione","breakfast","le petit-dejeuner","o cafe da manha","das Fruehstueck","sarapan","ang almusal"},
    {"la cena","la cena","dinner","le diner","o jantar","das Abendessen","makan malam","ang hapunan"},
    {"el gimnasio","la palestra","the gym","la salle de sport","a academia","das Fitnessstudio","gym","ang gym"},
    {"mi pais","il mio paese","my country","mon pays","meu pais","mein Land","negara saya","ang bansa ko"},
    {"la cocteleria","la mixologia","mixology","la mixologie","a coquetelaria","die Mixologie","meracik koktail","paggawa ng koktel"},
    {"el trabajo en equipo","il lavoro di squadra","teamwork","le travail d'equipe","o trabalho em equipe","die Teamarbeit","kerja tim","pagtutulungan"}
  };

  // [categoria, poolId, es, it, en, fr, pt, de, id, tl]
  private static final String[][] FRAMES = {
    {"Bar VIP","0","Le gustaria {x}?","Desidera {x}?","Would you like {x}?","Desirez-vous {x} ?","Gostaria de {x}?","Moechten Sie {x}?","Mau pesan {x}?","Gusto mo ba ng {x}?"},
    {"Bar VIP","0","Le recomiendo {x}.","Le consiglio {x}.","I recommend {x}.","Je vous recommande {x}.","Eu recomendo {x}.","Ich empfehle {x}.","Saya rekomendasikan {x}.","Inirerekomenda ko ang {x}."},
    {"Bar VIP","0","Aqui tiene {x}, que lo disfrute!","Ecco {x}, buon divertimento!","Here is {x}, enjoy!","Voici {x}, bonne degustation !","Aqui esta {x}, aproveite!","Hier ist {x}, zum Wohl!","Ini {x}, silakan dinikmati!","Heto na ang {x}, enjoy po!"},
    {"Bar VIP","0","Por favor, {x} con hielo.","Per favore, {x} con ghiaccio.","Please, {x} with ice.","S'il vous plait, {x} avec glacons.","Por favor, {x} com gelo.","Bitte, {x} mit Eis.","Tolong {x} pakai es batu.","Pakiusap, {x} na may yelo."},
    {"Bar VIP","0","Por favor, {x} sin hielo.","Per favore, {x} senza ghiaccio.","Please, {x} without ice.","S'il vous plait, {x} sans glacons.","Por favor, {x} sem gelo.","Bitte, {x} ohne Eis.","Tolong {x} tanpa es batu.","Pakiusap, {x} na walang yelo."},
    {"Bar VIP","0","Desea repetir {x}?","Desidera un altro {x}?","Would you like another {x}?","Souhaitez-vous encore {x} ?","Gostaria de mais {x}?","Moechten Sie noch {x}?","Mau tambah {x} lagi?","Gusto mo pa ba ng isa pang {x}?"},
    {"Bar VIP","0","Enseguida preparo {x}.","Preparo subito {x}.","Preparing {x} right away.","Je prepare {x} tout de suite.","Ja vou preparar {x}.","Ich bereite {x} sofort zu.","Saya siapkan {x} sekarang.","Ihahanda ko na agad ang {x}."},
    {"Bar VIP","0","Nuestra especialidad hoy es {x}.","La nostra specialita oggi e {x}.","Our specialty tonight is {x}.","Notre specialite ce soir est {x}.","Nossa especialidade hoje e {x}.","Unsere Spezialitaet heute ist {x}.","Spesialisasi kami malam ini {x}.","Ang espesyalidad namin ngayon ay {x}."},
    {"Bar VIP","0","Le gusto {x}?","Le e piaciuto {x}?","Did you enjoy {x}?","Avez-vous aime {x} ?","Voce gostou de {x}?","Hat Ihnen {x} geschmeckt?","Apakah suka dengan {x}?","Nagustuhan mo ba ang {x}?"},
    {"Bar VIP","0","Disculpe, se agoto {x}.","Mi scusi, abbiamo finito {x}.","I am sorry, we are out of {x}.","Desole, nous n'avons plus de {x}.","Desculpe, acabou {x}.","Entschuldigung, {x} ist leider aus.","Maaf, stok {x} sedang habis.","Paumanhin po, ubos na ang {x}."},
    {"Crucero","1","Necesitamos mas {x} en la barra.","Ci serve altro {x} al bar.","We need more {x} at the bar.","Il nous faut plus de {x} au bar.","Precisamos de mais {x} no bar.","Wir brauchen mehr {x} an der Bar.","Kami butuh lebih banyak {x} di bar.","Kailangan natin ng mas maraming {x} sa bar."},
    {"Crucero","1","Voy a traer {x} ahora mismo.","Vado subito a prendere {x}.","I am getting {x} right now.","Je vais chercher {x} tout de suite.","Vou buscar {x} agora mesmo.","Ich hole sofort {x}.","Saya ambil {x} sekarang juga.","Kukunin ko na agad ang {x}."},
    {"Crucero","1","Me ayudas con {x}, por favor?","Puoi aiutarmi con {x}, per favore?","Can you help me with {x}, please?","Peux-tu m'aider avec {x}, s'il te plait ?","Pode me ajudar com {x}, por favor?","Kannst du mir bitte mit {x} helfen?","Bisa bantu saya dengan {x}?","Puwede bang patulong sa {x}?"},
    {"Crucero","1","Donde puedo encontrar {x}?","Dove trovo {x}?","Where can I find {x}?","Ou puis-je trouver {x} ?","Onde encontro {x}?","Wo finde ich {x}?","Di mana saya bisa ambil {x}?","Saan ko makikita ang {x}?"},
    {"Crucero","1","Aqui tienes {x}, todo listo!","Ecco {x}, tutto pronto!","Here is {x}, all set!","Voici {x}, tout est pret !","Aqui esta {x}, tudo pronto!","Hier ist {x}, alles bereit!","Ini {x}, sudah siap!","Heto na ang {x}, handa na!"},
    {"Crucero","1","Por favor, repon {x}.","Per favore, rifornisci {x}.","Please restock {x}.","Merci de reapprovisionner {x}.","Por favor, reponha {x}.","Bitte fuelle {x} nach.","Tolong isi ulang {x}.","Paki-restock naman ng {x}."},
    {"Crucero","1","Casi nos quedamos sin {x}.","Stiamo quasi finendo {x}.","We are running low on {x}.","Nous manquons presque de {x}.","Estamos quase sem {x}.","Uns geht fast {x} aus.","Stok {x} kita hampir habis.","Halos ubos na ang {x} natin."},
    {"Crucero","1","Muchas gracias por traer {x}!","Grazie mille per aver portato {x}!","Thank you so much for bringing {x}!","Merci beaucoup d'avoir apporte {x} !","Muito obrigado por trazer {x}!","Vielen Dank fuers Bringen von {x}!","Terima kasih banyak sudah bawa {x}!","Maraming salamat sa pagdala ng {x}!"},
    {"Crucero","2","Donde queda {x}?","Dove si trova {x}?","Where is {x}?","Ou se trouve {x} ?","Onde fica {x}?","Wo befindet sich {x}?","Di mana letak {x}?","Saan matatagpuan ang {x}?"},
    {"Crucero","2","Siga derecho hacia {x}.","Vada dritto verso {x}.","Go straight ahead to {x}.","Allez tout droit vers {x}.","Siga em frente ate {x}.","Gehen Sie geradeaus zu {x}.","Jalan lurus ke arah {x}.","Dumiretso lang papunta sa {x}."},
    {"Crucero","2","Hoy trabajo en {x}.","Oggi lavoro presso {x}.","I am working at {x} today.","Je travaille a {x} aujourd'hui.","Hoje trabalho em {x}.","Heute arbeite ich bei {x}.","Hari ini saya kerja di {x}.","Nagtatrabaho ako sa {x} ngayon."},
    {"Crucero","2","Nos vemos en {x}!","Ci vediamo presso {x}!","See you at {x}!","On se retrouve a {x} !","A gente se ve em {x}!","Wir sehen uns bei {x}!","Sampai jumpa di {x}!","Kita tayo sa {x}!"},
    {"Crucero","2","Sigame hacia {x}, por favor.","Mi segua verso {x}, per favore.","Follow me to {x}, please.","Suivez-moi vers {x}, s'il vous plait.","Siga-me ate {x}, por favor.","Folgen Sie mir bitte zu {x}.","Ikuti saya ke {x}, silakan.","Sumunod po kayo sa akin sa {x}."},
    {"Crucero","2","Esta abierto {x} ahora?","E aperto {x} adesso?","Is {x} open right now?","Est-ce que {x} est ouvert maintenant ?","Esta aberto {x} agora?","Ist {x} jetzt geoeffnet?","Apakah {x} buka sekarang?","Bukas ba ang {x} ngayon?"},
    {"Emergencias","3","Esta bebida contiene {x}?","Questo drink contiene {x}?","Does this drink contain {x}?","Cette boisson contient-elle {x} ?","Esta bebida contem {x}?","Enthaelt dieses Getraenk {x}?","Apakah minuman ini mengandung {x}?","May {x} ba ang inuming ito?"},
    {"Emergencias","3","El huesped es alergico a {x}.","L'ospite e allergico a {x}.","The guest is allergic to {x}.","Le client est allergique a {x}.","O hospede e alergico a {x}.","Der Gast ist allergisch gegen {x}.","Tamu ini alergi terhadap {x}.","Ang bisita ay may allergy sa {x}."},
    {"Emergencias","3","Preparalo sin {x}, por favor.","Preparalo senza {x}, per favore.","Please prepare it without {x}.","Preparez-le sans {x}, s'il vous plait.","Prepare sem {x}, por favor.","Bitte ohne {x} zubereiten.","Tolong buat tanpa {x}.","Pakihanda po ito nang walang {x}."},
    {"Emergencias","3","Tenemos una opcion segura sin {x}.","Abbiamo un'opzione sicura senza {x}.","We have a safe option without {x}.","Nous avons une option sure sans {x}.","Temos uma opcao segura sem {x}.","Wir haben eine sichere Option ohne {x}.","Kami punya pilihan aman tanpa {x}.","May ligtas kaming opsyon na walang {x}."},
    {"Numeros","4","Su pedido estara listo {x}.","Il suo ordine sara pronto {x}.","Your order will be ready {x}.","Votre commande sera prete {x}.","Seu pedido ficara pronto {x}.","Ihre Bestellung ist fertig {x}.","Pesanan Anda siap {x}.","Handa na ang order mo {x}."},
    {"Numeros","4","Mi turno empieza {x}.","Il mio turno inizia {x}.","My shift starts {x}.","Mon service commence {x}.","Meu turno comeca {x}.","Meine Schicht beginnt {x}.","Shift saya mulai {x}.","Magsisimula ang shift ko {x}."},
    {"Numeros","4","Nos reunimos {x}?","Ci incontriamo {x}?","Can we meet {x}?","On se retrouve {x} ?","Podemos nos encontrar {x}?","Treffen wir uns {x}?","Bisa kita ketemu {x}?","Puwede ba tayong magkita {x}?"},
    {"Numeros","4","La barra abre {x}.","Il bar apre {x}.","The bar opens {x}.","Le bar ouvre {x}.","O bar abre {x}.","Die Bar oeffnet {x}.","Bar buka {x}.","Magbubukas ang bar {x}."},
    {"Numeros","4","Por favor vuelva {x}.","Torni pure {x}.","Please come back {x}.","Revenez {x}, s'il vous plait.","Por favor volte {x}.","Bitte kommen Sie {x} wieder.","Silakan kembali lagi {x}.","Bumalik po kayo {x}."},
    {"Diario","5","Me gusta mucho {x}.","Mi piace molto {x}.","I really like {x}.","J'aime beaucoup {x}.","Eu gosto muito de {x}.","Ich mag {x} sehr.","Saya sangat suka {x}.","Gusto ko talaga ang {x}."},
    {"Diario","5","Como va {x} hoy?","Come va {x} oggi?","How is {x} today?","Comment se passe {x} aujourd'hui ?","Como esta {x} hoje?","Wie laeuft {x} heute?","Bagaimana {x} hari ini?","Kumusta ang {x} ngayon?"},
    {"Diario","5","Hablemos sobre {x}.","Parliamo di {x}.","Let's talk about {x}.","Parlons de {x}.","Vamos falar sobre {x}.","Sprechen wir ueber {x}.","Ayo bicara tentang {x}.","Pag-usapan natin ang {x}."},
    {"Diario","5","Necesito tiempo para {x}.","Ho bisogno di tempo per {x}.","I need time for {x}.","J'ai besoin de temps pour {x}.","Preciso de tempo para {x}.","Ich brauche Zeit fuer {x}.","Saya butuh waktu untuk {x}.","Kailangan ko ng oras para sa {x}."},
    {"Diario","5","Cuentame sobre {x}.","Raccontami di {x}.","Tell me about {x}.","Parle-moi de {x}.","Me conte sobre {x}.","Erzaehl mir von {x}.","Ceritakan tentang {x}.","Ikuwento mo sa akin ang {x}."}
  };

  private static String[][] getPool(String poolId) {
    switch (poolId) {
      case "0": return DRINKS;
      case "1": return SUPPLIES;
      case "2": return PLACES;
      case "3": return ALLERGIES;
      case "4": return TIMES;
      default: return TOPICS;
    }
  }

  /**
   * Devuelve 514+ frases generadas + las base del idioma (524+ en total),
   * 100% offline y en cache para busqueda instantanea sin internet.
   */
  public static ArrayList<String[]> getPhrases(
      int langIdx, String[][] basePhrases) {
    int safe = Math.max(0, Math.min(langIdx, 7));
    ArrayList<String[]> cached = CACHE.get(safe);
    if (cached != null) return cached;

    ArrayList<String[]> out = new ArrayList<>(540);
    if (basePhrases != null) {
      for (String[] b : basePhrases) {
        out.add(b);
      }
    }
    for (String[] f : FRAMES) {
      String cat = f[0];
      String[][] pool = getPool(f[1]);
      String esTmpl = f[2];
      String tgTmpl = f[2 + safe];
      for (String[] item : pool) {
        String target = tgTmpl.replace("{x}", item[safe]);
        String es = esTmpl.replace("{x}", item[0]);
        out.add(new String[] { cat, target, es, "Audio offline" });
      }
    }
    CACHE.put(safe, out);
    return out;
  }

  public static int count(int langIdx, String[][] basePhrases) {
    return getPhrases(langIdx, basePhrases).size();
  }
}

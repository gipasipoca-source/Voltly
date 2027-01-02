package it.valori.batteria;

import java.util.ArrayList;
import java.util.List;

/**
 * Le novità mostrate nella finestra dopo un aggiornamento (Java puro).
 *
 * DOVE SCRIVERE LE NOVITÀ DELLE PROSSIME VERSIONI: qui sotto, in ENTRIES. Per ogni nuova versione si aggiunge UN blocco
 * in cima all'elenco, con lo stesso versionCode e versionName di app/build.gradle e le frasi in italiano e in inglese
 * (una frase per riga dell'elenco). Non serve toccare altro: la finestra, il promemoria e il pulsante in Dettagli la usano da soli.
 * Chi salta più versioni vede i blocchi di tutte le versioni intermedie, dalla più recente alla più vecchia.
 */
final class WhatsNew {
    static final class Entry {
        final int code;
        final String version;
        private final String[] it, en;

        Entry(int code, String version, String[] it, String[] en) {
            this.code = code;
            this.version = version;
            this.it = it;
            this.en = en;
        }

        /** Le frasi nella lingua indicata ("it" o inglese per tutte le altre). */
        String[] items(String lang) {
            return "it".equals(lang) ? it : en;
        }
    }

    /** Dalla più recente alla più vecchia. */
    static final Entry[] ENTRIES = {
            new Entry(87, "4.0.1", new String[]{"Tolto il tema Liquid Glass."}, new String[]{"Removed the Liquid Glass theme."}),
            new Entry(86, "4.0.0", new String[]{"Nuovo tema Liquid Glass: vetro traslucido con riflessi morbidi e sfumature chiare.", "Dieselpunk: tolta la cornice a tutto schermo.", "Pixel: sistemata la pagina Stato (batteria che cambiava misura, testo sotto la barra)."}, new String[]{"New Liquid Glass theme: translucent glass with soft highlights and light gradients.", "Dieselpunk: the full-screen frame is gone.", "Pixel: fixed the Status page (battery changing size, text under the bar)."}),
            new Entry(85, "3.8.9", new String[]{"Swipe tra le schede più stabile: niente titolo doppio, cornice e barra non saltano."}, new String[]{"More stable swiping between screens: no double title, frame and tab bar no longer jump."}),
            new Entry(84, "3.8.8", new String[]{"Con lo swipe tra le schede cornice, titoli e barra non si spostano più verso l'alto."}, new String[]{"Swiping between screens no longer pushes the frame, titles and tab bar upwards."}),
            new Entry(83, "3.8.7", new String[]{"Dieselpunk: la cornice dorata ha gli angoli arrotondati e non viene più tagliata."}, new String[]{"Dieselpunk: the golden frame has rounded corners and is no longer cut off."}),
            new Entry(82, "3.8.6", new String[]{"Dieselpunk: la cornice dorata ha gli angoli arrotondati e non viene più tagliata."}, new String[]{"Dieselpunk: the golden frame has rounded corners and is no longer cut off."}),
            new Entry(81, "3.8.5", new String[]{"Dieselpunk: tolto il manometro (troppo lento). Ora barra d'ottone con scala da 0 a 100 e indice."}, new String[]{"Dieselpunk: gauge removed (too slow). Now a brass bar with a 0-100 scale and a pointer."}),
            new Entry(80, "3.8.4", new String[]{"Manometro Dieselpunk ridotto a quadrante e lancetta: niente ingranaggi, rilievi, gemme né percentuale al centro."}, new String[]{"Dieselpunk gauge reduced to dial and needle: no gears, raised parts, gems or centre percentage."}),
            new Entry(79, "3.8.3", new String[]{"Manometro Dieselpunk semplificato: niente tubi, vapore e crepe, risoluzione più alta."}, new String[]{"Simplified Dieselpunk gauge: no pipes, steam or cracks, higher resolution."}),
            new Entry(78, "3.8.2", new String[]{"Dieselpunk più leggero: cornici semplici, manometro meno pesante e avviato dopo la schermata."}, new String[]{"Lighter Dieselpunk: simpler frames, a lighter gauge that starts after the screen is ready."}),
        new Entry(77, "3.8.1",
                    new String[]{
                            "Dieselpunk più leggero: tolte la grana metallica e l'ombra sotto i riquadri."},
                    new String[]{
                            "Lighter Dieselpunk: the metal grain texture and the shadow under the cards are gone."}),
            new Entry(76, "3.8.0",
                    new String[]{
                            "Nuovo tema Tramonto: sfumatura viola-arancio e schede di vetro scuro, leggero."},
                    new String[]{
                            "New Sunset theme: violet-to-orange gradient and dark glass cards, lightweight."}),
            new Entry(75, "3.7.0",
                    new String[]{
                            "Dieselpunk: tolta la variante Legno, era troppo pesante."},
                    new String[]{
                            "Dieselpunk: the Wood variant is removed, it was too heavy."}),
            new Entry(74, "3.6.11",
                    new String[]{
                            "Dieselpunk: all'apertura la pagina compare tutta insieme, il manometro per ultimo."},
                    new String[]{
                            "Dieselpunk: the whole page now appears at once on launch, the gauge last."}),
            new Entry(73, "3.6.10",
                    new String[]{
                            "Avvio a freddo più rapido."},
                    new String[]{
                            "Faster cold start."}),
            new Entry(72, "3.6.9",
                    new String[]{
                            "Dieselpunk: anche la cornice a tutto schermo resta in cache, avvio più rapido."},
                    new String[]{
                            "Dieselpunk: the full-screen frame is cached too, for a faster start."}),
            new Entry(71, "3.6.8",
                    new String[]{
                            "Dieselpunk: il quadrante all'apertura compare con più regolarità."},
                    new String[]{
                            "Dieselpunk: the dial shows up more reliably when the app opens."}),
            new Entry(70, "3.6.7",
                    new String[]{
                            "Dieselpunk: il quadrante compare subito all'apertura."},
                    new String[]{
                            "Dieselpunk: the dial shows up right away when the app opens."}),
            new Entry(69, "3.6.6",
                    new String[]{
                            "Dieselpunk: la scheda del manometro non è più vuota all'apertura."},
                    new String[]{
                            "Dieselpunk: the gauge card is no longer empty when the app opens."}),
            new Entry(68, "3.6.5",
                    new String[]{
                            "Niente più lampo chiaro all'apertura con Dieselpunk, Pixel e AMOLED."},
                    new String[]{
                            "No more light flash when opening the app with Dieselpunk, Pixel and AMOLED."}),
            new Entry(67, "3.6.4",
                    new String[]{
                            "Avvio più veloce con il tema Dieselpunk."},
                    new String[]{
                            "Faster start with the Dieselpunk theme."}),
            new Entry(66, "3.6.3",
                    new String[]{
                            "Sfondo Legno del Dieselpunk: le barre di sistema in alto e in basso sono marrone scuro, non più verdi."},
                    new String[]{
                            "Dieselpunk Wood background: the system bars at the top and bottom are dark brown, no longer green."}),
            new Entry(65, "3.6.2",
                    new String[]{
                            "Sfondo Legno del Dieselpunk: legno molto scuro e consumato, ferro battuto, niente verde."},
                    new String[]{
                            "Dieselpunk Wood background: very dark worn wood, wrought iron, no green."}),
            new Entry(64, "3.6.1",
                    new String[]{
                            "Tema Dieselpunk: nuovo sfondo in legno (Dettagli > Aspetto), con schede in ferro nero e rivetti."},
                    new String[]{
                            "Dieselpunk theme: new Wood background (Details > Appearance), with black iron cards with rivets."}),
            new Entry(63, "3.6.0",
                    new String[]{
                            "Nuove lingue: tedesco, spagnolo e francese (Dettagli > Lingua).",
                            "Widget: corrente e potenza si aggiornano ogni secondo a schermo acceso."},
                    new String[]{
                            "New languages: German, Spanish and French (Details > Language).",
                            "Widget: current and power update every second while the screen is on."}),
            new Entry(62, "3.5.4",
                    new String[]{
                            "Corretto il testo delle novità dell'aggiornamento: ora mostra quelle giuste."},
                    new String[]{
                            "Fixed the update news text: it now shows the right news."}),
            new Entry(61, "3.5.3",
                    new String[]{
                            "Widget: in Dettagli > Widget scegli cosa mostrano la terza e la quarta voce (prima Cicli e Salute): cicli, salute, tensione, corrente, potenza o capacità."},
                    new String[]{
                            "Widget: in Details > Widget you choose what the third and fourth items show (previously Cycles and Health): cycles, health, voltage, current, power or capacity."}),
            new Entry(60, "3.5.2",
                    new String[]{
                            "Consumi: se il telefono non segnala lo scollegamento del caricatore, il grafico non mostra più una ricarica lunga ore."},
                    new String[]{
                            "Usage: if the phone does not report that the charger was unplugged, the chart no longer shows a charge lasting hours."}),
            new Entry(59, "3.5.1",
                    new String[]{
                            "Tema Dieselpunk: il riflesso del vetro con l'inclinazione ora scorre lungo il bordo, come su una cupola, e non galleggia più sul quadrante."},
                    new String[]{
                            "Dieselpunk theme: the glass reflection now slides along the rim as you tilt the phone, like on a dome, instead of floating over the dial."}),
            new Entry(58, "3.5.0",
                    new String[]{
                            "Tema Dieselpunk: il riflesso sul vetro del manometro si muove quando inclini il telefono."},
                    new String[]{
                            "Dieselpunk theme: the reflection on the gauge glass now moves as you tilt the phone."}),
            new Entry(57, "3.4.3",
                    new String[]{
                            "Widget: alzando l'opacità dello sfondo i testi non spariscono più (bianco su bianco): scelgono sempre chiaro o scuro insieme allo sfondo."},
                    new String[]{
                            "Widget: with the background opacity raised, text no longer vanishes (white on white); it always follows the same light or dark choice as the background."}),
            new Entry(56, "3.4.2",
                    new String[]{
                            "Tema Pixel: in carica lampeggia solo la tacca successiva della batteria; il fulmine resta sempre acceso. In Dettagli il testo sui dispositivi collegati non cita più l'orologio."},
                    new String[]{
                            "Pixel theme: while charging, only the next battery segment blinks; the bolt now stays lit. In Details, the note on connected devices no longer mentions watches."}),
            new Entry(55, "3.4.1",
                    new String[]{
                            "Tema Pixel: quando scorri, il labirinto dietro il titolo sparisce del tutto (e si ferma), così il titolo piccolo si legge bene; torna e riparte quando torni in cima."},
                    new String[]{
                            "Pixel theme: when you scroll, the maze behind the title now disappears completely (and stops) so the small title reads clearly; it comes back and restarts when you return to the top."}),
            new Entry(54, "3.4.0",
                    new String[]{
                            "Tema Pixel: dietro il titolo c'è ora un labirinto in pixel art. Una scintilla mangia i puntini di energia da sola e scappa da tre scarabei; coi bolt gialli agli angoli può rincorrerli per qualche secondo. In Dettagli, Aspetto, puoi scegliere 30 (di base) o 60 fotogrammi al secondo. Si ferma con l'app in secondo piano e con «Riduci animazioni» di Android."},
                    new String[]{
                            "Pixel theme: there is now a pixel-art maze behind the title. A spark eats the energy dots on its own and runs from three bugs; with the yellow bolts in the corners it can chase them for a few seconds. In Details, Appearance, you can pick 30 (default) or 60 frames per second. It stops when the app is in the background and with Android's \"Remove animations\"."}),
            new Entry(53, "3.3.1",
                    new String[]{
                            "Tema Pixel: il bordo bianco in alto della prima finestra di ogni scheda non è più coperto dalla testata; ora la finestra ha il suo profilo completo."},
                    new String[]{
                            "Pixel theme: the white edge at the top of the first window on each tab is no longer hidden under the header; the window now shows its full outline."}),
            new Entry(52, "3.3.0",
                    new String[]{
                            "Nuovo tema Pixel in stile videogioco retrò: font a pixel, finestre con bordi a gradini, pulsanti a tasto, batteria in pixel art con segmenti come i punti vita e il fulmine che lampeggia in carica, sfondo notte con le stelle. Si sceglie in Dettagli, tra i temi. Gli altri temi e il widget non cambiano.",
                            "Il tema Futuristico è stato tolto: chi lo usava torna ad Automatico.",
                            "Dieselpunk: i tubi ai lati ora poggiano sulla placca, tra il quadrante e il bordo, con collari e una base imbullonata; non tagliano più il bordo e non sembrano più sospesi. Le gemme turchesi sono passate agli angoli in alto.",
                            "Dieselpunk: gli ingranaggi girano un po' più veloci anche quando il caricatore è scollegato; in carica il vapore esce continuo dai due tubi, come una colonna alta che sale dritta, invece che a sbuffi.",
                            "Riquadro nelle impostazioni rapide: nuova icona in stile One UI, con il livello che segue la batteria e il fulmine quando il caricatore è collegato."},
                    new String[]{
                            "New Pixel theme in the style of retro video games: a pixel font, windows with stepped borders, key-style buttons, a pixel-art battery with segments like hit points and a bolt that blinks while charging, and a starry night background. Pick it in Details, among the themes. Other themes and the widget are unchanged.",
                            "The Futuristic theme has been removed: anyone using it goes back to Automatic.",
                            "Dieselpunk: the pipes at the sides now rest on the plate, between the dial and the edge, with collars and a bolted base; they no longer cut across the edge and no longer look suspended. The turquoise gems moved to the top corners.",
                            "Dieselpunk: the gears turn a bit faster when the charger is unplugged; while charging, the steam comes out of both pipes continuously, as a tall column rising straight up, instead of in puffs.",
                            "Quick Settings tile: new One UI-style icon, with the level following the battery and a bolt when the charger is connected."}),
            new Entry(51, "3.2.8",
                    new String[]{
                            "Dieselpunk: gli ingranaggi ai lati del manometro ora sono interi (prima i denti venivano tagliati dal bordo), si incastrano con un vero gioco tra i denti senza compenetrarsi, e la placca proietta un'ombra su di loro, così si vede che stanno dietro."},
                    new String[]{
                            "Dieselpunk: the gears at the sides of the gauge are now whole (their teeth used to be cut off by the edge), mesh with a real gap between the teeth without overlapping, and the plate casts a shadow on them so they clearly sit behind it."}),
            new Entry(50, "3.2.7",
                    new String[]{
                            "Dieselpunk: quadrante invecchiato con ombra interna e macchie d'ossido, gemme turchesi che pulsano durante la ricarica, un riflesso di luce che attraversa ogni tanto il vetro, lancetta con riflesso metallico, vetro con spessore e condensa con goccioline quando fa caldo, e schede con ombra interna per più profondità."},
                    new String[]{
                            "Dieselpunk: aged dial with inner shadow and oxide stains, turquoise gems that pulse while charging, a glint of light that sweeps across the glass now and then, a needle with a metallic sheen, thicker glass and condensation droplets when it is hot, and cards with an inner shadow for more depth."}),
            new Entry(49, "3.2.6",
                    new String[]{
                            "Dieselpunk: il vetro del manometro ha un riflesso più realistico (riflesso curvo, mezzaluna lucida sul bordo e punto luce) e il vapore dai tubi è più grande, più denso e più visibile, e resta un momento nell'aria prima di svanire."},
                    new String[]{
                            "Dieselpunk: the gauge glass has a more realistic reflection (curved glare, bright crescent on the rim and a highlight) and the steam from the pipes is larger, denser and easier to see, and it lingers in the air for a moment before fading."}),
            new Entry(48, "3.2.5",
                    new String[]{
                            "Dieselpunk: nel manometro si vedono ingranaggi d'ottone e rame che girano dentro il medaglione, il vetro ha un riflesso più realistico, e i tubi e gli ingranaggi ai lati hanno luce e materiali più veri."},
                    new String[]{
                            "Dieselpunk: the gauge now shows brass and copper gears turning inside the medallion, the glass has a more realistic reflection, and the pipes and side gears have more realistic light and materials."}),
            new Entry(47, "3.2.4",
                    new String[]{
                            "Dieselpunk: la scritta di stato sotto il medaglione (per esempio «In carica · Caricatore di rete») è più grande e va su due righe, con la spia sulla prima. Gli altri temi e il widget non cambiano."},
                    new String[]{
                            "Dieselpunk: the status text under the medallion (for example \"Charging · AC charger\") is larger and runs on two lines, with the indicator on the first. Other themes and the widget are unchanged."}),
            new Entry(46, "3.2.3",
                    new String[]{
                            "Consumi: al posto di «Tempo prima della ricarica» (che ripeteva la riga sopra il grafico) c'è «Consumo di notte»: la media %/h tra mezzanotte e le 7 nel periodo scelto, utile per scoprire consumi nascosti a telefono fermo. Se nel periodo non ci sono almeno 30 minuti di notte a batteria, mostra n.d. Telefono: toccando la riga «Sensori» si apre l'elenco completo di tutti i sensori del telefono, con nome e produttore. Consumi: sotto «Dall'ultima ricarica» due nuove card, «Ultime scariche» e «Ultime ricariche», con le ultime 5 sessioni di ciascun tipo (inizio, durata, livello da → a) dallo storico di circa 48 ore, quindi possono essere meno di 5. Gli altri temi e il widget non cambiano."},
                    new String[]{
                            "Usage: in place of \"Time before recharge\" (it repeated the line above the chart) there is now \"Overnight drain\": the average %/h between midnight and 7 am in the chosen period, handy to spot hidden drain while the phone sits idle. With less than 30 minutes of battery use at night in the period it shows n.d. Phone: tapping the \"Sensors\" row opens the full list of every sensor in the phone, with name and vendor. Usage: below \"Since last charge\" two new cards, \"Recent discharges\" and \"Recent charges\", with the last 5 sessions of each kind (start, duration, level from → to) from about 48 hours of history, so there can be fewer than 5. Other themes and the widget are unchanged."}),
            new Entry(45, "3.2.2",
                    new String[]{
                            "Dispositivi collegati: le cuffie elencate da Android come due voci con percentuali diverse (per esempio «Galaxy Buds4 Pro» e il nome che hai scelto) ora compaiono una volta sola, con il nome scelto da te e la percentuale più bassa. Gli altri temi e il widget non cambiano."},
                    new String[]{
                            "Connected devices: earbuds that Android lists as two entries with different percentages (for example \"Galaxy Buds4 Pro\" and the name you chose) now appear once, with your name and the lower percentage. Other themes and the widget are unchanged."}),
            new Entry(44, "3.2.1",
                    new String[]{
                            "Dispositivi collegati: se Android elenca le stesse cuffie due volte (stesso tipo e stessa percentuale) ora compaiono una volta sola, con il nome scelto da te e non quello di fabbrica «Galaxy …». La batteria separata di sinistro e destro non è leggibile da un'app normale. Gli altri temi e il widget non cambiano."},
                    new String[]{
                            "Connected devices: if Android lists the same earbuds twice (same type and same percentage) they now appear once, with the name you chose rather than the factory \"Galaxy ...\" name. Separate left and right earbud levels can't be read by a normal app. Other themes and the widget are unchanged."}),
            new Entry(42, "3.1.4",
                    new String[]{
                            "Controllo aggiornamenti più affidabile: attesa più lunga (10 secondi) e una seconda prova se la rete cade per un attimo. Se il controllo manuale fallisce, accanto all'errore compare il motivo breve (per esempio il codice di risposta di GitHub), così si capisce cosa è andato storto.",
                            "Corretto un difetto: passando dal Dieselpunk a un altro tema restava il bordo dorato a tutto schermo."},
                    new String[]{
                            "More reliable update check: a longer wait (10 seconds) and a second try if the network drops for a moment. If the manual check fails, a short reason now appears next to the error (for example GitHub's response code), so you can tell what went wrong.",
                            "Fixed a bug: switching from Dieselpunk to another theme left the full-screen golden border."}),
            new Entry(41, "3.1.3",
                    new String[]{
                            "Il riquadro del pannello rapido ora mostra solo la temperatura della batteria (per esempio 28,4 °C); toccandolo si apre l'app."},
                    new String[]{
                            "The Quick Settings tile now shows only the battery temperature (for example 28.4 °C); tap it to open the app."}),
            new Entry(40, "3.1.2",
                    new String[]{
                            "Dieselpunk meno «disegnato»: l'anello d'ottone e di rame, la struttura a gradini, i tubi, le flange, i rivetti e le gemme hanno ora smussi e rilievo veri con luce da in alto a sinistra, grana del metallo e patina. Cornici della schermata e delle card e ornamenti del titolo sono fasce d'ottone e rame in rilievo.",
                            "Più ingranaggi: ora sono 6, in due catene di tre ai lati del manometro, con i denti incastrati e rotazione lenta in versi opposti. Gli altri temi e il widget non cambiano."},
                    new String[]{
                            "Dieselpunk looks less \"drawn\": the brass and copper bezel, the stepped structure, pipes, flanges, rivets and gems now have real bevels and relief lit from the top left, with metal grain and patina. The screen and card frames and the title ornaments are raised brass and copper bands.",
                            "More gears: there are now 6, in two chains of three on the sides of the gauge, with meshing teeth and slow rotation in opposite directions. Other themes and the widget are unchanged."}),
            new Entry(39, "3.1.1",
                    new String[]{
                            "Dieselpunk: il vapore dipende dalla temperatura della batteria. Sotto 18 °C niente; 18-25 °C un piccolo sbuffo ogni 30 s; 25-35 °C ogni 15 s; 35-38 °C ogni 5 s; da 38 °C vapore continuo leggero dai tubi.",
                            "Da 40 °C il vapore è più evidente, il vetro del manometro si crepa e la lancetta trema molto di più, come sotto pressione. Le fasce si fondono piano, senza scatti, e percentuale e numeri restano sempre leggibili. Gli altri temi e il widget non cambiano."},
                    new String[]{
                            "Dieselpunk: the steam now follows the battery temperature. Below 18 °C none; 18-25 °C a small puff every 30 s; 25-35 °C every 15 s; 35-38 °C every 5 s; from 38 °C a light continuous steam from the pipes.",
                            "From 40 °C the steam is more obvious, the gauge glass cracks and the needle trembles much more, as if under pressure. The bands blend smoothly, with no jumps, and the percentage and numbers stay readable. Other themes and the widget are unchanged."}),
            new Entry(38, "3.1.0",
                    new String[]{
                            "Nuova card «Bypass una volta» nella scheda Limite: carica al 100% solo per questa ricarica, senza cambiare il limite. Il limite torna da solo quando scolleghi il caricatore o arrivi al 100%, oppure subito se annulli.",
                            "La card «Sostieni il progetto» ora sta in fondo alla scheda Dettagli.",
                            "Tema Dieselpunk rifatto in stile Art Déco anni '30: ottone e rame opachi e invecchiati, placche di metallo con cornici a gradini e rivetti, manometro in una struttura a gradini con tubi e ingranaggi integrati. Gli altri temi e il widget non cambiano."},
                    new String[]{
                            "New \"One-time bypass\" card in the Limit tab: charge to 100% just for this charge, without changing your limit. The limit comes back by itself when you unplug the charger or reach 100%, or right away if you cancel.",
                            "The \"Support the project\" card is now at the bottom of the Details tab.",
                            "The Dieselpunk theme is redone in 1930s Art Deco style: aged matte brass and copper, metal plates with stepped frames and rivets, and a gauge set in a stepped structure with integrated pipes and gears. Other themes and the widget are unchanged."}),
            new Entry(37, "3.0.0",
                    new String[]{
                            "Tema Dieselpunk rifatto: il manometro ora sembra metallo vero, in rilievo, con cornice d'ottone e rame, rivetti, viti e luci e ombre coerenti.",
                            "Ingranaggi di ottone e rame ai lati che girano piano (più veloci mentre carichi), tubi con valvole e sfiati di vapore a sbuffi: ogni tanto da fermo, più spesso in carica, di più con potenza e temperatura alte, e uno sfiato più forte quando la batteria è carica al 100%.",
                            "La lancetta ha un po' di inerzia e un tremolio appena visibile. Le animazioni sono leggere e si fermano quando l'app è in secondo piano. Gli altri temi e il widget non cambiano."},
                    new String[]{
                            "Dieselpunk theme redone: the gauge now looks like real raised metal, with a brass and copper bezel, rivets, screws and consistent lights and shadows.",
                            "Brass and copper gears on the sides turn slowly (faster while charging), with pipes, valves and steam vents that puff: now and then at rest, more often while charging, more with high power and temperature, and a stronger vent when the battery is fully charged at 100%.",
                            "The needle has a little inertia and a barely visible tremble. The animations are light and stop when the app is in the background. Other themes and the widget are unchanged."}),
            new Entry(36, "2.9.0",
                    new String[]{
                            "Nuovo riquadro per il pannello rapido: percentuale, stato di carica e temperatura. Toccalo per aprire Voltly.",
                            "Avviso di carica: una notifica quando, in ricarica, la batteria raggiunge la soglia che scegli (50–100%, a passi di 5). Una sola volta per ricarica, con suono e vibrazione a scelta, anche con l'app chiusa. Lo accendi in Dettagli > Notifiche.",
                            "Notifica per gli aggiornamenti: Voltly controlla in secondo piano circa ogni ora e ti avvisa una sola volta per ogni nuova versione. Toccala per aprire la finestra dell'aggiornamento. Funziona con il controllo automatico e si spegne da Dettagli.",
                            "Da Android 13 serve il permesso per le notifiche: lo trovi in Dettagli > Notifiche."},
                    new String[]{
                            "New Quick Settings tile: percentage, charging state and temperature. Tap it to open Voltly.",
                            "Charge alert: a notification when, while charging, the battery reaches the threshold you choose (50–100%, in steps of 5). Once per charge, with sound and vibration as you like, even with the app closed. Turn it on in Details > Notifications.",
                            "Update notification: Voltly checks in the background about every hour and alerts you once for each new version. Tap it to open the update window. It works with the automatic check and can be turned off in Details.",
                            "From Android 13 notifications need permission: you can find it in Details > Notifications."}),
            new Entry(35, "2.8.12",
                    new String[]{
                            "Tolto il pulsante TikTok dalla card «Sostieni il progetto»: restano PayPal e Ko-fi."},
                    new String[]{
                            "Removed the TikTok button from the \"Support the project\" card: PayPal and Ko-fi remain."}),
            new Entry(34, "2.8.11",
                    new String[]{
                            "Nuovo tema Dieselpunk (Dettagli → Aspetto): ottone, rame e verde petrolio in stile art déco anni '30, con la batteria su un manometro analogico dalla lancetta animata. Solo nell'app: il widget non cambia."},
                    new String[]{
                            "New Dieselpunk theme (Details → Appearance): 1930s Art Deco brass, copper and deep teal, with the battery on an analog gauge with an animated needle. App only: the widget is unchanged."}),
            new Entry(33, "2.8.10",
                    new String[]{
                            "Corretto il download degli aggiornamenti dall'app dopo il cambio di nome del repository su GitHub (Voltly)."},
                    new String[]{
                            "Fixed in-app update downloads after the GitHub repository was renamed (Voltly)."}),
            new Entry(32, "2.8.9",
                    new String[]{
                            "Tutti gli slider danno ora un lieve feedback aptico a ogni valore, più marcato a 0%, 50% e 100%."},
                    new String[]{
                            "All sliders now give a light haptic tick on every value, a bit stronger at 0%, 50% and 100%."}),
            new Entry(31, "2.8.8",
                    new String[]{
                            "Widget: con l'opacità dello sfondo a 0% testi e icone diventano bianchi, in tema chiaro e scuro."},
                    new String[]{
                            "Widget: with the background opacity at 0%, text and icons turn white, in both light and dark themes."}),
            new Entry(30, "2.8.7",
                    new String[]{
                            "Nella scheda Limite, la card «Sostieni il progetto» ha ora due pulsanti: PayPal e Ko-fi."},
                    new String[]{
                            "In the Limit tab, the \"Support the project\" card now has two buttons: PayPal and Ko-fi."}),
            new Entry(29, "2.8.6",
                    new String[]{
                            "Voltly è il nuovo nome dell'app.",
                            "Nuovo tema Giornale: carta avorio e inchiostro nero di giorno, carta nera e inchiostro crema di notte. Segue automaticamente il tema del dispositivo.",
                            "Controllo aggiornamenti più frequente, ogni ora.",
                            "Ora puoi scaricare e installare gli aggiornamenti direttamente dall'app, senza passare da GitHub.",
                            "Se rimandi un aggiornamento o le novità, troverai un promemoria in alto nell'app.",
                            "Al primo avvio dopo un aggiornamento vedrai una finestra con le novità."},
                    new String[]{
                            "Voltly is the app's new name.",
                            "New Newspaper theme: ivory paper with black ink by day, black paper with cream ink by night. It automatically follows your device theme.",
                            "More frequent update checks, every hour.",
                            "You can now download and install updates directly in the app, without going to GitHub.",
                            "If you postpone an update or the what's new notes, a reminder will stay at the top of the app.",
                            "After an update, a what's new window will appear on first launch."}),
            new Entry(28, "2.8.5",
                    new String[]{
                            "Nuovo tema Dinamico (Material You): in Dettagli, sotto Aspetto, scegli Dinamico per usare i colori dello sfondo con Android 12 o successivo. Segue il chiaro o lo scuro del telefono; con versioni più vecchie di Android torna al tema chiaro o scuro di sistema.",
                            "La schermata Stato non mostra più «Nessuno (a batteria)»: quando il telefono non è in carica dice solo «In scarica»."},
                    new String[]{
                            "New Dynamic theme (Material You): in Details, under Appearance, choose Dynamic to use your wallpaper colors on Android 12 or later. It follows the light or dark mode of the phone, and on older Android versions it falls back to the system light or dark theme.",
                            "The Status screen no longer shows \"None (on battery)\": when the phone is not charging it just says \"Discharging\"."}),
    };

    private WhatsNew() {
    }

    /** Il blocco di una versione, o null se per quel versionCode non ci sono novità. */
    static Entry find(int code) {
        for (Entry e : ENTRIES) if (e.code == code) return e;
        return null;
    }

    /** Le novità non ancora lette: versioni dopo "read" e fino a quella installata, dalla più recente alla più vecchia. */
    static List<Entry> pending(long read, int current) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : ENTRIES) if (e.code > read && e.code <= current) out.add(e);
        out.sort((a, b) -> Integer.compare(b.code, a.code));
        return out;
    }

    /**
     * Prima installazione (e non aggiornamento): data della prima installazione e dell'ultimo aggiornamento coincidono.
     * Un minuto di tolleranza per le differenze di arrotondamento tra i due orari.
     */
    static boolean isFresh(long firstInstall, long lastUpdate) {
        return lastUpdate - firstInstall < 60_000L;
    }
}

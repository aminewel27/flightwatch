# FlightWatch

App Android (Kotlin + Jetpack Compose) ispirata a Flighty: traccia voli per numero,
mostra stato in tempo reale, posizione in volo su mappa, notifiche sui cambi di stato
e storico/statistiche dei viaggi passati. Non è una copia del codice di Flighty —
è un'implementazione indipendente con funzionalità equivalenti.

## Funzionalità

- **Stato volo in tempo reale** — ricerca per numero IATA (es. `AZ1234`), mostra
  stato, orari, terminal, gate, ritardo (via [AviationStack](https://aviationstack.com)).
- **Mappa live** — posizione dell'aereo durante il volo (via
  [OpenSky Network](https://opensky-network.org), gratuito, nessuna chiave richiesta).
- **Notifiche** — un controllo in background ogni 15 minuti (WorkManager) confronta
  lo stato e notifica cambi di stato, gate o ritardo.
- **Storico e statistiche** — voli atterrati/cancellati vengono archiviati in locale
  (Room), con conteggio voli, ore volate stimate, compagnie e aeroporti visitati.

## Prima di compilare: serve una chiave API gratuita

I dati di stato volo arrivano da AviationStack. Il piano gratuito basta per uso personale:

1. Registrati su https://aviationstack.com/signup/free (gratuito, nessuna carta richiesta).
2. Copia la tua `access_key`.
3. Nella cartella del progetto, copia `local.properties.example` in `local.properties`
   e incolla la chiave:

   ```
   sdk.dir=/percorso/del/tuo/Android/sdk
   AVIATIONSTACK_API_KEY=la_tua_chiave_qui
   ```

   `local.properties` è già nel `.gitignore`: la tua chiave non finisce mai su GitHub.

La mappa live (OpenSky) non richiede nessuna chiave.

## Come compilare e installare

1. Apri la cartella del progetto in **Android Studio** (versione recente, Hedgehog o successiva).
2. Al primo avvio, se richiesto, lascia che Android Studio generi il Gradle wrapper
   (comparirà un banner "Gradle wrapper is not found" — clicca per crearlo) e sincronizza il progetto.
3. Collega il telefono Android via USB con il **debug USB attivo** (Impostazioni → Opzioni sviluppatore),
   oppure usa un emulatore.
4. Premi ▶️ *Run* in Android Studio: l'app viene compilata e installata direttamente sul telefono.

In alternativa, per generare un APK da installare manualmente:
`Build → Build Bundle(s) / APK(s) → Build APK(s)`, poi trasferisci il file `.apk` generato
(in `app/build/outputs/apk/debug/`) sul telefono e installalo (va abilitata
"Installa da sorgenti sconosciute" la prima volta).

## Limiti noti (è un MVP, non Flighty completo)

- Il piano gratuito AviationStack ha un limite di richieste mensili (100/mese): sufficiente
  per tracciare pochi voli propri, non per un uso intensivo.
- Le notifiche sono controlli locali ogni 15 minuti (minimo consentito da WorkManager),
  non push istantanee lato server.
- La posizione live funziona solo mentre il volo risulta "active" e l'aereo è visibile
  su OpenSky (copertura buona in Europa/Nord America, più debole altrove).
- Nessun supporto Wear OS/widget per ora.

## Struttura del progetto

```
app/src/main/java/com/flightwatch/app/
├── data/
│   ├── remote/   # Retrofit: AviationStack + OpenSky
│   ├── local/    # Room: FlightEntity, Dao, Database
│   └── repo/     # FlightRepository (unisce remoto + locale)
├── work/         # WorkManager + notifiche locali
└── ui/
    ├── screens/  # Home, AddFlight, FlightDetail, History
    └── theme/
```

# -*- coding: utf-8 -*-
from reportlab.lib.pagesizes import A4
from reportlab.lib.units import cm
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.colors import HexColor
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, ListFlowable, ListItem, HRFlowable
)

OUT = "/home/claude/flightwatch/Installare_FlightWatch_sul_telefono.pdf"

styles = getSampleStyleSheet()
blue = HexColor("#1565C0")
grey = HexColor("#555555")

title_style = ParagraphStyle("TitleCustom", parent=styles["Title"], textColor=blue, fontSize=20, spaceAfter=6)
subtitle_style = ParagraphStyle("Subtitle", parent=styles["Normal"], fontSize=11, textColor=grey, spaceAfter=14)
h1 = ParagraphStyle("H1", parent=styles["Heading1"], textColor=blue, fontSize=15, spaceBefore=18, spaceAfter=8)
h2 = ParagraphStyle("H2", parent=styles["Heading2"], textColor=HexColor("#0D47A1"), fontSize=12, spaceBefore=10, spaceAfter=4)
body = ParagraphStyle("BodyCustom", parent=styles["Normal"], fontSize=10.5, leading=15, spaceAfter=5)
note_style = ParagraphStyle(
    "Note", parent=styles["Normal"], fontSize=9.5, leading=13.5,
    textColor=HexColor("#8a6d00"), backColor=HexColor("#FFF8E1"),
    borderPadding=8, spaceBefore=8, spaceAfter=10
)
code_style = ParagraphStyle(
    "Code", parent=styles["Normal"], fontName="Courier", fontSize=9.5,
    backColor=HexColor("#F1F1F1"), borderPadding=6, leading=13, spaceAfter=8
)

doc = SimpleDocTemplate(
    OUT, pagesize=A4,
    leftMargin=2.2 * cm, rightMargin=2.2 * cm, topMargin=2 * cm, bottomMargin=2 * cm
)

story = []

story.append(Paragraph("Installare FlightWatch sul tuo telefono Android", title_style))
story.append(Paragraph(
    "FlightWatch non è un'app pubblicata sul Play Store: è un progetto che hai sul tuo "
    "repository GitHub (<b>aminewel27/flightwatch</b>) e che va compilato tu stesso. "
    "Questa guida copre il percorso più semplice, passo per passo.", subtitle_style
))

story.append(Paragraph("Cosa ti serve prima di iniziare", h1))
story.append(ListFlowable([
    ListItem(Paragraph("Un <b>PC</b> (Windows, Mac o Linux) — non si può compilare direttamente dal telefono.", body)),
    ListItem(Paragraph("Il tuo <b>telefono Android</b> e un cavo USB.", body)),
    ListItem(Paragraph("Una connessione internet sul PC.", body)),
    ListItem(Paragraph("15–20 minuti la prima volta (i download sono la parte più lenta).", body)),
], bulletType="bullet", leftIndent=18))

# ---- PARTE 1 ----
story.append(Paragraph("Parte 1 — Installa Android Studio", h1))
story.append(Paragraph(
    "È il programma gratuito di Google per creare e compilare app Android. Lo userai anche "
    "solo per questa volta, come un \"compilatore\".", body
))
story.append(ListFlowable([
    ListItem(Paragraph("Vai su <b>developer.android.com/studio</b>", body)),
    ListItem(Paragraph("Scarica la versione per il tuo sistema operativo e installala (Avanti, Avanti... come un programma qualsiasi).", body)),
    ListItem(Paragraph("Al primo avvio, lascia che scarichi i componenti consigliati (\"Standard setup\") — ci vogliono alcuni minuti.", body)),
], bulletType="1", leftIndent=18))

# ---- PARTE 2 ----
story.append(Paragraph("Parte 2 — Scarica il progetto FlightWatch", h1))
story.append(ListFlowable([
    ListItem(Paragraph("Apri Android Studio, nella schermata iniziale scegli <b>\"Get from VCS\"</b> "
                       "(oppure, se è già aperto un altro progetto, <b>File → New → Project from Version Control</b>).", body)),
    ListItem(Paragraph("Nel campo URL incolla:", body)),
], bulletType="1", leftIndent=18, start=1))
story.append(Paragraph("https://github.com/aminewel27/flightwatch", code_style))
story.append(ListFlowable([
    ListItem(Paragraph("Scegli dove salvarlo sul PC e clicca <b>Clone</b>.", body)),
    ListItem(Paragraph("Appena si apre, se compare un banner giallo in alto <b>\"Gradle wrapper is not found\"</b>, "
                       "clicca il link per crearlo automaticamente, poi lascia che il progetto si sincronizzi "
                       "(barra di caricamento in basso — qualche minuto).", body)),
], bulletType="1", leftIndent=18, start=3))

story.append(Paragraph(
    "Se Android Studio chiede di aggiornare qualche componente (Gradle, Kotlin, SDK), accetta sempre.",
    note_style
))

# ---- PARTE 3 ----
story.append(Paragraph("Parte 3 — Chiave gratuita per i dati dei voli", h1))
story.append(Paragraph(
    "L'app usa un servizio esterno (AviationStack) per sapere stato, ritardi e gate dei voli. "
    "Serve una chiave personale gratuita.", body
))
story.append(ListFlowable([
    ListItem(Paragraph("Vai su <b>aviationstack.com/signup/free</b> e registrati (gratis, nessuna carta richiesta).", body)),
    ListItem(Paragraph("Dopo la registrazione, copia la tua <b>Access Key</b> dalla dashboard.", body)),
    ListItem(Paragraph("Torna in Android Studio, apri il pannello file a sinistra, trova il file "
                       "<b>local.properties.example</b> nella cartella principale del progetto.", body)),
    ListItem(Paragraph("Fai una copia di quel file e rinominala in <b>local.properties</b> (senza \".example\").", body)),
    ListItem(Paragraph("Apri <b>local.properties</b> e sostituisci <i>your_real_key_here</i> con la tua chiave vera. "
                       "Lascia invariata la riga <i>sdk.dir</i>.", body)),
], bulletType="1", leftIndent=18))

story.append(Paragraph(
    "Questo file resta solo sul tuo PC (è escluso da GitHub): la tua chiave non viene mai caricata online.",
    note_style
))

# ---- PARTE 4 ----
story.append(Paragraph("Parte 4 — Prepara il telefono", h1))
story.append(ListFlowable([
    ListItem(Paragraph("Sul telefono: <b>Impostazioni → Info telefono</b>, tocca 7 volte su "
                       "<b>\"Numero build\"</b> finché non appare \"Sei ora uno sviluppatore\".", body)),
    ListItem(Paragraph("Torna indietro: compare una nuova voce <b>\"Opzioni sviluppatore\"</b> "
                       "(a volte dentro \"Impostazioni avanzate\" o \"Sistema\").", body)),
    ListItem(Paragraph("Entraci e attiva <b>\"Debug USB\"</b> (USB debugging).", body)),
    ListItem(Paragraph("Collega il telefono al PC con il cavo USB.", body)),
    ListItem(Paragraph("Sul telefono comparirà un messaggio <b>\"Consentire debug USB?\"</b> → conferma e metti "
                       "la spunta su \"Consenti sempre da questo computer\".", body)),
], bulletType="1", leftIndent=18))

# ---- PARTE 5 ----
story.append(Paragraph("Parte 5 — Installa l'app", h1))
story.append(ListFlowable([
    ListItem(Paragraph("In alto in Android Studio, vicino al pulsante ▶️ verde, trovi un menu a tendina: "
                       "assicurati sia selezionato <b>\"app\"</b>.", body)),
    ListItem(Paragraph("Vicino, un altro menu mostra i dispositivi disponibili: scegli il nome del tuo telefono "
                       "(se non compare, scollega e ricollega il cavo, o riprova il punto precedente).", body)),
    ListItem(Paragraph("Clicca il pulsante ▶️ verde <b>Run</b>.", body)),
    ListItem(Paragraph("La prima volta la compilazione può richiedere qualche minuto. Al termine, "
                       "l'app si apre da sola sul telefono ed è già installata: la ritrovi anche "
                       "nel cassetto delle app come <b>FlightWatch</b>.", body)),
], bulletType="1", leftIndent=18))

story.append(Paragraph(
    "Da questo momento l'app resta installata sul telefono anche se scolleghi il cavo — "
    "dovrai ricollegarti al PC solo se vuoi aggiornarla con una nuova versione del codice.",
    note_style
))

# ---- Alternativa ----
story.append(HRFlowable(width="100%", color=HexColor("#CCCCCC"), spaceBefore=12, spaceAfter=12))
story.append(Paragraph("Alternativa: generare un file APK da installare manualmente", h1))
story.append(Paragraph(
    "Utile se vuoi installare l'app senza tenere il telefono sempre collegato, o per condividerla.", body
))
story.append(ListFlowable([
    ListItem(Paragraph("In Android Studio: menu <b>Build → Build Bundle(s) / APK(s) → Build APK(s)</b>.", body)),
    ListItem(Paragraph("Al termine, clicca sulla notifica \"locate\" per aprire la cartella, oppure cerca il file in: "
                       "<b>app/build/outputs/apk/debug/app-debug.apk</b>", body)),
    ListItem(Paragraph("Copia quel file <b>.apk</b> sul telefono (via cavo USB, email a te stesso, Google Drive, ecc.).", body)),
    ListItem(Paragraph("Sul telefono, apri il file .apk dal gestore file: se richiesto, concedi il permesso "
                       "\"Installa app sconosciute\" per l'app che stai usando per aprirlo.", body)),
    ListItem(Paragraph("Conferma l'installazione.", body)),
], bulletType="1", leftIndent=18))

# ---- Problemi comuni ----
story.append(Paragraph("Problemi comuni", h1))
story.append(ListFlowable([
    ListItem(Paragraph("<b>Il telefono non compare nell'elenco dispositivi</b> — controlla di aver attivato "
                       "il Debug USB e di aver confermato il popup sul telefono; prova un altro cavo o porta USB.", body)),
    ListItem(Paragraph("<b>Errore sulla chiave API / nessun volo trovato</b> — verifica di aver incollato "
                       "correttamente la chiave in local.properties e di non aver superato il limite gratuito "
                       "di 100 richieste al mese.", body)),
    ListItem(Paragraph("<b>\"Installa app sconosciute\" bloccato</b> — vai su Impostazioni → App → "
                       "accesso speciale → Installa app sconosciute, e abilitalo per l'app che hai usato "
                       "per aprire il file (es. Gmail, Drive, Gestione file).", body)),
], bulletType="bullet", leftIndent=18))

doc.build(story)
print("PDF creato:", OUT)

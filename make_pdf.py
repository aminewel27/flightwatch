# -*- coding: utf-8 -*-
from reportlab.lib.pagesizes import A4
from reportlab.lib.units import cm
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.colors import HexColor
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, ListFlowable, ListItem
)

OUT = "/home/claude/flightwatch/Creare_repo_GitHub_FlightWatch.pdf"

styles = getSampleStyleSheet()
blue = HexColor("#1565C0")

title_style = ParagraphStyle(
    "TitleCustom", parent=styles["Title"], textColor=blue, fontSize=20, spaceAfter=6
)
subtitle_style = ParagraphStyle(
    "Subtitle", parent=styles["Normal"], fontSize=11, textColor=HexColor("#555555"), spaceAfter=18
)
h2 = ParagraphStyle(
    "H2", parent=styles["Heading2"], textColor=blue, spaceBefore=16, spaceAfter=8
)
body = ParagraphStyle(
    "BodyCustom", parent=styles["Normal"], fontSize=11, leading=16, spaceAfter=6
)
note_style = ParagraphStyle(
    "Note", parent=styles["Normal"], fontSize=10, leading=14,
    textColor=HexColor("#8a6d00"), backColor=HexColor("#FFF8E1"),
    borderPadding=8, spaceBefore=10, spaceAfter=10
)

doc = SimpleDocTemplate(
    OUT, pagesize=A4,
    leftMargin=2.2 * cm, rightMargin=2.2 * cm, topMargin=2 * cm, bottomMargin=2 * cm
)

story = []

story.append(Paragraph("Creare la repository GitHub per FlightWatch", title_style))
story.append(Paragraph(
    "Serve un solo repository vuoto: una volta creato, Claude collega la sessione "
    "e carica tutto il codice già pronto.", subtitle_style
))

steps = [
    ("1. Apri la pagina di creazione", [
        "Vai su <b>github.com/new</b> (se non hai effettuato l'accesso, GitHub te lo chiederà prima)."
    ]),
    ("2. Scegli il nome", [
        "Nel campo <b>Repository name</b> scrivi: <b>flightwatch</b> "
        "(puoi usare un altro nome, basta poi comunicarlo)."
    ]),
    ("3. Visibilità", [
        "Scegli <b>Public</b> o <b>Private</b>, come preferisci — entrambe vanno bene."
    ]),
    ("4. Lascia la repository vuota", [
        "<b>Non selezionare</b> nessuna di queste opzioni, anche se sembrano comode:",
    ]),
]

for heading, lines in steps:
    story.append(Paragraph(heading, h2))
    for line in lines:
        story.append(Paragraph(line, body))

story.append(ListFlowable(
    [
        ListItem(Paragraph("Add a README file", body)),
        ListItem(Paragraph(".gitignore (template: Nessuno / None)", body)),
        ListItem(Paragraph("Choose a license", body)),
    ],
    bulletType="bullet", start="circle", leftIndent=18
))

story.append(Paragraph(
    "Perché: se GitHub crea già dei file, il primo caricamento del codice va in conflitto. "
    "Una repository vuota evita il problema.", note_style
))

story.append(Paragraph("5. Crea la repository", h2))
story.append(Paragraph(
    "Clicca il pulsante verde <b>Create repository</b> in fondo alla pagina.", body
))

story.append(Paragraph("6. Comunica il nome", h2))
story.append(Paragraph(
    "Torna nella chat con Claude e scrivi il nome scelto (es. \"fatto, si chiama flightwatch\"). "
    "Da qui in poi se ne occupa Claude: collegamento alla repository e caricamento del codice.",
    body
))

doc.build(story)
print("PDF creato:", OUT)

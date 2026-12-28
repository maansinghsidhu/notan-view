# NotanView Datenschutzerklärung

**Datum des Inkrafttretens:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**Anschrift:** 89 Queens Head Road, Birmingham, Vereinigtes Königreich

## 1. Offline-Betrieb & minimale Berechtigungen
NotanView ist so konzipiert, dass es zu 100 % offline ohne Werbung und ohne Werbe-Tracker von Drittanbietern funktioniert.
- **Kamera (`android.permission.CAMERA`):** Wird ausschliesslich auf dem Gerät verwendet, um Echtzeit-Luminanz-Tonwertkarten darzustellen und lokale Feldstudien zu erfassen. Rohe Kamerabilder werden niemals ohne Ihre ausdrückliche Aktion hochgeladen.
- **Lokaler Speicher:** Erfasste Studien, Pigmentpalettenkarten und Einstellungen werden lokal auf Ihrem Gerät über Room und DataStore gespeichert.

## 2. Optionale Cloud-Synchronisierung & KI-Kritik (Pro)
- **Optionale Google-Anmeldung:** Eine Anmeldung ist niemals erforderlich. Wenn Sie die Skizzenbuch-Synchronisierung in den Einstellungen aktivieren, speichern Firebase Authentication (`notan-view-35949`) und Cloud Firestore (`notan-view`) nur Ihre eigenen Studienmetadaten und Pigmentnotizen unter Ihrem privaten Benutzerdokument.
- **KI-Tonwertkritik (Gemini 2.5 Flash über Firebase AI Logic):** Wenn Sie explizit auf *Tonwertmassen analysieren (KI)* tippen, werden nur die ausgewählte Studienminiaturansicht und die Tonwertverteilungsmetriken zur Generierung der Kritik gesendet.
- **Google Play Billing:** In-App-Käufe und Abonnements werden ausschliesslich über Google Play Billing abgewickelt.

## 3. Datenlöschung & Kontakt
Sie können einzelne Studien und Pigmentkarten direkt in der App löschen, sich jederzeit abmelden oder sich unter `support@northfieldsoftware.co.uk` an uns wenden, um die Löschung von Cloud-Einträgen anzufordern.

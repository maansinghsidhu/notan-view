# Informativa sulla Privacy di NotanView

**Data di entrata in vigore:** 28 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**Indirizzo:** 89 Queens Head Road, Birmingham, Regno Unito

## 1. Offline-First e Permessi Minimi
NotanView è progettato per funzionare al 100% offline senza pubblicità e senza tracker pubblicitari di terze parti.
- **Fotocamera (`android.permission.CAMERA`):** Utilizzata rigorosamente sul dispositivo per restituire mappe di valori di luminanza in tempo reale e catturare studi sul campo locali. I fotogrammi grezzi della fotocamera non vengono mai caricati senza la tua esplicita azione.
- **Memoria Locale:** Studi catturati, schede della tavolozza dei pigmenti e preferenze vengono memorizzati localmente sul tuo dispositivo tramite Room e DataStore.

## 2. Sincronizzazione Cloud Opzionale e Critica IA (Pro)
- **Accesso Google Opzionale:** L'accesso non è mai obbligatorio. Se scegli di abilitare la Sincronizzazione del Taccuino Cloud nelle Impostazioni, l'Autenticazione Firebase (`notan-view-35949`) e Cloud Firestore (`notan-view`) memorizzano solo i metadati dei tuoi studi e le note sui pigmenti nel tuo documento utente privato.
- **Critica Valori IA (Gemini 2.5 Flash tramite Firebase AI Logic):** Quando tocchi esplicitamente *Analizza Masse di Valore (IA)*, vengono inviati per la generazione della critica solo la miniatura dello studio selezionato e le metriche di distribuzione dei valori.
- **Fatturazione Google Play:** Gli acquisti in-app e gli abbonamenti sono elaborati esclusivamente da Google Play Billing.

## 3. Cancellazione dei Dati e Contatti
Puoi eliminare singoli studi e schede di pigmenti direttamente nell'app, disconnetterti in qualsiasi momento o contattare `support@northfieldsoftware.co.uk` per richiedere la cancellazione dei record cloud.

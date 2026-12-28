# BeadCheck: Configurazione Saldatura &amp; Critic (`com.northfield.beadcheck`)

**BeadCheck** è un'applicazione Android commerciale offline-first per il calcolo dei parametri di saldatura, visualizzatore interattivo del profilo del cordone e critic IA dei difetti di saldatura, sviluppata in Kotlin e Jetpack Compose.

## Funzionalità Principali

- **Matrice Parametri a Doppio Asse (Gratuta, 100% Offline):** Configura parametri MIG (GMAW), TIG (GTAW), Elettrodo (SMAW 6010/6011/6013/7018) e Filo Animato (FCAW) su Acciaio al Carbonio, Inox e Alluminio da `24 ga` (`0.6 mm`) a `1/2"` (`12.7 mm`).
- **Canvas Sezione Trasversale Interattivo:** Regola il trim di tensione, velocità filo/amperaggio e velocità di avanzamento per visualizzare altezza corona, penetrazione alla radice, zona termicamente alterata (ZTA), undercut e rischio spruzzi in tempo reale.
- **Guida Offline Cause dei Difetti:** Passaggi passo-passo per correggere porosità, undercut, mancata fusione, sfondamento, inclusioni di tungsteno e spruzzi.
- **Modalità Guanti &amp; Widget Glance:** Pulsanti ingranditi `56dp+` per guanti da officina, letture telemetriche monospace e widget Glance per la schermata iniziale.
- **BeadCheck Pro (Play Billing v8):**
  - Critica foto cordone multimodale Gemini 2.5 Flash con regolazione +/- volt, IPM e CFH con un tocco.
  - Schede Procedura di Saldatura (WPS) PDF stampabili.
  - Profili flotta saldatrici multipli illimitati e cronologia audit.
  - Google Sign-In opzionale e backup multitenant su Cloud Firestore.

## Supporto &amp; Note Legali

- **Sviluppatore:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
- **Informativa sulla Privacy:** [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md)

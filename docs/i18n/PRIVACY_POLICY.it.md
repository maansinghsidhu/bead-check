# Informativa sulla Privacy — BeadCheck

**Data di Entrata in Vigore:** 28 Dicembre 2026  
**Sviluppatore:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contatto:** maanindersinghsidhu@gmail.com

## 1. Architettura Offline-First

La matrice dei parametri di saldatura, il visualizzatore interattivo del profilo del cordone, la guida ai difetti e la memorizzazione locale delle ricette di BeadCheck operano al 100% offline sul vostro dispositivo senza richiedere un account o una connessione Internet.

## 2. Accesso a Fotocamera e Galleria

- L'autorizzazione `android.permission.CAMERA` e la selezione di foto dalla galleria vengono utilizzate esclusivamente quando si sceglie di catturare o selezionare la foto di un cordone di saldatura per la critica IA Pro.
- Quando si utilizza la critica live con Gemini 2.5 Flash (Pro), la foto selezionata e i parametri di saldatura attivi vengono inviati in modo sicuro a Firebase AI Logic esclusivamente per generare il risultato diagnostico e non vengono venduti o utilizzati per scopi pubblicitari.

## 3. Account Opzionale e Sincronizzazione Cloud

- L'accesso con Google (tramite Android Credential Manager e Firebase Authentication) è strettamente facoltativo.
- Se si effettua l'accesso e si abilita la sincronizzazione della flotta, i profili delle saldatrici, le ricette e gli audit dei cordoni vengono memorizzati nel percorso utente isolato all'interno di Cloud Firestore (`fleet-04-maani` / `bead-check`) esclusivamente per il backup multidispositivo.

## 4. Abbonamenti e Pagamenti

Gli acquisti in-app (`beadcheck_pro_monthly`, `beadcheck_pro_yearly`, `beadcheck_pro_lifetime`) sono elaborati da Google Play Billing. Northfield Software LTD non raccoglie né memorizza numeri di carte di pagamento.

## 5. Cancellazione dei Dati e Richieste

È possibile disconnettersi o eliminare le ricette e le macchine salvate all'interno dell'app in qualsiasi momento, oppure inviare un'e-mail a `maanindersinghsidhu@gmail.com` per richiedere la cancellazione dei record sincronizzati nel cloud.

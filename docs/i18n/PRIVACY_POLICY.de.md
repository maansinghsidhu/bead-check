# Datenschutzerklärung — BeadCheck

**Gültig ab:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontakt:** maanindersinghsidhu@gmail.com

## 1. Offline-First Architektur

BeadChecks Kern-Schweißparameter-Matrix, der interaktive Querschnitts-Visualisierer, der Fehlerleitfaden und die lokale Rezeptspeicherung arbeiten zu 100% offline auf Ihrem Gerät, ohne ein Konto oder eine Internetverbindung zu erfordern.

## 2. Kamera- und Fotozugriff

- `android.permission.CAMERA` und Galerie-Fotoauswahl werden ausschließlich dann verwendet, wenn Sie sich dafür entscheiden, ein Schweißnahtfoto für die KI-Nahtprüfung aufzunehmen oder auszuwählen.
- Bei der Nutzung der Live-Diagnose von Gemini 2.5 Flash (Pro) werden das ausgewählte Nahtfoto und die aktiven Schweißparameter sicher an Firebase AI Logic übermittelt, um Ihr Diagnoseergebnis zu generieren; sie werden weder verkauft noch für Werbezwecke verwendet.

## 3. Optionales Konto &amp; Cloud-Synchronisierung

- Die Anmeldung mit Google (über Android Credential Manager und Firebase Authentication) ist streng optional.
- Wenn Sie sich anmelden und die Fuhrparksynchronisierung aktivieren, werden Ihre Schweißgeräteprofile, Schweißrezepte und Prüfprotokolle in Ihrem isolierten Benutzerbereich in Cloud Firestore (`fleet-04-maani` / `bead-check`) ausschließlich für geräteübergreifende Backups gespeichert.

## 4. Abonnements und Zahlungen

In-App-Käufe (`beadcheck_pro_monthly`, `beadcheck_pro_yearly`, `beadcheck_pro_lifetime`) werden über Google Play Billing abgewickelt. Northfield Software LTD sammelt oder speichert keine Zahlungskartennummern.

## 5. Datenlöschung &amp; Anfragen

Sie können sich jederzeit abmelden oder gespeicherte Rezepte und Maschinen in der App löschen oder eine E-Mail an `maanindersinghsidhu@gmail.com` senden, um die Löschung von Cloud-synchronisierten Datensätzen anzufordern.

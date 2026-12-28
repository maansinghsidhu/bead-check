# Privacy Policy — BeadCheck

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact:** maanindersinghsidhu@gmail.com

## 1. Offline-First Architecture

BeadCheck's core welding parameter matrix, interactive bead-profile cross-section visualizer, defect guide, and local recipe storage operate 100% offline on your device without requiring an account or internet connection.

## 2. Camera & Photo Access

- `android.permission.CAMERA` and gallery photo selection are used solely when you choose to capture or select a weld-bead photo for Pro AI Bead Critique.
- When using live Gemini 2.5 Flash critique (Pro), the selected weld photo and active welding parameters are sent securely to Firebase AI Logic solely to generate your diagnostic result and are not sold or used for advertising.

## 3. Optional Account & Cloud Sync

- Signing in with Google (via Android Credential Manager and Firebase Authentication) is strictly optional.
- If you sign in and enable Fleet Sync, your welder machine profiles, weld recipes, and bead audits are stored in your isolated user path inside Cloud Firestore (`fleet-04-maani` / `bead-check`) solely for multi-device backup.

## 4. Subscriptions & Payments

In-app purchases (`beadcheck_pro_monthly`, `beadcheck_pro_yearly`, `beadcheck_pro_lifetime`) are processed by Google Play Billing. Northfield Software LTD does not collect or store payment card numbers.

## 5. Data Deletion & Requests

You may sign out or delete saved recipes and machines inside the app at any time, or email `maanindersinghsidhu@gmail.com` to request deletion of cloud-synced records.

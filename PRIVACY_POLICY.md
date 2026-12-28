# NotanView Privacy Policy

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**Address:** 89 Queens Head Road, Birmingham, UK

## 1. Offline-First & Minimal Permissions
NotanView is designed to work 100% offline with zero advertisements and zero third-party ad trackers.
- **Camera (`android.permission.CAMERA`):** Used strictly on-device to render real-time luminance value maps and capture local field studies. Raw camera frames are never uploaded without your explicit action.
- **Local Storage:** Captured studies, pigment palette cards, and preferences are stored locally on your device using Room and DataStore.

## 2. Optional Cloud Sync & AI Critique (Pro)
- **Optional Google Sign-In:** Sign-in is never required. If you choose to enable Cloud Sketchbook Sync in Settings, Firebase Authentication (`notan-view-35949`) and Cloud Firestore (`notan-view`) store only your own study metadata and pigment notes under your private user document.
- **AI Value Critique (Gemini 2.5 Flash via Firebase AI Logic):** When you explicitly tap *Analyze Value Masses (AI)*, only the selected study thumbnail and value distribution metrics are sent for critique generation.
- **Play Billing:** In-app purchases and subscriptions are processed exclusively by Google Play Billing.

## 3. Data Deletion & Contact
You may delete individual studies and pigment cards directly in the app, sign out at any time, or contact `support@northfieldsoftware.co.uk` to request cloud record deletion.

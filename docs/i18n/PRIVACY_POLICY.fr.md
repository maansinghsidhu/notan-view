# Politique de Confidentialité de NotanView

**Date d'entrée en vigueur :** 28 décembre 2026  
**Développeur :** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni

## 1. Fonctionnement hors ligne et autorisations minimales
NotanView est conçu pour fonctionner 100 % hors ligne, sans publicité ni traqueurs publicitaires tiers.
- **Caméra (`android.permission.CAMERA`) :** Utilisée strictement sur l'appareil pour afficher des cartes de valeurs de luminance en temps réel et capturer des études de terrain locales. Les images brutes de la caméra ne sont jamais téléchargées sans votre action explicite.
- **Stockage local :** Les études capturées, les cartes de palette de pigments et les préférences sont stockées localement sur votre appareil à l'aide de Room et DataStore.

## 2. Synchronisation cloud et critique par IA optionnelles (Pro)
- **Connexion Google optionnelle :** La connexion n'est jamais obligatoire. Si vous activez la synchronisation du carnet dans les paramètres, Firebase Authentication (`notan-view-35949`) et Cloud Firestore (`notan-view`) stockent uniquement les métadonnées de vos propres études et notes de pigments sous votre document utilisateur privé.
- **Critique de valeurs par IA (Gemini 2.5 Flash via Firebase AI Logic) :** Lorsque vous appuyez explicitement sur *Analyser les masses de valeurs (IA)*, seule la vignette de l'étude sélectionnée et les métriques de distribution des valeurs sont envoyées pour générer la critique.
- **Facturation Google Play :** Les achats intégrés et les abonnements sont traités exclusivement par Google Play Billing.

## 3. Suppression des données et contact
Vous pouvez supprimer des études individuelles et des cartes de pigments directement dans l'application, vous déconnecter à tout moment ou contacter `support@northfieldsoftware.co.uk` pour demander la suppression des enregistrements cloud.

# NutriScan — Nutrition Intelligente

Application Android de nutrition intelligente développée en Kotlin avec Jetpack Compose, suivant une Clean Architecture stricte inspirée du projet de référence Crypto.

## 🚀 Fonctionnalités principales
- **Scan de code-barres** (CameraX + ML Kit) et fiches produits Open Food Facts.
- **Reconnaissance de plat par IA** (Google Gemini API Vision).
- **Health Score (0-100)**, Nutri-Score, groupe NOVA et alertes allergènes.
- **Journal alimentaire quotidien** avec suivi des calories et macronutriments (protéines, glucides, lipides).
- **Mode Offline-first** (Cache mémoire + Room SQLite comme source unique de vérité).

## 🛠️ Stack technique
- **UI** : Jetpack Compose + Material 3
- **Architecture** : Clean Architecture + MVVM (module unique `app`)
- **Injection de dépendances** : Dagger Hilt
- **Réseau** : Retrofit + OkHttp + Gson
- **Base locale** : Room (SQLite) + in-memory cache
- **Asynchrone** : Coroutines + Kotlin Flow
- **Vision / Scanner** : CameraX + ML Kit Barcode Scanning
- **Navigation** : Jetpack Navigation Compose

## 📦 Organisation des packages
```
com.example.nutriscan
├── common/
├── di/
├── data/
│   ├── data_sources/ (remote & local)
│   └── repositories/
├── domain/
│   ├── models/
│   └── use_cases/
└── ui/
```

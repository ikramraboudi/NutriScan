# 🥑 NutriScan — Application Android de Nutrition Intelligente & Offline-First

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.20-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg?logo=android&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Clean Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-brightgreen.svg)](https://developer.android.com/topic/architecture)
[![Hilt](https://img.shields.io/badge/DI-Dagger%20Hilt%202.51.1-orange.svg)](https://dagger.dev/hilt/)
[![Room](https://img.shields.io/badge/Database-Room%202.6.1%20Offline--First-blue.svg)](https://developer.android.com/training/data-storage/room)
[![Tests](https://img.shields.io/badge/Tests-JUnit%20%2B%20MockK%20%2B%20Turbine-success.svg)](https://github.com/ikramraboudi/NutriScan)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**NutriScan** est une application mobile Android moderne, performante et axée sur la vie privée, conçue pour vous aider à mieux manger et à suivre votre alimentation au quotidien. Alliant la puissance de **CameraX** et **ML Kit** pour le scan de codes-barres en temps réel, l'intelligence artificielle générative de **Google Gemini Vision** pour la reconnaissance de plats photographiés, et l'immense base de données ouverte **Open Food Facts**, NutriScan analyse vos aliments en une fraction de seconde, même sans connexion internet.

L'application respecte rigoureusement les principes de la **Clean Architecture** et du patron **MVVM**, avec une séparation stricte des responsabilités en couches (`ui → domain → data`), une injection de dépendances complète avec **Dagger Hilt**, et une stratégie **Offline-First** s'appuyant sur un cache mémoire LRU et **Room SQLite** comme source unique de vérité.

---

## 📱 Aperçu des Écrans & Parcours Utilisateur

```
┌──────────────────────────────────────────────────────────────────────────┐
│                             NUTRISCAN APP                                │
├──────────────┬────────────────────────┬───────────────────┬──────────────┤
│   🏠 ACCUEIL │      🔍 SCAN & IA      │   📈 STATISTIQUES │   👤 PROFIL  │
├──────────────┴────────────────────────┴───────────────────┴──────────────┤
│                                                                          │
│  [🏠 Dashboard Quotidien]                                                │
│  ├── Anneau calorique interactif (Consommé vs Objectif)                  │
│  ├── Barres de macronutriments (Glucides, Protéines, Lipides)            │
│  ├── Badge de série quotidienne (Streak 7 jours)                         │
│  └── Répartition par repas (Petit-déjeuner, Déjeuner, Dîner, Collation)   │
│                                                                          │
│  [🔍 Module Scan & Reconnaissance]                                       │
│  ├── Scan Code-Barres CameraX + ML Kit (Overlay dynamique, torche)       │
│  ├── Reconnaissance de repas IA Gemini Vision (Caméra / Galerie)         │
│  ├── Recherche textuelle manuelle avec filtres par catégories            │
│  └── Fiche Produit Détaillée :                                           │
│      ├── Health Score algorithmique (0 - 100) avec jauge animée          │
│      ├── Nutri-Score officiel (A à E) & Classification NOVA (1 à 4)     │
│      ├── Détection instantanée d'allergènes enregistrés                  │
│      ├── Tableau des valeurs nutritionnelles pour 100g / portion         │
│      ├── Carrousel d'alternatives plus saines                            │
│      └── Ajout en un clic au journal alimentaire                         │
│                                                                          │
│  [📈 Suivi & Progression]                                                │
│  ├── Histogramme hebdomadaire des calories (7 derniers jours)            │
│  ├── Comparatif par rapport à l'objectif calorique paramétré             │
│  ├── Moyenne quotidienne et total des calories de la semaine             │
│  └── Historique chronologique complet avec suppression rapide            │
│                                                                          │
│  [👤 Profil Biométrique & Objectifs]                                     │
│  ├── Fiche biométrique (Âge, Sexe, Poids, Taille, Calcul d'IMC)          │
│  ├── Calculateur métabolique scientifique (Mifflin-St Jeor)              │
│  ├── Gestionnaire multi-sélection des intolérances et allergènes         │
│  └── Personnalisation fine des calories et ratios de macros              │
│                                                                          │
│  [📴 Résilience Hors Ligne]                                              │
│  └── Bandeau supérieur animé en cas de déconnexion réseau                │
│                                                                          │
└──────────────────────────────────────────────────────────────────────────┘
```

---

## ✨ Fonctionnalités Clés

### 1. 🔍 Scan de Codes-Barres Ultra-Rapide (CameraX & ML Kit)
- Analyse instantanée de flux vidéo à 30 fps grâce à `ML Kit Barcode Scanning`.
- Découpe d'analyse optimisée via `ScannerOverlay` et contrôle de la lampe torche.
- Résolution immédiate auprès de l'API **Open Food Facts** (v0) avec mise en cache local automatique.

### 2. 🤖 Reconnaissance de Plats par IA (Google Gemini Vision)
- Prise de vue directe ou sélection depuis la galerie photo.
- Analyse multimodale par l'API Gemini : détection des aliments présents, estimation des portions en grammes, calcul prédictif des calories et des macronutriments (protéines, glucides, lipides).
- Écran d'ajustement interactif permettant à l'utilisateur d'éditer les grammages et d'ajouter le repas analysé au journal.

### 3. 🛡️ Algorithme HealthScore (0 - 100) & Alertes Allergènes
- Calcul pondéré transparent du score santé :
  - **Nutri-Score** (poids 45%) : A (+40 pts) à E (-30 pts).
  - **Degré de transformation NOVA** (poids 25%) : 1 (non transformé, +20 pts) à 4 (ultra-transformé, -25 pts).
  - **Densité en sucres rapides et graisses saturées** (poids 20%).
  - **Richesse en fibres et protéines** (poids 10%).
- Système d'alerte en cas de présence d'un ingrédient correspondant aux allergies configurées par l'utilisateur (Gluten, Lactose, Arachides, Fruits à coque, Soja, Œufs, Poissons...).
- Recommandation intelligente d'alternatives plus saines dans la même catégorie d'aliments.

### 4. 📓 Journal Alimentaire Complet (Food Diary)
- Suivi précis par type de repas : *Petit-déjeuner*, *Déjeuner*, *Dîner*, *Collation*.
- Calcul dynamique en temps réel de la progression calorique et des ratios de macronutriments.
- Ajout manuel simplifié de repas libres ou enregistrement direct depuis les fiches scannées.
- Calculateur de série active (*streak*) récompensant la régularité sur 7 jours consécutifs.

### 5. 📉 Statistiques & Bilan Nutritionnel Hebdomadaire
- Graphique interactif en barres des 7 derniers jours avec mise en valeur de l'objectif calorique quotidien.
- Métriques consolidées : moyenne quotidienne, total hebdomadaire, jours de dépassement vs conformité.
- Liste historique complète consultable par date avec suppression unitaire réactive.

### 6. ⚙️ Profil Personnalisé & Formule de Mifflin-St Jeor
- Renseignement des données anthropométriques : sexe biologique, âge, poids, taille, niveau d'activité physique.
- Détermination automatique de l'Indice de Masse Corporelle (**IMC**) et de sa catégorie de santé OMS.
- Estimation métabolique basée sur la formule scientifique de **Mifflin-St Jeor** avec ajustement automatique selon l'objectif choisi (perte de poids, maintien, prise de masse).

### 7. 📴 Stratégie Offline-First
- Fonctionnement 100% autonome lorsque le réseau est coupé :
  - Les produits scannés sont mis en cache en mémoire (LRU 100 éléments) et persistés dans **Room SQLite**.
  - Si le réseau échoue ou est indisponible, NutriScan consulte la base locale et affiche la fiche produit avec un indicateur d'information locale.
  - Bandeau d'information supérieur animé (`OfflineBanner`) connecté à `NetworkConnectivityObserver` via `ConnectivityManager.NetworkCallback`.

---

## 🏛️ Architecture & Conception Logicielle

NutriScan applique les principes de la **Clean Architecture** recommandés par Google et reproduit l'organisation modulaire du projet de référence :

```
app/src/main/java/com/example/nutriscan/
├── common/                               # Utilitaires transversaux, Resource<T>, State, NetworkObserver
│   ├── Constants.kt
│   ├── NetworkConnectivityObserver.kt
│   └── Resource.kt
├── di/                                   # Modules d'injection de dépendances Dagger Hilt
│   ├── AppModule.kt                      # Retrofit APIs, OkHttpClient, Repositories
│   └── DatabaseModule.kt                 # Room LocalDB, DAOs, Cache mémoire
├── data/                                 # Couche Données (Implémentations & Data Sources)
│   ├── data_sources/
│   │   ├── local/                        # Room Database, Entités, DAOs, TypeConverters, MemoryCache
│   │   │   ├── Converters.kt
│   │   │   ├── NutriScanLocalDB.kt
│   │   │   ├── ProductMemoryCache.kt
│   │   │   ├── dao/                      # DailySummaryDao, MealEntryDao, NutritionGoalDao, ProductDao
│   │   │   └── entities/                 # ProductEntity, MealEntryEntity, NutritionGoalEntity
│   │   └── remote/                       # APIs Retrofit, Services & DTOs
│   │       ├── OpenFoodFactsApi.kt
│   │       ├── FoodRecognitionApi.kt
│   │       └── dto/                      # OpenFoodFactsResponse, FoodRecognitionResponse
│   └── repositories/                     # Implémentation concrète des contrats de repository
│       ├── ProductRepositoryImpl.kt
│       ├── MealRepositoryImpl.kt
│       ├── GoalRepositoryImpl.kt
│       ├── FoodAnalysisRepositoryImpl.kt
│       └── models/                       # Modèles de données de transfert & Mappers Room/DTO
├── domain/                               # Couche Métier pure (Aucune dépendance Android / Framework)
│   ├── models/                           # Entités du domaine métier
│   │   ├── Product.kt                    (Nutriments, NutriScore, HealthScore)
│   │   ├── MealEntry.kt                  (MealType, DailySummary)
│   │   ├── NutritionGoal.kt              (Objectifs caloriques & macros)
│   │   ├── DetectedFood.kt               (Résultats vision IA)
│   │   └── Mappers.kt                    (Conversions bidirectionnelles Data ↔ Domain)
│   └── use_cases/                        # Cas d'utilisation métier (Single Responsibility)
│       ├── CalculateHealthScoreUseCase.kt
│       ├── GetProductByBarcodeUseCase.kt
│       ├── SearchProductsUseCase.kt
│       ├── AnalyzeMealPhotoUseCase.kt
│       ├── GetAlternativesUseCase.kt
│       ├── GetScanHistoryUseCase.kt
│       ├── GetDailySummaryUseCase.kt
│       ├── AddMealEntryUseCase.kt
│       ├── DeleteMealEntryUseCase.kt
│       ├── GetWeeklyStatsUseCase.kt
│       ├── GetHistoryUseCase.kt
│       ├── GetNutritionGoalUseCase.kt
│       ├── SaveNutritionGoalUseCase.kt
│       ├── SuggestNutritionGoalUseCase.kt
│       └── GetRecommendationsUseCase.kt
└── ui/                                   # Couche Présentation (Jetpack Compose + ViewModels)
    ├── components/                       # Composants UI réutilisables (Jauges, Graphiques, Cartes)
    ├── navigation/                       # Navigation graph, BottomBar, Routes
    ├── scan/                             # Écrans Scanner, Fiche Produit, Recherche, IA Repas
    ├── home/                             # Écran Tableau de Bord (Home Dashboard)
    ├── diary/                            # Écran Journal Alimentaire & Ajout Manuel
    ├── progress/                         # Écrans Statistiques & Historique
    ├── profile/                          # Écrans Profil, Objectifs & Allergènes
    └── theme/                            # Design System (Palette verte, Typographie, Formes)
```

### Règle de dépendance stricte
```
[ UI (Jetpack Compose / ViewModels) ]
                │
                ▼
      [ DOMAIN (Use Cases / Models) ]  ◄── Strictement indépendant de tout framework
                ▲
                │
   [ DATA (Repositories / Room / Retrofit) ]
```

---

## 🛠️ Stack Technique & Bibliothèques

| Domaine | Technologie / Bibliothèque | Rôle & Usage |
| :--- | :--- | :--- |
| **Langage** | [Kotlin 2.0.20](https://kotlinlang.org/) | Langage moderne officiel Android, null-safety, coroutines |
| **UI Toolkit** | [Jetpack Compose 1.7.5](https://developer.android.com/jetpack/compose) | Interface utilisateur 100% déclarative et réactive |
| **Design System** | [Material 3](https://m3.material.io/) | Composants graphiques conformes aux standards Material Design 3 |
| **Architecture** | Clean Architecture + MVVM | Séparation claire des responsabilités, testabilité maximale |
| **Injection (DI)** | [Dagger Hilt 2.51.1](https://dagger.dev/hilt/) | Injection de dépendances modulaire et scoped |
| **Base Locale** | [Room 2.6.1](https://developer.android.com/training/data-storage/room) | Base de données SQLite locale, persistance offline-first, migrations |
| **Réseau** | [Retrofit 2.11.0](https://square.github.io/retrofit/) + [OkHttp 4.12.0](https://square.github.io/okhttp/) | Communication REST avec Open Food Facts et l'API Gemini |
| **Sérialisation** | [Gson 2.10.1](https://github.com/google/gson) | Parsing JSON haute performance pour les DTOs distants |
| **Caméra & Scan** | [CameraX 1.4.0](https://developer.android.com/training/camerax) + [ML Kit Barcode](https://developers.google.com/ml-kit/vision/barcode-scanning) | Capture vidéo matérielle et détection instantanée de codes EAN-13 |
| **Chargement d'images** | [Coil 2.7.0](https://coil-kt.github.io/coil/) | Chargement d'images asynchrone avec mise en cache mémoire/disque |
| **Asynchronisme** | Coroutines & Kotlin Flow | Flux réactifs temps réel de la base de données vers l'UI |
| **Tests Unitaires** | [JUnit 4](https://junit.org/junit4/), [MockK 1.13.12](https://mockk.io/), [Turbine 1.1.0](https://github.com/cashapp/turbine) | Tests isolés des use cases et des flux de données réactifs |

---

## 🎨 Design System : Palette & Typographie

NutriScan arbore une palette de couleurs saine et énergisante, pensée pour l'expérience nutritionnelle :

- **Couleurs Principales** :
  - `PrimaryGreen` (`#2E7D32`) : Vert émeraude profond pour l'identité et les actions majeures.
  - `AccentLime` (`#7CB342`) : Vert lime vif pour les sélections, indicateurs et streaks.
  - `DarkGreen` (`#1B5E20`) : Vert dense pour les en-têtes et le contraste textuel.
  - `LightGreenBackground` (`#F1F8E9`) : Fond doux et reposant pour les cartes et conteneurs.
- **Nutri-Score Officiel** :
  - Score A : `#038141` (Vert foncé)
  - Score B : `#85BB2F` (Vert clair)
  - Score C : `#FECB02` (Jaune d'or)
  - Score D : `#EE8100` (Orange)
  - Score E : `#E63E11` (Rouge vif)
- **Indicateurs de Sécurité & Statut** :
  - `AlertRed` (`#D32F2F`) : Alertes allergènes et dépassements caloriques critiques.
  - `WarningAmber` (`#FFA000`) : Mode hors ligne et avertissements d'apport élevé.

---

## 🧪 Tests Unitaires

Le projet inclut une suite de tests unitaires rigoureux validant la logique métier pure dans le dossier `app/src/test/java/` :

```bash
./gradlew testDebugUnitTest
```

### Principaux cas de tests couverts :
1. **`MappersTest`** : Validité des transformations bidirectionnelles entre DTOs, Entités Room et modèles du Domaine (`Product`, `MealEntry`, `NutritionGoal`, `DetectedFood`).
2. **`CalculateHealthScoreUseCaseTest`** : Exactitude algorithmique du score santé (0-100) en fonction du Nutri-Score, du groupe NOVA, des graisses saturées, du sucre et des fibres.
3. **`SuggestNutritionGoalUseCaseTest`** : Précision du calcul métabolique Mifflin-St Jeor pour différents profils (homme, femme, sédentaire, athlète, perte ou prise de poids).
4. **`GetProductByBarcodeUseCaseTest`** : Résolution réseau, gestion du cache hors ligne et propagation contrôlée des erreurs réseau (`Resource.Error`).
5. **`GetDailySummaryUseCaseTest`** : Agrégation des calories et macronutriments consommés sur une journée par rapport aux objectifs fixés.

---

## 🚀 Installation & Exécution

### 1. Prérequis
- **Android Studio** : Ladybug (2024.2.1+) ou version ultérieure.
- **JDK** : Java 17 ou Java 21 (configuré dans votre environnement ou via Gradle wrapper).
- **Android SDK** : `minSdk = 26` (Android 8.0 Oreo), `targetSdk = 34` (Android 14).

### 2. Cloner le Projet
```bash
git clone https://github.com/ikramraboudi/NutriScan.git
cd NutriScan
```

### 3. Configurer les Clés d'API (Optionnel pour l'IA Gemini)
Créez ou éditez le fichier `local.properties` à la racine du projet pour renseigner votre clé d'API Gemini (si vous souhaitez activer la reconnaissance d'images en ligne réelle) :
```properties
sdk.dir=C\:\\Users\\VotreNom\\AppData\\Local\\Android\\Sdk
GEMINI_API_KEY=votre_cle_api_gemini_ici
```

### 4. Compiler et Lancer l'Application
```bash
# Compiler le binaire APK de debug
./gradlew assembleDebug

# Lancer la suite de tests unitaires
./gradlew testDebugUnitTest

# Installer directement sur un appareil ou émulateur connecté
./gradlew installDebug
```

---

## 📄 Licence

Ce projet est distribué sous la licence libre **MIT**. Consultez le fichier `LICENSE` pour plus d'informations.

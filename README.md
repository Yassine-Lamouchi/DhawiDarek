# ⚡ DhawiDarek — ضوّي دارك

**Estimez combien de temps votre réserve d'énergie va tenir pendant une coupure de courant.**

> 📚 Projet académique — **LSI3 2.1** — Année universitaire **2026/2027**
> 👥 Réalisé par **Yassine Lamouchi** et **Mohamed Khabou**

---

## 📑 Sommaire

1. [Présentation du projet](#-1-présentation-du-projet)
2. [Fonctionnalités](#-2-fonctionnalités)
3. [Modèle de calcul](#-3-modèle-de-calcul)
4. [Architecture technique](#-4-architecture-technique)
5. [Installation](#-5-installation)
6. [Utilisation](#-6-utilisation)
7. [Structure du projet](#-7-structure-du-projet)
8. [Limites de l'outil](#-8-limites-de-loutil)
9. [Choix technologiques](#-9-choix-technologiques)

---

## 🎯 1. Présentation du projet

### Le problème

En Tunisie, les coupures de courant sont fréquentes et peuvent survenir **plusieurs fois par jour**.
Les foyers investissent dans des solutions de secours — batteries, onduleurs, powerbanks, groupes
électrogènes, panneaux solaires — sans vraiment savoir **combien de temps** cette réserve va tenir.

### La solution

**DhawiDarek** (de l'arabe *ذوي دارك*, « les gens de ta maison ») répond à une question simple :

> *« Si le courant coupe maintenant, combien de temps mes appareils essentiels vont-ils fonctionner ? »*

L'application permet de :

1. **Lister ses appareils** avec leur puissance et leur usage quotidien ;
2. **Décrire ses sources d'énergie** avec leur capacité réelle et leur rendement ;
3. **Définir un scénario de coupures** (nombre, durée, jours à simuler) ;
4. **Obtenir une estimation d'autonomie** et une projection jour par jour de la réserve restante.

### Pourquoi c'est utile

| Question du foyer | Réponse apportée par DhawiDarek |
|---|---|
| Ma batterie tiendra-t-elle la nuit ? | Autonomie théorique en heures |
| Combien de jours puis-je tenir avec 2 coupures/jour ? | Nombre de jours couverts par la réserve |
| Que se passe-t-il si j'ajoute un panneau solaire ? | Recharge quotidienne intégrée à la simulation |
| Quel appareil dois-je débrancher en priorité ? | Appareils « critiques » + diagnostic du premier appareil menacé |

---

## ✨ 2. Fonctionnalités

### Gestion des appareils
- Ajout / modification / suppression d'appareils (nom, puissance en W, quantité, heures d'usage par jour)
- **8 icônes** prédéfinies : lampe, TV, réfrigérateur, ventilateur, box internet, téléphone, ordinateur portable, autre
- Marquage **« critique »** : seuls ces appareils sont alimentés pendant une coupure
- Aperçu de la puissance totale en temps réel dans le formulaire

### Gestion des sources d'énergie
- **5 types** : batterie/onduleur, powerbank, groupe électrogène, panneau solaire, autre
- Formulaire **adaptatif** selon le type :
  - Batterie / powerbank → capacité (Wh) + rendement (%)
  - Groupe électrogène → puissance nominale (W) + carburant (L) + consommation horaire (L/h) + rendement
  - Panneau solaire → production quotidienne (Wh)
- Activation / désactivation d'une source sans la supprimer
- Calcul de l'**énergie réellement utilisable** après rendement

### Scénario de coupures
- Nombre de coupures par jour (1 à 8)
- Durée moyenne d'une coupure (0,5 h à 12 h, pas de 30 min)
- Nombre de jours à simuler (1 à 14)
- Aperçu immédiat : coupure totale / jour vs temps avec courant
- Barre de progression visuelle

### Résultats
- **Statut global** coloré : réserve suffisante (vert) / limite (ambre) / insuffisante (rouge)
- Indicateurs clés : autonomie théorique, énergie utilisable, besoin quotidien, jours couverts
- **Graphique natif** de l'évolution de la réserve jour par jour
- **Conseils personnalisés** générés par le moteur
- Rappel de la formule utilisée (transparence pédagogique)

### Expérience utilisateur
- 🌙 **Mode sombre par défaut** (jamais de noir pur), bascule vers le mode clair
- 🌍 **3 langues** : Français (défaut), English, العربية — avec **RTL complet** pour l'arabe
- 💾 **Sauvegarde locale SQLite** : les données survivent à la fermeture de l'application
- 📴 **100 % hors-ligne** : aucune connexion internet, aucun serveur
- ♿ Contrastes conformes, tailles de texte lisibles, zones tactiles ≥ 48 dp

---

## 🧮 3. Modèle de calcul

### Modèle « intermédiaire » retenu

Le projet utilise un modèle de complexité intermédiaire : il reste **simple à expliquer en soutenance**
tout en prenant en compte les **pertes réelles** des installations.

#### Formules

```
Énergie utilisable (Wh)  =  Σ [ capacitéᵢ × rendementᵢ ]

Autonomie (h)            =  Énergie utilisable ÷ Puissance appelée

Besoin quotidien (Wh)    =  Puissance des appareils critiques × heures de coupure par jour
```

#### Simulation multi-jours (cycles coupure / retour)

Pour chaque jour simulé :

```
réserve  ←  réserve − besoin_quotidien      (coupures : déstockage)
réserve  ←  réserve + recharge_quotidienne  (retour du courant : panneaux solaires)
```

La simulation s'arrête le jour où la réserve atteint zéro ; c'est ce nombre qui donne
les **« jours couverts »**.

#### Cas particulier : groupe électrogène

L'énergie équivalente d'un groupe est calculée à partir du **carburant** :

```
autonomie_groupe (h)  =  litres disponibles ÷ consommation horaire
énergie équivalente   =  autonomie_groupe × puissance nominale × rendement
```

#### Statut global

| Statut | Condition | Couleur |
|---|---|---|
| ✅ **Réserve suffisante** | La réserve couvre tous les jours simulés | Vert `#35C28F` |
| ⚠️ **Réserve limite** | La réserve couvre au moins le 1er jour mais pas tout le scénario | Ambre `#FFC24B` |
| ❌ **Réserve insuffisante** | La réserve ne couvre pas une journée complète | Rouge `#F26D6D` |

### Exemple concret

> **Foyer type** : réfrigérateur 300 W (critique), 2 lampes de 60 W (critiques), box 15 W (critique),
> ventilateur 90 W (non critique).
> **Source** : onduleur 1 200 Wh à 85 % de rendement.
> **Scénario** : 2 coupures de 2,5 h par jour, sur 7 jours.

```
Puissance critique pendant coupure = 300 + 120 + 15 = 435 W
Énergie utilisable                 = 1 200 × 0,85 = 1 020 Wh
Besoin quotidien                   = 435 × 5 h = 2 175 Wh
→ La réserve ne couvre PAS une journée complète (statut ❌)
```

En réduisant les appareils critiques ou en ajoutant un panneau solaire, le statut passe à ✅.

---

## 🏗 4. Architecture technique

### Vue d'ensemble en 4 couches

```
┌──────────────────────────────────────────────────────────────┐
│  1. VUE (UI)          Activities Java + XML Material 3       │
│     HomeActivity · DevicesActivity · SourcesActivity         │
│     ScenarioActivity · ResultsActivity · SettingsActivity    │
└───────────────────────────┬──────────────────────────────────┘
                            │ utilise
┌───────────────────────────▼──────────────────────────────────┐
│  2. MOTEUR             EnergyCalculator (pur, testable)      │
│     SimulationResult · FormatUtils                           │
└───────────────────────────┬──────────────────────────────────┘
                            │ calcule
┌───────────────────────────▼──────────────────────────────────┐
│  3. MODÈLE             Device · PowerSource · Scenario       │
│     SourceType (enum)                                        │
└───────────────────────────┬──────────────────────────────────┘
                            │ persisté par
┌───────────────────────────▼──────────────────────────────────┐
│  4. DONNÉES            SQLite (DatabaseHelper + DAOs)        │
│     DeviceDao · SourceDao · ScenarioDao · DbContract         │
└──────────────────────────────────────────────────────────────┘
```

### Détail des classes

| Classe | Couche | Rôle |
|---|---|---|
| `HomeActivity` | Vue | Accueil : résumé temps réel + navigation |
| `AppBarActivity` | Vue | Classe abstraite : barre d'outils commune |
| `DevicesActivity` | Vue | Liste + formulaire des appareils |
| `SourcesActivity` | Vue | Liste + formulaire adaptatif des sources |
| `ScenarioActivity` | Vue | Steppers du scénario de coupures |
| `ResultsActivity` | Vue | Résultats, graphique, conseils |
| `SettingsActivity` | Vue | Langue et thème |
| `ReserveChartView` | Vue | Courbe native de la réserve (Canvas) |
| `DeviceAdapter` / `SourceAdapter` | Vue | RecyclerView adapters |
| `EnergyCalculator` | Moteur | Calcul d'autonomie et simulation multi-jours |
| `SimulationResult` | Moteur | Objet de résultat immuable |
| `FormatUtils` | Utilitaire | Formatage localisé (W, Wh, durées) |
| `LocaleManager` | Utilitaire | Gestion FR / EN / AR + RTL |
| `ThemeManager` | Utilitaire | Thème sombre (défaut) / clair |
| `Device` | Modèle | Appareil électrique |
| `PowerSource` | Modèle | Source d'énergie de secours |
| `Scenario` | Modèle | Scénario de coupures |
| `DatabaseHelper` | Données | Création / versionnement SQLite |
| `DeviceDao` / `SourceDao` / `ScenarioDao` | Données | CRUD par entité |
| `DbContract` | Données | Constantes de schéma |

### Schéma de la base SQLite

```sql
CREATE TABLE devices (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    icon_key TEXT NOT NULL DEFAULT 'other',
    power_watts REAL NOT NULL DEFAULT 0,
    quantity INTEGER NOT NULL DEFAULT 1,
    hours_per_day INTEGER NOT NULL DEFAULT 1,
    critical INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE sources (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    type_key TEXT NOT NULL DEFAULT 'battery',
    capacity_wh REAL NOT NULL DEFAULT 0,
    efficiency_percent INTEGER NOT NULL DEFAULT 85,
    fuel_liters REAL NOT NULL DEFAULT 0,
    fuel_rate REAL NOT NULL DEFAULT 0,
    rated_watts REAL NOT NULL DEFAULT 0,
    solar_daily_wh REAL NOT NULL DEFAULT 0,
    enabled INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE scenario (
    pref_key TEXT PRIMARY KEY,
    pref_value TEXT NOT NULL
);
```

### Gestion du thème

| Fichier | Rôle |
|---|---|
| `values/colors.xml` | Palette claire (couleurs sémantiques) |
| `values-night/colors.xml` | Palette sombre (jamais de noir pur : `#12232E` / `#0C171F`) |
| `values/themes.xml` | `Theme.DhawiDarek` parent `Theme.Material3.Light.NoActionBar` |
| `values-night/themes.xml` | Même thème parent `Theme.Material3.Dark.NoActionBar` |

Le basculement passe par `AppCompatDelegate.setDefaultNightMode(...)` et persiste dans
`SharedPreferences` (`dhawidarek_settings`). **Le mode sombre est appliqué au premier lancement.**

### Gestion du multilingue et du RTL

| Fichier | Langue |
|---|---|
| `values/strings.xml` | Français — **langue par défaut** |
| `values-en/strings.xml` | Anglais |
| `values-ar/strings.xml` | Arabe |
| `res/xml/locales_config.xml` | Déclaration Android 13+ des locales supportées |

- Basculement : `AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))`
  (API officielle AndroidX, compatible API 24 → 34)
- **RTL** : `android:supportsRtl="true"` + attributs `start`/`end` partout + icônes `autoMirrored`
- Le français est **forcé au premier lancement** quel que soit la langue du téléphone

---

## 🚀 5. Installation

### Prérequis

| Outil | Version minimale |
|---|---|
| Android Studio | Hedgehog (2023.1.1) ou plus récent |
| JDK | 17 |
| Android SDK | API 34 (compile & target) |
| Appareil / émulateur | **Android 7.0 (API 24)** ou plus récent |

### Option A — Ouvrir le projet dans Android Studio (recommandé)

1. Décompresser `DhawiDarek.zip`.
2. Lancer Android Studio → **File → Open** → sélectionner le dossier `DhawiDarek`.
3. Attendre la synchronisation Gradle (téléchargement automatique de Gradle 8.7 et des dépendances).
4. Brancher un téléphone en USB (débogage activé) ou démarrer un émulateur.
5. Cliquer sur **Run ▶**.

> 💡 `local.properties` n'est pas fourni : Android Studio le crée automatiquement avec le chemin
> de votre SDK. Il est normal de ne pas le voir dans l'archive.

### Option B — Ligne de commande

```bash
cd DhawiDarek
./gradlew assembleDebug        # Linux / macOS
gradlew.bat assembleDebug      # Windows
```

L'APK est généré dans `app/build/outputs/apk/debug/app-debug.apk`.

### Option C — Installer directement l'APK fourni

1. Copier `DhawiDarek-1.0.0.apk` sur le téléphone (câble USB, Google Drive, email…).
2. Ouvrir le fichier depuis le gestionnaire de fichiers.
3. Autoriser « Installer des applications inconnues » si demandé.
4. Installer puis lancer **DhawiDarek**.

> ⚠️ L'APK fourni est signé avec la **clé de débogage** Android standard.
> Pour une publication sur le Play Store, il faudrait générer un keystore de release et re-signer.

---

## 📖 6. Utilisation

### Premier lancement — parcours recommandé

```
1. Accueil  →  [Mes appareils]    →  ajouter ses appareils (+ marquer les critiques)
2.             [Mes sources]      →  ajouter sa batterie / groupe / panneau
3.             [Scénario]         →  régler les coupures par jour et la durée
4.             [Résultats]        →  lire l'estimation, le graphique et les conseils
5.             [Réglages]         →  changer langue / thème si besoin
```

### Saisie d'un appareil

| Champ | Exemple | Remarques |
|---|---|---|
| Nom | Lampe du salon | Obligatoire |
| Puissance | 60 (W) | Obligatoire, > 0 |
| Quantité | 2 | Nombre d'appareils identiques |
| Heures / jour | 5 | Utilisation quotidienne estimée |
| Critique | ☑ | Alimenté pendant les coupures |
| Icône | 💡 | Choix parmi 8 |

### Saisie d'une source

| Type | Champs demandés |
|---|---|
| Batterie / onduleur | Capacité (Wh), Rendement (%) |
| Powerbank | Capacité (Wh), Rendement (%) |
| Groupe électrogène | Puissance nominale (W), Carburant (L), Consommation (L/h), Rendement |
| Panneau solaire | Production quotidienne (Wh) |

> 💡 **Astuce batterie** : une batterie 12 V de 100 Ah ≈ **1 200 Wh** (12 × 100).

### Lecture des résultats

| Indicateur | Signification |
|---|---|
| **Autonomie théorique** | Durée si *tous* les appareils consommaient en même temps, réserve pleine |
| **Énergie utilisable** | Capacité après application des rendements |
| **Besoin quotidien** | Énergie consommée par les appareils critiques pendant les coupures d'une journée |
| **Jours couverts** | Combien de jours la réserve tient dans le scénario simulé |
| **Graphique** | Réserve restante à la fin de chaque jour simulé |

---

## 📂 7. Structure du projet

```
DhawiDarek/
├── gradlew / gradlew.bat                     ← Wrapper Gradle (aucune installation requise)
├── gradle/wrapper/
│   ├── gradle-wrapper.jar
│   └── gradle-wrapper.properties             ← Gradle 8.7
├── build.gradle                              ← AGP 8.5.2
├── settings.gradle
├── gradle.properties                         ← AndroidX + réglages mémoire Gradle
├── local.properties.example                  ← Modèle de configuration SDK
└── app/
    ├── build.gradle                          ← minSdk 24 · targetSdk 34 · Java 17
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/tn/dhawidarek/app/
        │   ├── DhawiDarekApp.java             ← Application (thème + langue au démarrage)
        │   ├── ui/
        │   │   ├── AppBarActivity.java        ← barre d'outils commune (abstraite)
        │   │   ├── HomeActivity.java
        │   │   ├── DevicesActivity.java
        │   │   ├── SourcesActivity.java
        │   │   ├── ScenarioActivity.java
        │   │   ├── ResultsActivity.java
        │   │   ├── SettingsActivity.java
        │   │   ├── adapter/
        │   │   │   ├── DeviceAdapter.java
        │   │   │   └── SourceAdapter.java
        │   │   └── view/
        │   │       └── ReserveChartView.java  ← courbe Canvas native
        │   ├── engine/
        │   │   ├── EnergyCalculator.java      ← moteur de calcul
        │   │   └── SimulationResult.java
        │   ├── model/
        │   │   ├── Device.java
        │   │   ├── PowerSource.java
        │   │   ├── Scenario.java
        │   │   └── SourceType.java
        │   ├── data/
        │   │   ├── DbContract.java
        │   │   ├── DatabaseHelper.java
        │   │   ├── DeviceDao.java
        │   │   ├── SourceDao.java
        │   │   └── ScenarioDao.java
        │   └── util/
        │       ├── FormatUtils.java
        │       ├── IconResolver.java
        │       ├── LocaleManager.java
        │       └── ThemeManager.java
        └── res/
            ├── layout/                         ← 6 écrans + 2 dialogues + 4 items
            ├── drawable/                       ← 45 icônes vectorielles et fonds
            ├── mipmap-*/                       ← icône launcher (5 densités + adaptive)
            ├── values/                         ← français (défaut) + thème clair
            ├── values-en/                      ← anglais
            ├── values-ar/                      ← arabe (RTL)
            ├── values-night/                   ← thème sombre
            └── xml/locales_config.xml
```

---

## ⚠️ 8. Limites de l'outil

> ### ❗ À lire absolument
>
> **DhawiDarek ne prédit pas les coupures de courant.**
> **DhawiDarek ne garantit pas la sécurité d'une installation électrique.**

### Ce que l'application ne fait pas

| ❌ Non | Explication |
|---|---|
| Prédire les coupures | Aucune donnée réseau, aucune API STEG, aucun historique |
| Vérifier la compatibilité électrique | Ne contrôle pas tension, intensité, sections de câble, protections |
| Garantir la sécurité | Ne remplace pas un électricien qualifié |
| Mesurer la consommation réelle | La puissance saisie est une estimation déclarative |

### Ce que l'application suppose

- La puissance saisie pour chaque appareil est **représentative** de sa consommation moyenne
- Le rendement renseigné correspond à l'installation réelle
- La réserve est **pleine au début** de la simulation
- Les appareils non critiques ne consomment **que lorsque le courant est présent**
- La recharge solaire est **constante d'un jour à l'autre** (pas de météo)

### Précautions d'usage

- Les résultats sont des **ordres de grandeur**, pas des mesures
- La capacité réelle d'une batterie usagée est **inférieure** à sa capacité nominale
- La profondeur de décharge maximale n'est pas modélisée (une batterie au plomb
  ne doit généralement pas descendre sous 50 %)
- Les groupes électrogènes présentent des **risques** (monoxyde de carbone, électrocution) :
  respecter impérativement les consignes du constructeur

---

## 🛠 9. Choix technologiques

| Technologie | Version | Pourquoi ce choix |
|---|---|---|
| **Java** | 17 | Langage imposé par le brief et maîtrisé par l'équipe |
| **Android Studio** | Hedgehog+ | IDE officiel, requis par le cours |
| **Android SDK** | minSdk **24**, target/compile **34** | Couvre Android 7.0+ (~98 % des appareils) tout en permettant Material 3 |
| **Gradle** | 8.7 (wrapper inclus) | Version stable, reproductible sur toute machine |
| **Android Gradle Plugin** | 8.5.2 | Compatible JDK 17 / Gradle 8.7 |
| **Material 3** | 1.12.0 | Composants modernes (Switch, Chip, TextInputLayout, FAB étendu, ProgressIndicator) |
| **AndroidX AppCompat** | 1.7.0 | Compatibilité descendante + API de locales par application |
| **RecyclerView** | 1.3.2 | Listes performantes |
| **SQLite** (natif) | — | Persistance locale, aucune dépendance externe, aucun backend |
| **ViewBinding** | — | Accès typé aux vues, supprime les `findViewById` redondants |

### Contraintes respectées

| Contrainte du brief | Statut |
|---|---|
| Android Studio, **Java uniquement** (aucun Kotlin) | ✅ 100 % Java |
| **API 24 minimum** | ✅ `minSdk 24` |
| **FR (défaut) / EN / AR avec RTL** | ✅ 3 fichiers de chaînes complets + `supportsRtl` |
| **Mode sombre par défaut + bascule clair** | ✅ `values-night` + `ThemeManager` |
| **Aucune dépendance superflue / 100 % local** | ✅ 4 dépendances AndroidX/Material uniquement |
| **Aucun backend distant** | ✅ Zéro appel réseau |
| **Taille du projet ≤ 128 Mo** | ✅ ≈ 1 Mo (code + assets) |
| **Design cohérent avec le thème énergie** | ✅ Palette ambre/ardoise, 45 icônes vectorielles |
| **Limites clairement affichées** | ✅ Bandeau d'avertissement sur l'accueil et les résultats |

---

## 📦 9. Livrables fournis

| Livrable | Fichier | Contenu |
|---|---|---|
| **Application installable** | `DhawiDarek-1.0.0.apk` | APK signé (clé de débogage), 5,8 Mo, minSdk 24, targetSdk 34 |
| **Projet Android Studio** | `DhawiDarek_AndroidStudio.zip` | 133 fichiers, prêt à ouvrir (`File ▸ Open`) |
| **Présentation de soutenance** | `DhawiDarek_Presentation.pptx` | 18 slides 16:9, thème sombre, captures et UML |
| **Diagramme de cas d'utilisation** | `Diagramme_cas_utilisation.png` (+ `.svg`) | UML 2.0, 9 cas, 2 acteurs, relations `≪include≫` |
| **Diagramme de classes** | `Diagramme_classes.png` (+ `.svg`) | UML 2.0, 20 classes réparties en 4 couches |
| **Documentation** | `README.md` (ce fichier) | Installation, usage, formules, limites |

Les fichiers `docs/` du projet contiennent les versions haute résolution des diagrammes
ainsi qu'une copie de l'APK.

### Contenu du ZIP Android Studio

```
DhawiDarek/
├── app/src/main/java/tn/dhawidarek/app/   # 26 classes Java (model, engine, data, util, ui)
├── app/src/main/res/                      # 13 layouts, 45 drawables, 3 langues, thèmes clair/sombre
├── app/src/main/AndroidManifest.xml       # 6 activités déclarées
├── gradle/wrapper/                        # wrapper Gradle 8.7 complet (jar + scripts)
├── gradlew · gradlew.bat                  # scripts de build
├── README.md                              # documentation complète
├── docs/                                  # diagrammes UML + APK
└── local.properties.example               # modèle à copier en local.properties
```

> À l'ouverture, **`local.properties` est volontairement absent** (il contient le chemin
> du SDK propre à chaque machine). Android Studio le recrée automatiquement ; sinon,
> copier `local.properties.example` en `local.properties` et y mettre `sdk.dir=...`.

---

## 📄 Licence et usage académique

Projet réalisé dans le cadre du module de **Développement Mobile** — **LSI3 2.1**, 2026/2027.
Usage strictement pédagogique. Les icônes sont dessinées sur mesure (aucune ressource tierce),
les polices utilisées sont celles du système Android.

---

<div align="center">

**DhawiDarek** — *Votre énergie, maîtrisée* ⚡

Yassine Lamouchi · Mohamed Khabou — LSI3 2.1 — 2026/2027

</div>

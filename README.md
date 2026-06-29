# Multithreading Fractal Explorer

Application web full-stack pour explorer des fractales de Mandelbrot et de Julia avec différentes stratégies de génération et de parallélisation.

Le projet combine un frontend moderne en Next.js et un backend Kotlin/Ktor pour comparer l’impact de plusieurs approches de calcul multithreadé sur la génération d’images fractales.

## Vue d’ensemble

Ce projet a été conçu pour expérimenter et visualiser :

- la génération de fractales en temps réel,
- le zoom et le déplacement interactif dans l’image,
- plusieurs stratégies de découpage de travail : pixel, row, column et grid,
- l’utilisation de pools de threads personnalisés ou natifs,
- l’affichage de statistiques de performance,
- la génération progressive d’images pour améliorer l’expérience utilisateur.

## Fonctionnalités principales

- Interface interactive de navigation dans la fractale
- Zoom avec la molette ou les boutons de contrôle
- Déplacement par glisser-déposer
- Mode Julia avec paramètres réels et imaginaires
- Sélection du type de fractale : pixel, row, column, grid ou auto
- Historique de navigation précédent/suivant
- Téléchargement de l’image générée
- Statistiques de performance et benchmark des stratégies de calcul
- Préchargement de zones adjacentes pour une expérience plus fluide

## Stack technique

### Frontend

- Next.js 15
- React 19
- TypeScript
- Tailwind CSS
- Framer Motion

### Backend

- Kotlin
- Ktor
- Java AWT pour la génération d’images
- Threads et executors pour la parallélisation

## Architecture du projet

- Le frontend est responsable de l’interface utilisateur, du zoom, du pan, des contrôles et de l’affichage de l’image.
- Le backend reçoit les paramètres de génération, calcule la fractale et retourne l’image encodée en Base64 au format JPEG.
- Plusieurs générateurs sont disponibles pour comparer des stratégies de traitement différentes selon la charge de calcul.

## Prérequis

Avant de lancer le projet, assurez-vous d’avoir installé :

- Node.js 20 ou plus
- pnpm
- JDK 17 ou plus
- Gradle (le wrapper est fourni dans le dossier server)

## Installation

### 1. Cloner le dépôt

```bash
git clone <url-du-repo>
cd multithreading-fractal
```

### 2. Installer les dépendances du frontend

```bash
cd client
pnpm install
```

### 3. Construire le backend

```bash
cd ../server
./gradlew build
```

## Lancer le projet

### Démarrer le backend

```bash
cd server
./gradlew run
```

Le serveur démarre par défaut sur le port 8080.

### Démarrer le frontend

Dans un autre terminal :

```bash
cd client
pnpm dev
```

Le frontend est accessible à l’adresse :

```text
http://localhost:3000
```

## Utilisation

Une fois l’application lancée :

- ouvrez le frontend dans votre navigateur,
- choisissez un type de fractale,
- zoomez ou déplacez-vous dans l’image,
- activez le mode Julia si vous souhaitez explorer une variante de fractale,
- consultez les statistiques pour comparer les performances.

## API backend

Le serveur expose plusieurs endpoints :

### Santé

```http
GET /
```

Retourne une réponse simple de type texte indiquant que le serveur est opérationnel.

### Génération d’une fractale

```http
GET /mandelbrot/{type}/{zoom}/{panX}/{panY}/{maxIterations}
```

Paramètres optionnels via query string :

- size : taille de l’image (par défaut 1000)
- isJulia : activer le mode Julia (true/false)
- juliaRe : partie réelle du paramètre Julia
- juliaIm : partie imaginaire du paramètre Julia

Exemple :

```bash
curl "http://127.0.0.1:8080/mandelbrot/pixel/1.5/0.2/-0.3/250?size=800&isJulia=false"
```

La réponse contient un champ imageData contenant l’image encodée en Base64.

### Statistiques

```http
GET /stats
```

Retourne les résultats de benchmarks générés par le serveur.

### Génération des statistiques de performance

```http
GET /generate-stats
```

Cet endpoint exécute une série de tests sur plusieurs configurations et génère un rapport dans le fichier :

- [server/stats.md](server/stats.md)

## Structure du projet

```text
multithreading-fractal/
├── client/                 # Frontend Next.js
│   ├── app/                # Pages et composants React
│   ├── public/             # Assets statiques
│   └── package.json        # Dépendances du frontend
├── server/                 # Backend Kotlin/Ktor
│   ├── src/main/kotlin/    # Code serveur et générateurs de fractales
│   ├── src/main/resources/ # Configuration Ktor et logs
│   └── build.gradle.kts    # Dépendances Gradle
└── README.md               # Documentation principale
```

## Notes de performance

Le projet permet d’observer les différences de performance entre :

- différentes stratégies de découpage de tâches,
- pools de threads natifs et personnalisés,
- différentes tailles d’image et niveaux d’itération.

Les résultats peuvent être consultés dans [server/stats.md](server/stats.md).

## Dépannage rapide

- Si le frontend ne charge pas l’image, vérifiez que le backend est bien lancé sur le port 8080.
- Si vous rencontrez un problème de dépendances, relancez la commande d’installation de pnpm ou Gradle.
- Si vous voulez lancer le serveur avec un nom utilisateur spécifique :

```bash
cd server
./gradlew run --args="--name=alice"
```

## Licence

Ce projet est fourni à des fins d’apprentissage et de démonstration.
# multithreading-fractal

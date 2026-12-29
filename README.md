<p align="center">
  <img src="docs/screenshots/banner.png" alt="Par cœur : apprendre ses définitions de cours, niveau par niveau" width="100%">
</p>

# Par cœur

[![CI](https://github.com/mpaitier/par_coeur/actions/workflows/ci.yml/badge.svg)](https://github.com/mpaitier/par_coeur/actions/workflows/ci.yml)
[![Dernière version](https://img.shields.io/github/v/release/mpaitier/par_coeur?include_prereleases&label=APK)](https://github.com/mpaitier/par_coeur/releases)
[![Licence MIT](https://img.shields.io/badge/licence-MIT-blue.svg)](LICENSE)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-DD2C00?logo=firebase&logoColor=white)

Quelle que soit la filière, une bonne partie des examens repose sur des définitions à connaître mot pour mot. Par cœur est une application Android pour les étudiants qui doivent les apprendre : on range ses définitions par cours et par chapitre, puis l'app les fait réviser avec des textes à trous de plus en plus difficiles, jusqu'à les réécrire de mémoire.

L'APK signé de chaque version est publié sur la page [Releases](https://github.com/mpaitier/par_coeur/releases). Android 8.0 minimum.

<table>
  <tr>
    <td><img src="docs/screenshots/01_niveaux.png" alt="Liste des définitions d'un chapitre avec leur niveau"></td>
    <td><img src="docs/screenshots/02_texte_a_trous.png" alt="Exercice de niveau 1 : mots à placer dans les trous"></td>
    <td><img src="docs/screenshots/03_flashcards.png" alt="Réponse d'une flashcard pendant l'entraînement et liste des flashcards d'un cours"></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/04_markdown.png" alt="Définition écrite en Markdown, puis son aperçu avec une image"></td>
    <td><img src="docs/screenshots/05_exercice.png" alt="Exercice : choix des chapitres, puis des niveaux pour les textes à trous"></td>
    <td><img src="docs/screenshots/06_cours.png" alt="Choix de la couleur d'un cours et liste de ses chapitres"></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/07_annees.png" alt="Années d'étude avec leurs semestres et trimestres"></td>
    <td><img src="docs/screenshots/08_calendrier.png" alt="Calendrier des échéances"></td>
    <td><img src="docs/screenshots/09_librairie.png" alt="Recherche dans la librairie partagée et page d'un autre utilisateur"></td>
  </tr>
</table>

## Ce que fait l'app

### Cours, chapitres et définitions

L'accueil liste les années d'étude (L1 à M2, ou 1re à 5e année), chacune avec sa couleur et découpée en semestres ou en trimestres. Toucher une année propose ses périodes, aux couleurs des saisons (automne, hiver, printemps), puis ouvre les cours de la période choisie. L'app rouvre la dernière période consultée, sauf si on l'a quittée sur la liste des années. Un cours peut être déplacé dans une autre année ou période depuis son menu.

Chaque carte de cours affiche le nombre de définitions apprises, la prochaine échéance avec son compte à rebours (J-9, demain, aujourd'hui) et un repère quand le cours est partagé dans la librairie. Un cours a sa propre couleur, choisie dans une palette, parmi les couleurs récentes ou à la main (code hexadécimal, teinte, saturation, luminosité), et tous ses écrans en prennent la teinte. Une barre de couleur montre la part apprise d'un cours ou d'un chapitre, et « Appris » s'affiche à côté du titre quand toutes ses définitions et flashcards sont sues.

Les chapitres peuvent être numérotés automatiquement et se trient par ordre de création, par ordre alphabétique ou par numéro. On note les profs d'un cours, puis ceux de chaque chapitre parmi eux. Supprimer un cours supprime aussi ses chapitres, ses définitions et ses échéances, après confirmation.

### Apprendre niveau par niveau

Chaque définition passe par quatre niveaux, tous construits sur le même texte :

| Niveau | Exercice |
|---|---|
| 1 | Les mots manquants sont proposés sous le texte, il faut les placer dans les bons trous |
| 2 | Seule la première lettre de chaque mot manquant est donnée |
| 3 | Les trous sont vides |
| 4 | Feuille blanche : la définition se réécrit entièrement de mémoire |

Les trois premiers niveaux se valident d'abord avec peu de trous, puis avec beaucoup. Un exercice réussi fait monter d'un cran, un exercice raté laisse le niveau où il était. À la feuille blanche, l'app compare la réponse caractère par caractère, souligne ce qui a été oublié et barre ce qui est en trop. Une recopie exacte valide tout de suite ; sinon, c'est à l'utilisateur de juger si les écarts remettent en cause ce qu'il a appris.

Dans un chapitre, chaque définition montre sa progression sur une frise de couleur et la date de sa dernière révision.

Une définition, comme la question d'une flashcard, peut avoir jusqu'à 5 images : un lien vers une image en ligne, ou une photo de la galerie, compressée puis envoyée sur Firebase Storage. On peut importer 50 photos par semaine (le compte repart à zéro le lundi) et en garder 1 000 par compte ; les liens ne comptent pas. Les images restent visibles pendant les exercices et s'ouvrent en plein écran avec un zoom.

### Exercice

Depuis un cours ou un chapitre, le bouton Exercice lance une révision sur les chapitres choisis, en textes à trous ou en flashcards. Pour les textes à trous, deux curseurs gardent seulement une plage de niveaux, par exemple les définitions pas encore commencées ou celles qui bloquent au niveau 2. Pour les flashcards, on garde les cartes selon leur dernier résultat. On tire ensuite un élément au hasard ou toute la sélection dans le désordre, avec un récapitulatif des réussites à la fin de la série. Pendant une série de flashcards, une barre colorée montre les cartes faites et celles qui restent, chaque question rappelle son dernier résultat, et deux flèches permettent de revenir sur une carte pour changer son verdict.

### Échéances et calendrier

Un cours peut avoir des échéances (partiel, DS, oral) avec les chapitres à réviser et des rappels envoyés par notification quelques jours avant, au choix (J-7, J-1…). Le calendrier rassemble les échéances de tous les cours, chacune dans la couleur de son cours, et permet d'en ajouter une directement sur un jour.

### Librairie partagée

Un cours, un chapitre ou une définition peut être rendu public. Un élément n'apparaît dans la librairie que si ses parents sont publics eux aussi, ce qui évite de partager par erreur le contenu d'un cours resté privé. Chaque résultat affiche le nom d'utilisateur de son auteur. La recherche porte sur les titres, les termes, les profs, l'école, la promo et l'auteur, un type de résultat à la fois. Les éléments dont le titre correspond passent en premier, et ceux trouvés seulement par le nom de leur cours sont rangés à part. Copier un élément l'ajoute à ses propres cours sous forme de copie privée et indépendante, sans la progression de son auteur. Un élément déjà copié est marqué comme tel et passe en fin de liste, ou disparaît avec le filtre « Pas encore ajoutés ».

### Compte, synchronisation et paramètres

La connexion se fait par e-mail et mot de passe ou avec Google, et un compte Google peut aussi se voir ajouter un mot de passe. Les données sont dans Firestore avec un cache local : l'app fonctionne hors ligne et rattrape ses écritures au retour du réseau. La progression est propre à chaque utilisateur, donc un cours copié depuis la librairie repart de zéro.

Les paramètres tiennent en trois onglets. Préférences regroupe l'apparence (thème clair, sombre ou celui du téléphone) et les notifications. Compte regroupe le profil (nom d'utilisateur unique, école et promo, affichés avec les cours partagés), la sauvegarde et le compte (vérification de l'adresse, changement de mot de passe, déconnexion, suppression du compte avec toutes ses données). Aide regroupe les retours sur l'app et la confidentialité.

La sauvegarde exporte tout le compte en ZIP ou en JSON, pour en garder une copie hors de Firebase, et réimporte un de ces fichiers à côté des données existantes. Le format est décrit dans [docs/sauvegarde.md](docs/sauvegarde.md).

### Import et export de listes

Un chapitre se remplit d'un coup en collant une liste « terme : définition », une par ligne, ou en ouvrant un fichier CSV ou un export de Quizlet ou d'Anki. Un aperçu montre les éléments trouvés, les lignes ignorées et les termes déjà présents, à ignorer, remplacer ou garder en double. Un chapitre ou un cours s'exporte dans le même format, en CSV ou avec des tabulations. Le détail est dans [docs/import-export.md](docs/import-export.md).

## Stack

| Domaine | Choix |
|---|---|
| Langage | Kotlin 2.4 |
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose, routes type-safe |
| Architecture | Clean architecture, MVVM (ViewModel et StateFlow), découpage par feature |
| Cloud | Firebase Authentication (e-mail et Google via Credential Manager), Cloud Firestore, Cloud Storage |
| Images | Coil 3 (affichage et compression avant envoi) |
| Build | Gradle (wrapper), AGP 9, versions centralisées dans `gradle/libs.versions.toml` |
| Qualité | ktlint, Android Lint et compilateur Kotlin sans aucun avertissement, tests unitaires JUnit |
| CI/CD | GitHub Actions (vérifications sur chaque PR, APK et AAB signés sur chaque tag), Dependabot |

## Lancer le projet

Prérequis : JDK 17, SDK Android (variable `ANDROID_HOME`), un téléphone en débogage USB ou un émulateur, et un projet Firebase avec Authentication, Firestore et Storage activés. Son fichier `google-services.json` se place dans `app/` ; il n'est pas versionné.

```powershell
git clone https://github.com/mpaitier/par_coeur.git
cd par_coeur
.\gradlew installDebug
```

Sous macOS ou Linux, remplacer `.\gradlew` par `./gradlew`.

Pour lancer les mêmes vérifications que la CI :

```powershell
.\gradlew ktlintCheck lintDebug testDebugUnitTest
```

Les règles de sécurité sont à la racine : `firestore.rules` pour Firestore, `storage.rules` pour les images de Storage.

## Modèle du domaine

![Modèle du domaine](docs/domain-model.drawio.svg)

Le fichier s'ouvre et se modifie dans VS Code avec l'extension [Draw.io Integration](https://marketplace.visualstudio.com/items?itemName=hediet.vscode-drawio), ou directement sur [draw.io](https://www.drawio.com/).

## Feuille de route

| Version | Contenu | État |
|---|---|---|
| Alpha (`0.1.0-alpha.N`) | Cours, chapitres, définitions, niveaux, échéances et calendrier, données en mémoire | Terminée |
| Beta (`0.2.0-beta.N`) | Comptes, Firestore hors ligne, profs, partage et librairie, années d'étude, flashcards, Markdown et images | Terminée (`0.2.0-beta.3`) |
| Beta (`0.3.0-beta.N`) | Modération de la librairie, pages utilisateur et abonnements, sauvegarde du compte, préparation du Play Store | Terminée (`0.3.0-beta.1`) |
| Beta (`0.4.0-beta.N`) | Import et export de listes (CSV, Quizlet, Anki), ordre des séries d'exercices | Terminée (`0.4.0-beta.2`) |
| Beta (`0.5.0-beta.N`) | Chapitres regroupés par prof, mises à jour proposées ou obligatoires | En cours (`0.5.0-beta.1`) |
| 1.0.0 | Retours des testeurs | À venir |

## Documentation

- [Architecture](docs/architecture.md) : organisation du code et règles de dépendance
- [Données dans Firestore](docs/firestore.md) : collections, visibilité, librairie et règles de sécurité
- [Versions et mises à jour](docs/versions.md) : document `config/app`, mise à jour proposée ou obligatoire
- [Apprentissage](docs/apprentissage.md) : niveaux, choix des mots cachés, correction et exercices
- [Contribuer](CONTRIBUTING.md) : branches, commits, vérifications et releases
- [Journal des modifications](CHANGELOG.md) : ce qui change d'une version à l'autre
- [Visuels du README](docs/screenshots/raw/README.md) : captures à fournir et génération des images
- [Sauvegarde](docs/sauvegarde.md) : contenu du ZIP et du JSON, et ce que fait un import
- [Import et export de listes](docs/import-export.md) : formats lus et écrits, aperçu et doublons
- [Politique de confidentialité](docs/confidentialite.md) : données enregistrées, partage et suppression du compte
- [Tester la beta](docs/beta-testeurs.md) : installation, points à tester et signalement des bugs

## Licence

Le code est publié sous licence [MIT](LICENSE).

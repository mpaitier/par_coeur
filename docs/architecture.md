# Architecture

Clean architecture avec MVVM, et un découpage du code par feature plutôt que par couche technique. Tout ce qui concerne les cours est dans `features/course`, tout ce qui concerne les chapitres dans `features/chapter`, et ainsi de suite.

## Organisation des packages

```
com.mpaitier.parcoeur
├── core/
│   ├── di/              AppContainer : injection de dépendances manuelle
│   ├── firebase/        FirestoreListStore, conversion des modèles, visibilité
│   ├── notifications/   rappels d'échéances (AlarmManager, redémarrage du téléphone)
│   ├── session/         identifiant de l'utilisateur connecté
│   ├── storage/         ListStore, SharedPreferences, place des boutons flottants
│   ├── theme/           thème de l'app, thème tiré de la couleur d'un cours, couleurs des niveaux
│   └── utils/           grille des mois, extensions de StateFlow
├── navigation/          routes et NavHost (garde de connexion)
├── shared/              composants UI réutilisés par plusieurs features
└── features/
    └── <feature>/
        ├── data/
        │   ├── datasources/    accès aux données (Firestore, SharedPreferences, Firebase Auth)
        │   ├── mappers/        conversions model <-> entity
        │   ├── models/         objets propres à la source de données (@Serializable)
        │   └── repositories/   implémentations des interfaces du domain
        ├── domain/
        │   ├── entities/       modèles métier, Kotlin pur
        │   ├── repositories/   interfaces
        │   └── usecases/       une action métier par classe
        └── presentation/
            ├── components/     composables propres à la feature
            ├── screens/        écrans
            └── viewmodels/     état de l'écran et actions de l'utilisateur
```

Une feature ne contient que les couches dont elle a besoin : `calendar` n'a que sa présentation, `color` n'a pas d'écran.

| Feature | Rôle |
|---|---|
| `auth` | connexion par e-mail ou Google, création de compte, mot de passe oublié |
| `account` | profil (nom d'utilisateur, école, promo, écoles suggérées), suppression du compte et des données |
| `settings` | paramètres en trois onglets : Préférences, Compte, Aide |
| `year` | années d'étude, semestres ou trimestres, dernière période ouverte |
| `course` | cours d'une période, couleur, profs, tri des chapitres, visibilité, déplacement |
| `chapter` | chapitres d'un cours, numérotation, profs du chapitre, regroupement par prof |
| `definition` | définitions, texte et progression |
| `learning` | niveaux, construction et correction des exercices, fenêtre Exercice |
| `deadline` | échéances, chapitres à réviser, rappels |
| `calendar` | calendrier des échéances de tous les cours |
| `color` | couleurs récentes du sélecteur |
| `library` | fiches de recherche, recherche et copie des éléments partagés |
| `backup` | export du compte en JSON ou en ZIP, import d'une sauvegarde |
| `transfer` | import d'une liste dans un chapitre, export d'un chapitre ou d'un cours en CSV ou en texte |
| `update` | version publiée lue dans Firestore, mise à jour proposée ou obligatoire au lancement |

## Règle de dépendance

```
presentation  ──>  domain  <──  data
```

- `domain` ne dépend de rien. Il n'importe ni Android, ni Compose, ni Firebase : uniquement du Kotlin et les coroutines. C'est ce qui permet de le tester sur la JVM sans émulateur.
- `data` implémente les interfaces de `domain`.
- `presentation` utilise `domain`, jamais `data` directement.
- Un ViewModel appelle des use cases. Il ne touche ni aux repositories concrets ni aux datasources.

Le passage de l'alpha à la beta a reposé sur cette règle : les données sont passées de SharedPreferences à Firestore sans que le domain ni les écrans ne changent.

## Flux d'une donnée

Exemple avec l'affichage de la liste des cours :

```
CourseListScreen
   │  collectAsStateWithLifecycle()
   ▼
CourseListViewModel          StateFlow<CourseListUiState>
   │
   ▼
GetCoursesUseCase            domain
   │
   ▼
CourseRepository             interface (domain)
   │
   ▼
CourseRepositoryImpl         data
   │
   ▼
CourseLocalDataSource        travaille sur un ListStore<CourseModel>
   │
   ▼
FirestoreListStore           collection "courses", documents de l'utilisateur connecté
```

Les repositories exposent des `Flow`. Quand une donnée change, que ce soit sur ce téléphone ou sur un autre appareil connecté au même compte, la mise à jour remonte toute seule jusqu'à l'écran.

Une action de l'utilisateur fait le chemin inverse : l'écran appelle une fonction du ViewModel, qui appelle un use case (`AddCourseUseCase`), qui passe par le repository.

## Stockage : ListStore

Les datasources « Local » (`CourseLocalDataSource`, `ChapterLocalDataSource`…) ne connaissent pas Firestore. Elles lisent et modifient une liste à travers l'interface `ListStore<T>` :

```kotlin
interface ListStore<T> {
    val items: StateFlow<List<T>>
    fun update(transform: (List<T>) -> List<T>)
}
```

Trois implémentations existent :

| Implémentation | Usage |
|---|---|
| `FirestoreListStore` | données de l'utilisateur dans l'app |
| `SharedPreferencesListStore` | paramètres et couleurs récentes, propres au téléphone (c'était le stockage de toute l'alpha) |
| `InMemoryListStore` | tests unitaires |

`FirestoreListStore` écoute les documents dont `ownerId` est l'utilisateur connecté et repart de zéro à chaque changement de compte. À chaque `update`, il calcule les documents ajoutés, modifiés ou supprimés et les écrit dans un seul batch, sans attendre la réponse du serveur : hors ligne, les écritures attendent dans le cache de Firestore. Le détail des collections est dans [firestore.md](firestore.md).

Les définitions sont un cas à part. Leur texte peut être partagé, leur progression non. `DefinitionWithProgressDataSource` réunit deux stores (collections `definitions` et `progress`) pour que le repository et le domain voient toujours une seule définition avec son niveau.

## Entités et relations

Voir le [diagramme du modèle du domaine](domain-model.drawio.svg).

Un enfant référence son parent par identifiant (`Chapter.courseId`, `Definition.chapterId`, `Deadline.courseId`). Un cours ne contient pas la liste de ses chapitres : on les obtient en demandant au repository des chapitres ceux d'un cours donné. Chaque feature reste indépendante, et la structure se retrouve telle quelle dans les collections Firestore.

Les identifiants sont des `String` générés par l'app (UUID), qui servent aussi d'identifiants de documents Firestore.

## Injection de dépendances

Pas de framework : `core/di/AppContainer.kt` crée une seule instance de chaque repository, avec ses datasources et ses stores. Il configure aussi Firestore (cache local illimité) et lance `LibrarySync` au démarrage de l'app. Les ViewModels construisent leurs use cases dans leur `Factory` à partir de ces repositories. Les use cases qui touchent plusieurs features (suppressions en cascade, visibilité d'un cours) sont fournis directement par `AppContainer`.

La session (`UserSession`) est séparée de la feature `auth` : les datasources des autres features ont besoin de l'identifiant de l'utilisateur, pas de toute la couche de connexion.

## Navigation

Navigation Compose avec des routes type-safe déclarées dans `navigation/Route.kt` :

```kotlin
sealed interface Route {
    @Serializable
    data object CourseList : Route

    @Serializable
    data class ChapterList(val courseId: String) : Route
}
```

Un écran reçoit seulement des identifiants, jamais d'objets complets. Le ViewModel récupère ses paramètres avec `savedStateHandle.toRoute<Route.ChapterList>()` et charge lui-même les données.

Toute l'app demande un utilisateur connecté. `AppNavHost` affiche les écrans de connexion dès que personne n'est connecté, puis l'étape de profil après une première connexion tant qu'aucun profil n'a été enregistré. Le calendrier, la librairie et les paramètres se placent juste au-dessus de la liste des cours : le bouton retour y ramène toujours.

## Thème d'un cours

Les écrans d'un cours (chapitres, définitions, échéances, exercices) prennent un thème Material 3 construit à partir de sa couleur, dans `core/theme/CourseColorScheme.kt`. Seule la teinte est reprise : la saturation et la luminosité sont fixes, pour que deux nuances proches donnent le même thème et que le contraste reste correct en clair comme en sombre. Les écrans principaux gardent le thème de l'app.

## Où ranger un nouveau fichier

| Je crée… | Dossier |
|---|---|
| un modèle métier | `features/<feature>/domain/entities/` |
| une action métier (ajouter, supprimer, filtrer) | `features/<feature>/domain/usecases/` |
| une interface d'accès aux données | `features/<feature>/domain/repositories/` |
| son implémentation | `features/<feature>/data/repositories/` |
| la forme d'un document Firestore | `features/<feature>/data/models/` |
| un écran | `features/<feature>/presentation/screens/` |
| un composable utilisé par une seule feature | `features/<feature>/presentation/components/` |
| un composable utilisé par plusieurs features | `shared/components/` |
| une couleur, une typo, une forme | `core/theme/` |

# Données dans Firestore

Depuis la beta, toutes les données d'un utilisateur sont dans Cloud Firestore. Cette page décrit les collections, la façon dont l'app les lit et les écrit, et les règles de sécurité qui les protègent. L'organisation du code côté app est dans [architecture.md](architecture.md).

## Principes

- **Un document par élément**, dans une collection par type : un cours est un document de `courses`, un chapitre un document de `chapters`. Pas de sous-collections : un chapitre pointe vers son cours par `courseId`, ce qui permet de chercher les chapitres publics d'un cours sans lire tout le reste.
- **Un propriétaire par document** : chaque document porte un champ `ownerId`, ajouté par `FirestoreListStore` au moment de l'écriture. Les modèles Kotlin ne le connaissent pas.
- **Hors ligne d'abord** : le cache local de Firestore est illimité. L'app lit dans le cache, et les écritures y attendent le retour du réseau. Elles ne sont jamais attendues (`await`), sinon un écran resterait bloqué tant que le téléphone est hors ligne.
- **Écritures en batch** : à chaque modification, seuls les documents qui ont changé sont écrits, dans un seul batch. Réordonner des chapitres est enregistré en entier ou pas du tout.
- **Champs manquants tolérés** : un champ inconnu est ignoré et un champ absent prend sa valeur par défaut. Les documents écrits par une version plus ancienne de l'app restent lisibles.
- **Texte pour les enums et les dates** : le niveau, l'ordre de tri ou le type d'une fiche sont stockés sous forme de nom d'enum (`"LEVEL_2_FEW_BLANKS"`), les dates d'échéance au format ISO (`"2027-01-12"`).

## Collections

| Collection | Identifiant du document | Contenu | Lecture par les autres |
|---|---|---|---|
| `courses` | id du cours | nom, couleur, numérotation, ordre de tri, profs, `isPublic`, `visibility`, `sourceId`, `yearId`, `period` | si `visibility` vaut `PUBLIC` |
| `chapters` | id du chapitre | `courseId`, titre, position, date de création, `teacherIds`, `isPublic`, `visibility`, `sourceId` | si `visibility` vaut `PUBLIC` |
| `definitions` | id de la définition | `chapterId`, terme, texte, `isPublic`, `visibility`, `sourceId`, `createdAt` (ms, 0 avant la 0.4.0-beta.2) | si `visibility` vaut `PUBLIC` |
| `progress` | id de la définition | niveau, dates des exercices | jamais |
| `years` | id de l'année | niveau (`FIRST` à `FIFTH`), appellation (`DEGREE` pour L1…M2, `YEAR` pour 1re…5e année), couleur, découpage (`SEMESTER` ou `TRIMESTER`), date de création | jamais |
| `deadlines` | id de l'échéance | `courseId`, intitulé, date, chapitres à réviser, jours de rappel | jamais |
| `library` | `<type>-<id de l'élément>` | fiche de recherche d'un élément partagé | oui, pour tout utilisateur connecté |
| `users` | uid de l'utilisateur | profil : nom d'utilisateur, école, promo ; version des conditions d'utilisation acceptée (`termsVersion`, `termsAcceptedAt`) ; images envoyées dans la semaine (`imageWeek`, `imageWeekCount`) | jamais |
| `reports` | id aléatoire | signalement d'un élément ou d'un auteur de la librairie : cible, motif, commentaire, auteur visé, élément, date | jamais |
| `blocks` | id aléatoire | auteur bloqué : son uid, son nom d'utilisateur au moment du blocage, date | jamais |
| `follows` | id aléatoire | utilisateur suivi : son uid, son dernier nom d'utilisateur vu, date | jamais |
| `feedback` | id aléatoire | retour envoyé depuis les paramètres : type (bug ou idée), objet, message, adresse si l'utilisateur accepte d'être recontacté, versions de l'app et d'Android, modèle du téléphone, date | jamais |
| `config` | `app` | versions de l'app : dernière publiée, plus ancienne acceptée, page de mise à jour ([versions.md](versions.md)) ; écrit à la main dans la console | oui, pour tout le monde, même sans connexion |
| `usernames` | nom d'utilisateur, casse comprise | `ownerId` de l'utilisateur qui l'a réservé | oui, pour tout utilisateur connecté |
| `schools` | nom de l'école normalisé | nom de l'école tel qu'il a été saisi la première fois | oui, pour tout utilisateur connecté |

Les documents de `users` et `schools` n'ont pas de champ `ownerId` : le profil est identifié par l'uid lui-même, et une école n'appartient à personne.

Ce qui ne va pas dans Firestore reste dans les SharedPreferences du téléphone : le thème, l'activation des rappels, les couleurs récentes, la place des boutons flottants et la dernière période ouverte.

## Années et périodes

Chaque cours appartient à une année d'étude (`yearId`) et à une période de cette année (`period`, à partir de 1 : S1 et S2 en semestres, T1 à T3 en trimestres). Les cours créés avant les années ont un `yearId` vide et une période 0 : ils sont listés à part, sous « Sans année », jusqu'à ce qu'on les déplace. Passer une année de semestres en trimestres (ou l'inverse) déplace ses cours dans la période de la même saison : S1 et T1 en automne, S2 et T3 au printemps, T2 (hiver) va en S2. Supprimer une année supprime ses cours.

La dernière période ouverte est gardée dans les SharedPreferences du téléphone, pas dans Firestore : chaque téléphone rouvre là où on l'a laissé.

## Texte et progression séparés

Une définition est coupée en deux documents qui portent le même identifiant :

- `definitions/{id}` contient ce qui peut être partagé : le terme et le texte ;
- `progress/{id}` contient la progression de l'utilisateur : le niveau et les dates des exercices.

Les règles peuvent ainsi ouvrir la lecture d'une définition publique sans jamais exposer la progression de son auteur. Il n'y a pas de document `progress` tant que la définition n'a jamais été travaillée : une définition sans progression est au niveau `NOT_STARTED`.

Dans l'app, `DefinitionWithProgressDataSource` réunit les deux collections, et le reste du code voit une seule définition avec son niveau.

## Visibilité

Chaque cours, chapitre et définition a deux informations :

- `isPublic` : le choix fait sur l'élément lui-même. Un cours est privé par défaut, un chapitre et une définition sont publics par défaut ;
- `visibility` : l'état réel, `PUBLIC` ou `PRIVATE`. Un élément n'est `PUBLIC` que si lui et tous ses parents sont publics.

Exemple : un chapitre resté public dans un cours privé a `isPublic = true` et `visibility = PRIVATE`. Le jour où le cours devient public, le chapitre passe à `PUBLIC` sans qu'on y touche. Si le cours redevient privé, tout sort de la librairie, mais chaque chapitre et chaque définition garde son propre choix pour la fois suivante.

`visibility` est recalculé par les use cases à chaque changement (`SetCourseVisibilityUseCase` et ses équivalents pour les chapitres et les définitions). C'est le champ que lisent les règles de sécurité et les requêtes de la librairie : elles n'ont pas à remonter la chaîne des parents.

## Librairie

Firestore ne sait pas chercher un mot à l'intérieur d'un texte. La librairie repose donc sur une collection à part, `library`, avec une fiche par élément réellement partagé.

Une fiche contient le type (`COURSE`, `CHAPTER`, `DEFINITION`), l'identifiant de l'élément, son titre, le nom du cours et du chapitre qui le contiennent, le début du texte pour une définition (280 caractères), les profs, ainsi que le nom d'utilisateur, l'école et la promo de l'auteur. Elle recopie aussi le niveau, l'appellation, le découpage et la période de l'année où l'auteur range le cours (`level`, `naming`, `periodType`, `period`), puisque la collection `years` reste privée. Elle contient aussi une liste `keywords` : les mots de tous ces champs, en minuscules et sans accents, ainsi que leurs débuts à partir de deux lettres.

```
"Jonction PN" → ["jo", "jon", "jonc", "jonct", "joncti", "jonctio", "jonction", "pn"]
```

Une recherche sur « jonc » devient ainsi une égalité exacte sur un mot-clé (`whereArrayContains("keywords", "jonc")`). Quand la recherche contient plusieurs mots, l'app interroge Firestore sur le plus long, au plus 100 résultats, puis vérifie les autres mots sur le téléphone. Les fiches de l'utilisateur lui-même sont écartées des résultats.

Sur le téléphone, les résultats sont ensuite répartis en deux groupes. D'abord les éléments trouvés par leurs propres champs (titre, profs, auteur, école, promo), puis, dans une section repliée « Voir les cours associés », ceux trouvés seulement par le nom de leur cours ou de leur chapitre : chercher « semi » dans les chapitres montre d'abord « Bases des semi-conducteurs », et les autres chapitres du cours « Semi-conducteurs » dans la section. La section s'ouvre d'elle-même quand le premier groupe est vide. Dans chaque groupe, les éléments pas encore ajoutés passent avant les autres.

Les fiches sont tenues à jour par `LibrarySync`, qui tourne tant que l'app est ouverte. À chaque changement d'un cours, d'un chapitre, d'une définition ou du profil, il recalcule toutes les fiches de l'utilisateur, et `FirestoreListStore` n'écrit que celles qui ont changé. Il attend 1,5 seconde après le dernier changement, parce que renommer un cours modifie d'un coup les fiches de tous ses chapitres et définitions. Il attend aussi que toutes les collections soient chargées : sans ça, un chapitre pas encore reçu ferait supprimer sa fiche par erreur.

**Page utilisateur.** Le menu d'un résultat ouvre la page de son auteur. L'app lit toutes ses fiches `library` (`ownerId` égal à son uid, ce que les règles permettent à tout utilisateur connecté) : son nom d'utilisateur, son école et sa promo viennent de ces fiches, puisque `users` reste privé. La page liste ses cours partagés ; ouvrir un cours lit le cours public et ses chapitres, définitions et flashcards publics, comme pour une copie. Tout est en lecture seule, sans exercice ni entraînement.

**Abonnements.** Le bouton « Suivre » de la page crée un document `follows` privé : la personne suivie n'en sait rien et il n'y a pas de compteur d'abonnés. Les personnes suivies s'affichent à l'ouverture de la librairie et dans le filtre « Utilisateurs » quand le champ est vide. Le nom gardé est mis à jour à chaque ouverture de leur page. Bloquer quelqu'un supprime son abonnement.

**Recherche d'utilisateurs.** Le filtre « Utilisateurs » passe par les mêmes mots-clés : l'app garde les fiches dont le nom d'utilisateur contient tous les mots cherchés, puis les regroupe par auteur. Un utilisateur qui ne partage rien n'a pas de fiche, donc pas de page, et n'apparaît pas. Comme pour les autres recherches, au plus 100 fiches sont lues par requête.

Copier un élément de la librairie lit les documents publics d'origine (le cours, puis ses chapitres et définitions dont `visibility` vaut `PUBLIC`) et crée des copies privées, avec de nouveaux identifiants, sans progression ni échéances. Un cours copié va dans l'année et la période choisies dans la fenêtre de copie, préremplie avec une année de l'utilisateur du même niveau (même appellation d'abord) et la période de la même saison ; une année peut être créée depuis cette fenêtre. Le nom du cours, le titre du chapitre, le terme ou la question peuvent être changés dans la fenêtre de copie ; laissés vides, ils reprennent ceux de l'original. Chaque copie garde l'identifiant de son original dans `sourceId` (vide pour un élément créé par l'utilisateur). La librairie s'en sert pour afficher « déjà ajouté » et placer ces résultats après les autres ; un cours copié en entier marque aussi ses chapitres et ses définitions. Les copies faites avant l'ajout de ce champ n'ont pas de `sourceId` et restent proposées.

## Limites d'images

Un compte peut envoyer 50 images par semaine depuis un appareil et en garder 1 000 dans Storage (`ImageLimits`). Les images ajoutées par lien ne comptent dans aucune des deux limites.

- **La semaine** est comptée dans `users/{uid}` : `imageWeek` est la date de son lundi (`2026-12-21`), `imageWeekCount` le nombre d'images envoyées depuis. Un compte enregistré pour une autre semaine vaut 0, il n'y a donc rien à remettre à zéro. Supprimer une image ne rend pas sa place. Si un envoi échoue, les images de l'élément ne sont pas comptées.
- **Les images stockées** ne sont pas enregistrées à part : l'app compte les images envoyées et copiées dans les définitions et les flashcards de l'utilisateur. Supprimer une image libère sa place. Copier un élément de la librairie duplique ses images dans le dossier de l'utilisateur, pour qu'elles survivent à une suppression par l'auteur ; une fois la limite atteinte, la copie pointe vers l'image de l'auteur par un lien, sans être bloquée.

Ces limites sont vérifiées par l'app, pas par les règles.

Les fichiers qu'aucun élément n'utilise plus (chapitre supprimé, éditeur fermé sans enregistrer) sont effacés une fois par semaine et par téléphone, 30 secondes après un lancement (`ImageCleanup`).

## Noms d'utilisateur

Chaque utilisateur choisit un nom d'utilisateur unique, demandé à la dernière étape de l'inscription et modifiable dans le profil. Les comptes créés avant cette étape passent par le même écran au lancement suivant. La casse compte : « Mathias » et « mathias » sont deux noms différents. Un nom fait de 3 à 20 caractères, lettres sans accent, chiffres, `_`, `.` et `-`, ce qui en fait aussi un identifiant de document valide.

Firestore n'a pas de contrainte d'unicité. Un nom est donc réservé par un document `usernames/{nom}` qui contient l'`ownerId` de son propriétaire. `FirestoreProfileDataSource.claimUsername` fait tout dans une transaction : il lit la réservation et le profil, refuse si le nom appartient à quelqu'un d'autre, sinon supprime l'ancienne réservation, crée la nouvelle et écrit le nom dans `users/{uid}`. Une transaction a besoin du serveur : hors ligne, le choix du nom échoue avec un message, alors que l'école et la promo s'enregistrent comme le reste dans le cache.

Les règles vérifient que le nom écrit dans un profil est bien réservé par le même utilisateur, au plus tard dans la même transaction (`getAfter`).

## Conditions d'utilisation et modération

La librairie montre du contenu écrit par d'autres utilisateurs. Google Play impose dans ce cas des conditions d'utilisation acceptées avant toute publication, un moyen de signaler un contenu ou un utilisateur, et un moyen de bloquer un utilisateur.

**Conditions d'utilisation.** Le texte est dans `app/src/main/res/raw/terms_of_use.md`, sa version dans `TermsOfUse.VERSION`. La version acceptée est écrite dans `users/{uid}` (`termsVersion`), en fusion avec le profil. Tant qu'elle est inférieure à `TermsOfUse.VERSION`, la navigation affiche l'écran d'acceptation avant l'étape du profil et le reste de l'app. Il n'y a que deux sorties : accepter ou se déconnecter. Pour publier un nouveau texte, on modifie le fichier et on augmente la version : chacun l'accepte à son prochain lancement. Le texte se relit dans Paramètres > Aide, partie Confidentialité.

**Signalements.** Le menu d'un résultat de la librairie permet de signaler le contenu ou son auteur, avec un motif et un commentaire facultatif (obligatoire pour « Autre chose », 500 caractères au plus). Chaque signalement est un document de `reports`. Il garde ce que l'utilisateur a vu (titre, nom d'utilisateur, type et id de l'élément) et l'uid de l'auteur visé, lu dans le champ `ownerId` de la fiche `library`. Les règles ne laissent lire un signalement qu'à celui qui l'a écrit : ils se consultent dans la console Firebase, qui n'est pas soumise aux règles. Chaque nouveau signalement déclenche la Cloud Function `notifyReport` (dossier `functions/`), qui envoie un e-mail à mpaitier.apps@gmail.com avec le motif, le commentaire et les liens vers le signalement et l'élément dans la console. Elle passe par Resend (resend.com), dont le compte est ouvert à cette adresse : sans domaine à nous, Resend envoie depuis `onboarding@resend.dev` et seulement vers l'adresse du compte. La clé d'API est gardée dans Secret Manager (`firebase functions:secrets:set RESEND_API_KEY`). Si l'envoi échoue, l'erreur est seulement journalisée : le signalement reste dans la console. Pour retirer un contenu, on le supprime ou on passe sa `visibility` à `PRIVATE` depuis la console, avec la fiche `library` correspondante.

**Blocages.** Bloquer un auteur crée un document `blocks` privé. Les résultats de la librairie dont l'`ownerId` est bloqué sont écartés sur le téléphone (`ArrangeLibraryResultsUseCase`). L'auteur n'en sait rien. La liste des auteurs bloqués, avec un bouton pour les débloquer, est dans Paramètres > Aide, partie Confidentialité.

## Retours sur l'app

L'onglet Aide des paramètres permet de signaler un bug ou de proposer une idée. Chaque retour est un document de `feedback`, avec la version de l'app (`BuildConfig.VERSION_NAME`), celle d'Android et le modèle du téléphone, ajoutées seules. L'adresse du compte n'est jointe que si l'utilisateur coche « J'accepte d'être recontacté ». Comme pour les signalements, seul l'auteur peut lire ses retours, et la Cloud Function `notifyFeedback` envoie un e-mail à mpaitier.apps@gmail.com par Resend, avec l'objet du retour dans celui de l'e-mail. Quand l'adresse est jointe, répondre à l'e-mail écrit directement à l'utilisateur.

## Écoles suggérées

Quand un utilisateur enregistre son profil, son école est ajoutée à `schools` si elle n'y est pas encore. L'identifiant du document ignore la casse, les accents et la ponctuation : « ISEN Nantes » et « isen-nantes » sont la même école, et la première orthographe saisie est gardée. Le champ École du profil propose ensuite ces noms à tous les utilisateurs.

## Règles de sécurité

Les règles sont dans [`firestore.rules`](../firestore.rules), à la racine du dépôt. Elles ne se déploient pas toutes seules : il faut les republier dans la console Firebase (ou avec `firebase deploy --only firestore:rules`) à chaque modification, et le noter dans la section « Déploiement Firebase » de la PR.

| Collection | Lecture | Création | Modification | Suppression |
|---|---|---|---|---|
| `courses`, `chapters`, `definitions` | propriétaire, ou tout utilisateur connecté si `PUBLIC` | avec son propre `ownerId` | propriétaire, sans changer `ownerId` | propriétaire |
| `progress`, `deadlines`, `years`, `blocks`, `follows` | propriétaire | avec son propre `ownerId` | propriétaire, sans changer `ownerId` | propriétaire |
| `feedback` | propriétaire | avec son propre `ownerId`, champs connus, type `BUG` ou `IDEA`, objet de 1 à 100 caractères, message de 1 à 2000 caractères | jamais | propriétaire |
| `reports` | propriétaire | avec son propre `ownerId`, champs et motifs connus, commentaire de 500 caractères au plus, jamais contre soi-même | jamais | propriétaire |
| `library` | tout utilisateur connecté | avec son propre `ownerId` | propriétaire, sans changer `ownerId` | propriétaire |
| `schools` | tout utilisateur connecté | tout utilisateur connecté, un seul champ `name` de 1 à 100 caractères | jamais | jamais |
| `usernames` | tout utilisateur connecté | avec son propre `ownerId`, seul champ, nom de 3 à 20 caractères autorisés | jamais | propriétaire |
| `users/{uid}` | l'utilisateur `uid` | l'utilisateur `uid`, avec un nom réservé à son `ownerId` | l'utilisateur `uid`, avec un nom réservé à son `ownerId` | l'utilisateur `uid` |

Un document sans champ `visibility` est traité comme privé. Les requêtes de l'app filtrent toujours sur `visibility == "PUBLIC"` quand elles lisent les données d'un autre utilisateur : Firestore refuse une requête dont les résultats pourraient contenir un document interdit, même si aucun ne l'est en pratique.

## Suppression du compte

La suppression d'un compte se fait en trois étapes, chacune bloquant la suivante si elle échoue :

1. reconnexion (mot de passe ou Google), exigée par Firebase pour une opération sensible ;
2. suppression de tous les documents de l'utilisateur dans `courses`, `chapters`, `definitions`, `progress`, `deadlines`, `years`, `library`, `usernames` (le nom redevient libre), `reports`, `blocks`, `follows` et `feedback`, puis de son profil dans `users`, par lots de 450 (Firestore limite un batch à 500 écritures) ;
3. suppression du compte Firebase Authentication.

Les documents à supprimer sont lus depuis le serveur et non depuis le cache : hors ligne, la suppression échoue tout de suite au lieu d'effacer seulement ce que le téléphone connaît. Le nom d'école ajouté à `schools` reste, puisqu'il n'est rattaché à aucun compte.

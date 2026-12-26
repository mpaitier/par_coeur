# Sauvegarde

L'export sert de copie de secours hors de Firebase. Il se lance dans **Paramètres > Compte > Sauvegarde**, est préparé sur le téléphone dans le cache de l'app, puis partagé avec la feuille de partage d'Android. L'app ne l'envoie nulle part d'elle-même. Seul le dernier export reste dans le cache, et Android peut le vider quand il manque de place.

Le code est dans la feature `backup` : `BuildBackupUseCase` lit toutes les collections une fois chargées, `ExportBackupUseCase` écrit le fichier, `ImportBackupUseCase` recrée les données.

## Le ZIP

```
par-coeur.json
L1 · S1/
  Maths/
    01 - Limites - définitions.md
    01 - Limites - flashcards.md
    02 - Dérivées - définitions.md
    échéances.md
Sans année/
  Anglais/
    01 - Verbes - définitions.md
images/
  1.jpg
  2.jpg
```

Un dossier par année et période, nommé comme dans l'app, puis un dossier par cours. Les cours rangés dans aucune année vont dans « Sans année ». Chaque chapitre donne un fichier par type de données, numéroté dans l'ordre des chapitres du cours ; un chapitre sans flashcards n'a pas de fichier de flashcards. Les noms sont nettoyés pour Windows, macOS et Android (caractères interdits remplacés par `_`, 60 caractères au plus), et deux cours du même nom deviennent `Maths` et `Maths (2)`.

Les fichiers Markdown se lisent sans l'app : le terme ou la question en titre, puis le texte, les images (chemin relatif vers `images/`, ou lien d'origine), le niveau atteint et la date du dernier exercice ou de la dernière révision.

`images/` contient les images envoyées depuis le téléphone et celles copiées de la librairie, téléchargées depuis Firebase Storage. Une image dont le fichier n'existe plus est laissée de côté. Les images ajoutées par lien restent des liens.

`par-coeur.json` est le même fichier que l'export JSON, avec en plus le chemin de chaque image dans le ZIP.

## Le JSON

Un seul fichier, `par-coeur-AAAA-MM-JJ.json`, qui se réimporte. Il commence par `"app": "par-coeur"` et `"version": 1`, puis contient :

| Clé | Contenu |
|---|---|
| `exportedAt` | date de l'export, en millisecondes |
| `profile` | nom d'utilisateur, école, promo (pour information, l'import ne les modifie pas) |
| `years` | niveau, nommage, couleur, semestres ou trimestres |
| `courses` | nom, couleur, numérotation et tri des chapitres, profs, année et période |
| `chapters` | cours, titre, position, profs, visibilité |
| `definitions` | chapitre, terme, texte, niveau, dates des exercices, visibilité, images |
| `flashcards` | chapitre, question, réponse, révisions (résultat et date), visibilité, images |
| `deadlines` | cours, titre, date (`2027-01-15`), chapitres à réviser, jours de rappel |

Les énumérations sont écrites par leur nom (`LEVEL_2_FEW_BLANKS`, `SEMESTER`…). Chaque champ a une valeur par défaut : un fichier plus ancien se lit toujours, et une valeur inconnue prend la valeur par défaut. Si un jour le format change de façon incompatible, `version` augmente et une version plus ancienne de l'app refuse le fichier en demandant une mise à jour.

## L'import

L'import accepte le ZIP ou le JSON seul. Il ajoute tout à côté des données existantes, sans rien remplacer ni supprimer : importer deux fois la même sauvegarde crée des doublons.

- Chaque élément reçoit un nouvel id, et les liens entre eux (cours d'un chapitre, chapitres d'une échéance) sont refaits avec ces ids.
- La progression revient : le niveau et les dates d'exercice des définitions, les révisions des flashcards.
- Les cours reviennent non publiés. Chapitres, définitions et flashcards gardent leur visibilité, qui ne compte qu'une fois le cours republié.
- Un élément dont le parent manque dans le fichier est ignoré.
- Les images d'un ZIP sont envoyées à nouveau dans Firebase Storage tant que le compte n'a pas atteint ses 50 images de la semaine ou ses 1 000 images stockées. Au-delà, ou avec un JSON seul, une image envoyée devient un lien vers son ancienne adresse, qui marche tant que l'ancien fichier existe.

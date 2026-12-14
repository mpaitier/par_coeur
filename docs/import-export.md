# Import et export de listes

Pour remplir un chapitre sans saisir les définitions une par une, et pour en sortir le contenu vers un tableur, Quizlet ou Anki. Le code est dans la feature `transfer`.

## Importer dans un chapitre

Dans un chapitre, le bouton à flèche entrante de la barre du haut ouvre « Importer une liste ». On colle le texte ou on ouvre un fichier (CSV, texte, export de Quizlet ou d'Anki, 5 Mo au plus), puis un aperçu montre ce qui sera importé avant de valider.

### Format lu

Une ligne par élément : le terme (ou la question), un séparateur, puis la définition (ou la réponse).

```
Mitose : division en deux cellules filles
Méiose ; deux divisions successives
```

- Séparateurs : tabulation, point-virgule, deux-points ou virgule. En automatique, l'app prend le premier présent sur au moins la moitié des lignes, dans cet ordre, sinon le plus fréquent. On peut le forcer dans l'aperçu.
- Seul le premier séparateur d'une ligne compte : la définition peut en contenir d'autres. Avec des tabulations, les colonnes après la deuxième sont laissées de côté (les tags d'Anki par exemple).
- Une définition sur plusieurs lignes, ou qui commence par un séparateur, se met entre guillemets comme dans un CSV, et `""` donne un guillemet. Les guillemets ne comptent qu'autour d'un champ entier : `Terme : "Citation" et suite` garde ses guillemets.
- Séparateurs personnalisés, en dernier choix dans l'aperçu : un séparateur entre le terme et la définition et un autre entre les éléments (retour à la ligne s'il est vide), de n'importe quelle longueur. C'est ce que propose l'export de Quizlet (par exemple `---` et `;`). Le texte est d'abord coupé à chaque séparateur d'éléments, puis au premier séparateur terme / définition ; les guillemets et les en-têtes d'Anki ne sont pas lus. Un élément qui contient le séparateur d'éléments est coupé en deux : mieux vaut en choisir un qui n'apparaît jamais dans le cours.
- Les exports de Quizlet coupent les définitions longues sans guillemets. La case « Rattacher les lignes sans séparateur » ajoute ces lignes à la définition du dessus, une ligne vide devenant un paragraphe.
- Les en-têtes d'Anki (`#separator:tab`, `#html:true`, `#tags column:3`, `#deck column:2`…) sont lus puis retirés : le séparateur annoncé est pris, les colonnes nommées sont ignorées, et avec `#html:true` le HTML devient du texte (`<br>` en retour à la ligne, gras et italique en Markdown, entités décodées).
- Retours à la ligne Windows, BOM, UTF-16 (« Texte Unicode » d'Excel) et Windows-1252 (anciens CSV d'Excel) sont reconnus.
- Le Markdown est gardé tel quel : il sert aux définitions et aux réponses des flashcards.

### Aperçu

- Importer comme définitions ou comme flashcards (l'onglet ouvert est choisi par défaut).
- Chaque élément a une case à cocher, pratique pour retirer une ligne de titre. Les lignes ignorées (sans séparateur, terme vide, définition vide) sont listées à la fin avec leur numéro.
- Doublons : un terme est en double s'il est déjà dans le chapitre, ou plus haut dans la liste, à la casse et aux espaces près. Trois choix :
  - Ignorer (par défaut) : le doublon n'est pas importé.
  - Remplacer : l'élément du chapitre prend la nouvelle définition et garde sa progression, ses images et sa visibilité. Si un terme revient plusieurs fois dans la liste, sa dernière définition est gardée. Une définition identique ne change rien.
  - Garder les deux : tout est importé.

Les éléments ajoutés le sont comme à la main : publics, donc dans la librairie si le chapitre l'est, sans progression. L'import va jusqu'au bout même si on quitte l'écran.

## Exporter

Le bouton à flèche sortante de la barre du haut exporte le chapitre, ou le cours depuis la liste de ses chapitres. On choisit les définitions ou les flashcards, puis le format :

| Format | Contenu | Pour |
|---|---|---|
| CSV | `terme;définition`, lignes en CRLF, UTF-8 avec BOM | Excel, LibreOffice, Google Sheets |
| Tabulations | `terme<TAB>définition`, fichier `.txt` | Quizlet, Anki |

Un champ qui contient le séparateur, un guillemet, un retour à la ligne ou des espaces au bord est mis entre guillemets, ses guillemets doublés. Un fichier exporté se réimporte donc à l'identique. Il n'y a pas de ligne d'en-tête.

- Un chapitre donne un fichier `Titre - définitions.csv`. « Texte » envoie la liste elle-même à la feuille de partage, qui permet aussi de la copier pour la coller dans Quizlet (au-delà de 100 000 caractères, c'est un fichier).
- Un cours donne un ZIP `Cours - définitions.zip` avec un fichier par chapitre qui a du contenu, numéroté dans l'ordre des chapitres (`01 - Cellule.csv`).
- Les images et la progression ne sont pas exportées : la [sauvegarde](sauvegarde.md) sert à ça.

Les fichiers sont écrits dans le cache de l'app (`exports/`, seul le dernier est gardé) et partagés par le même `FileProvider` que la sauvegarde.

## Code

| Classe | Rôle |
|---|---|
| `ParseTermListUseCase` | lit le texte : séparateur (ou séparateurs personnalisés), guillemets, en-têtes d'Anki, HTML, lignes ignorées |
| `PlanTermImportUseCase` | trouve les doublons et décide ce qui est ajouté, remplacé ou ignoré |
| `ImportTermsUseCase` | applique le plan avec les use cases d'ajout et de modification |
| `FormatTermListUseCase` | écrit une liste au format lu par l'import |
| `BuildTermExportUseCase` | rassemble les fichiers d'un chapitre ou d'un cours |
| `TransferRepositoryImpl` | lit le fichier choisi (encodage), écrit le fichier ou le ZIP à partager |

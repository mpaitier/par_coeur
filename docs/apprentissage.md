# Apprentissage

Par cœur fait apprendre une définition en plusieurs passages sur le même texte, avec de moins en moins d'aide. Cette page explique les niveaux, la façon dont les exercices sont construits et corrigés, et le fonctionnement de la fenêtre Exercice. Le code se trouve dans `features/learning`.

## Les étapes

Une définition passe par huit étapes, décrites par l'enum `LearningLevel`. Chaque étape correspond au dernier exercice réussi.

| Étape | Exercice suivant |
|---|---|
| `NOT_STARTED` | niveau 1, peu de trous |
| `LEVEL_1_FEW_BLANKS` | niveau 1, beaucoup de trous |
| `LEVEL_1_MANY_BLANKS` | niveau 2, peu de trous |
| `LEVEL_2_FEW_BLANKS` | niveau 2, beaucoup de trous |
| `LEVEL_2_MANY_BLANKS` | niveau 3, peu de trous |
| `LEVEL_3_FEW_BLANKS` | niveau 3, beaucoup de trous |
| `LEVEL_3_MANY_BLANKS` | niveau 4, feuille blanche |
| `LEVEL_4` | apprise ; la feuille blanche reste disponible pour s'entraîner |

Les quatre niveaux correspondent à quatre exercices :

| Niveau | Exercice (`ExerciseKind`) | Aide donnée |
|---|---|---|
| 1 | `PLACE_WORDS` | les mots cachés sont proposés sous le texte, dans le désordre |
| 2 | `FIRST_LETTER` | la première lettre de chaque mot caché |
| 3 | `EMPTY_BLANKS` | aucune |
| 4 | `BLANK_PAGE` | aucune, tout le texte est à réécrire |

Un exercice réussi fait passer à l'étape suivante. Un exercice raté ne fait jamais descendre : la définition reste où elle était. Dans les deux cas, l'heure de l'exercice est ajoutée à l'historique de la définition (`practiceDates`), d'où vient la date « Dernière révision » affichée dans la liste.

Une définition compte comme apprise une fois l'étape `LEVEL_4` atteinte. Sur l'écran d'un chapitre, la frise de chaque définition montre les quatre niveaux, avec un point creux quand le niveau suivant a été réussi avec peu de trous seulement.

## Choix des mots cachés

Le texte est d'abord découpé en mots et en séparateurs (`TextAnalysis.kt`). Un mot commence par une lettre et peut contenir des chiffres ou des tirets : « semi-conducteur » est un seul mot. Une apostrophe sépare deux mots, donc « l'énergie » donne « l » et « énergie ».

Parmi ces mots, seuls les mots « importants » peuvent être cachés : au moins trois lettres, et absents d'une liste de mots courants du français (articles, pronoms, prépositions, auxiliaires…). Cacher « dans » ou « une » n'apprend rien. Si un texte ne contient aucun mot important, tous ses mots deviennent candidats.

Le nombre de trous dépend de l'étape visée :

| Exercice | Part des mots importants cachés | Minimum |
|---|---|---|
| peu de trous | 25 % | 1 |
| beaucoup de trous | 50 % | 2 |

Les mots cachés sont tirés au hasard à chaque exercice : refaire le même niveau ne cache pas forcément les mêmes mots.

### Exemple

Prenons la définition du dopage :

> Introduction volontaire d'impuretés dans un semi-conducteur pour modifier sa concentration en porteurs de charge.

Elle contient huit mots importants : *Introduction, volontaire, impuretés, semi-conducteur, modifier, concentration, porteurs, charge*. « d », « dans », « un », « pour », « sa », « en » et « de » ne sont jamais cachés.

- Avec peu de trous, 2 mots sont cachés (25 % de 8).
- Avec beaucoup de trous, 4 mots sont cachés (50 % de 8), par exemple :

> Introduction ▢ d'▢ dans un semi-conducteur pour modifier sa ▢ en porteurs de ▢.

Au niveau 1, les quatre mots (*volontaire, impuretés, concentration, charge*) sont proposés sous le texte. Au niveau 2, chaque trou affiche sa première lettre (v…, i…, c…, c…). Au niveau 3, les trous sont vides.

## Correction

**Niveaux 1 à 3.** Chaque trou est comparé au mot attendu sans tenir compte de la casse ni des accents : « Energie » est accepté pour « énergie ». L'exercice est réussi quand tous les trous sont justes. Après la vérification, chaque trou passe en vert ou en rouge, ce qui montre les mots qui posent problème avant de réessayer.

**Niveau 4, feuille blanche.** Le texte écrit doit correspondre à la définition au caractère près. Seuls les espaces au début et à la fin, et le type de retour à la ligne, sont ignorés. La comparaison (`TextDiff.kt`) cherche la plus longue sous-suite commune entre les deux textes, puis classe chaque caractère :

- identique ;
- oublié, affiché souligné ;
- en trop, affiché barré.

Une recopie exacte valide l'exercice tout de suite. Sinon, l'app affiche les différences et laisse l'utilisateur juger : une virgule oubliée ne remet pas en cause ce qu'il a appris, un mot clé faux si. Il choisit « Je valide » ou « À revoir ».

## Exercice

Le bouton Exercice (la pièce de puzzle) est présent sur l'écran d'un cours et sur celui d'un chapitre. La fenêtre fait d'abord choisir les chapitres, puis propose deux onglets : textes à trous et flashcards. Un troisième onglet annonce les exercices suivants. Cette page décrit les textes à trous.

Le filtre (`ExerciseFilter`) garde les définitions :

- des chapitres choisis, tous cochés par défaut depuis un cours, ou du seul chapitre ouvert ;
- dont l'étape est comprise entre deux bornes, choisies avec les deux curseurs, bornes incluses.

L'app affiche le nombre de définitions concernées, puis propose :

- **une définition au hasard** parmi elles ;
- **toutes, dans le désordre**, en série.

Chaque définition tirée est interrogée à sa propre étape suivante : dans une même série, une définition peut tomber au niveau 1 et la suivante à la feuille blanche. Pendant une série, l'écran indique la position (« Définition 3 sur 9 ») et permet d'arrêter à tout moment. À la fin, un récapitulatif liste chaque définition avec son résultat et sa nouvelle étape. Une définition réessayée garde son dernier résultat.

Après un exercice réussi hors série, le bouton « Suivant » enchaîne directement sur le niveau suivant de la même définition.

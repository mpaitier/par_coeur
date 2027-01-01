# Journal des modifications

Les changements notables de chaque version. Le format suit [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) et les versions suivent [SemVer](https://semver.org/lang/fr/), avec un suffixe pour les préversions.

À partir de la version qui suit la 0.5.0-beta.1, chaque version est rangée par fonctionnalité (`### Flashcards`, `### Images`…), avec dans chacune les parties `#### Ajouté`, `#### Modifié` et `#### Corrigé` utiles.

## [Non publié]

### Cours et chapitres

#### Ajouté

- Une barre de couleur sur la carte d'un chapitre ou d'un cours montre où on en est : appris en vert, trouvé avec l'indice en bleu, presque ou en cours de niveau en orange, faux en rouge, jamais fait en gris.
- Une explosion de confettis fête la réponse qui termine un chapitre, quand toutes ses définitions et flashcards deviennent apprises.
- « Appris » s'affiche en vert à côté du titre quand toutes les définitions et flashcards sont apprises. Une flashcard ratée ensuite le retire.
- La carte d'un cours compte ses chapitres entièrement appris, sans les chapitres vides.

### Définitions

#### Ajouté

- Un bouton en forme de flèche circulaire, à côté de « S'entraîner » sur la fiche d'une définition commencée, remet son apprentissage à zéro : niveau et révisions. Il faut maintenir le bouton de confirmation 2 secondes.
- Un bouton à côté de la progression d'un chapitre remet toutes ses définitions à zéro, sans toucher aux flashcards. Une seconde confirmation suit la première, avec les boutons inversés.

### Flashcards

#### Ajouté

- Entraînement : à la correction, toucher la carte ou son bouton la retourne pour revoir la question, puis la réponse. On peut la juger des deux côtés.
- Entraînement : une barre montre l'avancement de la série, avec un segment par carte de la couleur du résultat et le nombre de cartes qui restent.
- Entraînement : deux flèches rouvrent les cartes déjà jugées, avec la réponse écrite. On peut y changer son verdict, qui remplace le premier dans l'historique. Le récapitulatif permet de revenir à la dernière carte.
- Entraînement : en relançant une série, chaque question rappelle son dernier résultat, par la couleur de son contour, une mention au-dessus du texte et une teinte claire dans la barre.
- Entraînement : à la correction, le crayon ouvre l'éditeur complet de la flashcard. On peut donc ajouter une image à la question sans quitter la série.

#### Modifié

- Entraînement : la zone de réponse montre cinq lignes au départ au lieu de trois, et continue de grandir avec le texte.

### Images

#### Modifié

- On peut importer 50 images par semaine depuis le téléphone, au lieu de 50 en tout par compte. Le compte repart à zéro chaque lundi, et l'éditeur indique combien il en reste. Supprimer une image ne rend pas sa place dans la semaine.
- Un compte peut garder jusqu'à 1 000 images, celles copiées depuis la librairie comprises. Au-delà, un élément copié affiche les images de son auteur par un lien. Les images ajoutées par lien ne comptent pas.

## [0.5.0-beta.2] - 2026-12-18

Flashcards avancées, onglet Nouveautés dans les paramètres et app plus claire hors ligne.

### Flashcards

#### Ajouté

- L'éditeur de flashcard a deux modes. « Simple », par défaut, n'a que la question et la réponse, sans mise en forme. « Avancé » ajoute la barre Markdown et deux champs facultatifs : l'indice et le modèle de réponse. Avec « En ajouter une autre », le mode choisi reste pour la suivante. Une flashcard qui a un indice, un modèle ou du Markdown s'ouvre en Avancé.
- Entraînement : le bouton (i) à côté de la question affiche l'indice. Une bonne réponse trouvée avec l'indice compte à part, en bleu (« Vrai avec l'indice »), dans l'historique, le tri par dernier résultat et le filtre des exercices.
- Entraînement : un interrupteur ajoute le modèle de réponse à la fin de la réponse, sans effacer ce qui est déjà écrit. Une fois activé, il ne se désactive plus pour cette carte.
- L'indice et le modèle sont copiés avec la flashcard depuis la librairie et gardés dans les sauvegardes.
- Fiche d'une flashcard : on la retourne aussi en la glissant sur le côté. Après 12 secondes sans toucher l'écran côté question, « Glisser la carte pour la retourner » s'affiche et la carte commence à se retourner puis se recouche, toutes les 3 secondes.
- Fiche d'une flashcard : deux flèches au-dessus de « S'entraîner » passent à la flashcard précédente ou suivante du chapitre, dans l'ordre du tri choisi, avec la position (« 3 / 12 »). Elles bouclent (avant la première vient la dernière) et les cartes défilent comme sur un tapis roulant, séparées par un espace : avec la flèche de gauche, la carte part à droite et la nouvelle arrive de la gauche, et inversement.
- Fiche d'une flashcard : la carte prend la hauteur de sa face la plus longue, question avec ses images ou réponse, et garde cette hauteur en se retournant. Au-delà de la place disponible, le texte défile dans la carte.
- La carte se retourne dans le sens où on la glisse.

#### Modifié

- Fiche d'une flashcard : l'indication « Toucher la carte… » passe au-dessus de la carte et garde sa place côté question, la carte ne change plus de taille en se retournant.
- Un chapitre sans définition mais avec des flashcards s'ouvre directement sur l'onglet Flashcards.

#### Corrigé

- Le Markdown de la question d'une flashcard est maintenant mis en forme, comme celui de la réponse.

### Images

#### Ajouté

- Visionneuse d'images : on passe d'une image à l'autre en la glissant, en plus des flèches.

#### Modifié

- Les images des fiches, des exercices et de la librairie s'affichent en entier dans leur cadre, sans être rognées.

#### Corrigé

- Les GIF animés s'animent dans l'app (fiches, exercices, visionneuse, librairie). Un GIF envoyé depuis le téléphone garde sa première image, comme avant.
- Les images de Wikipédia et de Wikimedia Commons s'affichent : l'app les demande avec son propre User-Agent, ces sites refusant celui par défaut d'OkHttp.

### Cours et chapitres

#### Modifié

- Cartes de cours et de chapitre : les lignes « Définitions apprises » et « Flashcards apprises » ont leur icône dans les deux, et une ligne disparaît quand il n'y a ni définition ni flashcard.
- Carte d'un cours : les profs et la prochaine échéance partagent une ligne, le décompte (J-X) collé au nom de l'échéance.
- Carte d'un chapitre : les profs ne s'affichent que lorsqu'ils sont plusieurs, la liste étant déjà rangée par prof.

### Hors ligne

#### Ajouté

- L'app sait si le téléphone a du réseau. Sans réseau, la librairie et la page d'un utilisateur l'indiquent tout de suite, au lieu de montrer des résultats vides ou anciens, et se rechargent seules quand le réseau revient.
- Le bilan d'une série d'exercices faite hors ligne précise que les résultats sont gardés sur le téléphone et partiront au retour du réseau (ce que Firestore faisait déjà, sans le dire).

### Navigation

#### Modifié

- Plus de bouton menu flottant dans la fiche d'une définition ou d'une flashcard, ni dans les exercices.

### Paramètres

#### Ajouté

- Paramètres : un onglet « Nouveautés » liste les changements de chaque version, de la plus récente à la plus ancienne. La version installée est marquée et ouverte, les autres s'ouvrent en touchant leur titre. Le texte vient de ce fichier, copié dans l'app à chaque build.
- À la première ouverture de la 0.5.0-beta.2, une fenêtre indique que tous ses changements sont dans les paramètres, onglet Nouveautés. « Voir les nouveautés » y mène directement, « Plus tard » la ferme. Elle ne revient plus ensuite.

## [0.5.0-beta.1] - 2026-12-17

Chapitres regroupés par prof et mises à jour de l'app.

### Ajouté

- En créant un chapitre dans un cours qui a des profs, on coche ceux du chapitre sous son titre.
- Dès qu'un chapitre du cours a un prof, les chapitres sont regroupés par prof, dans l'ordre des profs du cours, puis « Sans prof ». Un chapitre qui a deux profs apparaît dans les deux groupes. Un trait de la couleur du cours longe chaque groupe et passe sous son titre, qui replie ou ouvre le groupe. Les groupes repliés le restent sur le téléphone.
- Au lancement, l'app vérifie la dernière version publiée. Si une version plus récente existe, une fenêtre la propose, avec « Plus tard ». Si la version installée ne fonctionne plus avec les données en ligne, une fenêtre impossible à fermer ne mène qu'à la mise à jour.

### Modifié

- Paramètres, onglet Aide : la partie À propos passe en premier, avec la version installée et, s'il y en a une, la version plus récente à installer.

## [0.4.0-beta.2] - 2026-12-14

Ordre des séries d'exercices et menu sur tous les écrans.

### Modifié

- Exercice : choisir « Une au hasard » ou « Toutes » ne lance plus la série tout de suite. On choisit d'abord, puis on appuie sur « Lancer », à côté d'« Annuler ».
- Pour une série de toutes les définitions ou de toutes les flashcards, on choisit l'ordre : aléatoire, ordre de création (les plus anciennes d'abord) ou ordre alphabétique.
- Le bouton du menu est sur tous les écrans, plus seulement sur les cours, le calendrier, la librairie et les paramètres. Depuis un chapitre, une définition, une flashcard ou un exercice, on rejoint directement la librairie ou un autre écran principal ; le retour ramène ensuite aux cours.

### Ajouté

- La date de création des définitions est enregistrée. Celles créées avant cette version passent en premier dans l'ordre de création, par ordre alphabétique entre elles.

## [0.4.0-beta.1] - 2026-12-14

Import et export de listes de définitions et de flashcards.

### Ajouté

- Import d'une liste dans un chapitre, depuis un bouton de la barre du chapitre : texte collé ou fichier (CSV, texte, exports de Quizlet et d'Anki), une ligne par élément avec une tabulation, un point-virgule, deux-points ou une virgule entre le terme et la définition. Le séparateur est trouvé tout seul ou choisi à la main, et une définition sur plusieurs lignes se met entre guillemets. En dernier choix, des séparateurs personnalisés entre le terme et la définition et entre les éléments, comme ceux de l'export de Quizlet.
- Aperçu avant l'import : définitions ou flashcards, une case par élément, les lignes ignorées avec leur numéro et la raison. Les lignes sans séparateur peuvent compléter la définition du dessus, pour les exports de Quizlet.
- Les termes déjà présents dans le chapitre ou deux fois dans la liste sont signalés. On choisit de les ignorer, de remplacer la définition existante (la progression et les images sont gardées) ou de garder les deux.
- Export d'un chapitre en CSV (Excel, LibreOffice) ou en texte avec tabulations (Quizlet, Anki), en fichier ou en texte à copier depuis le partage. Un cours s'exporte en ZIP avec un fichier par chapitre. Un fichier exporté se réimporte à l'identique.

## [0.3.0-beta.1] - 2026-12-14

Préparation du Play Store : modération de la librairie, pages utilisateur et abonnements, paramètres regroupés et sauvegarde du compte.

### Ajouté

- Conditions d'utilisation à accepter avant d'utiliser l'app, à la création du compte et au prochain lancement pour les comptes existants. Elles se relisent dans les paramètres.
- Librairie : le menu de chaque résultat permet de signaler le contenu ou son auteur, avec un motif et un commentaire.
- Librairie : bloquer un auteur masque tous ses contenus dans les recherches. Les auteurs bloqués se retrouvent et se débloquent dans les paramètres, partie Confidentialité, avec les conditions d'utilisation et la politique de confidentialité.
- Page utilisateur, ouverte depuis le menu d'un résultat de la librairie : ses cours partagés, puis leurs chapitres, puis leurs définitions et flashcards en entier, en lecture seule. Chaque élément s'ajoute à ses propres cours depuis la page. Le menu de la page permet aussi de signaler ou de bloquer l'utilisateur.
- Librairie : un filtre « Utilisateurs » cherche les noms d'utilisateur et ouvre la page de la personne choisie.
- Suivre un utilisateur depuis sa page. Les personnes suivies s'affichent à l'ouverture de la librairie et dans le filtre « Utilisateurs » quand le champ est vide. Bloquer quelqu'un arrête de le suivre.
- En ajoutant un élément de la librairie, on peut le renommer : nom du cours, titre du chapitre, terme de la définition ou question de la flashcard, prérempli avec l'original.
- Chaque signalement envoie un e-mail au développeur, pour qu'aucun ne reste sans réponse.
- Partie Aide dans les paramètres : signaler un bug ou proposer une idée, avec un objet et un message, la version de l'app et du téléphone jointes, et l'adresse du compte seulement si on accepte d'être recontacté. Chaque retour arrive aussi par e-mail. Elle affiche la version de l'app et l'adresse de contact.
- Sauvegarde du compte dans les paramètres, partie Sauvegarde. L'export est préparé sur le téléphone puis envoyé où l'on veut (mail, Drive, Fichiers…). En ZIP, il range un dossier par année et semestre, un par cours, et pour chaque chapitre un fichier de définitions et un de flashcards, avec les échéances et les images envoyées. En JSON, c'est un seul fichier plus léger.
- Import d'une sauvegarde ZIP ou JSON : son contenu s'ajoute à ce qui existe déjà, progression comprise, sans rien remplacer. Les cours importés ne sont pas publiés. Les images d'un ZIP sont envoyées à nouveau tant que la limite le permet.
- Un bouton (i) à côté des images explique comment héberger une image ailleurs (Postimages, ImgBB) et coller son lien direct.

### Modifié

- La version publiée est réduite et obfusquée par R8 : l'app est plus légère. La table de correspondance est jointe à chaque release.
- La politique de confidentialité et les conditions d'utilisation donnent une adresse e-mail de contact.
- Chaque compte peut envoyer jusqu'à 50 images depuis le téléphone, au lieu de 30.
- Pendant l'entraînement aux flashcards, la carte grandit avec la plus longue de ses deux faces, question ou réponse. Au-delà de 70 % de l'écran, son texte défile.
- Les paramètres sont regroupés en trois onglets : Préférences (apparence, notifications), Compte (profil, sauvegarde, compte) et Aide (aide, confidentialité). Chaque partie garde son titre et est séparée de la suivante par un trait.

## [0.2.0-beta.3] - 2026-12-11

Flashcards, réponses en Markdown et images.

### Ajouté

- Flashcards dans chaque chapitre, dans un onglet à côté des définitions : une question au recto, une réponse au verso, une grille de cartes qui se retournent et une flèche avec les 4 derniers résultats. Elles se partagent dans la librairie comme les définitions et sont copiées avec leur chapitre ou leur cours, sans historique.
- Entraînement aux flashcards : une réponse exacte est juste d'office, sinon on juge soi-même (non, un peu, oui). Chaque résultat est enregistré tout de suite, avec un bilan en fin de série et la possibilité de refaire les ratées.
- Tri des flashcards d'un chapitre : ordre alphabétique, ajoutées récemment ou dernier résultat. Rechoisir le même tri l'inverse, et le choix est gardé sur le téléphone.
- Les définitions et les réponses des flashcards s'écrivent en Markdown (titres, gras, italique, barré, code, liens, citations, listes), avec une barre d'outils qui ne ferme pas le clavier et un onglet Aperçu. Les exercices ignorent la mise en forme.
- Pendant la correction d'un exercice ou d'une flashcard, un crayon permet de corriger la définition ou la carte sans quitter la série.
- Réglage « Vibrer en cas d'erreur », activé par défaut, dans l'onglet Notifications et vibrations.
- Images dans les définitions et dans la question des flashcards, jusqu'à 5 par élément : depuis un lien (l'image est chargée pour vérifier qu'elle s'affiche) ou depuis la galerie du téléphone. Les images de la galerie sont compressées puis envoyées sur Firebase Storage, dans la limite de 30 par compte ; les liens ne comptent pas. Un appui ouvre l'image en plein écran, avec zoom.
- Les images s'affichent aussi pendant les exercices et l'entraînement, et sont copiées avec les éléments de la librairie.

### Modifié

- Les mini-jeux deviennent « Exercice » : on choisit d'abord les chapitres, puis les textes à trous ou les flashcards (filtrées par dernier résultat).
- Les cartes d'année affichent un bouton par semestre ou trimestre, qui ouvre directement la période.
- Les cartes de cours et de chapitre indiquent les flashcards sues et la date de la dernière révision. Dans un cours, le bandeau des échéances se fait défiler d'une échéance à l'autre et met en avant les chapitres concernés.
- Textes à trous : la correction montre chaque réponse fausse barrée à côté du mot attendu. Si des réponses tapées ne correspondent pas, on choisit de compter l'exercice faux, de le compter juste (fautes de frappe) ou de réessayer.
- Entraînement aux flashcards : une fois la réponse affichée, on peut glisser la carte à droite (oui), en bas (un peu) ou à gauche (non) au lieu de toucher un bouton.

## [0.2.0-beta.2] - 2026-12-08

Années d'étude et périodes, nom d'utilisateur, librairie plus lisible.

### Ajouté

- Nom d'utilisateur unique, sensible à la casse, demandé à la fin de l'inscription et modifiable dans le profil. Les comptes existants le choisissent au lancement suivant.
- Librairie : le nom d'utilisateur de l'auteur s'affiche sur chaque résultat et peut être recherché. Les profs sont précédés de la même icône que dans les cours.
- Librairie : un élément déjà copié affiche « déjà ajouté » et passe après les autres. Un filtre « Pas encore ajoutés » masque ceux qu'on a déjà.
- Années d'étude : L1 à M2 ou 1re à 5e année, avec une couleur et un découpage en semestres ou en trimestres. Chaque cours appartient à une année et à une période, et peut être déplacé depuis son menu.
- Librairie : l'année et la période de l'auteur s'affichent sur chaque résultat. Copier un cours demande où le ranger, avec une proposition parmi ses propres années et la possibilité d'en créer une.
- Librairie : les résultats dont le titre correspond à la recherche passent en premier. Ceux trouvés seulement par le nom de leur cours ou chapitre sont rangés dans une section « Voir les cours associés ».

### Modifié

- L'accueil liste les années ; une année ouvre le choix de sa période, puis ses cours. L'app rouvre la dernière période consultée. Les cours créés avant restent accessibles sous « Sans année ».
- Librairie : le filtre « Tout » disparaît, la recherche porte sur un type à la fois (cours par défaut).

### Corrigé

- Librairie : le bouton d'ajout était décalé sur les cartes au titre plus long que le reste.

## [0.2.0-beta.1] - 2026-12-08

Première beta, avec un compte et les données sur Firestore.

### Ajouté

- Comptes : connexion par e-mail et mot de passe ou avec Google, mot de passe oublié, vérification de l'adresse, mot de passe ajoutable à un compte Google.
- Données dans Firestore, utilisables hors ligne, avec la progression rangée à part et propre à chaque utilisateur.
- Paramètres en onglets : apparence, notifications, profil et compte. Le compte peut être supprimé avec toutes ses données.
- Profil facultatif après l'inscription (école et promo), avec des suggestions d'écoles partagées entre les utilisateurs.
- Profs d'un cours et de chacun de ses chapitres. La liste des profs s'ouvre juste après la création d'un cours.
- Cours, chapitres et définitions publics ou privés, avec propagation aux éléments enfants.
- Librairie : recherche dans les éléments partagés (titres, termes, profs, école, promo) et copie dans ses propres cours.
- Les écrans d'un cours prennent la teinte de sa couleur, en thème clair comme en sombre.
- Mini-jeux depuis un cours ou un chapitre : choix des chapitres et d'une plage de niveaux, une définition au hasard ou toutes dans le désordre.
- Séries d'exercices avec la position en cours et un récapitulatif à la fin.
- Après un exercice réussi, passage direct au niveau suivant de la même définition.
- Ajout de plusieurs définitions à la suite sans quitter le formulaire.
- Fiche d'une définition ouverte d'un tap, avec le texte flouté jusqu'à ce qu'on le touche.
- Boutons flottants déplaçables sur tous les écrans, dont la place est gardée entre deux lancements.

### Modifié

- Les données ne sont plus enregistrées dans le téléphone mais sur le compte. Celles de l'alpha ne sont pas reprises : la beta repart de zéro.

## [0.1.0-alpha.1] - 2026-12-06

Première version, sans compte : les données sont enregistrées dans le téléphone.

### Ajouté

- Cours, chapitres et définitions : création dans la liste, modification, suppression en cascade.
- Couleur d'un cours, et progression affichée sur les cartes des cours et des chapitres.
- Numérotation automatique des chapitres, tri par création, ordre alphabétique ou numéro, et réorganisation à la main.
- Quatre niveaux de textes à trous, jusqu'à la feuille blanche comparée caractère par caractère.
- Historique des révisions et frise de progression de chaque définition.
- Échéances d'un cours avec les chapitres à réviser et des rappels par notification.
- Prochaine échéance et compte à rebours sur la carte du cours.
- Calendrier de toutes les échéances, avec ajout et modification depuis un jour.
- Thème clair, sombre ou celui du téléphone.
- Menu principal (cours, calendrier, paramètres).
- CI GitHub Actions (ktlint, lint, tests) et release signée sur chaque tag.

[Non publié]: https://github.com/mpaitier/par_coeur/compare/v0.5.0-beta.2...main
[0.5.0-beta.2]: https://github.com/mpaitier/par_coeur/compare/v0.5.0-beta.1...v0.5.0-beta.2
[0.5.0-beta.1]: https://github.com/mpaitier/par_coeur/compare/v0.4.0-beta.2...v0.5.0-beta.1
[0.4.0-beta.2]: https://github.com/mpaitier/par_coeur/compare/v0.4.0-beta.1...v0.4.0-beta.2
[0.4.0-beta.1]: https://github.com/mpaitier/par_coeur/compare/v0.3.0-beta.1...v0.4.0-beta.1
[0.3.0-beta.1]: https://github.com/mpaitier/par_coeur/compare/v0.2.0-beta.3...v0.3.0-beta.1
[0.2.0-beta.3]: https://github.com/mpaitier/par_coeur/compare/v0.2.0-beta.2...v0.2.0-beta.3
[0.2.0-beta.2]: https://github.com/mpaitier/par_coeur/compare/v0.2.0-beta.1...v0.2.0-beta.2
[0.2.0-beta.1]: https://github.com/mpaitier/par_coeur/compare/v0.1.0-alpha.1...v0.2.0-beta.1
[0.1.0-alpha.1]: https://github.com/mpaitier/par_coeur/releases/tag/v0.1.0-alpha.1

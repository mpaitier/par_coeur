# Versions et mises à jour

Au lancement, puis chaque fois qu'elle revient au premier plan, l'app compare sa version avec celle publiée. Le code est dans la feature `update`.

## Le document `config/app`

Il se crée et se modifie à la main dans la console Firebase, dans Firestore. Les règles le laissent lire par tout le monde, même avant la connexion, et personne ne peut l'écrire depuis l'app.

| Champ | Type | Rôle |
|---|---|---|
| `latestVersionCode` | nombre | `versionCode` de la dernière version publiée |
| `latestVersionName` | texte | son nom affiché, par exemple `0.5.0-beta.1` |
| `minVersionCode` | nombre | plus petit `versionCode` encore accepté |
| `updateUrl` | texte, facultatif | page ouverte par « Mettre à jour » (https seulement). Sans ce champ, c'est la fiche Play Store de l'app. |

Un champ absent vaut 0, ce qui ne bloque rien.

## Ce que voit l'utilisateur

- `versionCode` de l'app inférieur à `minVersionCode` : une fenêtre impossible à fermer cache l'app, avec un seul bouton « Mettre à jour ». Le retour arrière ne la ferme pas.
- Inférieur à `latestVersionCode` seulement : une fenêtre propose la mise à jour, avec « Plus tard ». Elle ne revient pas tant que l'app reste ouverte.
- Sinon, rien.
- Dans les paramètres, onglet Aide, la partie À propos donne la version installée et dit si une plus récente existe.

Hors ligne, Firestore répond depuis son cache : une mise à jour obligatoire déjà vue continue de bloquer. Sans réseau ni cache, ou sans réponse au bout de 10 secondes, l'app s'ouvre normalement.

## Quand changer quoi

À chaque version publiée, mettre `latestVersionCode` et `latestVersionName` à jour, une fois l'AAB disponible sur le Play Store (sinon le bouton mène à une fiche qui propose encore l'ancienne version).

`minVersionCode` ne change que si une version plus ancienne ne peut plus fonctionner :

- les règles Firestore refusent désormais ce que les anciennes versions écrivent sur des données existantes (un champ devenu obligatoire, une collection renommée…) ;
- le format d'un document change et les anciennes versions le liraient mal.

Une nouvelle collection ou un nouveau champ facultatif ne demande pas de monter `minVersionCode` : les anciennes versions ne s'en servent pas. Un changement d'interface seul non plus.

Ordre conseillé pour un changement de règles qui casse les anciennes versions : publier la nouvelle version, attendre qu'elle soit disponible sur le Play Store, monter `minVersionCode` à son `versionCode`, puis déployer les règles (`firebase deploy --only firestore:rules`).

Le site web n'est pas concerné : il est toujours à jour.

Les versions 0.4.0-beta.2 et antérieures ne lisent pas ce document : elles ne voient aucun message.

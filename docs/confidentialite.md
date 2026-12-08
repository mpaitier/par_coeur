# Politique de confidentialité

Dernière mise à jour : 8 décembre 2026

Par cœur est une application Android pour apprendre ses définitions de cours, développée par Mathias Paitier. Cette page explique quelles données l'app enregistre, où elles vont, qui peut les voir et comment les supprimer.

## Données enregistrées

**Compte.** La connexion passe par Firebase Authentication, un service de Google. L'app y enregistre l'adresse e-mail et, pour une connexion par e-mail, le mot de passe sous une forme chiffrée que personne ne peut relire. Pour une connexion avec Google, Firebase Authentication reçoit aussi les informations de base du compte Google (nom et photo de profil) ; l'app ne les utilise pas.

**Contenu.** Les cours, chapitres, définitions, profs, échéances et la progression d'apprentissage (niveau de chaque définition et dates des exercices) sont enregistrés dans Cloud Firestore, une base de données de Google, et rattachés au compte.

**Profil.** L'école et la promo, si elles sont renseignées. Les deux sont facultatives. Le nom de l'école est aussi ajouté à une liste commune d'écoles, proposée aux autres utilisateurs quand ils remplissent leur profil. Cette liste contient seulement des noms d'écoles, sans lien avec un compte.

**Sur le téléphone uniquement.** Le thème choisi, l'activation des rappels, les couleurs récemment utilisées et la place des boutons flottants restent dans le téléphone et ne sont envoyés nulle part. Les rappels d'échéances sont programmés par le téléphone lui-même : aucun serveur n'envoie de notification.

L'app ne contient ni publicité, ni outil de mesure d'audience, ni outil de suivi. Elle ne collecte pas la position, les contacts ni les fichiers du téléphone.

## Qui peut voir quoi

Par défaut, tout ce qui est créé dans l'app est privé : seul le titulaire du compte peut le lire.

Un cours rendu public, avec ceux de ses chapitres et définitions qui ne sont pas marqués privés, devient visible dans la librairie par tous les utilisateurs connectés de l'app. Ils voient alors le contenu partagé, les noms de profs indiqués, et l'école et la promo du profil. Ils ne voient jamais l'adresse e-mail, la progression ni les échéances.

Un autre utilisateur peut copier un élément partagé dans ses propres cours. Cette copie lui appartient et ne dépend plus de l'original : rendre le cours privé ou le supprimer ensuite ne retire pas les copies déjà faites.

Les données ne sont ni vendues, ni louées, ni transmises à des tiers, en dehors de Google qui les héberge pour le compte de l'app (Firebase).

## Durée de conservation

Les données sont gardées tant que le compte existe. Se déconnecter ne les efface pas : elles reviennent à la connexion suivante, sur ce téléphone ou un autre.

## Supprimer ses données

Chaque élément peut être supprimé depuis l'app à tout moment. Pour tout supprimer d'un coup, aller dans **Paramètres > Compte > Supprimer mon compte**. Après confirmation du mot de passe (ou une nouvelle connexion avec Google), l'app efface les cours, chapitres, définitions, échéances, la progression, les fiches de la librairie et le profil, puis le compte lui-même. Cette suppression est définitive.

Seuls restent le nom d'école ajouté à la liste commune, qui n'est rattaché à aucun compte, et les copies que d'autres utilisateurs ont faites d'éléments partagés.

## Droits

Conformément au RGPD, chacun peut accéder à ses données, les corriger ou les supprimer. L'accès, la correction et la suppression se font directement dans l'app. Pour toute autre demande, ou une question sur cette politique, il est possible d'ouvrir une issue sur le [dépôt GitHub du projet](https://github.com/mpaitier/par_coeur/issues).

## Modifications

Cette page peut évoluer avec l'app. La date en haut indique la dernière mise à jour, et l'historique des modifications est visible dans le dépôt.

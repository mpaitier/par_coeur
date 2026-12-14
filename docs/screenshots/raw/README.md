# Captures brutes

Ce dossier contient les captures d'écran telles qu'elles sortent du téléphone. `tool/store_screenshots/generate.py` les met en forme et écrit le résultat dans `docs/screenshots/`.

```powershell
pip install pillow
python tool/store_screenshots/generate.py
```

Les noms attendus sont fixés dans `tool/store_screenshots/screens.json`, avec les textes et la mise en page de chaque visuel :

| Fichier | Écran |
|---|---|
| `01_niveaux.png` | Définitions d'un chapitre, à des niveaux variés |
| `02_texte_a_trous.png` | Exercice de niveau 1, mots à placer |
| `03_exercice.png` | Fenêtre Exercice ouverte depuis un cours, onglet Textes à trous |
| `04_couleur.png` | Choix de la couleur d'un cours |
| `05_chapitres.png` | Chapitres d'un cours, avec les profs |
| `06_calendrier.png` | Calendrier avec plusieurs échéances |
| `07_librairie.png` | Recherche dans la librairie |
| `08_flashcards_liste.png` | Flashcards d'un chapitre, quelques-unes déjà révisées |
| `09_flashcard_reponse.png` | Entraînement aux flashcards, réponse longue retournée après vérification |
| `10_markdown_apercu.png` | Éditeur d'une définition, onglet Aperçu, avec une image |
| `11_markdown_brut.png` | Même définition, onglet Écrire, avec la barre d'outils |
| `12_annees.png` | Écran d'accueil avec plusieurs années, en semestres et en trimestres |
| `13_profil.png` | Page d'un autre utilisateur, avec le bouton Suivre |

Quelques conseils pour un rendu propre :

- téléphone ou émulateur en français, sinon les dates et le calendrier s'affichent en anglais ;
- toutes les captures dans le même thème (clair ou sombre) et sur le même appareil ;
- barre d'état nettoyée avec le mode démo d'Android (heure fixe, batterie pleine, pas de notifications) ;
- pas de vraies adresses e-mail ni de vrais noms de profs.

S'il manque une capture, le script s'arrête sans rien générer et liste les fichiers absents.

# Règles R8 propres à l'app. Les bibliothèques (Compose, Firebase, Coil,
# kotlinx.serialization, Navigation) apportent les leurs.

# Les noms des constantes d'enum sont enregistrés tels quels dans Firestore
# et les SharedPreferences ("LEVEL_2_FEW_BLANKS", "COURSE"...) : ils ne doivent
# jamais être renommés, sinon les données déjà écrites ne se relisent plus.
-keepclassmembernames enum com.mpaitier.parcoeur.** {
    <fields>;
}

# Connexion Google : Credential Manager charge son implémentation Play
# Services par réflexion (règle donnée par la documentation Android).
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** {
  *;
}

# Rapports de plantage lisibles : numéros de ligne gardés, noms de fichiers masqués.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

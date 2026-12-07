# Premium IPTV Player (Android)

Lecteur IPTV premium pour Android (APK).

Inspiré de l’organisation et du design des captures fournies (fond sombre, accent rouge, gestion multi-playlists Xtream Codes + M3U).

## Fonctionnalités implémentées

- **Playlists**
  - Ajout Xtream Codes (URL serveur + username + password)
  - Ajout M3U / M3U8 par URL
  - Liste « Mes playlists », sélection de la playlist active
  - Stockage local sécurisé (mot de passe chiffré)

- **Télévision en direct**
  - Catégories
  - Liste des chaînes avec logos
  - Recherche
  - Lecture via ExoPlayer (Media3)

- **Films (VOD)**
  - Catégories
  - Grille d’affiches
  - Lecture

- **Séries**
  - Catégories
  - Grille d’affiches
  - (Détail saisons/épisodes à étendre)

- **Lecteur vidéo**
  - ExoPlayer (HLS / DASH / progressive)
  - Contrôles natifs

- **Architecture**
  - Kotlin + Jetpack Compose
  - MVVM léger + Repository
  - Room (playlists, favoris, historique)
  - Retrofit + OkHttp
  - Media3

## Structure du projet

```
PremiumIPTVPlayer/
├── app/
│   ├── src/main/java/com/premiumiptv/player/
│   │   ├── data/          # Room, API Xtream, M3U parser, repositories
│   │   ├── domain/        # Models
│   │   ├── player/        # MediaSession service
│   │   ├── ui/            # Compose screens + theme + navigation
│   │   └── util/
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── .github/workflows/android.yml   # Build APK on GitHub Actions
```

## Build local (Android Studio)

1. Ouvrir le dossier `PremiumIPTVPlayer` dans Android Studio (Giraffe / Hedgehog / plus récent).
2. Laisser Gradle synchroniser.
3. Build → Build Bundle(s) / APK(s) → Build APK(s).
4. Ou en ligne de commande :

```bash
./gradlew assembleDebug
# APK : app/build/outputs/apk/debug/app-debug.apk

./gradlew assembleRelease
# APK : app/build/outputs/apk/release/app-release-unsigned.apk
```

Pour un APK release signé, configurer `signingConfigs` dans `app/build.gradle.kts`.

## Build sur GitHub Actions

Le workflow `.github/workflows/android.yml` :

- Se déclenche sur push / pull_request sur `main`
- Compile l’APK debug
- Upload l’artefact `app-debug.apk`

Vous pouvez télécharger l’APK depuis l’onglet **Actions** → run → Artifacts.

## Notes importantes

- **Aucun compte / chaîne commerciale n’est inclus.** L’application est uniquement un lecteur qui utilise les sources fournies par l’utilisateur.
- Les mots de passe sont chiffrés localement (AES-GCM + EncryptedSharedPreferences prêt).
- `usesCleartextTraffic="true"` est activé pour supporter les serveurs HTTP (courant en IPTV). En production vous pouvez restreindre via network security config.
- EPG XMLTV, Catch-up, Multi-écran, Favoris complets, Continue Watching et sauvegarde/restauration sont prévus dans l’architecture et peuvent être ajoutés progressivement.

## Prochaines étapes recommandées

1. Écran détail Série (saisons → épisodes → lecture)
2. EPG (XMLTV parser + affichage now/next)
3. Favoris + Historique + Continue Watching (Room déjà prêt)
4. Sauvegarde / restauration des playlists (export JSON)
5. Lecteur externe (intent vers VLC / MX Player)
6. Signature release + GitHub Actions pour release APK signé

## Licence

Projet privé / usage personnel. Adaptez selon vos besoins.

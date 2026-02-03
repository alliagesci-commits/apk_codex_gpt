# Application de collecte de vetements a domicile (Pressing / Laverie)

Ce depot propose une base complete pour une application Android de collecte de vetements (pressing / laverie) avec backend REST, base de donnees locale et serveur, notifications email, et documentation API.

## Contenu

- `android-app/` : application Android (Kotlin, MVVM, Room, Material Design).
- `backend/` : API REST Ktor avec JWT.
- `docs/api/openapi.yaml` : documentation API.
- `docs/database.sql` : schema SQL de reference.
- `docs/emails/` : exemples d'emails client et pressing.

## Fonctionnalites couvertes

- Inscription / connexion client (nom, telephone, email).
- Demande de collecte avec geolocalisation et fallback adresse.
- Inventaire dynamique (type, quantite, traitement, commentaires).
- Historique des collectes et statut (en attente, collectee, en traitement, livree).
- Interface admin (liste, localisation, inventaire, statut).
- Notifications email (client + pressing).

## Installation backend (Ktor)

```bash
cd backend
./gradlew run
```

Le serveur ecoute sur `http://localhost:8080`.

### Variables a configurer

Dans `backend/src/main/kotlin/com/pressing/Application.kt`, remplacer la cle `JWT_SECRET` et connecter le service email (SMTP ou API). Le service email est simule par des logs console pour l'instant.

## Installation Android

```bash
cd android-app
./gradlew :app:assembleDebug
```

Ouvrir ensuite le projet dans Android Studio pour lancer l'application et brancher la base Room / l'API.

## Documentation API

Consultez `docs/api/openapi.yaml` pour les routes REST et les schemas.

## Emails d'exemple

Des exemples d'emails sont disponibles dans `docs/emails/`.

## Prochaines etapes conseillees

- Ajouter le module GPS et Google Maps.
- Integrer une base serveur persistante (PostgreSQL) et un service email reel.
- Ajouter le module Admin (tablette / web) pour mise a jour du statut.

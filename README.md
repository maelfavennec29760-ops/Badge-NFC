# Badge NFC — Pointeuse & contrôle d'accès

[![CI](https://github.com/maelfavennec29760-ops/Badge-NFC/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/maelfavennec29760-ops/Badge-NFC/actions/workflows/ci.yml)

Un système de badges NFC pour une usine : ouvrir les portes, pointer ses heures et tout suivre en direct depuis une interface web. **Si le serveur tombe, les portes continuent de s'ouvrir.**

Projet personnel réalisé avec un vrai lecteur NFC (ACR122U) et de vraies cartes MIFARE Classic.

**[Voir la présentation et la vidéo de démo](https://badge-nfc.maelfc.me)**

![Plan de l'usine : la porte 6 s'allume en vert après un passage autorisé](docs/captures/plan-usine.png)

## Fonctionnalités

- **Contrôle d'accès** : chaque rôle ouvre certaines zones, avec des exceptions possibles par salarié et une fermeture le dimanche.
- **Plan de l'usine en direct** : la porte s'allume en vert ou en rouge dès qu'un badge passe.
- **Pointeuse** : entrées et sorties, total par jour et par semaine, retards, heures supplémentaires, sorties oubliées, export CSV et Excel.
- **Gestion des badges** : l'encodage se lance depuis l'interface web et la passerelle écrit la carte. Un badge perdu ou volé se bloque en un clic.
- **Journal des accès** : chaque passage est enregistré, avec le motif en cas de refus.
- **Mode hors ligne** : la passerelle décide seule, garde les passages en attente et les renvoie au retour du serveur. Elle peut même remplacer un badge, avec un code PIN.

![Tableau de bord complet](docs/captures/tableau-de-bord.png)

| Journal des accès | Pointages |
|---|---|
| ![Journal filtré sur les refus](docs/captures/journal.png) | ![Pointages d'une semaine](docs/captures/pointages.png) |

## Architecture

```mermaid
flowchart LR
    carte([Carte NFC]) --> lecteur[Lecteur ACR122U]
    lecteur -->|USB| passerelle[Passerelle Java]
    passerelle <-->|REST + SSE| api[API Spring Boot]
    passerelle --- sqlite[(SQLite local)]
    api --- pg[(PostgreSQL)]
    web[Interface React] <-->|REST + SSE| api
```

| Dossier | Rôle | Technologies |
|---|---|---|
| `backend/` | API, règles d'accès, calcul des heures | Java 25, Spring Boot 4, PostgreSQL 17, Flyway |
| `frontend/` | Interface d'administration | React 19, TypeScript, Vite, Sass |
| `gateway/` | Lien entre le lecteur NFC et l'API | Java 25, Spring Boot 4, SQLite |
| `docs/` | [Modèle de données](docs/mcd.md), [tests de robustesse](docs/tests-robustesse.md) | |

## Installation

### Lancer l'application

Il faut seulement [Docker](https://www.docker.com/). Le lecteur NFC n'est pas nécessaire pour découvrir l'interface.

```bash
git clone https://github.com/maelfavennec29760-ops/Badge-NFC.git
cd Badge-NFC
cp .env.example .env
docker compose up -d --build
```

- Interface : http://localhost:3000
- Documentation de l'API (Swagger) : http://localhost:8080/swagger-ui.html

L'identifiant et le mot de passe sont ceux de `ADMIN_IDENTIFIANT` et `ADMIN_MOT_DE_PASSE` dans le `.env`.

Au premier démarrage, le profil `demo` charge une usine fictive : 14 salariés, 10 portes et trois semaines d'historique. Les valeurs de `.env.example` ne conviennent qu'à un essai en local.

### Brancher la passerelle (facultatif)

Il faut Java 25, un lecteur ACR122U et des cartes MIFARE Classic. La passerelle a été testée sous Windows.

1. Dans Swagger, se connecter avec `POST /api/auth/login`, puis créer une passerelle avec `POST /api/passerelles`. La clé d'API n'est affichée qu'une fois.
2. Créer le fichier `gateway/.env` :

```properties
PASSERELLE_URL_SERVEUR=http://localhost:8080
PASSERELLE_CLE_API=la-cle-recue
# La même valeur que dans le .env à la racine
BADGE_SECRET=change-me
# Protège l'encodage hors ligne
PASSERELLE_PIN=choisir-un-pin
```

3. La compiler et la lancer (sous Windows, remplacer `./mvnw` par `.\mvnw.cmd`) :

```bash
cd gateway
./mvnw package
java -jar target/gateway-0.0.1-SNAPSHOT.jar
```

## Choix techniques

**Un badge signé.** La carte contient un identifiant aléatoire et sa signature HMAC-SHA256. Un badge inventé est rejeté avant toute requête en base. Le serveur compare aussi l'UID de la puce : recopier le contenu d'un badge sur une autre carte ne suffit pas.

**Une passerelle séparée.** Le serveur n'a pas accès au port USB du lecteur. La passerelle fait le lien et s'authentifie avec sa propre clé d'API, dont seul le hachage est gardé en base.

**Un mode hors ligne.** La passerelle garde dans SQLite une copie des droits, mise à jour à chaque changement et chaque nuit. Chaque passage a un identifiant unique, ce qui évite les doublons au moment du renvoi.

**SSE plutôt que WebSocket.** Les événements vont dans un seul sens, du serveur vers l'écran ou la passerelle. SSE suffit et reste du simple HTTP.

**Des règles dans la base.** « Un seul badge actif par salarié » est garanti par un index unique partiel de PostgreSQL, même si deux demandes arrivent en même temps.

## Tests

- **45 tests** côté back : règles d'accès, signature, calcul des heures, purge des données et tests d'intégration de l'API.
- **Testcontainers** démarre un vrai PostgreSQL, car certaines règles reposent sur des index propres à cette base.
- **GitHub Actions** lance à chaque push les tests du back, le lint et le build du front, puis la compilation et le test de la passerelle.

```bash
cd backend
./mvnw verify   # Docker doit être lancé
```

## RGPD

| Données | Utilité |
|---|---|
| Nom, prénom, matricule, service, photo | Identifier le salarié |
| Passages aux portes | Sécurité des locaux |
| Pointages | Calcul du temps de travail |

- La carte ne contient aucun nom, seulement un identifiant aléatoire signé.
- L'interface, les photos et l'historique sont réservés aux administrateurs connectés. Pour fonctionner hors ligne, la passerelle garde aussi le nom des salariés et leurs droits.
- Chaque nuit, les passages de plus de 3 mois et les pointages de plus de 5 ans sont supprimés, d'après les durées indiquées par la CNIL. Elles se règlent dans `application.yaml`.

Tous les salariés du jeu de démo sont fictifs.

## Limites et évolutions

- **MIFARE Classic** est une technologie ancienne, dont la protection a été cassée. En production, il faudrait des cartes plus sûres, comme les DESFire.
- **La passerelle possède la clé de signature** pour fonctionner hors ligne : un poste volé obligerait à changer cette clé et à réencoder les badges.
- **À venir** : simulation de panne depuis le site et alerte de sécurité quand un salarié atteint une zone sensible sans avoir badgé à la zone précédente. L'alerte ne comparerait que les deux derniers passages, sans suivre les déplacements.
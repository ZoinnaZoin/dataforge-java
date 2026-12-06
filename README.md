# DataForge

[![CI](https://github.com/ZoinnaZoin/dataforge-java/actions/workflows/ci.yml/badge.svg)](https://github.com/ZoinnaZoin/dataforge-java/actions/workflows/ci.yml)

Application Java en ligne de commande pour analyser des données de la **Coupe du monde de football** (éditions, matchs, meilleurs buteurs) à partir de fichiers CSV. L'accès aux fonctionnalités dépend d'un **système de licences** (Trial, Standard, Premium) avec gestion des utilisateurs et des organisations (multi-tenant).

Projet réalisé en binôme, avec [@stefanvbn](https://github.com/stefanvbn).

## Fonctionnalités

- **Authentification** : inscription, connexion et rôles utilisateurs
- **Licences** :
  - *Trial* : 10 traitements par jour, fichier des matchs uniquement, filtrage par année
  - *Standard* : statistiques complètes
  - *Premium* : agrégation de l'ensemble des données et traitement par lot (batch)
- **Validation des licences** : date d'expiration, limite d'utilisation, nombre d'utilisateurs par organisation
- **Persistance** en JSON (licences stockées encodées en Base64)
- **Journalisation** configurable et suivi de l'utilisation

## Architecture

Le code est organisé en quatre packages :

| Package | Rôle |
|---|---|
| `client` | Interface CLI pilotée par une machine à états |
| `core` | Lecture des CSV et traitements |
| `license` | Utilisateurs, organisations, licences et validation |
| `shared` | Objets de données communs |

Patrons de conception utilisés : **State** (navigation dans le CLI), **Strategy** (traitements et règles de validation), **Facade** (`DataProcessorFacade`), **Observer** (logs et suivi d'utilisation), **Factory** (création des licences), **Singleton** (configuration et logger), **Repository** (persistance).

Le dossier `documents/` contient le dossier de conception et le diagramme UML.

## Stack

Java 23, Maven, Gson, JUnit 5, Mockito. Intégration continue avec GitHub Actions (compilation, tests, construction du JAR).

## Lancer le projet

Prérequis : JDK 23 et Maven.

```bash
mvn package
java -jar target/DataForge-jar-with-dependencies.jar
```

Lancer les tests :

```bash
mvn test
```

La configuration (chemins des CSV et des fichiers de stockage, niveau de log) se trouve dans `config/app.properties`.

## Limites connues

DataForge est un projet pédagogique : plusieurs choix de sécurité seraient à revoir avant un usage réel.

- **Mots de passe stockés en clair.** `AuthService` compare directement le mot de passe saisi au champ `passwordHash` du fichier des utilisateurs. Il faudrait les hacher avec un algorithme lent et salé (Argon2, bcrypt ou scrypt) et comparer les empreintes.
- **Licences encodées, pas chiffrées.** Malgré son nom, `EncryptedJsonLicenseRepository` encode le fichier en Base64, ce qui ne protège pas son contenu. Il faudrait un chiffrement authentifié (par exemple AES-GCM) avec une clé gardée hors du dépôt.
- **Sessions en mémoire.** Les sessions actives sont gardées dans un `HashSet` : elles disparaissent à l'arrêt de l'application et n'expirent jamais d'elles-mêmes.

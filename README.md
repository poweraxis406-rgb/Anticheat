# AmethysteAntiCheat

Base indépendante pour Paper 1.21.11 / Java 21 / PacketEvents 2.15.1.

## État de cette première base

Cette version est volontairement **TEST / observation uniquement** :
- PacketEvents intercepte les paquets entrants et mesure leur volume par joueur et par seconde.
- Un résumé WARNING/CRITICAL est écrit dans la console.
- Un webhook Discord facultatif envoie les alertes hors du thread serveur.
- Le listener Bukkit collecte éventuellement des échantillons de déplacement.
- Aucun paquet n'est annulé, aucun déplacement n'est corrigé et aucune sanction n'est appliquée.

Le seuil de paquets est un signal de télémétrie, pas une preuve de cheat. Une rafale peut être causée par la latence, les versions ou des différences de protocole.

## Dépendances serveur

Installer sur le serveur :
1. Paper 1.21.11 avec Java 21.
2. PacketEvents 2.15.1 (plugin serveur).

PacketEvents est une dépendance externe déclarée dans `plugin.yml` et n'est pas embarquée dans le JAR.

## Compilation

Depuis le dossier du projet :

```bash
mvn clean package
```

Le JAR sera créé dans `target/amethyste-anticheat-0.1.0-SNAPSHOT.jar`.

## Installation

Copier le JAR dans `plugins/`, vérifier que PacketEvents est installé, puis redémarrer le serveur.

Commandes :
- `/aac status`
- `/aac reload`

Permission : `amethysteac.admin` (OP par défaut).

## Discord

Dans `plugins/AmethysteAntiCheat/config.yml` :
- `discord.enabled: true`
- `discord.webhook-url: "..."`

Traiter l'URL du webhook comme un secret : ne pas la publier, ne pas la committer et la régénérer si elle fuite.

## Architecture cible

1. Packet ingestion / normalisation
2. Player state + historique des événements serveur
3. Validation des paquets et séquences
4. Modèle de mouvement / collisions
5. Checks indépendants (rate, protocol, movement, physics, input, server-state)
6. Décision multi-signaux
7. Correction contrôlée, puis seulement après tests

## Limites connues

Ce dépôt est un **squelette de départ**, pas un anti-cheat prêt pour la production. La détection de Fly/Speed/Step/Anti-KB, la validation des confirmations de téléportation, la simulation de collision et le blocage contrôlé ne sont pas encore implémentés. Ils doivent être ajoutés et testés séparément, sans assimiler un simple dépassement de seuil à une triche.


## Compilation automatique sur GitHub

Le workflow `.github/workflows/maven.yml` compile le projet avec Java 21 à chaque push ou pull request vers `main` / `master`.

Pour récupérer le JAR :
1. Ouvrir l'onglet **Actions** du dépôt GitHub.
2. Ouvrir l'exécution la plus récente du workflow **Maven build**.
3. Télécharger l'artefact `AmethysteAntiCheat-<commit>` dans **Artifacts**.

Le workflow confirme la compilation Maven, mais ne remplace pas les tests sur un vrai serveur Paper 1.21.11 avec PacketEvents.

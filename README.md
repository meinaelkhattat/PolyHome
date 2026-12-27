# PolyHome

Application Android de domotique réalisée dans le cadre du module Programmation mobile (Polytech Dijon).
Elle permet de créer un compte, de se connecter et de piloter les équipements d'une maison connectée (volets, porte de garage, lumières) grâce à l'API PolyHome.

## Binôme

| Membre | Partie réalisée |
|---|---|
| Meina EL KHATTAT | Mise en place du projet, compte utilisateur (création de compte, connexion, mémorisation du token, déconnexion) |
| Ahmad ITANI | Maison et périphériques (liste des périphériques, envoi des commandes) |

## Lancer le projet

1. Cloner le dépôt : `git clone https://github.com/meinaelkhattat/PolyHome.git`
2. Ouvrir le dossier dans Android Studio et attendre la fin de la synchronisation Gradle.
3. Brancher un téléphone Android (version 7.1 minimum) avec le débogage USB activé, ou lancer un émulateur.
4. Cliquer sur Run.

## Fonctionnalités

### Compte utilisateur
- Création d'un compte (login et mot de passe), avec un message adapté si le login est déjà utilisé ou si un champ est vide.
- Connexion avec récupération du token d'authentification.
- Mémorisation du token sur le téléphone : l'utilisateur reste connecté quand il relance l'application.
- Déconnexion : le token est supprimé et l'utilisateur revient à l'écran de connexion.

### Maison et périphériques
- [À compléter]

## Organisation du code

| Fichier | Rôle |
|---|---|
| `LoginActivity` | Écran de connexion (écran de lancement) |
| `RegisterActivity` | Écran de création de compte |
| `DevicesActivity` | Écran d'accueil : liste des périphériques et déconnexion |
| `TokenStorage` | Enregistrement, lecture et suppression du token (DataStore) |
| `Api` | Envoi des requêtes HTTP vers l'API |
| `LoginData`, `RegisterData`, `TokenData` | Données envoyées et reçues lors de la connexion et de l'inscription |
| [À compléter] | |

## Remarque

Pour que la liste des périphériques s'affiche, la maison doit être ouverte dans un navigateur :
`https://polyhome.lesmoulinsdudev.com?houseId=<houseId>`

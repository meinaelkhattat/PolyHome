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
- Récupération de la maison dont l'utilisateur est propriétaire, et affichage de son numéro.
- Liste des périphériques de la maison avec leur nom, leur type (volet roulant, porte de garage, lumière) et leur état (ouverture en pourcentage, allumé ou éteint).
- Envoi d'une commande : un appui sur un périphérique affiche ses commandes disponibles (ouvrir, fermer, arrêter, allumer, éteindre). La liste est rechargée après l'envoi.
- Bouton Actualiser pour recharger la liste sans se reconnecter.
- Message d'aide quand la liste est vide, avec l'adresse de la maison à ouvrir dans un navigateur.
- Si le token n'est plus valable (code 403), l'utilisateur est prévenu et revient à l'écran de connexion.

## Organisation du code

| Fichier | Rôle |
|---|---|
| `LoginActivity` | Écran de connexion (écran de lancement) |
| `RegisterActivity` | Écran de création de compte |
| `DevicesActivity` | Écran d'accueil : liste des périphériques et déconnexion |
| `TokenStorage` | Enregistrement, lecture et suppression du token (DataStore) |
| `Api` | Envoi des requêtes HTTP vers l'API |
| `LoginData`, `RegisterData`, `TokenData` | Données envoyées et reçues lors de la connexion et de l'inscription |
| `DeviceAdapter` | Adaptateur de la liste : affiche le nom, le type et l'état de chaque périphérique |
| `HouseData`, `DeviceData`, `DevicesData`, `CommandData` | Données reçues et envoyées pour la maison, les périphériques et les commandes |
| `device_list_item.xml` | Layout d'une ligne de la liste des périphériques |

## Remarque

Pour que la liste des périphériques s'affiche, la maison doit être ouverte dans un navigateur :
`https://polyhome.lesmoulinsdudev.com?houseId=<houseId>`

Le numéro de la maison (`houseId`) est affiché en haut de l'écran des périphériques.
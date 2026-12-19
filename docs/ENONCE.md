# Exercice : système de réservation de trains

## Contexte et objectif

Une compagnie ferroviaire fictive dessert plusieurs villes marocaines. Concevez une application console en Java SE 21 permettant de rechercher des voyages et de réserver des places. Les tarifs sont fictifs et exprimés en MAD. Votre programme doit rester compréhensible pour une personne débutant en programmation orientée objet et fonctionner sans bibliothèque externe, Maven ou Gradle.

## Travail demandé

1. Modélisez les clients et les administrateurs. Permettez l'inscription, la connexion, la modification du profil et du mot de passe ainsi que la désactivation des comptes. Refusez les adresses électroniques déjà utilisées. Utilisez PBKDF2, un sel aléatoire par compte et les API standard pour conserver les mots de passe sans les enregistrer en clair.
2. Modélisez les gares (identifiant, nom, ville et adresse). Permettez leur ajout, leur modification, leur recherche et leur affichage. Interdisez la suppression d'une gare utilisée par un trajet.
3. Modélisez les trains de types TGV, INTERVILLES et REGIONAL, et leurs états EN_SERVICE, EN_MAINTENANCE et HORS_SERVICE. Ajoutez des wagons de première ou deuxième classe et numérotez leurs places à partir de 1. Calculez la capacité totale et affichez un plan des places.
4. Distinguez le trajet, liaison entre deux gares différentes, du voyage qui associe ce trajet à un train et à des dates et heures de départ et d'arrivée. Utilisez les types de l'API Java Time. Refusez les horaires invalides, les trains indisponibles et les chevauchements pour un même train. Définissez des prix strictement positifs par classe.
5. Proposez une recherche par gares, date, classe, prix maximal et heure de départ, avec tri par prix, durée ou heure. Présentez les résultats dans un tableau, y compris lorsqu'aucun voyage ne correspond.
6. Permettez à un client de choisir un voyage, un wagon et une place, puis de créer une réservation avec une référence unique et une échéance. Les réservations en attente non expirées et les réservations confirmées occupent la place uniquement pour le voyage considéré. Refusez une réservation passée, une double réservation et une réservation sur un voyage annulé.
7. Permettez la modification et l'annulation de ses propres réservations. Conservez l'ancienne place si la nouvelle est indisponible. Une annulation ou une expiration libère la place ; interdisez une seconde annulation. Vérifiez les échéances au démarrage et avant toute opération dépendant des disponibilités.
8. Simulez les paiements par carte, espèces ou portefeuille virtuel sans collecter de données bancaires. Utilisez BigDecimal et conservez les transactions acceptées ou refusées. Un refus ne confirme pas la réservation. Simulez au plus un remboursement par paiement accepté.
9. Après confirmation seulement, affichez et exportez un billet TXT indiquant sa référence, le voyageur, le train, les gares, les dates et heures, le wagon, la place, la classe, le prix et le statut.
10. Pour un voyage complet, créez une liste d'attente FIFO avec Queue et ArrayDeque, sans doublons. Lorsqu'une place est libérée, attribuez une réservation temporaire au premier client éligible pour le voyage et la classe, en conservant l'ordre des autres clients. Si cette réservation expire, passez au suivant.
11. Simulez deux clients demandant simultanément une même place. Écrivez une démonstration avec Thread et Runnable, puis ExecutorService et un départ commun. Placez la vérification et la création dans une même section synchronized sur un objet partagé. Vérifiez qu'un seul client réussit et expliquez les limites de cette protection dans une seule JVM.
12. Calculez les nombres de clients, trains, voyages, réservations, confirmations et annulations, les encaissements, remboursements et recettes nettes, les taux de remplissage par voyage, le trajet le plus réservé et le client le plus actif. Exportez le rapport en TXT ; gérez une capacité nulle.
13. Enregistrez les données locales en UTF-8 dans des fichiers lisibles, rechargez les relations et l'ordre des files et sauvegardez après les modifications importantes. Prévoyez les fichiers manquants et vides. Écrivez dans un fichier temporaire avant remplacement et n'écrasez jamais les données valides après une erreur de lecture. Les identifiants ne doivent pas être réutilisés après suppression ou redémarrage.
14. Réalisez les menus principal, client et administrateur en français avec Scanner. Chaque option affichée doit fonctionner ; une saisie incorrecte doit être signalée sans fermer l'application. Les services contrôlent eux-mêmes les droits et règles métier.

## Règles métier à vérifier

RG01 identifiants utilisateurs uniques ; RG02 e-mails uniques ; RG03 gares distinctes ; RG04 arrivée après départ ; RG05 réservation future ; RG06 place unique par voyage ; RG07 train en maintenance non programmable ; RG08 capacité respectée ; RG09 accès limité aux réservations du client ; RG10 gestion du réseau réservée aux administrateurs ; RG11 annulation libérant la place ; RG12 expiration libérant la place ; RG13 paiement refusé sans confirmation ; RG14 billet réservé aux réservations confirmées ; RG15 prix positif ; RG16 pas de double annulation ; RG17 voyage annulé non réservable ; RG18 pas de chevauchement d'un train ; RG19 place réutilisable sur des voyages différents ; RG20 pas de double remboursement ; RG21 persistance ; RG22 identifiants non réutilisés.

## Données et tests

Initialisez une seule fois des données fictives : un administrateur, cinq clients, neuf gares marocaines, cinq trains avec plusieurs wagons, dix trajets, vingt voyages futurs calculés depuis la date d'initialisation et quelques réservations. Documentez les accès de démonstration.

Écrivez des tests autonomes en Java pur, exécutables par `main`, dans des dossiers temporaires. Couvrez la création des comptes, les doublons et connexions, les capacités, les conflits d'horaires, la recherche, le cycle des réservations, les paiements et remboursements, la liste d'attente, la persistance et le redémarrage, les statistiques, les droits, les erreurs de saisie et la concurrence. Distinguez les résultats attendus des résultats réellement observés.

## Livrables et progression

Fournissez le code compilable avec `javac` et exécutable avec `java` ou IntelliJ IDEA, une documentation en français (cahier des charges, exigences, règles, architecture, UML Mermaid, feuille de route, explication des classes et concepts, concurrence, tests et vingt exercices progressifs), et un README expliquant l'installation et l'utilisation.

Progressez dans l'ordre : analyse, structure, modèle, collections, comptes, réseau, voyages, réservations, paiements et billets, file d'attente, fichiers, console, concurrence, statistiques, tests, documentation et publication. Vérifiez la compilation et les tests avant de publier. Expliquez comment reconstruire une première version en mémoire, ajouter la persistance puis reproduire et corriger le conflit concurrent.

### Questions de réflexion

- Pourquoi la disponibilité dépend-elle du voyage et non seulement de la place physique ?
- Quelles opérations doivent être protégées ensemble pour éviter une double réservation ?
- Comment préserver la réservation initiale si une modification échoue ?
- Comment conserver l'ordre FIFO et les identifiants après un redémarrage ?
- Pourquoi un verrou Java unique ne protège-t-il pas deux processus distincts ?

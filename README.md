# TrainReservationSystem — travail en cours

Application pédagogique de réservation de trains en Java 21, actuellement **incomplète**. L'énoncé est disponible dans [docs/ENONCE.md](docs/ENONCE.md) et le cahier d'origine dans [docs/Exercice_Reservation_Trains_Java.pdf](docs/Exercice_Reservation_Trains_Java.pdf).

Les composants présents couvrent notamment les comptes et les mots de passe PBKDF2, les trains, les voyages, les réservations en mémoire, les paiements simulés, une liste d'attente en mémoire et une démonstration de concurrence. Une première console permet de tester une partie du parcours. La persistance, les données de démonstration complètes et diverses fonctions et vérifications restent à développer. Ne pas utiliser ce code pour des réservations ou des paiements réels.

## Compiler et exécuter les tests sous PowerShell

Depuis la racine du projet avec un JDK 21 installé :

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = @(Get-ChildItem src\main\java, tests -Filter *.java -Recurse | ForEach-Object { $_.FullName })
javac -encoding UTF-8 -d out $sources
foreach ($test in @('TestReservations', 'TestUtilisateurs', 'TestVoyages', 'TestFichiers', 'TestPaiements', 'TestBillets', 'TestAttente', 'TestStatistiques', 'TestReseau', 'TestConsole')) { java -cp out $test }
```

Pour lancer la console de démonstration après compilation :

```powershell
java -cp out fr.train.console.ApplicationConsole
```

Le compte administrateur fictif est `admin@example.test`, mot de passe `demo1234`. Créez un compte client depuis le menu pour réserver. La recherche accepte des filtres facultatifs ; choisissez une classe pour filtrer ou trier par prix. Les billets confirmés peuvent être exportés en TXT. Une réservation payée peut changer de place seulement si son tarif reste identique. Les paiements et remboursements sont fictifs ; le résultat du paiement est choisi pendant la simulation. Le remboursement ne modifie pas la réservation. Aucune donnée ne survit à la fermeture.

L'administrateur peut gérer les gares, ajouter des trajets et des trains, puis programmer des voyages. Le client peut rejoindre la liste d'attente pour une classe complète, consulter ses inscriptions et s'en retirer, consulter ses paiements et simuler un remboursement. Ces fonctions restent limitées au fonctionnement en mémoire ; la persistance et certaines fonctions administrateur restent à développer.

Depuis son menu, l'administrateur peut aussi exporter le rapport de statistiques en fichier TXT UTF-8. Le chemin choisi remplace le fichier s'il existe déjà ; les dossiers nécessaires sont créés automatiquement.

L'administrateur peut consulter les comptes et désactiver un compte par son adresse e-mail. Un compte désactivé ne peut plus se connecter.
Il peut ajouter des wagons aux trains existants, en indiquant leur numéro, classe et capacité ; les voyages utilisant ce train voient sa capacité actualisée.
Il peut aussi modifier l'état d'un train. Un train indisponible ne peut pas être affecté à un nouveau voyage ; les voyages déjà programmés ne sont pas modifiés automatiquement.
La liste des réservations affiche le prix et, pour une réservation en attente, son échéance. Le billet confirmé indique l'identifiant du voyage.

Le plan affiche les places libres et occupées pour un voyage, après vérification des expirations. Un client connecté peut modifier son nom, son adresse e-mail et son mot de passe. Les disponibilités sont un instantané et peuvent changer avant la réservation.

Pour la démonstration indépendante de concurrence :

```powershell
java -cp out fr.train.demo.DemonstrationConcurrence
```

Les résultats et les scénarios qui restent à vérifier sont décrits dans [docs/TESTS.md](docs/TESTS.md). Le détail du verrou est expliqué dans [docs/MULTITHREADING.md](docs/MULTITHREADING.md).

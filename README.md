# TrainReservationSystem — travail en cours

Application pédagogique de réservation de trains en Java 21, actuellement **incomplète**. L'énoncé est disponible dans [docs/ENONCE.md](docs/ENONCE.md) et le cahier d'origine dans [docs/Exercice_Reservation_Trains_Java.pdf](docs/Exercice_Reservation_Trains_Java.pdf).

Les composants présents couvrent notamment les comptes et les mots de passe PBKDF2, les trains, les voyages, les réservations en mémoire, les paiements simulés, une liste d'attente en mémoire et une démonstration de concurrence. Ils ne constituent pas encore une application utilisable de bout en bout : l'interface console, la persistance complète, les données de démonstration et diverses fonctions et vérifications restent à développer. Ne pas utiliser ce code pour des réservations ou des paiements réels.

## Compiler et exécuter les tests sous PowerShell

Depuis la racine du projet avec un JDK 21 installé :

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = @(Get-ChildItem src\main\java, tests -Filter *.java -Recurse | ForEach-Object { $_.FullName })
javac -encoding UTF-8 -d out $sources
foreach ($test in @('TestReservations', 'TestUtilisateurs', 'TestVoyages', 'TestFichiers', 'TestPaiements', 'TestAttente', 'TestStatistiques', 'TestReseau')) { java -cp out $test }
```

Pour la démonstration indépendante de concurrence :

```powershell
java -cp out fr.train.demo.DemonstrationConcurrence
```

Les résultats et les scénarios qui restent à vérifier sont décrits dans [docs/TESTS.md](docs/TESTS.md). Le détail du verrou est expliqué dans [docs/MULTITHREADING.md](docs/MULTITHREADING.md).

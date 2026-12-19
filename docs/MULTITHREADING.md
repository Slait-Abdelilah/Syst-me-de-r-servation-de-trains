# Réservation concurrente

Un thread est un chemin d'exécution indépendant dans un programme. Deux clients peuvent demander la même place presque simultanément. Si chacun vérifie séparément que la place est libre avant de l'enregistrer, les deux vérifications peuvent réussir : c'est une condition de concurrence.

Le service emploie `synchronized` sur la méthode `reserver`. Tous les appels sur **la même instance** prennent le même verrou. Le premier thread vérifie puis ajoute sa réservation avant de rendre le verrou ; le second voit ensuite la place occupée et reçoit un refus. Une place du même wagon reste disponible sur un voyage différent.

La démonstration `fr.train.demo.DemonstrationConcurrence` utilise d'abord `Thread` et `Runnable`, puis un `ExecutorService`. Un `CountDownLatch` donne un signal de départ commun. Le gagnant peut changer d'une exécution à l'autre.

Cette protection est limitée aux appels partageant la même instance dans une JVM. Elle ne synchronise pas deux instances distinctes, deux processus ou deux ordinateurs, et ne constitue pas une transaction sur des fichiers partagés.

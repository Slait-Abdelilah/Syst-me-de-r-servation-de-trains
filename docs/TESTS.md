# Tests

Les tests sont exécutables avec Java 21 et ne nécessitent aucune bibliothèque externe. Le projet est en cours de développement : les scénarios non indiqués comme exécutés ci-dessous ne sont pas encore couverts.

## Exécution observée

Le 19 décembre 2026, la compilation de tous les fichiers Java présents puis l'exécution de `TestReservations` ont réussi (code de sortie 0). La suite vérifie une capacité de 50 places, l'occupation d'une place, la conservation de la place initiale lors d'une modification refusée, le contrôle du propriétaire, la double annulation, une modification réussie et deux demandes concurrentes pour une place unique.

Les suites `TestUtilisateurs`, `TestVoyages`, `TestFichiers`, `TestPaiements` et `TestAttente` ont également été exécutées avec un code de sortie 0. Elles couvrent notamment l'unicité des e-mails, PBKDF2, les droits de programmation, les conflits d'horaires, le filtre de prix, la lecture et l'écriture UTF-8, le paiement fictif, le remboursement unique et l'ordre de la liste d'attente en mémoire.

## Non encore exécuté

La persistance intégrée des objets et le rechargement après redémarrage ainsi que certains scénarios de bout en bout ne sont pas encore testés. L'exécution ci-dessus ne valide pas l'application complète.

## Statistiques

La suite `TestStatistiques` vérifie les compteurs, les montants encaissés et remboursés, les recettes nettes, les classements, le taux de remplissage, une capacité nulle, les droits administrateur et l'export UTF-8. Les classements comptent toutes les réservations, y compris annulées ou expirées ; en cas d'égalité, l'identifiant alphabétiquement premier est retenu. Les confirmations correspondent au statut actuel, pas à un historique d'événements. Les rapports utilisent les listes fournies en mémoire et ne sont pas encore intégrés à une interface ni à la persistance.

## Réseau

La suite `TestReseau` vérifie les droits administrateur, l'unicité des identifiants, la recherche, la modification d'une gare référencée, la suppression interdite d'une gare utilisée et la gestion des trains et trajets. Le réseau reste en mémoire : les identifiants supprimés ne sont pas réutilisés pendant la vie du service, mais ne sont pas encore conservés après redémarrage. La programmation des voyages n'est pas encore reliée au catalogue du réseau.

## Console

`TestConsole` vérifie les choix incorrects, l'inscription, la connexion, une saisie numérique invalide, la réservation, le rapport administrateur, la recherche filtrée, l'absence de résultat, une date invalide et la fin de saisie. La confirmation d'un paiement, la modification et l'export d'un billet dans la console ne sont pas encore couverts par ce test. `TestPaiements` vérifie qu'une réservation payée ne change pas de tarif lors d'une modification de place.

Les tests vérifient aussi le plan des places avant et après réservation, annulation et modification, la séparation des disponibilités par voyage, la modification du profil, le refus d'un ancien mot de passe incorrect et la reconnexion avec les nouveaux identifiants.

La console est également testée pour la gestion des gares, trajets et trains, la programmation d'un voyage et les conflits d'horaires, ainsi que l'inscription en liste d'attente pour une classe complète. Le service de paiement est testé séparément pour les refus et les remboursements ; ces opérations ne sont pas encore couvertes de bout en bout depuis la console.

La consultation et le retrait des inscriptions en attente sont testés au niveau du service et de la console : absence d'inscription, retrait répété, séparation des listes et conservation de l'ordre FIFO des autres clients.

La console teste également l'export du rapport administrateur : chemin vide, erreur d'écriture et contenu du fichier UTF-8 généré.

La suite `TestBillets` vérifie l'accès au billet confirmé, le refus pour un autre client ou une réservation non confirmée, son contenu et son export UTF-8.

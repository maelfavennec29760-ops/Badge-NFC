# Tests de robustesse de la passerelle

Tests manuels réalisés le 18 décembre 2026 avec le lecteur ACR122U, à reprendre dans le README (tâche 56).

| Situation | Comportement attendu et observé |
|---|---|
| Carte bancaire (non MIFARE) posée sur le lecteur | Plus de plantage : refus « Badge inconnu » (`SIGNATURE_INVALIDE`), inscrit au journal des accès |
| Carte retirée pendant l'écriture d'un badge | « Carte retirée trop tôt », LED rouge, aucun badge créé en base |
| Aucune carte posée dans les 30 s d'un encodage | Encodage abandonné, la page web affiche « Encodage échoué : Aucune carte posée » |
| Serveur arrêté pendant un encodage | Carte écrite mais non enregistrée : elle reste inerte (« Badge inconnu » aux portes) |
| Serveur redémarré | La passerelle se réabonne toute seule au flux en 5 s, sans redémarrer |
| Flux SSE coupé en pleine lecture | `UncheckedIOException` attrapée, reconnexion toutes les 5 s jusqu'au retour du serveur |
| Serveur injoignable au démarrage de la passerelle | Nouvel essai toutes les 5 s (`ConnectException`), puis abonnement automatique |
| Demande d'encodage remplacée (l'admin reclique) | Le résultat de l'ancienne demande est refusé (404), seule la dernière compte |

Language: French

*** Settings ***
# "Language: French" (première ligne ci-dessus, voir le guide) autorise les mots
# Étant donné / Quand / Alors / Et / Mais devant les mots-clés : Robot les ignore à l'exécution,
# ils servent seulement à rendre le test lisible comme une phrase du backlog.
Documentation     Tests d'acceptation de l'API, écrits avec les critères Given/When/Then du backlog.
Resource          ressources/collector.resource
# Étiquette mise sur TOUS les tests de ce fichier (en plus des [Tags] de chaque test).
Test Tags         api

*** Test Cases ***
Une annonce propre est publiée
    [Tags]    US-01
    Étant donné l'annonce de démonstration "Marie"
    Quand l'annonce est envoyée à l'API
    Alors l'API répond 201
    Et le statut de l'article est PUBLIE
    Et il n'y a pas de motif
    Et l'article est visible dans la liste publique

Une annonce avec un téléphone est rejetée
    [Tags]    US-03
    Étant donné l'annonce de démonstration "Paul"
    Quand l'annonce est envoyée à l'API
    Alors l'API répond 201
    Et le statut de l'article est REJETE
    Et le motif est "coordonnées interdites"
    Et l'article n'est pas visible dans la liste publique

Une annonce rejetée n'est pas consultable en détail
    [Tags]    US-06
    Étant donné l'annonce de démonstration "Paul"
    Quand l'annonce est envoyée à l'API
    Alors le détail de l'article répond 404

Une annonce à un prix aberrant reste en attente
    [Tags]    US-05
    Étant donné l'annonce de démonstration "Julie"
    Quand l'annonce est envoyée à l'API
    Alors l'API répond 201
    Et le statut de l'article est EN_ATTENTE
    Et le motif est "prix à vérifier"
    Et l'article n'est pas visible dans la liste publique

Une annonce mal remplie est refusée avec la liste des erreurs
    [Tags]    US-01
    Étant donné l'annonce de démonstration "Invalide"
    Quand l'annonce est envoyée à l'API
    Alors l'API répond 400
    Et les erreurs portent sur les champs titre, description et prix
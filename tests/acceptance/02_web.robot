Language: French

*** Settings ***
Documentation     Tests d'acceptation de la page web (US-09), écrits comme des scénarios métier.
Resource          ressources/collector.resource
Test Tags         web    US-09
Suite Setup       Ouvrir le navigateur
Suite Teardown    Close All Browsers
Test Teardown     Capture Page Screenshot

*** Test Cases ***
Marie met en vente une carte et la voit publiée
    [Tags]    US-01
    Étant donné que la page de mise en vente est ouverte
    Quand le formulaire est rempli avec l'annonce "Marie"
    Et l'annonce est mise en vente
    Alors la page affiche le statut PUBLIE
    Et "Mes annonces" montre le statut PUBLIE

Paul donne son téléphone et son annonce est rejetée
    [Tags]    US-03
    Étant donné que la page de mise en vente est ouverte
    Quand le formulaire est rempli avec l'annonce "Paul"
    Et l'annonce est mise en vente
    Alors la page affiche le statut REJETE
    Et le message contient "coordonnées interdites"
    Et "Mes annonces" montre le statut REJETE

Julie vend une montre à 75 000 € qui attend une vérification
    [Tags]    US-05
    Étant donné que la page de mise en vente est ouverte
    Quand le formulaire est rempli avec l'annonce "Julie"
    Et l'annonce est mise en vente
    Alors la page affiche le statut EN_ATTENTE
    Et le message contient "prix à vérifier"
    Et "Mes annonces" montre le statut EN_ATTENTE

Un formulaire mal rempli affiche les erreurs sous les champs
    [Tags]    US-01
    Étant donné que la page de mise en vente est ouverte
    Quand le formulaire est rempli avec l'annonce "Invalide"
    Et l'annonce est mise en vente
    Alors la page affiche le statut INVALIDE
    Et un message d'erreur s'affiche sous le champ titre
    Et un message d'erreur s'affiche sous le champ prix
    Et "Mes annonces" reste vide
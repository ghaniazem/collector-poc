*** Settings ***
# Phrase affichée en haut du rapport : à quoi sert ce fichier.
Documentation     Test de fumée : les deux services répondent et la page s'ouvre.
# Bibliothèque pour appeler une API (mots-clés GET, POST...).
Library           RequestsLibrary
# Bibliothèque pour piloter le navigateur (Open Browser, Click Button...).
Library           SeleniumLibrary

*** Variables ***
# Les adresses des services. Ce sont des variables, pas des valeurs écrites dans chaque test :
# plus tard, on visera Azure avec  --variable URL_ARTICLE:https://...  sans toucher au fichier.
${URL_ARTICLE}       http://localhost:8080
${URL_MODERATION}    http://localhost:8081
# "chrome" = fenêtre visible (pour voir ce que fait Robot).
# "headlesschrome" = sans fenêtre (pour la CI). On changera avec --variable NAVIGATEUR:headlesschrome
${NAVIGATEUR}        chrome

*** Test Cases ***
article-service est en bonne santé
    # GET sur l'URL de santé fournie par Spring Boot Actuator.
    # expected_status=200 : le test échoue tout de suite si la réponse n'est pas 200.
    # ${reponse}= : on range la réponse dans une variable pour l'examiner ensuite.
    ${reponse}=    GET    ${URL_ARTICLE}/actuator/health    expected_status=200
    # ${reponse.json()} transforme le texte JSON en dictionnaire ; [status] lit le champ "status".
    Should Be Equal    ${reponse.json()}[status]    UP

moderation-service est en bonne santé
    # Même vérification pour le deuxième service (port 8081).
    ${reponse}=    GET    ${URL_MODERATION}/actuator/health    expected_status=200
    Should Be Equal    ${reponse.json()}[status]    UP

La page de mise en vente s'ouvre
    # Ouvre Chrome sur la page d'accueil d'article-service (le fichier static/index.html).
    Open Browser    ${URL_ARTICLE}    ${NAVIGATEUR}
    # Lit le titre de l'onglet et vérifie qu'il contient "Collector".
    ${titre}=    Get Title
    Should Contain    ${titre}    Collector
    # Vérifie que le bouton d'envoi existe, grâce à son id stable (préparé à l'étape 4, morceau 5).
    Page Should Contain Element    id:bouton-envoyer
    # [Teardown] = "quoi qu'il arrive, même si le test échoue, ferme le navigateur".
    # Sans ça, chaque test raté laisserait une fenêtre Chrome ouverte.
    [Teardown]    Close Browser
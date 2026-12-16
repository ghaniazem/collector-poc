*** Settings ***
# Ce fichier pilote un VRAI Chrome : Robot clique sur les boutons de la page comme le ferait
# une vendeuse, puis lit ce qui s'affiche. Il complète 01_api.robot (US-09 : la page web).
Documentation     Tests d'acceptation de la page web : les 4 scénarios rejoués par Robot dans Chrome.
Library           SeleniumLibrary
# Suite Setup : exécuté UNE fois, avant le premier test du fichier (on ouvre Chrome une seule fois).
Suite Setup       Ouvrir la page de mise en vente
# Suite Teardown : exécuté UNE fois à la fin, même si des tests ont échoué.
Suite Teardown    Close All Browsers
# Test Setup : exécuté avant CHAQUE test. On recharge la page pour repartir d'un écran propre.
Test Setup        Recharger la page
# Test Teardown : après CHAQUE test, une photo de l'écran, rangée dans le rapport (log.html).
Test Teardown     Capture Page Screenshot

*** Variables ***
${URL_ARTICLE}    http://localhost:8080
# chrome = fenêtre visible. Pour la CI : --variable NAVIGATEUR:headlesschrome
${NAVIGATEUR}     chrome
# Pause entre chaque action Selenium, pour que tes yeux suivent ce que fait Robot.
# 0.5 s = démonstration. Pour aller vite : --variable VITESSE:0
${VITESSE}        0.5 s
# Temps maximum d'attente d'un élément (la réponse des 2 services peut prendre un peu de temps).
${ATTENTE}        10 s

*** Test Cases ***
US-09 Marie met en vente sa carte et elle est publiée
    # 1. Robot clique sur le bouton qui remplit le formulaire avec l'annonce de Marie.
    Remplir le formulaire avec    marie
    # 2. Il clique sur "Mettre en vente" (envoi du formulaire -> POST /articles).
    Click Button    id:bouton-envoyer
    # 3. Il attend que le message de résultat porte l'étiquette data-statut="PUBLIE".
    Attendre le résultat    PUBLIE
    # 4. Il vérifie ce qu'un humain lirait à l'écran.
    Element Should Contain    id:resultat-titre    Publié
    # 5. L'annonce apparaît en tête de "Mes annonces envoyées" avec le bon statut...
    Element Attribute Value Should Be    css:#mes-annonces li:first-child    data-statut    PUBLIE
    # ... et dans la liste publique "Articles en vente" (rechargée par la page après l'envoi).
    Wait Until Element Contains    id:liste    Carte Pikachu 1999    timeout=${ATTENTE}

US-09 Paul donne son téléphone et son annonce est rejetée
    Remplir le formulaire avec    paul
    Click Button    id:bouton-envoyer
    Attendre le résultat    REJETE
    Element Should Contain    id:resultat-titre     Rejeté
    # Le motif renvoyé par moderation-service est expliqué au vendeur.
    Element Should Contain    id:resultat-detail    coordonnées interdites
    Element Attribute Value Should Be    css:#mes-annonces li:first-child    data-statut    REJETE

US-09 Julie vend une montre à 75 000 € et elle attend une vérification
    Remplir le formulaire avec    julie
    Click Button    id:bouton-envoyer
    Attendre le résultat    EN_ATTENTE
    Element Should Contain    id:resultat-titre     En attente de vérification
    Element Should Contain    id:resultat-detail    prix à vérifier
    Element Attribute Value Should Be    css:#mes-annonces li:first-child    data-statut    EN_ATTENTE

US-09 Un formulaire mal rempli affiche les erreurs sous les champs
    Remplir le formulaire avec    invalide
    Click Button    id:bouton-envoyer
    Attendre le résultat    INVALIDE
    Element Should Contain    id:resultat-titre    Formulaire à corriger
    # Un message d'erreur s'affiche sous chacun des 3 champs fautifs.
    # "Should Not Be Empty" sur le texte : on ne dépend pas de la phrase exacte écrite en Java.
    ${erreur_titre}=    Get Text    id:erreur-titre
    Should Not Be Empty    ${erreur_titre}
    ${erreur_prix}=    Get Text    id:erreur-prix
    Should Not Be Empty    ${erreur_prix}
    # Rien n'a été envoyé à la base : "Mes annonces" affiche toujours son message "vide".
    Page Should Contain Element    css:#mes-annonces li.vide

*** Keywords ***
Ouvrir la page de mise en vente
    # Ouvre Chrome directement sur la page d'article-service.
    Open Browser    ${URL_ARTICLE}    ${NAVIGATEUR}
    # Fenêtre en grand, pour que toute la page soit visible (et sur les captures).
    Maximize Browser Window
    # Ralentit chaque action Selenium (clic, lecture...) de ${VITESSE}.
    Set Selenium Speed    ${VITESSE}

Recharger la page
    # Revient sur la page : formulaire vide, "Mes annonces" vide, résultat effacé.
    Go To    ${URL_ARTICLE}
    # On attend que le bouton soit là avant de cliquer (la page peut mettre un instant à charger).
    Wait Until Element Is Visible    id:bouton-envoyer    timeout=${ATTENTE}

Remplir le formulaire avec
    [Arguments]    ${scenario}
    Wait Until Keyword Succeeds    5 x    1 s    Cliquer et vérifier le remplissage    ${scenario}

Cliquer et vérifier le remplissage
    [Arguments]    ${scenario}
    Click Button    id:scenario-${scenario}
    ${description}=    Get Value    id:description
    Should Not Be Empty    ${description}

Attendre le résultat
    # Le clic sur "Mettre en vente" lance un appel réseau : la réponse n'est PAS immédiate.
    # On attend donc (jusqu'à ${ATTENTE}) que le bloc résultat porte le bon data-statut.
    # C'est LA bonne pratique Selenium : attendre un état précis, jamais un "Sleep 3s" au hasard.
    [Arguments]    ${statut}
    Wait Until Page Contains Element    css:#resultat[data-statut="${statut}"]    timeout=${ATTENTE}
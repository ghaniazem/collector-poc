*** Settings ***
Documentation     Test de fumée : les deux services répondent et la page s'ouvre.
# Les adresses et les bibliothèques viennent maintenant du fichier ressource partagé.
Resource          ressources/collector.resource
Test Tags         fumee

*** Test Cases ***
article-service est en bonne santé
    ${reponse}=    GET    ${URL_ARTICLE}/actuator/health    expected_status=200
    Should Be Equal    ${reponse.json()}[status]    UP

moderation-service est en bonne santé
    ${reponse}=    GET    ${URL_MODERATION}/actuator/health    expected_status=200
    Should Be Equal    ${reponse.json()}[status]    UP

La page de mise en vente s'ouvre
    Open Browser    ${URL_ARTICLE}    ${NAVIGATEUR}
    ${titre}=    Get Title
    Should Contain    ${titre}    Collector
    Page Should Contain Element    id:bouton-envoyer
    [Teardown]    Close Browser
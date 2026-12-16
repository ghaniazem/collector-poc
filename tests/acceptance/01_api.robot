*** Settings ***
# Ce fichier vérifie les règles métier en appelant directement l'API d'article-service,
# SANS navigateur : c'est rapide et robuste. Les 2 vrais services et la vraie base tournent.
Documentation     Tests d'acceptation de l'API : Marie, Paul, Julie et une annonce invalide.
...               Chaque test suit un critère d'acceptation du backlog (US-01, US-02, US-03, US-05, US-06).
Library           RequestsLibrary
# Collections : bibliothèque livrée avec Robot (pas d'installation), pour manipuler listes et dictionnaires.
Library           Collections

*** Variables ***
${URL_ARTICLE}      http://localhost:8080

# Les annonces des scénarios, rangées dans des dictionnaires (le & veut dire "dictionnaire").
# Ce sont exactement les mêmes valeurs que les boutons de la page et les fichiers requetes/*.json.
# ${120.00} avec les accolades = un NOMBRE (120.0), pas le texte "120.00" : l'API attend un nombre.
&{MARIE}       titre=Carte Pikachu 1999      description=Carte holographique, très bon état    prix=${120.00}
&{PAUL}        titre=Vinyle rare             description=Appelez-moi au 06 12 34 56 78        prix=${80}
&{JULIE}       titre=Montre de collection    description=Montre suisse de 1960, boîte d'origine    prix=${75000}
# Invalide : titre vide, description trop courte (moins de 10 caractères), prix négatif.
&{INVALIDE}    titre=${EMPTY}                description=court                                prix=${-5}

*** Test Cases ***
US-01 L'annonce propre de Marie est publiée
    # On envoie l'annonce et on attend 201 Created (sinon le test s'arrête ici).
    ${article}=    Envoyer une annonce    ${MARIE}    201
    # Le statut final décidé par article-service après l'avis de moderation-service.
    Should Be Equal    ${article}[statut]    PUBLIE
    # Pas de motif pour une annonce acceptée : en JSON "motif": null, en Robot ${None}.
    Should Be Equal    ${article}[motif]    ${None}
    # L'API renvoie bien ce qu'on a envoyé (ici le titre).
    Should Be Equal    ${article}[titre]    ${MARIE}[titre]

US-03 L'annonce de Paul avec un téléphone est rejetée
    ${article}=    Envoyer une annonce    ${PAUL}    201
    Should Be Equal    ${article}[statut]    REJETE
    # Le motif vient de moderation-service, recopié par article-service.
    Should Be Equal    ${article}[motif]    coordonnées interdites

US-05 L'annonce de Julie à 75 000 € reste en attente
    ${article}=    Envoyer une annonce    ${JULIE}    201
    Should Be Equal    ${article}[statut]    EN_ATTENTE
    Should Be Equal    ${article}[motif]    prix à vérifier

US-01 Une annonce invalide est refusée avec la liste des erreurs
    # 400 Bad Request : article-service refuse AVANT d'appeler moderation-service.
    ${erreur}=    Envoyer une annonce    ${INVALIDE}    400
    # Le corps est un ProblemDetail (RFC 9457) avec notre champ "erreurs" : { "titre": "...", ... }.
    # On vérifie que les 3 champs fautifs y sont signalés.
    Dictionary Should Contain Key    ${erreur}[erreurs]    titre
    Dictionary Should Contain Key    ${erreur}[erreurs]    description
    Dictionary Should Contain Key    ${erreur}[erreurs]    prix

US-02 Seule l'annonce de Marie est visible dans la liste publique
    # On crée les 3 annonces et on garde leur numéro (id) attribué par la base.
    ${marie}=    Envoyer une annonce    ${MARIE}    201
    ${paul}=     Envoyer une annonce    ${PAUL}     201
    ${julie}=    Envoyer une annonce    ${JULIE}    201
    # La liste publique, comme la voit n'importe quel visiteur.
    ${reponse}=    GET    ${URL_ARTICLE}/articles    expected_status=200
    # On fabrique la liste des id visibles. La base garde les annonces des lancements
    # précédents : on ne compte donc pas les articles, on cherche NOS id précis.
    ${ids_visibles}=    Create List
    FOR    ${a}    IN    @{reponse.json()}
        Append To List    ${ids_visibles}    ${a}[id]
    END
    List Should Contain Value        ${ids_visibles}    ${marie}[id]
    List Should Not Contain Value    ${ids_visibles}    ${paul}[id]
    List Should Not Contain Value    ${ids_visibles}    ${julie}[id]

US-06 Le détail de l'annonce rejetée de Paul est introuvable
    ${paul}=    Envoyer une annonce    ${PAUL}    201
    # Même en connaissant son numéro, personne ne peut lire une annonce non publiée : 404.
    GET    ${URL_ARTICLE}/articles/${paul}[id]    expected_status=404

*** Keywords ***
Envoyer une annonce
    # Notre propre mot-clé, réutilisé par tous les tests : il évite de répéter le POST 6 fois.
    # [Arguments] : ce qu'on lui donne. ${annonce} = un dictionnaire, ${statut_attendu} = 201 ou 400.
    [Arguments]    ${annonce}    ${statut_attendu}
    # json=${annonce} : RequestsLibrary transforme le dictionnaire en JSON
    # et ajoute tout seul l'en-tête Content-Type: application/json.
    ${reponse}=    POST    ${URL_ARTICLE}/articles    json=${annonce}    expected_status=${statut_attendu}
    # [Return] du corps de la réponse, déjà transformé en dictionnaire.
    RETURN    ${reponse.json()}
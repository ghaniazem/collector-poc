*** Settings ***
# Fichier "ressource" : il ne contient AUCUN test, seulement des variables et des mots-clés
# partagés. Les fichiers .robot l'importent avec : Resource    ressources/collector.resource
# C'est le "vocabulaire métier" de Collector : écrit une fois, utilisé partout.
Documentation     Vocabulaire métier partagé par les tests d'acceptation de Collector.
Library           RequestsLibrary
Library           SeleniumLibrary
Library           Collections

*** Variables ***
# --- Adresses (modifiables au lancement avec --variable NOM:valeur) ---
${URL_ARTICLE}       http://localhost:8080
${URL_MODERATION}    http://localhost:8081
${NAVIGATEUR}        chrome
${VITESSE}           0.5 s
${ATTENTE}           10 s

# --- Les annonces de démonstration (mêmes valeurs que les boutons de la page) ---
&{MARIE}       titre=Carte Pikachu 1999      description=Carte holographique, très bon état    prix=${120.00}
&{PAUL}        titre=Vinyle rare             description=Appelez-moi au 06 12 34 56 78        prix=${80}
&{JULIE}       titre=Montre de collection    description=Montre suisse de 1960, boîte d'origine    prix=${75000}
&{INVALIDE}    titre=${EMPTY}                description=court                                prix=${-5}
# Un "annuaire" : on retrouve une annonce par son nom. ${ANNONCES}[Paul] -> le dictionnaire de Paul.
&{ANNONCES}    Marie=${MARIE}    Paul=${PAUL}    Julie=${JULIE}    Invalide=${INVALIDE}


*** Keywords ***
# =====================================================================================
# ÉTANT DONNÉ... (la situation de départ)
# =====================================================================================

l'annonce de démonstration "${nom}"
    # ${nom} est un ARGUMENT INCORPORÉ dans le nom du mot-clé :
    # "l'annonce de démonstration "Paul"" -> ${nom} vaut Paul.
    # On range l'annonce choisie dans une variable de TEST : les mots-clés suivants du même test la retrouvent.
    Set Test Variable    ${ANNONCE}    ${ANNONCES}[${nom}]
    Set Test Variable    ${NOM_ANNONCE}    ${nom}

la page de mise en vente est ouverte
    # Revient sur la page : formulaire vide, "Mes annonces" vide.
    Go To    ${URL_ARTICLE}
    Wait Until Element Is Visible    id:bouton-envoyer    timeout=${ATTENTE}

# =====================================================================================
# QUAND... (l'action)
# =====================================================================================

l'annonce est envoyée à l'API
    # POST /articles sans vérifier le code ici (expected_status=any) : c'est le "Alors" qui jugera.
    ${reponse}=    POST    ${URL_ARTICLE}/articles    json=${ANNONCE}    expected_status=any
    Set Test Variable    ${REPONSE}    ${reponse}

le formulaire est rempli avec l'annonce "${nom}"
    # Clic sur le bouton du scénario, en vérifiant que le formulaire est bien rempli (correction du morceau 3).
    # ${nom.lower()} : "Paul" -> "paul", pour retrouver l'id "scenario-paul".
    Wait Until Keyword Succeeds    5 x    1 s    Cliquer sur un scénario    ${nom.lower()}

l'annonce est mise en vente
    Click Button    id:bouton-envoyer

# =====================================================================================
# ALORS... (le résultat attendu)
# =====================================================================================

l'API répond ${code}
    # ${code} = 201 ou 400. "As Integers" : le texte "201" et le nombre 201 sont considérés égaux.
    Should Be Equal As Integers    ${REPONSE.status_code}    ${code}

le statut de l'article est ${statut}
    Should Be Equal    ${REPONSE.json()}[statut]    ${statut}

le motif est "${motif}"
    Should Be Equal    ${REPONSE.json()}[motif]    ${motif}

il n'y a pas de motif
    Should Be Equal    ${REPONSE.json()}[motif]    ${None}

les erreurs portent sur les champs ${champ1}, ${champ2} et ${champ3}
    # 3 arguments incorporés : "les champs titre, description et prix".
    # Le corps de la réponse 400 contient "erreurs": { "titre": "...", "description": "...", "prix": "..." }.
    FOR    ${champ}    IN    ${champ1}    ${champ2}    ${champ3}
        Dictionary Should Contain Key    ${REPONSE.json()}[erreurs]    ${champ}
    END

l'article est visible dans la liste publique
    ${ids}=    Lister les numéros des articles publics
    # On cherche le numéro (id) de NOTRE article : la base contient aussi les anciens.
    List Should Contain Value    ${ids}    ${REPONSE.json()}[id]

l'article n'est pas visible dans la liste publique
    ${ids}=    Lister les numéros des articles publics
    List Should Not Contain Value    ${ids}    ${REPONSE.json()}[id]

le détail de l'article répond ${code}
    GET    ${URL_ARTICLE}/articles/${REPONSE.json()}[id]    expected_status=${code}

la page affiche le statut ${statut}
    # On attend que le bloc résultat porte data-statut="${statut}" (jamais de Sleep).
    Wait Until Page Contains Element    css:#resultat[data-statut="${statut}"]    timeout=${ATTENTE}

le message contient "${texte}"
    Element Should Contain    id:resultat    ${texte}

"Mes annonces" montre le statut ${statut}
    Element Attribute Value Should Be    css:#mes-annonces li:first-child    data-statut    ${statut}

"Mes annonces" reste vide
    Page Should Contain Element    css:#mes-annonces li.vide

un message d'erreur s'affiche sous le champ ${champ}
    ${texte}=    Get Text    id:erreur-${champ}
    Should Not Be Empty    ${texte}

# =====================================================================================
# Mots-clés techniques (utilisés par les précédents, jamais directement dans les tests)
# =====================================================================================

Ouvrir le navigateur
    Open Browser    ${URL_ARTICLE}    ${NAVIGATEUR}
    Maximize Browser Window
    Set Selenium Speed    ${VITESSE}

Cliquer sur un scénario
    [Arguments]    ${id_scenario}
    Click Button    id:scenario-${id_scenario}
    ${description}=    Get Value    id:description
    Should Not Be Empty    ${description}

Lister les numéros des articles publics
    # GET /articles puis on garde seulement les id, dans une liste.
    ${reponse}=    GET    ${URL_ARTICLE}/articles    expected_status=200
    ${ids}=    Create List
    FOR    ${article}    IN    @{reponse.json()}
        Append To List    ${ids}    ${article}[id]
    END
    RETURN    ${ids}
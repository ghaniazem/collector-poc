-- V1 : création de la table des articles mis en vente.
-- Ce script est joué UNE SEULE FOIS par Flyway. Ne plus jamais le modifier une fois poussé : créer un V2 à la place.

CREATE TABLE article (
    -- Identifiant technique. BIGSERIAL = entier 64 bits auto-incrémenté par PostgreSQL (1, 2, 3...).
    id            BIGSERIAL     PRIMARY KEY,
    -- Titre de l'annonce : obligatoire (NOT NULL), 100 caractères maximum (règle du backlog US-01).
    titre         VARCHAR(100)  NOT NULL,
    -- Description : obligatoire, 2000 caractères maximum.
    description   VARCHAR(2000) NOT NULL,
    -- Prix en euros : 10 chiffres dont 2 après la virgule. NUMERIC est exact (pas d'arrondi comme avec un float).
    -- CHECK : la base elle-même refuse un prix <= 0 (dernière ligne de défense si le code Java oublie de vérifier).
    prix          NUMERIC(10,2) NOT NULL CHECK (prix > 0),
    -- Statut de l'article : seulement l'une des trois valeurs autorisées. Par défaut EN_ATTENTE.
    statut        VARCHAR(20)   NOT NULL DEFAULT 'EN_ATTENTE'
                  CHECK (statut IN ('EN_ATTENTE', 'PUBLIE', 'REJETE')),
    -- Motif du rejet ou du signalement (ex. "coordonnées interdites"). Vide (NULL) si l'article est publié.
    motif         VARCHAR(255),
    -- Date et heure de création, avec fuseau horaire. Remplie automatiquement avec l'heure actuelle.
    date_creation TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

-- Index sur le statut : GET /articles filtre toujours sur statut = 'PUBLIE'.
-- L'index est comme le sommaire d'un livre : PostgreSQL trouve les lignes sans tout relire (utile pour le test de charge Siege).
CREATE INDEX idx_article_statut ON article (statut);
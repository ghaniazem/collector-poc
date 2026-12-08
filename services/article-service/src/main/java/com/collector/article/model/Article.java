package com.collector.article.model;

// Les annotations JPA viennent du package jakarta.persistence (et plus javax depuis Spring Boot 3).
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// BigDecimal : nombre décimal exact, indispensable pour de l'argent (0.1 + 0.2 = 0.3 pile, contrairement à double).
import java.math.BigDecimal;
// Instant : un moment précis dans le temps, en UTC (correspond à TIMESTAMP WITH TIME ZONE).
import java.time.Instant;

/**
 * Un article mis en vente sur Collector.
 * Cette classe est le "miroir" Java de la table article créée par Flyway (script V1).
 */
// @Entity : indique à JPA/Hibernate que cette classe correspond à une table de la base.
@Entity
// @Table : précise le nom exact de la table. Sans elle, Hibernate déduirait le nom de la classe (ici, ce serait pareil,
// mais l'écrire évite les surprises si on renomme la classe).
@Table(name = "article")
public class Article {

    // @Id : ce champ est la clé primaire (colonne id).
    @Id
    // @GeneratedValue IDENTITY : c'est PostgreSQL qui calcule l'id (grâce à BIGSERIAL), pas Java.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column : décrit la colonne. nullable = false rappelle le NOT NULL du script ; length = 100 rappelle VARCHAR(100).
    // (Avec ddl-auto=validate, ces infos servent de documentation : c'est Flyway qui crée vraiment la colonne.)
    @Column(nullable = false, length = 100)
    private String titre;

    @Column(nullable = false, length = 2000)
    private String description;

    // precision = 10 chiffres au total, scale = 2 chiffres après la virgule, comme NUMERIC(10,2).
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    // @Enumerated(EnumType.STRING) : enregistre le NOM de la valeur ("PUBLIE") et pas sa position (1).
    // Avec la position, ajouter une valeur au milieu de l'enum casserait toutes les données existantes.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutArticle statut;

    // Motif du rejet ou du signalement. Peut être null, donc pas de nullable = false.
    @Column(length = 255)
    private String motif;

    // Le nom Java "dateCreation" devient automatiquement "date_creation" dans la base (convention de Spring Boot).
    // updatable = false : une fois enregistrée, la date de création ne change plus jamais.
    @Column(nullable = false, updatable = false)
    private Instant dateCreation;

    /**
     * Constructeur vide exigé par JPA : Hibernate l'utilise pour recréer l'objet à partir d'une ligne de la base.
     * "protected" : seul Hibernate (et les classes du même package) peut l'appeler, pas le reste de l'application.
     */
    protected Article() {
    }

    /**
     * Constructeur utilisé par notre code pour mettre un article en vente.
     * Il garantit qu'un nouvel article commence TOUJOURS au statut EN_ATTENTE (règle métier du backlog US-01 CA1).
     */
    public Article(String titre, String description, BigDecimal prix) {
        this.titre = titre;
        this.description = description;
        this.prix = prix;
        this.statut = StatutArticle.EN_ATTENTE;
        this.dateCreation = Instant.now();
    }

    /**
     * Fait passer l'article au statut PUBLIE (contrôle réussi).
     * On utilise une méthode au nom métier plutôt qu'un setStatut(...) : impossible de mettre un statut incohérent.
     */
    public void publier() {
        this.statut = StatutArticle.PUBLIE;
        this.motif = null;
    }

    /**
     * Fait passer l'article au statut REJETE, avec la raison (ex. "coordonnées interdites").
     */
    public void rejeter(String motif) {
        this.statut = StatutArticle.REJETE;
        this.motif = motif;
    }

    /**
     * Laisse l'article EN_ATTENTE mais note pourquoi (ex. "prix à vérifier", backlog US-05).
     */
    public void signaler(String motif) {
        this.statut = StatutArticle.EN_ATTENTE;
        this.motif = motif;
    }

    // --- Getters : permettent de LIRE les champs depuis les autres classes. Pas de setters : on modifie
    // l'article seulement via le constructeur et les méthodes métier ci-dessus. ---

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public StatutArticle getStatut() {
        return statut;
    }

    public String getMotif() {
        return motif;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }
}
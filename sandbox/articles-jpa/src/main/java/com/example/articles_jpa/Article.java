package com.example.articles_jpa; // le package (dossier logique) où vit la classe

// Les annotations JPA viennent de "jakarta.persistence" (la norme JPA)
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal; // type exact pour l'argent (double fait des erreurs d'arrondi : 0.1 + 0.2 != 0.3)

/**
 * Un article mis en vente sur Collector.
 * Chaque objet Article = une ligne dans la table "article" de PostgreSQL.
 */
@Entity // dit à JPA : "cette classe correspond à une table". Sans elle, Hibernate ignore la classe.
public class Article {

    @Id // ce champ est la clé primaire : l'identifiant unique de chaque ligne
    @GeneratedValue(strategy = GenerationType.IDENTITY) // c'est PostgreSQL qui choisit le numéro (1, 2, 3...), pas nous
    private Long id;

    @Column(nullable = false, length = 100) // colonne obligatoire (NOT NULL), 100 caractères maximum
    private String titre;

    @Column(length = 2000) // colonne facultative, 2000 caractères maximum
    private String description;

    @Column(nullable = false, precision = 10, scale = 2) // jusqu'à 10 chiffres, dont 2 après la virgule (ex. 12345678.90)
    private BigDecimal prix;

    /**
     * Constructeur vide : OBLIGATOIRE pour JPA.
     * Quand Hibernate lit une ligne en base, il crée d'abord un objet vide, puis remplit les champs.
     * "protected" : utilisable par JPA, mais on évite qu'on l'appelle par erreur ailleurs.
     */
    protected Article() {
    }

    /** Constructeur pratique pour créer un article nous-mêmes (dans le code ou les tests). */
    public Article(String titre, String description, BigDecimal prix) {
        this.titre = titre;             // "this.titre" = le champ de l'objet ; "titre" = le paramètre reçu
        this.description = description;
        this.prix = prix;
        // pas d'id ici : il sera donné par PostgreSQL au moment du save()
    }

    // ---- Getters : permettent de LIRE les champs (utilisés aussi pour fabriquer le JSON de réponse) ----
    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public BigDecimal getPrix() { return prix; }

    // ---- Setters : permettent de MODIFIER les champs (utilisés pour lire le JSON reçu en POST) ----
    public void setTitre(String titre) { this.titre = titre; }
    public void setDescription(String description) { this.description = description; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }
    // pas de setId : on ne veut pas qu'on choisisse l'id à la main
}
package com.groupe.jpademo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA représentant un Cours.
 *
 * @Entity : Indique à Hibernate que cette classe n'est pas une simple classe Java, mais le modèle d'une table SQL.
 * @Table  : Permet de personnaliser le nom de la table SQL générée. 
 *             Sans ça, Hibernate générerait automatiquement une table nommée "Cours" (avec majuscule).
 */
@Entity
@Table(name = "cours")
public class Cours {

    // Clé primaire de la table.
    @Id
    // strategy = GenerationType.IDENTITY : Demande à la base de données (ex: MySQL ou H2) de gérer elle-même 
    // l'incrémentation de l'ID (AUTO_INCREMENT). Le développeur ne doit jamais définir l'ID lui-même.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @NotBlank est une contrainte de validation (avant même d'atteindre la base de données)
    @NotBlank(message = "L'intitulé est obligatoire")
    // @Column permet de préciser comment la colonne SQL doit être créée.
    // nullable = false : équivaut à "NOT NULL" en SQL.
    // length = 200 : limite la taille du VARCHAR généré.
    @Column(nullable = false, length = 200)
    private String intitule;

    @Min(value = 1, message = "Minimum 1 crédit")
    @Column(nullable = false)
    private int credits;

    /**
     * RELATION @ManyToMany (Côté INVERSE)
     *------------------------------------------------------------------------------------------------------
     * Dans une relation de type Plusieurs-à-Plusieurs, il y a toujours un "propriétaire" et un "inverse".
     * Le propriétaire est celui qui porte l'annotation @JoinTable (dans notre cas : Etudiant).
     * 
     * L'attribut 'mappedBy = "cours"' dit à JPA : 
     * "Regarde dans la classe Etudiant, trouve la liste qui s'appelle 'cours', c'est elle qui gère la table de jointure.
     * Moi, je ne fais que lire la relation dans le sens inverse."
     * 
     * C'est très important de ne JAMAIS mettre @JoinTable des deux côtés, sinon Hibernate va créer deux tables 
     * de jointure différentes !
     */
    @ManyToMany(mappedBy = "cours")
    private List<Etudiant> etudiants = new ArrayList<>();

    // --- Constructeurs ---
    
    // Constructeur sans argument : OBLIGATOIRE pour JPA.
    // Lorsque Hibernate lit les données depuis SQL, il crée un objet vide puis remplit les champs via la réflexion Java.
    public Cours() {}

    public Cours(String intitule, int credits) {
        this.intitule = intitule;
        this.credits  = credits;
    }

    // --- Getters & Setters ---
    // Indispensables pour que Spring Web (Thymeleaf) et JPA puissent lire/modifier les valeurs privées.
    public Long getId()               { return id; }
    public String getIntitule()       { return intitule; }
    public void setIntitule(String i) { this.intitule = i; }
    public int getCredits()           { return credits; }
    public void setCredits(int c)     { this.credits = c; }
    public List<Etudiant> getEtudiants() { return etudiants; }

    @Override
    public String toString() {
        return "Cours{id=" + id + ", intitule='" + intitule + "', credits=" + credits + "}";
    }
}

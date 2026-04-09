package com.groupe.jpademo.entity;

// IMPORTATIONS (Les outils nécessaires)
// -------------------------------------------------------------------------
// jakarta.persistence.* : Contient toutes les règles de JPA (Java Persistence API).
// Ce sont les fameuses annotations (@Entity, @Id, etc.) qui permettent de faire le lien entre cette classe et la base de données.
// En coulisses, c'est l'outil "Hibernate" qui lit ces annotations pour générer le code SQL.
import jakarta.persistence.*;

// jakarta.validation.constraints.* : Outils fournis par Spring Boot (via la dépendance spring-boot-starter-validation dans pom.xml).
// Ils permettent de mettre des règles de sécurité (ex: Min, NotBlank) directement sur nos attributs pour éviter d'insérer des bêtises en base.
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// Importation des utilitaires Java standards pour gérer des collections de données.
import java.util.ArrayList;
import java.util.List;

/**
 * LA CLASSE ENTITÉ : Cours
 * -------------------------------------------------------------------------
 * Rôle : C'est le "Modèle" dans l'architecture MVC. Cette classe représente conceptuellement 
 * un cours à l'université.
 * 
 * Fichiers liés :
 * - application.properties : C'est grâce à la ligne `spring.jpa.hibernate.ddl-auto=create-drop` 
 *   dans ce fichier qu'Hibernate va lire cette classe et générer automatiquement la table SQL.
 * - CoursRepository.java : L'interface qui permet de manipuler cette entité dans la base (chercher, sauvegarder).
 */

// @Entity : (JPA) C'est l'étiquette magique indispensable. 
// Elle dit à Hibernate : "Hé, ce n'est pas une simple classe Java. Je veux que tu crées une vraie table SQL dans la base pour stocker des cours !".
@Entity

// @Table : (JPA) Facultatif, mais recommandé. Permet de forcer le nom de la table SQL générée.
// Sans ça, la table s'appellerait "Cours" (avec majuscule). Ici on force le nom "cours" en minuscule.
@Table(name = "cours")
public class Cours {

    // ---------------------------------------------------------------------
    // 1. LA CLÉ PRIMAIRE (Identifiant Unique)
    // ---------------------------------------------------------------------
    
    // @Id : (JPA) Indique que cet attribut `id` est la clé primaire unique de la table (ex: 1, 2, 3...).
    @Id
    
    // @GeneratedValue : (JPA) Délègue le travail mathématique à la base de données.
    // L'ordinateur donnera lui-même le numéro suivant au prochain cours créé sans qu'on ait à s'en soucier (c'est l'AUTO_INCREMENT en SQL).
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---------------------------------------------------------------------
    // 2. LES ATTRIBUTS COMPLEXES (Colonnes SQL)
    // ---------------------------------------------------------------------

    // @NotBlank : (Spring Boot Validation) Filtre de sécurité Java qui vérifie que le nom du cours n'est ni vide, ni rempli d'espaces avant même de parler à la base de données. 
    @NotBlank(message = "L'intitulé est obligatoire")
    
    // @Column : (JPA) Paramètre la véritable colonne SQL générée.
    // nullable=false veut dire que le champ est formellement obligatoire (NOT NULL en SQL). 
    // length=200 limite la taille maximale du texte (VARCHAR 200).
    @Column(nullable = false, length = 200)
    private String intitule;

    // @Min : (Spring Boot Validation) Règle métier : impossible d'avoir un cours rapportant moins de 1 crédit.
    @Min(value = 1, message = "Minimum 1 crédit")
    @Column(nullable = false)
    private int credits;

    // ---------------------------------------------------------------------
    // 3. LA RELATION MAGIQUE (Le défi de l'exposé !)
    // ---------------------------------------------------------------------

    /**
     * @ManyToMany : (JPA) Gère la relation "Plusieurs-à-Plusieurs".
     * Rôle : Un cours contient une liste d'étudiants, et un étudiant a une liste de cours.
     * Le langage SQL déteste ça et oblige d'avoir une 3ème table appelée "table de jointure".
     * L'annotation de JPA règle ce problème et force Hibernate à générer et remplir cette 
     * table invisible pour nous !
     * 
     * `mappedBy = "cours"` : (L'astuce suprême)
     * Règle absolue : dans un ManyToMany, il faut choisir un "chef" (propriétaire) de la relation, sinon 
     * Hibernate créera DEUX tables de jointures concurrentes.
     * Le chef, c'est celui qui possède @JoinTable (allez voir le fichier Etudiant.java !).
     * Ici, le Cours est le "suiveur" ou le côté "inverse". Le mot "cours" fait référence 
     * au nom exact de la liste (List<Cours> cours) écrite dans la classe Etudiant.
     */
    @ManyToMany(mappedBy = "cours")
    private List<Etudiant> etudiants = new ArrayList<>();

    // ---------------------------------------------------------------------
    // 4. LES CONSTRUCTEURS
    // ---------------------------------------------------------------------
    
    // Constructeur vide (OBLIGATOIRE POUR JPA / HIBERNATE)
    // Rôle : Quand Hibernate lit une ligne SQL dans la base pour la ramener en Java, 
    // il a besoin de créer une "coquille vide" du cours avec `new Cours()`, 
    // puis il utilise tranquillement les Setters pour la remplir. S'il n'y a pas ça, l'application crashe au démarrage !
    public Cours() {}

    // Constructeur paramétré normal (utilisé par les développeurs ou Spring Boot)
    public Cours(String intitule, int credits) {
        this.intitule = intitule;
        this.credits  = credits;
    }

    // ---------------------------------------------------------------------
    // 5. LES GETTERS & SETTERS (L'Encapsulation)
    // ---------------------------------------------------------------------
    // Rôle : En POO, toutes les variables importantes d'un objet sont "private" pour la sécurité.
    // Il faut ouvrir des portes très strictes (les getters pour lire, les setters pour modifier).
    // Fichiers liés : 
    // - Les fichiers HTML dans `templates/` utiliseront du Thymeleaf comme `th:text="${cours.intitule}"`.
    // En réalité, Spring Boot exécutera secrètement la méthode `getIntitule()` !
    
    public Long getId()               { return id; }
    
    public String getIntitule()       { return intitule; }
    public void setIntitule(String i) { this.intitule = i; }
    
    public int getCredits()           { return credits; }
    public void setCredits(int c)     { this.credits = c; }
    
    public List<Etudiant> getEtudiants() { return etudiants; }

    // ---------------------------------------------------------------------
    // 6. LA METHODE TOSTRING
    // ---------------------------------------------------------------------
    // Rôle : Quand on fait un `System.out.println` d'un Objet Cours, Java écrit d'ordinaire des lettres et des chiffres incompréhensibles (l'adresse mémoire).
    // Le @Override redéfinit l'affichage pour le rendre propre et lisible pour le développeur dans la console.
    @Override
    public String toString() {
        return "Cours{id=" + id + ", intitule='" + intitule + "', credits=" + credits + "}";
    }
}

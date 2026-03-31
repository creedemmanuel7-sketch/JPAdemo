package com.groupe.jpademo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA principale représentant un Étudiant.
 * C'est le cœur de notre application (le "M" de l'architecture MVC).
 *
 * Cette classe sera automatiquement transformée en table SQL par Hibernate au lancement.
 */
@Entity
@Table(name = "etudiants")
// @NamedQuery permet de stocker des requêtes JPQL complexes directement rattachées à l'entité concernée.
// Avantage : Hibernate vérifie la syntaxe de cette requête dès le démarrage du serveur, ce qui évite les bugs en production.
// "Etudiant.findByFiliere" va être détecté magiquement par Spring Data dans le Repository !
@NamedQuery(
    name  = "Etudiant.findByFiliere",
    query = "SELECT e FROM Etudiant e WHERE e.filiere = :filiere ORDER BY e.nom"
)
public class Etudiant {

    /** 
     * Clé primaire id.
     * @Id indique que ce champ est la Primary Key fonctionnelle et technique.
     * GenerationType.IDENTITY demande à H2/MySQL d'utiliser sa fonction AUTO_INCREMENT pour générer les ids (1, 2, 3...).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Validation Spring (Vérifié côté web avant sauvegarde)
    @NotBlank(message = "Le nom est obligatoire")
    // Configuration SQL (Vérifié par la SGBD) : nullable=false génère un NOT NULL dans la table
    @Column(nullable = false, length = 100)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Column(nullable = false, length = 100)
    private String prenom;

    // @Email vérifie que la chaîne a un format xyz@domaine.com
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format email invalide")
    // unique = true génère une contrainte d'unicité (UNIQUE INDEX) en base sur cette colonne.
    // Impossible de sauvegarder 2 étudiants avec le même email !
    @Column(unique = true, nullable = false)
    private String email;

    @Min(value = 15, message = "Age minimum : 15 ans")
    @Max(value = 80, message = "Age maximum : 80 ans")
    @Column(nullable = false)
    private int age;

    @NotBlank(message = "La filière est obligatoire")
    private String filiere;

    /**
     * RELATION @ManyToMany : Le cœur technique du projet JPA
     *------------------------------------------------------------------------------------------------------
     * - "Un étudiant peut suivre plusieurs cours." -> Etudiant a une List<Cours>
     * - "Un cours peut avoir plusieurs étudiants." -> Cours a une List<Etudiant> (La relation est bidirectionnelle).
     *
     * CascadeType : "L'effet domino".
     * PERSIST & MERGE signifient que si j'appelle entityManager.save(etudiant), JPA va aussi automatiquement 
     * sauvegarder (ou mettre à jour) les "cours" contenus dans la liste. 
     * ATTENTION : On n'utilise pas REMOVE ici, car supprimer un étudiant ne doit pas supprimer le cours pour tout le monde !
     *
     * FetchType = LAZY : "Le chargement paresseux".
     * Quand on charge un Étudiant de la base, JPA ne va pas faire de grosse jointure pour charger ses dizaines de Cours par défaut, 
     * car on en a rarement besoin (gain de performance). Il n'exécutera une requête SQL pour chercher les cours QUE lorsque 
     * l'on fera l'appel "etudiant.getCours()". 
     * À l'inverse, EAGER chargerait tout immédiatement (gourmand en mémoire).
     *
     * @JoinTable indique que C'EST L'ÉTUDIANT LE PROPRIÉTAIRE de la relation. On dit à JPA comment nommer 
     * la 3ème table intermédiaire (la table de jointure) et ses colonnes de "clés étrangères" (Foreign Keys).
     */
    @ManyToMany(
        cascade = {CascadeType.PERSIST, CascadeType.MERGE},
        fetch   = FetchType.LAZY
    )
    @JoinTable(
        name               = "inscriptions",                       // Nom de la table créée dans H2
        joinColumns        = @JoinColumn(name = "etudiant_id"),    // Clé vers la table etudiants
        inverseJoinColumns = @JoinColumn(name = "cours_id")        // Clé vers la table cours
    )
    private List<Cours> cours = new ArrayList<>();

    // --- Constructeurs ---
    
    // Le constructeur par défaut (vide) est absoluement OBLIGATOIRE pour Hibernate (création via réflexion)
    public Etudiant() {}

    public Etudiant(String nom, String prenom, String email, int age, String filiere) {
        this.nom     = nom;
        this.prenom  = prenom;
        this.email   = email;
        this.age     = age;
        this.filiere = filiere;
    }

    /**
     * Méthodes "Helpers" pour synchroniser la relation bidirectionnelle.
     *------------------------------------------------------------------------------------------------------
     * En Java classique, si j'ajoute un cours à cet étudiant (etudiant.getCours().add(c)), l'étudiant "connaît" le cours...
     * MAIS le cours "ne connaît pas" l'étudiant ! 
     * Cette méthode garantit que les DEUX listes (celle dans Etudiant et celle dans Cours) sont tenues à jour simultanément en mémoire.
     */
    public void ajouterCours(Cours c) {
        this.cours.add(c);
        c.getEtudiants().add(this); // synchronisation du côté inverse
    }

    public void retirerCours(Cours c) {
        this.cours.remove(c);
        c.getEtudiants().remove(this); // synchronisation du côté inverse
    }

    // --- Getters & Setters ---
    public Long getId()               { return id; }
    public String getNom()            { return nom; }
    public void setNom(String n)      { this.nom = n; }
    public String getPrenom()         { return prenom; }
    public void setPrenom(String p)   { this.prenom = p; }
    public String getEmail()          { return email; }
    public void setEmail(String e)    { this.email = e; }
    public int getAge()               { return age; }
    public void setAge(int a)         { this.age = a; }
    public String getFiliere()        { return filiere; }
    public void setFiliere(String f)  { this.filiere = f; }
    public List<Cours> getCours()     { return cours; }
    public void setCours(List<Cours> c) { this.cours = c; }

    @Override
    public String toString() {
        return "Etudiant{id=" + id + ", nom='" + nom + "', prenom='" + prenom + "', filiere='" + filiere + "'}";
    }
}

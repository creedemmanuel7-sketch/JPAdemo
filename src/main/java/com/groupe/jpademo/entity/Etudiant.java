package com.groupe.jpademo.entity;

// IMPORTATIONS (Les outils magiques)
// -------------------------------------------------------------------------
// jakarta.persistence.* : Le dictionnaire de la norme JPA. Il contient toutes les étiquettes (@Entity, @Id) 
// qui permettent de lier nos objets Java aux tables de la base SQL.
import jakarta.persistence.*;

// jakarta.validation.constraints.* : Outils du "Videur de boîte de nuit" (Spring Validation).
// Ces étiquettes (ex: @NotBlank, @Min) empêchent la sauvegarde de données absurdes avant même de lancer la moindre commande SQL.
import jakarta.validation.constraints.*;

// Utilitaires de base de Java pour stocker plusieurs objets (Les Listes).
import java.util.ArrayList;
import java.util.List;

/**
 * LA CLASSE ENTITÉ : Etudiant
 * -------------------------------------------------------------------------
 * Rôle : C'est le boss final de notre projet. Elle représente un étudiant réel.
 * Dans l'architecture MVC (Modèle-Vue-Contrôleur), cette classe est le "Modèle" central.
 * 
 * Fichiers liés :
 * - EtudiantRepository.java : L'interface vide qui va générer automatiquement les requêtes SQL (SELECT, INSERT) pour cette classe.
 * - EtudiantService.java : Le fichier qui contient l'algorithme intelligent (inscription d'un Etudiant à un Cours).
 */

// @Entity : (JPA) Le sceau officiel. Il ordonne à Hibernate : "Crée une vraie table SQL pour stocker nos Étudiants !".
@Entity

// @Table : (JPA) Permet de personnaliser la table. Sans ça, elle s'appellerait bêtement "Etudiant".
// Ici, on a choisi le pluriel minuscule "etudiants".
@Table(name = "etudiants")

/**
 * @NamedQuery : (JPA) L'arme secrète pour les requêtes très précises.
 * Rôle : Au lieu de taper du texte SQL sale en plein milieu de nos contrôleurs Web, 
 * on stocke la requête proprement HAUT de l'entité.
 * "e" représente un alias pour notre objet Etudiant. Cette requête sélectionne les étudiants selon leur filière.
 * 
 * Fichier lié : Spring Boot va magiquement détecter "Etudiant.findByFiliere" dans EtudiantRepository !
 */
@NamedQuery(
    name  = "Etudiant.findByFiliere",
    query = "SELECT e FROM Etudiant e WHERE e.filiere = :filiere ORDER BY e.nom"
)
public class Etudiant {

    // ---------------------------------------------------------------------
    // 1. LA CLÉ PRIMAIRE (Le numéro matricule unique)
    // ---------------------------------------------------------------------
    
    // @Id : (JPA) Dit au SQL que c'est la Primary Key (PK). Impossible d'avoir 2 étudiants avec le même ID.
    @Id
    
    // @GeneratedValue : (JPA) On délègue le comptage à la base de données. 
    // "IDENTITY" demande à MySQL ou H2 d'utiliser leur moteur "AUTO_INCREMENT" interne.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---------------------------------------------------------------------
    // 2. LES ATTRIBUTS (Les futures colonnes SQL)
    // ---------------------------------------------------------------------

    // @NotBlank : (Spring Validation) Vérifie en Java que le nom n'est pas rempli d'espaces blancs.
    @NotBlank(message = "Le nom est obligatoire")
    
    // @Column : (JPA) Formate la colonne SQL. "nullable = false" force le NOT NULL en base de données.
    @Column(nullable = false, length = 100)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Column(nullable = false, length = 100)
    private String prenom;

    // @Email : (Spring Validation) Le videur va vérifier que le texte ressemble bien à "toto@gmail.com".
    // @Pattern (REGEXP) : On durcit la règle ! On oblige la présence d'au moins un point après l'arobase. 
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Le format doit être un email valide")
    @Pattern(regexp = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$", 
             message = "L'email doit contenir un point (Ex: nom@domaine.com)")
    
    // unique = true : (JPA) Ordonne à la base de données de rejeter n'importe quelle tentative 
    // de sauvegarder deux étudiants avec la même adresse email (crée un UNIQUE INDEX en SQL).
    @Column(unique = true, nullable = false)
    private String email;

    // @Min et @Max : (Spring Validation) Règle métier : notre université n'accepte que des gens entre 15 et 80 ans.
    @Min(value = 15, message = "Age minimum : 15 ans")
    @Max(value = 80, message = "Age maximum : 80 ans")
    @Column(nullable = false)
    private int age;

    @NotBlank(message = "La filière est obligatoire")
    private String filiere;

    // ---------------------------------------------------------------------
    // 3. LA RELATION MAGIQUE (Le défi `@ManyToMany`)
    // ---------------------------------------------------------------------
    
    /**
     * @ManyToMany : Le cœur technique de notre exposé.
     * Rôle : Un étudiant suit plusieurs cours ET un cours accueille plusieurs étudiants.
     * 
     * cascade = PERSIST & MERGE (L'effet Domino) :
     * -> Si on sauvegarde un nouvel Étudiant dans la base via le Repository, 
     * Hibernate va automatiquement sauvegarder tous les nouveaux Cours qui sont dans sa liste !
     * 
     * fetch = FetchType.LAZY (Le mode fainéant) :
     * -> Pour ne pas saturer la RAM, JPA ne télécharge JAMAIS la liste complète des cours de l'étudiant 
     * quand on cherche juste son Nom. Il ne téléchargera les cours que si le développeur tape spécifiquement `.getCours()`.
     * 
     * @JoinTable : (L'astuce suprême)
     * Comme le langage SQL ne comprend pas le concept de "Liste Java", on lui ordonne de créer automatiquement 
     * une 3ème table cachée de jointure nommée "inscriptions". Cette table associera simplement les IDs entre eux !
     */
    @ManyToMany(
        cascade = {CascadeType.PERSIST, CascadeType.MERGE},
        fetch   = FetchType.LAZY
    )
    @JoinTable(
        name               = "inscriptions",                       // Le nom de la table invisible générée par Hibernate.
        joinColumns        = @JoinColumn(name = "etudiant_id"),    // La colonne qui pointe vers NOTRE classe (Etudiant).
        inverseJoinColumns = @JoinColumn(name = "cours_id")        // La colonne qui pointe vers la classe externe (Cours).
    )
    private List<Cours> cours = new ArrayList<>();

    // ---------------------------------------------------------------------
    // 4. LES CONSTRUCTEURS
    // ---------------------------------------------------------------------
    
    // Constructeur vide (OBLIGATOIRE POUR JPA)
    // Rôle : Quand la base lit des lignes pour les ramener en objets Java, elle a besoin d'un moule vide. 
    public Etudiant() {}

    // Constructeur normal utilisé par nous dans JpaDemoApplication.java pour injecter des tests dynamiquement !
    public Etudiant(String nom, String prenom, String email, int age, String filiere) {
        this.nom     = nom;
        this.prenom  = prenom;
        this.email   = email;
        this.age     = age;
        this.filiere = filiere;
    }

    // ---------------------------------------------------------------------
    // 5. METHODES D'AIDE (Helpers de synchronisation)
    // ---------------------------------------------------------------------
    
    /**
     * Rôle extrêmement important :
     * En Java pur, si je donne un cours à l'étudiant (`etudiant.getCours().add(...)`), l'étudiant "connaît" le cours.
     * MAIS le cours "ne sait pas" que l'étudiant y participe !
     * Cette méthode sert à lier les DEUX listes (celle d'Etudiant et celle du Cours) simultanément.
     * 
     * Fichier lié : Cette méthode est appelée dans le fichier EtudiantService.java (dans la méthode inscrireEtudiantAuCours).
     */
    public void ajouterCours(Cours c) {
        this.cours.add(c);
        // Synchronisation absolue : on s'ajoute AUSSI dans la liste des étudiants du cours.
        c.getEtudiants().add(this); 
    }

    // Identique, mais pour désinscrire un étudiant.
    public void retirerCours(Cours c) {
        this.cours.remove(c);
        c.getEtudiants().remove(this);
    }

    // ---------------------------------------------------------------------
    // 6. GETTERS ET SETTERS (L'Encapsulation absolue de la POO)
    // ---------------------------------------------------------------------
    // Rôle : Les propriétés privées sont inaccessibles de l'extérieur du code pour des raisons de sécurité. 
    // On doit passer par ces portes pour pouvoir les lire (get) ou les modifier (set).
    // Sur Thymeleaf (liste.html), quand on tape `th:text="${etudiant.nom}"`, Spring utilise secrètement magiquement `getNom()` !
    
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

    // ---------------------------------------------------------------------
    // 7. TO STRING
    // ---------------------------------------------------------------------
    // Rôle : Simplifie notre vie de développeur si nous utilisons classiquement System.out.println(monEtudiant).
    @Override
    public String toString() {
        return "Etudiant{id=" + id + ", nom='" + nom + "', prenom='" + prenom + "', filiere='" + filiere + "'}";
    }
}

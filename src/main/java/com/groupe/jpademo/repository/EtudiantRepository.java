package com.groupe.jpademo.repository;

// IMPORTATIONS (Les outils du Framework)
// -------------------------------------------------------------------------
import com.groupe.jpademo.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * L'INTERFACE : EtudiantRepository
 * -------------------------------------------------------------------------
 * RAPPEL DE POO (Programmation Orientée Objet) - Les Interfaces :
 * Une interface Java est un "contrat". En L1, vous avez appris qu'une interface 
 * n'a que des méthodes vides. Théoriquement, il faut fabriquer une classe avec le mot "implements" pour écrire 
 * l'algorithme SQL complet (le vieux JDBC : Driver, Connection, Statement, ResultSet...).
 * 
 * LE MIRACLE SPRING DATA (Proxy & Inversion de Contrôle) :
 * Ici, il n'y a AUCUNE classe d'implémentation. Pourquoi ? 
 * Au lancement du grand projet, Spring Data analyse ces interfaces et "fabrique" dynamiquement et secrètement 
 * une vraie classe en mémoire vive (un Proxy) qui va générer tout le code JDBC automatiquement à votre place !
 * 
 * Fichier lié : 
 * Cette interface pilote la table SQL "etudiants" avec comme moule la pure classe Java Etudiant.java.
 */

// @Repository : Étiquette de l'architecture MVC qui annonce "Coucou, je suis la couche d'accès aux données (Le DAO)".
@Repository

// LIGNE FONDAMENTALE : "public interface EtudiantRepository extends JpaRepository<Etudiant, Long>"
// -------------------------------------------------------------------------
// - extends : La puissance inouïe de l'héritage. On vole toutes les méthodes de base développées par Spring (save, count, delete).
// - <Etudiant, Long> : L'utilisation magique des "Génériques". C'est un paramétrage dynamique de Java.
//   On certifie à l'interface : "Écoute, tu es désormais spécialisée uniquement pour la classe Etudiant. De plus, sache que sa Clé Primaire est de type Long".
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    // =========================================================================
    // 1. LA MAGIE DU PARSING (Requêtes générées par le nom exact de la méthode)
    // =========================================================================
    
    /**
     * NOTION DE POO : La signature de méthode vide.
     * Le nom de la méthode agit littéralement comme une phrase magique lue par le Framework. 
     * Spring découpe les mots clés : "findBy" (Cherche par) et "Filiere".
     * Il va générer secrètement la véritable requête SQL : "SELECT * FROM etudiants WHERE filiere = ?"
     * 
     * NOTE TRÈS IMPORTANTE SUR LES @NamedQuery :
     * Allez lire le début du fichier Etudiant.java ! J'y ai placé une @NamedQuery nommée "Etudiant.findByFiliere".
     * Spring Data est tellement fouineur qu'il détecte que le nom de ma "NamedQuery" correspond PARFAITEMENT à cette méthode, 
     * il va donc ignorer son auto-génération habituelle, et va utiliser NOTRE requête forcée à la place !
     */
    List<Etudiant> findByFiliere(String filiere);

    /**
     * Géré automatiquement : Traduit par "SELECT * FROM etudiants WHERE age > ?"
     */
    List<Etudiant> findByAgeGreaterThan(int age);

    /**
     * Géré automatiquement :
     * "Containing" = Demande de coller des "%" en SQL (C'est la syntaxe du LIKE).
     * "IgnoreCase" = Demande à SQL d'ignorer la casse (la différence entre Majuscule/Minuscule).
     */
    List<Etudiant> findByNomContainingIgnoreCase(String nom);

    /**
     * NOTION DE POO : L'Objet Optional<T>
     * Plutôt que de renvoyer un simple Etudiant vide (ou Null) qui ferait crasher l'appli en NullPointerException, 
     * on renvoie la "Boîte" Optional. C'est une boîte sécurisée qui "peut" contenir l'Étudiant... ou être vide si l'utilisateur a menti sur son email.
     * Le code du Service devra obligatoirement forcer l'ouverture du coffre avec `.isPresent()` !
     */
    Optional<Etudiant> findByEmail(String email);

    // Retourne un simple chiffre de base de données (SELECT COUNT(*) FROM etudiants WHERE filiere = ?)
    long countByFiliere(String filiere);

    // =========================================================================
    // 2. LE LANGAGE JPQL (Requêtes 100% sur mesure avec @Query)
    // =========================================================================
    // Parfois, le cas d'usage est trop compliqué pour pondre un nom anglais qui a du sens.
    // On doit écrire la logique nous-même, MAIS en JPQL (Du SQL orienté Objet). 
    // En JPQL, attention, on ne tape pas des vraies tables, on manipule de faux objets Java !

    /**
     * LA PREUVE DU CASSE-TÊTE @ManyToMany !
     * Explication du "JOIN e.cours c" :
     * En vieux SQL, on transpirerait et on ferait 2 JOIN hyper longs (etudiant -> table invisible -> cours).
     * En JPQL pur (Orienté Objet), on demande juste à traverser gentiment la variable liste "List<Cours> cours" 
     * déclarée dans l'entité Étudiant. Hibernate se débrouille pour pondre tout le SQL avec "inscriptions" qu'il nous cache !
     * 
     * @Param("coursId") : Joue le rôle de fil qui relie le paramètre Java de la méthode (coursId) à la variable JPQL ("c.id = :coursId").
     */
    @Query("SELECT e FROM Etudiant e JOIN e.cours c WHERE c.id = :coursId ORDER BY e.nom")
    List<Etudiant> findEtudiantsByCours(@Param("coursId") Long coursId);

    /**
     * Agrégation et Statistiques globales.
     * GROUP BY : Les regroupe classiquement par domaine d'études.
     * Pourquoi Object[] ? Le résultat est renvoyé sous la forme d'un tableau d'Objets purs de bas niveau "Object[]" (la Mère de toutes les classes Java). 
     * C'est parce que chaque ligne SQL crachée comporte brutalement deux types inégaux à la fois : 
     * le Texte (String) "Maths", et un Chiffre (Long) "45 inscrits". 
     */
    @Query("SELECT e.filiere, COUNT(e) FROM Etudiant e GROUP BY e.filiere ORDER BY COUNT(e) DESC")
    List<Object[]> countParFiliere();

    // =========================================================================
    // 3. VÉRIFICATION DE DISPONIBILITÉ (Pour éviter les Doublons)
    // =========================================================================
    
    /**
     * Rôle : Avant d'enregistrer, on demande à Spring Data : « Est-ce qu'une ligne SQL 
     * avec cet email précis existe déjà ? ». 
     * Hibernate va générer un "SELECT COUNT(*) ... > 0" très performant.
     */
    boolean existsByEmail(String email);

    /**
     * Rôle (Spécial Modification) : "Est-ce qu'un AUTRE étudiant (Id différent) utilise cet email ?".
     * C'est crucial : quand on modifie "Jean", il a le droit d'avoir son propre email, 
     * mais il n'a pas le droit de voler celui de "Marie" !
     */
    boolean existsByEmailAndIdNot(String email, Long id);
}

package com.groupe.jpademo.repository;

import com.groupe.jpademo.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité Etudiant.
 * C'est cette interface qui remplace tout le code JDBC (Connection, Statement, ResultSet).
 *
 * En héritant de JpaRepository<Etudiant, Long> (Long étant le type de l'ID), 
 * Spring génère AUTOMATIQUEMENT l'implémentation de cette interface au démarrage.
 * Nous obtenons gratuitement les méthodes : save(), findById(), findAll(), deleteById(), count()...
 */
@Repository
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    // =========================================================================
    // 1. LA MAGIE DE SPRING DATA : Requêtes générées par le nom de méthode
    // =========================================================================
    
    // Le nom de la méthode agit comme une requête SQL :
    // "findBy" (SELECT) + "Filiere" (WHERE e.filiere = ?)
    // Spring traduit ça en SQL : SELECT * FROM etudiants WHERE filiere = ?
    List<Etudiant> findByFiliere(String filiere);

    // Traduit en : SELECT * FROM etudiants WHERE age > ?
    List<Etudiant> findByAgeGreaterThan(int age);

    // "ContainingIgnoreCase" traduit en SQL : WHERE UPPER(nom) LIKE UPPER('%?%')
    List<Etudiant> findByNomContainingIgnoreCase(String nom);

    // Optional<> : permet d'éviter l'erreur NullPointerException si l'email n'existe pas
    Optional<Etudiant> findByEmail(String email);

    // Compte le nombre d'enregistrements (SELECT COUNT(*)...)
    long countByFiliere(String filiere);

    // =========================================================================
    // 2. LE LANGAGE JPQL : Requêtes explicites avec @Query
    // =========================================================================
    // Quand une requête est trop complexe pour être décrite juste par le nom d'une méthode,
    // on l'écrit explicitement en JPQL. 
    // Rappel: En JPQL, on ne manipule pas la table "etudiants", on manipule l'objet "Etudiant".

    /**
     * Recherche les étudiants inscrits à un cours donné.
     * JOIN e.cours c : JPA traverse automatiquement la table de jointure "inscriptions"
     * sans qu'on ait besoin de la mentionner grâce à notre relation @ManyToMany !
     * 
     * @Param("coursId") relie le paramètre Java au ":coursId" de la requête JPQL.
     */
    @Query("SELECT e FROM Etudiant e JOIN e.cours c WHERE c.id = :coursId ORDER BY e.nom")
    List<Etudiant> findEtudiantsByCours(@Param("coursId") Long coursId);

    /**
     * Statistiques : Compte les étudiants groupés par filière.
     * Le résultat est renvoyé sous forme de tableau générique Object[] car la requête
     * renvoie 2 colonnes différentes : le nom de la filière (String) et le nombre (Long).
     */
    @Query("SELECT e.filiere, COUNT(e) FROM Etudiant e GROUP BY e.filiere ORDER BY COUNT(e) DESC")
    List<Object[]> countParFiliere();

    /**
     * NOTE POUR L'EXPOSÉ sur les @NamedQuery :
     * Rappelez-vous que la @NamedQuery "Etudiant.findByFiliere" a été définie dans la classe Etudiant.java.
     * Spring Data JPA la détecte automatiquement lorsqu'on appelle la méthode findByFiliere() ci-dessus
     * car leurs noms correspondent parfaitement ("Etudiant" + "." + "findByFiliere").
     * Si elle n'existait pas, Spring la générerait quand même grâce au mot-clé "findBy".
     */
}

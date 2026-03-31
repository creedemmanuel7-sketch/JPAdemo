package com.groupe.jpademo.repository;

import com.groupe.jpademo.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository de l'entité Cours. Gère les accès à la table "cours".
 */
@Repository
public interface CoursRepository extends JpaRepository<Cours, Long> {

    // Spring génère : SELECT * FROM cours WHERE credits = ?
    List<Cours> findByCredits(int credits);

    // Spring génère un "LIKE %mot%" insensible à la casse
    List<Cours> findByIntituleContainingIgnoreCase(String mot);

    /** 
     * Requête JPQL personnalisée.
     * "JOIN c.etudiants e" demande à JPA d'utiliser la relation @ManyToMany
     * DISTINCT évite d'avoir des résultats en double si un cours a plusieurs étudiants.
     * Résultat : Renvoie tous les cours qui ont au moins un étudiant inscrit. 
     */
    @Query("SELECT DISTINCT c FROM Cours c JOIN c.etudiants e")
    List<Cours> findCoursAvecEtudiants();
}

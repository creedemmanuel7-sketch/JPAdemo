package com.groupe.jpademo.repository;

// IMPORTATIONS (Les bons outils au bon endroit)
// -------------------------------------------------------------------------
import com.groupe.jpademo.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * L'INTERFACE : CoursRepository
 * -------------------------------------------------------------------------
 * RAPPEL DE POO (Programmation Orientée Objet) - Le concept d'Interface :
 * En Java, une "Interface" n'est pas une classe complète. C'est juste un CONTRAT. C'est une liste de règles ou
 * de méthodes vides (sans code à l'intérieur). Normalement, un vrai développeur devrait créer ensuite une classe
 * qui "implémente" cette interface, pour y taper l'algorithme SQL à la main (les SELECT, INSERT, etc.).
 * 
 * LE MIRACLE DE SPRING BOOT ET JPA (Le Pattern Proxy) :
 * Ici, on a juste écrit "interface". On ne tape AUCUN code SQL ou JDBC. 
 * Pourquoi ? Parce que l'outil "Spring Data JPA" va utiliser une technique de POO très avancée (les Proxies dynamiques) 
 * pour créer secrètement une fausse "vraie" classe en mémoire vive au démarrage du projet.
 * C'est Spring qui écrira tout le code SQL à notre place !
 * 
 * Fichiers liés : 
 * - Entité Cours.java (C'est le constructeur du moule SQL géré ici)
 * - EtudiantService.java (C'est lui qui appelle concrètement les méthodes vides de cette interface)
 */

// @Repository : C'est l'étiquette Spring qui dit "Cet objet est le gardien des communications de la base de données".
@Repository

// LIGNE FONDAMENTALE EN POO : "public interface CoursRepository extends JpaRepository<Cours, Long>"
// -------------------------------------------------------------------------
// - "public" : L'interface est visible partout dans le projet.
// - "extends" : Le concept colossal d'HÉRITAGE en POO. Notre interface absorbe instantanément toute la puissance de 
//   "JpaRepository" (une super-interface créée par les ingénieurs de Spring). Elle nous donne d'office les 
//   méthodes .save(), .findAll(), .deleteById()... sans qu'on n'ait rien codé !
// - "<Cours, Long>" : Le concept des "Génériques" (Generics) en Java. 
//   On configure littéralement Spring Data : "Je veux que tu gères EXCLUSIVEMENT la table des objets 'Cours', 
//   et sache que sa Clé Primaire (@Id) dans Java est de type 'Long'".
public interface CoursRepository extends JpaRepository<Cours, Long> {

    // ---------------------------------------------------------------------
    // 1. LES MÉTHODES MAGIQUES (Method Name Parsing)
    // ---------------------------------------------------------------------
    
    /**
     * NOTION DE POO : La signature de méthode.
     * En Java pur, cette méthode n'a pas de corps (pas d'accolades {} ni de bloc de code `return`).
     * Magie Spring : L'outil Spring Data va lire le NOM EXACT de la méthode en anglais. 
     * Il voit "findBy" (Cherche par) et "Credits" (qui correspond exactement à la variable `private int credits` dans Cours.java). 
     * Il va alors générer secrètement le vrai code SQL : SELECT * FROM cours WHERE credits = ?
     */
    List<Cours> findByCredits(int credits);

    /**
     * Autre exemple de méthode magique Spring Data :
     * - "Containing" = ordonne d'ajouter des `%` autour du mot recherché (c'est le fameux LIKE en SQL).
     * - "IgnoreCase" = demande à la BDD de chercher sans faire la différence entre MAJUSCULE et minuscule.
     */
    List<Cours> findByIntituleContainingIgnoreCase(String mot);

    // ---------------------------------------------------------------------
    // 2. LES REQUÊTES SUR-MESURE AVEC @Query (Le JPQL)
    // ---------------------------------------------------------------------
    
    /** 
     * @Query : Le plan de secours ultime. 
     * Quand la requête est ultra-complexe, il est impossible de former un nom de méthode en anglais.
     * On utilise alors @Query pour taper nous-mêmes notre algorithme en JPQL (Java Persistence Query Language).
     * 
     * NOTION TRÈS IMPORTANTE (JPQL VS SQL CLASSIQUE) :
     * En SQL pur, on manipule des tables ("SELECT nom FROM cours"). C'est archaïque.
     * En JPQL (qui est Orienté Objet), on manipule UNIQUEMENT nos Objets Java ! 
     * "SELECT c FROM Cours c" sélectionne littéralement des instances d'Objet Cours.
     * 
     * Explications de la ligne ci-dessous :
     * - "JOIN c.etudiants e" demande à JPA d'exploiter la relation @ManyToMany pour fouiller les liens.
     * - "DISTINCT" est un filtre mathématique : il évite d'afficher le cours "Maths" 50 fois si 50 étudiants y sont inscrits !
     * 
     * Rôle final : Demande la liste de tous les cours qui ne sont pas vides (qui ont au moins 1 étudiant inscrit).
     */
    @Query("SELECT DISTINCT c FROM Cours c JOIN c.etudiants e")
    List<Cours> findCoursAvecEtudiants();
}

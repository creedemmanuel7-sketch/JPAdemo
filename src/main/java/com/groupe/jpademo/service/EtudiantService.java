package com.groupe.jpademo.service;

import com.groupe.jpademo.entity.Cours;
import com.groupe.jpademo.entity.Etudiant;
import com.groupe.jpademo.repository.CoursRepository;
import com.groupe.jpademo.repository.EtudiantRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Service — C'est la couche MÉTIA qui contient l'intelligence de l'application.
 * Les Controllers ne doivent jamais manipuler la base de données directement.
 *
 * @Service indique à Spring d'instancier cette classe au démarrage (c'est un Bean).
 */
@Service
public class EtudiantService {

    // @Autowired : "Injection de dépendances". 
    // Au lieu de faire "etudiantRepo = new EtudiantRepository()", 
    // on demande à Spring de nous fournir l'instance qu'il a créée.
    @Autowired
    private EtudiantRepository etudiantRepo;

    @Autowired
    private CoursRepository coursRepo;

    // =========================================================================
    //  CRUD Étudiant (Create, Read, Update, Delete)
    // =========================================================================

    /**
     * @Transactional : C'EST CRUCIAL !
     * Spring ouvre une "Transaction" base de données avant l'exécution de la méthode.
     * S'il n'y a pas d'erreur, Spring fait un COMMIT (sauvegarde définitive).
     * Si une Exception (erreur) survient au milieu de la méthode, Spring fait un ROLLBACK
     * (tout est annulé, aucune donnée n'est corrompue).
     */
    @Transactional
    public Etudiant sauvegarder(Etudiant etudiant) {
        return etudiantRepo.save(etudiant); // Appel basique du repository
    }

    // Pas besoin de @Transactional pour de la simple lecture
    public List<Etudiant> tousLesEtudiants() {
        return etudiantRepo.findAll();
    }

    public Etudiant trouverParId(Long id) {
        // Optional.orElseThrow : Si l'étudiant avec cet ID n'existe pas, on lance une erreur propre.
        return etudiantRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Étudiant introuvable, id = " + id));
    }

    @Transactional
    public Etudiant mettreAJour(Long id, Etudiant donnees) {
        // 1. On charge l'étudiant depuis la base. À partir d'ici, l'objet 'e' est dans l'état MANAGED.
        Etudiant e = trouverParId(id);
        
        // 2. On modifie ses valeurs en mémoire Java.
        e.setNom(donnees.getNom());
        e.setPrenom(donnees.getPrenom());
        e.setEmail(donnees.getEmail());
        e.setAge(donnees.getAge());
        e.setFiliere(donnees.getFiliere());
        
        // MAGIE JPA : Parce que la méthode est @Transactional et que 'e' est MANAGED, 
        // pas besoin d'appeler etudiantRepo.save(). Hibernate détecte que l'objet a changé 
        // et générera l'UPDATE SQL tout seul à la fin de la méthode !
        return e; 
    }

    @Transactional
    public void supprimer(Long id) {
        Etudiant e = trouverParId(id);
        // Règle d'or en JPA avec les ManyToMany : avant de supprimer un étudiant, 
        // il faut casser manuellement les liens bidirectionnels avec ses cours, 
        // sinon Hibernate risque de déclencher une contrainte d'intégrité SQL.
        for (Cours c : e.getCours()) {
            c.getEtudiants().remove(e);
        }
        e.getCours().clear();
        
        etudiantRepo.delete(e); // Suppression réelle en base
    }

    // =========================================================================
    //  Inscriptions (Gestion logicielle de la relation ManyToMany)
    // =========================================================================

    @Transactional
    public Etudiant inscrire(Long etudiantId, Long coursId) {
        Etudiant e = trouverParId(etudiantId);
        Cours c = coursRepo.findById(coursId)
            .orElseThrow(() -> new RuntimeException("Cours introuvable, id = " + coursId));
            
        // Si l'étudiant n'a pas déjà ce cours, on utilise notre méthode "Helper" définie dans Etudiant.java
        // qui met à jour les DEUX sens de la relation (Etudiant -> Cours et Cours -> Etudiant).
        if (!e.getCours().contains(c)) {
            e.ajouterCours(c);
        }
        
        // Le save() ici mettra à jour la table de jointure "inscriptions"
        return etudiantRepo.save(e);
    }

    @Transactional
    public Etudiant desinscrire(Long etudiantId, Long coursId) {
        Etudiant e = trouverParId(etudiantId);
        Cours c = coursRepo.findById(coursId)
            .orElseThrow(() -> new RuntimeException("Cours introuvable, id = " + coursId));
            
        // Utilisation de la méthode Helper inverse
        e.retirerCours(c);
        return etudiantRepo.save(e);
    }

    // =========================================================================
    //  Appels JPQL (Requêtes spécifiques)
    // =========================================================================

    // Ces appels délèguent simplement le travail aux requêtes que nous avons créées
    // dans EtudiantRepository.
    public List<Etudiant> rechercherParFiliere(String filiere) {
        return etudiantRepo.findByFiliere(filiere);
    }

    public List<Etudiant> rechercherParNom(String nom) {
        return etudiantRepo.findByNomContainingIgnoreCase(nom);
    }

    public List<Etudiant> etudiantsMajeurs() {
        return etudiantRepo.findByAgeGreaterThan(17);
    }

    public List<Etudiant> etudiantsParCours(Long coursId) {
        return etudiantRepo.findEtudiantsByCours(coursId);
    }

    /** Convertit les Object[] renvoyés par notre requête JPQL GROUP BY en un Map (Dictionnaire Java) clé-valeur. */
    public Map<String, Long> statistiquesParFiliere() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (Object[] row : etudiantRepo.countParFiliere()) {
            stats.put((String) row[0], (Long) row[1]); // Colonne 1 : Filière, Colonne 2 : Nombre
        }
        return stats;
    }

    // =========================================================================
    //  CRUD Cours (délégué)
    // =========================================================================
    // Pour simplifier l'application, on a mis les basiques du Cours ici.

    public List<Cours> tousCours() {
        return coursRepo.findAll();
    }

    @Transactional
    public Cours sauvegarderCours(Cours cours) {
        return coursRepo.save(cours);
    }

    public Cours trouverCoursParId(Long id) {
        return coursRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Cours introuvable, id = " + id));
    }

    @Transactional
    public void supprimerCours(Long id) {
        coursRepo.deleteById(id);
    }
}

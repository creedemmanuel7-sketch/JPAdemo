package com.groupe.jpademo.service;

// IMPORTATIONS (Les briques de notre architecture)
// -------------------------------------------------------------------------
import com.groupe.jpademo.entity.Cours;
import com.groupe.jpademo.entity.Etudiant;
import com.groupe.jpademo.repository.CoursRepository;
import com.groupe.jpademo.repository.EtudiantRepository;
// L'outil magique pour sécuriser les bases de données (Transactions)
import jakarta.transaction.Transactional;
// L'outil d'usine à objets de Spring
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * LA CLASSE SERVICE : EtudiantService (Le "Cerveau" de l'application)
 * -------------------------------------------------------------------------
 * NOTION TRÈS IMPORTANTE D'ARCHITECTURE (POO) : 
 * En bonne ingénierie logicielle, un Contrôleur Web est "bête", il ne sait que lire des clics Internet.
 * Le Repository est "bête", il ne sait que parler à la BDD.
 * 
 * Le "Service", c'est la Couche Métier (Business Layer). C'est lui qui contient TOUTE l'intelligence, 
 * les algorithmes, les mathématiques et les règles strictes de l'école (Exemple métier : "On ne peut pas 
 * désinscrire un élève d'un cours s'il n'a pas validé ses bulletins").
 */

// @Service : (Spring Boot)
// Encore une étiquette magique. Elle avertit l'usine Spring : "Cette classe est le cerveau central de l'appli. Instancie-la  
// (fais un 'new EtudiantService()') une seule fois au démarrage, garde-la précieusement cachée en RAM, et prête-la 
// aux Controllers Web diredctement lorsqu'ils en ont besoin". C'est le design pattern "Singleton".
@Service
public class EtudiantService {

    // ---------------------------------------------------------------------
    // 1. INJECTION DE DÉPENDANCES (Le couplage lâche)
    // ---------------------------------------------------------------------

    /**
     * @Autowired : "L'Auto-Câblage" magique !
     * Au lieu de faire un couplage fort en dur comme ceci : `EtudiantRepository repo = new EtudiantRepository();`
     * (qui d'ailleurs ne marcherait pas car c'est une interface vide), on exige que Spring injecte 
     * le "Faux Objet Proxy" (créé dynamiquement pour la base de données) directement dans cette variable !
     */
    @Autowired
    private EtudiantRepository etudiantRepo;

    @Autowired
    private CoursRepository coursRepo;

    // =========================================================================
    //  2. RUDIMENTS DU CRUD (Create, Read, Update, Delete)
    // =========================================================================

    /**
     * LE GRAAL DE L'APPLICATION : @Transactional
     * -------------------------------------------------------------------------
     * Rôle : Quand on écrit dans une grosse Base De Données, si le courant électrique coupe à la moitié, 
     * la BDD entière est corrompue !
     * Cette annotation crée donc un "tunnel sécurisé" (Une Transaction).
     * 1. Spring dit à Hibernate : "Bloque tout le reste, on commence".
     * 2. Le code Java s'exécute ligne par ligne.
     * 3a. S'il n'y a AUCUN crash Java (Exception) : Spring crie "COMMIT !" et la base sauvegarde TOUT pour de vrai et définitivement.
     * 3b. S'il y a un pauvre bug Java au milieu (ex: l'élève n'existe plus) : Spring crie "ROLLBACK !" et la base de données revient 
     *     instantanément dans le passé pour annuler tout ce qui a été touché ! Zéro corruption !
     */
    @Transactional
    public Etudiant sauvegarder(Etudiant etudiant) {
        return etudiantRepo.save(etudiant); // On donne l'ordre final d'INSERT INTO via le Proxy.
    }

    // Pas besoin de @Transactional ici, car on ne fait QUE lire (pas de risque de corruption grave de la base).
    public List<Etudiant> tousLesEtudiants() {
        return etudiantRepo.findAll();
    }

    public Etudiant trouverParId(Long id) {
        // NOTION POO : L'Objet Optional<> (Boîte potentiellement vide)
        // findById() ramène un `Optional`. S'il est vide (.orElseThrow), on lance violemment 
        // une grosse alarme (Exception) pour faire crasher le code proprement au lieu d'avoir un immonde "NullPointerException".
        return etudiantRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Crash contrôlé : Étudiant introuvable avec l'id = " + id));
    }

    /**
     * LE MIRACLE POO DES OBJETS "MANAGED" (L'UPDATE MAGIQUE)
     */
    @Transactional
    public Etudiant mettreAJour(Long id, Etudiant donneesEcran) {
        
        // 1. On charge l'étudiant véridique depuis la base H2. 
        // TRÈS IMPORTANT : Puisqu'on est dans un tunnel sécurisé @Transactional, cet objet 'e' 
        // n'est pas un simple objet Java standard volant. Il passe à l'état "MANAGED" (surveillé comme le lait sur le feu par Hibernate).
        Etudiant e = trouverParId(id);
        
        // 2. On modifie innocemment ses valeurs en mémoire vive Java (RAM).
        e.setNom(donneesEcran.getNom());
        e.setPrenom(donneesEcran.getPrenom());
        e.setEmail(donneesEcran.getEmail());
        e.setAge(donneesEcran.getAge());
        e.setFiliere(donneesEcran.getFiliere());
        
        // 3. REGARDEZ TRÈS BIEN : Il n'y a AUCUN appel final du genre `etudiantRepo.save(e)`.
        // C'est strictement volontaire ! À la toute fin de la méthode, quand le @Transactional va déclencher son "COMMIT", 
        // Hibernate va scanner silencieusement l'objet 'e'. Il verra par miracle qu'il est devenu différent de la version stockée sur le disque dur, 
        // et l'outil va générer "TOUT SEUL" la formidable ligne SQL `UPDATE table SET ...` ! C'est la beauté de la POO avec JPA.
        return e; 
    }

    @Transactional
    public void supprimer(Long id) {
        Etudiant e = trouverParId(id);
        
        // RÈGLE D'OR EN POO AVEC LE @ManyToMany : Le nettoyage manuel d'avant-guerre !
        // Si on supprime brutalement l'étudiant de l'école entière, la BDD va planter en émettant une alarme de "Violation de contrainte d'intégrité" 
        // à cause de la table de jointure "inscriptions" qui pointait sur son nom !
        // On DOIT donc d'abord prendre tous les cours de l'élève en mémoire, et effacer prudemment l'élève de la liste de chacun de ces cours.
        for (Cours c : e.getCours()) {
            c.getEtudiants().remove(e);
        }
        e.getCours().clear(); // Et on finit en vidant brutalement sa propre liste.
        
        // Maintenant, et seulement maintenant, le pauvre étudiant peut être supprimé et effacé sans que l'école ne s'effondre.
        etudiantRepo.delete(e); 
    }

    // =========================================================================
    //  3. L'ALGORITHME D'INSCRIPTION (Lien virtuel vers table jointure)
    // =========================================================================

    @Transactional
    public Etudiant inscrire(Long etudiantId, Long coursId) {
        
        // On fait charger au Cerveau (le Service) les deux entités directement depuis la BDD.
        Etudiant e = trouverParId(etudiantId);
        Cours c = coursRepo.findById(coursId)
            .orElseThrow(() -> new RuntimeException("Cours introuvable, id = " + coursId));
            
        // NOTION POO AVANCÉE : On protège gravement le code avec un contrôle "if" métier.
        // "La liste interne des cours possédés par l'élève 'e' CONTIENT-T-ELLE déjà cet objet spécifique cours 'c' ?"
        if (!e.getCours().contains(c)) {
            // Si non, on utilise notre fameux "Helper" synchronisé créé directement dans le fichier `Etudiant.java`
            // pour rajouter le cours OBLIGATOIREMENT à l'étudiant, *ET* l'étudiant rattaché au cours !
            e.ajouterCours(c);
        }
        
        // Hibernate va frénétiquement détecter que les grandes listes en RAM des objets e et c ont été subtilement modifiées (grâce à .add).
        // Pendant le Commit du majestueux tunnel @Transactional, il va créer EN DOUCEUR une nouvelle connexion parfaite (ligne) 
        // dans la 3ème table de jointure invisible "inscriptions" en SQL. Aucun dialecte complexe n'est à gérer pour le développeur.
        return etudiantRepo.save(e);
    }

    @Transactional
    public Etudiant desinscrire(Long etudiantId, Long coursId) {
        Etudiant e = trouverParId(etudiantId);
        Cours c = coursRepo.findById(coursId)
            .orElseThrow(() -> new RuntimeException("Cours introuvable, id = " + coursId));
            
        // Immédiate Utilisation de la méthode Helper inverse pour faire divorcer les deux objets (Retire la bague dans les deux sens).
        e.retirerCours(c);
        
        // Le logiciel détecte le brutal divorce Java et exigera sereinement l'ordre redoutable `DELETE FROM inscriptions ...` SQL en base en coulisses.
        return etudiantRepo.save(e);
    }

    // =========================================================================
    //  4. LE RELAIS DU REPOSITORY (Séparation stricte des préoccupations)
    // =========================================================================

    // C'est le principe cardinal d'encapsulation de l'architecture. Le Contrôleur Web commande poliment à ce Service pur, 
    // et ce Service seul ordonne au Proxy Repository de faire la fouille SQL de bas niveau.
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

    /** 
     * NOTION DE POO : Les super 'MAP' (Dictionnaire Java).
     * La BDD relationnelle antique nous a pitoyablement renvoyé un vieux tableau Java brut format "Object[]" horrible (Index 0 = "Filière", Index 1 = "Clics totals").
     * On va convertir illico-presto cette laideur SQL dans une très belle structure de données classieuse en POO : La Map (Map<String, Long>).
     * Ce dictionnaire fera correspondre magiquement et lisiblement les mots-clés : c'est-à-dire une Clé "Maths" -> pour la Valeur 45, et "Info" -> pour la ligne 12.
     */
    public Map<String, Long> statistiquesParFiliere() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (Object[] row : etudiantRepo.countParFiliere()) {
            stats.put((String) row[0], (Long) row[1]); 
        }
        return stats;
    }

    // =========================================================================
    //  4.5 VÉRIFICATIONS DE SÉCURITÉ (Emails uniques)
    // =========================================================================

    public boolean emailExisteDeja(String email) {
        return etudiantRepo.existsByEmail(email);
    }

    public boolean emailUtiliseParAutre(String email, Long id) {
        return etudiantRepo.existsByEmailAndIdNot(email, id);
    }

    // =========================================================================
    //  5. CRUD COURS (Tolérance architecturale)
    // =========================================================================
    // En théorie absolue des architectures logicielles immenses, il nous faudrait scrupuleusement coder un fichier "CoursService.java" gigantesque réservé pour ces 4 méthodes solitaires.
    // Mais pour ne pas alourdir fastidieusement l'application de démo devant l'éxaminateur, nous avons délégué le pouvoir absolu au même chef central ici bas.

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

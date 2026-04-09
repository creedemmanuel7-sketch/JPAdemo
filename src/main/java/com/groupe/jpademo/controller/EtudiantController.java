package com.groupe.jpademo.controller;

// IMPORTATIONS (Le centre de tri HTTP)
// -------------------------------------------------------------------------
import com.groupe.jpademo.entity.Cours;
import com.groupe.jpademo.entity.Etudiant;
import com.groupe.jpademo.service.EtudiantService;
// Le videur de sécurité (Validation)
import jakarta.validation.Valid;
// Les outils magiques de Spring Web (Controller, Model, GetMapping...)
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * LA CLASSE CONTRÔLEUR PRINCIPALE : EtudiantController
 * -------------------------------------------------------------------------
 * Rôle : C'est le boss du Web, le "C" de l'architecture MVC (Modèle, Vue, Contrôleur).
 * 
 * Son travail en 6 étapes :
 * 1. L'utilisateur (le navigateur) tape une URL ou clique sur un bouton.
 * 2. Ce Controller intercepte l'appel.
 * 3. Il téléphone au Service métier (le Modèle) pour qu'il aille chercher les données dans la base JPA.
 * 4. Il charge les objets récupérés dans la grosse valise rouge (le "Model").
 * 5. Il renvoie la valise au fichier HTML correspondant (la Vue, ex: "etudiants/detail.html").
 * 6. Thymeleaf ouvre la valise, compile le HTML final, et le renvoie sur l'écran du client.
 */

// @Controller : (Spring Boot) Déclare que cette classe est un Chef de Gare Web ouvert sur Internet.
@Controller

// @RequestMapping("/etudiants") : (Spring Boot) "Factorisation" d'URL.
// Toutes les routes définies dans cette classe commenceront secrètement par "http://localhost:8080/etudiants".
@RequestMapping("/etudiants")
public class EtudiantController {

    // ---------------------------------------------------------------------
    // 1. INJECTION DE DÉPENDANCE (Le fil rouge de Spring)
    // ---------------------------------------------------------------------
    /**
     * @Autowired : On ordonne à Spring Boot de connecter automatiquement le Service (qui gère la BDD) à ce Contrôleur.
     * Fini les anciens "EtudiantService service = new EtudiantService();" ! Spring gère une instance unique.
     */
    @Autowired
    private EtudiantService service;

    // =========================================================================
    //  LECTURE (Liste principale et Barres de Recherche)
    // =========================================================================

    /**
     * @GetMapping sans rien derrière (intercepte l'URL vide "/etudiants")
     * 
     * @RequestParam : C'est ce qui nous permet de lire les variables tapées dans l'URL. 
     * Exemple Magique : Si l'URL est "http://localhost:8080/etudiants?recherche=Kofi"
     * Spring va extirper "Kofi" et le ranger dans la variable Java `String recherche`.
     */
    @GetMapping
    public String liste(
            @RequestParam(required = false) String recherche, // Paramètre de la barre de recherche
            @RequestParam(required = false) String filiere,   // Paramètre du filtre de la filière
            Model model) { // La fameuse valise pour le HTML

        List<Etudiant> etudiants;

        // 1. Logique métier : Que demande l'utilisateur ?
        // Si l'utilisateur a rempli la barre de recherche...
        if (recherche != null && !recherche.isBlank()) {
            etudiants = service.rechercherParNom(recherche); // Appel sécurisé au Service (qui va générer la recherche SQL LIKE)
            model.addAttribute("recherche", recherche); // On garde le mot cherché en mémoire pour l'afficher sur l'écran
        
        // Si l'utilisateur a cliqué sur le filtre d'une filière...
        } else if (filiere != null && !filiere.isBlank()) {
            etudiants = service.rechercherParFiliere(filiere);
            model.addAttribute("filiereActive", filiere);
            
        // Si aucune recherche, on affiche tout le monde massivement !
        } else {
            etudiants = service.tousLesEtudiants();
        }

        // 2. Préparation de la valise
        // On glisse les étudiants trouvés et des statistiques dans le sac "model" pour que le HTML (Thymeleaf) s'amuse avec.
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("stats", service.statistiquesParFiliere());
        model.addAttribute("totalEtudiants", service.tousLesEtudiants().size());
        
        // 3. Renvoi vers la Vue (Thymeleaf saura qu'il doit ouvrir "src/main/resources/templates/etudiants/liste.html")
        return "etudiants/liste"; 
    }

    // =========================================================================
    //  DÉTAIL D'UN ÉTUDIANT (Où on exploite le fameux @ManyToMany)
    // =========================================================================

    /**
     * @PathVariable : L'URL est dynamique. L'accolade {id} est un trou.
     * Ex: "/etudiants/12" donnera id = 12L en Java.
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        
        // 1. On va chercher le dossier de l'étudiant n°12 via JPA.
        Etudiant e = service.trouverParId(id);
        model.addAttribute("etudiant", e);
        
        // 2. Le casse-tête du menu déroulant (liste des cours disponibles) !
        // Sur sa page profil, on veut lui proposer de s'inscrire à de nouveaux cours.
        // Si on affichait TOUS les cours, il pourrait s'inscrire à un cours qu'il a DÉJÀ.
        
        // On récupère TOUS les cours de l'école (copie en RAM)...
        List<Cours> tousLesCours = new ArrayList<>(service.tousCours());
        // ...et on SOUSTRAIT (removeAll) les cours auxquels l'étudiant précis (e) participe déjà (.getCours()).
        // NB: Les Listes générées par Hibernate sont figées. C'est pour ça qu'on fait un "new ArrayList<>()" autour.
        tousLesCours.removeAll(new ArrayList<>(e.getCours()));
        
        // On balance seulement les cours "autorisés" au HTML !
        model.addAttribute("coursDisponibles", tousLesCours);
        
        return "etudiants/detail";
    }

    // =========================================================================
    //  FORMULAIRE DE CRÉATION
    // =========================================================================

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        // Thymeleaf est strict : même un formulaire vierge (GET) a besoin d'un "moule" vide pour générer ses colonnes de texte "th:field".
        model.addAttribute("etudiant", new Etudiant());
        model.addAttribute("action", "Créer");
        return "etudiants/formulaire";
    }

    /**
     * @PostMapping : Gère UNIQUEMENT le bouton bleu de soumission (<form method="post">).
     * @Valid : Vérifie la classe Etudiant (@NotBlank, @Email) AVANT de la traiter.
     * @ModelAttribute : Re-matérialise l'Objet "Etudiant" d'après les cases cochées à l'écran par l'utilisateur.
     */
    @PostMapping("/nouveau")
    public String creer(
            @Valid @ModelAttribute Etudiant etudiant,
            BindingResult result, // Ce pot de confiture retient jalousement les erreurs remontées par @Valid
            Model model,
            RedirectAttributes redirect) {

        // --- VERIFICATION DE DOUBLON (Email Unique) ---
        // Avant d'essayer de sauvegarder, on demande au Service si cet email existe déjà.
        if (service.emailExisteDeja(etudiant.getEmail())) {
            // "rejectValue" : Ajoute manuellement une erreur sur le champ "email".
            // Cela permet d'afficher le message d'erreur rouge directement sous l'input email dans l'HTML.
            result.rejectValue("email", "error.user", "Cet email est déjà utilisé par un autre étudiant !");
        }

        // Si le BindingResult a trouvé des erreurs (ex: étudiant de 5 ans ou email en doublon)...
        if (result.hasErrors()) {
            model.addAttribute("action", "Créer");
            // ... on n'enregistre rien, on reaffiche le formulaire en rouge !
            return "etudiants/formulaire"; 
        }

        // Si tout est beau, on commande l'INSERT INTO au Service !
        service.sauvegarder(etudiant);
        
        // On prépare un mini-message vert flash qui survivra uniquement au prochain rechargement de page.
        redirect.addFlashAttribute("succes", "Étudiant « " + etudiant.getPrenom() + " " + etudiant.getNom() + " » créé avec succès !");
        
        // On renvoie un ordre de Redirection pure vers la route "GET /etudiants" (anti-F5 !).
        return "redirect:/etudiants";
    }

    // =========================================================================
    //  FORMULAIRE DE MODIFICATION (UPDATE SQL)
    // =========================================================================

    // On ouvre un formulaire, mais cette fois-ci il est PRÉ-REMPLI !
    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model) {
        model.addAttribute("etudiant", service.trouverParId(id)); // Hibernate trouve l'élève, et le file au HTML (qui pré-remplit les inputs).
        model.addAttribute("action", "Modifier");
        return "etudiants/formulaire";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @Valid @ModelAttribute Etudiant donneesEcran,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        // --- VERIFICATION DE DOUBLON (Email Unique) ---
        // On vérifie si l'email saisi appartient à un AUTRE étudiant que celui qu'on modifie !
        if (service.emailUtiliseParAutre(donneesEcran.getEmail(), id)) {
            result.rejectValue("email", "error.user", "Cet email est déjà pris par quelqu'un d'autre !");
        }

        if (result.hasErrors()) {
            model.addAttribute("action", "Modifier");
            return "etudiants/formulaire";
        }

        // On appelle le bloc UPDATE spécial du Service, qui fusionnera intelligemment.
        service.mettreAJour(id, donneesEcran);
        
        redirect.addFlashAttribute("succes", "Étudiant mis à jour avec succès dans la base !");
        // Et bam, on le redirige directement sur la page "Détail" de SES données à lui "/etudiants/5".
        return "redirect:/etudiants/" + id;
    }

    // =========================================================================
    //  SUPPRESSION (DELETE SQL)
    // =========================================================================

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        Etudiant e = service.trouverParId(id);
        String nom = e.getPrenom() + " " + e.getNom(); // On sauvegarde le nom en RAM juste pour l'afficher sur le popup de confirmation.
        
        service.supprimer(id); // Exécution de l'algorithme kamikaze dans la BDD.
        
        redirect.addFlashAttribute("succes", "Étudiant « " + nom + " » effacé des registres de l'Université.");
        return "redirect:/etudiants";
    }

    // =========================================================================
    //  LE DÉFI DE L'EXPOSÉ : GESTION DU @ManyToMany (INSCRIPTIONS)
    // =========================================================================
    // C'est ici que l'on peuple cette fameuse "table de jointure" (inscriptions) H2, sans taper de SQL !

    // Ex: /etudiants/5/inscrire/12 (Inscrit l'étudiant ayant l'ID 5 au cours ayant l'ID 12)
    @PostMapping("/{etudiantId}/inscrire/{coursId}")
    public String inscrire(@PathVariable Long etudiantId, @PathVariable Long coursId, RedirectAttributes redirect) {
        
        // Le Contrôleur est un peu bête, il dit simplement au Service : "Prends ce chiffre 5, prends ce chiffre 12, et gère le reste !"
        // Car le Service possède @Transactional et peut tout annuler en cas de pépin au milieu du traitement.
        service.inscrire(etudiantId, coursId); 
        
        redirect.addFlashAttribute("succes", "Inscription confirmée dans la base !");
        // On reste sur la belle page de détail de l'élève !
        return "redirect:/etudiants/" + etudiantId; 
    }

    @PostMapping("/{etudiantId}/desinscrire/{coursId}")
    public String desinscrire(@PathVariable Long etudiantId, @PathVariable Long coursId, RedirectAttributes redirect) {
        service.desinscrire(etudiantId, coursId);
        redirect.addFlashAttribute("succes", "Désinscription effectuée de la table d'association.");
        return "redirect:/etudiants/" + etudiantId;
    }

    // =========================================================================
    //  QUARTIER LIBRE : LA PAGE "REQUÊTES" (Pour épater le professeur)
    // =========================================================================

    /**
     * "http://localhost:8080/etudiants/requetes?type=majeurs"
     * Cette page a été spécifiquement conçue pour prouver au professeur la puissance magique 
     * des requêtes personnalisées (et dérivées) de Spring Data JPA.
     */
    @GetMapping("/requetes")
    public String pageRequetes(
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "17") int age, // Par défaut c'est 17 ans
            @RequestParam(required = false) Long coursId,
            Model model) {

        model.addAttribute("tousCours", service.tousCours());
        model.addAttribute("age", age);
        model.addAttribute("type", type);

        // Cet algorithme filtre le type de bouton sur lequel on a cliqué sur l'écran "Requêtes Avancées".
        if ("majeurs".equals(type)) {
            // Appelle magiquement "findByAgeGreaterThan(17)"
            model.addAttribute("resultats", service.etudiantsMajeurs());
            model.addAttribute("titreResultat", "Étudiants de plus de 17 ans");
            
        } else if ("parCours".equals(type) && coursId != null) {
            // Appelle notre requête custom JPQL (SELECT e FROM Etudiant e JOIN e.cours...) 
            // C'est la preuve d'une recherche en lisant la table de jointure du ManyToMany !
            model.addAttribute("resultats", service.etudiantsParCours(coursId));
            Cours c = service.trouverCoursParId(coursId);
            model.addAttribute("titreResultat", "Étudiants inscrits à : " + c.getIntitule());
            model.addAttribute("coursSelectionne", coursId);
            
        } else if ("stats".equals(type)) {
            // Appelle le `SELECT e.filiere, COUNT(e) GROUP BY e.filiere` (Du SQL très lourd, géré en 1 ligne côté Java)
            model.addAttribute("statsFiliere", service.statistiquesParFiliere());
            model.addAttribute("titreResultat", "Tableau de statistiques H2 par filière");
        }

        return "etudiants/requetes";
    }
}

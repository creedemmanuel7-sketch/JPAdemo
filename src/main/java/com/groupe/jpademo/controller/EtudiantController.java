package com.groupe.jpademo.controller;

import com.groupe.jpademo.entity.Cours;
import com.groupe.jpademo.entity.Etudiant;
import com.groupe.jpademo.service.EtudiantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller Spring MVC — Le point de rencontre entre l'utilisateur Web et l'application Java.
 *
 * Pattern MVC (Modèle, Vue, Contrôleur) :
 *   1. L'utilisateur clique sur un lien ou valide un formulaire (ex: GET /etudiants/1).
 *   2. Ce Controller intercepte l'URL.
 *   3. Le Controller demande les données au Service métier (le Modèle).
 *   4. Il charge ces données dans le sac "Model".
 *   5. Il renvoie le nom du fichier HTML (la Vue, ex: "etudiants/detail.html").
 *   6. Thymeleaf génère le visuel final avec les données du sac.
 */
@Controller
// @RequestMapping("/etudiants") : Toutes les URLs de cette classe commenceront par /etudiants
@RequestMapping("/etudiants")
public class EtudiantController {

    // Injection du chef d'orchestre
    @Autowired
    private EtudiantService service;

    // =========================================================================
    //  Liste principale et Recherche
    // =========================================================================

    /**
     * @GetMapping sans paramètre : intercepte "http://localhost:8080/etudiants"
     * 
     * @RequestParam permet de lire les données tapées dans l'URL. 
     * Exemple : http://localhost:8080/etudiants?recherche=Kofi
     */
    @GetMapping
    public String liste(
            @RequestParam(required = false) String recherche,
            @RequestParam(required = false) String filiere,
            Model model) {

        List<Etudiant> etudiants;

        // Si l'utilisateur a utilisé la barre de recherche...
        if (recherche != null && !recherche.isBlank()) {
            etudiants = service.rechercherParNom(recherche); // Appel JPQL (LIKE)
            model.addAttribute("recherche", recherche);
        } else if (filiere != null && !filiere.isBlank()) {
            etudiants = service.rechercherParFiliere(filiere); // Appel JPQL par filière
            model.addAttribute("filiereActive", filiere);
        } else {
            // Sinon on affiche tout le monde.
            etudiants = service.tousLesEtudiants();
        }

        // On glisse toutes les données dans le sac "model" pour que Thymeleaf les lise.
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("stats", service.statistiquesParFiliere());
        model.addAttribute("totalEtudiants", service.tousLesEtudiants().size());
        
        return "etudiants/liste"; // Renvoie vers src/main/resources/templates/etudiants/liste.html
    }

    // =========================================================================
    //  Détail d'un étudiant (Avec relation ManyToMany)
    // =========================================================================

    /**
     * L'URL est dynamique grâce aux accolades {id}. 
     * Ex: /etudiants/1 exécutera cette méthode avec id = 1.
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        // 1. On cherche l'étudiant via JPA
        Etudiant e = service.trouverParId(id);
        model.addAttribute("etudiant", e);
        
        // 2. Logique pour le menu déroulant : On veut afficher uniquement les cours 
        // auxquels l'étudiant n'est PAS ENCORE inscrit.
        // On récupère TOUS les cours de la base (copie)...
        List<Cours> tousLesCours = new ArrayList<>(service.tousCours());
        // ...et on soustrait (removeAll) les cours que l'étudiant a déjà.
        // On est obligés d'utiliser de nouvelles ArrayList() car la liste générée par
        // Hibernate pour e.getCours() est une collection spéciale non-mutable !
        tousLesCours.removeAll(new ArrayList<>(e.getCours()));
        
        model.addAttribute("coursDisponibles", tousLesCours);
        return "etudiants/detail";
    }

    // =========================================================================
    //  Formulaire de création
    // =========================================================================

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        model.addAttribute("action", "Créer");
        return "etudiants/formulaire";
    }

    /**
     * @PostMapping intercepte l'envoi du formulaire (méthode="POST" en HTML).
     * @Valid déclenche l'inspection Java (vérifie le @NotBlank, le @Min, le @Email de l'Entité).
     */
    @PostMapping("/nouveau")
    public String creer(
            @Valid @ModelAttribute Etudiant etudiant,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            model.addAttribute("action", "Créer");
            return "etudiants/formulaire"; // Retourne sur la page avec des messages d'erreur.
        }

        service.sauvegarder(etudiant);
        redirect.addFlashAttribute("succes", "Étudiant « " + etudiant.getPrenom() + " " + etudiant.getNom() + " » créé avec succès !");
        return "redirect:/etudiants";
    }

    // =========================================================================
    //  Formulaire de modification (Update)
    // =========================================================================

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model) {
        // On récupère l'étudiant depuis la base pour pré-remplir les champs HTML
        model.addAttribute("etudiant", service.trouverParId(id));
        model.addAttribute("action", "Modifier");
        return "etudiants/formulaire";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @Valid @ModelAttribute Etudiant donnees,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            model.addAttribute("action", "Modifier");
            return "etudiants/formulaire";
        }

        service.mettreAJour(id, donnees);
        redirect.addFlashAttribute("succes", "Étudiant mis à jour avec succès !");
        // On redirige l'utilisateur vers la page détail de SES données.
        return "redirect:/etudiants/" + id;
    }

    // =========================================================================
    //  Suppression
    // =========================================================================

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        Etudiant e = service.trouverParId(id);
        String nom = e.getPrenom() + " " + e.getNom(); // on garde le nom pour le message Popup
        service.supprimer(id);
        redirect.addFlashAttribute("succes", "Étudiant « " + nom + " » supprimé.");
        return "redirect:/etudiants";
    }

    // =========================================================================
    //  Inscriptions / Désinscriptions aux Cours (Mise à jour table de jointure)
    // =========================================================================

    @PostMapping("/{etudiantId}/inscrire/{coursId}")
    public String inscrire(@PathVariable Long etudiantId, @PathVariable Long coursId, RedirectAttributes redirect) {
        service.inscrire(etudiantId, coursId); // Appelle l'intelligence du @Transactional
        redirect.addFlashAttribute("succes", "Inscription effectuée !");
        return "redirect:/etudiants/" + etudiantId; // Reste sur la page détail
    }

    @PostMapping("/{etudiantId}/desinscrire/{coursId}")
    public String desinscrire(@PathVariable Long etudiantId, @PathVariable Long coursId, RedirectAttributes redirect) {
        service.desinscrire(etudiantId, coursId);
        redirect.addFlashAttribute("succes", "Désinscription effectuée.");
        return "redirect:/etudiants/" + etudiantId;
    }

    // =========================================================================
    //  Page Spéciale : Démonstration des requêtes JPQL avancées
    // =========================================================================

    @GetMapping("/requetes")
    public String pageRequetes(
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "17") int age,
            @RequestParam(required = false) Long coursId,
            Model model) {

        model.addAttribute("tousCours", service.tousCours());
        model.addAttribute("age", age);
        model.addAttribute("type", type);

        // Cette méthode gère le comportement de 3 boutons (formulaires) différents.
        // Chaque bouton envoie un paramètre "type" spécifique.
        if ("majeurs".equals(type)) {
            model.addAttribute("resultats", service.etudiantsMajeurs());
            model.addAttribute("titreResultat", "Étudiants de plus de 17 ans");
        } else if ("parCours".equals(type) && coursId != null) {
            model.addAttribute("resultats", service.etudiantsParCours(coursId));
            Cours c = service.trouverCoursParId(coursId);
            model.addAttribute("titreResultat", "Étudiants inscrits à : " + c.getIntitule());
            model.addAttribute("coursSelectionne", coursId);
        } else if ("stats".equals(type)) {
            model.addAttribute("statsFiliere", service.statistiquesParFiliere());
            model.addAttribute("titreResultat", "Statistiques par filière");
        }

        return "etudiants/requetes";
    }
}

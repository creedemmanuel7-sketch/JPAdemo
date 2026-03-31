package com.groupe.jpademo.controller;

import com.groupe.jpademo.entity.Cours;
import com.groupe.jpademo.service.EtudiantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * @RequestMapping("/cours") : Un "raccourci" très pratique.
 * Cela signifie que TOUTES les URLs gérées par ce fichier commenceront par "/cours".
 */
@Controller
@RequestMapping("/cours")
public class CoursController {

    // On injecte le Chef d'Orchestre (Service) pour faire le lien avec la BD
    @Autowired
    private EtudiantService service;

    /**
     * Gère : GET http://localhost:8080/cours
     */
    @GetMapping
    public String liste(Model model) {
        // L'objet "Model" est le sac de voyage entre Java et HTML.
        // On y met la liste des cours récupérée depuis H2.
        model.addAttribute("cours", service.tousCours());
        // On retourne le nom du fichier HTML à afficher : src/main/resources/templates/cours/liste.html
        return "cours/liste";
    }

    /**
     * Ouvre la page du formulaire pour créer un cours vide.
     */
    @GetMapping("/nouveau")
    public String formulaire(Model model) {
        // On envoie un objet Cours() tout neuf à la page HTML pour que Thymeleaf puisse pré-remplir les champs.
        model.addAttribute("cours", new Cours());
        model.addAttribute("action", "Créer");
        return "cours/formulaire";
    }

    /**
     * Reçoit le clic sur le bouton "Soumettre" du formulaire HTML.
     * @Valid : Demande à Spring de vérifier les contraintes dans Cours.java (@NotBlank, @Min...)
     * @ModelAttribute : Récupère les données tapées par l'utilisateur dans les inputs HTML et recrée un objet 'Cours'.
     */
    @PostMapping("/nouveau")
    public String creer(
            @Valid @ModelAttribute Cours cours,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        // Si l'utilisateur a tapé de mauvaises données ("BindingResult" contient les erreurs),
        // on ré-affiche immédiatement le formulaire avec les messages d'erreur en rouge.
        if (result.hasErrors()) {
            model.addAttribute("action", "Créer");
            return "cours/formulaire";
        }
        
        // Tout est bon, on dit au Service de persister l'objet en base.
        service.sauvegarderCours(cours);
        
        // "addFlashAttribute" permet d'envoyer un message flash (qui ne s'affiche qu'une seule fois)
        // C'est très utilisé pour les popups "Enregistré avec succès !".
        redirect.addFlashAttribute("succes", "Cours « " + cours.getIntitule() + " » créé !");
        return "redirect:/cours";
    }

    /**
     * @PathVariable : Permet d'extraire la valeur "5" de l'URL "http://localhost:8080/cours/5/modifier"
     * et de l'injecter dans la variable Long id.
     */
    @GetMapping("/{id}/modifier")
    public String formulaireModif(@PathVariable Long id, Model model) {
        model.addAttribute("cours", service.trouverCoursParId(id));
        model.addAttribute("action", "Modifier");
        return "cours/formulaire";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @Valid @ModelAttribute Cours donnees,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            model.addAttribute("action", "Modifier");
            return "cours/formulaire";
        }
        
        // L'UPDATE en JPA : on charge le cours existant...
        Cours c = service.trouverCoursParId(id);
        // ...on modifie ses champs avec les nouvelles données du formulaire...
        c.setIntitule(donnees.getIntitule());
        c.setCredits(donnees.getCredits());
        // ...et on relance une sauvegarde par-dessus.
        service.sauvegarderCours(c);
        
        redirect.addFlashAttribute("succes", "Cours mis à jour !");
        return "redirect:/cours"; // Rechargement de la page liste
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        service.supprimerCours(id);
        redirect.addFlashAttribute("succes", "Cours supprimé.");
        return "redirect:/cours";
    }
}

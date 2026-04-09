package com.groupe.jpademo.controller;

// IMPORTATIONS (Le matériel de cuisine HTTP)
// -------------------------------------------------------------------------
import com.groupe.jpademo.entity.Cours;
import com.groupe.jpademo.service.EtudiantService;
// Outil de validation (le videur de boîte de nuit)
import jakarta.validation.Valid;
// Outils Spring Boot pour transformer cette classe Java en Serveur Web
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * LA CLASSE CONTRÔLEUR : CoursController
 * -------------------------------------------------------------------------
 * Rôle : C'est le "C" de l'architecture MVC (Le Contrôleur).
 * Imaginez que c'est le "Serveur du Restaurant" ou le "Gendarme de la route".
 * Les utilisateurs vont cliquer sur des liens dans leur navigateur (ex: "Voir les cours"). 
 * Ce fichier intercepte le clic, vérifie si c'est autorisé, demande les données au Service (la cuisine),
 * et enfin, apporte le plat fini sous-forme de valise à la page HTML (la Vue).
 * 
 * Fichiers liés :
 * - EtudiantService.java : Le Contrôleur n'a pas le droit de parler directement à la base JPA. Il donne ses ordres au Service.
 * - src/main/resources/templates/cours/*.html : C'est ici que ce Contrôleur envoie ses données finale pour l'affichage (Thymeleaf).
 */

// @Controller : L'étiquette magique qui signale à Spring Boot "Hé, cette classe n'est pas ordinaire. 
// C'est elle qui doit écouter les requêtes HTTP venant d'Internet (ou du localhost) !".
@Controller

// @RequestMapping("/cours") : Un raccourci très malin.
// Il factorise l'URL. Cela signifie que TOUTES les méthodes en dessous commenceront implicitement par "http://localhost:8080/cours".
@RequestMapping("/cours")
public class CoursController {

    // ---------------------------------------------------------------------
    // 1. INJECTION DE DÉPENDANCE (Le fil rouge)
    // ---------------------------------------------------------------------

    /**
     * @Autowired : C'est le fameux concept d'"Injection de Dépendances".
     * Au lieu d'écrire "EtudiantService service = new EtudiantService();" (ce qui casserait les transactions en créant une fausse copie),
     * on demande poliment à Spring Boot : "S'il te plaît, trouve-moi l'instance unique du Service qui est déjà connectée à la base de données JPA, et donne-la moi".
     */
    @Autowired
    private EtudiantService service;

    // ---------------------------------------------------------------------
    // 2. LA LECTURE (Afficher la liste)
    // ---------------------------------------------------------------------

    /**
     * @GetMapping : Intercepte les requêtes GET (quand on tape l'URL directement ou qu'on clique sur un lien classique).
     * Ici, ça gère exactement l'URL racine : "http://localhost:8080/cours"
     */
    @GetMapping
    public String liste(Model model) {
        // Le "Model" : L'une des notions les plus importantes de Spring Web !
        // C'est la "Valise" (ou le plateau du serveur de restaurant). 
        // On demande au service TOUS les cours présents dans la base H2 (via JPA), et on les range 
        // dans le `model` sous l'étiquette "cours".
        model.addAttribute("cours", service.tousCours());
        
        // On retourne du TEXTE (le nom exact du fichier HTML sans le .html).
        // Spring Boot va comprendre tout seul qu'il doit ouvrir "src/main/resources/templates/cours/liste.html".
        return "cours/liste";
    }

    // ---------------------------------------------------------------------
    // 3. LA CRÉATION (Le formulaire vide)
    // ---------------------------------------------------------------------

    /**
     * Ouvre la page du formulaire pour créer un cours vide. (URL: /cours/nouveau)
     */
    @GetMapping("/nouveau")
    public String formulaire(Model model) {
        // L'astuce Thymeleaf : Même pour un formulaire VIDE, on DOIT envoyer un objet "Cours" tout neuf (new Cours()).
        // Pourquoi ? Parce que le HTML a besoin de cet objet vide pour deviner la structure (intitule, credits) 
        // et construire les champs de saisie (inputs textuels) proprement avec `th:field`.
        model.addAttribute("cours", new Cours());
        model.addAttribute("action", "Créer"); // Un texte dynamique pour le bouton HTML (Sera "Créer" ou "Modifier" selon le cas).
        return "cours/formulaire";
    }

    // ---------------------------------------------------------------------
    // 4. LA SAUVEGARDE EN BASE (La soumission du formulaire)
    // ---------------------------------------------------------------------

    /**
     * @PostMapping : Intercepte UNIQUEMENT quand l'utilisateur clique sur le bouton "Soumettre/Valider" d'un formulaire HTML (`<form method="post">`).
     * 
     * @Valid : Avant même de lire les données, demande à Spring Boot d'appliquer le videur sur la porte ! 
     * Il vérifie en temps réel les annotations (@NotBlank, @Min) mises dans la classe Cours.java.
     * 
     * @ModelAttribute : La magie inverse de Thymeleaf. Récupère le texte tapé par l'utilisateur dans les 
     * petits blocs HTML, et ressuscite un véritable nouvel objet Java `Cours` avec !
     */
    @PostMapping("/nouveau")
    public String creer(
            @Valid @ModelAttribute Cours cours,
            BindingResult result, // Ce "BindingResult" contient jalousement les éventuelles erreurs remontées par @Valid.
            Model model,
            RedirectAttributes redirect) {

        // Si l'utilisateur a fraudé ou tapé de mauvaises données ("BindingResult" voit des erreurs),
        if (result.hasErrors()) {
            // On ne contacte même pas la base de données ! 
            // On ré-affiche immédiatement le même formulaire avec les messages d'erreur écrits en rouge pour l'utilisateur.
            model.addAttribute("action", "Créer");
            return "cours/formulaire";
        }
        
        // Si on arrive ici, c'est que la fiche est remplie et valide. 
        // On demande à notre Service d'exécuter l'appel à JPA pour faire un INSERT INTO persistant.
        service.sauvegarderCours(cours);
        
        // "addFlashAttribute" : Envoie un mini-message flash hyper rapide. Il survivra à un seul rafraichissement de page.
        // Idéal pour afficher le petit popup de succès vert "Cours bien ajouté !" en haut de l'écran listant tous les cours.
        redirect.addFlashAttribute("succes", "Cours « " + cours.getIntitule() + " » créé !");
        
        // "redirect:" dit au navigateur du client : "Oublie ce formulaire POST dangereux, change ton URL en repassant par un GET simple /cours".
        // Cela empêche le bug irritant du "Voulez-vous renvoyer les données du formulaire ?" quand on actualise la page HTML avec F5 !
        return "redirect:/cours"; 
    }

    // ---------------------------------------------------------------------
    // 5. LA MODIFICATION (L'UPDATE SQL via JPA)
    // ---------------------------------------------------------------------

    /**
     * @PathVariable : L'extraction magique.
     * Si un utilisateur clique sur le lien "/cours/5/modifier", Spring extrait le chiffre "5" de l'URL, 
     * et l'envoie en paramètre Java dans l'objet `Long id`.
     */
    @GetMapping("/{id}/modifier")
    public String formulaireModif(@PathVariable Long id, Model model) {
        // On va d'abord CHERCHER dans la base H2 (via JPA) l'objet Cours n°5.
        // Puis on le met dans le Modèle pour que la page HTML affiche les inputs déjà pré-remplis avec l'ancien nom de l'élève !
        model.addAttribute("cours", service.trouverCoursParId(id));
        model.addAttribute("action", "Modifier");
        return "cours/formulaire";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @Valid @ModelAttribute Cours donneesEcran, // Le nouveau cours tapé virtuellement par le client
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            model.addAttribute("action", "Modifier");
            return "cours/formulaire";
        }
        
        // L'UPDATE en mode Hibernate : c'est très subtil.
        // 1. On va chercher l'ancien "vrai" cours existant depuis la base SQL. 
        // Dès qu'on le charge, JPA commence à le "surveiller" en RAM (on dit que l'Entity est dans l'état "Managed").
        Cours coursExistant = service.trouverCoursParId(id);
        
        // 2. On écrase ses anciens champs avec les nouvelles pépites tapées sur l'écran par l'utilisateur.
        coursExistant.setIntitule(donneesEcran.getIntitule());
        coursExistant.setCredits(donneesEcran.getCredits());
        
        // 3. On lance une sauvegarde. L'ORM Hibernate verra la différence entre RAM et Base, 
        // et fera intelligemment un "UPDATE table" SQL automatisé au lieu d'un "INSERT INTO".
        service.sauvegarderCours(coursExistant);
        
        redirect.addFlashAttribute("succes", "Cours mis à jour !");
        return "redirect:/cours"; 
    }

    // ---------------------------------------------------------------------
    // 6. LA SUPPRESSION (DELETE SQL)
    // ---------------------------------------------------------------------

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        // Ordre immédiat au Service (puis à Spring Data JPA) de supprimer la ligne ayant cet ID précis dans la base H2.
        service.supprimerCours(id);
        
        redirect.addFlashAttribute("succes", "Cours supprimé de la base.");
        return "redirect:/cours";
    }
}

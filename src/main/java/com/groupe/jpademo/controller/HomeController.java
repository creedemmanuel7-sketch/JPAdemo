package com.groupe.jpademo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * HomeController — Le contrôleur d'accueil de l'application.
 *
 * @Controller indique à Spring que cette classe a pour mission d'intercepter 
 * les requêtes HTTP (les clics dans le navigateur) pour renvoyer des pages web.
 */
@Controller
public class HomeController {

    /**
     * @GetMapping("/") signifie : "Quand l'utilisateur tape juste http://localhost:8080/ (la racine),
     * alors exécute cette méthode".
     */
    @GetMapping("/")
    public String home() {
        // "redirect:" indique au navigateur de l'utilisateur de changer d'URL
        // Il va donc recharger la page automatiquement vers http://localhost:8080/etudiants
        return "redirect:/etudiants";
    }
}

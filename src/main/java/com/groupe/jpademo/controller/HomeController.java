package com.groupe.jpademo.controller;

// IMPORTATIONS (Le concept de réutilisation en POO)
// -------------------------------------------------------------------------
// En Java pur, on n'a pas accès à tous les outils du monde par défaut (pour économiser la RAM).
// Le mot-clé "import" permet de charger dans notre fichier des classes très complexes écrites par d'autres 
// développeurs (ici, les créateurs du framework Spring Boot). C'est le principe de réutilisation logicielle !
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * LA CLASSE : HomeController
 * -------------------------------------------------------------------------
 * RAPPEL DE POO (Programmation Orientée Objet) : 
 * En Java, absolument tout est un "Objet". Un objet est toujours fabriqué à partir d'un plan architectural appelé "Classe".
 * Ici, le plan de construction s'appelle "HomeController". 
 * 
 * Son rôle (Comportement) : Il sert de vigile à l'entrée principale de notre site web. Il ne possède d'ailleurs 
 * aucune variable (aucun `private String nom;`) car il a juste un rôle de routage.
 * 
 * Fichier lié : 
 * Ce petit contrôleur renvoie la balle (redirige) illico-presto vers le "EtudiantController.java".
 */

// @Controller : (L'Annotation Spring Boot)
// C'est une étiquette magique. En POO classique de 1ère année, une classe ne fait RIEN tant que vous ne 
// tapez pas "HomeController hc = new HomeController();" dans le `main`. 
// Avec Spring, cette étiquette @Controller ordonne au framework de créer lui-même l'objet secretement au 
// démarrage du projet et de le brancher sur le réseau Internet.
@Controller

// "public class" : 
// - "public" : C'est un modificateur d'accès. Il rend ce moule visible et utilisable par tout le reste du programme.
// - "class" : C'est le mot clé fondateur de la Programmation Orientée Objet.
public class HomeController {

    /**
     * NOTION DE POO : La Méthode (L'action d'un Objet)
     * En POO, une classe regroupe des attributs (données privées) et des méthodes (actions/verbes).
     * Ici, notre objet ne possède qu'une seule action : la méthode que nous avons baptisée "home()".
     * 
     * @GetMapping("/") : 
     * C'est une consigne stricte donnée au serveur Tomcat de Spring. 
     * Elle dit : "Si l'utilisateur tape précisément l'adresse racine 'http://localhost:8080/' 
     * SANS AUCUN MOT DERRIÈRE, alors tu dois exécuter instantanément la méthode Java 'home()' de cet objet".
     */
    @GetMapping("/")
    
    // Décryptage de la signature de la méthode :
    // - public : cette action peut être déclenchée de l'extérieur.
    // - String : c'est le "type de retour". Le contrat de la méthode l'oblige à ne pas s'arrêter dans le vide (void), mais à recracher impérativement du texte (une chaîne de caractères).
    // - home() : le nom de l'action, avec des parenthèses vides car elle n'a besoin d'aucun argument (aucun paramètre) pour s'exécuter.
    public String home() {
        
        // Exécution de l'action et mot-clé "return" :
        // La méthode crache le texte pur "redirect:/etudiants".
        // Spring Web est intelligent : au lieu de chercher un fichier HTML avec ce long nom bizarre, 
        // il détecte le préfixe "redirect:" ! Il envoie alors un ordre direct au navigateur Web du client 
        // (Status HTTP 302) qui dit : "Circulez, et allez ouvrir de force la page /etudiants !".
        // Le but ? Ne jamais avoir de page blanche cassée quand le professeur lance l'application !
        return "redirect:/etudiants";
    }
}

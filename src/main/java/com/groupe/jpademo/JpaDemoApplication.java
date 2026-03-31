package com.groupe.jpademo;

import com.groupe.jpademo.entity.Cours;
import com.groupe.jpademo.entity.Etudiant;
import com.groupe.jpademo.service.EtudiantService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Point d'entrée de l'application Spring Boot (Contient la fameuse methode main).
 *
 * @SpringBootApplication est une macro magique. Elle inclut 3 annotations : 
 * - @Configuration (Classe de paramétrage)
 * - @EnableAutoConfiguration (Permet à Spring de deviner la config JPA : Tomcat, H2...)
 * - @ComponentScan (Ordonne à Spring de chercher tous les @Controller, @Service, @Repository dans les dossiers).
 */
@SpringBootApplication
public class JpaDemoApplication {

    public static void main(String[] args) {
        // Lance le serveur Tomcat et tout l'écosystème Spring Boot
        SpringApplication.run(JpaDemoApplication.class, args);
        System.out.println("\n======================================================");
        System.out.println("  Application JPA Demo démarrée !");
        System.out.println("  → Interface Web : http://localhost:8080");
        System.out.println("  → Console H2  : http://localhost:8080/h2-console");
        System.out.println("    (JDBC URL  : jdbc:h2:mem:jpadb)");
        System.out.println("======================================================\n");
    }

    /**
     * @Bean indique que cette méthode génère un objet géré par Spring.
     * 
     * CommandLineRunner est une interface spéciale de Spring Boot. Son rôle est simple :
     * "Dès que l'application a fini de démarrer, exécute ce bout de code une seule fois".
     * C'est parfait pour insérer des fausses données (Mock data) au démarrage pur l'exposé !
     */
    @Bean
    public CommandLineRunner initData(EtudiantService service) {
        return args -> {

            // --- 1. Création des objets Cours Java (Pas encore en base) ---
            Cours poo    = service.sauvegarderCours(new Cours("Programmation Orientée Objet", 4));
            Cours algo   = service.sauvegarderCours(new Cours("Algorithmique & Structures de données", 4));
            Cours bd     = service.sauvegarderCours(new Cours("Bases de données relationnelles", 3));
            Cours ml     = service.sauvegarderCours(new Cours("Introduction au Machine Learning", 5));
            Cours reseau = service.sauvegarderCours(new Cours("Réseaux informatiques", 3));
            Cours web    = service.sauvegarderCours(new Cours("Développement Web", 4));

            // --- 2. Création des étudiants (Insertions SQL générées via Hibernate) ---
            Etudiant e1 = service.sauvegarder(new Etudiant("Adjoa", "Mawuli", "mawuli@univ.tg", 20, "IA Big Data"));
            Etudiant e2 = service.sauvegarder(new Etudiant("Kofi", "Ama",   "ama@univ.tg",    19, "IA Big Data"));
            Etudiant e3 = service.sauvegarder(new Etudiant("Mensah", "Koffi", "koffi@univ.tg", 21, "Développement Applications"));
            Etudiant e4 = service.sauvegarder(new Etudiant("Abalo", "Yawa",  "yawa@univ.tg",  20, "Développement Applications"));
            Etudiant e5 = service.sauvegarder(new Etudiant("Dodzi", "Kafui", "kafui@univ.tg", 22, "IA Big Data"));
            Etudiant e6 = service.sauvegarder(new Etudiant("Sena", "Akua",   "akua@univ.tg",  18, "Développement Applications"));

            // --- 3. Inscriptions : Test de la relation @ManyToMany ! ---
            // Quand "service.inscrire" est appelé, Hibernate fait un INSERT INTO inscriptions (etudiant_id, cours_id)
            service.inscrire(e1.getId(), poo.getId());
            service.inscrire(e1.getId(), algo.getId());
            service.inscrire(e1.getId(), ml.getId());

            service.inscrire(e2.getId(), poo.getId());
            service.inscrire(e2.getId(), bd.getId());
            service.inscrire(e2.getId(), ml.getId());

            service.inscrire(e3.getId(), poo.getId());
            service.inscrire(e3.getId(), bd.getId());
            service.inscrire(e3.getId(), web.getId());

            service.inscrire(e4.getId(), algo.getId());
            service.inscrire(e4.getId(), web.getId());
            service.inscrire(e4.getId(), reseau.getId());

            service.inscrire(e5.getId(), ml.getId());
            service.inscrire(e5.getId(), algo.getId());

            service.inscrire(e6.getId(), web.getId());
            service.inscrire(e6.getId(), bd.getId());
            service.inscrire(e6.getId(), reseau.getId());

            System.out.println("✓ Données de démonstration chargées : "
                + service.tousLesEtudiants().size() + " étudiants, "
                + service.tousCours().size() + " cours.");
        };
    }
}

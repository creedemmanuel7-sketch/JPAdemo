package com.groupe.jpademo;

// IMPORTATIONS (Les composants de l'écosystème)
// -------------------------------------------------------------------------
import com.groupe.jpademo.entity.Cours;
import com.groupe.jpademo.entity.Etudiant;
import com.groupe.jpademo.service.EtudiantService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * LA CLASSE MAÎTRESSE : JpaDemoApplication
 * -------------------------------------------------------------------------
 * RAPPEL DE POO (Programmation Orientée Objet) : 
 * Tout programme Java commence ici. C'est le "Cœur" ou le "Moteur" qui allume tous les autres objets.
 * 
 * @SpringBootApplication : L'Annotation "Toute-Puissante"
 * C'est un raccourci magique qui regroupe 3 fonctions vitales :
 * 1. @Configuration : Dit à Java que ce fichier contient des réglages pour l'application.
 * 2. @EnableAutoConfiguration : Ordonne à Spring de deviner tout seul la configuration nécessaire (Base H2, Serveur Tomcat, Hibernate).
 * 3. @ComponentScan : Demande à Spring de fouiller tous les sous-dossiers (controller, service, repository) pour trouver les étiquettes @Controller, @Service, etc.
 * 
 * Rôle : Initialiser le contexte de l'application et lancer le serveur Web.
 */
@SpringBootApplication
public class JpaDemoApplication {

    /**
     * NOTION DE POO : La méthode main() (Statique)
     * -------------------------------------------------------------------------
     * - "public" : Accessible par la machine virtuelle Java (JVM).
     * - "static" : C'est une notion de L1 capitale ! "static" signifie que cette méthode appartient à la CLASSE 
     *   et non à un objet spécifique. On peut l'appeler sans faire "new JpaDemoApplication()".
     * - "void" : Elle ne renvoie aucune donnée en retour.
     */
    public static void main(String[] args) {
        // Cette ligne magique démarre tout l'univers Spring Boot.
        SpringApplication.run(JpaDemoApplication.class, args);
        
        // Petit message de succès dans la console pour rassurer le développeur
        System.out.println("\n======================================================");
        System.out.println("  🚀 Application JPA Demo démarrée avec succès !");
        System.out.println("  → Interface Web : http://localhost:8080");
        System.out.println("  → Console H2    : http://localhost:8080/h2-console");
        System.out.println("    (Note: L'URL JDBC est : jdbc:h2:mem:jpadb)");
        System.out.println("======================================================\n");
    }

    /**
     * @Bean et CommandLineRunner (Le remplissage automatique de la base)
     * -------------------------------------------------------------------------
     * @Bean : Indique à Spring que le résultat de cette méthode (l'objet renvoyé) 
     * doit être rangé dans le "panier" des objets gérés par l'application (le Contexte).
     * 
     * CommandLineRunner : C'est une interface "Action". Son code s'exécute AUTOMATIQUEMENT
     * juste après que le serveur a fini de chauffer.
     * 
     * Pourquoi fait-on ça ? 
     * Pour l'exposé, on ne veut pas une base de données vide. On va donc "peupler" (seeder) 
     * la base H2 avec de faux étudiants et de vrais cours dès l'allumage !
     */
    @Bean
    public CommandLineRunner initData(EtudiantService service) {
        // Utilisation d'une "Expression Lambda" (La flèche ->)
        // C'est une façon moderne en Java de réciter un algorithme sans créer de classe compliquée.
        return args -> {

            // --- ÉTAPE 1 : CRÉATION DES COURS (SQL : INSERT INTO cours) ---
            // On crée des objets "Cours" et on demande au Service de les enregistrer.
            System.out.println("Création des cours en cours...");
            Cours poo    = service.sauvegarderCours(new Cours("Programmation Orientée Objet", 4));
            Cours algo   = service.sauvegarderCours(new Cours("Algorithmique & Structures de données", 4));
            Cours bd     = service.sauvegarderCours(new Cours("Bases de données relationnelles", 3));
            Cours ml     = service.sauvegarderCours(new Cours("Introduction au Machine Learning", 5));
            Cours reseau = service.sauvegarderCours(new Cours("Réseaux informatiques", 3));
            Cours web    = service.sauvegarderCours(new Cours("Développement Web", 4));

            // --- ÉTAPE 2 : CRÉATION DES ÉTUDIANTS (SQL : INSERT INTO etudiants) ---
            System.out.println("Inscription des étudiants...");
            Etudiant e1 = service.sauvegarder(new Etudiant("Adjoa", "Mawuli", "mawuli@univ.tg", 20, "IA Big Data"));
            Etudiant e2 = service.sauvegarder(new Etudiant("Kofi", "Ama",   "ama@univ.tg",    19, "IA Big Data"));
            Etudiant e3 = service.sauvegarder(new Etudiant("Mensah", "Koffi", "koffi@univ.tg", 21, "Développement Applications"));
            Etudiant e4 = service.sauvegarder(new Etudiant("Abalo", "Yawa",  "yawa@univ.tg",  20, "Développement Applications"));
            Etudiant e5 = service.sauvegarder(new Etudiant("Dodzi", "Kafui", "kafui@univ.tg", 22, "IA Big Data"));
            Etudiant e6 = service.sauvegarder(new Etudiant("Sena", "Akua",   "akua@univ.tg",  18, "Développement Applications"));

            // --- ÉTAPE 3 : LES INSCRIPTIONS (LA MAGIE DU ManyToMany) ---
            // Ici, on remplit la table de jointure invisible "inscriptions" !
            // Hibernate va détecter l'ID de l'étudiant et l'ID du cours et créer le lien SQL.
            
            // Adjoa (e1) s'inscrit à POO, Algo et ML
            service.inscrire(e1.getId(), poo.getId());
            service.inscrire(e1.getId(), algo.getId());
            service.inscrire(e1.getId(), ml.getId());

            // Kofi (e2) s'inscrit à POO, BD et ML
            service.inscrire(e2.getId(), poo.getId());
            service.inscrire(e2.getId(), bd.getId());
            service.inscrire(e2.getId(), ml.getId());

            // Mensah (e3) s'inscrit à POO, BD et Web
            service.inscrire(e3.getId(), poo.getId());
            service.inscrire(e3.getId(), bd.getId());
            service.inscrire(e3.getId(), web.getId());

            // Abalo (e4) s'inscrit à Algo, Web et Réseau
            service.inscrire(e4.getId(), algo.getId());
            service.inscrire(e4.getId(), web.getId());
            service.inscrire(e4.getId(), reseau.getId());

            // Dodzi (e5) s'inscrit à ML et Algo
            service.inscrire(e5.getId(), ml.getId());
            service.inscrire(e5.getId(), algo.getId());

            // Sena (e6) s'inscrit à Web, BD et Réseau
            service.inscrire(e6.getId(), web.getId());
            service.inscrire(e6.getId(), bd.getId());
            service.inscrire(e6.getId(), reseau.getId());

            System.out.println("✓ Félicitations ! " 
                + service.tousLesEtudiants().size() + " étudiants et " 
                + service.tousCours().size() + " cours ont été injectés dans la base H2.");
        };
    }
}

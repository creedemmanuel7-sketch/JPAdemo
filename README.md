# JPA Demo — Persistance Objet (Projet Universitaire)

Cette application est une démonstration éducative développée avec **Spring Boot**, **Spring Data JPA** et **Thymeleaf**. Elle a été conçue pour illustrer les concepts de base et avancés du mapping objet-relationnel (ORM) dans le cadre d'un exposé d'étudiants en première année d'informatique.

---

## 🚀 Objectifs du Projet

L'objectif principal est de démontrer comment JPA comble le fossé entre le monde Java (orienté objet) et le monde des bases de données relationnelles (SQL) à travers un cas pratique : **La gestion d'inscriptions d'étudiants à des cours universitaires.**

### Concepts Clés Démontrés :
1.  **Entités et Configuration :** `@Entity`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
2.  **Relations Complexes :** Modélisation d'une relation *Many-To-Many* (N-N) bidirectionnelle entre `Etudiant` et `Cours` avec génération automatique de la table de jointure.
3.  **Spring Data JPA :** Interfaces *Repository* pour l'exécution automatique de requêtes (sans SQL).
4.  **Langage JPQL :** Requêtes orientées objet personnalisées (`@Query`).
5.  **Transactions :** Utilisation de `@Transactional` dans la couche Service pour garantir l'intégrité (ACID).

---

## 🛠️ Stack Technique

*   **Java :** 17 (LTS)
*   **Framework :** Spring Boot 3.2.0
*   **Persistance :** Spring Data JPA (basé sur Hibernate)
*   **Base de Données :** H2 Database (En mémoire, recréée à chaque lancement)
*   **Frontend :** Thymeleaf (Templates HTML côté serveur) + CSS personnalisé
*   **Outil de Build :** Maven

---

## ⚙️ Architecture (Les Couches)

Le projet respecte l'architecture standard MVC (Modèle-Vue-Contrôleur) + Service :

*   **`entity/`** : Les classes `Etudiant` et `Cours` représentant les tables de la base de données.
*   **`repository/`** : Les interfaces qui gèrent l'accès aux données (le pont vers la base).
*   **`service/`** : La logique métier (ex: l'inscription d'un étudiant à un cours) sécurisée par des transactions.
*   **`controller/`** : La gestion des routes web (`/etudiants`, `/cours`) qui lient le Backend au Frontend.
*   **`resources/templates/`** : Les vues HTML dynamisées avec Thymeleaf.

---

## ▶️ Comment lancer l'application ?

### Prérequis
*   Avoir installé le JDK 17 (ou supérieur).
*   *(Optionnel)* Avoir Maven installé, sinon l'IDE gérera les dépendances.

### Méthode 1 : Depuis un IDE (IntelliJ IDEA / Eclipse) - *Recommandé*
1.  Ouvrez le dossier `jpademo` en tant que projet Maven.
2.  Laissez l'IDE télécharger les dépendances du fichier `pom.xml`.
3.  Ouvrez la classe principale : `src/main/java/com/groupe/jpademo/JpaDemoApplication.java`.
4.  Cliquez sur le bouton **Run / Play** (triangle vert).

### Méthode 2 : Depuis le Terminal
1. Ouvrez un terminal dans le dossier racine du projet (`jpademo`).
2. Exécutez la commande Maven suivante :
   ```bash
   mvn spring-boot:run
   ```

*(L'application démarre sur le port 8080. Si le port est occupé, modifiez la valeur `server.port` dans `application.properties`)*.

---

## 🌐 Les URLs de l'Application

Une fois l'application démarrée, un jeu de données de test (Étudiants et Cours) est automatiquement chargé. Ouvrez votre navigateur internet :

| Élément | URL d'accès |
| :--- | :--- |
| **Accueil (Liste des Étudiants)** | [http://localhost:8080](http://localhost:8080) |
| **Gestion des Cours** | [http://localhost:8080/cours](http://localhost:8080/cours) |
| **Démonstration Requêtes JPQL** | [http://localhost:8080/etudiants/requetes](http://localhost:8080/etudiants/requetes) |
| **Console Base de Données (H2)** | [http://localhost:8080/h2-console](http://localhost:8080/h2-console) |

### 💡 Connexion à la Console H2
La console H2 permet de voir en direct les tables SQL générées par Hibernate.
*   **JDBC URL :** `jdbc:h2:mem:jpadb`
*   **User Name :** `sa`
*   **Password :** *(Laisser vide)*

---

*Projet développé dans le cadre du module POO Applications.*

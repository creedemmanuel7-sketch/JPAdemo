from docx import Document
from docx.shared import Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH

def create_course_doc():
    doc = Document()

    # Le texte brut du cours
    content = """# 🎓 LE GRAND COURS MAGISTRAL : De la POO Basique à la Persistance des Objets avec JPA
*(Cas d'étude du jour : Votre projet JpaDemo)*

Bonjour à toutes et à tous ! Allez, on s'installe, on ferme les PC portables une minute, et on m'écoute. 

Imaginez. Vous avez passé trois mois à coder un jeu vidéo en Java. Vous avez créé le héros, l'épée, les niveaux. Vous avez joué pendant trois heures, vous avez le meilleur score de l'histoire. Vous êtes fiers, vous fermez votre programme... et le lendemain, quand vous le rallumez : *poof*. Plus rien. Le score a disparu. Le héros n'a plus son épée. 

Pourquoi ? Parce que jusqu'à aujourd'hui, vous n'avez fait que de la "POO jetable". 

Aujourd'hui, c'est le grand jour. Vous passez dans la cour des grands. Vous allez apprendre à créer des logiciels dont l'intelligence **survit** dans le temps. C'est le passage de la POO classique à la **POO Applications**.

Mettez vos ceintures, on décolle !

---

## 🛑 CHAPITRE 1 : S'évader de la console vers le Web

### 1.1 Le drame de la RAM
Faisons un rappel très rapide. En POO, qu'est-ce qu'une **Classe** ? C'est un simple moule à gâteau. La classe `Etudiant`, c'est la recette.
Qu'est-ce qu'un **Objet** ? C'est le gâteau qui sort du four. C'est `new Etudiant("Alice")`, qui est physiquement posé dans la cuisine.

Mais où se trouve cette "cuisine" dans votre ordinateur ? Dans la **RAM** (la mémoire vive). Et la RAM a un terrible défaut : elle est amnésique. Dès que vous cliquez sur la croix rouge pour éteindre votre programme, la RAM se vide. Alice disparaît dans les limbes numériques.

### 1.2 Bienvenue dans la "POO Applications"
Ce que vous allez coder maintenant, ce ne sont plus des exercices d'algorithmique sur console noire. Vous allez créer une **Application** (un logiciel d'entreprise, comme le site d'Amazon ou le portail de l'ESGIS).
Une Application a deux règles :
1. **Elle ne meurt jamais.** Elle tourne sur un serveur 24h/24. D'ailleurs, vous n'utiliserez presque plus le bon vieux `public static void main` !
2. **On sépare les métiers.** C'est ce qu'on appelle l'architecture **MVC**.

### 1.3 L'Architecture MVC : Bienvenue au Restaurant
Imaginez que votre application est un immense restaurant :
- **Le Contrôleur (C)** : C'est le chef de salle, le serveur. Il prend votre commande (quand vous cliquez sur un bouton sur internet). Il n'a pas le droit de cuisiner ! Il écoute et il gère le trafic.
- **Le Modèle (M)** : C'est la cuisine. C'est là que l'on manipule la viande et les légumes (vos objets Java, vos algorithmes) et qu'on va chercher les ingrédients dans le frigo (la base de données).
- **La Vue (V)** : C'est la magnifique salle à manger décorée. C'est l'écran HTML que le client voit sur son navigateur Chrome ou Safari.

Il est strictement IN-TER-DIT d'écrire un calcul complexe ou de parler à la base de données directement dans la Vue (l'HTML). Sé-pa-ra-tion !

---

## 🛡️ CHAPITRE 2 : Le Clash des Titans (Objet vs Relationnel)

### 2.1 Le conflit millénaire
Pour que notre étudiante "Alice" survive à la fermeture de l'ordinateur, il faut déplacer Alice de la RAM amnésique vers le Disque Dur qui n'oublie jamais. Et sur le disque dur, on utilise une **Base de Données Relationnelle** (SQL).

Mais il y a un problème tragique : Java et SQL se détestent. Ils ne parlent pas la même langue.
- **L'Object (Java)** adore les formes géométriques complexes. En Java, un Étudiant a une Liste (`List<Cours>`) à l'intérieur de son ventre.
- **Le Relationnel (SQL)** est un maniaque des tableaux Excel ultra plats. Il déteste les listes. Il ne jure que par des lignes et des colonnes rigides.

Comment faire ? Pendant des années, les codeurs (moi y compris quand j'ai commencé !) utilisaient la vieille méthode de la pioche : on écrivait à la main `String sql = "INSERT INTO ETUDIANT VALUES ('Alice')";`.
C'était l'enfer. On passait notre temps à oublier des virgules, à créer des bugs monumentaux, et on écrivait plus de SQL que de Java...

### 2.2 L'arrivée de la Cavalerie : L'O.R.M
Et puis, un génie a inventé l'**ORM (Object-Relational Mapping)**. 
Un ORM, c'est comme *Google Traduction*, mais engagé à plein temps dans votre projet.
Vous lui donnez un étudiant Java en disant : *"Tiens, sauvegarde Alice."*
L'ORM prend Alice, l'analyse, invente et tape la ligne SQL pour la ranger dans la base, tout seul de son côté, sans que vous n'ayez écrit une seule lettre de SQL !

**JPA (Java Persistence API)**, c'est le Larousse bilingue, le règlement officiel de Java qui explique comment cette traduction doit marcher. 
**Hibernate**, lui, c'est le moteur de traduction physique qui applique ce règlement dans Spring Boot.

---

## 🔬 CHAPITRE 3 : Autopsie de votre projet "JpaDemo"

Bon, la théorie c'est bien, mais la pratique c'est mieux ! Ouvrons le code de votre projet de scolarité. Que se passe-t-il vraiment dans ces dossiers ?

### 📍 1. Le Fichier `pom.xml` : La Liste de Courses
Ce fichier, c'est pour un outil qui s'appelle **Maven**. Votre projet Java est vide au départ. Alors dans ce `pom.xml`, vous avez dit à Maven : *"S'il te plait mon grand, télécharge sur internet la bibliothèque Spring Boot, l'ORM Hibernate, et la petite base de données H2."*
Dès que vous sauvegardez, Maven lance les camions de livraison.

### 📍 2. Le Fichier `application.properties` : La Baguette Magique
Alors là, je vois la question dans vos yeux. Vous vous dites :
> *"Mais Monsieur, dans tout notre code Java, je ne vois nulle part le mot `CREATE TABLE` ! Comment la base de données se crée-t-elle alors pour l'exposé ?"*

Excellente question, jeune P1 ! La réponse est dans ce fichier `properties`. Vous y avez écrit l'ordre de commandement ultime : `spring.jpa.hibernate.ddl-auto=create-drop`.
Que fait cette commande barbare ?
Quand l'application démarre, Hibernate inspecte tout votre code ! Il regarde vos classes et dit : « Ok les gars, on me demande le mode "create". Je vois la classe Etudiant. Je vais créer une table ETUDIANT en secret pour le développeur. »
Et le `drop` ? « Oh, le prof vient d'arrêter le serveur ! OK les gars, on dynamite la table ! »
Et voilà ! Une base toute neuve à chaque démarrage, idéale pour vos exposés !

### 📍 3. Le Dossier `entity/` : Les fameuses classes
Regardons la classe `Etudiant.java`. Vous avez mis des mots avec un arrobase : `@Entity`, `@Id`, `@GeneratedValue`.
C'est avec ces **Annotations** (des étiquettes) que l'on parle à Hibernate.
- `@Entity` : « Salut Hibernate, jure-moi que tu vas transformer cette classe en Table dans la base SQL. »
- `@Id` : « Cette propriété, c'est la clé unique, le numéro de matricule inchangeable. »
- Et alors... **`@ManyToMany`** : Ah, voici le roi. Notre étudiant a beaucoup de cours, et notre cours a beaucoup d'étudiants. Un vrai casse-tête SQL où il faut faire une "Table de jointure". Au lieu de transpirer à coder cette horreur, vous mettez juste `@ManyToMany` (et un `@JoinTable`), et Hibernate crée la table fantôme `etudiant_cours` tout seul au lancement. BOUM ! Vous pensez Objet, c'est lui qui réfléchit Table.

### 📍 4. Le Dossier `repository/` : Le Miracle du Code Oublié
Ouvrez le fichier `EtudiantRepository.java`. 
Mais oui, regardez bien... L'interface est **VIDE** ! (Elle fait juste un *extends*).
Comment une interface vide peut-elle fouiller dans une base de données MySQL ou H2 ??
C'est la grande magie de Spring Data JPA. Si vous y écriviez une méthode appelée `findByNom(String nom);`, Spring lit les mots "find", "by", "nom", et il **génère tout le code pour vous** dans votre dos !! Vous avez gagné 2 heures de travail juste en écrivant trois mots anglais.

### 📍 5. Le Dossier `service/` : L'Assurance Tous Risques
C'est ici qu'on code l'algorithme "métier". Mais attention, c'est dangereux.
Si vous inscrivez 500 élèves dans une boucle, et qu'à l'élève 499 l'ordinateur s'éteint, votre base est à moitié pleine de données corrompues.
C'est à ça que sert le **`@Transactional`** au-dessus de vo méthodes. 
C'est un filet de sécurité. S'il y a un crash à l'étape 499, `@Transactional` fait un bond dans le temps (un **Rollback**) et ramène la base de données exactement comme elle était avant ! Zéro triche, vos données sont à l'abri.

### 📍 6. Le Dossier `controller/` & `templates/` : L'Accueil du Client
Le contrôleur a des ordres comme `@GetMapping("/etudiants")`.
Quand l'utilisateur tape cette adresse dans son navigateur, le serveur bondit : 
1. Il court voir le Service (qui fouille la base et ramène les étudiants).
2. Il met tous ces étudiants dans une grosse valise rouge (qu'on appelle le `Model`).
3. Il envoie cette valise au fichier HTML `liste.html` (qui est dans `templates/`).
4. À l'intérieur du HTML, votre outil magique **Thymeleaf**, avec son ordre `th:each`, pioche dans la valise rouge, compte les étudiants un par un, et clone la ligne <tr> de votre tableau pour l'afficher joliment au client.

La boucle est bouclée !
L'utilisateur a cliqué sur son navigateur ➡️ ça passe au Contrôleur ➡️ ça descend au Service Sécurisé ➡️ ça parle au Repository Automatique ➡️ Hibernate convertit l'Action en SQL ➡️ le Résultat remonte dans la valise `Model` ➡️ la page HTML se dessine !

---

## Conclusion Finale de cette plongée

Je sais, c'est beaucoup d'informations aujourd'hui. Mais prenez bien conscience de ce qui vient de se passer. 
Avec JPA et MVC, l'informatique vous propose des outils **qui font le travail ennuyeux et dangereux à votre place**. Fini le SQL fait main, fini le mélange de code illisible. 

Grâce à tout cela, vous gagnez un temps monumental. Votre code est propre, protégé contre les failles de sécurité, et vous n'avez pas tapé une seule ligne brutale de "CREATE TABLE".

Vous êtes des Développeurs d'Applications maintenant. Soyez-en fiers !
Des questions dans l'assemblée ? N'ayez pas peur !
"""

    lines = content.split('\n')
    
    for line in lines:
        line = line.strip()
        if not line:
            continue
            
        # Détection des titres
        if line.startswith('# '):
            p = doc.add_heading(line.replace('# ', ''), 0)
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        elif line.startswith('## '):
            doc.add_heading(line.replace('## ', ''), 1)
        elif line.startswith('### '):
            doc.add_heading(line.replace('### ', ''), 2)
        elif line.startswith('📍'):
            doc.add_heading(line, 3)
        elif line == "---":
            doc.add_page_break()
        else:
            # Texte normal
            doc.add_paragraph(line)

    # Sauvegarde
    filename = "Cours_JPA_Demo.docx"
    doc.save(filename)
    print(f"✅ Le document '{filename}' a été créé avec succès !")

if __name__ == "__main__":
    create_course_doc()
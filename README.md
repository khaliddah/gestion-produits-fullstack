# Application Full-Stack de Gestion de Produits

Ceci est une application web complète pour la gestion de produits, développée dans le cadre d'un test technique. Le projet met en œuvre une API RESTful avec **Spring Boot 3** et une interface utilisateur réactive avec **Angular 15**, structurés dans un monorepo.

## Fonctionnalités Principales

-   **Architecture Full-Stack :** API RESTful (Backend) et Single-Page Application (Frontend).
-   **CRUD Complet :** Création, lecture (paginée), mise à jour et suppression des produits.
-   **Sécurité Robuste :** Authentification basée sur les sessions avec Spring Security et gestion fine des permissions par rôles (ADMIN vs USER).
-   **Formulaires Dynamiques :** Les champs obligatoires s'adaptent dynamiquement en fonction de la catégorie du produit.
-   **Upload de Fichiers :** Association de fichiers aux produits avec prévisualisation côté client et stockage sécurisé côté serveur.
-   **Notifications :** Notifications par email asynchrones et retours visuels (toasts) pour l'utilisateur sur le succès ou l'échec des actions.
-   **Tâche Planifiée (Cron) :** Un batch s'exécute quotidiennement pour archiver/supprimer des produits périmés (suppression des produits périmés et envoyer un mail contenant ces produits).
-   **Recherche et Pagination Côté Serveur :** La liste des produits est paginée (5 éléments par page) et filtrable pour une performance optimale.
-   **Tests Unitaires :** La logique métier critique du backend est couverte by des tests unitaires (JUnit 5 & Mockito).

## Structure du Projet (Monorepo)

-   `/backend`: L'application Spring Boot.
-   `/frontend`: L'application Angular.

---

## 🚀 Comment Lancer le Projet

### Prérequis
-   Java 17+
-   Spring Boot:3.5.6
-   Angular:15
-   Bootstrap:5
-   Un compte gratuit [Mailtrap.io](https://mailtrap.io/) (pour tester les emails).

### 1. Backend (Serveur Spring Boot - Port 8081)

1.  **Configuration de l'Email :**
    -   Ouvrez `backend/src/main/resources/application.properties`.
    -   Mettez à jour les lignes `spring.mail.username` et `spring.mail.password` avec vos identifiants Mailtrap.

2.  **Lancement :**
    -   Depuis votre IDE, lancez la classe `ProductManagementApplication`.
    -   Ou en ligne de commande, depuis le dossier `backend` :
        ```bash
        cd backend
        mvn spring-boot:run
        ```

3.  **Base de Données et Fichiers :**
    -   **Console H2 :** `http://localhost:8081/h2-console` (JDBC URL: `jdbc:h2:mem:productdb`, **User:** `sa` / **Password:** (vide)).
    -   **Stockage des Fichiers :** Les fichiers uploadés sont stockés dans le dossier `./product-management/uploads/` qui est créé automatiquement au premier lancement.

### 2. Frontend (Client Angular - Port 4200)

1.  **Installation :**
    -   Ouvrez un nouveau terminal, naviguez dans le dossier `frontend` :
        ```bash
        cd frontend
        npm install
        ```

2.  **Lancement :**
    ```bash
    ng serve
    ```
3.  **Accès :**
    -   Ouvrez votre navigateur à l'adresse `http://localhost:4200`.

### Identifiants de Connexion
-   **Administrateur :** `admin` / `1234`
-   **Utilisateur :** `user` / `1234`

---

## 🏛️ Architecture Détaillée

### Backend (Spring Boot)

Le backend suit une architecture en couches classique pour une séparation claire des responsabilités.

-   `src/main/java/org/vps/product_management/`
    -   `ProductManagementApplication.java` : Point d'entrée de l'application. Active les fonctionnalités globales (`@EnableAsync`, `@EnableScheduling`).
    -   `/config/` : Contient les classes de configuration centrales comme `SecurityConfig` (gestion de l'authentification et des autorisations).
    -   `/controller/` : Couche d'exposition de l'API. Les contrôleurs (`@RestController`) reçoivent les requêtes HTTP, valident les entrées (`@Valid`) et délèguent le traitement à la couche service.
    -   `/dtos/` : Objets de Transfert de Données (`ProductDto`). Ce sont des objets simples utilisés pour transférer les données entre le client et le serveur, découplant l'API de la structure de la base de données.
    -   `/entities/` : Contient les entités JPA (`Product`) qui représentent les tables de la base de données.
    -   `/enums/` : Définit les énumérations (`Categorie`) pour garantir la sécurité de typage et la cohérence des données.
    -   `/exceptions/` : Gestion centralisée des erreurs. Le `GlobalExceptionHandler` (`@RestControllerAdvice`) intercepte les exceptions et les transforme en réponses HTTP propres (ex: JSON pour les erreurs de validation).
    -   `/mappers/` : Contient les classes (`ProductMapper`) responsables de la conversion entre les DTOs et les Entités.
    -   `/repositories/` : Interfaces Spring Data JPA (`ProductRepository`) qui gèrent l'accès à la base de données.
    -   `/services/` : Cœur de la logique métier. Les services (`ProductService`, `EmailService`) orchestrent les opérations, appellent les repositories et gèrent les transactions.
    -   `/tasks/` : Contient les classes pour les tâches planifiées (`@Scheduled`), comme `ProductTasks` pour l'archivage.
    -   `/validation/` : Implémente la logique de validation personnalisée (`ProductCategoryValidator`) via des annotations custom (`@ValidProductByCategory`).

### Frontend (Angular)

Le frontend est structuré en composants réutilisables et suit le pattern "Smart/Dumb Components".

-   `src/app/`
        -   `/product-dashboard/` : Le **composant intelligent** (ou "container"). Il est responsable de la logique de la page : il injecte les services, récupère les données et coordonne les composants enfants.
        -   `/product-list/`, `/product-form/` : Des **composants "bêtes"** (ou de "présentation"). Ils ne font qu'afficher des données reçues via `@Input` et émettent des événements vers leur parent via `@Output`. Ils n'injectent pas de services, ce qui les rend très réutilisables.
        -   `/shared/` : Contient des composants réutilisables à travers toute l'application, comme `PaginationComponent`, `NotificationComponent` et `FileUploaderComponent`.
        -   `/login/` : Le composant pour la page de connexion.
    -   `/models/` : Contient les interfaces TypeScript (`product.ts`, `page.ts`) qui définissent la structure des données manipulées par l'application.
    -   `/services/` : Contient la logique non-visuelle.
        -   `/api/` : Contient les services qui communiquent directement avec le backend, comme `ProductApiService`. Leur seule responsabilité est de faire des appels HTTP.
        -   `/state/` : Contient le service de gestion d'état, `ProductStateService`. C'est le "cerveau" du frontend : il maintient l'état actuel des données (la page de produits), gère la logique de mise à jour et orchestre les appels à l'API. Il utilise **RxJS** et `BehaviorSubject` pour une gestion d'état réactive.
        -   `auth.service.ts` : Gère l'authentification, la connexion/déconnexion et l'état de l'utilisateur actuel.
        -   `notification.service.ts` : Un service centralisé pour afficher des messages de succès ou d'erreur (toasts).

---

## 🔧 Explications Techniques Détaillées

### 1. Sécurité par Rôles (ADMIN vs USER)

L'application implémente une sécurité "stateful" basée sur les sessions, gérée par **Spring Security**.

-   **Authentification :** Un `formLogin` personnalisé est configuré. Lors d'une connexion réussie, le backend crée une session HTTP et renvoie un cookie `JSESSIONID` au client. Toutes les requêtes ultérieures incluant ce cookie sont authentifiées.
-   **Autorisation :** Les permissions sont strictement définies par rôle dans la classe `SecurityConfig` :
    -   **Rôle `USER` (Utilisateur standard) :**
        -   A uniquement accès aux requêtes `GET` (`/api/produits/**`).
        -   L'interface Angular, en détectant ce rôle, **cache dynamiquement** tous les éléments d'action : le bouton "Créer un nouveau produit", la colonne "Actions" du tableau, et les boutons "Modifier" / "Supprimer". L'utilisateur ne peut que consulter les données.
    -   **Rôle `ADMIN` (Administrateur) :**
        -   A accès aux requêtes `GET`, ainsi qu'aux requêtes de modification de données : `POST`, `PUT`, `DELETE`.
        -   L'interface Angular affiche tous les contrôles, lui donnant un accès complet au CRUD.
-   Cette double protection (côté frontend pour l'UX, côté backend pour la sécurité) garantit que même un utilisateur averti ne pourrait pas effectuer d'action non autorisée.

### 2. Pagination et Recherche Côté Serveur

Pour garantir la performance même avec des milliers de produits, la pagination et la recherche sont gérées côté serveur.

-   **Backend :**
    -   L'endpoint `GET /api/produits` accepte des paramètres de pagination (`page`, `size`, `sort`) et un paramètre de recherche (`keyword`).
    -   Spring Data JPA et l'objet `Pageable` sont utilisés pour construire une requête SQL optimisée qui ne récupère que les **5 produits** nécessaires pour la page demandée.
    -   La réponse est un objet `Page`, qui contient la liste des produits (`content`) ainsi que des méta-informations (`totalPages`, `totalElements`, etc.).

-   **Frontend :**
    -   La fonctionnalité de pagination **s'active visuellement** dès que le nombre total de pages (`totalPages`) est supérieur à 1.
    -   Le `ProductStateService` gère l'état de la pagination (page actuelle, taille, mot-clé).
    -   La recherche  utilise l'opérateur `debounceTime` de RxJS pour attendre 300ms après la dernière frappe de l'utilisateur avant de lancer la requête API, optimisant ainsi les performances.

### 3. Validation Dynamique des Champs

La validation est assurée par une annotation personnalisée côté backend, `@ValidProductByCategory`. Ce validateur applique des règles de **présence** (le champ requis pour la catégorie doit être rempli) et d'**absence** (les champs des autres catégories doivent être vides), garantissant une intégrité stricte des données.

### 4. Gestion des Fichiers et Tâches Planifiées

-   **Upload de Fichiers :** L'upload est géré via des requêtes `multipart/form-data`. Le backend sauvegarde les fichiers dans le dossier `./backend/uploads/` avec un nom unique (`UUID`) et ne stocke que ce nom en base de données.

-   **Emails et Cron :**
    -   **Mailtrap.io** est utilisé comme serveur SMTP de test. Il capture les emails sans les envoyer.
    > **⚠️ AVERTISSEMENT IMPORTANT ⚠️**
    > La version gratuite de Mailtrap a une **limitation de débit**. Si vous déclenchez des actions qui envoient des emails trop rapidement, le service Mailtrap renverra une erreur **`550 Too many emails per second`**. L'envoi d'email échouera, ce qui n'est pas un bug de l'application. Pour tester la tâche planifiée, il est recommandé d'utiliser l'endpoint de test manuel.
    -   **Tâche Planifiée :** La tâche est configurée via `@Scheduled(cron = "0 0 8 * * ?")` pour s'exécuter **chaque jour à 8h00 du matin**. Un endpoint de test (`GET /api/produits/test-schedule`) est disponible pour un déclenchement manuel (nécessite d'être authentifié en tant qu'admin).

### 5. Tests Unitaires (Backend)

La logique métier du `ProductService` est validée par des tests unitaires utilisant JUnit 5 et Mockito. Les dépendances sont "mockées" pour tester la classe en parfaite isolation. Pour lancer les tests, exécutez `mvn test` dans le dossier `backend`.

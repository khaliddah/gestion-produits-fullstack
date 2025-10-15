# Application Full-Stack de Gestion de Produits

Ceci est une application web complète pour la gestion de produits, développée dans le cadre d'un test technique. Le projet met en œuvre une API RESTful avec **Spring Boot 3** et une interface utilisateur réactive avec **Angular 15**, structurés dans un monorepo.

## Fonctionnalités Principales

-   **Architecture Full-Stack :** API RESTful (`product-management`) et Single-Page Application (`product-management-ui`).
-   **CRUD Complet :** Création, lecture (paginée), mise à jour et suppression des produits.
-   **Sécurité Robuste :** Authentification basée sur les sessions avec Spring Security et gestion fine des permissions par rôles (ADMIN vs USER).
-   **Formulaires Dynamiques :** Les champs obligatoires s'adaptent dynamiquement en fonction de la catégorie du produit.
-   **Upload de Fichiers :** Association de fichiers aux produits avec prévisualisation côté client et stockage sécurisé côté serveur.
-   **Notifications :** Notifications par email asynchrones et retours visuels (toasts) pour l'utilisateur.
-   **Tâche Planifiée (Cron) :** Un batch s'exécute quotidiennement pour supprimer les produits périmés et envoyer un email de rapport.
-   **Recherche et Pagination Côté Serveur :** La liste des produits est paginée (5 éléments par page) et filtrable pour une performance optimale.
-   **Tests Unitaires :** La logique métier critique du backend est couverte par des tests unitaires (JUnit 5 & Mockito).

## Structure du Projet (Monorepo)

-   `/product-management`: L'application Spring Boot.
-   `/product-management-ui`: L'application Angular.

---

## 🚀 Comment Lancer le Projet

### Prérequis
-   Java 17+
-   Spring Boot : 3.5.6
-   Angular CLI 15+
-   Bootstrap 5+
-   Un compte gratuit [Mailtrap.io](https://mailtrap.io/) (pour tester les emails).

### 1. Backend (Serveur Spring Boot - Port 8081)

1.  **Configuration de l'Email :**
    -   Ouvrez `product-management/src/main/resources/application.properties`.
    -   Mettez à jour les lignes `spring.mail.username` et `spring.mail.password` avec vos identifiants Mailtrap.

2.  **Lancement :**
    -   Depuis votre IDE, lancez la classe `ProductManagementApplication`.
    -   Ou en ligne de commande, depuis le dossier `product-management` :
        ```bash
        cd product-management
        mvn spring-boot:run
        ```

3.  **Base de Données et Fichiers :**
    -   **Console H2 :** `http://localhost:8081/h2-console` (JDBC URL: `jdbc:h2:mem:productdb`, **User:** `sa` / **Password:** (vide)).
    -   **Stockage des Fichiers :** Les fichiers uploadés sont stockés dans le dossier `./product-management/uploads/` qui est créé automatiquement.

### 2. Frontend (Client Angular - Port 4200)

1.  **Installation :**
    -   Ouvrez un nouveau terminal, naviguez dans le dossier `product-management-ui` :
        ```bash
        cd product-management-ui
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

## 🧪 Tester l'API avec Postman

Puisque l'API est sécurisée par session, vous devez d'abord vous connecter pour obtenir un cookie de session, que Postman réutilisera automatiquement pour les requêtes suivantes.

### Étape 1 : Se Connecter (Obtenir le Cookie de Session)

1.  **Méthode :** `POST`
2.  **URL :** `http://localhost:8081/login`
3.  **Onglet "Body" :**
    -   Sélectionnez le type `x-www-form-urlencoded`.
    -   Ajoutez les clés-valeurs suivantes :
        -   `username` : `admin` (ou `user`)
        -   `password` : `1234`
4.  **Envoyer la requête.** Vous devriez recevoir un statut `200 OK`. Postman a maintenant mémorisé le cookie `JSESSIONID`.

### Étape 2 : Tester les Endpoints Protégés

Maintenant que vous êtes authentifié, vous pouvez tester les autres endpoints.

#### Lister les Produits (avec pagination et recherche)
-   **Méthode :** `GET`
-   **URL :** `http://localhost:8081/api/produits?page=0&size=5&keyword=Lait`
    -   Les paramètres `page`, `size`, et `keyword` sont optionnels.

#### Créer un Produit (Nécessite le rôle ADMIN)
-   **Méthode :** `POST`
-   **URL :** `http://localhost:8081/api/produits`
-   **Onglet "Body" :**
    -   Sélectionnez le type `form-data`.
    -   Ajoutez une clé `produit` :
        -   **Content-Type :** `application/json`
        -   **Value :** Collez votre objet JSON, par exemple :
          ```json
          { "nom": "Nouveau Produit", "prix": 99.99, "categorie": "INFORMATIQUE", "reference": "REF-XYZ" }
          ```
    -   Ajoutez une clé `fichier` :
        -   Changez le type de `Text` à `File`.
        -   Sélectionnez un fichier sur votre ordinateur.

#### Modifier un Produit (Nécessite le rôle ADMIN)
-   **Méthode :** `PUT`
-   **URL :** `http://localhost:8081/api/produits/{id}` (remplacez `{id}` par un ID existant).
-   **Onglet "Body" :** Même configuration `form-data` que pour la création.

#### Supprimer un Produit (Nécessite le rôle ADMIN)
-   **Méthode :** `DELETE`
-   **URL :** `http://localhost:8081/api/produits/{id}`

#### Déclencher la Tâche Planifiée (Nécessite le rôle ADMIN)
-   **Méthode :** `GET`
-   **URL :** `http://localhost:8081/api/produits/test-schedule`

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
    -   `/exceptions/` : Gestion centralisée des erreurs. Le `GlobalExceptionHandler` (`@RestControllerAdvice`) intercepte les exceptions et les transforme en réponses HTTP propres.
    -   `/mappers/` : Contient les classes (`ProductMapper`) responsables de la conversion entre les DTOs et les Entités.
    -   `/repositories/` : Interfaces Spring Data JPA (`ProductRepository`) qui gèrent l'accès à la base de données.
    -   `/services/` : Cœur de la logique métier. Les services (`ProductService`, `EmailService`) orchestrent les opérations.
    -   `/tasks/` : Contient les classes pour les tâches planifiées (`@Scheduled`), comme `ProductTasks` pour l'archivage.
    -   `/validation/` : Implémente la logique de validation personnalisée (`ProductCategoryValidator`).

### Frontend (Angular)

Le frontend est structuré en composants réutilisables et suit le pattern "Smart/Dumb Components".

-   `src/app/`
        -   `/product-dashboard/` : Le **composant intelligent** qui gère la logique de la page.
        -   `/product-list/`, `/product-form/` : Des **composants "bêtes"** qui ne font qu'afficher des données (`@Input`) et émettre des événements (`@Output`).
        -   `/shared/` : Contient des composants réutilisables (`PaginationComponent`, `NotificationComponent`, `FileUploaderComponent`).
        -   `/login/` : Le composant pour la page de connexion.
        -   `/models/` : Contient les interfaces TypeScript (`product.ts`, `page.ts`).
        -   `/services/` : Contient la logique non-visuelle.
        -   `/api/` : Contient les services qui communiquent directement avec le backend.
        -   `/state/` : Contient le `ProductStateService`, le "cerveau" du frontend qui gère l'état des données avec **RxJS** et `BehaviorSubject`.
        -   `auth.service.ts` : Gère l'authentification et l'état de l'utilisateur.
        -   `notification.service.ts` : Service centralisé pour afficher les toasts.

---

## 🔧 Explications Techniques Détaillées

### 1. Sécurité par Rôles (ADMIN vs USER)

L'application implémente une sécurité "stateful" basée sur les sessions, gérée par **Spring Security**.

-   **Authentification :** Un `formLogin` personnalisé est configuré. Lors d'une connexion réussie, le backend crée une session HTTP et renvoie un cookie `JSESSIONID` au client.
-   **Autorisation :** Les permissions sont strictement définies par rôle :
    -   **Rôle `USER` :** A uniquement accès en lecture (`GET`). L'interface Angular **cache dynamiquement** tous les contrôles d'action (boutons "Créer", "Modifier", "Supprimer").
    -   **Rôle `ADMIN` :** A un accès complet en lecture/écriture (`GET`, `POST`, `PUT`, `DELETE`). L'interface affiche tous les contrôles.
-   Cette double protection (UI + API) garantit qu'un utilisateur ne peut pas effectuer d'action non autorisée.

### 2. Pagination et Recherche Côté Serveur

Pour garantir la performance, la pagination (5 éléments par page) est gérée côté serveur.

-   **Backend :** L'endpoint `GET /api/produits` utilise `Pageable` de Spring Data JPA pour ne récupérer que les données de la page demandée. La réponse est un objet `Page` contenant les produits et les métadonnées de pagination.
-   **Frontend :** La pagination **s'active visuellement** dès que le nombre total de pages est supérieur à 1. La recherche utilise l'opérateur `debounceTime` de RxJS pour optimiser les appels API lors de la frappe.

### 3. Validation Dynamique des Champs

Une annotation personnalisée `@ValidProductByCategory` côté backend déclenche un validateur qui applique des règles de **présence** (le champ requis pour la catégorie doit exister) et d'**absence** (les champs des autres catégories ne doivent pas exister), garantissant une intégrité stricte des données.

### 4. Gestion des Fichiers et Tâches Planifiées

-   **Upload de Fichiers :** Géré via des requêtes `multipart/form-data`. Le backend sauvegarde les fichiers dans le dossier `./product-management/uploads/` avec un nom unique (`UUID`). 

-   **Emails et Cron :**
    -   **Mailtrap.io** est utilisé comme serveur SMTP de test.
    > **⚠️ AVERTISSEMENT IMPORTANT ⚠️**
    > La version gratuite de Mailtrap a une **limitation de débit**. Si des actions sont déclenchées trop rapidement (notamment en testant le batch), Mailtrap renverra une erreur **`550 Too many emails per second`**. Ce n'est pas un bug de l'application.
    -   **Tâche Planifiée :** Configurée avec `@Scheduled(cron = "0 0 8 * * ?")` pour s'exécuter **chaque jour à 8h00 du matin**. Un endpoint de test (`GET /api/produits/test-schedule`) est disponible pour un déclenchement manuel (rôle ADMIN requis).

### 5. Tests Unitaires (Backend)

La logique métier du `ProductService` est validée par des tests unitaires utilisant JUnit 5 et Mockito. Les dépendances sont "mockées" pour tester la classe en isolation. Pour lancer les tests, exécutez `mvn test` dans le dossier `product-management`.

## ⚠️ Note sur l'erreur `favicon.ico` (Avertissement)

Lors de l'exécution, vous pourriez remarquer une erreur `404 Not Found` pour la ressource `favicon.ico` dans les logs du serveur backend.

Ceci est un comportement **normal et attendu** et ne constitue **pas un bug** dans l'application.

-   **Explication :** Le `favicon.ico` est le petit icône affiché dans l'onglet d'un navigateur. Les navigateurs web demandent automatiquement ce fichier à la racine de tout site web.
-   **Pourquoi ce n'est pas un problème :** Comme ce projet est une API RESTful pure et ne sert pas de fichiers statiques (comme un site web), le serveur backend répond logiquement qu'il ne trouve pas cette ressource.

Cet avertissement n'a **aucun impact** sur le bon fonctionnement des endpoints de l'API (`/api/produits`, `/login`, etc.) et peut être ignoré en toute sécurité.

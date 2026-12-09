# Spring MVC — Contrôleurs et vues

## 1. Première page et architecture

Le navigateur appelle MainController (GET /), qui retourne index. Thymeleaf transforme le template HTML en réponse. Les contrôleurs MVC utilisent @Controller alors que les contrôleurs REST renvoient des données JSON. Le modèle JPA, les repositories et les services existants sont réutilisés.

## 2. DevTools et Bootstrap

DevTools était déjà présent. Activer la compilation automatique dans IntelliJ. Bootstrap 5.3.8 est ajouté au POM ; les templates chargent les fichiers CSS et JS par WebJars avec version explicite. Le fragment common/menu_bar.html est partagé. Les chemins des templates sont sensibles à la casse.

## 3. Types de produits

TypeProduitController prépare la liste et les formulaires. GET affiche ; POST enregistre et redirige. La suppression utilise POST et est refusée si des comptes utilisent le type. MvcBanqueService modifie les entités gérées afin de préserver les associations.

## 4. Opérations

OperationController reçoit l'identifiant du compte à chaque requête, sans stocker d'état mutable dans le contrôleur singleton. GET /operation affiche la liste des comptes ; POST /operation/loadOperation redirige vers le compte sélectionné. Les opérations sont triées par date décroissante puis identifiant. Les pages d'édition et de détail réutilisent l'entité Operation et ses champs existants. La date HTML est convertie en java.sql.Date dans le service.

Autocomplétion : jQuery UI appelle GET /operation/listeNumeroCompteAutocomplete?term=MO à partir de deux caractères. Le repository filtre les numéros par préfixe et le service ajoute les noms des titulaires. Le formulaire transmet le numéro sélectionné (ou saisi manuellement). Un formulaire de sélection classique reste disponible.

## 5. Produits bancaires (exercice 6)

ProduitBancaireController et les trois templates LesProduitsBancaires gèrent la liste, la consultation, la création, la modification et la suppression. Le formulaire choisit un type et un client existants. Le numéro de compte ne doit pas déjà être utilisé. La suppression est confirmée car les opérations sont en composition.

## 6. Vérification manuelle

- Démarrer MySQL et l'application ; ouvrir /.
- Créer un type sans compte, le modifier, le supprimer.
- Rechercher MOBILE001 ; vérifier le tri, consulter, créer, modifier puis supprimer une opération de test.
- Créer un produit de test lié à un client et à un type existants ; le consulter, le modifier, le supprimer.
- Vérifier les endpoints REST existants avec Postman.

Le CRUD d'opérations est celui du TD : il n'ajuste pas automatiquement le solde. Ne pas utiliser cette application pédagogique pour des comptes réels. La base de démonstration est recréée au démarrage (voir README). Les vues clients/personnes, l'authentification et la protection CSRF ne font pas partie du TD fourni.


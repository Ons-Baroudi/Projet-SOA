# TD7 SOA : de services à microservices
 
Ons BAROUDI, 5SDBD, INSA Toulouse
 
## Le projet
 
J'ai réalisé une boutique en ligne en architecture microservices. L'application permet de vendre des produits et de gérer le stock.
 
Je l'ai découpée en deux microservices : un pour les commandes et un pour le stock. Chacun a sa propre base de données, fonctionne seul, et parle à l'autre uniquement par des requêtes REST. Comme ça, si je modifie un service ou sa base, je ne casse pas l'autre.
 
Pour que l'architecture soit complète, j'ai ajouté deux services d'infrastructure : un service de configuration et un service de découverte.

<img width="1042" height="942" alt="architecture-td7 drawio" src="https://github.com/user-attachments/assets/9060cf10-c13c-4bdd-86a5-8c1e2f795826" />

## Les quatre services
 
**order-service** (port 8082) gère les clients et les commandes. Sa base s'appelle orderdb.
 
**inventory-service** (port 8081) gère les produits et le stock. Il réserve le stock et garde la liste des commandes en attente d'approvisionnement. Sa base s'appelle inventorydb.
 
**config-server** (port 8888) donne à chaque microservice sa configuration : son port, sa base de données et l'adresse d'Eureka. Il lit cette configuration dans le dossier config-repo/ de ce dépôt GitHub.
 
**discovery-server** (port 8761) est un annuaire Eureka. Chaque microservice s'y inscrit avec son nom et son adresse, pour que les autres puissent le trouver par son nom.
 
## Le passage d'une commande
 
Au démarrage, chaque microservice demande sa configuration au config-server, puis s'inscrit dans Eureka.
 
Ensuite, quand un client passe une commande, voici qui fait quoi :
 
1. Le client envoie `POST /orders` à **order-service**, avec son id et les produits qu'il veut.
2. **order-service** vérifie que le client existe dans sa base. Si ce n'est pas le cas, il répond 404 et s'arrête là.
3. **order-service** doit maintenant réserver le stock. Il ne connaît pas l'adresse d'inventory-service, seulement son nom : il trouve son adresse grâce à **Eureka**.
4. **order-service** envoie `POST /reservations` à **inventory-service**.
5. **inventory-service** vérifie le stock de tous les produits demandés. Si tout est disponible, il retire les produits du stock et répond 200. Sinon, il ne touche à rien et répond 409 avec la liste de ce qui manque.
6. **order-service** enregistre la commande dans sa base : avec le statut `CONFIRMEE` si le stock a été réservé, ou `EN_ATTENTE_APPRO` s'il manque des produits.
7. S'il manque des produits, **order-service** envoie `POST /restock-requests` à **inventory-service**, qui enregistre ce qu'il faut racheter.
8. Le client reçoit 201 avec sa commande.
 
## Lancer l'application
 
Il faut Java 21 et Maven. J'ai lancé les quatre applications depuis Eclipse, dans cet ordre, en attendant que chacune ait démarré avant de lancer la suivante :
 
1. ConfigServerApplication
2. DiscoveryServerApplication
3. InventoryServiceApplication
4. OrderServiceApplication
 
Dans Eclipse : clic droit sur la classe, puis Run As, puis Java Application.
 
L'ordre est important : les microservices ont besoin du config-server pour récupérer leur configuration, puis d'Eureka pour s'inscrire.
 
Pour vérifier que tout marche :
 
- http://localhost:8888/order-service/default affiche la configuration d'order-service.
- http://localhost:8761 affiche les deux microservices inscrits.
 
Au démarrage, inventory-service crée trois produits : une robe (id 1), une jupe (id 2) et un pull (id 3).
 
## Les tests avec SoapUI
 
J'ai testé toutes les requêtes avec SoapUI. Pour les POST et les PUT, il faut ajouter l'en-tête `Content-Type: application/json`.
 
### Les produits (inventory-service)
 
```
GET    http://localhost:8081/products
GET    http://localhost:8081/products/1
 
POST   http://localhost:8081/products
{ "name": "Chemise", "price": 29.99, "quantity": 10 }
 
PUT    http://localhost:8081/products/4
{ "name": "Chemise", "price": 24.99, "quantity": 30 }
 
DELETE http://localhost:8081/products/4
```
 
### Les clients (order-service)
 
```
GET    http://localhost:8082/customers
GET    http://localhost:8082/customers/1
 
POST   http://localhost:8082/customers
{ "name": "Ons", "email": "ons@insa.fr" }
 
PUT    http://localhost:8082/customers/1
{ "name": "Ons Baroudi", "email": "ons.baroudi@insa.fr" }
 
DELETE http://localhost:8082/customers/1
```
 
### Les commandes (order-service)
 
Une commande avec assez de stock, qui est confirmée :
 
```
POST   http://localhost:8082/orders
{ "customerId": 1, "lines": [ { "productId": 1, "quantity": 2 } ] }
```
 
Une commande avec un stock insuffisant, qui est mise en attente :
 
```
POST   http://localhost:8082/orders
{ "customerId": 1, "lines": [ { "productId": 3, "quantity": 1000 } ] }
```
 
Voir, modifier et supprimer une commande :
 
```
GET    http://localhost:8082/orders
GET    http://localhost:8082/orders/1
 
PUT    http://localhost:8082/orders/1
{ "status": "ANNULEE" }
 
DELETE http://localhost:8082/orders/1
```
 
### Les commandes en attente (inventory-service)
 
```
GET    http://localhost:8081/restock-requests
```
 
## Mes choix techniques
 
**Spring Boot** : chaque microservice est une application autonome, avec son propre serveur web. Je peux lancer, arrêter ou modifier un service sans toucher aux autres.
 
**H2** : j'ai choisi H2 parce que c'est une base en mémoire, intégrée directement dans l'application. Il n'y a rien à installer, et chaque service démarre avec sa propre base. C'était le plus simple pour avoir une base par service dans ce TD. Les données sont effacées à chaque redémarrage, c'est pour ça qu'inventory-service recrée ses produits au démarrage.
 
**JPA** : avec JPA, mes classes Java deviennent des tables, et le SQL est écrit automatiquement. Si je veux passer de H2 à une autre base, comme MySQL, je change seulement la configuration, pas le code.
 
**REST et JSON** : les deux microservices communiquent par des requêtes HTTP avec des messages JSON. Ils ne partagent aucun code, seulement le format des messages. J'ai utilisé des records Java pour décrire ces messages, parce qu'ils s'écrivent en une ligne et ne peuvent pas être modifiés.
 
**Eureka** : grâce à l'annuaire et à l'annotation `@LoadBalanced`, order-service appelle inventory-service par son nom. Je n'ai écrit aucune adresse dans le code : si inventory-service change de port, order-service le trouve quand même.
 
**Config Server** : toute la configuration est au même endroit, dans un dossier GitHub. Pour changer un port ou une base, je modifie un fichier, sans toucher au code des services.
 
**@Transactional** : la réservation du stock se fait en tout ou rien. Soit tous les produits de la commande sont réservés, soit rien ne change. Le stock ne reste jamais à moitié modifié.
 
**SoapUI** : je l'ai utilisé pour envoyer toutes les requêtes et vérifier les réponses de chaque service.
 

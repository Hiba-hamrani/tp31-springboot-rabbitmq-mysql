# TP 31 : Microservices Spring Boot avec RabbitMQ (messagerie JSON + persistance MySQL)

**Auteur :** Hibatalah Hamrani, EMSI Marrakech, 5ème année DDSI
**Cours :** Architecture Microservices : Conception, Déploiement et Orchestration (Pr. Lachgar)

Deux mini-projets Spring Boot qui échangent des messages via RabbitMQ (protocole AMQP) :

| Mini-projet | Flux | Exchange | Queue | Routing key |
|---|---|---|---|---|
| 1 : messagerie JSON | REST Producer (8123) → RabbitMQ → Consumer (8223) → console | `2ite_micro_message_exchange` (topic) | `2ite_micro_message_queue` | `message_routingKey` |
| 2 : messagerie + MySQL | REST Producer (8081) → RabbitMQ → Consumer (8090) → MySQL (table `user`) | `user.exchange` (direct, durable) | `user.queue` (durable) | `user.routingkey` |

## Architecture

```
Mini-projet 1
 Postman ──POST /publish──▶ Producer :8123 ──JSON──▶ [topic] 2ite_micro_message_exchange
                                                          │ message_routingKey
                                                          ▼
                                                   2ite_micro_message_queue ──▶ Consumer :8223 ──▶ System.out

Mini-projet 2
 Postman ──POST /api/produce──▶ Producer :8081 ──JSON──▶ [direct] user.exchange
                                                            │ user.routingkey
                                                            ▼
                                                        user.queue ──▶ Consumer :8090 ──JPA──▶ MySQL testdb.user
```

## Structure du dépôt

```
tp31-springboot-rabbitmq-mysql/
├── docker-compose.yml                      # RabbitMQ + interface Management
├── postman/TP31-RabbitMQ.postman_collection.json
├── mini-projet-1/
│   ├── spring-rabbitmq-producer/           # MQConfig, CustomMessage, MessagePublisher (POST /publish)
│   └── spring-rabbitmq-consumer/           # MQConfig, CustomMessage, MessageListener (@RabbitListener)
└── mini-projet-2/
    ├── microservices-messaging-producer/   # config, domain/User, service/ProducerService, controller (POST /api/produce)
    └── microservices-messaging-consumer/   # config, domain/User (@Entity), repository, service/ConsumerService, controller (GET /api/users)
```

## Technologies

- Java 17, Spring Boot 3.3.5, Maven
- Spring for RabbitMQ (`spring-boot-starter-amqp`), `Jackson2JsonMessageConverter`
- Spring Data JPA + MariaDB (XAMPP), `ddl-auto: update`
- RabbitMQ `rabbitmq:management` sous Docker
- Postman

## Lancement

### 1. RabbitMQ

```powershell
docker compose up -d
```

Interface web : http://localhost:15672 (guest / guest). Le port **5672** est celui des applications et le port **15672** celui de l'interface web.

### 2. Mini-projet 1

1. Lancer `SpringRabbitmqProducerApplication` (port 8123).
2. Lancer `SpringRabbitmqConsumerApplication` (port 8223).
3. Envoyer depuis Postman :

```http
POST http://localhost:8123/publish
Content-Type: application/json

{ "message": "je suis Hibatalah de l'EMSI" }
```

Réponse attendue : `Message Published`. La console du Consumer affiche `CustomMessage(messageId=..., message=..., messageDate=...)`.

### 3. Mini-projet 2

1. Démarrer MySQL (XAMPP). La base `testdb` est créée automatiquement (`createDatabaseIfNotExist=true`).
2. Lancer `MessagingApplication` (Producer, port 8081).
3. Lancer `MessagingConsumerApplication` (Consumer, port 8090).
4. Envoyer depuis Postman (requêtes 2 à 4 de la collection) :

```http
POST http://localhost:8081/api/produce
Content-Type: application/json

{ "userId": "1", "userName": "hibatalah" }
```

Vérifications :
- logs Producer : `user sent: User(userId=1, userName=hibatalah)`
- logs Consumer : `User received: ...` puis `persisted User(id=1, ...)`
- phpMyAdmin : table `testdb.user` alimentée
- ou `GET http://localhost:8090/api/users`

## Analyse et corrections de l'énoncé

| # | Énoncé | Problème | Correction |
|---|---|---|---|
| 1 | `import javax.persistence.*` (Consumer 2) | Le paquet `javax.persistence` n'existe plus depuis Spring Boot 3 (Jakarta EE 9+), donc le projet ne compile pas. | `jakarta.persistence.*` |
| 2 | Bean `AmqpTemplate template(...)` puis `@Autowired RabbitTemplate` (mini-projet 1) | Le bean est déclaré avec le type `AmqpTemplate`, donc Spring Boot crée en plus son propre `RabbitTemplate`. On obtient deux beans du même type et un risque d'ambiguïté à l'injection. | Le bean est déclaré directement comme `RabbitTemplate rabbitTemplate(...)`. |
| 3 | Exchange, queue et binding déclarés seulement côté Consumer (mini-projet 2) | Si le Producer envoie avant que le Consumer ait démarré, `user.exchange` n'existe pas encore. RabbitMQ renvoie `NOT_FOUND - no exchange` et le message est perdu. | La même topologie durable est déclarée aussi côté Producer. La déclaration est idempotente dans RabbitMQ. |
| 4 | `@Component` sur `User` (Producer 2) | Un objet de données reçu en `@RequestBody` n'est pas un bean Spring, donc l'annotation est inutile. | Annotation retirée. |
| 5 | Port 15672 mentionné pour les microservices | 15672 est le port de l'interface web. Le protocole AMQP utilise 5672. | `port: 5672` partout. |
| 6 | Base `testdb` à créer à la main | Si on oublie de la créer, on obtient `Unknown database 'testdb'` au démarrage. | `createDatabaseIfNotExist=true` dans l'URL JDBC. |
| 7 | Aucune gestion d'erreur côté Consumer | Si MySQL est arrêté, le message est remis en queue en boucle infinie et les logs sont inondés. | `listener.simple.retry` : 3 essais, puis le message est rejeté. |
| 8 | Injection `@Autowired` sur champ | Fonctionne, mais rend les classes moins testables. | Injection par constructeur. |
| 9 | Lombok (`@Data`, ...) | Optionnel dans l'énoncé, et source de problèmes d'annotation processing avec les JDK récents. | Getters, setters et `toString()` écrits explicitement : aucune dépendance Lombok. |
| 10 | Typo `User recieved` | Faute d'orthographe dans le log. | `User received` |
| 11 | Dialecte MySQL implicite | XAMPP fournit **MariaDB**, qui se présente au pilote JDBC avec la version `5.5.5`. Hibernate 6 la prend pour un MySQL trop ancien et affiche l'avertissement `HHH000511 … minimum supported version is 8.0.0`. | `spring.jpa.database-platform: org.hibernate.dialect.MariaDBDialect` |
| 12 | Consumer sur le port 8080 | Au moment des tests, le port 8080 était déjà occupé sur le poste et le démarrage échouait (`Port 8080 was already in use`). | Consumer déplacé sur le port **8090** (l'énoncé autorise un port HTTP quelconque). |

**Ajouts :** un endpoint `GET /api/users` sur le Consumer 2 pour vérifier les insertions sans passer par phpMyAdmin, le fichier `docker-compose.yml` pour RabbitMQ et une collection Postman prête à importer.

**Point à retenir sur le JSON :** le Producer 2 envoie la classe `oussama.microservices.messaging.domain.User`, alors que le Consumer attend `oussama.microservices.messagingconsumer.domain.User`, qui est dans un autre package. L'échange fonctionne quand même, parce que `Jackson2JsonMessageConverter` désérialise d'abord vers le type du paramètre de la méthode `@RabbitListener` (type « inféré ») plutôt que vers la classe indiquée dans l'en-tête `__TypeId__`.

## Captures d'écran

### Mini-projet 1 : messagerie JSON

**1. Démarrage du Producer : `Tomcat started on port 8123`**
![Producer 8123](screenshots/1.png)

**2. Test Postman : `POST /publish` → `200 Message Published`**
![Postman publish](screenshots/2.png)

**3. Démarrage du Consumer (`spring-rabbitmq-consumer`)**
![Consumer mini-projet 1](screenshots/3.png)

**4. RabbitMQ : l'exchange `2ite_micro_message_exchange` (type topic) a été créé automatiquement**
![Liste des exchanges](screenshots/4.png)

**5. RabbitMQ : binding de `2ite_micro_message_exchange` vers `2ite_micro_message_queue` avec la routing key `message_routingKey`**
![Binding mini-projet 1](screenshots/5.png)

**13. Logs du Consumer : messages `CustomMessage(...)` reçus**
![Logs consumer mini-projet 1](screenshots/13.png)

### Mini-projet 2 : messagerie + MySQL

**6. Démarrage du Producer sur le port 8081**
![Producer 8081](screenshots/6.png)

**7 à 9. Tests Postman : `POST /api/produce` pour 3 utilisateurs (`hibatalah`, `sara`, `youssef`) → `200 user sent: User(...)`**

![Postman user 1](screenshots/7.png)
![Postman user 2](screenshots/8.png)
![Postman user 3](screenshots/9.png)

**10. Logs du Producer : connexion à RabbitMQ (`amqp://guest@127.0.0.1:5672/`) puis 3 lignes `user sent: User(...)`**
![Logs producer](screenshots/10.png)

**11. Logs du Consumer (port 8090) : pour chaque message, `User received` → `insert into user` → `persisted User(id=…)`**

Le champ `id` vaut `null` à la réception : il n'est attribué par MySQL (`AUTO_INCREMENT`) qu'au moment de l'enregistrement.

![Logs consumer](screenshots/11.png)

**14. RabbitMQ : binding de `user.exchange` (direct) vers `user.queue` avec la routing key `user.routingkey`**
![Binding mini-projet 2](screenshots/14.png)

**12. MySQL (phpMyAdmin) : la table `testdb.user`, créée automatiquement par `ddl-auto: update`, contient les 3 lignes insérées**
![Table user](screenshots/12.png)

> Les deux bandeaux roses en bas de la capture 12 (`Access denied for user 'pma'`) concernent la configuration interne de phpMyAdmin dans XAMPP et sont sans rapport avec le TP.

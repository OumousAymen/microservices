# 📚 Application Microservices - Gestion de Bibliothèque

Application microservices complète pour la gestion d'une bibliothèque, implémentant une architecture distribuée avec découverte de services, routage via Gateway, persistance MySQL, et communication asynchrone via Kafka.

## 🏗️ Architecture

L'application suit une architecture microservices avec les composants suivants :

```
┌─────────────┐
│   Gateway   │ (Point d'entrée unique)
└──────┬──────┘
       │
       ├─────────────────────────────────┐
       │                                 │
┌──────▼──────┐                   ┌──────▼──────┐
│   Eureka    │                   │   Kafka     │
│   Server    │                   │  + Zookeeper│
└─────────────┘                   └──────┬──────┘
       │                                 │
       ├──────────┬──────────┬──────────┼──────────┐
       │          │          │          │          │
┌──────▼──┐ ┌─────▼───┐ ┌────▼────┐ ┌───▼──────┐  │
│  User   │ │  Book  │ │ Emprunt │ │Notification│ │
│ Service │ │Service │ │ Service │ │  Service  │  │
└────┬────┘ └────┬────┘ └────┬────┘ └─────┬─────┘  │
     │          │          │              │        │
┌────▼────┐ ┌───▼────┐ ┌───▼────┐        │        │
│MySQL    │ │MySQL   │ │MySQL   │        │        │
│db_user  │ │db_book │ │db_emprunter│     │        │
└─────────┘ └────────┘ └─────────┘        │        │
                                           │        │
                                    ┌──────▼──────┐ │
                                    │  Consomme   │ │
                                    │  Kafka      │ │
                                    │  Events     │ │
                                    └─────────────┘ │
```

### Microservices

1. **Eureka Server** - Service de découverte et enregistrement des microservices
2. **Gateway Service** - Point d'entrée unique avec routage dynamique
3. **User Service** - Gestion des utilisateurs (CRUD)
4. **Book Service** - Gestion des livres (CRUD)
5. **Emprunt Service** - Gestion des emprunts avec publication d'événements Kafka
6. **Notification Service** - Service découplé consommant les événements Kafka

### Infrastructure

- **MySQL** - Base de données par service (Database per Service pattern)
- **Kafka + Zookeeper** - Communication asynchrone via événements
- **Docker Compose** - Orchestration et déploiement

## 🛠️ Technologies Utilisées

- **Java 23** - Langage de programmation
- **Spring Boot 3.4.1** - Framework principal
- **Spring Cloud 2024.0.0** - Microservices et découverte de services
- **Spring Cloud Gateway** - API Gateway
- **Netflix Eureka** - Service Discovery
- **Spring Kafka** - Intégration Kafka
- **Spring Data JPA** - Accès aux données
- **MySQL 8** - Base de données relationnelle
- **Apache Kafka** - Message broker
- **Docker & Docker Compose** - Conteneurisation

## 📁 Structure du Projet

```
microservicesapp/
├── eurika/              # Eureka Server
├── gateway/             # API Gateway
├── user/                # User Service
├── book/                # Book Service
├── emprunter/           # Emprunt Service
├── Notification/        # Notification Service
├── docker-compose.yaml  # Configuration Docker Compose
└── README.md           # Ce fichier
```

## 🚀 Prérequis

- **Docker** et **Docker Compose** installés
- **Java 23** (pour développement local, optionnel)
- **Maven** (pour développement local, optionnel)
- Au moins **8GB de RAM** disponible
- Ports disponibles : 8761, 9999, 8081, 8082, 8085, 8086, 3307-3309, 9092

## 📦 Installation et Démarrage

### 1. Cloner le projet (si applicable)

```bash
git clone <repository-url>
cd microservicesapp
```

### 2. Démarrer tous les services

```bash
docker-compose up --build
```

Cette commande va :
- Construire les images Docker pour tous les microservices
- Démarrer les bases de données MySQL
- Démarrer Kafka et Zookeeper
- Démarrer Eureka Server
- Démarrer tous les microservices

### 3. Vérifier le démarrage

Attendez 1-2 minutes que tous les services démarrent, puis :

- **Eureka Dashboard** : http://localhost:8761
- Vérifiez que tous les services sont enregistrés (user-service, book-service, emprunt-service, gateway-service)

### 4. Vérifier l'état des conteneurs

```bash
docker-compose ps
```

Tous les services doivent être en état "Up".

## 🎯 Utilisation

### Accès aux Services

#### Eureka Dashboard
```
http://localhost:8761
```
Interface web pour visualiser tous les services enregistrés.

#### API Gateway (Point d'entrée principal)
```
http://localhost:9999
```
Toutes les requêtes API passent par le Gateway.

### Endpoints Disponibles

#### User Service

**Créer un utilisateur**
```bash
curl -X POST http://localhost:9999/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com"
  }'
```

**Lister tous les utilisateurs**
```bash
curl http://localhost:9999/api/users
```

**Obtenir un utilisateur par ID**
```bash
curl http://localhost:9999/api/users/1
```

#### Book Service

**Créer un livre**
```bash
curl -X POST http://localhost:9999/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "titre": "Spring Boot in Action"
  }'
```

**Lister tous les livres**
```bash
curl http://localhost:9999/api/books
```

**Obtenir un livre par ID**
```bash
curl http://localhost:9999/api/books/1
```

#### Emprunt Service

**Créer un emprunt**
```bash
curl -X POST http://localhost:9999/emprunts/1/1
```
*Remplacez 1/1 par userId/bookId existants*

**Lister tous les emprunts**
```bash
curl http://localhost:9999/emprunts
```

### Scénario de Test Complet

```bash
# 1. Créer un utilisateur
curl -X POST http://localhost:9999/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Alice", "email": "alice@example.com"}'

# 2. Créer un livre
curl -X POST http://localhost:9999/api/books \
  -H "Content-Type: application/json" \
  -d '{"titre": "Microservices Patterns"}'

# 3. Créer un emprunt (userId=1, bookId=1)
curl -X POST http://localhost:9999/emprunts/1/1

# 4. Vérifier les notifications Kafka
docker logs notification-service --tail 20
```

## 🔔 Système de Notifications Kafka

Lorsqu'un emprunt est créé :
1. **Emprunt Service** publie un événement sur le topic Kafka `emprunt-created`
2. **Notification Service** consomme automatiquement l'événement
3. Une notification est générée (actuellement via logs)

### Format de l'événement Kafka

```json
{
  "empruntId": 1,
  "userId": 3,
  "bookId": 5,
  "eventType": "EMPRUNT_CREATED",
  "timestamp": "2025-01-11T18:30:00"
}
```

### Vérifier les notifications

```bash
# Voir les logs du Notification Service
docker logs notification-service -f

# Vous devriez voir :
# ========================================
# NOTIFICATION: Emprunt créé
# Emprunt ID: 1
# User ID: 1
# Book ID: 1
# Event Type: EMPRUNT_CREATED
# Timestamp: 2025-01-11T18:30:00
# ========================================
```

### Consulter les messages Kafka

```bash
# Entrer dans le conteneur Kafka
docker exec -it kafka bash

# Lister les topics
kafka-topics --bootstrap-server localhost:9092 --list

# Consommer les messages
kafka-console-consumer --bootstrap-server localhost:9092 \
  --topic emprunt-created \
  --from-beginning
```

## 🗄️ Bases de Données

Chaque service métier possède sa propre base de données MySQL :

- **db_user** (port 3307) - User Service
- **db_book** (port 3308) - Book Service
- **db_emprunter** (port 3309) - Emprunt Service

### Accéder aux bases de données

```bash
# User database
docker exec -it mysql-user mysql -uroot -proot db_user

# Book database
docker exec -it mysql-book mysql -uroot -proot db_book

# Emprunt database
docker exec -it mysql-emprunter mysql -uroot -proot db_emprunter
```

## 🔧 Configuration

### Ports des Services

| Service | Port | URL |
|---------|------|-----|
| Eureka Server | 8761 | http://localhost:8761 |
| Gateway | 9999 | http://localhost:9999 |
| User Service | 8082 | http://localhost:8082 |
| Book Service | 8081 | http://localhost:8081 |
| Emprunt Service | 8085 | http://localhost:8085 |
| Notification Service | 8086 | (Pas d'endpoints REST) |
| Kafka | 9092 | localhost:9092 |
| MySQL User | 3307 | localhost:3307 |
| MySQL Book | 3308 | localhost:3308 |
| MySQL Emprunter | 3309 | localhost:3309 |

### Variables d'Environnement

Les configurations peuvent être modifiées dans `docker-compose.yaml` :

- **MySQL** : MYSQL_ROOT_PASSWORD, MYSQL_DATABASE
- **Kafka** : KAFKA_BOOTSTRAP_SERVERS
- **Eureka** : EUREKA_CLIENT_SERVICEURL_DEFAULTZONE

## 🐛 Dépannage

### Services ne s'enregistrent pas dans Eureka

1. Vérifiez que Eureka Server est démarré :
   ```bash
   docker logs eureka-service
   ```

2. Vérifiez les logs des services :
   ```bash
   docker logs user-service
   docker logs book-service
   docker logs emprunt-service
   docker logs gateway-service
   ```

3. Vérifiez la configuration Eureka dans `application.properties` de chaque service

4. Redémarrez les services :
   ```bash
   docker-compose restart
   ```

### Erreurs de connexion à MySQL

1. Vérifiez que les conteneurs MySQL sont démarrés :
   ```bash
   docker-compose ps | grep mysql
   ```

2. Vérifiez les logs MySQL :
   ```bash
   docker logs mysql-user
   ```

3. Attendez quelques secondes que MySQL soit complètement initialisé

### Problèmes avec Kafka

1. Vérifiez que Zookeeper et Kafka sont démarrés :
   ```bash
   docker-compose ps | grep -E "zookeeper|kafka"
   ```

2. Vérifiez les logs :
   ```bash
   docker logs kafka
   docker logs zookeeper
   ```

3. Vérifiez que le topic existe :
   ```bash
   docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list
   ```

### Redémarrer un service spécifique

```bash
docker-compose restart user-service
docker-compose restart notification-service
```

### Voir les logs en temps réel

```bash
# Tous les services
docker-compose logs -f

# Un service spécifique
docker logs notification-service -f
docker logs emprunt-service -f
```

### Réinitialiser complètement

```bash
# Arrêter et supprimer tous les conteneurs, volumes et réseaux
docker-compose down -v

# Redémarrer
docker-compose up --build
```

## 📊 Architecture des Données

### User Service
- **Table** : `u` (users)
- **Champs** : id, name, email

### Book Service
- **Table** : `book`
- **Champs** : id, titre

### Emprunt Service
- **Table** : `emprunter`
- **Champs** : id, userId, bookId, empruntDate



## 📝 Développement

### Construire un service individuellement

```bash
cd user
mvn clean package
```

### Tests locaux (sans Docker)

1. Démarrer MySQL, Kafka et Eureka via Docker Compose
2. Modifier les URLs dans `application.properties` pour pointer vers `localhost`
3. Exécuter les services individuellement avec Maven :
   ```bash
   mvn spring-boot:run
   ``

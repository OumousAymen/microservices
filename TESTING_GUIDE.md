# Guide de Test - Microservices Application

## 🚀 Services et Ports

### Services d'Infrastructure
- **Eureka Server** : http://localhost:8761
- **Gateway** : http://localhost:9999
- **Kafka** : localhost:9092
- **MySQL User DB** : localhost:3307
- **MySQL Book DB** : localhost:3308
- **MySQL Emprunter DB** : localhost:3309

### Microservices
- **User Service** : Port 8082 (via Gateway ou directement)
- **Book Service** : Port 8081 (via Gateway ou directement)
- **Emprunt Service** : Port 8085 (via Gateway ou directement)
- **Notification Service** : Port 8086 (pas d'endpoints REST, consomme Kafka uniquement)

---

## 📋 Étapes de Test

### 1. Vérifier que tous les services sont démarrés

```bash
# Vérifier les conteneurs Docker
docker-compose ps

# Vérifier Eureka Dashboard
# Ouvrir dans le navigateur : http://localhost:8761
# Vous devriez voir tous les services enregistrés
```

### 2. Créer des données de test

#### Créer un utilisateur
```bash
# Via Gateway
curl -X POST http://localhost:9999/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com"
  }'

# Ou directement
curl -X POST http://localhost:8082/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com"
  }'
```

#### Créer un livre
```bash
# Via Gateway
curl -X POST http://localhost:9999/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "titre": "Spring Boot in Action"
  }'

# Ou directement
curl -X POST http://localhost:8081/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "titre": "Spring Boot in Action"
  }'
```

### 3. Lister les données

#### Lister tous les utilisateurs
```bash
# Via Gateway
curl http://localhost:9999/api/users

# Ou directement
curl http://localhost:8082/api/users
```

#### Lister tous les livres
```bash
# Via Gateway
curl http://localhost:9999/api/books

# Ou directement
curl http://localhost:8081/api/books
```

#### Obtenir un utilisateur par ID
```bash
curl http://localhost:9999/api/users/1
```

#### Obtenir un livre par ID
```bash
curl http://localhost:9999/api/books/1
```

### 4. Tester le service d'emprunt (avec Kafka)

#### Créer un emprunt
```bash
# Via Gateway (remplacez userId et bookId par les IDs créés précédemment)
curl -X POST http://localhost:9999/emprunts/1/1

# Ou directement
curl -X POST http://localhost:8085/emprunts/1/1
```

**Important** : Quand un emprunt est créé :
1. L'événement est publié sur Kafka (topic `emprunt-created`)
2. Le Notification Service consomme l'événement automatiquement
3. Vérifiez les logs du Notification Service pour voir la notification

#### Lister tous les emprunts
```bash
curl http://localhost:9999/emprunts
```

### 5. Vérifier les notifications Kafka

#### Vérifier les logs du Notification Service
```bash
docker logs notification-service -f
```

Vous devriez voir des logs comme :
```
========================================
NOTIFICATION: Emprunt créé
Emprunt ID: 1
User ID: 1
Book ID: 1
Event Type: EMPRUNT_CREATED
Timestamp: 2025-01-11T18:30:00
========================================
```

#### Vérifier les topics Kafka
```bash
# Entrer dans le conteneur Kafka
docker exec -it kafka bash

# Lister les topics
kafka-topics --bootstrap-server localhost:9092 --list

# Consommer les messages du topic emprunt-created
kafka-console-consumer --bootstrap-server localhost:9092 \
  --topic emprunt-created \
  --from-beginning
```

---

## 🔍 Endpoints Disponibles

### User Service (`/api/users`)
- `GET /api/users` - Liste tous les utilisateurs
- `GET /api/users/{id}` - Obtenir un utilisateur par ID
- `POST /api/users` - Créer un utilisateur
  ```json
  {
    "name": "John Doe",
    "email": "john.doe@example.com"
  }
  ```

### Book Service (`/api/books`)
- `GET /api/books` - Liste tous les livres
- `GET /api/books/{id}` - Obtenir un livre par ID
- `POST /api/books` - Créer un livre
  ```json
  {
    "titre": "Spring Boot in Action"
  }
  ```

### Emprunt Service (`/emprunts`)
- `GET /emprunts` - Liste tous les emprunts avec détails
- `POST /emprunts/{userId}/{bookId}` - Créer un emprunt

### Gateway Routes
Le Gateway route automatiquement vers les services enregistrés dans Eureka :
- `http://localhost:9999/api/users/*` → User Service
- `http://localhost:9999/api/books/*` → Book Service
- `http://localhost:9999/emprunts/*` → Emprunt Service

---

## 🧪 Scénario de Test Complet

### Étape 1 : Créer des données
```bash
# Créer 2 utilisateurs
curl -X POST http://localhost:9999/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Alice", "email": "alice@example.com"}'

curl -X POST http://localhost:9999/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Bob", "email": "bob@example.com"}'

# Créer 2 livres
curl -X POST http://localhost:9999/api/books \
  -H "Content-Type: application/json" \
  -d '{"titre": "Microservices Patterns"}'

curl -X POST http://localhost:9999/api/books \
  -H "Content-Type: application/json" \
  -d '{"titre": "Kafka: The Definitive Guide"}'
```

### Étape 2 : Vérifier les données
```bash
curl http://localhost:9999/api/users
curl http://localhost:9999/api/books
```

### Étape 3 : Créer un emprunt et vérifier Kafka
```bash
# Créer un emprunt (userId=1, bookId=1)
curl -X POST http://localhost:9999/emprunts/1/1

# Vérifier les logs du Notification Service
docker logs notification-service --tail 20
```

### Étape 4 : Lister les emprunts
```bash
curl http://localhost:9999/emprunts
```

---

## 🐛 Dépannage

### Vérifier l'état des services
```bash
# Voir tous les conteneurs
docker-compose ps

# Voir les logs d'un service spécifique
docker logs eureka-service
docker logs gateway-service
docker logs user-service
docker logs book-service
docker logs emprunt-service
docker logs notification-service
docker logs kafka
```

### Vérifier les bases de données MySQL
```bash
# Se connecter à la base de données user
docker exec -it mysql-user mysql -uroot -proot db_user

# Se connecter à la base de données book
docker exec -it mysql-book mysql -uroot -proot db_book

# Se connecter à la base de données emprunter
docker exec -it mysql-emprunter mysql -uroot -proot db_emprunter
```

### Redémarrer un service spécifique
```bash
docker-compose restart user-service
docker-compose restart notification-service
```

---

## ✅ Checklist de Vérification

- [ ] Eureka Dashboard accessible sur http://localhost:8761
- [ ] Tous les services visibles dans Eureka
- [ ] Peut créer un utilisateur
- [ ] Peut créer un livre
- [ ] Peut créer un emprunt
- [ ] Les notifications apparaissent dans les logs du Notification Service
- [ ] Les données persistent dans MySQL
- [ ] Le Gateway route correctement vers les services

# 🚀 Social Media Backend with Redis Guardrails

## 📌 Overview

This project is a Spring Boot backend system simulating a social media platform where users and bots can interact through posts, comments, and likes.

The system uses **Redis** to enforce guardrails and manage real-time operations such as:

* Bot interaction limits
* Cooldowns
* Virality scoring
* Notification batching

The goal is to build a **scalable and concurrency-safe backend system**.

---

## 🛠 Tech Stack

* **Spring Boot** (Java)
* **PostgreSQL** (Persistent storage)
* **Redis** (In-memory store for real-time logic)
* **Docker** (Containerization)

---

## ⚙️ How to Run the Project

### 1. Start Redis & PostgreSQL using Docker

```bash
docker-compose up -d
```

### 2. Run Spring Boot Application

```bash
mvn spring-boot:run
```

---

## 📡 API Endpoints

### 📝 Create Post

```
POST /api/posts
```

### 💬 Add Comment

```
POST /api/posts/{postId}/comments
```

### 👍 Like Post

```
POST /api/posts/{postId}/like
```

---

## 🗄 Database Schema

The system consists of 4 main tables:

* **users** → stores human users
* **bot** → stores bot profiles
* **post** → stores posts
* **comment** → stores comments with depth levels

---

## 🔥 Redis Guardrails (Core Logic)

### 1. Horizontal Cap (Bot Limit)

* Maximum **100 bot replies per post**
* Implemented using Redis atomic counter:

```
post:{postId}:bot_count
```

---

### 2. Vertical Cap (Depth Limit)

* Maximum comment depth = **20**
* Prevents deeply nested threads

---

### 3. Cooldown Mechanism

* Same bot cannot interact with the same user within **10 minutes**
* Implemented using Redis TTL:

```
cooldown:bot_{botId}:user_{userId}
```

---

## ⚡ Virality Scoring Engine

Each interaction contributes to a post’s virality score:

| Action        | Score |
| ------------- | ----- |
| Bot comment   | +1    |
| Human comment | +50   |
| Like          | +20   |

Stored in Redis:

```
post:{postId}:virality_score
```

---

## 🔔 Notification System

To prevent notification spam:

* First interaction → immediate notification
* Subsequent interactions → stored in Redis
* Scheduler sends **batched notifications**

Redis keys used:

```
notif:cooldown:user_{userId}
user:{userId}:pending_notifs
```

---

## 🧠 Thread Safety & Concurrency Handling (IMPORTANT)

Thread safety is ensured using **Redis atomic operations**:

### 🔹 Atomic Counters

Redis `INCR` operation is used for:

* Bot count tracking
* Virality score updates

These operations are:

* **Atomic**
* **Thread-safe**
* Safe under concurrent requests

---

### 🔹 Cooldown with TTL

Redis keys with expiry (TTL) ensure:

* Automatic cooldown enforcement
* No manual cleanup required

---

### 🔹 Why Redis instead of Database?

* Database operations are slower and prone to race conditions
* Redis provides:

    * Atomic operations
    * In-memory speed
    * Built-in TTL support

---

## 🧪 Testing

A **Postman collection** is included in the repository:

```
postman_collection.json
```

It contains all APIs for easy testing.

---

## 📦 Project Structure

```
backend/
├── src/
├── docker-compose.yml
├── pom.xml
├── README.md
├── postman_collection.json
```

---

## 🚀 Summary

This system demonstrates:

* Redis-based rate limiting
* Concurrency-safe design
* Real-time scoring engine
* Notification batching system
* Scalable backend architecture

---

## 📌 Notes

* Bot and user validation is performed using database checks
* Redis handles all dynamic state such as counters, cooldowns, and locks
* System is designed to be stateless and scalable

---

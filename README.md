# 🎼 Symphony Lite API

Backend API project designed to demonstrate scalable system design, clean architecture, and data-driven thinking.

---

# 🚀 Overview

Symphony Lite API is a backend system that allows users to:

* Create and join spaces
* Track user interactions (event-driven)
* Analyze data (top & trending spaces)

This project focuses on **clean architecture, scalability, and analytics**, simulating real-world backend systems.

---

# 🧠 Key Concepts Implemented

## 1. Clean Architecture

* Controller → Service → Repository separation
* DTOs for request/response
* Exception handling layer

## 2. Event Tracking System

All user actions are stored as interactions:

* JOIN
* (Extensible for future events)

This enables analytics and data-driven features.

## 3. Analytics Engine

* Top spaces (historical)
* Trending spaces (time-based)

Implemented using:

* SQL aggregation
* JOIN optimization (no N+1 problem)
* Projections for clean data handling

## 4. Scalability Considerations

* Avoided N+1 queries
* Used projections instead of Object[]
* Designed extensible event model

---

# 🛠️ Tech Stack

* Java 17
* Spring Boot 4
* Spring Data JPA
* PostgreSQL 18 (Docker)
* Lombok

---

# 📦 Project Structure

```
controller → API endpoints
service → business logic
repository → data access
model → entities
DTO → request/response
exception → global error handling
projection → analytics projections
```

---

# ⚙️ How to Run

## 1. Clone the repository

```
git clone https://github.com/akiramoss/symphony-lite-api.git
cd symphony-lite-api
```

## 2. Configure the credentials

```
cp .env.example .env
```

Then change `DB_PASSWORD` and put your own random `JWT_SECRET` (at least 32 bytes, e.g. `openssl rand -base64 48`) in `.env`. The file is ignored by git.

## 3. Start the database

```
docker compose up -d
```

## 4. Run the application

From IntelliJ or:

```
./mvnw spring-boot:run
```

---

# 🧪 API Endpoints

## Auth (public)

```
POST /api/auth/register   {"username", "email", "password"}  -> 201 {token, tokenType, expiresAt, user}
POST /api/auth/login      {"email", "password"}              -> 200 {token, tokenType, expiresAt, user}
```

Every other request that is not a public read sends `Authorization: Bearer <token>`.

## Catalog (public)

```
GET /api/catalog                      instruments, levels, genres and space types
```

## Users

```
GET /api/users/me
PUT /api/users/me/profile             {"city", "bio", "instruments": [{"instrument", "level"}], "genres"}
GET /api/users/{id}                   public profile (no email)
```

## Spaces

```
GET    /api/spaces?type=&genre=&instrument=&city=&page=&size=   (public)
GET    /api/spaces/{id}                                         (public)
POST   /api/spaces                    {"name", "description", "type", "city", "genres", "openPositions"}
POST   /api/spaces/{id}/join
POST   /api/spaces/{id}/leave
POST   /api/spaces/{id}/positions     {"instrument", "minLevel"}   (owner)
DELETE /api/spaces/{id}/positions/{positionId}                  (owner)
GET    /api/spaces/recommended
```

## Analytics

```
GET /api/spaces/top
GET /api/spaces/trending?hours=24
```

---

# 🧪 Testing with Postman

Create a collection with:

* Register (save the token)
* Create Space
* Join Space
* Get Top Spaces
* Get Trending Spaces

---

# 📊 Example Use Case

1. Users join spaces
2. Interactions are tracked
3. System calculates:

    * Most popular spaces
    * Currently trending spaces

---

# 🚀 Future Improvements

* Real-time analytics
* Recommendation system

---

# 💡 What This Project Demonstrates

* Backend system design
* Data modeling and relationships
* Analytics and aggregation
* Performance optimization
* Clean and maintainable code

---

# 👨‍💻 Author

Software Engineering student focused on backend systems, data engineering, and scalable architectures.

---

# 🔥 Final Note

This project is designed not just as a CRUD API, but as a **data-driven backend system**, similar to real-world
platforms like Spotify or analytics-driven applications.

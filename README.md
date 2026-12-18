# 🎼 Symphony Lite API

Symphony helps musicians find a band, a jam session or a project: a Spring Boot API and a React web, started together with docker compose.

---

# 🚀 Overview

Musicians can:

* Sign up and describe what they play (instruments with level, genres, city)
* Create bands, jam sessions and projects with open positions, and join or leave them
* Search spaces by type, genre, instrument and city, and get spaces recommended for their instruments
* See the top and trending spaces (tracked from user interactions)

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
* Spring Data JPA, Spring Security (JWT)
* PostgreSQL 18 (Docker)
* Lombok
* React 19 + TypeScript + Vite (web), nginx

---

# 📦 Project Structure

```
web/ → React web (talks to the API only through /api)
scripts/smoke.sh → end-to-end check of the running beta
src/main/java/... (API):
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

## Quick start: the whole beta

You need Docker.

```
git clone https://github.com/akiramoss/symphony-lite-api.git
cd symphony-lite-api
cp .env.example .env      # then change DB_PASSWORD and put your own random JWT_SECRET (openssl rand -base64 48)
docker compose up -d --build
```

Open http://localhost:3000, create an account, say what you play in your profile and browse the spaces.

`./scripts/smoke.sh http://localhost:3000` checks that the running beta works end to end.

## Public deploy (Render)

The repo carries a Render Blueprint (`render.yaml`): one free Docker web service, where the API also serves the web, and one free PostgreSQL database.

1. Sign in at https://render.com with GitHub.
2. New > Blueprint, pick `akiramoss/symphony-lite-api` and apply it.
3. When the deploy ends, Render shows the public address (`https://symphony-….onrender.com`).

Free plan limits: the service sleeps after 15 minutes without visits and takes about a minute to wake up, and the free database expires 30 days after it is created.

## Developing

* API: `docker compose up -d db`, then `./mvnw spring-boot:run` (port 8080). It reads `.env`.
* Web: `npm --prefix web ci`, then `npm --prefix web run dev` (port 5173, proxies `/api` to 8080).
* Tests: `./mvnw -B clean verify` (needs Docker for Testcontainers).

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

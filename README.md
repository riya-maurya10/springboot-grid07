# Spring Boot Grid07 — Backend Assignment

## Tech Stack
- Java 21, Spring Boot 3.5.14
- PostgreSQL (data storage)
- Redis (guardrails, counters, notifications)

## How to Run
1. Start Docker: `docker-compose up -d`
2. Run the Spring Boot app from IntelliJ
3. API available at: `http://localhost:8087`

## API Endpoints
| Method | URL | Description |
|--------|-----|-------------|
| POST | /api/posts | Create a post |
| POST | /api/posts/{id}/comments | Add a comment |
| POST | /api/posts/{id}/like | Like a post |

## Thread Safety — Phase 2 Atomic Locks
Redis INCR is a single-threaded atomic operation. When 200 concurrent
requests hit the bot_count key simultaneously, Redis processes each INCR
one at a time. The first 100 get values 1-100 and are allowed. Request
101 gets value 101, detects it exceeds the cap, decrements back, and
returns HTTP 429. No two threads can read-and-write the same value
simultaneously — guaranteeing exactly 100 bot replies, never 101.

## Redis Keys Used
- post:{id}:virality_score — virality points
- post:{id}:bot_count — horizontal cap counter (max 100)
- cooldown:bot_{id}:human_{id} — 10 min TTL cooldown
- notif_cooldown:{userId} — 15 min notification cooldown
- user:{id}:pending_notifs — queued notifications list